package io.legado.app.ui.widget.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格垂直滑块组件。
 *
 * 通过 `-90f` 旋转原生水平滑块实现垂直拖拽，视觉与配色同 [AppSlider] 保持一致。
 *
 * @param height 垂直滑块的视觉高度
 */
@Composable
fun AppVerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    height: Dp = 160.dp,
    accessibilityLabel: String? = null,
    accessibilityValue: String? = null,
) {
    val hyperColors = LocalHyperColors.current
    val sliderModifier = Modifier
        .requiredWidth(height)
        .requiredHeight(48.dp)
        .graphicsLayer { rotationZ = -90f }
        .sliderAccessibility(
            label = accessibilityLabel,
            value = accessibilityValue,
        )

    Box(
        modifier = modifier
            .width(48.dp)
            .height(height),
        contentAlignment = Alignment.Center,
    ) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = sliderModifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            colors = SliderDefaults.colors(
                thumbColor = hyperColors.brand,
                activeTrackColor = hyperColors.brand,
                inactiveTrackColor = hyperColors.surfaceSubtle,
                activeTickColor = hyperColors.onBrand.copy(alpha = 0.6f),
                inactiveTickColor = hyperColors.textTertiary.copy(alpha = 0.4f),
            ),
        )
    }
}
