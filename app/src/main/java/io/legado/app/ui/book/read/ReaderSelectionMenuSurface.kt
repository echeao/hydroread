package io.legado.app.ui.book.read

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Dp
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.widget.components.card.NormalCard

internal val LocalReaderSelectionBackdrop = compositionLocalOf<ReaderSelectionBackdrop?> { null }

/**
 * 阅读器选词浮层离屏录制宿主（纯原生 Compose GraphicsLayer 实现，保留供 ReadBookRouteScreen 调用）。
 */
internal class ReaderSelectionBackdrop(private val layer: GraphicsLayer) {
    var hasRecordedContent by mutableStateOf(false)
        private set

    fun Modifier.recordReaderWhileSelecting(menuState: State<TextMenuState?>): Modifier = this
        .drawWithContent {
            if (menuState.value != null) {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
                if (!hasRecordedContent) hasRecordedContent = true
            } else {
                drawContent()
            }
        }
}

@Composable
internal fun ReaderSelectionMenuSurface(
    modifier: Modifier,
    cornerRadius: Dp,
    elevation: Dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 统一使用纯原生 HyperOS 4 卡片容器承载选词菜单，避免跨 Popup 窗口第三方玻璃依赖
    NormalCard(
        modifier = modifier,
        cornerRadius = cornerRadius,
        elevation = elevation,
        containerColor = LegadoTheme.colorScheme.surfaceBright,
        content = content,
    )
}
