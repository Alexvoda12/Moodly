package ru.moodly.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.moodly.app.data.Mood
import ru.moodly.app.ui.theme.Colors
import kotlin.math.max

private val FaceInk = Color(0xFF1B1330)

@Composable
fun MoodFace(
    mood: Mood,
    size: Dp,
    modifier: Modifier = Modifier,
    color: Color = Colors.moodColor(mood)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        val faceRadius = this.size.minDimension * 0.5f
        val base = color
        val light = lerp(base, Color.White, 0.22f)
        val dark = lerp(base, Color.Black, 0.12f)

        // Мягкое свечение вокруг лица.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(base.copy(alpha = 0.22f), Color.Transparent),
                center = center,
                radius = faceRadius * 1.28f
            ),
            radius = faceRadius * 1.28f,
            center = center
        )

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(light, base, dark),
                start = Offset(w * 0.16f, h * 0.12f),
                end = Offset(w * 0.84f, h * 0.92f)
            ),
            radius = faceRadius,
            center = center
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.18f),
            radius = faceRadius,
            center = center,
            style = Stroke(width = max(w * 0.012f, 0.8f))
        )

        // Блик сверху.
        drawOval(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(w * 0.20f, h * 0.11f),
            size = Size(w * 0.34f, h * 0.15f)
        )

        if (mood.score >= 4) {
            val blush = Color(0xFFFF9FC6).copy(alpha = if (mood == Mood.GREAT) 0.30f else 0.24f)
            drawCircle(blush, radius = w * 0.075f, center = Offset(w * 0.235f, h * 0.59f))
            drawCircle(blush, radius = w * 0.075f, center = Offset(w * 0.765f, h * 0.59f))
        }

        if (mood == Mood.BAD || mood == Mood.AWFUL) {
            val browAlpha = if (mood == Mood.AWFUL) 0.85f else 0.55f
            val browWidth = max(w * 0.022f, 1f)
            val leftBrow = Path().apply {
                moveTo(w * 0.285f, h * 0.31f)
                quadraticTo(w * 0.355f, h * 0.285f, w * 0.425f, h * 0.265f)
            }
            val rightBrow = Path().apply {
                moveTo(w * 0.575f, h * 0.265f)
                quadraticTo(w * 0.645f, h * 0.285f, w * 0.715f, h * 0.31f)
            }
            drawPath(
                leftBrow,
                FaceInk.copy(alpha = browAlpha),
                style = Stroke(browWidth, cap = StrokeCap.Round)
            )
            drawPath(
                rightBrow,
                FaceInk.copy(alpha = browAlpha),
                style = Stroke(browWidth, cap = StrokeCap.Round)
            )
        }

        val eyeY = h * if (mood.score >= 3) 0.405f else 0.415f
        val eyeRadius = w * when (mood) {
            Mood.GREAT -> 0.058f
            Mood.GOOD -> 0.056f
            Mood.OKAY -> 0.054f
            Mood.BAD -> 0.052f
            Mood.AWFUL -> 0.050f
        }
        listOf(w * 0.355f, w * 0.645f).forEach { x ->
            val eye = Offset(x, eyeY)
            drawCircle(FaceInk, eyeRadius, eye)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = eyeRadius * 0.30f,
                center = Offset(eye.x - eyeRadius * 0.28f, eye.y - eyeRadius * 0.30f)
            )
        }

        when (mood) {
            Mood.GREAT -> drawArc(
                color = FaceInk,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.28f, h * 0.54f),
                size = Size(w * 0.44f, h * 0.28f),
                style = Stroke(width = w * 0.050f, cap = StrokeCap.Round)
            )

            Mood.GOOD -> drawArc(
                color = FaceInk,
                startAngle = 18f,
                sweepAngle = 144f,
                useCenter = false,
                topLeft = Offset(w * 0.33f, h * 0.57f),
                size = Size(w * 0.34f, h * 0.22f),
                style = Stroke(width = w * 0.044f, cap = StrokeCap.Round)
            )

            Mood.OKAY -> drawLine(
                color = FaceInk,
                start = Offset(w * 0.395f, h * 0.675f),
                end = Offset(w * 0.605f, h * 0.675f),
                strokeWidth = w * 0.038f,
                cap = StrokeCap.Round
            )

            Mood.BAD -> drawArc(
                color = FaceInk,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.33f, h * 0.66f),
                size = Size(w * 0.34f, h * 0.16f),
                style = Stroke(width = w * 0.044f, cap = StrokeCap.Round)
            )

            Mood.AWFUL -> drawArc(
                color = FaceInk,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.28f, h * 0.64f),
                size = Size(w * 0.44f, h * 0.20f),
                style = Stroke(width = w * 0.050f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun MoodFaceBadge(
    mood: Mood,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            drawCircle(
                color = Colors.moodColor(mood).copy(alpha = 0.13f),
                radius = this.size.minDimension / 2f
            )
            drawCircle(
                color = Colors.moodColor(mood).copy(alpha = 0.22f),
                radius = this.size.minDimension / 2f,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        MoodFace(mood = mood, size = size * 0.62f)
    }
}
