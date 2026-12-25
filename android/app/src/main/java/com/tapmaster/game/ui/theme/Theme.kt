package com.tapmaster.game.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TapMasterColors {
    val Background = Color(0xFF0B1220)
    val HeaderBackground = Color(0xE60B1220) // 90% opacity
    val CardSurface = Color(0xF2111A2E) // 95% opacity
    val CardBorder = Color(0x1AFFFFFF) // white / 10%
    val Hairline = Color(0x14FFFFFF) // white / 8%
    val SubtleSurface = Color(0x0FFFFFFF) // white / 6%
    val SubtleSurfaceAlt = Color(0x05FFFFFF) // white / 2%
    val TrackSurface = Color(0x14FFFFFF) // white / 8%
    val HoverOverlay = Color(0x14FFFFFF)

    val Coral = Color(0xFFFF5A36)
    val CoralPressed = Color(0xFFFF6D4C)
    val UrgentRed = Color(0xFFFF6B4A)
    val UrgentLabel = Color(0xFFFF8A70)
    val SkyProgress = Color(0xFF0EA5E9)
    val SkyStreak = Color(0xFF7DD3FC)
    val AmberGold = Color(0xFFF59E0B)
    val AmberText = Color(0xFFFCD34D)
    val MissFlashRed = Color(0xFFEF4444)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextOffWhite = Color(0xFFF8FAFC)
    val TextSlate200 = Color(0xFFE2E8F0)
    val TextSlate300 = Color(0xFFCBD5E1)
    val TextSlate400 = Color(0xFF94A3B8)
}

private val TapMasterColorScheme = darkColorScheme(
    primary = TapMasterColors.Coral,
    onPrimary = TapMasterColors.TextPrimary,
    secondary = TapMasterColors.SkyProgress,
    onSecondary = TapMasterColors.TextPrimary,
    background = TapMasterColors.Background,
    onBackground = TapMasterColors.TextOffWhite,
    surface = TapMasterColors.CardSurface,
    onSurface = TapMasterColors.TextOffWhite,
)

private val TapMasterTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 52.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.5).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        letterSpacing = (-0.36).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
    ),
)

@Composable
fun TapMasterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TapMasterColorScheme,
        typography = TapMasterTypography,
        content = content,
    )
}

/**
 * Replicates the web `.game-arena-grid` layered radial glows and 28dp dot pattern.
 */
@Composable
fun ArenaGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TapMasterColors.Background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top sky radial glow at (50%, 0%)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x1F0EA5E9), // rgba(14, 165, 233, 0.12)
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = maxOf(size.width, size.height) * 0.58f,
                ),
                center = Offset(size.width * 0.5f, 0f),
                radius = maxOf(size.width, size.height) * 0.58f,
            )

            // Bottom-right coral radial glow at (85%, 95%)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x14FF5A36), // rgba(255, 90, 54, 0.08)
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.95f),
                    radius = maxOf(size.width, size.height) * 0.52f,
                ),
                center = Offset(size.width * 0.85f, size.height * 0.95f),
                radius = maxOf(size.width, size.height) * 0.52f,
            )

            // 28dp dot matrix pattern
            val stepPx = 28.dp.toPx()
            val dotRadius = 1.dp.toPx()
            val dotColor = Color(0x2194A3B8) // rgba(148, 163, 184, 0.13)
            var y = stepPx * 0.5f
            while (y < size.height) {
                var x = stepPx * 0.5f
                while (x < size.width) {
                    drawCircle(
                        color = dotColor,
                        radius = dotRadius,
                        center = Offset(x, y),
                    )
                    x += stepPx
                }
                y += stepPx
            }
        }
        content()
    }
}
