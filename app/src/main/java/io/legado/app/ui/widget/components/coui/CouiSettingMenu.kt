package io.legado.app.ui.widget.components.coui

import androidx.compose.runtime.Composable

/**
 * 第三方 COUI 设置菜单能力检测兼容空壳：纯原生架构下恒返回 `false`。
 */
@Composable
internal fun canUseCouiSettingMenu(): Boolean = false
