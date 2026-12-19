package io.legado.app.ui.widget.components.tabRow

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import io.legado.app.ui.widget.components.button.series.SmallOutlinedButton
import io.legado.app.ui.widget.components.button.series.SmallToggleButton

/**
 * 标签栏右侧附属图标按钮（纯原生实现）。
 *
 * - [checked] 为 `null` 时渲染轻量描边动作按钮；
 * - [checked] 非空时渲染双态切换按钮，并同步无障碍 `selected` 语义。
 */
@Composable
fun AppTabRowIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
) {
    val buttonModifier = modifier.semantics {
        if (checked != null) selected = checked
    }
    if (checked == null) {
        SmallOutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            icon = icon,
            contentDescription = contentDescription,
        )
    } else {
        SmallToggleButton(
            checked = checked,
            onCheckedChange = { onClick() },
            modifier = buttonModifier,
            icon = icon,
            contentDescription = contentDescription,
        )
    }
}
