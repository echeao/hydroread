package io.legado.app.ui.widget.components.button

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格辅助动作芯片。
 */
@Composable
fun ActionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    AssistChip(
        onClick = {
            HyperHaptics.tick(view)
            onClick()
        },
        modifier = modifier,
        shape = HyperShapes.Small,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = hyperColors.surfaceSubtle,
            labelColor = hyperColors.textPrimary,
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = hyperColors.hairline,
        ),
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    )
}
