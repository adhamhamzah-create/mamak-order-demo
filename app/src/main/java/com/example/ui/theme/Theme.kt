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

private val MamakLightColorScheme = lightColorScheme(
    primary = TehTarikAmber,
    onPrimary = Color.White,
    primaryContainer = TehTarikAmberLight,
    onPrimaryContainer = Color(0xFF421400),
    secondary = PandanGreen,
    onSecondary = Color.White,
    secondaryContainer = PandanGreenSoft,
    onSecondaryContainer = Color(0xFF0A331C),
    tertiary = TurmericGold,
    onTertiary = Color.White,
    tertiaryContainer = TurmericGoldSoft,
    onTertiaryContainer = Color(0xFF3E2200),
    error = SambalRed,
    onError = Color.White,
    errorContainer = SambalRedSoft,
    onErrorContainer = Color(0xFF4A0A05),
    background = WarmCream,
    onBackground = DeepKopi,
    surface = WarmCream,
    onSurface = DeepKopi,
    surfaceVariant = WarmCreamSurfaceHigh,
    onSurfaceVariant = KopiMuted,
    surfaceContainerLowest = ToastedCard,
    surfaceContainerLow = WarmCreamSurface,
    surfaceContainer = WarmCreamSurfaceHigh,
    surfaceContainerHigh = WarmCreamSurfaceHighest,
    surfaceContainerHighest = Color(0xFFE5C8AB),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
)

private val MamakDarkColorScheme = darkColorScheme(
    primary = WarmGlowAmber,
    onPrimary = Color(0xFF5A1C00),
    primaryContainer = WarmGlowAmberContainer,
    onPrimaryContainer = Color(0xFFFFDCC7),
    secondary = PandanGreenDark,
    onSecondary = Color(0xFF00391D),
    secondaryContainer = PandanGreenDarkContainer,
    onSecondaryContainer = Color(0xFFC2F5D3),
    tertiary = TurmericGoldDark,
    onTertiary = Color(0xFF462700),
    tertiaryContainer = TurmericGoldDarkContainer,
    onTertiaryContainer = Color(0xFFFFE5B8),
    error = SambalRedDark,
    onError = Color(0xFF690005),
    errorContainer = SambalRedDarkContainer,
    onErrorContainer = Color(0xFFFFDAD6),
    background = NightKopi,
    onBackground = NightInk,
    surface = NightKopi,
    onSurface = NightInk,
    surfaceVariant = NightKopiSurfaceHigh,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = Color(0xFF140D08),
    surfaceContainerLow = NightKopiSurface,
    surfaceContainer = NightKopiSurfaceHigh,
    surfaceContainerHigh = NightKopiSurfaceHighest,
    surfaceContainerHighest = Color(0xFF4A3324),
    outline = NightOutline,
    outlineVariant = Color(0xFF402F23),
)

val MamakShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MamakDarkColorScheme else MamakLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = MamakShapes,
        content = content,
    )
}
