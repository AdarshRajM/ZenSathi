package com.example.studyzen.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studyzen.app.R
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme

/**
 * ZenSathi Logo Component.
 * Incorporates the brand logo image (R.drawable.logo), app title, and tagline.
 */
@Composable
fun ZenSathiLogo(
    modifier: Modifier = Modifier,
    logoSize: Dp = 110.dp,
    showText: Boolean = true,
    showTagline: Boolean = true,
    textColor: Color = MaterialTheme.colorScheme.onBackground,
    taglineColor: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Styled Logo Container with soft background glow & border
        Box(
            modifier = Modifier
                .shadow(elevation = 12.dp, shape = CircleShape, spotColor = PrimaryPurple)
                .size(logoSize)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(PrimaryPurple, SecondaryMint, Lavender, PrimaryPurple)
                    ),
                    shape = CircleShape
                )
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.zenlogo),
                contentDescription = "ZenSathi Logo - Lotus, Open Book, and Mindfulness",
                modifier = Modifier.size(logoSize * 0.75f),
                contentScale = ContentScale.Fit
            )
        }

        if (showText) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ZenSathi",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                ),
                textAlign = TextAlign.Center
            )
        }

        if (showTagline) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Study Better. Feel Better.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = taglineColor,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ZenSathiLogoPreview() {
    ZenSathiTheme {
        Box(
            modifier = Modifier
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            ZenSathiLogo()
        }
    }
}
