package io.legado.app.ui.theme

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/**
 * 氢阅读（HydroRead）主题解析器（纯原生 HyperOS 4 家族色盘）。
 */
object ThemeResolver {

    /**
     * 解析持久化的主题键值为家族 [HyperThemePalette]：
     * - 支持新家族 ID（`warm_paper` / `pure_white` / `terracotta` / `sea_salt` / `bamboo` / `sakura` / `wisteria` / `amber`）；
     * - 兼容旧版数字 ID（平滑回退至默认「暖纸素笺」），确保旧配置升级零崩溃。
     */
    fun resolvePalette(value: String?): HyperThemePalette = HyperThemePalette.fromId(value)

    fun resolveThemeMode(value: String?): AppThemeMode =
        AppThemeMode.fromPalette(resolvePalette(value))

    fun resolveComposeEngine(@Suppress("UNUSED_PARAMETER") value: String?): ComposeEngine =
        ComposeEngine.Material

    internal fun useFloatingBottomBar(
        @Suppress("UNUSED_PARAMETER") engine: ComposeEngine,
        @Suppress("UNUSED_PARAMETER") preference: Boolean,
    ): Boolean = true

    /** Android 12+ (API 31+) 支持原生 RenderEffect 离屏实时毛玻璃模糊。 */
    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    internal fun isBlurSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}
