package com.example.studyzen.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.ui.theme.SecondaryMint
import java.util.Locale

/**
 * Ticked Radial Circular Dial Timer Component matching design reference image.
 */
@Composable
fun PomodoroDialTimer(
    totalSeconds: Int,
    remainingSeconds: Int,
    sessionLabel: String,
    modifier: Modifier = Modifier,
    activeColor: Color = SecondaryMint,
    inactiveColor: Color = SecondaryMint.copy(alpha = 0.2f),
    size: Dp = 270.dp
) {
    val progressFraction = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "DialProgress"
    )

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Ticked Dial Canvas (60 Radial Tick Pills)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w * 0.5f, h * 0.5f)
            val radius = w * 0.44f

            val totalTicks = 60
            val activeTicksCount = (totalTicks * animatedProgress).toInt()

            val tickWidth = 5.dp.toPx()
            val tickHeight = 22.dp.toPx()

            for (i in 0 until totalTicks) {
                val angle = (i * 360f / totalTicks) - 90f
                val isTickActive = i <= activeTicksCount

                val tickColor = if (isTickActive) activeColor else inactiveColor

                rotate(degrees = angle + 90f, pivot = center) {
                    drawRoundRect(
                        color = tickColor,
                        topLeft = Offset(center.x - tickWidth / 2f, center.y - radius),
                        size = Size(tickWidth, tickHeight),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }
        }

        // Center Digital Countdown & Mode Description Text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = timeFormatted,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = sessionLabel,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
