package io.legado.app.ui.widget.components.topbar

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalHyperBackdropState
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface

/**
 * 顶栏胶囊按钮原生毛玻璃修饰符（HyperOS 4 家族底座实现）。
 *
 * 替代历史第三方 Backdrop/Lens 实现，直接复用同级 [LocalHyperBackdropState] 与 [hyperGlassSurface]。
 */
@Composable
internal fun Modifier.topBarLiquidGlass(shape: Shape): Modifier {
    val hyperColors = LocalHyperColors.current
    val backdrop = LocalHyperBackdropState.current
    val tint = if (hyperColors.isDark) {
        hyperColors.surfaceCard.copy(alpha = 0.72f)
    } else {
        hyperColors.surfaceCard.copy(alpha = 0.78f)
    }
    val border = if (hyperColors.isDark) {
        hyperColors.hairline
    } else {
        Color.White.copy(alpha = 0.65f)
    }
    return hyperGlassSurface(
        shape = shape,
        backdropState = backdrop,
        blurRadius = 18.dp,
        tintColor = tint,
        fallbackColor = hyperColors.surfaceCard.copy(alpha = 0.94f),
        borderColor = border,
    )
}

/** 判断当前环境是否支持顶栏实时离屏毛玻璃采样。 */
@Composable
internal fun topBarLiquidGlassEnabled(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && LocalHyperBackdropState.current != null
