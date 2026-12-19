package io.legado.app.ui.widget.components.menuItem

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperPressScale
import io.legado.app.ui.widget.components.icon.AppIcon

/**
 * 氢阅读圆角下拉菜单项（HyperOS 4 纯原生实现）。
 *
 * - 采用家族 [HyperShapes.Small]（12.dp 平滑圆角）与轻按缩放反馈 [hyperPressScale]；
 * - 选中项高亮品牌色 [LocalHyperColors.brand] + 极轻底色 `brandContainer`，并同步无障碍 `selected` 语义。
 */
@Composable
fun RoundDropdownMenuItem(
    text: String,
    color: Color = Color.Unspecified,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = MenuDefaults.DropdownMenuItemContentPadding,
    interactionSource: MutableInteractionSource? = null,
) {
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val hasCustomContentColor = color != Color.Unspecified
    val hyperColors = LocalHyperColors.current

    val baseContentColor = when {
        hasCustomContentColor -> color
        isSelected -> hyperColors.brand
        else -> hyperColors.textPrimary
    }
    val contentColor = if (enabled) baseContentColor else baseContentColor.copy(alpha = 0.38f)
    val containerColor = if (isSelected) {
        hyperColors.brandContainer.copy(alpha = 0.55f)
    } else {
        Color.Transparent
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .padding(horizontal = 6.dp)
            .fillMaxWidth()
            .hyperPressScale(interaction, pressedScale = 0.98f)
            .semantics { selected = isSelected },
        enabled = enabled,
        shape = HyperShapes.Small,
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier
                .padding(contentPadding)
                .heightIn(min = 44.dp)
                .widthIn(min = 120.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(12.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    modifier = Modifier.widthIn(max = 200.dp),
                    text = text,
                    style = LegadoTheme.typography.labelLargeEmphasized,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                trailingIcon()
            } else {
                Spacer(Modifier.width(8.dp))
                AppIcon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (isSelected) contentColor else Color.Transparent,
                )
            }
        }
    }
}

/** 菜单项前置标准 18.dp 图标。 */
@Composable
fun MenuItemIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    AppIcon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(18.dp),
        tint = tint,
    )
}
