package io.legado.app.ui.widget.components.reader

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperBackdropState
import io.legado.app.ui.theme.LocalHyperBackdropState
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface

/**
 * 判断阅读器菜单是否可使用原生实时毛玻璃效果。
 *
 * 参数放宽为 `Any?` 以向后兼容既有业务调用方；Android 12+ 且存在有效采样源时返回 true。
 */
fun readerMenuLiquidGlassAvailable(backdrop: Any?): Boolean {
    return backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}

/**
 * 阅读器菜单原生玻璃容器修饰符（HyperOS 4 家族底座实现）。
 *
 * 使用纯原生 [hyperGlassSurface] 替代历史第三方 Backdrop/Lens 渲染管线：
 * - 优先使用传入的 [HyperBackdropState] 或 [LocalHyperBackdropState] 进行离屏模糊；
 * - 叠加业务侧传入的 [surfaceBrush] 与暗色模式 `hairline` 顶部微晶切边，确保零崩溃与 120Hz 流畅度。
 */
@Composable
fun Modifier.readerMenuLiquidGlass(
    backdrop: Any?,
    shape: Shape,
    surfaceBrush: Brush,
    blurRadius: Dp,
    lensRadius: Dp,
    useLens: Boolean,
    interactive: Boolean = false,
): Modifier {
    val hyperColors = LocalHyperColors.current
    val backdropState = (backdrop as? HyperBackdropState) ?: LocalHyperBackdropState.current
    val borderColor = if (hyperColors.isDark) hyperColors.hairline else Color.White.copy(alpha = 0.65f)

    return this
        .hyperGlassSurface(
            shape = shape,
            backdropState = backdropState,
            blurRadius = blurRadius.coerceAtLeast(4.dp),
            tintColor = Color.Transparent,
            fallbackColor = hyperColors.surfaceCard.copy(alpha = 0.92f),
            borderColor = borderColor,
        )
        .clip(shape)
        .drawBehind {
            drawRect(surfaceBrush)
        }
}
