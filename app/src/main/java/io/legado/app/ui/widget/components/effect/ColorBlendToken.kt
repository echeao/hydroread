package io.legado.app.ui.widget.components.effect

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color

/** 纯原生颜色混合层条目，替代第三方模糊混合配置类型。 */
@Immutable
data class BlendColorEntry(
    val color: Color,
    val blendMode: BlendMode,
)

/**
 * 纯原生毛玻璃色彩叠加 Token 预设集。
 */
object ColorBlendToken {
    val Info_Extra_Thin_Light = listOf(
        BlendColorEntry(Color(0x3BB0B0B1), BlendMode.Darken),
    )

    val Info_Extra_Thin_Dark = listOf(
        BlendColorEntry(Color(0x3BB0B0B1), BlendMode.Lighten),
    )

    val Info_Thin_Light = listOf(
        BlendColorEntry(Color(0x801E1E1E), BlendMode.Lighten),
    )

    val Info_Thin_Dark = listOf(
        BlendColorEntry(Color(0x801E1E1E), BlendMode.Darken),
    )

    val Info_Regular_Light = listOf(
        BlendColorEntry(Color(0xB3141414), BlendMode.Lighten),
    )

    val Info_Regular_Dark = listOf(
        BlendColorEntry(Color(0xB3141414), BlendMode.Darken),
    )

    val Info_Thick_Light = listOf(
        BlendColorEntry(Color(0xFF9A9A9A), BlendMode.Lighten),
    )

    val Info_Thick_Dark = listOf(
        BlendColorEntry(Color(0xFF9A9A9A), BlendMode.Darken),
    )

    val Colored_Regular_Light = listOf(
        BlendColorEntry(Color(0x803F3F3F), BlendMode.Overlay),
        BlendColorEntry(Color(0x1CE6E6E6), BlendMode.Lighten),
    )

    val Colored_Regular_Dark = listOf(
        BlendColorEntry(Color(0x70000000), BlendMode.Overlay),
        BlendColorEntry(Color(0x14000000), BlendMode.SrcOver),
    )
}
