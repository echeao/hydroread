package io.legado.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** 局部页面的主题色板覆盖状态（纯原生生成，不依赖 material-kolor）。 */
@Immutable
data class ThemeOverrideState(
    val seedColor: Color,
    val colorScheme: ColorScheme,
    val isDark: Boolean = false,
)

/**
 * 基于种子色与家族基底纯原生生成克制的局部 [ThemeOverrideState]。
 * 暗色严格保持 OLED 纯黑底（#000000）与深炭卡片（#18181A）；浅色保持柔和明度分层。
 */
fun buildThemeOverrideState(
    seedColor: Color,
    isDark: Boolean,
    baseColors: HyperColors = resolveHyperColors(HyperThemePalette.WARM_PAPER, isDark),
): ThemeOverrideState {
    val tunedBrand = if (isDark) {
        if (seedColor.luminance() < 0.35f) lerp(seedColor, Color.White, 0.35f) else seedColor
    } else {
        if (seedColor.luminance() > 0.65f) lerp(seedColor, Color(0xFF18181B), 0.35f) else seedColor
    }
    val tunedContainer = if (isDark) {
        lerp(Color(0xFF18181A), tunedBrand, 0.24f)
    } else {
        lerp(Color.White, tunedBrand, 0.14f)
    }
    val onBrand = if (tunedBrand.luminance() > 0.55f) Color(0xFF18181B) else Color.White
    val onContainer = if (isDark) Color(0xFFF5F5F7) else Color(0xFF18181B)

    val overridden = baseColors.copy(
        brand = tunedBrand,
        onBrand = onBrand,
        brandContainer = tunedContainer,
        onBrandContainer = onContainer,
    )
    return ThemeOverrideState(
        seedColor = tunedBrand,
        colorScheme = overridden.toMaterialColorScheme(),
        isDark = isDark,
    )
}

@Composable
fun ProvideThemeOverride(
    theme: ThemeOverrideState?,
    content: @Composable () -> Unit,
) {
    if (theme != null) {
        ProvideColorSchemeOverride(
            colorScheme = theme.colorScheme,
            seedColor = theme.seedColor,
            overrideIsDark = theme.isDark,
            content = content,
        )
    } else {
        content()
    }
}

@Composable
fun rememberThemeOverride(
    seedColor: Color?,
): ThemeOverrideState? {
    val hyperColors = LegadoTheme.hyperColors
    val isDark = hyperColors.isDark
    return remember(seedColor, isDark, hyperColors) {
        seedColor?.let { color ->
            buildThemeOverrideState(
                seedColor = color,
                isDark = isDark,
                baseColors = hyperColors,
            )
        }
    }
}
