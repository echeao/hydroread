package io.legado.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 氢阅读页面基底容器：严格采用 HyperOS 4 家族纯色明度画布，不再渲染花哨全局外壳背景图。
 */
@Composable
fun AppBackground(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hyperColors.surfaceBase),
    ) {
        content()
    }
}
