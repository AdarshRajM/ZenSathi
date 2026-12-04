package com.example.studyzen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint

/**
 * Avatar badge displaying student initials or profile icon.
 */
@Composable
fun StudentAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val initials = name.trim().split(" ")
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .take(2)
        .joinToString("")
        .ifEmpty { "SZ" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PrimaryPurple),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.38f).sp
            )
        )
    }
}

/**
 * Custom 3D Mindful Brain Graphic component matching the design specification image.
 */
@Composable
fun MindfulBrainGraphic(
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w * 0.5f, h * 0.5f)

            // Outer Aura Glow Rings
            drawCircle(
                color = Lavender.copy(alpha = 0.25f),
                radius = w * 0.48f,
                center = center
            )
            drawCircle(
                color = SecondaryMint.copy(alpha = 0.3f),
                radius = w * 0.38f,
                center = center
            )

            // Left Brain Hemisphere
            val leftHemisphere = Path().apply {
                moveTo(w * 0.48f, h * 0.2f)
                cubicTo(w * 0.25f, h * 0.2f, w * 0.15f, h * 0.45f, w * 0.2f, h * 0.65f)
                cubicTo(w * 0.25f, h * 0.8f, w * 0.45f, h * 0.82f, w * 0.48f, h * 0.78f)
                close()
            }
            drawPath(path = leftHemisphere, color = PrimaryPurple)

            // Right Brain Hemisphere
            val rightHemisphere = Path().apply {
                moveTo(w * 0.52f, h * 0.2f)
                cubicTo(w * 0.75f, h * 0.2f, w * 0.85f, h * 0.45f, w * 0.8f, h * 0.65f)
                cubicTo(w * 0.75f, h * 0.8f, w * 0.55f, h * 0.82f, w * 0.52f, h * 0.78f)
                close()
            }
            drawPath(path = rightHemisphere, color = Lavender)

            // Brain Folds & Synapse Lines
            drawCircle(
                color = HighlightYellow,
                radius = w * 0.04f,
                center = Offset(w * 0.35f, h * 0.45f)
            )
            drawCircle(
                color = SecondaryMint,
                radius = w * 0.04f,
                center = Offset(w * 0.65f, h * 0.5f)
            )

            // Connecting Pulsing Node Line
            drawLine(
                color = Color.White,
                start = Offset(w * 0.35f, h * 0.45f),
                end = Offset(w * 0.65f, h * 0.5f),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
