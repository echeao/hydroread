package io.legado.app.ui.main.my

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.domain.model.settings.AppUiConfiguration
import io.legado.app.ui.theme.AppTheme
import io.legado.app.ui.theme.HyperThemePalette
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.M3GlassScrollBehavior
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
@Config(application = Application::class, sdk = [35], qualifiers = "zh-rCN-w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class MyScreenScrollTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `my screen scrolls via touch swipe to bottom settings item when top bar has no back icon`() {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        var openedSettings = false
        compose.setContent {
            AppTheme(AppUiConfiguration()) {
                MyScreen(
                    state = MyUiState(),
                    onIntent = {},
                    onOpenSettings = { openedSettings = true },
                    onNavigate = {},
                    onBackClick = null,
                )
            }
        }
        // 展开「外观主题」确保内容高度显著超出 640dp 视口
        compose.onNodeWithText(HyperThemePalette.WARM_PAPER.displayName).performClick()
        repeat(3) {
            compose.onRoot().performTouchInput {
                swipeUp(
                    startY = bottom * 0.8f,
                    endY = top + (bottom - top) * 0.2f,
                )
            }
        }
        val settingsNode = compose.onNodeWithText(app.getString(R.string.setting))
        settingsNode.assertIsDisplayed().performClick()
        assertTrue(openedSettings)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun `fixed top bar without navigation icon keeps heightOffsetLimit zero and scrolls lazy list`() {
        RuntimeEnvironment.getApplication().injectAsAppCtx()
        lateinit var m3Behavior: M3GlassScrollBehavior
        lateinit var listState: androidx.compose.foundation.lazy.LazyListState
        compose.setContent {
            AppTheme(AppUiConfiguration()) {
                val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
                m3Behavior = scrollBehavior as M3GlassScrollBehavior
                listState = androidx.compose.foundation.lazy.rememberLazyListState()
                AppScaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    topBar = {
                        GlassMediumFlexibleTopAppBar(
                            title = "书架",
                            scrollBehavior = scrollBehavior,
                        )
                    },
                ) { padding ->
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("bookshelf-list"),
                        contentPadding = padding,
                    ) {
                        items(30) { index ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .testTag("item-$index")
                            )
                        }
                    }
                }
            }
        }
        compose.runOnIdle {
            assertEquals(0f, m3Behavior.m3Behavior.state.heightOffsetLimit, 0f)
        }
        repeat(4) {
            compose.onNodeWithTag("bookshelf-list").performTouchInput {
                swipeUp(
                    startY = bottom * 0.8f,
                    endY = top + (bottom - top) * 0.2f,
                )
            }
        }
        compose.onNodeWithTag("item-0").assertDoesNotExist()
        val targetIndex = compose.runOnIdle {
            assertEquals(0f, m3Behavior.m3Behavior.state.heightOffsetLimit, 0f)
            assertTrue(
                "Expected list to scroll past item 10, got firstVisibleItemIndex=${listState.firstVisibleItemIndex}",
                listState.firstVisibleItemIndex >= 10,
            )
            assertTrue(
                "Expected contentOffset < 0 after scrolling, got ${m3Behavior.m3Behavior.state.contentOffset}",
                m3Behavior.m3Behavior.state.contentOffset < 0f,
            )
            listState.firstVisibleItemIndex + 2
        }
        compose.onNodeWithTag("item-$targetIndex").assertIsDisplayed()
    }
}
