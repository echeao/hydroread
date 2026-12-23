package io.legado.app.ui.config.themeConfig

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.domain.model.settings.AppShellSettings
import io.legado.app.domain.model.settings.ThemeSettings
import io.legado.app.domain.model.settings.isEyeProtectionConfigured
import io.legado.app.ui.config.settings.search.SearchableSetting
import io.legado.app.ui.config.settings.search.SearchableSettingsList
import io.legado.app.ui.main.MainDestination
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.HyperThemeModeSegmentedBar
import io.legado.app.ui.theme.HyperThemePaletteGrid
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.ThemeMode
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.FontFolderState
import io.legado.app.ui.widget.components.FontSelectSheet
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.alert.AppAlertDialog
import io.legado.app.ui.widget.components.dialog.TimePickerDialog
import io.legado.app.ui.widget.components.modalBottomSheet.SheetAction
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.DropdownListSettingItem
import io.legado.app.ui.widget.components.settingItem.SliderSettingItem
import io.legado.app.ui.widget.components.settingItem.SwitchSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeConfigScreen(
    state: ThemeConfigUiState,
    onIntent: (ThemeConfigIntent) -> Unit,
    onBackClick: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToCustomTheme: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToThemeManage: () -> Unit,
    @Suppress("UNUSED_PARAMETER") useNavigationRail: Boolean = false,
) {
    val appShell = state.appShell
    val theme = state.theme
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
    val resources = LocalResources.current
    fun updateTheme(transform: (ThemeSettings) -> ThemeSettings) =
        onIntent(ThemeConfigIntent.UpdateTheme(transform))
    val fontFolderState = remember(state.fontFolder) {
        FontFolderState.Loaded(state.fontFolder.takeIf { it.isNotEmpty() }?.let(Uri::parse))
    }

    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.theme_setting),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    TopBarNavigationButton(onClick = onBackClick)
                }
            )
        }
    ) { paddingValues ->
        SearchableSettingsList(
            modifier = Modifier.fillMaxSize(),
            contentPadding = adaptiveContentPadding(
                top = paddingValues.calculateTopPadding(),
                bottom = 120.dp
            )
        ) {
            item("theme-palette") {
                val hyperColors = LocalHyperColors.current

                // HyperOS 4 家族外观卡：与首次启动引导页同源的 8 套主题色盘 4×2 网格 + 三段式深浅切换器
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(HyperShapes.Card)
                        .background(hyperColors.surfaceCard)
                        .then(
                            if (hyperColors.isDark) {
                                Modifier.border(
                                    0.5.dp,
                                    hyperColors.hairline,
                                    HyperShapes.Card,
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SearchableSetting("theme.theme") {
                        HyperThemePaletteGrid(
                            activePaletteId = theme.appTheme,
                            onSelectPalette = { paletteId ->
                                onIntent(ThemeConfigIntent.SelectTheme(paletteId))
                            },
                        )
                    }

                    // 三段式深浅模式切换器（暗色默认锁定 OLED 纯黑）
                    SearchableSetting("theme.theme_mode") {
                        HyperThemeModeSegmentedBar(
                            selectedMode = ThemeMode.fromStorageValue(appShell.themeMode),
                            onSelectMode = { mode ->
                                onIntent(ThemeConfigIntent.SetThemeMode(mode.storageValue))
                            },
                        )
                    }
                }

                SplicedColumnGroup {
                    SearchableSetting("theme.change_icon") {
                        ClickableSettingItem(
                            title = stringResource(R.string.change_icon),
                            description = stringResource(R.string.change_icon_summary),
                            onClick = {
                                onIntent(ThemeConfigIntent.ShowSheet(ThemeConfigSheet.LauncherIcon))
                            }
                        )
                    }
                }
            }

            item("theme-fonts") {
                SplicedColumnGroup(title = "字体与字号") {
                    SearchableSetting("theme.font_setting") {
                        ClickableSettingItem(
                            title = stringResource(R.string.font_setting),
                            onClick = { onIntent(ThemeConfigIntent.ShowSheet(ThemeConfigSheet.Font)) }
                        )
                    }
                    SearchableSetting("theme.font_scale") {
                        SliderSettingItem(
                            title = stringResource(R.string.font_scale),
                            valueLabel = {
                                resources.getString(R.string.font_scale_summary, it / 10f)
                            },
                            value = appShell.fontScale.toFloat(),
                            defaultValue = 10f,
                            valueRange = 8f..16f,
                            steps = 7,
                            onValueChange = { value ->
                                onIntent(
                                    ThemeConfigIntent.SetFontScale(value.toInt())
                                )
                            }
                        )
                    }
                }
            }

            item("theme-general-display") {
                val visibleDestinations = MainDestination.ordered(appShell.mainNavigationOrder)
                    .filter { it.isVisibleInAppShell(appShell) }
                val selectedDefaultHome = appShell.defaultHomePage.takeIf { route ->
                    visibleDestinations.any { it.route == route }
                } ?: MainDestination.Bookshelf.route

                SplicedColumnGroup(title = "常规显示") {
                    SearchableSetting("theme.default_home_page") {
                        DropdownListSettingItem(
                            title = stringResource(R.string.default_home_page),
                            selectedValue = selectedDefaultHome,
                            displayEntries = visibleDestinations
                                .map { stringResource(it.labelId) }
                                .toTypedArray(),
                            entryValues = visibleDestinations
                                .map { it.route }
                                .toTypedArray(),
                            onValueChange = {
                                onIntent(ThemeConfigIntent.SetDefaultHomePage(it))
                            },
                        )
                    }
                    SearchableSetting("theme.show_status") {
                        SwitchSettingItem(
                            title = stringResource(R.string.show_status),
                            checked = appShell.showStatusBar,
                            onCheckedChange = {
                                onIntent(ThemeConfigIntent.SetShowStatusBar(it))
                            }
                        )
                    }
                }
            }

            item("theme-eye-protection") {
                SplicedColumnGroup(title = stringResource(R.string.eye_protection)) {
                    SearchableSetting("theme.eye_protection_enabled") {
                        SwitchSettingItem(
                            title = stringResource(R.string.eye_protection_enabled),
                            description = stringResource(R.string.eye_protection_enabled_summary),
                            checked = theme.eyeProtectionEnabled,
                            onCheckedChange = { value ->
                                updateTheme { it.copy(eyeProtectionEnabled = value) }
                            }
                        )
                    }

                    SearchableSetting("theme.eye_protection_auto_night") {
                        SwitchSettingItem(
                            title = stringResource(R.string.eye_protection_auto_night),
                            description = stringResource(R.string.eye_protection_auto_night_summary),
                            checked = theme.eyeProtectionAutoNight,
                            onCheckedChange = { value ->
                                updateTheme { it.copy(eyeProtectionAutoNight = value) }
                            }
                        )
                    }

                    AnimatedVisibility(visible = theme.isEyeProtectionConfigured) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            SearchableSetting("theme.color_temperature") {
                                SliderSettingItem(
                                    title = stringResource(R.string.color_temperature),
                                    description = stringResource(
                                        R.string.color_temperature_summary,
                                        theme.colorTemperature
                                    ),
                                    value = theme.colorTemperature.toFloat(),
                                    defaultValue = 50f,
                                    valueRange = 0f..100f,
                                    onValueChange = { value ->
                                        updateTheme { it.copy(colorTemperature = value.toInt()) }
                                    }
                                )
                            }

                            SearchableSetting("theme.eye_protection_schedule") {
                                SwitchSettingItem(
                                    title = stringResource(R.string.eye_protection_schedule),
                                    description = stringResource(R.string.eye_protection_schedule_summary),
                                    checked = theme.eyeProtectionSchedule,
                                    onCheckedChange = { value ->
                                        updateTheme { it.copy(eyeProtectionSchedule = value) }
                                    }
                                )
                            }

                            AnimatedVisibility(visible = theme.eyeProtectionSchedule) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    SearchableSetting("theme.eye_protection_start_time") {
                                        ClickableSettingItem(
                                            title = stringResource(R.string.eye_protection_start_time),
                                            option = theme.eyeProtectionStartTime,
                                            onClick = {
                                                onIntent(
                                                    ThemeConfigIntent.RequestTimePicker(
                                                        ThemeTimeField.EyeProtectionStart,
                                                        theme.eyeProtectionStartTime,
                                                    )
                                                )
                                            }
                                        )
                                    }
                                    SearchableSetting("theme.eye_protection_end_time") {
                                        ClickableSettingItem(
                                            title = stringResource(R.string.eye_protection_end_time),
                                            option = theme.eyeProtectionEndTime,
                                            onClick = {
                                                onIntent(
                                                    ThemeConfigIntent.RequestTimePicker(
                                                        ThemeTimeField.EyeProtectionEnd,
                                                        theme.eyeProtectionEndTime,
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item("theme-reset-defaults") {
                SplicedColumnGroup {
                    SearchableSetting("theme.theme_config_reset_defaults") {
                        ClickableSettingItem(
                            title = stringResource(R.string.theme_config_reset_defaults),
                            description = stringResource(R.string.theme_config_reset_defaults_summary),
                            onClick = {
                                onIntent(
                                    ThemeConfigIntent.ShowDialog(ThemeConfigDialog.ResetDefaults)
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    AppAlertDialog(
        show = state.activeDialog == ThemeConfigDialog.ResetDefaults,
        onDismissRequest = { onIntent(ThemeConfigIntent.DismissDialog) },
        title = stringResource(R.string.theme_config_reset_defaults),
        text = stringResource(R.string.theme_config_reset_defaults_confirm),
        confirmText = stringResource(R.string.reset),
        dismissText = stringResource(R.string.cancel),
        onConfirm = { onIntent(ThemeConfigIntent.ResetDefaults) },
        onDismiss = { onIntent(ThemeConfigIntent.DismissDialog) },
    )

    val timePickerDialog = state.activeDialog as? ThemeConfigDialog.TimePicker
    if (timePickerDialog != null) {
        TimePickerDialog(
            title = stringResource(
                when (timePickerDialog.field) {
                    ThemeTimeField.EyeProtectionStart -> R.string.eye_protection_start_time
                    ThemeTimeField.EyeProtectionEnd -> R.string.eye_protection_end_time
                }
            ),
            currentValue = timePickerDialog.currentValue,
            onDismissRequest = { onIntent(ThemeConfigIntent.DismissDialog) },
            onConfirm = { value ->
                onIntent(ThemeConfigIntent.SetTime(timePickerDialog.field, value))
                onIntent(ThemeConfigIntent.DismissDialog)
            },
        )
    }

    LauncherIconPickerSheet(
        show = state.activeSheet == ThemeConfigSheet.LauncherIcon,
        selectedValue = appShell.launcherIcon,
        onDismissRequest = { onIntent(ThemeConfigIntent.DismissSheet) },
        onValueChange = { onIntent(ThemeConfigIntent.SelectLauncherIcon(it)) }
    )

    FontSelectSheet(
        show = state.activeSheet == ThemeConfigSheet.Font,
        title = stringResource(R.string.font_setting),
        folderState = fontFolderState,
        selectedFontPath = theme.appFontPath,
        onDismissRequest = { onIntent(ThemeConfigIntent.DismissSheet) },
        onSelectFont = { onIntent(ThemeConfigIntent.SelectAppFont(it)) },
        onOpenFolderPicker = { onIntent(ThemeConfigIntent.RequestFontFolder) },
        startSheetAction = SheetAction(
            icon = Icons.Default.Delete,
            contentDescription = stringResource(R.string.clear),
            onClick = {
                onIntent(ThemeConfigIntent.ClearAppFont)
                onIntent(ThemeConfigIntent.DismissSheet)
            },
        ),
        folderIcon = Icons.Default.Add,
        folderContentDescription = stringResource(R.string.select_folder),
        emptyText = stringResource(R.string.theme_config_no_font_files),
    )
}

private fun MainDestination.isVisibleInAppShell(settings: AppShellSettings): Boolean = when (this) {
    MainDestination.Home -> settings.showHome
    MainDestination.Explore -> settings.showDiscovery
    MainDestination.Rss -> settings.showRss
    MainDestination.Bookshelf, MainDestination.My -> true
}
