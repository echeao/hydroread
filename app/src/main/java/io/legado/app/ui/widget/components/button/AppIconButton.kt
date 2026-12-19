package io.legado.app.ui.widget.components.button

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

/**
 * 纯原生图标按钮（保留历史可选参数签名以确保调用方零改动）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    shape: Shape = IconButtonDefaults.standardShape,
    @Suppress("UNUSED_PARAMETER") holdDownState: Boolean = false,
    @Suppress("UNUSED_PARAMETER") miuixBackgroundColor: Color = Color.Unspecified,
    @Suppress("UNUSED_PARAMETER") miuixCornerRadius: Dp? = null,
    @Suppress("UNUSED_PARAMETER") miuixMinHeight: Dp? = null,
    @Suppress("UNUSED_PARAMETER") miuixMinWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        shape = shape,
        content = content,
    )
}
