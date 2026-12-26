package io.legado.app.help.update

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Stable
import androidx.core.content.FileProvider
import io.legado.app.help.http.okHttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * 应用内 APK 更新下载状态。
 */
@Stable
sealed interface ApkUpdateDownloadState {
    /** 空闲待下载 */
    data object Idle : ApkUpdateDownloadState

    /** 下载中（[totalBytes] 为 -1 表示服务端未返回 Content-Length） */
    @Stable
    data class Downloading(
        val url: String,
        val fileName: String,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : ApkUpdateDownloadState {
        val progress: Float
            get() = if (totalBytes > 0L) {
                (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
    }

    /** 下载完成，随时可调起系统安装器 */
    @Stable
    data class Downloaded(
        val url: String,
        val fileName: String,
        val file: File,
    ) : ApkUpdateDownloadState

    /** 下载失败 */
    @Stable
    data class Failed(
        val url: String,
        val fileName: String,
        val message: String,
    ) : ApkUpdateDownloadState
}

/**
 * 应用内 APK 流式下载与安装器调度中心。
 *
 * - 使用项目现有 [okHttpClient] 下载至 `cacheDir/updates/`，不依赖外部存储权限；
 * - 写入 `.part` 临时文件并在完成后原子重命名，防止残缺 APK 被误安装；
 * - 下载进度通过 [state] 驱动 Compose 更新抽屉实时渲染。
 */
object ApkUpdateDownloader {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow<ApkUpdateDownloadState>(ApkUpdateDownloadState.Idle)
    val state: StateFlow<ApkUpdateDownloadState> = _state.asStateFlow()

    @Volatile
    private var activeJob: Job? = null

    /**
     * 开始下载指定 APK；若同一链接正在下载则忽略重复点击，若本地缓存已存在完整包则直接进入已完成态。
     */
    fun startDownload(context: Context, url: String, fileName: String) {
        val current = _state.value
        if (current is ApkUpdateDownloadState.Downloading && current.url == url) {
            return
        }
        val appContext = context.applicationContext
        val updatesDir = File(appContext.cacheDir, "updates").apply { mkdirs() }
        val safeName = sanitizeFileName(fileName)
        val targetFile = File(updatesDir, safeName)
        val partFile = File(updatesDir, "$safeName.part")

        if (current is ApkUpdateDownloadState.Downloaded &&
            current.url == url &&
            targetFile.exists() &&
            targetFile.length() > 0L
        ) {
            installApk(appContext, targetFile)
            return
        }

        activeJob?.cancel()
        _state.value = ApkUpdateDownloadState.Downloading(
            url = url,
            fileName = safeName,
            downloadedBytes = 0L,
            totalBytes = -1L,
        )

        activeJob = scope.launch {
            try {
                // 清理旧的缓存包，避免长期累积占用应用缓存空间
                updatesDir.listFiles()?.forEach { existing ->
                    if (existing.name != safeName && existing.name != partFile.name) {
                        existing.delete()
                    }
                }
                if (partFile.exists()) partFile.delete()

                val request = Request.Builder().url(url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}")
                    }
                    val body = response.body
                    val totalBytes = body.contentLength()
                    var downloaded = 0L
                    var lastEmitTime = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (isActive) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                // 约 80ms 节流刷新一次 UI 状态，避免高频重组
                                if (now - lastEmitTime >= 80L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                    lastEmitTime = now
                                    _state.value = ApkUpdateDownloadState.Downloading(
                                        url = url,
                                        fileName = safeName,
                                        downloadedBytes = downloaded,
                                        totalBytes = totalBytes,
                                    )
                                }
                            }
                            output.flush()
                        }
                    }

                    if (!isActive) {
                        partFile.delete()
                        return@launch
                    }

                    if (targetFile.exists()) targetFile.delete()
                    if (!partFile.renameTo(targetFile)) {
                        partFile.copyTo(targetFile, overwrite = true)
                        partFile.delete()
                    }

                    _state.value = ApkUpdateDownloadState.Downloaded(
                        url = url,
                        fileName = safeName,
                        file = targetFile,
                    )
                }
            } catch (e: CancellationException) {
                partFile.delete()
                if (_state.value is ApkUpdateDownloadState.Downloading) {
                    _state.value = ApkUpdateDownloadState.Idle
                }
                throw e
            } catch (e: Exception) {
                partFile.delete()
                _state.value = ApkUpdateDownloadState.Failed(
                    url = url,
                    fileName = safeName,
                    message = e.localizedMessage?.takeIf { it.isNotBlank() } ?: "下载失败，请稍后重试",
                )
            }
        }
    }

    /** 取消当前下载并回到空闲状态。 */
    fun cancelDownload() {
        activeJob?.cancel()
        activeJob = null
        _state.value = ApkUpdateDownloadState.Idle
    }

    /** 若处于错误态则重置为空闲，避免下次打开弹窗残留旧错误。 */
    fun clearErrorIfNeeded() {
        if (_state.value is ApkUpdateDownloadState.Failed) {
            _state.value = ApkUpdateDownloadState.Idle
        }
    }

    /** 经 FileProvider 唤起 Android 系统安装器安装 APK。 */
    fun installApk(context: Context, apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileProvider",
            apkFile,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun sanitizeFileName(raw: String): String {
        val clean = raw.substringAfterLast('/').substringAfterLast('\\').ifBlank { "hydroread-update.apk" }
        return if (clean.endsWith(".apk", ignoreCase = true)) clean else "$clean.apk"
    }
}
