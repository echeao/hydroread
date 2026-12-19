package io.legado.app.ui.widget.components.coui

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 纯原生垂直过滚效果兼容封装（已移除第三方 COUI 滚动引擎依赖）。
 */
@Composable
internal fun rememberAppVerticalOverscrollEffect(): OverscrollEffect? =
    rememberOverscrollEffect()

/**
 * 纯原生垂直滚动修饰符兼容封装，保持既有页面 import 零破坏。
 */
@Composable
internal fun Modifier.appVerticalScroll(
    state: ScrollState,
    enabled: Boolean = true,
): Modifier = verticalScroll(state, enabled = enabled)
