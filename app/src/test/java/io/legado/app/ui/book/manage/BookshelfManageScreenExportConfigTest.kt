package io.legado.app.ui.book.manage

import io.legado.app.feature.bookexport.BookExportOptions
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookshelfManageScreenExportConfigTest {

    @Test
    fun customExport_requiresEpubFormat() {
        assertFalse(
            BookExportOptions(
                enableCustomExport = true,
                exportType = 0
            ).isCustomEpubExportEnabled
        )
        assertTrue(
            BookExportOptions(
                enableCustomExport = true,
                exportType = 1
            ).isCustomEpubExportEnabled
        )
        assertFalse(
            BookExportOptions(
                enableCustomExport = false,
                exportType = 1
            ).isCustomEpubExportEnabled
        )
    }
}
