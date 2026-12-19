package io.legado.app.ui.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

/** 底部悬浮 Dock 及手势条占用的高度，供所有列表底留白避让。 */
internal val LocalBottomOverlayPadding = compositionLocalOf { 0.dp }

/** 在不改变自身占位宽度的前提下向外对称延展绘制区域。 */
internal fun Modifier.extendIntoHorizontalPadding(padding: Dp): Modifier {
    if (padding == 0.dp) return this
    return layout { measurable, constraints ->
        val inset = if (constraints.hasBoundedWidth) padding.roundToPx() else 0
        val child = measurable.measure(constraints.offset(horizontal = 2 * inset))
        layout(child.width - 2 * inset, child.height) {
            child.place(-inset, 0)
        }
    }
}

/** 全局页面左右基准线：严格锁定 16.dp（HyperOS 4 家族几何红线）。 */
@Composable
fun Modifier.adaptiveHorizontalPadding(): Modifier = this.padding(horizontal = 16.dp)

@Composable
fun Modifier.adaptiveHorizontalPaddingTab(): Modifier = this.padding(start = 0.dp, end = 16.dp)

@Composable
fun Modifier.adaptiveHorizontalPadding(vertical: Dp): Modifier =
    this.padding(horizontal = 16.dp, vertical = vertical)

@Composable
fun Modifier.adaptiveVerticalPadding(): Modifier = this.padding(horizontal = 8.dp)

@Composable
fun adaptiveHorizonalPadding(): PaddingValues = PaddingValues(horizontal = 16.dp)

@Composable
fun adaptiveContentPaddingOnlyVertical(
    top: Dp,
    bottom: Dp,
): PaddingValues = PaddingValues(
    top = top,
    bottom = bottom,
    start = 0.dp,
    end = 0.dp,
)

@Composable
fun adaptiveContentPadding(
    top: Dp,
    bottom: Dp,
): PaddingValues = PaddingValues(
    top = top + 12.dp,
    bottom = bottom,
    start = 16.dp,
    end = 16.dp,
)

@Composable
fun adaptiveContentPadding(
    top: Dp,
    bottom: Dp,
    horizontal: Dp,
): PaddingValues = PaddingValues(
    top = top + 12.dp,
    bottom = bottom,
    start = horizontal,
    end = horizontal,
)

@Composable
fun adaptiveContentPadding(
    top: Dp,
    bottom: Dp,
    start: Dp,
    end: Dp,
): PaddingValues = PaddingValues(
    top = top + 12.dp,
    bottom = bottom,
    start = start,
    end = end,
)

/** 书架封面网格外缘内边距（保证首尾封面与全局 16.dp 基准线严格对齐）。 */
val BookshelfCoverInnerInset: Dp = 4.dp

@Composable
fun bookshelfCoverGridSidePadding(): Dp = 12.dp

@Composable
fun adaptiveContentPaddingBookshelf(
    top: Dp,
    bottom: Dp,
    horizontal: Dp = 16.dp,
    edgeToEdge: Boolean = false,
): PaddingValues {
    val side = if (edgeToEdge) 0.dp else horizontal
    return PaddingValues(
        top = top + 8.dp,
        bottom = bottom,
        start = side,
        end = side,
    )
}

@Composable
fun adaptiveContentPaddingBookshelfCoverGrid(
    top: Dp,
    bottom: Dp,
    immersive: Boolean = false,
): PaddingValues {
    val side = if (immersive) 4.dp else bookshelfCoverGridSidePadding()
    return PaddingValues(
        top = top + 8.dp,
        bottom = bottom,
        start = side,
        end = side,
    )
}

@Composable
fun adaptiveContentPaddingNoTop(
    bottom: Dp,
): PaddingValues = PaddingValues(
    top = 0.dp,
    bottom = bottom,
    start = 16.dp,
    end = 16.dp,
)

@Composable
fun adaptiveContentPaddingNoTop(
    bottom: Dp,
    horizontal: Dp,
): PaddingValues = PaddingValues(
    top = 0.dp,
    bottom = bottom,
    start = horizontal,
    end = horizontal,
)

@Composable
fun adaptiveContentPaddingOnlyTop(
    top: Dp,
): PaddingValues = PaddingValues(
    top = top + 12.dp,
    bottom = 0.dp,
    start = 16.dp,
    end = 16.dp,
)

@Composable
fun adaptiveHorizontalPaddingValues(): PaddingValues = PaddingValues(horizontal = 16.dp)

@Composable
fun adaptiveVerticalPaddingValues(
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
): PaddingValues = PaddingValues(top = top, bottom = bottom)

@Composable
fun adaptiveSpacing(): Dp = 12.dp
