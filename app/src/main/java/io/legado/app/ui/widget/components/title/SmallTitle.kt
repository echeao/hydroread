package io.legado.app.ui.widget.components.title

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格分组小标题（次级文字色 + 语义化字号）。
 */
@Composable
fun AdaptiveTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = LegadoTheme.typography.labelLarge,
        color = LocalHyperColors.current.textSecondary,
        modifier = modifier,
    )
}
