package io.legado.app.ui.widget.components.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import io.legado.app.ui.widget.components.divider.PillDivider
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.menuItem.RoundDropdownMenu
import io.legado.app.ui.widget.components.menuItem.RoundDropdownMenuItem
import kotlinx.collections.immutable.ImmutableList

/**
 * 单选下拉菜单的统一入口（HyperOS 4 纯原生实现）：
 * 业务提供选项列表、当前选中 [selectedId] 与回调 [onSelect]，保持全部历史参数签名向后兼容。
 */
@Composable
fun AppChoiceDropdown(
    options: ImmutableList<AppChoiceOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    unavailableIds: Set<String> = emptySet(),
    onUnavailableSelected: ((String) -> Unit)? = null,
    commitAfterDismiss: Boolean = false,
    compact: Boolean = false,
    triggerShape: Shape? = null,
    anchor: AppMenuAnchor = AppMenuAnchor.Row,
    embeddedExpanded: Boolean? = null,
    onDismissRequest: () -> Unit = {},
    trigger: @Composable AppMenuTriggerScope.() -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }
    val isOpen = embeddedExpanded ?: expanded
    val scope = remember { AppMenuTriggerScopeImpl(Modifier) { expanded = true } }

    Box(modifier) {
        if (embeddedExpanded != null) {
            // 受控模式：弹层锚在调用方给定的位置，入口不包可点节点
        } else if (anchor == AppMenuAnchor.Icon) {
            IconButton(
                onClick = scope::open,
                enabled = enabled,
                modifier = scope.modifier,
            ) {
                scope.trigger()
            }
        } else {
            Box(
                scope.modifier
                    .clipTriggerShape(triggerShape)
                    .clickable(enabled = enabled) { scope.open() }
                    .semantics { text = AnnotatedString(title) },
            ) {
                scope.trigger()
            }
        }

        RoundDropdownMenu(
            expanded = isOpen && enabled,
            onDismissRequest = {
                expanded = false
                onDismissRequest()
            },
        ) { _ ->
            options.forEach { option ->
                if (option.dividerBefore) PillDivider()
                val blocked = option.id in unavailableIds && onUnavailableSelected == null
                RoundDropdownMenuItem(
                    text = option.label,
                    enabled = option.enabled && !blocked,
                    isSelected = option.id == selectedId,
                    leadingIcon = option.icon?.let { vector ->
                        { AppIcon(imageVector = vector, contentDescription = null) }
                    },
                    onClick = {
                        expanded = false
                        // 受控模式下显式通知调用方收口
                        if (embeddedExpanded != null) onDismissRequest()
                        if (option.id in unavailableIds) {
                            onUnavailableSelected?.invoke(option.id)
                        } else {
                            onSelect(option.id)
                        }
                    },
                )
            }
        }
    }
}
