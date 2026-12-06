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
    primary = Color(0xFF384CF0),
    onPrimary = Color.White,
    primaryContainer = VibrantIndigoSoft,
    onPrimaryContainer = Color(0xFF1E298A),
    secondary = SafetyAmber,
    onSecondary = Color.White,
    secondaryContainer = SafetyAmberSoft,
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = ComplianceTeal,
    onTertiary = Color.White,
    tertiaryContainer = ComplianceTealSoft,
    onTertiaryContainer = Color(0xFF064E3B),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonSoft,
    onErrorContainer = Color(0xFF881337),
    background = ConcreteWhite,
    onBackground = InkPrimary,
    surface = PaperWhite,
    onSurface = InkPrimary,
    surfaceVariant = SteelSurface,
    onSurfaceVariant = InkSecondary,
    outline = SteelOutline,
    outlineVariant = Color(0xFFD9E1FF),
    inverseSurface = Color(0xFF1E2656),
    inverseOnSurface = Color(0xFFF4F6FF)
)

private val SiteEngDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FA2FF),
    onPrimary = Color(0xFF0E1866),
    primaryContainer = Color(0xFF28358A),
    onPrimaryContainer = Color(0xFFE5EAFF),
    secondary = Color(0xFFFFB067),
    onSecondary = Color(0xFF471B00),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = Color(0xFFFFE4C4),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF023324),
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = Color(0xFFD1FAE5),
    error = Color(0xFFFDA4AF),
    onError = Color(0xFF4C0519),
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = Color(0xFFFFE4E6),
    background = DarkBlueprintBg,
    onBackground = DarkInkPrimary,
    surface = DarkBlueprintSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkBlueprintSurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBlueprintOutline,
    outlineVariant = Color(0xFF2B386B),
    inverseSurface = Color(0xFFEAEFFF),
    inverseOnSurface = Color(0xFF141B38)
)

val SiteEngShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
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
