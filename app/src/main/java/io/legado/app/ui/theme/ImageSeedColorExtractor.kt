package io.legado.app.ui.theme

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.Image
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 纯原生封面/图片种子色提取工具（基于 AndroidX Palette，零第三方 UI 依赖）。
 */
fun Bitmap.extractSeedColor(): Color? {
    val safeBitmap = if (config == Bitmap.Config.HARDWARE) {
        copy(Bitmap.Config.ARGB_8888, false)
    } else {
        this
    }
    return runCatching {
        val palette = Palette.from(safeBitmap).maximumColorCount(16).generate()
        val argb = palette.getVibrantColor(0)
            .takeIf { it != 0 }
            ?: palette.getMutedColor(0).takeIf { it != 0 }
            ?: palette.getDominantColor(0).takeIf { it != 0 }
        argb?.let(::Color)
    }.getOrNull()
}

/** 从 Coil 3 [Image] 提取柔和主色，无法提取时返回 [fallback]。 */
fun Image.extractSeedColor(
    @Suppress("UNUSED_PARAMETER") resources: Resources? = null,
    fallback: Color? = null,
): Color? = runCatching {
    toBitmap().extractSeedColor()
}.getOrNull() ?: fallback

/** 安全将 [Drawable] 转为可读取像素的软件 [Bitmap]。 */
fun Drawable.toSafeBitmap(maxSize: Int = 128): Bitmap {
    if (this is BitmapDrawable && bitmap != null) {
        val src = bitmap
        if (src.config != Bitmap.Config.HARDWARE) return src
        return src.copy(Bitmap.Config.ARGB_8888, false)
    }
    val width = intrinsicWidth.coerceIn(1, maxSize)
    val height = intrinsicHeight.coerceIn(1, maxSize)
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, width, height)
    draw(canvas)
    return bmp
}

/**
 * 异步加载封面模型并提取局部主题种子色（直接返回 [Color?]，兼容详情页与播放器调用）。
 */
@Composable
fun rememberImageSeedColor(
    imageLoader: ImageLoader,
    data: Any?,
    requestKey: Any? = data,
    requestBuilder: ImageRequest.Builder.() -> Unit = {},
): Color? {
    val context = LocalContext.current
    var seedColor by remember(requestKey) { mutableStateOf<Color?>(null) }

    LaunchedEffect(requestKey, data, context, imageLoader) {
        if (data == null) {
            seedColor = null
            return@LaunchedEffect
        }
        seedColor = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(data)
                    .size(128)
                    .allowHardware(false)
                    .apply(requestBuilder)
                    .build()
                val result = imageLoader.execute(request)
                (result as? SuccessResult)?.image?.extractSeedColor()
            }.getOrNull()
        }
    }
    return seedColor
}

/** 纯原生不透明 ColorScheme 门面。 */
@Composable
fun rememberOpaqueColorScheme(): ColorScheme = MaterialTheme.colorScheme

/** 兼容旧调用方的 HyperOS 4 开关查询：氢阅读已全面切为纯原生 HyperOS 4 底座。 */
@Composable
fun isMiuixHyperOs4Enabled(): Boolean = false
