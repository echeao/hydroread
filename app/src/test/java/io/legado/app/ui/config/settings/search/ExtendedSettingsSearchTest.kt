package io.legado.app.ui.config.settings.search

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.SavedStateHandle
import io.legado.app.R
import io.legado.app.domain.model.settings.AppShellSettings
import io.legado.app.domain.model.settings.AppUiConfiguration
import io.legado.app.ui.config.otherConfig.OtherConfigIntent
import io.legado.app.ui.config.otherConfig.OtherConfigScreen
import io.legado.app.ui.config.otherConfig.OtherConfigUiState
import io.legado.app.ui.config.privateConfig.PrivateConfigIntent
import io.legado.app.ui.config.privateConfig.PrivateConfigScreen
import io.legado.app.ui.config.privateConfig.PrivateConfigUiState
import io.legado.app.ui.config.settings.reading.ReadSetting
import io.legado.app.ui.config.themeConfig.ThemeConfigIntent
import io.legado.app.ui.config.themeConfig.ThemeConfigScreen
import io.legado.app.ui.config.themeConfig.ThemeConfigUiState
import io.legado.app.ui.main.MainDestination
import io.legado.app.ui.theme.AppTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import splitties.init.injectAsAppCtx

@Suppress("DEPRECATION") // StateRestorationTester uses the JUnit4 ComposeContentTestRule.
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "zh-rCN-w400dp-h800dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class ExtendedSettingsSearchTest {
    @get:Rule val compose = createComposeRule()

    private fun checkCatalog() {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        val vm = SettingsSearchViewModel(SavedStateHandle())
        compose.setContent { AppTheme(AppUiConfiguration()) { SettingsSearchRouteScreen({}, {}, vm) } }
        val fixed = SettingsSearchCatalog.categories +
            SettingsSearchCatalog.items.filter { SettingsSearchCatalog.isPageVisible(it.page) }
        compose.runOnIdle {
            assertEquals(fixed.size, fixed.map { it.id }.toSet().size)
            assertEquals(
                SettingsSearchPage.entries.filter(SettingsSearchCatalog::isPageVisible).toSet(),
                SettingsSearchCatalog.categories.map { it.page }.toSet(),
            )
            for (item in fixed) {
                vm.onIntent(SettingsSearchIntent.QueryChanged(app.getString(item.titleRes)))
                assertTrue("Missing result: ${item.id}", vm.uiState.value.results.any { it.id == item.id })
                val visited = mutableSetOf<String>()
                var parent: SettingsSearchItem? = item
                while (parent != null) {
                    assertTrue("Cyclic prerequisite: ${item.id}", visited.add(parent.id))
                    parent = parent.parentId?.let { assertNotNull(SettingsSearchCatalog.find(it)); SettingsSearchCatalog.find(it) }
                }
            }
            for (item in ReadSetting.entries) {
                vm.onIntent(SettingsSearchIntent.QueryChanged(app.getString(item.titleRes)))
                assertTrue(vm.uiState.value.results.any { it.id == item.id })
            }
            assertNull(SettingsSearchCatalog.find("ai.ai_new_skill"))
        }
    }

    @Test fun `Chinese search covers every category and fixed item`() = checkCatalog()
    @Test @Config(qualifiers = "en-w400dp-h800dp")
    fun `English search covers every category and fixed item`() = checkCatalog()

    @Test
    fun `eye protection is reachable and global e-ink mode is removed`() {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        assertNull(SettingsSearchCatalog.find("theme.eink_global_mode"))
        assertNull(SettingsSearchCatalog.find("my.eink_global_mode"))
        val target = requireNotNull(SettingsSearchCatalog.find("theme.eye_protection_enabled"))
        assertEquals(SettingsSearchPage.Theme, target.page)
        var theme by mutableStateOf(io.legado.app.domain.model.settings.ThemeSettings(eyeProtectionEnabled = false))
        compose.setContent {
            AppTheme(AppUiConfiguration(theme = theme)) {
                SettingsSearchTargetScope(target) {
                    ThemeConfigScreen(
                        ThemeConfigUiState(theme = theme),
                        { intent ->
                            if (intent is ThemeConfigIntent.UpdateTheme) {
                                theme = intent.transform(theme)
                            }
                        },
                        {}, {}, {},
                    )
                }
            }
        }
        val row = hasAnyAncestor(hasTestTag("setting:theme.eye_protection_enabled"))
        val toggle = compose.onNode(
            hasText(app.getString(R.string.eye_protection_enabled)) and isToggleable() and row,
        )
        toggle.assertIsDisplayed().assertIsOff().performClick()
        toggle.assertIsOn().performClick()
        toggle.assertIsOff()
    }

    @Test
    fun `default home page remains selectable and removed geek options are absent from catalog`() {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        for (removedId in listOf(
            "theme.main_navigation_settings",
            "theme.nav_label_mode",
            "theme.theme_config_nav_icons",
            "theme.tabletInterface",
            "theme.multi_pane_layout",
            "theme.navigation_animation",
            "theme.predictive_back",
            "theme.reader_shared_element",
            "theme.text_animation_level",
            "theme.book_info_follow_cover_color",
            "cover.cover_show_shadow",
            "cover.text_color.day",
            "cover.cover_show_name.night",
            "other.anti_alias",
            "other.record_heap_dump_t",
            "other.background_battery_optimization_title",
            "download.cache_book_threads_num_title",
            "download.pre_download_prev",
            "download.bitmap_cache_size",
            "download.image_retain_number",
            "backup.sub_dir",
            "backup.webdav_device_name",
            "backup.backup_ignore",
            "backup.menu_import_old_version",
            "backup.only_latest_backup_t",
            "aloud.cast_voice_pool",
            "aloud.cast_bgm_pool",
            "aloud.voice_effect",
            "aloud.multi_role_recognition",
            "aloud.regex_cast_rule",
        )) {
            assertNull("Removed setting should not remain in catalog: $removedId", SettingsSearchCatalog.find(removedId))
        }
        val target = requireNotNull(SettingsSearchCatalog.find("theme.default_home_page"))
        var shell by mutableStateOf(AppShellSettings())
        compose.setContent {
            AppTheme(AppUiConfiguration(appShell = shell)) {
                SettingsSearchTargetScope(target) {
                    ThemeConfigScreen(
                        ThemeConfigUiState(appShell = shell),
                        { intent ->
                            if (intent is ThemeConfigIntent.SetDefaultHomePage) {
                                shell = shell.copy(defaultHomePage = intent.route)
                            }
                        },
                        {}, {}, {},
                    )
                }
            }
        }
        val row = hasAnyAncestor(hasTestTag("setting:theme.default_home_page"))
        compose.onNode(hasText(app.getString(R.string.default_home_page)) and hasClickAction() and row)
            .assertIsDisplayed()
            .performTouchInput { click() }
        compose.onNode(hasText(app.getString(MainDestination.Explore.labelId)) and hasClickAction())
            .assertIsDisplayed()
            .performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(MainDestination.Explore.route, shell.defaultHomePage)
        }
    }

    private fun assertThemeUnchanged(events: List<ThemeConfigIntent>) {
        for (event in events) {
            fail("Unexpected setting mutation: $event")
        }
    }

    private fun searchAndReturn(engine: String) {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        val vm = SettingsSearchViewModel(SavedStateHandle())
        val shell = AppShellSettings(composeEngine = engine)
        val themeEvents = mutableListOf<ThemeConfigIntent>()
        val otherEvents = mutableListOf<OtherConfigIntent>()
        val restore = StateRestorationTester(compose)
        restore.setContent {
            AppTheme(AppUiConfiguration(appShell = shell)) {
                var target by rememberSaveable { mutableStateOf<String?>(null) }
                val holder = rememberSaveableStateHolder()
                holder.SaveableStateProvider(target ?: "search") {
                    val item = target?.let(SettingsSearchCatalog::find)
                    if (item == null) SettingsSearchRouteScreen({}, { target = it }, vm)
                    else SettingsSearchTargetScope(item) {
                        when (item.page) {
                            SettingsSearchPage.Theme -> ThemeConfigScreen(
                                ThemeConfigUiState(appShell = shell), themeEvents::add, { target = null }, {}, {},
                            )
                            SettingsSearchPage.Other -> OtherConfigScreen(
                                OtherConfigUiState(), otherEvents::add, { target = null },
                            )
                            else -> error("Unexpected destination: ${item.page}")
                        }
                    }
                }
            }
        }
        for ((res, id) in listOf(
            R.string.font_setting to "theme.font_setting",
            R.string.change_icon to "theme.change_icon",
            R.string.language to "other.language",
            R.string.clear_webview_data to "other.clear_webview_data",
        )) {
            val title = app.getString(res)
            compose.onNode(hasSetTextAction()).performTextReplacement(title)
            compose.onNode(hasText(title) and hasClickAction() and
                hasAnyAncestor(hasTestTag("settings-search-result:$id"))).performClick()
            compose.onNodeWithTag("setting:$id").assertIsDisplayed()
            assertThemeUnchanged(themeEvents)
            assertTrue(otherEvents.isEmpty())
            restore.emulateSavedInstanceStateRestore()
            compose.onNodeWithTag("setting:$id").assertIsDisplayed()
            compose.onNodeWithContentDescription(app.getString(R.string.back)).performClick()
            compose.onNode(hasSetTextAction()).assertTextContains(title)
        }
    }

    @Test fun `appearance font and advanced language locate and return in Material`() = searchAndReturn("material")
    @Test @Config(qualifiers = "zh-rCN-w1000dp-h700dp")
    fun `appearance and advanced remain reachable in an expanded window`() = searchAndReturn("material")

    @Test fun `hidden appearance eye protection option locates its visible prerequisite without a mutation`() {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        val item = requireNotNull(SettingsSearchCatalog.find("theme.color_temperature"))
        val themeEvents = mutableListOf<ThemeConfigIntent>()
        compose.setContent {
            AppTheme(AppUiConfiguration()) {
                SettingsSearchTargetScope(item) {
                    ThemeConfigScreen(ThemeConfigUiState(), themeEvents::add, {}, {}, {})
                }
            }
        }
        compose.onNodeWithTag("setting:theme.eye_protection_enabled").assertIsDisplayed()
        compose.onNodeWithText(app.getString(R.string.settings_search_prerequisite,
            app.getString(item.titleRes), app.getString(R.string.eye_protection_enabled))).assertIsDisplayed()
        assertThemeUnchanged(themeEvents)
    }

    @Test fun `hidden privacy password option locates master switch without a mutation`() {
        val app = RuntimeEnvironment.getApplication().also { it.injectAsAppCtx() }
        val item = requireNotNull(SettingsSearchCatalog.find("private.set_local_password"))
        val events = mutableListOf<PrivateConfigIntent>()
        compose.setContent {
            AppTheme(AppUiConfiguration()) {
                SettingsSearchTargetScope(item) {
                    PrivateConfigScreen(
                        state = PrivateConfigUiState(
                            settings = io.legado.app.domain.model.settings.PrivateAccessSettings(enabled = false),
                        ),
                        onIntent = events::add,
                        onBackClick = {},
                    )
                }
            }
        }
        compose.onNodeWithTag("setting:private.private_feature_enabled").assertIsDisplayed()
        compose.onNodeWithTag("setting:private.set_local_password").assertDoesNotExist()
        compose.onNodeWithText(
            app.getString(
                R.string.settings_search_prerequisite,
                app.getString(item.titleRes),
                app.getString(R.string.private_feature_enabled),
            )
        ).assertIsDisplayed()
        assertTrue("Unexpected privacy mutation: $events", events.isEmpty())
    }
}
