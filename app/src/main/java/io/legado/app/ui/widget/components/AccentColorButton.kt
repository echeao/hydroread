package io.legado.app.ui.widget.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperPressScale

/**
 * 主题强调色色块按钮，点击后用于唤起取色器。
 *
 * 采用 HyperOS 4 家族平滑圆角与轻按微缩反馈。
 *
 * @param color 当前颜色值（ARGB 整数）
 * @param onClick 点击回调
 * @param modifier 修饰符
 * @param enabled 是否启用交互
 */
@Composable
fun AccentColorButton(
    color: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val hyperColors = LocalHyperColors.current
    val shape = HyperShapes.Small
    val label = stringResource(R.string.select_color)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(36.dp)
            .then(
                if (enabled) {
                    Modifier.hyperPressScale(interactionSource = interactionSource, pressedScale = 0.90f)
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(Color(color))
            .border(
                width = 1.dp,
                color = hyperColors.hairline,
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
    )
}
