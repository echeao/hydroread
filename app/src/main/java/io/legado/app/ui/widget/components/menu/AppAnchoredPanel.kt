package io.legado.app.ui.widget.components.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.widget.components.menuItem.GlassMenuAnchor
import io.legado.app.ui.widget.components.menuItem.RoundDropdownMenu

/**
 * 任意内容弹层的统一入口（纯原生实现）：带搜索框、复杂行或长列表的面板均经由此处分派。
 *
 * - 默认由组件包装 [trigger] 为唯一可点击容器，并挂接原生 [RoundDropdownMenu]；
 * - [externalTrigger] 为兼容路径，允许调用方自行提供按钮壳并通过 [AppMenuTriggerScope.open] 触发弹层。
 */
@Composable
fun AppAnchoredPanel(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 280.dp,
    glassAnchor: GlassMenuAnchor? = null,
    externalTrigger: Boolean = false,
    trigger: @Composable AppMenuTriggerScope.() -> Unit,
    content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    val scope = remember(onExpandedChange) {
        AppMenuTriggerScopeImpl(Modifier) { onExpandedChange(true) }
    }
    Box {
        if (externalTrigger) {
            scope.trigger()
        } else {
            Box(
                scope.modifier.clickable { onExpandedChange(true) },
            ) {
                scope.trigger()
            }
        }
        RoundDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = modifier,
            glassAnchor = glassAnchor,
            content = content,
        )
    }
}
