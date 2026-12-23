package io.legado.app.ui.config.coverConfig

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.legado.app.R
import io.legado.app.ui.config.settings.search.SearchableSetting
import io.legado.app.ui.config.settings.search.SearchableSettingsList
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.DropdownListSettingItem
import io.legado.app.ui.widget.components.settingItem.SwitchSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton
import io.legado.app.utils.toastOnUi
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun CoverConfigRouteScreen(
    onBackClick: () -> Unit,
    onNavigateToCoverAlbums: () -> Unit,
    viewModel: CoverConfigViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is CoverConfigEffect.ShowToast -> context.toastOnUi(effect.stringRes)
            }
        }
    }
    CoverConfigScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBackClick = onBackClick,
        onNavigateToCoverAlbums = onNavigateToCoverAlbums,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverConfigScreen(
    state: CoverConfigUiState,
    onIntent: (CoverConfigIntent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToCoverAlbums: () -> Unit,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
    val settings = state.settings
    val albumState = state.albumSelection
    val selectedAlbum = albumState.albums
        .firstOrNull { it.id == albumState.selectedAlbumId }

    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.cover_config),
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
            item("cover-basic") {
                SplicedColumnGroup(title = "封面加载与样式") {
                    SearchableSetting("cover.only_wifi") {
                        SwitchSettingItem(
                            title = stringResource(R.string.only_wifi),
                            description = stringResource(R.string.only_wifi_summary),
                            checked = settings.loadOnlyOnWifi,
                            onCheckedChange = { value ->
                                onIntent(CoverConfigIntent.SetLoadOnlyOnWifi(value))
                            }
                        )
                    }

                    SearchableSetting("cover.cover_rule") {
                        ClickableSettingItem(
                            title = stringResource(R.string.cover_rule),
                            description = stringResource(R.string.cover_rule_summary),
                            onClick = { onIntent(CoverConfigIntent.ShowSheet(CoverConfigSheet.Rule)) }
                        )
                    }

                    SearchableSetting("cover.use_default_cover") {
                        SwitchSettingItem(
                            title = stringResource(R.string.use_default_cover),
                            description = stringResource(R.string.use_default_cover_s),
                            checked = settings.useDefaultCover,
                            onCheckedChange = { value ->
                                onIntent(CoverConfigIntent.SetUseDefaultCover(value))
                            }
                        )
                    }

                    SearchableSetting("cover.default_cover") {
                        ClickableSettingItem(
                            title = stringResource(R.string.default_cover),
                            description = selectedAlbum?.let {
                                "${it.name} · ${
                                    stringResource(
                                        R.string.cover_album_day_night_count,
                                        it.lightImages.size,
                                        it.darkImages.size,
                                    )
                                }"
                            } ?: stringResource(R.string.cover_album_none),
                            onClick = { onIntent(CoverConfigIntent.ShowSheet(CoverConfigSheet.Album)) }
                        )
                    }

                    SearchableSetting("cover.cover_restrict_ratio") {
                        SwitchSettingItem(
                            title = stringResource(R.string.cover_restrict_ratio),
                            description = stringResource(R.string.cover_restrict_ratio_summary),
                            checked = settings.restrictCoverRatio,
                            onCheckedChange = { value ->
                                onIntent(CoverConfigIntent.SetRestrictCoverRatio(value))
                            }
                        )
                    }

                    SearchableSetting("cover.network_book_badge_setting") {
                        DropdownListSettingItem(
                            title = stringResource(R.string.network_book_badge_setting),
                            selectedValue = settings.exploreFilterState.toString(),
                            displayEntries = arrayOf(
                                stringResource(R.string.filter_show_all),
                                stringResource(R.string.filter_hide_in_shelf),
                                stringResource(R.string.filter_hide_same_name_author),
                                stringResource(R.string.filter_show_not_in_shelf_only)
                            ),
                            entryValues = arrayOf("0", "1", "2", "3"),
                            onValueChange = { value ->
                                onIntent(CoverConfigIntent.SetExploreFilterState(value.toInt()))
                            }
                        )
                    }
                }
            }

            item("cover-default-text") {
                SplicedColumnGroup(title = "默认封面文字") {
                    SearchableSetting("cover.cover_show_name") {
                        SwitchSettingItem(
                            title = stringResource(R.string.cover_show_name),
                            description = stringResource(R.string.cover_show_name_summary),
                            checked = settings.showName,
                            onCheckedChange = { value ->
                                onIntent(CoverConfigIntent.SetShowDefaultCoverName(value))
                            }
                        )
                    }

                    SearchableSetting("cover.cover_show_author") {
                        SwitchSettingItem(
                            title = stringResource(R.string.cover_show_author),
                            description = stringResource(R.string.cover_show_author_summary),
                            checked = settings.showAuthor,
                            enabled = settings.showName,
                            onCheckedChange = { value ->
                                onIntent(CoverConfigIntent.SetShowDefaultCoverAuthor(value))
                            }
                        )
                    }
                }
            }
        }
    }

    CoverRuleConfigSheet(
        show = state.activeSheet == CoverConfigSheet.Rule,
        state = state.rule,
        onIntent = onIntent,
        onDismissRequest = { onIntent(CoverConfigIntent.DismissSheet) },
    )

    if (state.activeSheet == CoverConfigSheet.Album) {
        CoverAlbumSelectSheet(
            show = true,
            state = albumState,
            onSelect = { onIntent(CoverConfigIntent.SelectAlbum(it)) },
            onManage = {
                onIntent(CoverConfigIntent.DismissSheet)
                onNavigateToCoverAlbums()
            },
            onDismissRequest = { onIntent(CoverConfigIntent.DismissSheet) },
        )
    }
}
