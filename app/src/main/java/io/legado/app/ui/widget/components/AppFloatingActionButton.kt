package io.legado.app.ui.widget.components

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.ProvideAppDensity
import io.legado.app.ui.theme.hyperPressScale
import io.legado.app.ui.widget.components.text.AppText

/**
 * 纯原生 HyperOS 4 风格浮动操作按钮。
 *
 * [containerColor] / [contentColor] 为 null 时默认取家族强调色容器（`brandContainer`）与强调色（`brand`）；
 * E-Ink 主题下自动退化为无阴影描边外观，确保墨水屏清晰可辨。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tooltipText: String? = null,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val tooltip = tooltipText
    if (tooltip != null) {
        Box(modifier = modifier) {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above,
                ),
                tooltip = {
                    ProvideAppDensity {
                        PlainTooltip(
                            containerColor = LocalHyperColors.current.surfaceCard,
                            contentColor = LocalHyperColors.current.textPrimary,
                        ) { AppText(tooltip) }
                    }
                },
                state = rememberTooltipState(),
            ) {
                NativeFloatingActionButton(
                    modifier = Modifier,
                    onClick = onClick,
                    tooltipText = tooltip,
                    icon = icon,
                    containerColor = containerColor,
                    contentColor = contentColor,
                    content = content,
                )
            }
        }
    } else {
        NativeFloatingActionButton(
            modifier = modifier,
            onClick = onClick,
            tooltipText = tooltip,
            icon = icon,
            containerColor = containerColor,
            contentColor = contentColor,
            content = content,
        )
    }
}

@Composable
private fun NativeFloatingActionButton(
    modifier: Modifier,
    onClick: () -> Unit,
    tooltipText: String?,
    icon: ImageVector?,
    containerColor: Color?,
    contentColor: Color?,
    content: (@Composable () -> Unit)?,
) {
    val hyperColors = LocalHyperColors.current
    val isEInkTheme = LocalAppUiConfiguration.current.isEInkTheme
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = HyperShapes.Medium

    val resolvedContainer = containerColor
        ?: if (isEInkTheme) hyperColors.surfaceBase else hyperColors.brandContainer
    val resolvedContent = contentColor
        ?: if (isEInkTheme) hyperColors.textPrimary else hyperColors.brand

    val outlineModifier = when {
        isEInkTheme -> modifier.border(1.5.dp, hyperColors.textPrimary, shape)
        hyperColors.isDark -> modifier.border(0.5.dp, hyperColors.hairline, shape)
        else -> modifier
    }

    FloatingActionButton(
        onClick = {
            HyperHaptics.keyTap(view)
            onClick()
        },
        modifier = outlineModifier.hyperPressScale(interactionSource = interactionSource, pressedScale = 0.94f),
        shape = shape,
        containerColor = resolvedContainer,
        contentColor = resolvedContent,
        interactionSource = interactionSource,
        elevation = if (isEInkTheme) {
            FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
            )
        } else {
            FloatingActionButtonDefaults.elevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp,
            )
        },
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = tooltipText,
            )
        } else {
            content?.invoke()
        }
    }
}

/** 浮动操作菜单条目数据模型。 */
data class FabMenuItem(
    val icon: ImageVector,
    val label: String,
    val action: () -> Unit,
)

/**
 * 纯原生可展开浮动操作按钮菜单。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppFloatingActionButtonMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<FabMenuItem>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val view = LocalView.current
    FloatingActionButtonMenu(
        modifier = modifier,
        expanded = expanded,
        button = {
            ToggleFloatingActionButton(
                modifier = Modifier
                    .animateFloatingActionButton(
                        visible = visible,
                        alignment = Alignment.BottomEnd,
                    )
                    .focusRequester(focusRequester),
                checked = expanded,
                onCheckedChange = {
                    HyperHaptics.tick(view)
                    onExpandedChange(!expanded)
                },
            ) {
                val imageVector by remember {
                    derivedStateOf {
                        if (checkedProgress > 0.5f) Icons.Filled.Close
                        else Icons.AutoMirrored.Filled.MenuOpen
                    }
                }
                Icon(
                    imageVector = imageVector,
                    contentDescription = stringResource(R.string.menu),
                    modifier = Modifier.animateIcon({ checkedProgress }),
                )
            }
        },
    ) {
        items.forEach { (icon, label, action) ->
            FloatingActionButtonMenuItem(
                onClick = {
                    HyperHaptics.keyTap(view)
                    action()
                    onExpandedChange(false)
                },
                icon = { Icon(icon, contentDescription = null) },
                text = { Text(text = label, color = LegadoTheme.colorScheme.onSurface) },
            )
        }
    }
}
