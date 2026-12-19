package io.legado.app.ui.widget.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperBackdropState
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperBlurSource
import io.legado.app.ui.theme.rememberHyperBackdropState

/** 供页面局部组件读取当前画布实色底。 */
internal val LocalScaffoldBackgroundColor = staticCompositionLocalOf { Color.Unspecified }

/**
 * 氢阅读统一页面脚手架（100% 纯原生 Jetpack Compose + HyperOS 4 离屏毛玻璃采样源）。
 *
 * 严格遵循家族光学安全守卫：
 * - 正文内容录制进独立的同级兄弟 [HyperBackdropState]；
 * - 顶栏、底栏与 [overlay] 浮层绘制在正文采样源之外，杜绝父子递归采样导致的 RenderThread 异常；
 * - 含 WebView 等原生互操作视图的页面传入 `disableContentSampling = true` 自动安全关断采样。
 */
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    contentColor: Color = LegadoTheme.colorScheme.onSurface,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    @Suppress("UNUSED_PARAMETER") alwaysDrawBehindBars: Boolean = false,
    disableContentSampling: Boolean = false,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    val baseColor = hyperColors.surfaceBase
    val hasBars = topBar != null || bottomBar != null
    val backdropState = if (hasBars && !disableContentSampling) {
        rememberHyperBackdropState()
    } else {
        null
    }

    CompositionLocalProvider(
        LocalScaffoldBackgroundColor provides baseColor,
        LocalHyperBackdropState provides backdropState,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                containerColor = baseColor,
                contentColor = contentColor,
                contentWindowInsets = contentWindowInsets,
                topBar = { topBar?.invoke() },
                bottomBar = { bottomBar?.invoke() },
                snackbarHost = snackbarHost,
                floatingActionButton = floatingActionButton,
                floatingActionButtonPosition = floatingActionButtonPosition,
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hyperBlurSource(
                            state = backdropState,
                            baseColor = baseColor,
                            enabled = !disableContentSampling,
                        ),
                ) {
                    content(innerPadding)
                }
            }
            overlay()
        }
    }
}
