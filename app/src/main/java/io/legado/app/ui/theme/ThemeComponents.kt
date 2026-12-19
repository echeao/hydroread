package io.legado.app.ui.theme

import android.content.Context
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.createFontFamilyResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 异步预热并缓存应用自定义字体，避免首次布局同步读盘造成掉帧。
 */
@Composable
fun rememberCustomFont(fontPath: String?): FontFamily? {
    val context = LocalContext.current.applicationContext
    val path = fontPath?.takeIf(String::isNotBlank)
    val cachedFont = remember(path) {
        path?.let { synchronized(customFontCache) { customFontCache.get(it) } }
    }
    var loadedFont by remember(context) { mutableStateOf<FontFamily?>(null) }
    LaunchedEffect(path, context) {
        if (path == null || cachedFont != null) return@LaunchedEffect
        loadedFont = withContext(Dispatchers.IO) {
            loadCustomFont(context, path)?.also { family ->
                runCatching { createFontFamilyResolver(context).preload(family) }
                synchronized(customFontCache) { customFontCache.put(path, family) }
            }
        }
    }
    return if (path == null) null else cachedFont ?: loadedFont
}

private val customFontCache = LruCache<String, FontFamily>(4)

/** 从本地路径或 content URI 构建单 Normal 声明的 FontList，确保 Bold 合成与系统字体一致。 */
internal fun loadCustomFont(context: Context, fontPath: String): FontFamily? =
    runCatching {
        val uri = Uri.parse(fontPath)
        val fontFile = if (uri.scheme == "content") {
            val target = File(context.cacheDir, "appfont-${uri.hashCode()}.ttf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { input.copyTo(it) }
            } ?: return@runCatching null
            target
        } else {
            uri.path?.let(::File)?.takeIf { it.isFile } ?: return@runCatching null
        }
        FontFamily(Font(fontFile))
    }.getOrNull()
