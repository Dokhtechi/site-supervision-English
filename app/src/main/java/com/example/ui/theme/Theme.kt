package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SiteEngLightColorScheme = lightColorScheme(
    primary = BlueprintNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4F2),
    onPrimaryContainer = BlueprintNavy,
    secondary = SafetyAmber,
    onSecondary = Color.White,
    secondaryContainer = SafetyAmberSoft,
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = ComplianceTeal,
    onTertiary = Color.White,
    tertiaryContainer = ComplianceTealSoft,
    onTertiaryContainer = Color(0xFF042F2E),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonSoft,
    onErrorContainer = Color(0xFF7F1D1D),
    background = ConcreteWhite,
    onBackground = InkPrimary,
    surface = PaperWhite,
    onSurface = InkPrimary,
    surfaceVariant = SteelSurface,
    onSurfaceVariant = InkSecondary,
    outline = SteelOutline,
    outlineVariant = Color(0xFFDCE3EC)
)

private val SiteEngDarkColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = BlueprintNavy,
    primaryContainer = BlueprintNavyLight,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = SafetyAmberBright,
    onSecondary = Color(0xFF291400),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = Color(0xFFCCFBF1),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = Color(0xFFFEE2E2),
    background = DarkBlueprintBg,
    onBackground = DarkInkPrimary,
    surface = DarkBlueprintSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkBlueprintSurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBlueprintOutline,
    outlineVariant = Color(0xFF233952)
)

val SiteEngShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SiteEngTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SiteEngDarkColorScheme else SiteEngLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SiteEngTypography,
        shapes = SiteEngShapes,
        content = content
    )
}
