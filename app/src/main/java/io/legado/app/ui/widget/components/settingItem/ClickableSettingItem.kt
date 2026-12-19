package io.legado.app.ui.widget.components.settingItem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.SplicedColumnDivider

/**
 * 可点击跳转设置行（HyperOS 4 纯原生实现）。
 */
@Composable
fun ClickableSettingItem(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    option: String? = null,
    imageVector: ImageVector? = null,
    onLongClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    SplicedColumnDivider(startPadding = if (imageVector != null) 52.dp else 16.dp)

    SettingItem(
        modifier = modifier,
        title = title,
        description = description,
        option = option,
        imageVector = imageVector,
        trailingContent = trailingContent ?: {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = hyperColors.textTertiary,
            )
        },
        onClick = onClick,
        onLongClick = onLongClick,
    )
}
