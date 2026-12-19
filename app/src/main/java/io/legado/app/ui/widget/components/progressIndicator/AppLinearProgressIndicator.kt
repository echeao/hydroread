package io.legado.app.ui.widget.components.progressIndicator

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格线性进度指示器。
 */
@Composable
fun AppLinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
) {
    val hyperColors = LocalHyperColors.current
    if (progress != null) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = modifier,
            color = hyperColors.brand,
            trackColor = hyperColors.surfaceSubtle,
        )
    } else {
        LinearProgressIndicator(
            modifier = modifier,
            color = hyperColors.brand,
            trackColor = hyperColors.surfaceSubtle,
        )
    }
}
