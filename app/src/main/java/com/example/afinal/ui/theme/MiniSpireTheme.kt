package com.example.afinal.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.afinal.R

// Approved Figma & Aseprite Palette
val StoneBg = Color(0xFF171F2B)
val StoneSurface = Color(0xFF212C3D)
val StoneBorder = Color(0xFF394A63)
val EnergyMint = Color(0xFF75CEB8)
val GoldAccent = Color(0xFFE9B96F)
val AttackCoral = Color(0xFFEF8273)
val SkillSky = Color(0xFF87BDF7)
val PowerViolet = Color(0xFFC4A2ED)
val TextLight = Color(0xFFF2F5F8)
val TextMuted = Color(0xFFA6B6C9)

val PixelDisplayFont = FontFamily(
    Font(R.font.pixel_font)
)

val PixelBodyFont = FontFamily(
    Font(R.font.galmuri11)
)

val PixelCompactFont = FontFamily(
    Font(R.font.galmuri9)
)

val PixelFontFamily = PixelBodyFont

private val DefaultTypography = Typography()
private val MiniSpireTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = PixelDisplayFont),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = PixelDisplayFont),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = PixelDisplayFont),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = PixelDisplayFont),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = PixelDisplayFont),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = PixelDisplayFont),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = PixelDisplayFont),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = PixelBodyFont),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = PixelBodyFont),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = PixelBodyFont),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = PixelBodyFont),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = PixelCompactFont),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = PixelBodyFont),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = PixelBodyFont),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = PixelCompactFont)
)

private val MiniSpireColorScheme = darkColorScheme(
    primary = EnergyMint,
    secondary = GoldAccent,
    tertiary = PowerViolet,
    background = StoneBg,
    surface = StoneSurface,
    onPrimary = StoneBg,
    onSecondary = StoneBg,
    onBackground = TextLight,
    onSurface = TextLight
)

@Composable
fun MiniSpireTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MiniSpireColorScheme,
        typography = MiniSpireTypography,
        content = content
    )
}
