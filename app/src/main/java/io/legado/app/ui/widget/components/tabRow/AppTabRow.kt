package io.legado.app.ui.widget.components.tabRow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.fadingEdge
import io.legado.app.ui.widget.components.text.AppText
import kotlin.math.ceil
import kotlin.math.floor

/**
 * 氢阅读原生顶部标签栏（HyperOS 4 纯原生 Material 3 实现）。
 *
 * - 支持可滚动与等宽两种布局，右侧可选挂载独立操作按钮 [trailingAction]；
 * - 选中态使用家族品牌主色 [LocalHyperColors.brand]，未选中态使用次级墨色，切换附带轻触分段振感。
 */
@Composable
fun AppTabRow(
    tabTitles: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isScrollable: Boolean = true,
    horizontalPadding: Dp = 0.dp,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val startPadding = horizontalPadding.coerceAtLeast(0.dp)
    val endPadding = if (trailingAction == null) startPadding else 16.dp
    val rowModifier = modifier.padding(start = startPadding, end = endPadding)

    if (trailingAction == null) {
        AppTabRowContent(tabTitles, selectedTabIndex, onTabSelected, rowModifier, isScrollable)
    } else {
        Row(
            modifier = rowModifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTabRowContent(tabTitles, selectedTabIndex, onTabSelected, Modifier.weight(1f), isScrollable)
            // 保持弹窗锚点与触发器处于同一布局节点，避免被水平滚动或渐隐裁剪
            Box { trailingAction() }
        }
    }
}

@Composable
private fun AppTabRowContent(
    tabTitles: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier,
    isScrollable: Boolean,
) {
    if (tabTitles.isEmpty()) return
    val safeIndex = selectedTabIndex.coerceIn(tabTitles.indices)

    if (isScrollable) {
        val scrollState = rememberScrollState()
        PrimaryScrollableTabRow(
            selectedTabIndex = safeIndex,
            scrollState = scrollState,
            edgePadding = 0.dp,
            divider = { },
            containerColor = Color.Transparent,
            minTabWidth = 0.dp,
            modifier = modifier.fadingEdge(scrollState, gradientWidth = 16.dp),
        ) {
            tabTitles.forEachIndexed { index, title ->
                AppTab(
                    selected = safeIndex == index,
                    onClick = { onTabSelected(index) },
                    title = title,
                )
            }
        }
    } else {
        PrimaryTabRow(
            selectedTabIndex = safeIndex,
            divider = { },
            containerColor = Color.Transparent,
            modifier = modifier,
        ) {
            tabTitles.forEachIndexed { index, title ->
                AppTab(
                    selected = safeIndex == index,
                    onClick = { onTabSelected(index) },
                    title = title,
                )
            }
        }
    }
}

/**
 * 计算水平滚动标签栏中需要离屏采样的可见区间（含两侧各 1 项预取）。
 * 保留为纯计算函数，供单元测试与可见窗口裁剪复用。
 */
internal fun computeGlassTabSamplingRange(
    tabCount: Int,
    hasOverflow: Boolean,
    isRtl: Boolean,
    scrollValue: Float,
    viewportSize: Int,
    shadowPaddingPx: Int,
    tabWidthPx: Float,
    gapPx: Int,
): IntRange {
    if (tabCount <= 0) return IntRange.EMPTY
    val full = 0 until tabCount
    if (!hasOverflow || isRtl) return full
    val step = tabWidthPx + gapPx
    if (step <= 0f) return full
    val first = floor((scrollValue - shadowPaddingPx) / step).toInt() - 1
    val visible = ceil(viewportSize / step).toInt() + 2
    val start = first.coerceAtLeast(0)
    val end = (start + visible + 1).coerceAtMost(tabCount)
    return start until end.coerceAtLeast(start)
}

@Composable
private fun AppTab(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    Tab(
        selected = selected,
        onClick = {
            if (!selected) HyperHaptics.segmentTick(view)
            onClick()
        },
        text = {
            AppText(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = LegadoTheme.typography.labelLargeEmphasized,
                modifier = Modifier.padding(horizontal = 8.dp),
                color = if (selected) hyperColors.brand else hyperColors.textSecondary,
            )
        },
    )
}
