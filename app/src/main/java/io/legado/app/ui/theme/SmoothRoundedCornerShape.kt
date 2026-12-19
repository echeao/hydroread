package io.legado.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * G2 连续曲率平滑圆角（HyperOS / Apple Squircle 风格）。
 *
 * 采用三阶贝塞尔曲线消除普通圆角在直线与圆弧衔接处的曲率突变：
 * - 经典平滑度：[smoothing] = 0.6f；
 * - 角部延伸系数：extFactor = 1 + 0.46 * smoothing（约 1.276f），
 *   通过 `min(r * extFactor, halfSide)` 严格防止极端宽高比时路径自相交；
 * - 控制点比例：ctrlFactor = 0.55228475f * (1 - 0.14 * smoothing)。
 */
@Immutable
data class SmoothRoundedCornerShape(
    val topStart: Dp,
    val topEnd: Dp,
    val bottomEnd: Dp,
    val bottomStart: Dp,
    val smoothing: Float = 0.6f,
) : Shape {

    constructor(
        cornerRadius: Dp,
        smoothing: Float = 0.6f,
    ) : this(
        topStart = cornerRadius,
        topEnd = cornerRadius,
        bottomEnd = cornerRadius,
        bottomStart = cornerRadius,
        smoothing = smoothing,
    )

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) {
            return Outline.Generic(Path())
        }

        val halfW = width * 0.5f
        val halfH = height * 0.5f
        val maxRadius = min(halfW, halfH)
        val clampedSmoothing = smoothing.coerceIn(0f, 1f)
        val extFactor = 1f + 0.46f * clampedSmoothing
        val ctrlFactor = 0.55228475f * (1f - 0.14f * clampedSmoothing)

        val isRtl = layoutDirection == LayoutDirection.Rtl
        val tl = with(density) { (if (isRtl) topEnd else topStart).toPx() }.coerceIn(0f, maxRadius)
        val tr = with(density) { (if (isRtl) topStart else topEnd).toPx() }.coerceIn(0f, maxRadius)
        val br = with(density) { (if (isRtl) bottomStart else bottomEnd).toPx() }.coerceIn(0f, maxRadius)
        val bl = with(density) { (if (isRtl) bottomEnd else bottomStart).toPx() }.coerceIn(0f, maxRadius)

        val tlExtX = min(tl * extFactor, halfW)
        val tlExtY = min(tl * extFactor, halfH)
        val trExtX = min(tr * extFactor, halfW)
        val trExtY = min(tr * extFactor, halfH)
        val brExtX = min(br * extFactor, halfW)
        val brExtY = min(br * extFactor, halfH)
        val blExtX = min(bl * extFactor, halfW)
        val blExtY = min(bl * extFactor, halfH)

        val path = Path().apply {
            // 顶边起点
            moveTo(tlExtX, 0f)
            lineTo(width - trExtX, 0f)

            // 右上角 G2 曲线
            if (tr > 0f) {
                cubicTo(
                    x1 = width - tr * (1f - ctrlFactor),
                    y1 = 0f,
                    x2 = width,
                    y2 = tr * (1f - ctrlFactor),
                    x3 = width,
                    y3 = trExtY,
                )
            } else {
                lineTo(width, 0f)
            }

            // 右边
            lineTo(width, height - brExtY)

            // 右下角 G2 曲线
            if (br > 0f) {
                cubicTo(
                    x1 = width,
                    y1 = height - br * (1f - ctrlFactor),
                    x2 = width - br * (1f - ctrlFactor),
                    y2 = height,
                    x3 = width - brExtX,
                    y3 = height,
                )
            } else {
                lineTo(width, height)
            }

            // 底边
            lineTo(blExtX, height)

            // 左下角 G2 曲线
            if (bl > 0f) {
                cubicTo(
                    x1 = bl * (1f - ctrlFactor),
                    y1 = height,
                    x2 = 0f,
                    y2 = height - bl * (1f - ctrlFactor),
                    x3 = 0f,
                    y3 = height - blExtY,
                )
            } else {
                lineTo(0f, height)
            }

            // 左边
            lineTo(0f, tlExtY)

            // 左上角 G2 曲线
            if (tl > 0f) {
                cubicTo(
                    x1 = 0f,
                    y1 = tl * (1f - ctrlFactor),
                    x2 = tl * (1f - ctrlFactor),
                    y2 = 0f,
                    x3 = tlExtX,
                    y3 = 0f,
                )
            } else {
                lineTo(0f, 0f)
            }

            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * 家族 4 档标准几何圆角 + 胶囊形状（全局严格收敛，禁止随意造圆角档位）。
 */
object HyperShapes {
    /** 12.dp：书封、微型标签、分段内块、筛选小芯片 */
    val Small = SmoothRoundedCornerShape(12.dp)

    /** 16.dp：输入框、搜索槽、按钮、紧凑内嵌块 */
    val Medium = SmoothRoundedCornerShape(16.dp)

    /** 20.dp：主体分组卡片、列表卡片 */
    val Card = SmoothRoundedCornerShape(20.dp)

    /** 28.dp：悬浮浮岛、底部弹簧抽屉、Hero 续读主卡 */
    val Sheet = SmoothRoundedCornerShape(28.dp)

    /** 28.dp 仅顶部平滑圆角：贴底抽屉 */
    val SheetTop = SmoothRoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomEnd = 0.dp,
        bottomStart = 0.dp,
    )

    /** 完整胶囊：悬浮 Dock、顶栏胶囊、状态徽标、搜索胶囊 */
    val Pill = CircleShape
}
