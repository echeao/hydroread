package io.legado.app.ui.widget.components

import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格单选按钮。
 *
 * 选中态采用家族强调色（`brand`），并在点击时触发清脆刻度触感反馈。
 */
@Composable
fun AppRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    RadioButton(
        selected = selected,
        onClick = onClick?.let { callback ->
            {
                HyperHaptics.tick(view)
                callback()
            }
        },
        modifier = modifier,
        enabled = enabled,
        colors = RadioButtonDefaults.colors(
            selectedColor = hyperColors.brand,
            unselectedColor = hyperColors.textTertiary,
            disabledSelectedColor = hyperColors.brand.copy(alpha = 0.38f),
            disabledUnselectedColor = hyperColors.textTertiary.copy(alpha = 0.38f),
        ),
    )
}
