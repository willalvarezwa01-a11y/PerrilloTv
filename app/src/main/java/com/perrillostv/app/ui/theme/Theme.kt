package com.perrillostv.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Midnight = Color(0xFF0B0A14)
val Ink = Color(0xFF141325)
val CardDark = Color(0xFF1C1A31)
val Coral = Color(0xFFFF6B57)
val CoralDeep = Color(0xFFE8483A)
val Teal = Color(0xFF33D6C0)
val Amber = Color(0xFFFFC24B)
val Cream = Color(0xFFFFF4E6)
val Muted = Color(0xFF9C97B5)
val LightBackground = Color(0xFFFFF7F1)

val AvatarPalette = listOf(
    Coral to Color(0xFFFF9D7A),
    Teal to Color(0xFF7CE8D8),
    Color(0xFF8B7CFF) to Color(0xFFC0B4FF),
    Amber to Color(0xFFFFE29B),
    Color(0xFFFF7EB6) to Color(0xFFFFB8D3),
    Color(0xFF6EC1FF) to Color(0xFFA9DCFF)
)

private val DarkColors = darkColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = CoralDeep,
    onPrimaryContainer = Cream,
    secondary = Teal,
    onSecondary = Midnight,
    tertiary = Amber,
    onTertiary = Midnight,
    background = Midnight,
    onBackground = Cream,
    surface = Ink,
    onSurface = Cream,
    surfaceVariant = CardDark,
    onSurfaceVariant = Muted,
    outline = Color(0xFF3A3556),
    error = Color(0xFFFF8A80)
)

private val LightColors = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    secondary = Color(0xFF0E8F7F),
    onSecondary = Color.White,
    tertiary = Color(0xFFB77900),
    background = LightBackground,
    onBackground = Color(0xFF201A2B),
    surface = Color.White,
    onSurface = Color(0xFF201A2B),
    surfaceVariant = Color(0xFFFFEDE3),
    onSurfaceVariant = Color(0xFF655C75),
    outline = Color(0xFFD8CCBF)
)

private val BaseTypography = Typography()

private val AppTypography = BaseTypography.copy(
    displaySmall = BaseTypography.displaySmall.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold
    ),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
    labelLarge = BaseTypography.labelLarge.copy(fontWeight = FontWeight.Bold)
)

@Composable
fun PerrillosTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
