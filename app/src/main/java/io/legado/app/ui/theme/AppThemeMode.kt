package io.legado.app.ui.theme

/**
 * 氢阅读（HydroRead）预设主题模式，与 [HyperThemePalette] 一一对应。
 */
enum class AppThemeMode(val palette: HyperThemePalette) {
    WarmPaper(HyperThemePalette.WARM_PAPER),
    PureWhite(HyperThemePalette.PURE_WHITE),
    Terracotta(HyperThemePalette.TERRACOTTA),
    SeaSalt(HyperThemePalette.SEA_SALT),
    Bamboo(HyperThemePalette.BAMBOO),
    Sakura(HyperThemePalette.SAKURA),
    Wisteria(HyperThemePalette.WISTERIA),
    Amber(HyperThemePalette.AMBER);

    companion object {
        fun fromPalette(palette: HyperThemePalette): AppThemeMode =
            entries.firstOrNull { it.palette == palette } ?: WarmPaper
    }
}
