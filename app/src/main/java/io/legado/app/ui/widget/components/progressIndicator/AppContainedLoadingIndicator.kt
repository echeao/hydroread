package io.legado.app.ui.widget.components.progressIndicator

import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格胶囊容器加载指示器。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppContainedLoadingIndicator(
    modifier: Modifier = Modifier,
) {
    val hyperColors = LocalHyperColors.current
    ContainedLoadingIndicator(
        modifier = modifier,
        containerColor = hyperColors.brandContainer,
        indicatorColor = hyperColors.brand,
    )
}
