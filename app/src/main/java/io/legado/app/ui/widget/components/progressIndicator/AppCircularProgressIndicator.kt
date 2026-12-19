package io.legado.app.ui.widget.components.progressIndicator

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格环形进度指示器。
 */
@Composable
fun AppCircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    strokeWidth: Dp = 4.dp,
) {
    val hyperColors = LocalHyperColors.current
    if (progress != null) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = modifier,
            color = hyperColors.brand,
            trackColor = hyperColors.surfaceSubtle,
            strokeWidth = strokeWidth,
        )
    } else {
        CircularProgressIndicator(
            modifier = modifier,
            color = hyperColors.brand,
            trackColor = hyperColors.surfaceSubtle,
            strokeWidth = strokeWidth,
        )
    }
}
