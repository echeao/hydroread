package io.legado.app.ui.widget.components.settingItem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.widget.components.AdaptiveSwitch
import io.legado.app.ui.widget.components.SplicedColumnDivider

/**
 * 开关设置行（HyperOS 4 纯原生实现，附带轻量滴答触感反馈）。
 */
@Composable
fun SwitchSettingItem(
    title: String,
    description: String? = null,
    checked: Boolean,
    imageVector: ImageVector? = null,
    color: Color? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    val view = LocalView.current
    // 带左侧图标的开关行分割线同步左缩进至文字起点（56.dp）
    SplicedColumnDivider(startPadding = if (imageVector != null) 56.dp else 16.dp)

    SettingItem(
        modifier = modifier,
        title = title,
        description = description,
        imageVector = imageVector,
        color = color,
        enabled = enabled,
        semanticRole = Role.Switch,
        semanticToggleState = checked,
        onClick = {
            if (enabled) {
                HyperHaptics.tick(view)
                onCheckedChange(!checked)
            }
        },
        trailingContent = {
            AdaptiveSwitch(
                modifier = Modifier.clearAndSetSemantics { },
                checked = checked,
                onCheckedChange = { next ->
                    HyperHaptics.tick(view)
                    onCheckedChange(next)
                },
                enabled = enabled,
                includeStateSemantics = false,
            )
        },
    )
}
