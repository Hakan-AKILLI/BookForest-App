package com.example.bookforest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.ForestLevel
import com.example.bookforest.ui.theme.ForestGreen
import com.example.bookforest.ui.theme.ForestGreenDark
import com.example.bookforest.ui.theme.GrassDark
import com.example.bookforest.ui.theme.GrassLight
import com.example.bookforest.ui.theme.PathTan
import com.example.bookforest.ui.theme.SkyBottom
import com.example.bookforest.ui.theme.SkyTop
import com.example.bookforest.ui.theme.SoilBrown
import com.example.bookforest.ui.theme.SurfaceWhite
import com.example.bookforest.ui.theme.TextPrimary
import com.example.bookforest.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot

private const val FOREST_GRID_SIZE = 13
private const val MIN_ZOOM = 1.0f
private const val MAX_ZOOM = 3.0f

private data class TreeHitTarget(
    val session: ReadingSessionEntity,
    val center: Offset,
    val hitRadius: Float
)

private data class PlacedGridSlot(
    val session: ReadingSessionEntity,
    val row: Int,
    val col: Int
)

@Composable
fun IsometricForestCanvas(
    sessions: List<ReadingSessionEntity>,
    forestLevel: ForestLevel,
    selectedSessionId: Long?,
    onTreeClick: (ReadingSessionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val hitTargets = remember { mutableListOf<TreeHitTarget>() }
    var scale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val orderedSlots = remember {
        buildCenterOutSlots(FOREST_GRID_SIZE)
    }

    val placedSlots = remember(sessions, orderedSlots) {
        sessions.asReversed()
            .takeLast(orderedSlots.size)
            .mapIndexed { index, session ->
                val (row, col) = orderedSlots[index]
                PlacedGridSlot(session = session, row = row, col = col)
            }
            .sortedBy { it.row + it.col }
    }

    val occupiedCoords = remember(placedSlots) {
        placedSlots.map { it.row to it.col }.toSet()
    }

    val featuredSession = remember(sessions, selectedSessionId) {
        sessions.firstOrNull { it.id == selectedSessionId } ?: sessions.firstOrNull()
    }

    val shortDateFormatter = remember {
        SimpleDateFormat("d MMM", Locale.forLanguageTag("tr-TR"))
    }

    fun clampPan(rawPan: Offset, currentScale: Float, canvasSize: IntSize): Offset {
        val maxPanX = canvasSize.width * (0.18f + 0.36f * (currentScale - 1f))
        val maxPanY = canvasSize.height * (0.14f + 0.30f * (currentScale - 1f))
        return Offset(
            x = rawPan.x.coerceIn(-maxPanX, maxPanX),
            y = rawPan.y.coerceIn(-maxPanY, maxPanY)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(360.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyTop, SkyBottom)
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(placedSlots) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var isPanningOrZooming = false
                        var totalPanDistance = 0f

                        do {
                            val event = awaitPointerEvent()
                            val canceled = event.changes.any { it.isConsumed }
                            if (!canceled) {
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()

                                if (!isPanningOrZooming) {
                                    val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                    val zoomMotion = abs(1f - zoomChange) * centroidSize
                                    totalPanDistance += panChange.getDistance()
                                    if (event.changes.size > 1 ||
                                        zoomMotion > touchSlop ||
                                        totalPanDistance > touchSlop
                                    ) {
                                        isPanningOrZooming = true
                                    }
                                }

                                if (isPanningOrZooming) {
                                    val oldScale = scale
                                    val newScale = (oldScale * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                    val ratio = newScale / oldScale
                                    val pivot = Offset(size.width / 2f, size.height / 2f)
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    val focalPoint = if (centroid == Offset.Unspecified) pivot else centroid

                                    val updatedPan = panOffset * ratio +
                                        (focalPoint - pivot) * (1f - ratio) +
                                        panChange

                                    scale = newScale
                                    panOffset = clampPan(updatedPan, newScale, size)

                                    event.changes.forEach { change ->
                                        if (change.positionChanged()) {
                                            change.consume()
                                        }
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })

                        if (!isPanningOrZooming) {
                            val pivot = Offset(size.width / 2f, size.height / 2f)
                            val localTap = (down.position - pivot - panOffset) / scale + pivot
                            val tapped = hitTargets.asReversed().firstOrNull { target ->
                                hypot(
                                    (localTap.x - target.center.x).toDouble(),
                                    (localTap.y - target.center.y).toDouble()
                                ) <= target.hitRadius
                            }
                            if (tapped != null) {
                                onTreeClick(tapped.session)
                            }
                        }
                    }
                }
        ) {
            // Soft translucent clouds stay calm in the background sky
            drawOval(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(size.width * 0.10f, size.height * 0.14f),
                size = Size(size.width * 0.22f, size.height * 0.06f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.50f),
                topLeft = Offset(size.width * 0.68f, size.height * 0.10f),
                size = Size(size.width * 0.24f, size.height * 0.065f)
            )

            val tileW = (size.width * 0.47f) / FOREST_GRID_SIZE
            val tileH = tileW * 0.52f
            val totalDiamondHeight = FOREST_GRID_SIZE * tileH * 2f
            val soilDepth = (tileH * 0.95f).coerceIn(8f, 18f)
            val originX = size.width / 2f
            val originY = size.height * 0.90f - totalDiamondHeight - soilDepth
            val pivot = Offset(size.width / 2f, size.height / 2f)

            fun tileCenter(row: Int, col: Int): Offset {
                val x = originX + (col - row) * tileW
                val y = originY + (col + row + 1) * tileH
                return Offset(x, y)
            }

            val treeUnit = (tileW * 2.05f).coerceAtLeast(24f)
            val newTargets = ArrayList<TreeHitTarget>(placedSlots.size)

            withTransform({
                translate(left = panOffset.x, top = panOffset.y)
                scale(scaleX = scale, scaleY = scale, pivot = pivot)
            }) {
                // 1. Draw fixed 13x13 isometric tiles back-to-front
                val centerIndex = FOREST_GRID_SIZE / 2
                for (row in 0 until FOREST_GRID_SIZE) {
                    for (col in 0 until FOREST_GRID_SIZE) {
                        val center = tileCenter(row, col)
                        val isPathTile = (row == centerIndex || col == centerIndex) &&
                            (row to col) !in occupiedCoords &&
                            (row + col) % 2 == 1

                        val tileColor = when {
                            isPathTile -> PathTan
                            (row + col) % 2 == 0 -> GrassLight
                            else -> GrassDark
                        }

                        val diamond = Path().apply {
                            moveTo(center.x, center.y - tileH)
                            lineTo(center.x + tileW, center.y)
                            lineTo(center.x, center.y + tileH)
                            lineTo(center.x - tileW, center.y)
                            close()
                        }
                        drawPath(path = diamond, color = tileColor)
                    }
                }

                // 2. Draw 3D brown soil edge along the two front-facing island edges
                for (col in 0 until FOREST_GRID_SIZE) {
                    val c = tileCenter(FOREST_GRID_SIZE - 1, col)
                    val frontLeftWall = Path().apply {
                        moveTo(c.x - tileW, c.y)
                        lineTo(c.x, c.y + tileH)
                        lineTo(c.x, c.y + tileH + soilDepth)
                        lineTo(c.x - tileW, c.y + soilDepth)
                        close()
                    }
                    drawPath(path = frontLeftWall, color = SoilBrown)
                }
                for (row in 0 until FOREST_GRID_SIZE) {
                    val c = tileCenter(row, FOREST_GRID_SIZE - 1)
                    val frontRightWall = Path().apply {
                        moveTo(c.x, c.y + tileH)
                        lineTo(c.x + tileW, c.y)
                        lineTo(c.x + tileW, c.y + soilDepth)
                        lineTo(c.x, c.y + tileH + soilDepth)
                        close()
                    }
                    drawPath(path = frontRightWall, color = Color(0xFF6E482C))
                }

                // 3. Draw trees back-to-front (Painter's algorithm) and record tap targets
                placedSlots.forEach { slot ->
                    val center = tileCenter(slot.row, slot.col)
                    val isSelected = slot.session.id == selectedSessionId

                    drawOval(
                        color = if (isSelected) ForestGreen.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.14f),
                        topLeft = Offset(center.x - tileW * 0.45f, center.y - tileH * 0.25f),
                        size = Size(tileW * 0.90f, tileH * 0.50f)
                    )
                    if (isSelected) {
                        drawOval(
                            color = ForestGreen,
                            topLeft = Offset(center.x - tileW * 0.52f, center.y - tileH * 0.30f),
                            size = Size(tileW * 1.04f, tileH * 0.60f),
                            style = Stroke(width = 2.5f)
                        )
                    }

                    drawSpeciesTree(
                        centerX = center.x,
                        baseY = center.y + tileH * 0.08f,
                        unit = treeUnit,
                        genre = slot.session.genreEnum,
                        isWithered = slot.session.isWithered
                    )

                    newTargets.add(
                        TreeHitTarget(
                            session = slot.session,
                            center = Offset(center.x, center.y - treeUnit * 0.28f),
                            hitRadius = (tileW * 1.15f).coerceAtLeast(18f)
                        )
                    )
                }
            }

            hitTargets.clear()
            hitTargets.addAll(newTargets)
        }

        // Top-left level badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
            shape = CircleShape,
            color = SurfaceWhite.copy(alpha = 0.92f),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Park,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Seviye ${forestLevel.levelNumber} · ${forestLevel.title}",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Top-right featured/newest tree tag
        featuredSession?.let { session ->
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                shape = CircleShape,
                color = ForestGreenDark.copy(alpha = 0.92f),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "${session.bookTitle} · ${shortDateFormatter.format(Date(session.createdAt))}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }

        // Bottom-right zoom controls (works smoothly on both phone touch and emulator mouse)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            shape = CircleShape,
            color = SurfaceWhite.copy(alpha = 0.92f),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(enabled = scale > MIN_ZOOM) {
                            val next = (scale - 0.5f).coerceAtLeast(MIN_ZOOM)
                            val ratio = next / scale
                            scale = next
                            panOffset = if (next == MIN_ZOOM) Offset.Zero else panOffset * ratio
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Uzaklaştır",
                        tint = if (scale > MIN_ZOOM) TextPrimary else TextSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = String.format(Locale.US, "%.1f×", scale),
                    color = ForestGreenDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            scale = MIN_ZOOM
                            panOffset = Offset.Zero
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(enabled = scale < MAX_ZOOM) {
                            val next = (scale + 0.5f).coerceAtMost(MAX_ZOOM)
                            val ratio = next / scale
                            scale = next
                            panOffset *= ratio
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Yakınlaştır",
                        tint = if (scale < MAX_ZOOM) TextPrimary else TextSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun buildCenterOutSlots(gridSize: Int): List<Pair<Int, Int>> {
    val center = gridSize / 2
    val all = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
            all.add(r to c)
        }
    }
    // Sort by squared distance from the center tile (6, 6) so trees grow outward ring by ring
    return all.sortedWith(
        compareBy<Pair<Int, Int>> { (r, c) ->
            val dr = r - center
            val dc = c - center
            dr * dr + dc * dc
        }.thenBy { (r, c) -> r + c }
    )
}
