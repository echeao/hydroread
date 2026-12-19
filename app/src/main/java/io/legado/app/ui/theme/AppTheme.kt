package io.legado.app.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.legado.app.domain.model.settings.AppUiConfiguration

/**
 * 氢阅读（HydroRead）全局根主题容器（100% 纯原生 HyperOS 4 家族设计系统）。
 *
 * - 根部 [ColorScheme] 与 [HyperColors] 经 `remember(...)` 稳定缓存，杜绝 120Hz 重组抖动；
 * - 浅色默认「暖纸素笺」并支持 8 套家族预设色盘；暗色严格锁定 OLED `#000000` 纯黑画布；
 * - 自定义轻按高亮 `LocalIndication` 显式包裹在 `MaterialExpressiveTheme` 内部，防止被默认 Ripple 覆盖。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTheme(
    configuration: AppUiConfiguration,
    darkTheme: Boolean = configuration.isDarkTheme,
    applyBackground: Boolean = true,
    content: @Composable () -> Unit,
) {
    val currentContent by rememberUpdatedState(content)
    val themedContent = remember { movableContentOf { currentContent() } }
    CompositionLocalProvider(LocalAppUiConfiguration provides configuration) {
        if (LocalInspectionMode.current) {
            AppThemeRender(
                palette = HyperThemePalette.WARM_PAPER,
                darkTheme = darkTheme,
                fontPath = null,
                fontScale = 1f,
                applyBackground = applyBackground,
                content = themedContent,
            )
        } else {
            val palette = remember(configuration.theme.appTheme) {
                ThemeResolver.resolvePalette(configuration.theme.appTheme)
            }
            val fontScale = resolveAppFontScale(configuration.appShell.fontScale)
            AppThemeRender(
                palette = palette,
                darkTheme = darkTheme,
                fontPath = configuration.theme.appFontPath,
                fontScale = fontScale,
                applyBackground = applyBackground,
                content = themedContent,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppThemeRender(
    palette: HyperThemePalette,
    darkTheme: Boolean,
    fontPath: String?,
    fontScale: Float,
    applyBackground: Boolean,
    content: @Composable () -> Unit,
) {
    val currentDensity = LocalDensity.current
    val appDensity = remember(currentDensity.density, fontScale) {
        Density(currentDensity.density, fontScale)
    }
    val customFontFamily = rememberCustomFont(fontPath)
    val hyperColors = remember(palette, darkTheme) {
        resolveHyperColors(palette = palette, isDark = darkTheme)
    }
    val m3ColorScheme = remember(hyperColors) {
        hyperColors.toMaterialColorScheme()
    }
    val legadoColorScheme = remember(hyperColors, m3ColorScheme) {
        hyperColors.toLegadoColorScheme(m3ColorScheme)
    }
    val m3Typography = remember(customFontFamily) {
        buildHyperTypography(customFontFamily)
    }
    val legadoTypography = remember(m3Typography) {
        m3Typography.toLegadoTypography()
    }
    val hyperShapes = remember {
        Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(28.dp),
        )
    }
    val themeMode = remember(m3ColorScheme, hyperColors, darkTheme) {
        LegadoThemeMode(
            colorScheme = m3ColorScheme,
            hyperColors = hyperColors,
            isDark = darkTheme,
            seedColor = hyperColors.brand,
            useDynamicColor = false,
            composeEngine = ComposeEngine.Material,
        )
    }
    val pressHighlight = remember(darkTheme) {
        HyperHighlightIndication(
            color = if (darkTheme) Color(0x14FFFFFF) else Color(0x0D000000),
        )
    }

    CompositionLocalProvider(
        LocalDensity provides appDensity,
        LocalHyperColors provides hyperColors,
        LocalLegadoThemeColors provides themeMode,
        LocalLegadoColorScheme provides legadoColorScheme,
        LocalLegadoTypography provides legadoTypography,
    ) {
        MaterialExpressiveTheme(
            colorScheme = m3ColorScheme,
            typography = m3Typography,
            shapes = hyperShapes,
            motionScheme = MotionScheme.expressive(),
        ) {
            // 必须在 MaterialTheme 内部覆写 LocalIndication 与 LocalRippleConfiguration
            CompositionLocalProvider(
                LocalIndication provides pressHighlight,
                LocalRippleConfiguration provides null,
            ) {
                if (applyBackground) {
                    val ambientBrush = remember(hyperColors.ambientGlow, hyperColors.surfaceBase) {
                        if (hyperColors.ambientGlow == Color.Transparent) {
                            null
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(
                                    hyperColors.ambientGlow.copy(alpha = hyperColors.ambientGlow.alpha * 0.45f),
                                    hyperColors.surfaceBase,
                                ),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(hyperColors.surfaceBase)
                            .let { mod ->
                                if (ambientBrush != null) mod.background(ambientBrush) else mod
                            },
                    ) {
                        content()
                    }
                } else {
                    content()
                }
            }
        }
    }
}
