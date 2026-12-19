package io.legado.app.feature.bookexport

import androidx.compose.runtime.Stable

/**
 * 文本书籍导出选项（支持 TXT 与 EPUB）。
 */
@Stable
data class BookExportOptions(
    val exportUseReplace: Boolean = true,
    val enableCustomExport: Boolean = false,
    val exportNoChapterName: Boolean = false,
    val exportToWebDav: Boolean = false,
    val exportPictureFile: Boolean = false,
    val parallelExportBook: Boolean = false,
    val exportType: Int = 0,
    val exportCharset: String = "UTF-8",
    val bookExportFileName: String? = null,
    val episodeExportFileName: String = "",
) {
    val isCustomEpubExportEnabled: Boolean
        get() = enableCustomExport && exportType == 1

    fun usesCustomEpubExport(): Boolean = isCustomEpubExportEnabled

    fun exportTypeValue(): String = if (exportType == 1) "epub" else "txt"
}
