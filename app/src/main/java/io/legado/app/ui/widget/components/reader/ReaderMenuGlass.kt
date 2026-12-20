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
 * - 仅当调用方显式传入有效的 Compose 同级 [HyperBackdropState] 时启用离屏模糊；
 * - 当底层为传统 Android View 渲染岛（`backdrop !is HyperBackdropState`）时，主动降级为高不透明度表面，
 *   避免录制空模糊层导致底层阅读正文透字重影，并保留微晶细边框与 120Hz 流畅度。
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
    // 仅显式传入 HyperBackdropState 时才走同级离屏模糊；阅读器底层为原生 View 时降级为高不透明度实感表面
    val backdropState = backdrop as? HyperBackdropState
    val borderColor = if (hyperColors.isDark) hyperColors.hairline else Color.White.copy(alpha = 0.72f)
    // 无同级 Compose 模糊源时使用纯实色 1f，彻底杜绝任何主题下底部阅读器浮岛透字
    val fallbackAlpha = 1f

    return this
        .hyperGlassSurface(
            shape = shape,
            backdropState = backdropState,
            blurRadius = blurRadius.coerceAtLeast(4.dp),
            tintColor = Color.Transparent,
            fallbackColor = hyperColors.surfaceCard.copy(alpha = fallbackAlpha),
            borderColor = borderColor,
        )
        .clip(shape)
        .drawBehind {
            drawRect(surfaceBrush)
        }
}
