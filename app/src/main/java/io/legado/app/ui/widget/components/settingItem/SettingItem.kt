package io.legado.app.ui.widget.components.settingItem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperSprings
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.card.SettingCard
import io.legado.app.ui.widget.components.menu.AppChoiceDropdown
import io.legado.app.ui.widget.components.menu.AppChoiceOption
import io.legado.app.ui.widget.components.text.AppText
import kotlinx.collections.immutable.ImmutableList

/**
 * 氢阅读统一设置行组件（HyperOS 4 纯原生实现）。
 *
 * - 采用家族 [LocalHyperColors.surfaceCard] 底板与分层文字色，当前取值 [option] 自动启用等宽数字 `tnum`；
 * - 支持单击、长按、展开面板 [expandContent] 以及声明式单选下拉 [choiceOptions]；
 * - 完整保留既有参数签名与无障碍语义（Role / ToggleableState / StateDescription）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingItem(
    modifier: Modifier = Modifier,
    painter: Painter? = null,
    imageVector: ImageVector? = null,
    color: Color? = null,
    cornerRadius: Dp = 4.dp,
    title: String,
    description: String? = null,
    option: String? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    choiceOptions: ImmutableList<AppChoiceOption>? = null,
    choiceSelectedId: String? = null,
    onChoiceSelect: ((String) -> Unit)? = null,
    choiceUnavailableIds: Set<String> = emptySet(),
    onChoiceUnavailableSelected: ((String) -> Unit)? = null,
    choiceCommitAfterDismiss: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    semanticRole: Role? = null,
    semanticStateDescription: String? = null,
    semanticToggleState: Boolean? = null,
    expanded: Boolean = false,
    onExpandChange: ((Boolean) -> Unit)? = null,
    expandContent: (@Composable ColumnScope.() -> Unit)? = null,
    interactive: Boolean = true,
) {
    val hyperColors = LocalHyperColors.current
    var showMenu by remember { mutableStateOf(false) }
    val menuOptions = choiceOptions
    val menuSelect = onChoiceSelect
    val hasChoiceMenu = menuOptions != null && menuSelect != null
    val isExpandable = expandContent != null && onExpandChange != null

    val menu: @Composable BoxScope.() -> Unit = {
        if (menuOptions != null && menuSelect != null) {
            AppChoiceDropdown(
                options = menuOptions,
                selectedId = choiceSelectedId,
                onSelect = menuSelect,
                title = title,
                modifier = Modifier.matchParentSize(),
                unavailableIds = choiceUnavailableIds,
                onUnavailableSelected = onChoiceUnavailableSelected,
                commitAfterDismiss = choiceCommitAfterDismiss,
                embeddedExpanded = showMenu,
                onDismissRequest = { showMenu = false },
            )
        }
    }

    val rowModifier = Modifier
        .semantics(mergeDescendants = true) {
            semanticRole?.let { role = it }
            semanticStateDescription?.let { stateDescription = it }
            semanticToggleState?.let {
                toggleableState = if (it) ToggleableState.On else ToggleableState.Off
            }
            if (!enabled) disabled()
        }
        .then(
            if (interactive) {
                Modifier.combinedClickable(
                    interactionSource = null,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    role = semanticRole,
                    onClick = {
                        when {
                            hasChoiceMenu -> showMenu = true
                            isExpandable -> onExpandChange.invoke(!expanded)
                            else -> onClick?.invoke()
                        }
                    },
                    onLongClick = {
                        if (hasChoiceMenu) showMenu = true
                        onLongClick?.invoke()
                    },
                )
            } else {
                Modifier
            }
        )

    val contentAlpha = if (enabled) 1f else 0.45f
    val leading: (@Composable () -> Unit)? = if (painter != null || imageVector != null) {
        {
            val tint = hyperColors.textSecondary.copy(alpha = contentAlpha)
            if (painter != null) {
                Icon(painter = painter, contentDescription = null, tint = tint)
            } else if (imageVector != null) {
                Icon(imageVector = imageVector, contentDescription = null, tint = tint)
            }
        }
    } else null

    val supporting: (@Composable () -> Unit)? = if (description != null || option != null) {
        {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                description?.let {
                    AppText(
                        text = it,
                        style = LegadoTheme.typography.bodySmallEmphasized,
                        color = hyperColors.textSecondary.copy(alpha = contentAlpha),
                    )
                }
                option?.let {
                    AppText(
                        text = it,
                        style = LegadoTheme.typography.labelMediumEmphasized.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = hyperColors.brand.copy(alpha = contentAlpha),
                    )
                }
            }
        }
    } else null

    val trailing: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            if (isExpandable && trailingContent == null) {
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = HyperSprings.tabSwitch(),
                    label = "SettingItemArrow",
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = hyperColors.textSecondary.copy(alpha = contentAlpha),
                    modifier = Modifier.rotate(rotation),
                )
            } else {
                trailingContent?.invoke()
            }
            menu()
        }
    }

    val titleContent: @Composable () -> Unit = {
        AppText(
            text = title,
            style = LegadoTheme.typography.titleMedium,
            color = hyperColors.textPrimary.copy(alpha = contentAlpha),
        )
    }

    SettingCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = cornerRadius,
        colors = CardDefaults.cardColors(
            containerColor = color ?: hyperColors.surfaceCard,
        ),
    ) {
        Column {
            ListItem(
                modifier = rowModifier,
                leadingContent = leading,
                supportingContent = supporting,
                trailingContent = trailing,
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                content = titleContent,
            )

            if (isExpandable) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(expandFrom = Alignment.Top),
                    exit = shrinkVertically(shrinkTowards = Alignment.Top),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 8.dp),
                    ) {
                        expandContent.invoke(this)
                    }
                }
            }
        }
    }
}
