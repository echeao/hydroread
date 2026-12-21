package io.legado.app.ui.theme

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import io.legado.app.R

/**
 * 氢阅读深浅外观模式强类型枚举（替代历史 `"0"` / `"1"` / `"2"` 魔法字符串）。
 *
 * 暗色模式在氢阅读中默认锁定 OLED 纯黑画布。
 */
enum class ThemeMode(
    val storageValue: String,
    @StringRes val labelRes: Int,
) {
    SYSTEM(storageValue = "0", labelRes = R.string.hyper_theme_mode_system),
    LIGHT(storageValue = "1", labelRes = R.string.hyper_theme_mode_light),
    DARK_OLED(storageValue = "2", labelRes = R.string.hyper_theme_mode_dark_oled);

    companion object {
        fun fromStorageValue(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

/**
 * 氢阅读 HyperOS 4 家族主题统一出口。
 *
 * 新建及迁移页面应统一通过 [HyperTheme] 读取色彩、排版、圆角与暗色状态，
 * 逐步替代历史 [LegadoTheme] 门面。
 */
object HyperTheme {

    val colors: HyperColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHyperColors.current

    val colorScheme: LegadoColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoColorScheme.current

    val typography: LegadoTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoTypography.current

    val shapes: HyperShapes
        get() = HyperShapes

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoThemeColors.current.isDark

    val seedColor: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalLegadoThemeColors.current.seedColor
}
