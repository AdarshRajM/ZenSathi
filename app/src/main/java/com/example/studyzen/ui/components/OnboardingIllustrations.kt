package com.example.studyzen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint

/**
 * Custom Vector Illustrations for Onboarding Screens.
 */
@Composable
fun OnboardingIllustration(
    pageIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when (pageIndex) {
            0 -> MoodTrackerIllustration()
            1 -> RelaxationIllustration()
            2 -> StudyFocusIllustration()
            else -> WellnessSupportIllustration()
        }
    }
}

/**
 * Screen 1: Track Your Mood Illustration
 */
@Composable
fun MoodTrackerIllustration() {
    Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
        val w = size.width
        val h = size.height

        // Background Blob
        val blobPath = Path().apply {
            moveTo(w * 0.2f, h * 0.3f)
            cubicTo(w * 0.1f, h * 0.6f, w * 0.4f, h * 0.9f, w * 0.8f, h * 0.7f)
            cubicTo(w * 0.95f, h * 0.4f, w * 0.7f, h * 0.1f, w * 0.4f, h * 0.2f)
            close()
        }
        drawPath(path = blobPath, color = Lavender.copy(alpha = 0.35f))

        // Target / Mood Gauge Circle
        drawCircle(
            color = PrimaryPurple,
            radius = w * 0.28f,
            center = Offset(w * 0.5f, h * 0.45f),
            style = Stroke(width = 4.dp.toPx())
        )
        drawCircle(
            color = SecondaryMint,
            radius = w * 0.18f,
            center = Offset(w * 0.5f, h * 0.45f),
            style = Stroke(width = 3.dp.toPx())
        )
        drawCircle(
            color = HighlightYellow,
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.45f)
        )

        // Floating Happy Stars & Sparkles
        drawSparkle(Offset(w * 0.18f, h * 0.22f), PrimaryPurple)
        drawSparkle(Offset(w * 0.82f, h * 0.3f), SecondaryMint)
        drawSparkle(Offset(w * 0.75f, h * 0.78f), Lavender)
    }
}

/**
 * Screen 2: Relax & Recharge Meditation Illustration
 */
@Composable
fun RelaxationIllustration() {
    Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
        val w = size.width
        val h = size.height

        // Soothing Meditation Aura Rings
        drawCircle(
            color = SecondaryMint.copy(alpha = 0.25f),
            radius = w * 0.42f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        drawCircle(
            color = Lavender.copy(alpha = 0.4f),
            radius = w * 0.3f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Lotus Flower Petals
        val petalColor = PrimaryPurple
        val center = Offset(w * 0.5f, h * 0.52f)

        // Center Petal
        val centerPetal = Path().apply {
            moveTo(center.x, center.y - h * 0.25f)
            cubicTo(center.x + w * 0.12f, center.y - h * 0.12f, center.x + w * 0.08f, center.y, center.x, center.y)
            cubicTo(center.x - w * 0.08f, center.y, center.x - w * 0.12f, center.y - h * 0.12f, center.x, center.y - h * 0.25f)
        }
        drawPath(path = centerPetal, color = petalColor)

        // Left Petal
        val leftPetal = Path().apply {
            moveTo(center.x - w * 0.18f, center.y - h * 0.16f)
            cubicTo(center.x - w * 0.12f, center.y - h * 0.05f, center.x - w * 0.05f, center.y, center.x, center.y)
            cubicTo(center.x - w * 0.15f, center.y + h * 0.02f, center.x - w * 0.25f, center.y - h * 0.08f, center.x - w * 0.18f, center.y - h * 0.16f)
        }
        drawPath(path = leftPetal, color = SecondaryMint)

        // Right Petal
        val rightPetal = Path().apply {
            moveTo(center.x + w * 0.18f, center.y - h * 0.16f)
            cubicTo(center.x + w * 0.12f, center.y - h * 0.05f, center.x + w * 0.05f, center.y, center.x, center.y)
            cubicTo(center.x + w * 0.15f, center.y + h * 0.02f, center.x + w * 0.25f, center.y - h * 0.08f, center.x + w * 0.18f, center.y - h * 0.16f)
        }
        drawPath(path = rightPetal, color = SecondaryMint)

        // Floating Tea Cup / Mindfulness element
        drawCircle(
            color = HighlightYellow,
            radius = w * 0.06f,
            center = Offset(w * 0.78f, h * 0.75f)
        )
    }
}

/**
 * Screen 3: Study With Focus Illustration
 */
@Composable
fun StudyFocusIllustration() {
    Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
        val w = size.width
        val h = size.height

        // Open Book Base
        val leftPage = Path().apply {
            moveTo(w * 0.5f, h * 0.68f)
            cubicTo(w * 0.35f, h * 0.6f, w * 0.2f, h * 0.65f, w * 0.15f, h * 0.7f)
            lineTo(w * 0.15f, h * 0.48f)
            cubicTo(w * 0.25f, h * 0.43f, w * 0.4f, h * 0.48f, w * 0.5f, h * 0.52f)
            close()
        }
        drawPath(path = leftPage, color = PrimaryPurple)

        val rightPage = Path().apply {
            moveTo(w * 0.5f, h * 0.68f)
            cubicTo(w * 0.65f, h * 0.6f, w * 0.8f, h * 0.65f, w * 0.85f, h * 0.7f)
            lineTo(w * 0.85f, h * 0.48f)
            cubicTo(w * 0.75f, h * 0.43f, w * 0.6f, h * 0.48f, w * 0.5f, h * 0.52f)
            close()
        }
        drawPath(path = rightPage, color = SecondaryMint)

        // Floating Pomodoro Clock
        drawCircle(
            color = HighlightYellow,
            radius = w * 0.16f,
            center = Offset(w * 0.5f, h * 0.3f)
        )
        drawCircle(
            color = PrimaryPurple,
            radius = w * 0.16f,
            center = Offset(w * 0.5f, h * 0.3f),
            style = Stroke(width = 3.dp.toPx())
        )
        // Clock Hands
        drawLine(
            color = PrimaryPurple,
            start = Offset(w * 0.5f, h * 0.3f),
            end = Offset(w * 0.5f, h * 0.2f),
            strokeWidth = 3.dp.toPx()
        )
        drawLine(
            color = PrimaryPurple,
            start = Offset(w * 0.5f, h * 0.3f),
            end = Offset(w * 0.58f, h * 0.3f),
            strokeWidth = 3.dp.toPx()
        )
    }
}

/**
 * Screen 4: Get Support Illustration
 */
@Composable
fun WellnessSupportIllustration() {
    Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
        val w = size.width
        val h = size.height

        // Support Shield / Heart Bubble
        val bubbleRect = Size(w * 0.65f, h * 0.45f)
        drawRoundRect(
            color = Lavender.copy(alpha = 0.4f),
            topLeft = Offset(w * 0.175f, h * 0.22f),
            size = bubbleRect,
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
        )

        // Heart Icon in Center
        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.52f)
            cubicTo(w * 0.5f, h * 0.47f, w * 0.35f, h * 0.32f, w * 0.35f, h * 0.39f)
            cubicTo(w * 0.35f, h * 0.44f, w * 0.45f, h * 0.49f, w * 0.5f, h * 0.55f)
            cubicTo(w * 0.55f, h * 0.49f, w * 0.65f, h * 0.44f, w * 0.65f, h * 0.39f)
            cubicTo(w * 0.65f, h * 0.32f, w * 0.5f, h * 0.47f, w * 0.5f, h * 0.52f)
            close()
        }
        drawPath(path = heartPath, color = PrimaryPurple)

        // Small Sparkles
        drawSparkle(Offset(w * 0.2f, h * 0.72f), SecondaryMint)
        drawSparkle(Offset(w * 0.8f, h * 0.22f), HighlightYellow)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    color: Color
) {
    val size = 12.dp.toPx()
    drawLine(color, Offset(center.x - size, center.y), Offset(center.x + size, center.y), strokeWidth = 2.dp.toPx())
    drawLine(color, Offset(center.x, center.y - size), Offset(center.x, center.y + size), strokeWidth = 2.dp.toPx())
}
