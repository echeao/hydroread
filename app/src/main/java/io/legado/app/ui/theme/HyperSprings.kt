package io.legado.app.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * HyperOS 4 家族物理弹簧动效谱系。
 *
 * 所有转场、折叠、按压、滑块均采用物理弹簧，支持中途任意打断并继承速度，
 * 杜绝机械线性补间造成的迟滞感。
 */
object HyperSprings {
    /** 二级页面推入/弹出：稳重跟手，无多余回弹 */
    fun <T> pagePush(): SpringSpec<T> = spring(dampingRatio = 0.92f, stiffness = 420f)

    /** 顶层 Tab / 折叠展开 / 数字滚动：迅捷可打断，连点零拖沓 */
    fun <T> tabSwitch(): SpringSpec<T> = spring(dampingRatio = 0.88f, stiffness = 520f)

    /** 底部抽屉 / 卡片浮起：饱满柔和微弹 */
    fun <T> sheet(): SpringSpec<T> = spring(dampingRatio = 0.86f, stiffness = 460f)

    /** 底部抽屉退场：临界阻尼干脆收起 */
    fun <T> sheetExit(): SpringSpec<T> = spring(dampingRatio = 1.0f, stiffness = 620f)

    /** 按钮按压微缩 / 开关 / 键盘：清脆弹性反馈 */
    fun <T> micro(): SpringSpec<T> = spring(dampingRatio = 0.72f, stiffness = 700f)

    /** Dock 滑块 / 分段器 / 聚焦吸附：轻度过冲吸附手感 */
    fun <T> bouncyDetent(): SpringSpec<T> = spring(dampingRatio = 0.68f, stiffness = 540f)

    /** 数据图表 / 进度条展开：舒展流畅 */
    fun <T> chart(): SpringSpec<T> = spring(dampingRatio = 0.84f, stiffness = 320f)
}

/**
 * 物理按压微缩修饰符。
 *
 * @param interactionSource 交互事件源
 * @param pressedScale 按下时的缩放比例（常规卡片/按钮 0.975f，小圆钮 0.90f）
 */
fun Modifier.hyperPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.975f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = HyperSprings.micro(),
        label = "HyperPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * 家族克制轻按高亮 Indication（替代生硬扩散的大面积 Material Ripple）。
 * 必须在 `MaterialTheme` 内部通过 `CompositionLocalProvider(LocalIndication provides ...)` 下发。
 */
data class HyperHighlightIndication(
    val color: Color,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        HyperHighlightIndicationNode(interactionSource, color)

    private class HyperHighlightIndicationNode(
        private val interactionSource: InteractionSource,
        private val color: Color,
    ) : Modifier.Node(), DrawModifierNode {
        private var isPressed = false

        override fun onAttach() {
            coroutineScope.launch {
                interactionSource.interactions.collectLatest { interaction ->
                    val next = when (interaction) {
                        is PressInteraction.Press -> true
                        is PressInteraction.Release,
                        is PressInteraction.Cancel -> false
                        else -> isPressed
                    }
                    if (next != isPressed) {
                        isPressed = next
                        invalidateDraw()
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            drawContent()
            if (isPressed) {
                drawRect(color = color)
            }
        }
    }
}
