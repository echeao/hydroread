package io.legado.app.ui.widget.components.modalBottomSheet

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.SheetValue.Expanded
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.LocalLegadoThemeColors
import io.legado.app.ui.theme.ProvideAppDensity
import io.legado.app.ui.widget.components.alert.DisableEInkDialogWindowEffects
import io.legado.app.ui.widget.components.button.series.MediumTonalButton
import io.legado.app.ui.widget.components.button.series.SmallTonalButton
import io.legado.app.ui.widget.components.menu.AppAction
import io.legado.app.ui.widget.components.menu.AppActionGroup
import io.legado.app.ui.widget.components.menu.AppActionMenu
import io.legado.app.ui.widget.components.menu.AppMenuAnchor
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * 底部抽屉布局预设枚举（保留以向后兼容既有业务页面调用参数）。
 */
enum class MochiSheetLayout {
    /** 按内容高度停靠，超过可用高度时停在全屏；滚动由调用方自己的容器负责。 */
    HalfScreen,

    /** 同 [HalfScreen]；保留名称以兼容已有调用方。 */
    FullScreen,

    /** 按内容高度停靠，超过可用高度时停在全屏；面板自带可滚正文。 */
    Compact,

    /** 同 [Compact]，显式声明贴合内容。 */
    FitContent,

    /** 使用标准窗口级模态抽屉。 */
    Compatibility,
}

/**
 * 数据驱动模态底部抽屉重载：当 [data] 非空时自动展开并将非空值传给 [content]，
 * 兼顾退场过渡动画期间保持最后一份有效数据不闪白。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppModalBottomSheet(
    data: T?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    startSheetAction: SheetAction? = null,
    endSheetAction: SheetAction? = null,
    startSheetActions: ImmutableList<SheetAction> = persistentListOf(),
    endSheetActions: ImmutableList<SheetAction> = persistentListOf(),
    animateContentSize: Boolean = true,
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.modalWindowInsets },
    contentPaddingEnabled: Boolean = true,
    sheetGesturesEnabled: Boolean = true,
    mochiLayout: MochiSheetLayout = MochiSheetLayout.HalfScreen,
    windowPresentation: Boolean = false,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    var lastData by remember { mutableStateOf(data) }
    if (data != null) lastData = data
    val current = data ?: lastData
    AppModalBottomSheet(
        show = data != null,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        startSheetAction = startSheetAction,
        endSheetAction = endSheetAction,
        startSheetActions = startSheetActions,
        endSheetActions = endSheetActions,
        animateContentSize = animateContentSize,
        contentWindowInsets = contentWindowInsets,
        contentPaddingEnabled = contentPaddingEnabled,
        sheetGesturesEnabled = sheetGesturesEnabled,
        mochiLayout = mochiLayout,
        windowPresentation = windowPresentation,
    ) {
        if (current != null) {
            content(current)
        }
    }
}

/**
 * 氢阅读统一模态底部抽屉（HyperOS 4 纯原生 Material 3 实现）。
 *
 * - 顶部圆角采用家族 [HyperShapes.SheetTop]（28.dp G2 平滑圆角）；
 * - 底板色彩采用 [LocalHyperColors.surfaceCard]（暗色锁定 `#18181A`），顶部把手采用柔和胶囊；
 * - 保持与既有调用方 100% 兼容的参数签名与头部声明式按钮/下拉菜单能力。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppModalBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    startSheetAction: SheetAction? = null,
    endSheetAction: SheetAction? = null,
    startSheetActions: ImmutableList<SheetAction> = persistentListOf(),
    endSheetActions: ImmutableList<SheetAction> = persistentListOf(),
    animateContentSize: Boolean = true,
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.modalWindowInsets },
    contentPaddingEnabled: Boolean = true,
    sheetGesturesEnabled: Boolean = true,
    mochiLayout: MochiSheetLayout = MochiSheetLayout.HalfScreen,
    windowPresentation: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!show) return

    val colorScheme = LocalLegadoThemeColors.current.colorScheme
    val hyperColors = LocalHyperColors.current
    val sheetContainerColor = hyperColors.surfaceCard
    val sheetContentColor = hyperColors.textPrimary
    val sheetDragHandleColor = hyperColors.textTertiary

    val startActions = resolveSheetActions(startSheetAction, startSheetActions)
    val endActions = resolveSheetActions(endSheetAction, endSheetActions)
    val startSlot = sheetActionSlot(startActions)
    val endSlot = sheetActionSlot(endActions)

    val sheetState = rememberBottomSheetState(
        initialValue = Hidden,
        enabledValues = setOf(Hidden, Expanded),
    )
    val density = LocalDensity.current
    val maxHeight = with(density) {
        val containerHeight = LocalWindowInfo.current.containerSize.height.toDp()
        containerHeight * 0.8f
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        motionScheme = MotionScheme.expressive(),
        shapes = Shapes(),
    ) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = HyperShapes.SheetTop,
            containerColor = sheetContainerColor,
            contentColor = sheetContentColor,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 14.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(HyperShapes.Pill)
                        .background(sheetDragHandleColor.copy(alpha = 0.45f)),
                )
            },
            contentWindowInsets = contentWindowInsets,
            sheetGesturesEnabled = sheetGesturesEnabled,
        ) {
            DisableEInkDialogWindowEffects()
            ProvideAppDensity {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let {
                            if (contentPaddingEnabled) {
                                it.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                            } else {
                                it
                            }
                        }
                        .heightIn(max = maxHeight)
                        .let { contentModifier ->
                            if (animateContentSize) contentModifier.animateContentSize() else contentModifier
                        }
                        .then(modifier),
                ) {
                    SheetHeader(
                        title = title,
                        startAction = startSlot,
                        endAction = endSlot,
                        contentPaddingEnabled = contentPaddingEnabled,
                    ) { text ->
                        Text(
                            text = text,
                            style = LegadoTheme.typography.titleMediumEmphasized,
                            color = sheetContentColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 56.dp),
                        )
                    }

                    content()
                }
            }
        }
    }
}

/** 标题居中，两侧操作贴边；三者都没有时不占高度。 */
@Composable
private fun SheetHeader(
    title: String?,
    startAction: @Composable (() -> Unit)?,
    endAction: @Composable (() -> Unit)?,
    contentPaddingEnabled: Boolean,
    titleContent: @Composable (String) -> Unit,
) {
    if (title.isNullOrEmpty() && startAction == null && endAction == null) return
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (startAction != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .let { if (contentPaddingEnabled) it else it.padding(start = 16.dp) },
            ) {
                startAction()
            }
        }

        if (!title.isNullOrEmpty()) titleContent(title)

        if (endAction != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .let { if (contentPaddingEnabled) it else it.padding(end = 16.dp) },
            ) {
                endAction()
            }
        }
    }
}

/** 一侧的声明式操作：单数与复数槽合并，复数优先。空列表代表该侧什么都不显示。 */
private fun resolveSheetActions(
    single: SheetAction?,
    many: ImmutableList<SheetAction>,
): List<SheetAction> = when {
    many.isNotEmpty() -> many
    single != null -> listOf(single)
    else -> emptyList()
}

/** 声明式操作渲染成按钮；空列表时该侧不占位。 */
private fun sheetActionSlot(
    actions: List<SheetAction>,
): (@Composable () -> Unit)? = when {
    actions.isEmpty() -> null
    else -> ({ SheetActions(actions) })
}

/** 一至多颗声明式操作，多颗按 4dp 紧凑排列。 */
@Composable
private fun SheetActions(actions: List<SheetAction>) {
    if (actions.size == 1) {
        SheetActionButton(actions[0])
        return
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { SheetActionButton(it) }
    }
}

@Composable
private fun SheetActionButton(action: SheetAction) {
    val hasMenu = action.menu.isNotEmpty()
    var menuExpanded by remember { mutableStateOf(false) }
    val onClick: () -> Unit = if (hasMenu) {
        { menuExpanded = true }
    } else {
        action.onClick ?: {}
    }
    Box(contentAlignment = Alignment.Center) {
        if (action.compact) {
            SmallTonalButton(
                onClick = onClick,
                modifier = action.modifier,
                enabled = action.enabled,
                selected = action.selected,
                icon = action.icon,
                text = action.text,
                contentDescription = action.contentDescription,
            )
        } else {
            MediumTonalButton(
                onClick = onClick,
                modifier = action.modifier,
                enabled = action.enabled,
                selected = action.selected,
                icon = action.icon,
                text = action.text,
                contentDescription = action.contentDescription,
            )
        }
        if (hasMenu) {
            AppActionMenu(
                groups = remember(action.menu) { action.menu.toAppActionGroups() },
                onAction = { id ->
                    menuExpanded = false
                    action.menu.firstOrNull { it.id == id }?.onClick?.invoke()
                },
                anchor = AppMenuAnchor.Row,
                title = action.contentDescription ?: action.text,
                embeddedExpanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.matchParentSize(),
            ) {}
        }
    }
}

private fun ImmutableList<SheetMenuAction>.toAppActionGroups(): ImmutableList<AppActionGroup> =
    persistentListOf(
        AppActionGroup(
            id = "sheet_action_menu",
            actions = map { item ->
                AppAction(
                    id = item.id,
                    label = item.label,
                    enabled = item.enabled,
                    checked = item.checked,
                    icon = item.icon,
                )
            }.toImmutableList(),
        ),
    )
