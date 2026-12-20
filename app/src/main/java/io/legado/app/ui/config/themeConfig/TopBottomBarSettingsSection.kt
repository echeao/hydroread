package io.legado.app.ui.config.themeConfig

import androidx.compose.runtime.Composable
import io.legado.app.domain.model.settings.AppShellSettings
import io.legado.app.domain.model.settings.ThemeSettings

/**
 * 主导航外观扩展槽位。
 *
 * 氢阅读已定案锁定 HyperOS 4 范式 A「3-Tab 悬浮毛玻璃胶囊 Dock + 右侧独立 56dp 搜索圆钮」，
 * 移除会破坏导航可达性的「隐藏底部导航栏」以及历史第三方透镜库残留的「透镜半径 / 模糊微调」伪滑块，
 * 仅透出真正有效的导航标签显示模式与图标自定义项。
 */
@Composable
internal fun BottomBarSettingsSection(
    @Suppress("UNUSED_PARAMETER") appShell: AppShellSettings,
    @Suppress("UNUSED_PARAMETER") theme: ThemeSettings,
    @Suppress("UNUSED_PARAMETER") useNavigationRail: Boolean,
    @Suppress("UNUSED_PARAMETER") onIntent: (ThemeConfigIntent) -> Unit,
    navigationAppearance: @Composable () -> Unit = {},
) {
    navigationAppearance()
}
