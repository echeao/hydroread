package io.legado.app.ui.widget.components.divider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 列表设置项分割线（HyperOS 4 纯原生实现）。
 *
 * 统一读取家族 [LocalHyperColors.hairline] 消除硬编码冷灰，默认使用物理 1px [Dp.Hairline]。
 */
@Composable
fun SettingItemDivider(
    modifier: Modifier = Modifier
) {
    val themeSettings = LocalAppUiConfiguration.current.theme
    if (!themeSettings.enableItemDivider) return

    val hyperColors = LocalHyperColors.current
    val thickness = if (themeSettings.itemDividerWidth > 0f && themeSettings.itemDividerWidth != 1f) {
        themeSettings.itemDividerWidth.dp
    } else {
        Dp.Hairline
    }
    val lengthPercent = (themeSettings.itemDividerLength / 100f).coerceIn(0.1f, 1f)
    val dividerColor = if (themeSettings.itemDividerColor != 0) {
        Color(themeSettings.itemDividerColor)
    } else {
        hyperColors.hairline
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(lengthPercent)
                .height(thickness)
                .clip(CircleShape)
                .background(dividerColor),
        )
    }
}
