package com.example.bookforest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.ui.theme.CherryDark
import com.example.bookforest.ui.theme.CherryLight
import com.example.bookforest.ui.theme.CherryMid
import com.example.bookforest.ui.theme.CypressDark
import com.example.bookforest.ui.theme.CypressLight
import com.example.bookforest.ui.theme.CypressMid
import com.example.bookforest.ui.theme.MapleDark
import com.example.bookforest.ui.theme.MapleLight
import com.example.bookforest.ui.theme.MapleMid
import com.example.bookforest.ui.theme.OakDark
import com.example.bookforest.ui.theme.OakLight
import com.example.bookforest.ui.theme.OakMid
import com.example.bookforest.ui.theme.PalmDark
import com.example.bookforest.ui.theme.PalmLight
import com.example.bookforest.ui.theme.PalmTrunk
import com.example.bookforest.ui.theme.PineDark
import com.example.bookforest.ui.theme.PineLight
import com.example.bookforest.ui.theme.TreeTrunk
import com.example.bookforest.ui.theme.WitheredDark
import com.example.bookforest.ui.theme.WitheredLight
import com.example.bookforest.ui.theme.WitheredMid
import com.example.bookforest.ui.viewmodel.TreeGrowthStage

@Composable
fun TreeIllustration(
    genre: BookGenre,
    stage: TreeGrowthStage,
    isWithered: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val baseY = size.height * 0.86f
        val unit = minOf(size.width, size.height)

        val shadowColor = if (isWithered) Color(0xFFE4D7C0) else Color(0xFFDCECD9)
        drawOval(
            color = shadowColor,
            topLeft = Offset(cx - unit * 0.28f, baseY - unit * 0.045f),
            size = Size(unit * 0.56f, unit * 0.09f)
        )

        if (isWithered) {
            drawSpeciesTree(
                centerX = cx,
                baseY = baseY,
                unit = unit,
                genre = genre,
                isWithered = true
            )
            // Small fallen leaves on the ground
            drawCircle(
                color = WitheredMid,
                radius = unit * 0.022f,
                center = Offset(cx - unit * 0.19f, baseY + unit * 0.01f)
            )
            drawCircle(
                color = WitheredDark,
                radius = unit * 0.018f,
                center = Offset(cx + unit * 0.21f, baseY - unit * 0.005f)
            )
            return@Canvas
        }

        when (stage) {
            TreeGrowthStage.SEED -> {
                drawOval(
                    color = TreeTrunk,
                    topLeft = Offset(cx - unit * 0.075f, baseY - unit * 0.055f),
                    size = Size(unit * 0.15f, unit * 0.095f)
                )
                drawOval(
                    color = Color(0xFF9C6E4E),
                    topLeft = Offset(cx - unit * 0.038f, baseY - unit * 0.042f),
                    size = Size(unit * 0.06f, unit * 0.032f)
                )
            }

            TreeGrowthStage.SPROUT -> {
                val stemTop = baseY - unit * 0.24f
                drawLine(
                    color = OakMid,
                    start = Offset(cx, baseY),
                    end = Offset(cx, stemTop),
                    strokeWidth = unit * 0.038f,
                    cap = StrokeCap.Round
                )
                drawOval(
                    color = OakLight,
                    topLeft = Offset(cx - unit * 0.19f, stemTop - unit * 0.055f),
                    size = Size(unit * 0.18f, unit * 0.10f)
                )
                drawOval(
                    color = OakMid,
                    topLeft = Offset(cx + unit * 0.01f, stemTop - unit * 0.085f),
                    size = Size(unit * 0.19f, unit * 0.105f)
                )
            }

            TreeGrowthStage.SAPLING -> {
                drawSpeciesTree(
                    centerX = cx,
                    baseY = baseY,
                    unit = unit * 0.72f,
                    genre = genre,
                    isWithered = false
                )
            }

            TreeGrowthStage.MATURE -> {
                drawSpeciesTree(
                    centerX = cx,
                    baseY = baseY,
                    unit = unit,
                    genre = genre,
                    isWithered = false
                )
            }
        }
    }
}

fun DrawScope.drawSpeciesTree(
    centerX: Float,
    baseY: Float,
    unit: Float,
    genre: BookGenre,
    isWithered: Boolean
) {
    if (!isWithered && genre == BookGenre.SEYAHATNAME) {
        drawPalmTree(centerX = centerX, baseY = baseY, unit = unit)
        return
    }
    if (!isWithered && genre == BookGenre.AKADEMIK) {
        drawCypressTree(centerX = centerX, baseY = baseY, unit = unit)
        return
    }

    val trunkWidth = unit * 0.11f
    val trunkHeight = unit * 0.34f
    val trunkTop = baseY - trunkHeight

    drawRoundRect(
        color = TreeTrunk,
        topLeft = Offset(centerX - trunkWidth / 2f, trunkTop),
        size = Size(trunkWidth, trunkHeight),
        cornerRadius = CornerRadius(trunkWidth / 3f, trunkWidth / 3f)
    )

    if (isWithered) {
        drawRoundCanopy(
            centerX = centerX,
            trunkTop = trunkTop,
            unit = unit,
            leftColor = WitheredLight,
            topColor = WitheredMid,
            rightColor = WitheredDark
        )
        return
    }

    when (genre) {
        BookGenre.ROMAN -> {
            drawRoundCanopy(
                centerX = centerX,
                trunkTop = trunkTop,
                unit = unit,
                leftColor = OakLight,
                topColor = OakMid,
                rightColor = OakDark
            )
        }

        BookGenre.BILIM_KURGU -> {
            drawPineCanopy(
                centerX = centerX,
                trunkTop = trunkTop,
                unit = unit
            )
        }

        BookGenre.SIIR -> {
            drawRoundCanopy(
                centerX = centerX,
                trunkTop = trunkTop,
                unit = unit,
                leftColor = CherryLight,
                topColor = CherryMid,
                rightColor = CherryDark
            )
        }

        BookGenre.BIYOGRAFI -> {
            drawMapleCanopy(
                centerX = centerX,
                trunkTop = trunkTop,
                unit = unit
            )
        }

        BookGenre.SEYAHATNAME, BookGenre.AKADEMIK -> Unit
    }
}

private fun DrawScope.drawRoundCanopy(
    centerX: Float,
    trunkTop: Float,
    unit: Float,
    leftColor: Color,
    topColor: Color,
    rightColor: Color
) {
    val canopyCenterY = trunkTop - unit * 0.08f
    drawCircle(
        color = leftColor,
        radius = unit * 0.175f,
        center = Offset(centerX - unit * 0.145f, canopyCenterY + unit * 0.015f)
    )
    drawCircle(
        color = rightColor,
        radius = unit * 0.175f,
        center = Offset(centerX + unit * 0.145f, canopyCenterY + unit * 0.015f)
    )
    drawCircle(
        color = topColor,
        radius = unit * 0.215f,
        center = Offset(centerX, canopyCenterY - unit * 0.105f)
    )
}

private fun DrawScope.drawPineCanopy(
    centerX: Float,
    trunkTop: Float,
    unit: Float
) {
    val bottomTier = Path().apply {
        moveTo(centerX, trunkTop - unit * 0.28f)
        lineTo(centerX - unit * 0.26f, trunkTop + unit * 0.06f)
        lineTo(centerX + unit * 0.26f, trunkTop + unit * 0.06f)
        close()
    }
    drawPath(path = bottomTier, color = PineDark)

    val middleTier = Path().apply {
        moveTo(centerX, trunkTop - unit * 0.42f)
        lineTo(centerX - unit * 0.21f, trunkTop - unit * 0.11f)
        lineTo(centerX + unit * 0.21f, trunkTop - unit * 0.11f)
        close()
    }
    drawPath(path = middleTier, color = PineLight)

    val topTier = Path().apply {
        moveTo(centerX, trunkTop - unit * 0.56f)
        lineTo(centerX - unit * 0.15f, trunkTop - unit * 0.28f)
        lineTo(centerX + unit * 0.15f, trunkTop - unit * 0.28f)
        close()
    }
    drawPath(path = topTier, color = PineDark)
}

private fun DrawScope.drawMapleCanopy(
    centerX: Float,
    trunkTop: Float,
    unit: Float
) {
    val canopyCenterY = trunkTop - unit * 0.08f
    drawCircle(
        color = MapleLight,
        radius = unit * 0.175f,
        center = Offset(centerX - unit * 0.15f, canopyCenterY + unit * 0.015f)
    )
    drawCircle(
        color = MapleDark,
        radius = unit * 0.175f,
        center = Offset(centerX + unit * 0.15f, canopyCenterY + unit * 0.015f)
    )
    drawCircle(
        color = MapleMid,
        radius = unit * 0.21f,
        center = Offset(centerX, canopyCenterY - unit * 0.095f)
    )
    drawCircle(
        color = Color(0xFFF6BD60),
        radius = unit * 0.12f,
        center = Offset(centerX - unit * 0.03f, canopyCenterY - unit * 0.175f)
    )
}

private fun DrawScope.drawPalmTree(
    centerX: Float,
    baseY: Float,
    unit: Float
) {
    val crownX = centerX + unit * 0.04f
    val crownY = baseY - unit * 0.54f

    // Curved tapered palm trunk
    val trunkPath = Path().apply {
        moveTo(centerX - unit * 0.055f, baseY)
        quadraticTo(centerX - unit * 0.04f, baseY - unit * 0.28f, crownX - unit * 0.025f, crownY)
        lineTo(crownX + unit * 0.025f, crownY)
        quadraticTo(centerX + unit * 0.02f, baseY - unit * 0.28f, centerX + unit * 0.055f, baseY)
        close()
    }
    drawPath(path = trunkPath, color = PalmTrunk)

    // 5 arched tropical palm fronds
    val leftLower = Path().apply {
        moveTo(crownX, crownY)
        quadraticTo(crownX - unit * 0.20f, crownY - unit * 0.07f, crownX - unit * 0.30f, crownY + unit * 0.11f)
        quadraticTo(crownX - unit * 0.15f, crownY + unit * 0.01f, crownX, crownY + unit * 0.02f)
        close()
    }
    drawPath(path = leftLower, color = PalmDark)

    val rightLower = Path().apply {
        moveTo(crownX, crownY)
        quadraticTo(crownX + unit * 0.20f, crownY - unit * 0.07f, crownX + unit * 0.30f, crownY + unit * 0.11f)
        quadraticTo(crownX + unit * 0.15f, crownY + unit * 0.01f, crownX, crownY + unit * 0.02f)
        close()
    }
    drawPath(path = rightLower, color = PalmDark)

    val leftUpper = Path().apply {
        moveTo(crownX, crownY)
        quadraticTo(crownX - unit * 0.17f, crownY - unit * 0.17f, crownX - unit * 0.27f, crownY - unit * 0.05f)
        quadraticTo(crownX - unit * 0.12f, crownY - unit * 0.06f, crownX, crownY)
        close()
    }
    drawPath(path = leftUpper, color = PalmLight)

    val rightUpper = Path().apply {
        moveTo(crownX, crownY)
        quadraticTo(crownX + unit * 0.17f, crownY - unit * 0.17f, crownX + unit * 0.27f, crownY - unit * 0.05f)
        quadraticTo(crownX + unit * 0.12f, crownY - unit * 0.06f, crownX, crownY)
        close()
    }
    drawPath(path = rightUpper, color = PalmLight)

    val topFrond = Path().apply {
        moveTo(crownX, crownY)
        quadraticTo(crownX - unit * 0.06f, crownY - unit * 0.20f, crownX + unit * 0.04f, crownY - unit * 0.22f)
        quadraticTo(crownX + unit * 0.06f, crownY - unit * 0.10f, crownX, crownY)
        close()
    }
    drawPath(path = topFrond, color = PalmLight)

    // Coconuts under the crown
    drawCircle(
        color = TreeTrunk,
        radius = unit * 0.032f,
        center = Offset(crownX - unit * 0.032f, crownY + unit * 0.035f)
    )
    drawCircle(
        color = TreeTrunk,
        radius = unit * 0.032f,
        center = Offset(crownX + unit * 0.032f, crownY + unit * 0.038f)
    )
}

private fun DrawScope.drawCypressTree(
    centerX: Float,
    baseY: Float,
    unit: Float
) {
    val trunkWidth = unit * 0.09f
    val trunkHeight = unit * 0.16f
    val trunkTop = baseY - trunkHeight

    drawRoundRect(
        color = TreeTrunk,
        topLeft = Offset(centerX - trunkWidth / 2f, trunkTop),
        size = Size(trunkWidth, trunkHeight),
        cornerRadius = CornerRadius(trunkWidth / 3f, trunkWidth / 3f)
    )

    val tipY = baseY - unit * 0.86f
    val crownBottomY = trunkTop + unit * 0.04f
    val halfW = unit * 0.155f

    val outerCrown = Path().apply {
        moveTo(centerX, tipY)
        cubicTo(
            centerX - halfW * 0.9f, tipY + unit * 0.22f,
            centerX - halfW * 1.15f, crownBottomY - unit * 0.12f,
            centerX, crownBottomY
        )
        cubicTo(
            centerX + halfW * 1.15f, crownBottomY - unit * 0.12f,
            centerX + halfW * 0.9f, tipY + unit * 0.22f,
            centerX, tipY
        )
        close()
    }
    drawPath(path = outerCrown, color = CypressDark)

    val midCrown = Path().apply {
        moveTo(centerX - unit * 0.015f, tipY + unit * 0.06f)
        cubicTo(
            centerX - halfW * 0.72f, tipY + unit * 0.24f,
            centerX - halfW * 0.88f, crownBottomY - unit * 0.14f,
            centerX - unit * 0.015f, crownBottomY - unit * 0.04f
        )
        cubicTo(
            centerX + halfW * 0.52f, crownBottomY - unit * 0.14f,
            centerX + halfW * 0.45f, tipY + unit * 0.24f,
            centerX - unit * 0.015f, tipY + unit * 0.06f
        )
        close()
    }
    drawPath(path = midCrown, color = CypressMid)

    drawOval(
        color = CypressLight,
        topLeft = Offset(centerX - unit * 0.065f, tipY + unit * 0.22f),
        size = Size(unit * 0.055f, unit * 0.24f)
    )
}
