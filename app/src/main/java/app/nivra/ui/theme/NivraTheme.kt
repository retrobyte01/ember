package app.nivra.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.nivra.domain.model.AppCurrency
import app.nivra.domain.model.AppTheme
import dev.chrisbanes.haze.HazeState

val LocalNivraTheme = staticCompositionLocalOf { NivraTerminalSpec }
val LocalNivraCurrency = staticCompositionLocalOf { AppCurrency.INR }
val LocalNivraHazeState = staticCompositionLocalOf<HazeState?> { null }

object Nivra {
    val spec: NivraThemeSpec
        @Composable
        @ReadOnlyComposable
        get() = LocalNivraTheme.current

    val colors: NivraColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNivraTheme.current.colors

    val currency: AppCurrency
        @Composable
        @ReadOnlyComposable
        get() = LocalNivraCurrency.current

    val hazeState: HazeState?
        @Composable
        @ReadOnlyComposable
        get() = LocalNivraHazeState.current
}

private fun buildTypography(isExpressive: Boolean, isGlass: Boolean): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = when {
            isExpressive -> 46.sp
            isGlass -> 46.sp
            else -> 40.sp
        },
        lineHeight = 52.sp,
        letterSpacing = if (isGlass) (-1.4).sp else (-1.1).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = InterFont,
        fontWeight = if (isExpressive || isGlass) FontWeight.Bold else FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = if (isExpressive || isGlass) InterFont else JetBrainsMonoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = if (isExpressive || isGlass) 0.3.sp else 0.8.sp
    )
)

@Composable
fun NivraTheme(
    theme: AppTheme,
    currency: AppCurrency = AppCurrency.INR,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val target = themeSpecFor(theme, context = context, darkTheme = systemDark)
    val animSpec = tween<Color>(durationMillis = 280)
    val hazeState = remember { HazeState() }

    val animatedColors = target.colors.copy(
        background = animateColorAsState(target.colors.background, animSpec, label = "bg").value,
        chromeBackground = animateColorAsState(target.colors.chromeBackground, animSpec, label = "chrome").value,
        surface = animateColorAsState(target.colors.surface, animSpec, label = "surface").value,
        surfaceElevated = animateColorAsState(target.colors.surfaceElevated, animSpec, label = "elev").value,
        surfaceSubtle = animateColorAsState(target.colors.surfaceSubtle, animSpec, label = "subtle").value,
        border = animateColorAsState(target.colors.border, animSpec, label = "border").value,
        primary = animateColorAsState(target.colors.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(target.colors.onPrimary, animSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.colors.primaryContainer, animSpec, label = "pCont").value,
        onPrimaryContainer = animateColorAsState(target.colors.onPrimaryContainer, animSpec, label = "opCont").value,
        secondary = animateColorAsState(target.colors.secondary, animSpec, label = "secondary").value,
        secondaryContainer = animateColorAsState(target.colors.secondaryContainer, animSpec, label = "sCont").value,
        onSecondaryContainer = animateColorAsState(target.colors.onSecondaryContainer, animSpec, label = "osCont").value,
        tertiary = animateColorAsState(target.colors.tertiary, animSpec, label = "tertiary").value,
        tertiaryContainer = animateColorAsState(target.colors.tertiaryContainer, animSpec, label = "tCont").value,
        onTertiaryContainer = animateColorAsState(target.colors.onTertiaryContainer, animSpec, label = "otCont").value,
        textPrimary = animateColorAsState(target.colors.textPrimary, animSpec, label = "tp").value,
        textSecondary = animateColorAsState(target.colors.textSecondary, animSpec, label = "ts").value,
        textMuted = animateColorAsState(target.colors.textMuted, animSpec, label = "tm").value
    )

    val spec = target.copy(colors = animatedColors)

    val m3Scheme = if (spec.isLightAppearance) {
        lightColorScheme(
            primary = animatedColors.primary,
            onPrimary = animatedColors.onPrimary,
            primaryContainer = animatedColors.primaryContainer,
            onPrimaryContainer = animatedColors.onPrimaryContainer,
            secondary = animatedColors.secondary,
            onSecondary = animatedColors.onSecondary,
            secondaryContainer = animatedColors.secondaryContainer,
            onSecondaryContainer = animatedColors.onSecondaryContainer,
            tertiary = animatedColors.tertiary,
            tertiaryContainer = animatedColors.tertiaryContainer,
            onTertiaryContainer = animatedColors.onTertiaryContainer,
            background = animatedColors.background,
            onBackground = animatedColors.textPrimary,
            surface = animatedColors.surface,
            onSurface = animatedColors.textPrimary,
            surfaceVariant = animatedColors.surfaceElevated,
            onSurfaceVariant = animatedColors.textSecondary,
            outline = animatedColors.border,
            error = animatedColors.expense
        )
    } else {
        darkColorScheme(
            primary = animatedColors.primary,
            onPrimary = animatedColors.onPrimary,
            primaryContainer = animatedColors.primaryContainer,
            onPrimaryContainer = animatedColors.onPrimaryContainer,
            secondary = animatedColors.secondary,
            onSecondary = animatedColors.onSecondary,
            secondaryContainer = animatedColors.secondaryContainer,
            onSecondaryContainer = animatedColors.onSecondaryContainer,
            tertiary = animatedColors.tertiary,
            tertiaryContainer = animatedColors.tertiaryContainer,
            onTertiaryContainer = animatedColors.onTertiaryContainer,
            background = animatedColors.background,
            onBackground = animatedColors.textPrimary,
            surface = animatedColors.surface,
            onSurface = animatedColors.textPrimary,
            surfaceVariant = animatedColors.surfaceElevated,
            onSurfaceVariant = animatedColors.textSecondary,
            outline = animatedColors.border,
            error = animatedColors.expense
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape(spec.chipRadius),
        medium = RoundedCornerShape(spec.cardRadius),
        large = RoundedCornerShape(spec.cardRadius)
    )

    CompositionLocalProvider(
        LocalNivraTheme provides spec,
        LocalNivraCurrency provides currency,
        LocalNivraHazeState provides hazeState
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = buildTypography(spec.isExpressive, spec.useGlassBackdrop),
            shapes = shapes,
            content = content
        )
    }
}
