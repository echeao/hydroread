package io.legado.app.ui.widget.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.button.series.SmallOutlinedButton
import io.legado.app.ui.widget.components.card.TextCard

/**
 * 纯原生 HyperOS 4 风格数值步进器（减号 / 当前值 / 加号）。
 *
 * 每次增减触发刻度触感反馈，中间值胶囊采用 `surfaceSubtle` 次级底色。
 */
@Composable
fun ValueStepper(
    value: Float,
    displayValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    stepSize: Float = 1f,
    showDecimal: Boolean = false,
    valueFormat: ((Float) -> String)? = null,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SmallOutlinedButton(
            onClick = {
                HyperHaptics.tick(view)
                val newValue = (value - stepSize).coerceIn(valueRange)
                onValueChange(newValue)
            },
            enabled = enabled,
            icon = Icons.Default.Remove,
            contentDescription = stringResource(R.string.a11y_decrease),
        )
        if (content != null) {
            content()
        } else {
            val displayText = valueFormat?.invoke(displayValue) ?: if (showDecimal) {
                displayValue.toString()
            } else {
                displayValue.toInt().toString()
            }
            TextCard(
                cornerRadius = 12.dp,
                horizontalPadding = 10.dp,
                verticalPadding = 4.dp,
                text = displayText,
                backgroundColor = hyperColors.surfaceSubtle,
                contentColor = hyperColors.textPrimary,
            )
        }
        SmallOutlinedButton(
            onClick = {
                HyperHaptics.tick(view)
                val newValue = (value + stepSize).coerceIn(valueRange)
                onValueChange(newValue)
            },
            enabled = enabled,
            icon = Icons.Default.Add,
            contentDescription = stringResource(R.string.a11y_increase),
        )
    }
}
