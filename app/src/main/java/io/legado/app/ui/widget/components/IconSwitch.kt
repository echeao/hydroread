package io.legado.app.ui.widget.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格自适应开关组件。
 *
 * 切换时触发家族刻度触感反馈，开启态采用家族强调色 `brand`。
 */
@Composable
fun AdaptiveSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedIcon: ImageVector = Icons.Filled.Check,
    uncheckedIcon: ImageVector? = null,
    showIcon: Boolean = true,
    includeStateSemantics: Boolean = true,
) {
    IconSwitch(
        modifier = modifier,
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        checkedIcon = checkedIcon,
        uncheckedIcon = uncheckedIcon,
        showIcon = showIcon,
        includeStateSemantics = includeStateSemantics,
    )
}

/**
 * 紧凑尺寸开关（用于行内次级切换或密集工具栏）。
 */
@Composable
fun TinySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedIcon: ImageVector = Icons.Filled.Check,
    uncheckedIcon: ImageVector? = null,
    showIcon: Boolean = true,
    includeStateSemantics: Boolean = true,
) {
    IconSwitch(
        modifier = modifier.scale(0.78f),
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        checkedIcon = checkedIcon,
        uncheckedIcon = uncheckedIcon,
        showIcon = showIcon,
        includeStateSemantics = includeStateSemantics,
    )
}

/**
 * 带可选拇指图标的原生开关。
 */
@Composable
fun IconSwitch(
    modifier: Modifier,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean = true,
    checkedIcon: ImageVector = Icons.Filled.Check,
    uncheckedIcon: ImageVector? = null,
    showIcon: Boolean = true,
    colors: SwitchColors = hyperSwitchColors(),
    includeStateSemantics: Boolean = true,
) {
    val view = LocalView.current
    Switch(
        modifier = if (includeStateSemantics) {
            modifier.semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
        } else {
            modifier
        },
        checked = checked,
        onCheckedChange = onCheckedChange?.let { callback ->
            { next ->
                HyperHaptics.tick(view)
                callback(next)
            }
        },
        enabled = enabled,
        colors = colors,
        thumbContent = {
            if (!showIcon) return@Switch
            val icon = if (checked) checkedIcon else uncheckedIcon
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        },
    )
}

/** HyperOS 4 家族开关默认配色。 */
@Composable
private fun hyperSwitchColors(): SwitchColors {
    val hyperColors = LocalHyperColors.current
    return SwitchDefaults.colors(
        checkedThumbColor = hyperColors.onBrand,
        checkedTrackColor = hyperColors.brand,
        checkedBorderColor = Color.Transparent,
        checkedIconColor = hyperColors.brand,
        uncheckedThumbColor = if (hyperColors.isDark) hyperColors.textSecondary else Color.White,
        uncheckedTrackColor = hyperColors.surfaceSubtle,
        uncheckedBorderColor = hyperColors.hairline,
        uncheckedIconColor = hyperColors.textSecondary,
    )
}
