package io.legado.app.ui.widget.components.topbar

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.legado.app.R
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.menu.AppActionGroup
import io.legado.app.ui.widget.components.menu.AppActionMenu
import io.legado.app.ui.widget.components.menu.AppAnchoredPanel
import kotlinx.collections.immutable.ImmutableList

/**
 * 顶栏自定义内容溢出菜单（纯原生实现）。
 *
 * 弹层统一由 [AppAnchoredPanel] 挂载，按钮复用 [TopBarActionButton] 外观。
 */
@Composable
internal fun TopBarOverflowMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    AppAnchoredPanel(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        externalTrigger = true,
        trigger = {
            TopBarActionButton(
                onClick = { open() },
                imageVector = AppIcons.MoreVert,
                contentDescription = stringResource(R.string.more_menu),
                modifier = this.modifier,
            )
        },
        content = content,
    )
}

/**
 * 声明式顶栏溢出菜单（纯原生实现），统一交由 [AppActionMenu] 渲染。
 */
@Composable
internal fun TopBarActionMenu(
    groups: ImmutableList<AppActionGroup>,
    onAction: (String) -> Unit,
) {
    AppActionMenu(groups = groups, onAction = onAction) {
        AppIcon(
            imageVector = AppIcons.MoreVert,
            contentDescription = stringResource(R.string.more_menu),
            modifier = this.modifier,
        )
    }
}
