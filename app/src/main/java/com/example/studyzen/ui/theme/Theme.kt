package com.example.studyzen.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = White,
    primaryContainer = Lavender,
    onPrimaryContainer = TextDark,
    secondary = SecondaryMint,
    onSecondary = White,
    secondaryContainer = HighlightYellow,
    onSecondaryContainer = TextDark,
    tertiary = Lavender,
    onTertiary = TextDark,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFEFEFFD),
    onSurfaceVariant = TextDarkSecondary,
    outline = CardBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryPurpleDark,
    onPrimary = TextDark,
    primaryContainer = PrimaryPurple,
    onPrimaryContainer = White,
    secondary = SecondaryMintDark,
    onSecondary = TextDark,
    secondaryContainer = SecondaryMint,
    onSecondaryContainer = White,
    tertiary = LavenderDark,
    onTertiary = TextDark,
    background = BackgroundDark,
    onBackground = TextLight,
    surface = SurfaceDark,
    onSurface = TextLight,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextLightSecondary,
    outline = CardBorderDark
)

@Composable
fun ZenSathiTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZenSathiTypography,
        shapes = ZenSathiShapes,
        content = content
    )
}
