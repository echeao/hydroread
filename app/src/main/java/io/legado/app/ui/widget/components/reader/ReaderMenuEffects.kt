package io.legado.app.ui.widget.components.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperBackdropState
import io.legado.app.ui.theme.hyperGlassSurface

/**
 * 阅读器菜单原生毛玻璃模糊修饰符（HyperOS 4 家族底座实现）。
 *
 * 替代历史 Haze 第三方库：
 * - 仅当调用方显式传入有效的 Compose 同级 [HyperBackdropState] 时启用离屏模糊；
 * - 阅读器底层为传统 Android View 渲染岛（`state !is HyperBackdropState`）时，主动降级为高不透明度表面，
 *   防止录制空模糊层导致底层阅读正文透字重影。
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
    // 仅显式传入 HyperBackdropState 时才走实时离屏模糊，避免对 View 渲染岛录制空图层
    val backdropState = state as? HyperBackdropState
    val resolvedBlur = blurRadius.coerceIn(4, 48).dp

    return hyperGlassSurface(
        shape = RectangleShape,
        backdropState = backdropState,
        blurRadius = resolvedBlur,
        tintColor = resolvedColor.copy(alpha = alphaFraction),
        // 顶栏无模糊降级时使用纯实色彻底消除正文透字残影；底部浮岛保持 0.96f 轻盈感
        fallbackColor = resolvedColor.copy(
            alpha = if (placement == ReaderMenuPlacement.Top) 1f else alphaFraction.coerceAtLeast(0.96f)
        ),
        borderColor = Color.Transparent,
    )
}
