package io.legado.app.ui.widget.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.legado.app.ui.theme.LocalHyperBackdropState

/**
 * 氢阅读玻璃材质默认透明度配置（纯原生 HyperOS 4 管线）。
 */
object GlassDefaults {

    /**
     * 当同级离屏采样源可用时返回带透明度的染色底色，否则返回高纯度实色降级底色。
     */
    @Composable
    fun glassColor(noBlurColor: Color, blurAlpha: Float): Color {
        val active = LocalHyperBackdropState.current?.samplingEnabled == true
        return if (active) noBlurColor.copy(alpha = blurAlpha) else noBlurColor
    }

    @Composable
    fun secondaryColorOr(fallback: @Composable () -> Color): Color = fallback()

    val DefaultBlurAlpha = 0.78f
    val ThickBlurAlpha = 0.86f
    val TransparentAlpha = 0f
}
