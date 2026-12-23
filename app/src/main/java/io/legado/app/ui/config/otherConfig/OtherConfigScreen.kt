package io.legado.app.ui.config.otherConfig

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.config.settings.search.SearchableSetting
import io.legado.app.ui.config.settings.search.SearchableSettingsList
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.DropdownListSettingItem
import io.legado.app.ui.widget.components.settingItem.InputSettingItem
import io.legado.app.ui.widget.components.settingItem.SwitchSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherConfigScreen(
    state: OtherConfigUiState,
    onIntent: (OtherConfigIntent) -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()

    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.other_setting),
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
            item("other-general") {
                SplicedColumnGroup(title = "常规与启动") {
                    SearchableSetting("other.language") {
                        DropdownListSettingItem(
                            title = stringResource(R.string.language),
                            selectedValue = state.language,
                            displayEntries = stringArrayResource(R.array.language),
                            entryValues = stringArrayResource(R.array.language_value),
                            onValueChange = { onIntent(OtherConfigIntent.LanguageChanged(it)) }
                        )
                    }

                    SearchableSetting("other.auto_check_update_on_start_title") {
                        SwitchSettingItem(
                            title = stringResource(R.string.auto_check_update_on_start_title),
                            description = stringResource(R.string.auto_check_update_on_start_summary),
                            checked = state.autoCheckUpdateOnStart,
                            onCheckedChange = {
                                onIntent(OtherConfigIntent.AutoCheckUpdateOnStartChanged(it))
                            }
                        )
                    }

                    SearchableSetting("other.update_endpoint_title") {
                        DropdownListSettingItem(
                            title = stringResource(R.string.update_endpoint_title),
                            description = stringResource(R.string.update_endpoint_summary),
                            selectedValue = state.updateEndpoint,
                            displayEntries = stringArrayResource(R.array.update_endpoint),
                            entryValues = stringArrayResource(R.array.update_endpoint_value),
                            onValueChange = { onIntent(OtherConfigIntent.UpdateEndpointChanged(it)) }
                        )
                    }

                    SearchableSetting("other.pt_auto_refresh") {
                        SwitchSettingItem(
                            title = stringResource(R.string.pt_auto_refresh),
                            description = stringResource(R.string.ps_auto_refresh),
                            checked = state.autoRefresh,
                            onCheckedChange = { onIntent(OtherConfigIntent.AutoRefreshChanged(it)) }
                        )
                    }

                    SearchableSetting("other.pt_default_read") {
                        SwitchSettingItem(
                            title = stringResource(R.string.pt_default_read),
                            description = stringResource(R.string.ps_default_read),
                            checked = state.defaultToRead,
                            onCheckedChange = { onIntent(OtherConfigIntent.DefaultToReadChanged(it)) }
                        )
                    }

                    SearchableSetting("other.book_tree_uri_t") {
                        ClickableSettingItem(
                            title = stringResource(R.string.book_tree_uri_t),
                            description = state.defaultBookTreeUri,
                            onClick = {
                                onIntent(OtherConfigIntent.ShowOverlay(OtherConfigOverlay.FilePicker))
                            }
                        )
                    }
                }
            }

            item("other-reading") {
                SplicedColumnGroup(title = "阅读与内容") {
                    SearchableSetting("other.replace_enable_default_t") {
                        SwitchSettingItem(
                            title = stringResource(R.string.replace_enable_default_t),
                            description = stringResource(R.string.replace_enable_default_s),
                            checked = state.replaceEnableDefault,
                            onCheckedChange = {
                                onIntent(OtherConfigIntent.ReplaceEnableDefaultChanged(it))
                            }
                        )
                    }

                    SearchableSetting("other.auto_clear_expired") {
                        SwitchSettingItem(
                            title = stringResource(R.string.auto_clear_expired),
                            description = stringResource(R.string.auto_clear_expired_summary),
                            checked = state.autoClearExpired,
                            onCheckedChange = {
                                onIntent(OtherConfigIntent.AutoClearExpiredChanged(it))
                            }
                        )
                    }

                    SearchableSetting("other.block_source_browser") {
                        SwitchSettingItem(
                            title = stringResource(R.string.block_source_browser),
                            description = stringResource(R.string.block_source_browser_summary),
                            checked = state.blockSourceBrowser,
                            onCheckedChange = {
                                onIntent(OtherConfigIntent.BlockSourceBrowserChanged(it))
                            }
                        )
                    }

                    SearchableSetting("other.show_add_to_shelf_alert_title") {
                        SwitchSettingItem(
                            title = stringResource(R.string.show_add_to_shelf_alert_title),
                            description = stringResource(R.string.show_add_to_shelf_alert_summary),
                            checked = state.showAddToShelfAlert,
                            onCheckedChange = {
                                onIntent(OtherConfigIntent.ShowAddToShelfAlertChanged(it))
                            }
                        )
                    }
                }
            }

            item("other-system") {
                SplicedColumnGroup(title = "系统与维护") {
                    SearchableSetting("other.web_service_auto_start") {
                        SwitchSettingItem(
                            title = stringResource(R.string.web_service_auto_start),
                            checked = state.webServiceAutoStart,
                            onCheckedChange = {
                                onIntent(OtherConfigIntent.WebServiceAutoStartChanged(it))
                            }
                        )
                    }

                    SearchableSetting("other.web_port_title") {
                        InputSettingItem(
                            title = stringResource(R.string.web_port_title),
                            value = state.webPort.toString(),
                            onConfirm = { input ->
                                input.toIntOrNull()?.let { port ->
                                    onIntent(OtherConfigIntent.WebPortChanged(port))
                                }
                            }
                        )
                    }

                    SearchableSetting("other.background_battery_optimization_title") {
                        ClickableSettingItem(
                            title = stringResource(R.string.background_battery_optimization_title),
                            description = stringResource(
                                if (state.isBatteryIgnored) R.string.battery_optimization_status_ignored
                                else R.string.battery_optimization_status_not_ignored
                            ),
                            onClick = {
                                onIntent(
                                    OtherConfigIntent.ShowOverlay(
                                        OtherConfigOverlay.BatteryOptimizationGuide
                                    )
                                )
                            }
                        )
                    }

                    SearchableSetting("other.clear_webview_data") {
                        ClickableSettingItem(
                            title = stringResource(R.string.clear_webview_data),
                            description = stringResource(R.string.clear_webview_data_summary),
                            onClick = {
                                onIntent(
                                    OtherConfigIntent.ShowOverlay(
                                        OtherConfigOverlay.ClearWebViewConfirmation
                                    )
                                )
                            }
                        )
                    }

                    SearchableSetting("other.record_log") {
                        SwitchSettingItem(
                            title = stringResource(R.string.record_log),
                            description = stringResource(R.string.record_debug_log),
                            checked = state.recordLog,
                            onCheckedChange = { onIntent(OtherConfigIntent.RecordLogChanged(it)) }
                        )
                    }
                }
            }
        }
    }
}
