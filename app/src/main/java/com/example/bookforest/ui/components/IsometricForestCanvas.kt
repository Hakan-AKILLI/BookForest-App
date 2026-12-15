package com.example.bookforest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.ForestLevel
import com.example.bookforest.ui.theme.ForestGreen
import com.example.bookforest.ui.theme.ForestGreenDark
import com.example.bookforest.ui.theme.GrassDark
import com.example.bookforest.ui.theme.GrassLight
import com.example.bookforest.ui.theme.LockedTile
import com.example.bookforest.ui.theme.PathTan
import com.example.bookforest.ui.theme.SkyBottom
import com.example.bookforest.ui.theme.SkyTop
import com.example.bookforest.ui.theme.SoilBrown
import com.example.bookforest.ui.theme.SurfaceWhite
import com.example.bookforest.ui.theme.TextPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.hypot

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
    var hitTargets by remember { mutableStateOf<List<TreeHitTarget>>(emptyList()) }

    val gridSize = forestLevel.gridSize
    val hasLockedRing = forestLevel != ForestLevel.LEVEL_3
    val displaySize = if (hasLockedRing) gridSize + 1 else gridSize

    val orderedSlots = remember(gridSize) {
        buildOrganicSlots(gridSize)
    }

    val placedSlots = remember(sessions, orderedSlots) {
        sessions.reversed()
            .take(orderedSlots.size)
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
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
                .pointerInput(placedSlots, displaySize) {
                    detectTapGestures { tapOffset ->
                        val tapped = hitTargets.asReversed().firstOrNull { target ->
                            hypot(
                                (tapOffset.x - target.center.x).toDouble(),
                                (tapOffset.y - target.center.y).toDouble()
                            ) <= target.hitRadius
                        }
                        if (tapped != null) {
                            onTreeClick(tapped.session)
                        }
                    }
                }
        ) {
            // Soft translucent clouds in the upper sky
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

            val tileW = (size.width * 0.43f) / displaySize
            val tileH = tileW * 0.52f
            val totalDiamondHeight = displaySize * tileH * 2f
            val soilDepth = (tileH * 0.85f).coerceIn(10f, 24f)
            val originX = size.width / 2f
            val originY = size.height * 0.88f - totalDiamondHeight - soilDepth

            fun tileCenter(row: Int, col: Int): Offset {
                val x = originX + (col - row) * tileW
                val y = originY + (col + row + 1) * tileH
                return Offset(x, y)
            }

            // 1. Draw isometric tiles back-to-front
            for (row in 0 until displaySize) {
                for (col in 0 until displaySize) {
                    val center = tileCenter(row, col)
                    val isLocked = row >= gridSize || col >= gridSize
                    val isPathTile = !isLocked &&
                        (row == gridSize / 2 || col == gridSize / 2) &&
                        (row to col) !in occupiedCoords &&
                        (row + col) % 2 == 1

                    val tileColor = when {
                        isLocked -> LockedTile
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

                    if (isLocked) {
                        drawPath(
                            path = diamond,
                            color = Color(0xFFB7CBB6),
                            style = Stroke(
                                width = 1.6f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        )
                    }
                }
            }

            // 2. Draw 3D brown soil edge along the two front-facing island edges
            for (col in 0 until displaySize) {
                val c = tileCenter(displaySize - 1, col)
                val frontLeftWall = Path().apply {
                    moveTo(c.x - tileW, c.y)
                    lineTo(c.x, c.y + tileH)
                    lineTo(c.x, c.y + tileH + soilDepth)
                    lineTo(c.x - tileW, c.y + soilDepth)
                    close()
                }
                drawPath(path = frontLeftWall, color = SoilBrown)
            }
            for (row in 0 until displaySize) {
                val c = tileCenter(row, displaySize - 1)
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
            val treeUnit = (tileW * 2.1f).coerceIn(48f, 118f)
            val newTargets = mutableListOf<TreeHitTarget>()

            placedSlots.forEach { slot ->
                val center = tileCenter(slot.row, slot.col)
                val isSelected = slot.session.id == selectedSessionId

                drawOval(
                    color = if (isSelected) ForestGreen.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.12f),
                    topLeft = Offset(center.x - tileW * 0.45f, center.y - tileH * 0.25f),
                    size = Size(tileW * 0.90f, tileH * 0.50f)
                )
                if (isSelected) {
                    drawOval(
                        color = ForestGreen,
                        topLeft = Offset(center.x - tileW * 0.48f, center.y - tileH * 0.28f),
                        size = Size(tileW * 0.96f, tileH * 0.56f),
                        style = Stroke(width = 3f)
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
                        hitRadius = (treeUnit * 0.50f).coerceAtLeast(32f)
                    )
                )
            }
            hitTargets = newTargets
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
    }
}

private fun buildOrganicSlots(gridSize: Int): List<Pair<Int, Int>> {
    val all = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
            all.add(r to c)
        }
    }
    // Distribute evenly across the island instead of packing a single row first
    val evenParity = all.filter { (r, c) -> (r + c) % 2 == 0 }
        .sortedBy { (r, c) -> kotlin.math.abs(r - gridSize / 2) + kotlin.math.abs(c - gridSize / 2) }
    val oddParity = all.filter { (r, c) -> (r + c) % 2 != 0 }
        .sortedBy { (r, c) -> kotlin.math.abs(r - gridSize / 2) + kotlin.math.abs(c - gridSize / 2) }
    return evenParity + oddParity
}
