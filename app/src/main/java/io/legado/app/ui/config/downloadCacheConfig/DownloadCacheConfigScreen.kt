package io.legado.app.ui.config.downloadCacheConfig

import io.legado.app.ui.config.settings.search.SearchableSetting
import io.legado.app.ui.config.settings.search.SearchableSettingsList
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.alert.AppAlertDialog
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.InputSettingItem
import io.legado.app.ui.widget.components.settingItem.SliderSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton
import org.koin.androidx.compose.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DownloadCacheConfigRouteScreen(
    onBackClick: () -> Unit,
    onNavigateToMaintenance: () -> Unit,
    viewModel: DownloadCacheConfigViewModel = koinViewModel(),
) {
    DownloadCacheConfigScreen(
        state = viewModel.uiState.collectAsStateWithLifecycle().value,
        onIntent = viewModel::onIntent,
        onBackClick = onBackClick,
        onNavigateToMaintenance = onNavigateToMaintenance,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadCacheConfigScreen(
    state: DownloadCacheConfigUiState,
    onIntent: (DownloadCacheConfigIntent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToMaintenance: () -> Unit,
) {
    val settings = state.settings
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()

    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.download_cache_config),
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
            item("download-transfer") {
                SplicedColumnGroup(title = "下载与预加载") {
                    SearchableSetting("download.pre_download") {
                        SliderSettingItem(
                            title = stringResource(R.string.pre_download),
                            description = stringResource(
                                R.string.pre_download_s,
                                settings.preDownloadNum
                            ),
                            value = settings.preDownloadNum.toFloat(),
                            defaultValue = 10f,
                            valueRange = 0f..100f,
                            onValueChange = {
                                onIntent(DownloadCacheConfigIntent.SetPreDownloadNum(it.toInt()))
                            }
                        )
                    }

                    SearchableSetting("download.threads_num_title") {
                        SliderSettingItem(
                            title = stringResource(R.string.threads_num_title),
                            description = stringResource(R.string.threads_num_summary),
                            value = settings.threadCount.coerceIn(1, 32).toFloat(),
                            defaultValue = 8f,
                            valueRange = 1f..32f,
                            onValueChange = {
                                onIntent(DownloadCacheConfigIntent.SetThreadCount(it.toInt()))
                            }
                        )
                    }
                }
            }

            item("download-storage") {
                SplicedColumnGroup(title = "空间与清理") {
                    SearchableSetting("download.cover_cache") {
                        ClickableSettingItem(
                            title = stringResource(R.string.cover_cache),
                            description = stringResource(
                                R.string.cache_size_mb,
                                state.coverCacheSizeMb
                            ),
                            onClick = {
                                onIntent(
                                    DownloadCacheConfigIntent.ShowDialog(
                                        DownloadCacheConfigDialog.ClearCoverCache
                                    )
                                )
                            }
                        )
                    }

                    SearchableSetting("download.clear_cache") {
                        ClickableSettingItem(
                            title = stringResource(R.string.clear_cache),
                            description = stringResource(R.string.clear_cache_summary),
                            onClick = {
                                onIntent(
                                    DownloadCacheConfigIntent.ShowDialog(
                                        DownloadCacheConfigDialog.ClearBookCache
                                    )
                                )
                            }
                        )
                    }

                    SearchableSetting("download.shrink_database") {
                        ClickableSettingItem(
                            title = stringResource(R.string.shrink_database),
                            description = stringResource(R.string.shrink_database_summary),
                            onClick = {
                                onIntent(
                                    DownloadCacheConfigIntent.ShowDialog(
                                        DownloadCacheConfigDialog.ShrinkDatabase
                                    )
                                )
                            }
                        )
                    }

                    SearchableSetting("download.cache_maintenance_title") {
                        ClickableSettingItem(
                            title = stringResource(R.string.cache_maintenance_title),
                            description = stringResource(R.string.cache_maintenance_summary),
                            onClick = onNavigateToMaintenance,
                        )
                    }
                }
            }

            item("download-network") {
                SplicedColumnGroup(title = stringResource(R.string.network)) {
                    SearchableSetting("download.user_agent") {
                        InputSettingItem(
                            title = stringResource(R.string.user_agent),
                            value = settings.userAgent,
                            onConfirm = { onIntent(DownloadCacheConfigIntent.SetUserAgent(it)) }
                        )
                    }
                }
            }
        }

        AppAlertDialog(
            show = state.dialog == DownloadCacheConfigDialog.ClearBookCache,
            onDismissRequest = { onIntent(DownloadCacheConfigIntent.DismissDialog) },
            title = stringResource(R.string.clear_cache),
            text = stringResource(R.string.sure_del),
            onConfirm = {
                onIntent(DownloadCacheConfigIntent.ConfirmDialog)
            },
            onDismiss = { onIntent(DownloadCacheConfigIntent.DismissDialog) }
        )

        AppAlertDialog(
            show = state.dialog == DownloadCacheConfigDialog.ClearCoverCache,
            onDismissRequest = { onIntent(DownloadCacheConfigIntent.DismissDialog) },
            title = stringResource(R.string.cover_cache),
            text = stringResource(R.string.sure_del),
            onConfirm = {
                onIntent(DownloadCacheConfigIntent.ConfirmDialog)
            },
            onDismiss = { onIntent(DownloadCacheConfigIntent.DismissDialog) }
        )

        AppAlertDialog(
            show = state.dialog == DownloadCacheConfigDialog.ShrinkDatabase,
            onDismissRequest = { onIntent(DownloadCacheConfigIntent.DismissDialog) },
            title = stringResource(R.string.shrink_database),
            text = stringResource(R.string.sure),
            onConfirm = {
                onIntent(DownloadCacheConfigIntent.ConfirmDialog)
            },
            onDismiss = { onIntent(DownloadCacheConfigIntent.DismissDialog) }
        )
    }
}
