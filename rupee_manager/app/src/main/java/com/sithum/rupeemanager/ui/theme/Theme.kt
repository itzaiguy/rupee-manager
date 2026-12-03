package com.sithum.rupeemanager.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The app's two hand-designed color schemes. Plain functions (not @Composable) so they're reusable anywhere. */
fun rupeeDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkSurfaceContainerHigh,
    onPrimaryContainer = DarkPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSurfaceContainerHigh,
    onSecondaryContainer = DarkOnBackground,
    tertiary = SavingsGold,
    onTertiary = Color(0xFF241A00),
    tertiaryContainer = Color(0xFF3A2D08),
    onTertiaryContainer = SavingsGold,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    error = ExpenseColor,
    onError = Color(0xFF2A0A0A),
    errorContainer = Color(0xFF4A1414),
    onErrorContainer = ExpenseColor
)

fun rupeeLightColorScheme(): ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightSecondary,
    onPrimaryContainer = Color(0xFF16305F),
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondary,
    onSecondaryContainer = LightOnSecondary,
    tertiary = SavingsGoldDim,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE9C2),
    onTertiaryContainer = Color(0xFF4A3400),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    error = Color(0xFFD6394A),
    onError = Color.White,
    errorContainer = Color(0xFFFBDADD),
    onErrorContainer = Color(0xFF680C18)
)

/**
 * A more expressive shape ladder than Material3's defaults: a gentle climb from chip-sized
 * corners up to the big, soft hero-card radius, so different container types read as distinct
 * "weights" rather than one uniform rounding applied everywhere.
 */
val RupeeShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val RupeeTypography = Typography().let { base ->
    base.copy(
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold)
    )
}

/** A big, bold display style reserved for hero money figures (the available balance, totals). */
val MoneyDisplayStyle: TextStyle
    @Composable get() = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)

/** Shared motion tokens so every screen animates with the same "feel". */
object RupeeMotion {
    val EnterFade = tween<Float>(260, easing = FastOutSlowInEasing)
    val NumberCountUp = tween<Float>(650, easing = FastOutSlowInEasing)
    val Snappy = tween<Float>(180, easing = FastOutSlowInEasing)
}
