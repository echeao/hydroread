package io.legado.app.ui.widget.components.tabRow

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperSprings
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.card.NormalCard
import io.legado.app.ui.widget.components.text.AppText

/**
 * 卡片式分段标签栏（HyperOS 4 纯原生实现）。
 *
 * - 支持等宽分段与水平可滚动两种布局，滚动模式下自动将选中项平滑居中；
 * - 遵循 HyperOS 4 色彩体系：选中态采用 `brandContainer` / `onBrandContainer`，未选中态采用 `surfaceCard` / `textSecondary`；
 * - 支持长按事件 [onTabLongClick] 与右侧自定义扩展插槽 [tabEndContent]。
 */
@Composable
fun CardTabRow(
    tabTitles: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onTabLongClick: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
    tabEndContent: (@Composable (Int) -> Unit)? = null,
    scrollable: Boolean = false,
) {
    if (tabTitles.isEmpty()) return

    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    val scrollState = rememberScrollState()
    val tabWidths = remember(tabTitles) { mutableStateMapOf<Int, Int>() }
    val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
    // 只有全部 tab 完成测量后的偏移才是准确的，否则会先按缺失宽度为 0 居中再回弹
    val selectedPosition = tabWidths[selectedTabIndex]
        ?.takeIf { tabWidths.size == tabTitles.size }
        ?.let { width ->
            val left = (0 until selectedTabIndex).sumOf { tabWidths[it] ?: 0 } + selectedTabIndex * gap
            left to width
        }
    LaunchedEffect(scrollable, selectedPosition, scrollState.maxValue, scrollState.viewportSize) {
        if (scrollable && selectedPosition != null) {
            val (left, width) = selectedPosition
            val offset = left - (scrollState.viewportSize - width) / 2
            scrollState.animateScrollTo(offset.coerceIn(0, scrollState.maxValue))
        }
    }
    var lastSelectedTabIndex by remember { mutableIntStateOf(selectedTabIndex) }
    val isSelectionChanged = selectedTabIndex != lastSelectedTabIndex

    SideEffect {
        lastSelectedTabIndex = selectedTabIndex
    }

    val animSpec = if (isSelectionChanged) HyperSprings.tabSwitch<Color>() else snap()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .then(
                if (scrollable) Modifier.horizontalScroll(scrollState) else Modifier
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tabTitles.forEachIndexed { index, title ->
            val selected = selectedTabIndex == index
            val containerColor by animateColorAsState(
                targetValue = if (selected) {
                    hyperColors.brandContainer
                } else {
                    hyperColors.surfaceCard
                },
                animationSpec = animSpec,
                label = "CardTabContainerColor",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    hyperColors.onBrandContainer
                } else {
                    hyperColors.textSecondary
                },
                animationSpec = animSpec,
                label = "CardTabContentColor",
            )

            NormalCard(
                onClick = {
                    if (!selected) HyperHaptics.segmentTick(view)
                    onTabSelected(index)
                },
                onLongClick = onTabLongClick?.let { { it(index) } },
                modifier = (if (scrollable) {
                    Modifier
                        .widthIn(min = 48.dp, max = 180.dp)
                        .onSizeChanged { tabWidths[index] = it.width }
                } else {
                    Modifier.weight(1f)
                }).semantics {
                    role = Role.Tab
                    this.selected = selected
                },
                containerColor = containerColor,
                contentColor = contentColor,
                cornerRadius = 12.dp,
            ) {
                Box(
                    modifier = Modifier
                        .then(if (scrollable) Modifier else Modifier.fillMaxWidth())
                        .padding(horizontal = if (scrollable) 16.dp else 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppText(
                        text = title,
                        style = LegadoTheme.typography.labelMediumEmphasized,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .then(if (scrollable) Modifier else Modifier.fillMaxWidth())
                            .padding(horizontal = if (tabEndContent == null) 0.dp else 20.dp),
                        textAlign = TextAlign.Center,
                    )
                    if (tabEndContent != null) {
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            tabEndContent(index)
                        }
                    }
                }
            }
        }
    }
}
