package io.legado.app.ui.widget.components.menuItem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.ProvideAppDensity
import io.legado.app.ui.theme.rememberOpaqueColorScheme

internal val LocalUseWindowPopupForMochiMenu = staticCompositionLocalOf { false }

/**
 * 玻璃菜单锚点描述符（保留纯原生兼容壳以保持对外参数签名稳定）。
 */
@Stable
class GlassMenuAnchor(
    val anchor: Any? = null,
    val bounds: Rect = Rect.Zero,
    val icon: (@Composable () -> Unit)? = null,
)

/**
 * 氢阅读圆角下拉菜单容器（HyperOS 4 纯原生 Material 3 实现）。
 *
 * - 默认采用家族 [HyperShapes.Card]（20.dp 平滑圆角）与 [LocalHyperColors.surfaceCard] 底板；
 * - 暗色模式附带 0.5.dp `hairline` 微轮廓，浅色模式保持纯净无生硬灰框。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RoundDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = HyperShapes.Card,
    shadowElevation: Dp = 6.dp,
    verticalSpacing: Dp = 4.dp,
    mochiAnchorMaxWidth: Dp = Dp.Unspecified,
    glassAnchor: GlassMenuAnchor? = null,
    content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    val colorScheme = rememberOpaqueColorScheme()
    val border = if (hyperColors.isDark) BorderStroke(0.5.dp, hyperColors.hairline) else null

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        // 统一限制最大弹出高度为 420.dp（内部自动滚动），杜绝超长溢出菜单从状态栏垂到屏幕底端
        modifier = modifier.heightIn(max = 420.dp),
        shape = shape,
        shadowElevation = shadowElevation,
        containerColor = hyperColors.surfaceCard,
        border = border,
    ) {
        ProvideAppDensity {
            MaterialExpressiveTheme(
                colorScheme = colorScheme,
                typography = Typography(),
                motionScheme = MotionScheme.expressive(),
                shapes = Shapes(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                ) {
                    content(onDismissRequest)
                }
            }
        }
    }
}

/**
 * 氢阅读懒加载圆角下拉菜单容器（用于长列表菜单，避免全量组合）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RoundDropdownMenuLazy(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = HyperShapes.Card,
    shadowElevation: Dp = 6.dp,
    verticalSpacing: Dp = 4.dp,
    maxHeight: Dp = Dp.Unspecified,
    menuWidth: Dp = 280.dp,
    content: LazyListScope.(dismiss: () -> Unit) -> Unit,
) {
    // 在进入 Popup 独立组合之前先按宿主窗口安全区解析最大高度
    val density = LocalDensity.current
    val windowHeight = LocalWindowInfo.current.containerSize.height
    val safeInsets = WindowInsets.safeDrawing
    val viewportHeight = if (maxHeight.isSpecified) maxHeight else with(density) {
        (windowHeight - safeInsets.getTop(this) - safeInsets.getBottom(this))
            .coerceAtLeast(0).toDp().minus(48.dp).coerceAtLeast(48.dp)
    }
    val hyperColors = LocalHyperColors.current
    val colorScheme = rememberOpaqueColorScheme()
    val border = if (hyperColors.isDark) BorderStroke(0.5.dp, hyperColors.hairline) else null

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        // 统一限制最大弹出高度为 420.dp（内部自动滚动），杜绝超长溢出菜单从状态栏垂到屏幕底端
        modifier = modifier.heightIn(max = 420.dp),
        shape = shape,
        shadowElevation = shadowElevation,
        containerColor = hyperColors.surfaceCard,
        border = border,
    ) {
        ProvideAppDensity {
            MaterialExpressiveTheme(
                colorScheme = colorScheme,
                typography = Typography(),
                motionScheme = MotionScheme.expressive(),
                shapes = Shapes(),
            ) {
                LazyMenuViewport(menuWidth, viewportHeight) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(verticalSpacing)) {
                        content(onDismissRequest)
                    }
                }
            }
        }
    }
}

/**
 * 为 Popup 内的 [LazyColumn] 提供确定性的固有尺寸边界，避免父容器按 intrinsic 测量时坍缩为 0 高度。
 */
@Composable
internal fun LazyMenuViewport(width: Dp, maxHeight: Dp, content: @Composable () -> Unit) {
    val policy = remember(width, maxHeight) {
        object : MeasurePolicy {
            override fun MeasureScope.measure(
                measurables: List<Measurable>,
                constraints: Constraints,
            ): MeasureResult {
                val widthPx = constraints.constrainWidth(width.roundToPx())
                val heightPx = constraints.constrainHeight(maxHeight.roundToPx())
                val child = measurables.single().measure(
                    constraints.copy(
                        minWidth = widthPx,
                        maxWidth = widthPx,
                        minHeight = 0,
                        maxHeight = heightPx,
                    ),
                )
                return layout(
                    widthPx,
                    constraints.constrainHeight(child.height),
                ) { child.placeRelative(0, 0) }
            }

            override fun IntrinsicMeasureScope.minIntrinsicWidth(
                measurables: List<IntrinsicMeasurable>,
                height: Int,
            ) = width.roundToPx()

            override fun IntrinsicMeasureScope.maxIntrinsicWidth(
                measurables: List<IntrinsicMeasurable>,
                height: Int,
            ) = width.roundToPx()

            override fun IntrinsicMeasureScope.minIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int,
            ) = maxHeight.roundToPx()

            override fun IntrinsicMeasureScope.maxIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int,
            ) = maxHeight.roundToPx()
        }
    }
    Layout(content = content, measurePolicy = policy)
}
