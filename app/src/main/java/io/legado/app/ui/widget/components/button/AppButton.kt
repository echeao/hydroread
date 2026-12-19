package io.legado.app.ui.widget.components.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperPressScale

/**
 * 纯原生 HyperOS 4 风格主操作按钮（实心强调色 + 轻按微缩 + 触感反馈）。
 */
@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = {
            HyperHaptics.keyTap(view)
            onClick()
        },
        modifier = modifier.then(
            if (enabled) Modifier.hyperPressScale(interactionSource) else Modifier
        ),
        enabled = enabled,
        shape = HyperShapes.Medium,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = hyperColors.brand,
            contentColor = hyperColors.onBrand,
            disabledContainerColor = hyperColors.surfaceSubtle,
            disabledContentColor = hyperColors.textTertiary,
        ),
    ) {
        Text(text = text, style = LegadoTheme.typography.labelLarge)
    }
}

/**
 * 纯原生 HyperOS 4 风格次级操作按钮（次级明度面 + 极细轮廓 + 轻按微缩）。
 */
@Composable
fun SecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = {
            HyperHaptics.keyTap(view)
            onClick()
        },
        modifier = modifier.then(
            if (enabled) Modifier.hyperPressScale(interactionSource) else Modifier
        ),
        enabled = enabled,
        shape = HyperShapes.Medium,
        interactionSource = interactionSource,
        border = BorderStroke(1.dp, hyperColors.hairline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = hyperColors.surfaceSubtle,
            contentColor = hyperColors.textPrimary,
            disabledContentColor = hyperColors.textTertiary,
        ),
    ) {
        Text(text = text, style = LegadoTheme.typography.labelLarge)
    }
}
