package io.legado.app.ui.about

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.legado.app.BuildConfig
import io.legado.app.R
import io.legado.app.help.update.ApkUpdateDownloadState
import io.legado.app.help.update.ApkUpdateDownloader
import io.legado.app.help.update.AppUpdate
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.tabularNums
import io.legado.app.ui.widget.components.button.PrimaryButton
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.components.progressIndicator.CapsuleProgressBar
import io.legado.app.ui.widget.components.progressIndicator.formatHyperProgressPercent
import io.legado.app.ui.widget.components.text.AppText
import io.legado.app.ui.widget.components.text.MarkdownBlock
import io.legado.app.utils.toastOnUi
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(
    show: Boolean,
    updateInfo: AppUpdate.UpdateInfo,
    @Suppress("UNUSED_PARAMETER") updateToVariant: String = "official_version",
    mode: UpdateMode = UpdateMode.UPDATE,
    onDismissRequest: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onStartDownload: () -> Unit = {},
) {
    val context = LocalContext.current
    val hyperColors = LocalHyperColors.current
    val downloadState by ApkUpdateDownloader.state.collectAsStateWithLifecycle()

    // 仅匹配当前弹窗对应版本的下载状态
    val matchedState = when (val state = downloadState) {
        is ApkUpdateDownloadState.Downloading -> state.takeIf { it.url == updateInfo.downloadUrl }
        is ApkUpdateDownloadState.Downloaded -> state.takeIf { it.url == updateInfo.downloadUrl }
        is ApkUpdateDownloadState.Failed -> state.takeIf { it.url == updateInfo.downloadUrl }
        ApkUpdateDownloadState.Idle -> null
    } ?: ApkUpdateDownloadState.Idle

    // 下载完成瞬间自动唤起系统安装器（同一文件只自动触发一次，避免旋转/重组重复弹出）
    var autoInstalledPath by remember(updateInfo.downloadUrl) { mutableStateOf<String?>(null) }
    LaunchedEffect(show, matchedState) {
        if (show && matchedState is ApkUpdateDownloadState.Downloaded) {
            val path = matchedState.file.absolutePath
            if (autoInstalledPath != path) {
                autoInstalledPath = path
                ApkUpdateDownloader.installApk(context, matchedState.file).onFailure {
                    context.toastOnUi("无法拉起安装器：${it.localizedMessage ?: "请检查安装权限"}")
                }
            }
        }
    }

    val title = when (mode) {
        UpdateMode.UPDATE -> "发现新版本"
        UpdateMode.VIEW_LOG -> stringResource(R.string.about_installed_version_title)
    }

    AppModalBottomSheet(
        show = show,
        onDismissRequest = {
            ApkUpdateDownloader.clearErrorIfNeeded()
            onDismissRequest()
        },
        title = title,
        animateContentSize = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            if (mode == UpdateMode.UPDATE) {
                // 紧凑版本信息摘要卡片（HyperOS 4 暖纸/深炭分层）
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(HyperShapes.Medium)
                        .background(hyperColors.surfaceSubtle)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        AppText(
                            text = "${BuildConfig.VERSION_NAME}  →  ${updateInfo.tagName}",
                            style = LegadoTheme.typography.titleSmallEmphasized.tabularNums(),
                            color = hyperColors.brand,
                        )
                        AppText(
                            text = "${updateInfo.fileName} · ${Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"}",
                            style = LegadoTheme.typography.labelSmall,
                            color = hyperColors.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                AppText(
                    text = BuildConfig.VERSION_NAME,
                    style = LegadoTheme.typography.headlineMedium.tabularNums(),
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }

            val updateLog = updateInfo.updateLog
            if (updateLog.isNotBlank()) {
                SelectionContainer {
                    MarkdownBlock(
                        content = updateLog,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (mode == UpdateMode.UPDATE) {
            Spacer(modifier = Modifier.height(14.dp))
            when (matchedState) {
                ApkUpdateDownloadState.Idle -> {
                    PrimaryButton(
                        onClick = {
                            if (updateInfo.downloadUrl.isBlank() || updateInfo.fileName.isBlank()) {
                                context.toastOnUi(R.string.about_download_info_incomplete)
                                return@PrimaryButton
                            }
                            ApkUpdateDownloader.startDownload(
                                context = context,
                                url = updateInfo.downloadUrl,
                                fileName = updateInfo.fileName,
                            )
                        },
                        text = stringResource(R.string.about_update_action),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is ApkUpdateDownloadState.Downloading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppText(
                                text = "正在下载安装包…",
                                style = LegadoTheme.typography.labelMedium,
                                color = hyperColors.textPrimary,
                            )
                            val sizeLabel = if (matchedState.totalBytes > 0L) {
                                "${formatHyperProgressPercent(matchedState.progress)} · " +
                                    "${formatMiB(matchedState.downloadedBytes)} / ${formatMiB(matchedState.totalBytes)}"
                            } else {
                                formatMiB(matchedState.downloadedBytes)
                            }
                            AppText(
                                text = sizeLabel,
                                style = LegadoTheme.typography.labelMedium.tabularNums(),
                                color = hyperColors.textSecondary,
                            )
                        }
                        CapsuleProgressBar(
                            progress = matchedState.progress,
                            height = 8.dp,
                            color = hyperColors.brand,
                            trackColor = hyperColors.surfaceSubtle,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { ApkUpdateDownloader.cancelDownload() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = HyperShapes.Medium,
                        ) {
                            AppText(
                                text = stringResource(R.string.cancel),
                                style = LegadoTheme.typography.labelLarge,
                            )
                        }
                    }
                }

                is ApkUpdateDownloadState.Downloaded -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppText(
                            text = "安装包已就绪，点击下方按钮立即覆盖安装",
                            style = LegadoTheme.typography.labelMedium,
                            color = hyperColors.success,
                        )
                        PrimaryButton(
                            onClick = {
                                ApkUpdateDownloader.installApk(context, matchedState.file).onFailure {
                                    context.toastOnUi("无法拉起安装器：${it.localizedMessage ?: "请检查安装权限"}")
                                }
                            },
                            text = "立即安装",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                is ApkUpdateDownloadState.Failed -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppText(
                            text = "下载失败：${matchedState.message}",
                            style = LegadoTheme.typography.labelMedium,
                            color = hyperColors.danger,
                        )
                        PrimaryButton(
                            onClick = {
                                ApkUpdateDownloader.startDownload(
                                    context = context,
                                    url = updateInfo.downloadUrl,
                                    fileName = updateInfo.fileName,
                                )
                            },
                            text = "重新下载",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

private fun formatMiB(bytes: Long): String {
    val mib = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mib)
}
