package io.legado.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/**
 * 氢阅读主题解析后的运行时快照。
 */
@Immutable
data class LegadoThemeMode(
    val colorScheme: ColorScheme,
    val hyperColors: HyperColors,
    val isDark: Boolean,
    val seedColor: Color,
    val useDynamicColor: Boolean = false,
    val composeEngine: ComposeEngine = ComposeEngine.Material,
)

/**
 * 氢阅读全应用语义配色门面（映射到 HyperOS 4 家族色彩 Token）。
 */
@Immutable
data class LegadoColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inversePrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceTint: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val outline: Color,
    val outlineVariant: Color,
    val scrim: Color,
    val surfaceBright: Color,
    val surfaceDim: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainerLowest: Color,
    val primaryFixed: Color,
    val primaryFixedDim: Color,
    val onPrimaryFixed: Color,
    val onPrimaryFixedVariant: Color,
    val secondaryFixed: Color,
    val secondaryFixedDim: Color,
    val onSecondaryFixed: Color,
    val onSecondaryFixedVariant: Color,
    val tertiaryFixed: Color,
    val tertiaryFixedDim: Color,
    val onTertiaryFixed: Color,
    val onTertiaryFixedVariant: Color,
    val cardContainer: Color,
    val onCardContainer: Color,
    val onSheetContent: Color,
    val cardPrimaryContainer: Color,
    /** 输入框与搜索槽次级底板，严格读取 `colors.surfaceSubtle`，禁止硬编码冷灰 */
    val surfaceInput: Color,
)

/** 从 [HyperColors] 与 M3 [ColorScheme] 构建稳定的 [LegadoColorScheme]。 */
fun HyperColors.toLegadoColorScheme(m3: ColorScheme = toMaterialColorScheme()): LegadoColorScheme {
    return LegadoColorScheme(
        primary = m3.primary,
        onPrimary = m3.onPrimary,
        primaryContainer = m3.primaryContainer,
        onPrimaryContainer = m3.onPrimaryContainer,
        inversePrimary = m3.inversePrimary,
        secondary = m3.secondary,
        onSecondary = m3.onSecondary,
        secondaryContainer = m3.secondaryContainer,
        onSecondaryContainer = m3.onSecondaryContainer,
        tertiary = m3.tertiary,
        onTertiary = m3.onTertiary,
        tertiaryContainer = m3.tertiaryContainer,
        onTertiaryContainer = m3.onTertiaryContainer,
        background = surfaceBase,
        onBackground = textPrimary,
        surface = surfaceBase,
        onSurface = textPrimary,
        surfaceVariant = surfaceSubtle,
        onSurfaceVariant = textSecondary,
        surfaceTint = Color.Transparent,
        inverseSurface = m3.inverseSurface,
        inverseOnSurface = m3.inverseOnSurface,
        error = danger,
        onError = m3.onError,
        errorContainer = dangerContainer,
        onErrorContainer = danger,
        outline = m3.outline,
        outlineVariant = hairline,
        scrim = m3.scrim,
        surfaceBright = m3.surfaceBright,
        surfaceDim = m3.surfaceDim,
        surfaceContainer = surfaceCard,
        surfaceContainerHigh = surfaceSubtle,
        surfaceContainerHighest = m3.surfaceContainerHighest,
        surfaceContainerLow = surfaceCard,
        surfaceContainerLowest = surfaceBase,
        primaryFixed = brandContainer,
        primaryFixedDim = brand,
        onPrimaryFixed = onBrandContainer,
        onPrimaryFixedVariant = textSecondary,
        secondaryFixed = brandContainer,
        secondaryFixedDim = brand,
        onSecondaryFixed = onBrandContainer,
        onSecondaryFixedVariant = textSecondary,
        tertiaryFixed = accentGoldContainer,
        tertiaryFixedDim = accentGold,
        onTertiaryFixed = textPrimary,
        onTertiaryFixedVariant = textSecondary,
        cardContainer = surfaceCard,
        onCardContainer = textPrimary,
        // onSheetContent 语义为 BottomSheet 内部次级卡片/胶囊的容器底色，统一映射为 surfaceSubtle 防止黑底黑字撞色
        onSheetContent = surfaceSubtle,
        cardPrimaryContainer = brandContainer,
        surfaceInput = surfaceSubtle,
    )
}

@Immutable
data class LegadoTypography(
    val headlineLarge: TextStyle,
    val headlineLargeEmphasized: TextStyle,
    val headlineMedium: TextStyle,
    val headlineMediumEmphasized: TextStyle,
    val headlineSmall: TextStyle,
    val headlineSmallEmphasized: TextStyle,
    val titleLarge: TextStyle,
    val titleLargeEmphasized: TextStyle,
    val titleMedium: TextStyle,
    val titleMediumEmphasized: TextStyle,
    val titleSmall: TextStyle,
    val titleSmallEmphasized: TextStyle,
    val bodyLarge: TextStyle,
    val bodyLargeEmphasized: TextStyle,
    val bodyMedium: TextStyle,
    val bodyMediumEmphasized: TextStyle,
    val bodySmall: TextStyle,
    val bodySmallEmphasized: TextStyle,
    val labelLarge: TextStyle,
    val labelLargeEmphasized: TextStyle,
    val labelMedium: TextStyle,
    val labelMediumEmphasized: TextStyle,
    val labelSmall: TextStyle,
    val labelSmallEmphasized: TextStyle,
)

private val DefaultHyperColors = resolveHyperColors(HyperThemePalette.WARM_PAPER, isDark = false)
private val DefaultM3ColorScheme = DefaultHyperColors.toMaterialColorScheme()

val LocalLegadoColorScheme = staticCompositionLocalOf<LegadoColorScheme> {
    DefaultHyperColors.toLegadoColorScheme(DefaultM3ColorScheme)
}

val LocalLegadoTypography = staticCompositionLocalOf<LegadoTypography> {
    buildHyperTypography(null).toLegadoTypography()
}

val LocalLegadoThemeColors = staticCompositionLocalOf {
    LegadoThemeMode(
        colorScheme = DefaultM3ColorScheme,
        hyperColors = DefaultHyperColors,
        isDark = false,
        seedColor = DefaultHyperColors.brand,
        useDynamicColor = false,
        composeEngine = ComposeEngine.Material,
    )
}

/**
 * 全局主题访问入口（兼容既有业务页面调用，同时提供 [hyperColors] 消费家族原语）。
 */
@Deprecated(
    message = "请迁移至 HyperTheme 统一出口",
    replaceWith = ReplaceWith("HyperTheme", "io.legado.app.ui.theme.HyperTheme"),
)
object LegadoTheme {

    val hyperColors: HyperColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHyperColors.current

    val colorScheme: LegadoColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoColorScheme.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoThemeColors.current.isDark

    val seedColor: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoThemeColors.current.seedColor

    val composeEngine: ComposeEngine
        @Composable
        @ReadOnlyComposable
        get() = ComposeEngine.Material

    val useDynamicColor: Boolean
        @Composable
        @ReadOnlyComposable
        get() = false

    val typography: LegadoTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoTypography.current
}
