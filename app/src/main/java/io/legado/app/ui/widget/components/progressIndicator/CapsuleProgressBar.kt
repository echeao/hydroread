package io.legado.app.ui.widget.components.progressIndicator

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperSprings
import io.legado.app.ui.theme.LocalHyperColors

/**
 * HyperOS 4 家族纯矢量零斜切胶囊进度条。
 *
 * 严格遵循家族防坑规范：
 * - 纯矢量 `Canvas` + `drawRoundRect` 绘制，杜绝外层圆角削切导致极小进度出现斜三角；
 * - 极小正占比（`> 0.002f`）自动保证 `fillWidth >= size.height`，呈现饱满圆润的圆点；
 * - 进度变化采用物理弹簧 [HyperSprings.chart] 平滑展开。
 */
@Composable
fun CapsuleProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    color: Color = LocalHyperColors.current.brand,
    trackColor: Color = LocalHyperColors.current.surfaceSubtle,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = HyperSprings.chart(),
        label = "CapsuleProgressBar",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = radius,
        )
        if (animatedProgress > 0.002f && size.width > 0f) {
            val fillWidth = (size.width * animatedProgress).coerceIn(
                minimumValue = size.height.coerceAtMost(size.width),
                maximumValue = size.width,
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(color.copy(alpha = 0.85f), color),
                    startX = 0f,
                    endX = fillWidth,
                ),
                size = Size(fillWidth, size.height),
                cornerRadius = radius,
            )
        }
    }
}

/**
 * 格式化进度百分比（遵循家族反误导规范：`0 < ratio < 1%` 统一显示 `<1%`）。
 */
fun formatHyperProgressPercent(progress: Float): String {
    val clamped = progress.coerceIn(0f, 1f)
    val percent = clamped * 100f
    return when {
        clamped <= 0f -> "0%"
        percent < 1f -> "<1%"
        else -> "${percent.toInt()}%"
    }
}
