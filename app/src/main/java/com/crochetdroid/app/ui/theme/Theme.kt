package com.crochetdroid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Terracotta = Color(0xFFC4623F)
val TerracottaDark = Color(0xFF9C4729)
val TerracottaSoft = Color(0xFFF6DFD5)
val Sage = Color(0xFF557559)
val SageSoft = Color(0xFFDDE8DE)
val Ochre = Color(0xFFC98A2E)
val LinenBg = Color(0xFFFBF7F0)
val LinenSurface = Color(0xFFF3ECE1)
val LinenSurfaceHigh = Color(0xFFEAE0D2)
val InkDark = Color(0xFF2B2623)
val InkMuted = Color(0xFF6D625A)

val CharcoalBg = Color(0xFF191614)
val CharcoalSurface = Color(0xFF25201D)
val CharcoalSurfaceHigh = Color(0xFF322C28)
val TerracottaLight = Color(0xFFEB9272)
val SageLight = Color(0xFF9AC09E)
val CreamText = Color(0xFFF4EDE3)
val CreamMuted = Color(0xFFB7ABA0)

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = TerracottaSoft,
    onPrimaryContainer = TerracottaDark,
    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = SageSoft,
    onSecondaryContainer = Color(0xFF223B26),
    tertiary = Ochre,
    onTertiary = Color.White,
    background = LinenBg,
    onBackground = InkDark,
    surface = LinenBg,
    onSurface = InkDark,
    surfaceVariant = LinenSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F1E7),
    surfaceContainer = LinenSurface,
    surfaceContainerHigh = LinenSurfaceHigh,
    outline = Color(0xFFD4C7B7),
    outlineVariant = Color(0xFFE5DACB)
)

private val DarkColors = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3C1609),
    primaryContainer = Color(0xFF5C2816),
    onPrimaryContainer = TerracottaSoft,
    secondary = SageLight,
    onSecondary = Color(0xFF162B19),
    secondaryContainer = Color(0xFF2C4230),
    onSecondaryContainer = SageSoft,
    tertiary = Color(0xFFE5B466),
    onTertiary = Color(0xFF3B2605),
    background = CharcoalBg,
    onBackground = CreamText,
    surface = CharcoalBg,
    onSurface = CreamText,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = CreamMuted,
    surfaceContainerLowest = Color(0xFF13110F),
    surfaceContainerLow = Color(0xFF1F1B19),
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalSurfaceHigh,
    outline = Color(0xFF514740),
    outlineVariant = Color(0xFF3A332E)
)

private val CrochetTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun CrochetDroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CrochetTypography,
        content = content
    )
}
