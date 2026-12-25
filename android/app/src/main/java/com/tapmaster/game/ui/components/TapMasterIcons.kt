package com.tapmaster.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight vector icons matching the Lucide icons used in the web version,
 * avoiding heavy material-icons-extended APK bloat.
 */
@Composable
fun PlayIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.25f, h * 0.84f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
fun RestartIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.095f
        val inset = stroke * 1.4f
        val arcSize = w - inset * 2f

        // Counter-clockwise open ring
        drawArc(
            color = color,
            startAngle = -140f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(arcSize, arcSize),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )

        // Arrowhead at top-left end
        val tipPath = Path().apply {
            moveTo(w * 0.14f, h * 0.16f)
            lineTo(w * 0.14f, h * 0.39f)
            lineTo(w * 0.37f, h * 0.39f)
        }
        drawPath(
            path = tipPath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun VolumeIcon(
    muted: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f

        val speaker = Path().apply {
            moveTo(w * 0.18f, h * 0.38f)
            lineTo(w * 0.34f, h * 0.38f)
            lineTo(w * 0.52f, h * 0.22f)
            lineTo(w * 0.52f, h * 0.78f)
            lineTo(w * 0.34f, h * 0.62f)
            lineTo(w * 0.18f, h * 0.62f)
            close()
        }
        drawPath(
            path = speaker,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        if (muted) {
            drawLine(
                color = color,
                start = Offset(w * 0.68f, h * 0.38f),
                end = Offset(w * 0.90f, h * 0.62f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(w * 0.90f, h * 0.38f),
                end = Offset(w * 0.68f, h * 0.62f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        } else {
            drawArc(
                color = color,
                startAngle = -55f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(w * 0.50f, h * 0.35f),
                size = Size(w * 0.24f, h * 0.30f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -55f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(w * 0.44f, h * 0.22f),
                size = Size(w * 0.46f, h * 0.56f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun AlertCircleIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.095f
        drawCircle(
            color = color,
            radius = (w - stroke) / 2f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = stroke),
        )
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.28f),
            end = Offset(w * 0.5f, h * 0.54f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = color,
            radius = stroke * 0.62f,
            center = Offset(w * 0.5f, h * 0.70f),
        )
    }
}

@Composable
fun StarIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawStarShape(
            center = Offset(size.width / 2f, size.height / 2f),
            outerRadius = size.minDimension * 0.48f,
            innerRadius = size.minDimension * 0.22f,
            color = color,
        )
    }
}

@Composable
fun TrophyIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f

        // Cup body
        val cup = Path().apply {
            moveTo(w * 0.28f, h * 0.16f)
            lineTo(w * 0.72f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.44f)
            cubicTo(w * 0.66f, h * 0.60f, w * 0.34f, h * 0.60f, w * 0.32f, h * 0.44f)
            close()
        }
        drawPath(
            path = cup,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Handles
        drawArc(
            color = color,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.11f, h * 0.22f),
            size = Size(w * 0.20f, h * 0.22f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.69f, h * 0.22f),
            size = Size(w * 0.20f, h * 0.22f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )

        // Stem & base
        drawLine(
            color = color,
            start = Offset(w * 0.50f, h * 0.56f),
            end = Offset(w * 0.50f, h * 0.78f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.30f, h * 0.76f),
            size = Size(w * 0.40f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
    }
}

fun DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
) {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = -PI / 2.0 + (i * PI) / points
        val x = center.x + (cos(angle) * radius).toFloat()
        val y = center.y + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
