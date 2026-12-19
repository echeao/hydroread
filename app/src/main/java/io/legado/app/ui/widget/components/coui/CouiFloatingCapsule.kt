package io.legado.app.ui.widget.components.coui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size

/**
 * 悬浮胶囊兼容空壳（已全面切换为纯原生 `hyperGlassSurface`，此处仅保留符号以兼容尚未清理的外部调用点）。
 */
internal val LocalCouiFloatingNavigation = staticCompositionLocalOf<CouiFloatingNavigation?> { null }

internal class CouiFloatingNavigation(
    val backdrop: Any? = null,
    val renderer: Any? = null,
)

@Composable
internal fun rememberCouiCapsuleRenderer(): Any? = null

@Composable
internal fun couiFloatingCapsule(
    @Suppress("UNUSED_PARAMETER") backdrop: Any?,
    @Suppress("UNUSED_PARAMETER") renderer: Any?,
    @Suppress("UNUSED_PARAMETER") shadowAlpha: Float = 1f,
    @Suppress("UNUSED_PARAMETER") scale: (Size) -> Float = { 1f },
): Modifier = Modifier
