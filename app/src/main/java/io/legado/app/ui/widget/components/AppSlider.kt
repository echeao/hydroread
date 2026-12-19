package io.legado.app.ui.widget.components

import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格水平滑块组件。
 *
 * 轨道激活色与滑块拇指绑定家族强调色（`brand`），支持无障碍标签与状态朗读描述。
 */
@Composable
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    accessibilityLabel: String? = null,
    accessibilityValue: String? = null,
) {
    val hyperColors = LocalHyperColors.current
    val sliderModifier = modifier.sliderAccessibility(
        label = accessibilityLabel,
        value = accessibilityValue,
    )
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

/** 为滑块附加无障碍内容描述与当前值状态描述。 */
internal fun Modifier.sliderAccessibility(
    label: String?,
    value: String?,
): Modifier {
    if (label == null && value == null) return this
    return semantics {
        label?.let { contentDescription = it }
        value?.let { stateDescription = it }
    }
}
