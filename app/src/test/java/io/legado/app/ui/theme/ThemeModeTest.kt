package io.legado.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `fromStorageValue maps known values and defaults unknown to SYSTEM`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("0"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageValue("1"))
        assertEquals(ThemeMode.DARK_OLED, ThemeMode.fromStorageValue("2"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue(""))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("99"))
    }

    @Test
    fun `all entries have distinct storage values`() {
        val values = ThemeMode.entries.map { it.storageValue }
        assertEquals(values.size, values.toSet().size)
    }
}
