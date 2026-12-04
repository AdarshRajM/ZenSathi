package com.example.studyzen.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.model.BreathingPhase
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint

/**
 * Advanced Interactive Breathing Circle Component matching design reference image.
 */
@Composable
fun BreathingCircle(
    phase: BreathingPhase,
    progress: Float,
    timeRemainingSeconds: Int,
    modifier: Modifier = Modifier,
    size: Dp = 260.dp
) {
    // Smooth animated scale for breathing expansion
    val animatedScale by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "BreathingScale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer Arc Ring with Ticks (Matching Reference Image)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w * 0.5f, h * 0.5f)
            val radius = w * 0.46f

            // Outer Ring Circle
            drawCircle(
                color = PrimaryPurple.copy(alpha = 0.25f),
                radius = radius,
                center = center,
                style = Stroke(width = 6.dp.toPx())
            )

            // Progress Arc Stroke
            val sweepAngle = 360f * (1f - (timeRemainingSeconds % 60) / 60f)
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(PrimaryPurple, SecondaryMint, Lavender, PrimaryPurple)
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx())
            )

            // White Marker Dots on Ring Bounds
            val angles = listOf(-90f, 30f, 150f)
            angles.forEach { angle ->
                val rad = Math.toRadians(angle.toDouble())
                val dotX = center.x + radius * Math.cos(rad).toFloat()
                val dotY = center.y + radius * Math.sin(rad).toFloat()
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }
        }

        // Inner Pulsing Animated Circle
        Box(
            modifier = Modifier
                .size(size * 0.76f)
                .scale(animatedScale)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PrimaryPurple,
                            PrimaryPurple.copy(alpha = 0.85f),
                            Lavender
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = when (phase) {
                        BreathingPhase.INHALE -> "breathe in"
                        BreathingPhase.HOLD_IN -> "hold"
                        BreathingPhase.EXHALE -> "breathe out"
                        BreathingPhase.HOLD_OUT -> "rest"
                        BreathingPhase.COMPLETED -> "peace 🌸"
                        BreathingPhase.IDLE -> "ready"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Light,
                        fontSize = 26.sp,
                        letterSpacing = 1.sp
                    ),
                    textAlign = TextAlign.Center
                )

                if (phase != BreathingPhase.IDLE && phase != BreathingPhase.COMPLETED) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${timeRemainingSeconds}s",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
