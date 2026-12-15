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
import com.example.bookforest.ui.theme.OakDark
import com.example.bookforest.ui.theme.OakLight
import com.example.bookforest.ui.theme.OakMid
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
