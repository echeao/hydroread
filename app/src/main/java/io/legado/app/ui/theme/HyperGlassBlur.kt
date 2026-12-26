package io.legado.app.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 离屏背景毛玻璃共享状态。
 *
 * 严格遵循家族光学安全守卫：
 * 1. 源层（[hyperBlurSource]）必须与前景浮层（[hyperGlassSurface]）为同级兄弟节点，严禁父子递归采样；
 * 2. 源层先铺实色 `surfaceBase` 再录制内容，确保透明区域不会产生黑边伪影；
 * 3. 引入 [GlassBlurRecordGate] 7 项签名节流，静止时直接复用 GPU RenderNode，实现 120Hz 零 GC 抖动。
 */
@Stable
class HyperBackdropState(
    val sourceLayer: GraphicsLayer,
) {
    /** 源层在根节点中的偏移，用于精确对齐前景采样坐标 */
    var sourceRootOffset by mutableStateOf(Offset.Zero)
        internal set

    private var rawVersion: Long = 0L

    /** 源层内容版本号：由滚动或内容重绘驱动递增 */
    var sourceVersion by mutableLongStateOf(0L)
        internal set

    /** 是否允许对源层执行离屏采样（WebView 等原生互操作页面必须关断） */
    var samplingEnabled by mutableStateOf(true)
        internal set

    internal fun markSourceDirty() {
        rawVersion += 1L
        sourceVersion = rawVersion
    }

    fun invalidate() {
        markSourceDirty()
    }
}

/** 创建并记忆同级离屏模糊状态。 */
@Composable
fun rememberHyperBackdropState(): HyperBackdropState {
    val layer = androidx.compose.ui.graphics.rememberGraphicsLayer()
    return remember(layer) { HyperBackdropState(layer) }
}

/** 当前页面级离屏毛玻璃采样源，由 [io.legado.app.ui.widget.components.AppScaffold] 下发。 */
val LocalHyperBackdropState = staticCompositionLocalOf<HyperBackdropState?> { null }

/**
 * 零 GC 7 项签名节流闸门：
 * 仅当 (sourceVersion, dx, dy, width, height, blurPx, baseColorArgb) 任一项发生变化时
 * 才重新录制离屏毛玻璃图层，静止时直接 `drawLayer(blurLayer)` 零开销复用。
 */
private class GlassBlurRecordGate {
    private var lastVersion: Long = Long.MIN_VALUE
    private var lastDx: Int = Int.MIN_VALUE
    private var lastDy: Int = Int.MIN_VALUE
    private var lastW: Int = -1
    private var lastH: Int = -1
    private var lastBlurPx: Int = -1
    private var lastBaseArgb: Int = 0

    fun shouldRecord(
        version: Long,
        dx: Int,
        dy: Int,
        width: Int,
        height: Int,
        blurPx: Int,
        baseColorArgb: Int,
    ): Boolean {
        if (
            version == lastVersion &&
            dx == lastDx &&
            dy == lastDy &&
            width == lastW &&
            height == lastH &&
            blurPx == lastBlurPx &&
            baseColorArgb == lastBaseArgb
        ) {
            return false
        }
        lastVersion = version
        lastDx = dx
        lastDy = dy
        lastW = width
        lastH = height
        lastBlurPx = blurPx
        lastBaseArgb = baseColorArgb
        return true
    }
}

/**
 * 将当前节点标记为离屏毛玻璃的背景采样源。
 *
 * @param state 页面共享的 [HyperBackdropState]
 * @param baseColor 画布底色（`surfaceBase`），录制前先铺底避免透明穿透伪影
 * @param enabled 是否开启采样（含 WebView 的页面传 `false`）
 */
fun Modifier.hyperBlurSource(
    state: HyperBackdropState?,
    baseColor: Color,
    enabled: Boolean = true,
): Modifier {
    if (state == null || !enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        if (state != null) state.samplingEnabled = false
        return this
    }
    state.samplingEnabled = true
    return this
        .onGloballyPositioned { coords ->
            val pos = coords.positionInRoot()
            if (pos != state.sourceRootOffset) {
                state.sourceRootOffset = pos
            }
        }
        .graphicsLayer()
        .drawWithContent {
            val layer = state.sourceLayer
            layer.record {
                drawRect(color = baseColor)
                this@drawWithContent.drawContent()
            }
            state.markSourceDirty()
            drawLayer(layer)
        }
}

/**
 * HyperOS 4 家族毛玻璃前景容器。
 *
 * - Android 12+（API 31+）且存在可用同级采样源时：使用 `RenderEffect.createBlurEffect(..., TileMode.CLAMP)`
 *   实时模糊底层背景，并叠加家族高纯度半透染色面；
 * - API < 31 或采样源不可用/禁用时：自动降级为高纯度半透/实色填充，0 崩溃、0 额外开销。
 */
fun Modifier.hyperGlassSurface(
    shape: Shape,
    backdropState: HyperBackdropState? = null,
    blurRadius: Dp = 22.dp,
    tintColor: Color? = null,
    tintBrush: Brush? = null,
    fallbackColor: Color? = null,
    borderColor: Color? = null,
    bottomBorderColor: Color = Color.Transparent,
): Modifier = composed {
    val hyperColors = LocalHyperColors.current
    val resolvedBackdrop = backdropState ?: LocalHyperBackdropState.current
    val resolvedTint = tintColor ?: if (hyperColors.isDark) {
        hyperColors.surfaceCard.copy(alpha = 0.78f)
    } else {
        hyperColors.surfaceCard.copy(alpha = 0.82f)
    }
    val resolvedFallback = fallbackColor ?: if (hyperColors.isDark) {
        hyperColors.surfaceCard.copy(alpha = 0.96f)
    } else {
        hyperColors.surfaceCard.copy(alpha = 0.96f)
    }
    val resolvedBorder = borderColor ?: if (hyperColors.isDark) {
        hyperColors.hairline
    } else {
        Color.White.copy(alpha = 0.65f)
    }

    val blurPx = with(LocalDensity.current) { blurRadius.toPx() }.coerceAtLeast(1f)
    val canRealTimeBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        resolvedBackdrop != null &&
        resolvedBackdrop.samplingEnabled

    if (!canRealTimeBlur) {
        return@composed this
            .clip(shape)
            .drawBehind {
                drawRect(color = resolvedFallback)
            }
    }

    val blurLayer = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val gate = remember { GlassBlurRecordGate() }
    var overlayRootOffset by remember { mutableStateOf(Offset.Zero) }
    val renderEffect = remember(blurPx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        } else {
            null
        }
    }
    val baseColor = hyperColors.surfaceBase
    val baseArgb = baseColor.toArgb()

    this
        .clip(shape)
        .onGloballyPositioned { coords ->
            val pos = coords.positionInRoot()
            if (pos != overlayRootOffset) {
                overlayRootOffset = pos
            }
        }
        .graphicsLayer()
        .drawBehind {
            val w = size.width.toInt()
            val h = size.height.toInt()
            if (w <= 0 || h <= 0) return@drawBehind
            val dx = (resolvedBackdrop.sourceRootOffset.x - overlayRootOffset.x).toInt()
            val dy = (resolvedBackdrop.sourceRootOffset.y - overlayRootOffset.y).toInt()
            val version = resolvedBackdrop.sourceVersion
            if (gate.shouldRecord(version, dx, dy, w, h, blurPx.toInt(), baseArgb)) {
                blurLayer.renderEffect = renderEffect
                blurLayer.record {
                    drawRect(color = baseColor)
                    translate(left = dx.toFloat(), top = dy.toFloat()) {
                        drawLayer(resolvedBackdrop.sourceLayer)
                    }
                }
            }
            drawLayer(blurLayer)
            if (tintBrush != null) {
                drawRect(brush = tintBrush)
            } else {
                drawRect(color = resolvedTint)
            }
            // 顶部极细迎光微晶切边，增强玻璃质感
            if (resolvedBorder.alpha > 0f) {
                drawLine(
                    color = resolvedBorder,
                    start = Offset(0f, 0.5f),
                    end = Offset(size.width, 0.5f),
                    strokeWidth = 1f,
                )
            }
            // 底部物理 1px 微晶收口线（供顶栏在内容滚入时消除生硬裁切感）
            if (bottomBorderColor.alpha > 0f) {
                drawLine(
                    color = bottomBorderColor,
                    start = Offset(0f, size.height - 0.5f),
                    end = Offset(size.width, size.height - 0.5f),
                    strokeWidth = 1f,
                )
            }
        }
}
