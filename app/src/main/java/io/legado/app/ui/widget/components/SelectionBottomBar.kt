package io.legado.app.ui.widget.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.ProvideAppDensity
import io.legado.app.ui.widget.components.button.series.MediumPlainButton
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.menu.AppAction
import io.legado.app.ui.widget.components.menu.AppActionGroup
import io.legado.app.ui.widget.components.menu.AppActionMenu
import io.legado.app.ui.widget.components.menu.AppMenuAnchor
import io.legado.app.ui.widget.components.menu.AppMenuTriggerScope
import io.legado.app.ui.widget.components.text.AppText
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** 多选模式底部动作配置集合。 */
data class SelectionActions(
    val primaryAction: ActionItem,
    val secondaryActions: List<ActionItem> = emptyList(),
    val onClearSelection: (() -> Unit)? = null,
    val onSelectAll: () -> Unit,
    val onSelectInvert: () -> Unit,
)

/** 单个动作项模型。 */
data class ActionItem(
    val text: String,
    val icon: ImageVector = Icons.Default.ExpandMore,
    val onClick: () -> Unit,
)

/**
 * 纯原生 HyperOS 4 风格多选底部悬浮工具栏。
 *
 * 自动避让底部导航栏、可点击区域与软键盘（IME），支持全选、反选、可选前导动作、主操作及「更多」菜单。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SelectionBottomBar(
    modifier: Modifier = Modifier,
    /** 紧凑模式：整体等比缩放 0.85，用于阅读主题弹窗等小面板场景 */
    compact: Boolean = false,
    onSelectAll: () -> Unit,
    onSelectInvert: () -> Unit,
    primaryAction: ActionItem,
    secondaryActions: List<ActionItem>,
    /** 可选前导动作：展示在全选/反选之后、主操作之前 */
    leadingAction: ActionItem? = null,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    val safeModifier = modifier
        .windowInsetsPadding(
            WindowInsets.navigationBars
                .union(WindowInsets.tappableElement)
                .union(WindowInsets.ime),
        )
        .scale(if (compact) 0.85f else 1f)

    val selectAllDescription = stringResource(R.string.select_all)
    val invertSelectionDescription = stringResource(R.string.invert_selection)
    val moreActionsDescription = stringResource(R.string.more_menu)

    HorizontalFloatingToolbar(
        modifier = safeModifier,
        expanded = true,
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = hyperColors.surfaceCard,
            toolbarContentColor = hyperColors.textPrimary,
        ),
        leadingContent = {
            MediumPlainButton(
                onClick = {
                    HyperHaptics.tick(view)
                    onSelectAll()
                },
                icon = Icons.Default.SelectAll,
                contentDescription = selectAllDescription,
            )
            MediumPlainButton(
                onClick = {
                    HyperHaptics.tick(view)
                    onSelectInvert()
                },
                icon = Icons.Default.Refresh,
                contentDescription = invertSelectionDescription,
            )
            leadingAction?.let { action ->
                MediumPlainButton(
                    onClick = {
                        HyperHaptics.keyTap(view)
                        action.onClick()
                    },
                    icon = action.icon,
                    contentDescription = action.text,
                )
            }
        },
        trailingContent = {
            if (secondaryActions.isNotEmpty()) {
                SelectionMoreMenu(secondaryActions, moreActionsDescription)
            }
        },
        content = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above,
                ),
                tooltip = { ProvideAppDensity { PlainTooltip { AppText(primaryAction.text) } } },
                state = rememberTooltipState(),
            ) {
                FilledIconButton(
                    modifier = Modifier.width(64.dp),
                    onClick = {
                        HyperHaptics.confirm(view)
                        primaryAction.onClick()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = hyperColors.brandContainer,
                        contentColor = hyperColors.brand,
                    ),
                ) {
                    AppIcon(
                        imageVector = primaryAction.icon,
                        contentDescription = primaryAction.text,
                    )
                }
            }
        },
    )
}

/**
 * 多选栏的「更多」溢出菜单，保持 `ActionItem` 外部签名零改动。
 */
@Composable
private fun SelectionMoreMenu(
    secondaryActions: List<ActionItem>,
    title: String,
    trigger: @Composable AppMenuTriggerScope.() -> Unit = {
        MediumPlainButton(
            onClick = null,
            icon = AppIcons.MoreVert,
            contentDescription = title,
            modifier = this.modifier,
        )
    },
) {
    val groups = remember(secondaryActions) {
        persistentListOf(
            AppActionGroup(
                id = "selection_more",
                actions = secondaryActions.mapIndexed { index, action ->
                    AppAction(id = index.toString(), label = action.text)
                }.toImmutableList(),
            ),
        )
    }
    AppActionMenu(
        groups = groups,
        onAction = { id -> secondaryActions.getOrNull(id.toIntOrNull() ?: -1)?.onClick() },
        anchor = AppMenuAnchor.Row,
        title = title,
        triggerShape = IconButtonDefaults.extraSmallRoundShape,
        trigger = trigger,
    )
}
