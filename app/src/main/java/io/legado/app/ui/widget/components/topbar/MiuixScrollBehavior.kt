package io.legado.app.ui.widget.components.topbar

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection

/**
 * 顶栏滚动行为抽象契约（纯原生实现）。
 */
interface GlassTopAppBarScrollBehavior {
    /** 嵌套滚动连接器，挂载到列表容器的 `nestedScroll(...)`。 */
    val nestedScrollConnection: NestedScrollConnection

    /** 折叠进度：`0f` 表示完全展开，`1f` 表示完全折叠。 */
    val collapsedFraction: Float
}

/**
 * Material 3 原生顶栏滚动行为适配器。
 */
@OptIn(ExperimentalMaterial3Api::class)
class M3GlassScrollBehavior(
    val m3Behavior: TopAppBarScrollBehavior,
) : GlassTopAppBarScrollBehavior {
    override val nestedScrollConnection: NestedScrollConnection
        get() = m3Behavior.nestedScrollConnection

    override val collapsedFraction: Float
        get() = m3Behavior.state.collapsedFraction
}

/**
 * 兼容占位实现：保留类名以向后兼容既有业务页面引用，内部无任何第三方 UI 依赖。
 */
class MiuixGlassScrollBehavior(
    val miuixBehavior: Any? = null,
) : GlassTopAppBarScrollBehavior {
    override val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {}
    override val collapsedFraction: Float = 0f
}
