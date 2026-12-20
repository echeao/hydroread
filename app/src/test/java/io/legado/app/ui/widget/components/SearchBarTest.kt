package io.legado.app.ui.widget.components

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import io.legado.app.domain.model.settings.AppUiConfiguration
import io.legado.app.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import splitties.init.injectAsAppCtx

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34], qualifiers = "w398dp-h800dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class SearchBarTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun nativeSearchBarHandlesInputClearAndSubmit() {
        val query = mutableStateOf("")
        var cleared = 0
        var submitted: String? = null
        setContent {
            SearchBar(
                modifier = Modifier.width(320.dp).testTag("search-bar"),
                query = query.value,
                onQueryChange = { query.value = it },
                onSearch = { submitted = it },
                placeholder = "Find books",
                autoFocus = false,
                leadingIcon = { Box(Modifier.size(20.dp).testTag("leading")) },
                onClear = {
                    cleared++
                    query.value = ""
                },
                clearDescription = "Clear books",
            )
        }
        // Material 3 TextField 会将无语义子 Box 合并进主节点，需通过未合并语义树验证前导图标渲染
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertIsDisplayed()
        val field = compose.onNode(hasSetTextAction())
        field.performTextInput("Ocean")
        compose.runOnIdle { assertEquals("Ocean", query.value) }
        compose.onNode(hasClickAction() and hasContentDescription("Clear books")).performClick()
        compose.runOnIdle {
            assertEquals("", query.value)
            assertEquals(1, cleared)
        }
        field.performTextInput("Coast")
        field.performImeAction()
        compose.runOnIdle { assertEquals("Coast", submitted) }
    }

    private fun setContent(content: @Composable () -> Unit) {
        RuntimeEnvironment.getApplication().injectAsAppCtx()
        compose.setContent {
            AppTheme(
                AppUiConfiguration(),
                applyBackground = false,
                content = content,
            )
        }
    }
}
