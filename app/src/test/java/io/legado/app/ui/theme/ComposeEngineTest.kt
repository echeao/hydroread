package io.legado.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ComposeEngineTest {
    @Test
    fun allPersistedEngineValuesResolveToNativeMaterial() {
        listOf("material", "Material", "miuix", "Miuix", "MIUIX", "mochi", "Mochi", "MOCHI", "", "unknown").forEach { value ->
            assertEquals(value, ComposeEngine.Material, ThemeResolver.resolveComposeEngine(value))
        }
    }
}
