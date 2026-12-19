package io.legado.app.ui.widget.components.topbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** 保留兼容 CompositionLocal（纯原生模式下恒为 false）。 */
internal val LocalMiuixGlassTopBar = compositionLocalOf { false }
internal val LocalMiuixGlassTopBarActionProgress = compositionLocalOf<State<Float>?> { null }

/** 顶栏动作按钮标准水平排列容器。 */
@Composable
internal fun MiuixGlassTopBarActions(
    compact: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * 兼容桥接函数：保留函数签名供历史调用方零破坏过渡，内部直接渲染纯原生 [defaultBar]。
 */
@Composable
internal fun MiuixNativeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    subtitle: String = "",
    scrollBehavior: Any? = null,
    defaultWindowInsetsPadding: Boolean = false,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    isContentScrolled: Boolean? = null,
    compactActions: Boolean = false,
    defaultBar: @Composable () -> Unit,
) {
    defaultBar()
}
