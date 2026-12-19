package io.legado.app.ui.widget.components.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.divider.PillDivider
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.menuItem.RoundDropdownMenu
import io.legado.app.ui.widget.components.menuItem.RoundDropdownMenuItem
import io.legado.app.ui.widget.components.topbar.TopBarActionSurface
import kotlinx.collections.immutable.ImmutableList

/**
 * 命令菜单的统一入口（HyperOS 4 纯原生实现）：业务提供分组/命令与稳定 ID 回调 [onAction]。
 *
 * - 支持 `Icon`（顶栏动作按钮壳）与 `Row`（列表行/自绘按钮）两种锚点形态；
 * - 支持 [embeddedExpanded] 受控模式，开合完全由调用方经 [onDismissRequest] 收口；
 * - 危险操作自动染家族 [LocalHyperColors.danger]，二级子菜单缩进平铺确保 ID 回调不丢失。
 */
@Composable
fun AppActionMenu(
    groups: ImmutableList<AppActionGroup>,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    anchor: AppMenuAnchor = AppMenuAnchor.Icon,
    title: String? = null,
    triggerShape: Shape = CircleShape,
    embeddedExpanded: Boolean? = null,
    onDismissRequest: () -> Unit = {},
    trigger: @Composable AppMenuTriggerScope.() -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    var expanded by remember { mutableStateOf(false) }
    val isOpen = embeddedExpanded ?: expanded
    val dismissMenu = {
        expanded = false
        onDismissRequest()
    }
    val scope = remember { AppMenuTriggerScopeImpl(Modifier) { expanded = true } }

    Box(modifier) {
        if (embeddedExpanded != null) {
            // 受控模式：弹层锚在调用方给定的位置，入口不包可点节点
        } else if (anchor == AppMenuAnchor.Row) {
            Box(
                scope.modifier
                    .clipTriggerShape(triggerShape)
                    .clickable(enabled = enabled) { scope.open() }
                    .semantics { title?.let { text = AnnotatedString(it) } },
            ) {
                scope.trigger()
            }
        } else {
            // 按钮壳归顶栏：与同排 TopBarActionButton 共用统一原生尺寸与胶囊材质
            TopBarActionSurface(
                onClick = scope::open,
                modifier = scope.modifier,
                enabled = enabled,
            ) {
                scope.trigger()
            }
        }

        RoundDropdownMenu(
            expanded = isOpen && enabled,
            onDismissRequest = dismissMenu,
        ) { dismiss ->
            groups.forEachIndexed { groupIndex, group ->
                group.actions.forEachIndexed { actionIndex, action ->
                    if (group.dividerBeforeAt(actionIndex, groupIndex)) PillDivider()
                    val actionSelected = action.selected || action.checked == true
                    RoundDropdownMenuItem(
                        text = action.label,
                        color = if (action.destructive) hyperColors.danger else Color.Unspecified,
                        enabled = action.enabled,
                        isSelected = actionSelected,
                        modifier = Modifier.semantics { selected = actionSelected },
                        leadingIcon = action.icon?.let { vector ->
                            { AppIcon(imageVector = vector, contentDescription = null) }
                        },
                        onClick = {
                            dismiss()
                            onAction(action.id)
                        },
                    )
                    // 子菜单平铺为缩进项，保证所有子项 ID 与回调不被丢弃
                    action.children.forEach { child ->
                        val childSelected = child.selected || child.checked == true
                        RoundDropdownMenuItem(
                            text = child.label,
                            color = if (child.destructive) hyperColors.danger else Color.Unspecified,
                            enabled = child.enabled,
                            isSelected = childSelected,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .semantics { selected = childSelected },
                            onClick = {
                                dismiss()
                                onAction(child.id)
                            },
                        )
                    }
                }
            }
        }
    }
}
