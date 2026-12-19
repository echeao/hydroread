package io.legado.app.help.coil

import androidx.core.net.toUri
import coil3.intercept.Interceptor
import coil3.request.CachePolicy
import coil3.request.ImageResult
import io.legado.app.help.source.SourceHelp
import io.legado.app.model.analyzeRule.AnalyzeUrl
import io.legado.app.utils.isAbsUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 书籍封面加载拦截器：优先命中本地持久缓存与别名缓存，避免冷启动频繁执行书源脚本。
 */
class CoverInterceptor : Interceptor {

    companion object {
        private const val RESOLVED_URL_CACHE_MAX_SIZE = 100

        /** LRU cache: "$url|$sourceOrigin" -> Pair(resolvedUrl, headers) */
        private val resolvedUrlCache = object : LinkedHashMap<String, Pair<String, Map<String, String>>>(
            16, 0.75f, true
        ) {
            override fun removeEldestEntry(
                eldest: MutableMap.MutableEntry<String, Pair<String, Map<String, String>>>?
            ): Boolean {
                return size > RESOLVED_URL_CACHE_MAX_SIZE
            }
        }

        fun clearResolvedUrlCache() {
            synchronized(resolvedUrlCache) {
                resolvedUrlCache.clear()
            }
        }
    }

    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val request = chain.request
        val data = request.data

        if (data is String && data.isNotBlank()) {
            // 图集图片 / 编辑页本地选图得到的文件路径不是网络地址：交给平台加载器，
            // 不走 AnalyzeUrl 与持久封面缓存。否则 preferCache 的书架请求会被本书别名
            // 命中，把上次的网络封面错误地盖在刚选定的本地封面上。
            if (isLocalCoverPath(data)) {
                val localData: Any = if (
                    data.startsWith("content:", true) || data.startsWith("file:", true)
                ) {
                    data.toUri()
                } else {
                    File(data)
                }
                return chain.withRequest(
                    request.newBuilder().data(localData).build()
                ).proceed()
            }
            // 本地封面缓存快速路径：命中就改写为本地文件，跳过 AnalyzeUrl 的书源规则调用与网络请求。
            val bookUrl = request.extras[CoverExtras.BookUrl]
            val preferCache = request.extras[CoverExtras.PreferCache] == true
            if (!data.startsWith("data:", true)) {
                val exactFile = CoverFileCache.read(data)
                val cachedFile = exactFile
                    ?: bookUrl?.takeIf { preferCache }?.let { CoverFileCache.readByBookUrl(it) }
                cachedFile?.let { file ->
                    if (exactFile != null && bookUrl != null) {
                        withContext(Dispatchers.IO) {
                            CoverFileCache.ensureAlias(bookUrl, file)
                        }
                    }
                    val localRequest = request.newBuilder()
                        .data(file)
                        .build()
                    return chain.withRequest(localRequest).proceed()
                }
            }

            val sourceOrigin = request.extras[CoverExtras.SourceOrigin]
            val source = sourceOrigin?.let { origin ->
                withContext(Dispatchers.IO) {
                    SourceHelp.getSource(origin)
                }
            }

            val cacheKey = "$data|$sourceOrigin"
            val cached = synchronized(resolvedUrlCache) {
                resolvedUrlCache[cacheKey]
            }

            val (finalUrl, headers) = cached ?: withContext(Dispatchers.IO) {
                AnalyzeUrl(data, source = source).getUrlAndHeaders()
            }.also { result ->
                synchronized(resolvedUrlCache) {
                    resolvedUrlCache[cacheKey] = result
                }
            }

            val newRequest = request.newBuilder()
                .data(finalUrl)
                .apply {
                    extras[CoverExtras.Source] = source
                    extras[CoverExtras.Headers] = headers
                    // 携带原始地址，供 CoverFetcher 回写稳定键的持久缓存
                    extras[CoverExtras.OriginalUrl] = data
                    // 关闭 Coil 自带的磁盘缓存（位于 cacheDir/image_cache，系统低存储时会被回收，
                    // 设置页清缓存也会删）。Coil 磁盘缓存一旦命中就直接返回，CoverFetcher 不会执行，
                    // filesDir 下的持久缓存也就永远得不到回填；而 cacheDir 被回收后，断网重启会大量丢封面。
                    // 这里只对“确实会写持久缓存”的请求（带 bookUrl）关闭，保证字节一定经过
                    // CoverFetcher 落到 filesDir；无 bookUrl 的临时封面（发现页/搜索页）不写持久缓存，
                    // 保留 Coil 磁盘缓存，避免它们退化成只能重新联网。
                    if (bookUrl != null) {
                        diskCachePolicy(CachePolicy.DISABLED)
                    }
                }
                .build()

            return chain.withRequest(newRequest).proceed()
        }
        return chain.proceed()
    }
}

/** 本地封面（图集图片 / 编辑页本地选图 / content URI）走平台加载器，不经过 AnalyzeUrl 与持久封面缓存。 */
internal fun isLocalCoverPath(data: String): Boolean {
    if (data.startsWith("content:", true) || data.startsWith("file:", true)) return true
    if (data.isAbsUrl() || data.startsWith("data:", true)) return false
    val file = File(data)
    return file.isAbsolute && file.isFile
}
