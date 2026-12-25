package app.nivra.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.nivra.R
import app.nivra.domain.model.AppTheme

val InterFont = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val JetBrainsMonoFont = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

val SilkscreenFont = FontFamily(
    Font(R.font.silkscreen_regular, FontWeight.Normal),
    Font(R.font.silkscreen_bold, FontWeight.Bold)
)

@Immutable
data class NivraColors(
    val background: Color,
    val chromeBackground: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val borderStrong: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val income: Color,
    val expense: Color,
    val owedToMe: Color,
    val iOwe: Color,
    val warning: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

@Immutable
data class NivraThemeSpec(
    val theme: AppTheme,
    val colors: NivraColors,
    val isLightAppearance: Boolean,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val chipRadius: Dp,
    val fabRadius: Dp,
    val navPillRadius: Dp,
    val borderWidth: Dp,
    val usePixelIcons: Boolean,
    val usePixelBrandFont: Boolean,
    val isExpressive: Boolean,
    val isClaudeCode: Boolean = false
)

val NivraTerminalSpec = NivraThemeSpec(
    theme = AppTheme.NIVRA_TERMINAL,
    colors = NivraColors(
        background = Color(0xFF070B0E),
        chromeBackground = Color(0xFF090E13),
        surface = Color(0xFF10161D),
        surfaceElevated = Color(0xFF171F28),
        surfaceSubtle = Color(0xFF0C1117),
        border = Color(0xFF212B36),
        borderStrong = Color(0xFF2F3C4B),
        primary = Color(0xFFC8FF00),
        onPrimary = Color(0xFF070B0E),
        primaryContainer = Color(0xFF1E2908),
        onPrimaryContainer = Color(0xFFC8FF00),
        secondary = Color(0xFF24D4FF),
        onSecondary = Color(0xFF070B0E),
        secondaryContainer = Color(0xFF0E2630),
        onSecondaryContainer = Color(0xFF7CE8FF),
        tertiary = Color(0xFFFFB020),
        tertiaryContainer = Color(0xFF2C200A),
        onTertiaryContainer = Color(0xFFFFD37A),
        income = Color(0xFFB8F200),
        expense = Color(0xFFFF5C6C),
        owedToMe = Color(0xFF24D4FF),
        iOwe = Color(0xFFFFB020),
        warning = Color(0xFFFFB020),
        textPrimary = Color(0xFFF2F6FA),
        textSecondary = Color(0xFF8C98A6),
        textMuted = Color(0xFF5D6A78)
    ),
    isLightAppearance = false,
    cardRadius = 16.dp,
    buttonRadius = 14.dp,
    chipRadius = 10.dp,
    fabRadius = 16.dp,
    navPillRadius = 11.dp,
    borderWidth = 1.dp,
    usePixelIcons = true,
    usePixelBrandFont = true,
    isExpressive = false
)

// Anthropic Claude Code CLI aesthetic: warm charcoal, slate gray & terracotta orange (#D97757)
val ClaudeCodeSpec = NivraThemeSpec(
    theme = AppTheme.CLAUDE_CODE,
    colors = NivraColors(
        background = Color(0xFF141413),
        chromeBackground = Color(0xFF1A1917),
        surface = Color(0xFF1E1D1B),
        surfaceElevated = Color(0xFF282623),
        surfaceSubtle = Color(0xFF171614),
        border = Color(0xFF33302B),
        borderStrong = Color(0xFF47423B),
        primary = Color(0xFFD97757),
        onPrimary = Color(0xFF141413),
        primaryContainer = Color(0xFF362119),
        onPrimaryContainer = Color(0xFFF5A98D),
        secondary = Color(0xFFE7A274),
        onSecondary = Color(0xFF141413),
        secondaryContainer = Color(0xFF2F251E),
        onSecondaryContainer = Color(0xFFF2C3A3),
        tertiary = Color(0xFF84B6E0),
        tertiaryContainer = Color(0xFF1E2A36),
        onTertiaryContainer = Color(0xFFAED3F2),
        income = Color(0xFF6BCB84),
        expense = Color(0xFFF06D6D),
        owedToMe = Color(0xFF84B6E0),
        iOwe = Color(0xFFE6AC56),
        warning = Color(0xFFE6AC56),
        textPrimary = Color(0xFFF4F1EA),
        textSecondary = Color(0xFFA8A298),
        textMuted = Color(0xFF767067)
    ),
    isLightAppearance = false,
    cardRadius = 14.dp,
    buttonRadius = 12.dp,
    chipRadius = 9.dp,
    fabRadius = 15.dp,
    navPillRadius = 10.dp,
    borderWidth = 1.dp,
    usePixelIcons = true,
    usePixelBrandFont = false,
    isExpressive = false,
    isClaudeCode = true
)

private val ExpressiveLightFallback = NivraColors(
    background = Color(0xFFF4F1FA),
    chromeBackground = Color(0xFFECE7F6),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE7E0F4),
    surfaceSubtle = Color(0xFFF0ECF8),
    border = Color(0xFFDAD2E8),
    borderStrong = Color(0xFFBFB3D6),
    primary = Color(0xFF5B3FD0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4D9FF),
    onPrimaryContainer = Color(0xFF22005D),
    secondary = Color(0xFF006B5E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFA7F2E3),
    onSecondaryContainer = Color(0xFF00201B),
    tertiary = Color(0xFF9F3562),
    tertiaryContainer = Color(0xFFFFD8E6),
    onTertiaryContainer = Color(0xFF3E001E),
    income = Color(0xFF0B7A4A),
    expense = Color(0xFFBA2B43),
    owedToMe = Color(0xFF006B5E),
    iOwe = Color(0xFF9F4D00),
    warning = Color(0xFFB35C00),
    textPrimary = Color(0xFF1B1824),
    textSecondary = Color(0xFF4B445A),
    textMuted = Color(0xFF706782)
)

private val ExpressiveDarkFallback = NivraColors(
    background = Color(0xFF13111A),
    chromeBackground = Color(0xFF1C1826),
    surface = Color(0xFF1F1B2B),
    surfaceElevated = Color(0xFF2A243A),
    surfaceSubtle = Color(0xFF181522),
    border = Color(0xFF38314A),
    borderStrong = Color(0xFF4C4363),
    primary = Color(0xFFCFBDFF),
    onPrimary = Color(0xFF310085),
    primaryContainer = Color(0xFF4629B0),
    onPrimaryContainer = Color(0xFFEBDCFF),
    secondary = Color(0xFF7DD8C6),
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF005046),
    onSecondaryContainer = Color(0xFFA4F5E5),
    tertiary = Color(0xFFFFB0CE),
    tertiaryContainer = Color(0xFF7E1D49),
    onTertiaryContainer = Color(0xFFFFD8E6),
    income = Color(0xFF6CE5A6),
    expense = Color(0xFFFF8997),
    owedToMe = Color(0xFF7DD8C6),
    iOwe = Color(0xFFFFB86B),
    warning = Color(0xFFFFB86B),
    textPrimary = Color(0xFFF3EFFA),
    textSecondary = Color(0xFFC5BBD6),
    textMuted = Color(0xFF9186A6)
)

fun buildMaterialExpressiveSpec(
    context: Context?,
    darkTheme: Boolean
): NivraThemeSpec {
    val colors = if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dyn = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        val isLight = dyn.background.luminance() > 0.45f
        NivraColors(
            background = dyn.surfaceContainerLowest.let { if (isLight) dyn.surfaceContainer else it },
            chromeBackground = dyn.surfaceContainerHigh,
            surface = if (isLight) dyn.surfaceContainerLowest else dyn.surfaceContainer,
            surfaceElevated = dyn.surfaceContainerHighest,
            surfaceSubtle = dyn.surfaceContainerLow,
            border = dyn.outlineVariant,
            borderStrong = dyn.outline,
            primary = dyn.primary,
            onPrimary = dyn.onPrimary,
            primaryContainer = dyn.primaryContainer,
            onPrimaryContainer = dyn.onPrimaryContainer,
            secondary = dyn.secondary,
            onSecondary = dyn.onSecondary,
            secondaryContainer = dyn.secondaryContainer,
            onSecondaryContainer = dyn.onSecondaryContainer,
            tertiary = dyn.tertiary,
            tertiaryContainer = dyn.tertiaryContainer,
            onTertiaryContainer = dyn.onTertiaryContainer,
            income = if (isLight) Color(0xFF0E7A45) else Color(0xFF6EE7A8),
            expense = if (isLight) Color(0xFFBA2B43) else Color(0xFFFF8A98),
            owedToMe = dyn.secondary,
            iOwe = if (isLight) Color(0xFFA04E00) else Color(0xFFFFBA6A),
            warning = if (isLight) Color(0xFFB35C00) else Color(0xFFFFBA6A),
            textPrimary = dyn.onSurface,
            textSecondary = dyn.onSurfaceVariant,
            textMuted = dyn.onSurfaceVariant.copy(alpha = 0.72f)
        )
    } else {
        if (darkTheme) ExpressiveDarkFallback else ExpressiveLightFallback
    }

    return NivraThemeSpec(
        theme = AppTheme.MATERIAL_EXPRESSIVE,
        colors = colors,
        isLightAppearance = !darkTheme,
        cardRadius = 24.dp,
        buttonRadius = 999.dp,
        chipRadius = 999.dp,
        fabRadius = 20.dp,
        navPillRadius = 999.dp,
        borderWidth = 0.dp,
        usePixelIcons = false,
        usePixelBrandFont = false,
        isExpressive = true
    )
}

fun themeSpecFor(
    theme: AppTheme,
    context: Context? = null,
    darkTheme: Boolean = false
): NivraThemeSpec = when (theme) {
    AppTheme.NIVRA_TERMINAL -> NivraTerminalSpec
    AppTheme.CLAUDE_CODE -> ClaudeCodeSpec
    AppTheme.MATERIAL_EXPRESSIVE -> buildMaterialExpressiveSpec(context, darkTheme)
}
