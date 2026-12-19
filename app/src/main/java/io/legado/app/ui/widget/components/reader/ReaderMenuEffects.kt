package io.legado.app.ui.widget.components.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperBackdropState
import io.legado.app.ui.theme.LocalHyperBackdropState
import io.legado.app.ui.theme.hyperGlassSurface

/**
 * 阅读器菜单原生毛玻璃模糊修饰符（HyperOS 4 家族底座实现）。
 *
 * 替代历史 Haze 第三方库：
 * - [state] 放宽为 `Any?` 以向后兼容既有业务调用方；若传入 [HyperBackdropState] 则直接采样，
 *   否则自动回退至 [LocalHyperBackdropState]。
 * - Android 12+ 自动启用原生 `RenderEffect` 实时背景模糊，低版本平滑降级为高纯度半透底板。
 */
@Composable
fun Modifier.readerMenuHazeEffect(
    state: Any? = null,
    visualState: ReaderMenuVisualState,
    placement: ReaderMenuPlacement,
    baseColor: Color,
    tintColor: Color?,
    blurRadius: Int,
    surfaceAlpha: Int,
): Modifier {
    val resolvedColor = tintColor
        .takeIf { visualState.useTint }
        ?: baseColor
    val alphaFraction = (surfaceAlpha.coerceIn(0, 100) / 100f).coerceIn(0.15f, 0.98f)
    val backdropState = (state as? HyperBackdropState) ?: LocalHyperBackdropState.current
    val resolvedBlur = blurRadius.coerceIn(4, 48).dp

    return hyperGlassSurface(
        shape = RectangleShape,
        backdropState = backdropState,
        blurRadius = resolvedBlur,
        tintColor = resolvedColor.copy(alpha = alphaFraction),
        fallbackColor = resolvedColor.copy(alpha = alphaFraction.coerceAtLeast(0.88f)),
        borderColor = Color.Transparent,
    )
}
