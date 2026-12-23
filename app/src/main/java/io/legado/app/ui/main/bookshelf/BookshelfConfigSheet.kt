package io.legado.app.ui.main.bookshelf

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.domain.model.settings.BookshelfHeaderStyle
import io.legado.app.domain.model.settings.BookshelfSettings
import io.legado.app.ui.config.themeConfig.TagColorPair
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.widget.components.divider.PillHeaderDivider
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.components.settingItem.CompactDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.CompactSliderSettingItem
import io.legado.app.ui.widget.components.settingItem.CompactSwitchSettingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookshelfConfigSheet(
    show: Boolean,
    settings: BookshelfSettings,
    onUpdate: ((BookshelfSettings) -> BookshelfSettings) -> Unit,
    @Suppress("UNUSED_PARAMETER") onHeaderStyleChange: (BookshelfHeaderStyle) -> Unit,
    @Suppress("UNUSED_PARAMETER") enableCustomTagColors: Boolean,
    @Suppress("UNUSED_PARAMETER") customTagColors: List<TagColorPair>,
    @Suppress("UNUSED_PARAMETER") themeColor: Int,
    @Suppress("UNUSED_PARAMETER") onCustomTagColorsEnabledChange: (Boolean) -> Unit,
    @Suppress("UNUSED_PARAMETER") onCustomTagColorsChange: (List<TagColorPair>) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val layoutMode =
        if (isLandscape) settings.bookshelfLayoutModeLandscape
        else settings.bookshelfLayoutModePortrait
    val gridCount =
        if (isLandscape) settings.bookshelfLayoutGridLandscape
        else settings.bookshelfLayoutGridPortrait

    AppModalBottomSheet(
        title = stringResource(R.string.bookshelf_layout),
        show = show,
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // 1. 分组
            PillHeaderDivider(title = stringResource(R.string.group))

            val groupStyleEntries = stringArrayResource(R.array.group_style)
            val groupStyleValues = remember(groupStyleEntries.size) {
                Array(groupStyleEntries.size) { it.toString() }
            }
            CompactDropdownSettingItem(
                title = stringResource(R.string.group_style),
                selectedValue = settings.bookGroupStyle.toString(),
                displayEntries = groupStyleEntries,
                entryValues = groupStyleValues,
                onValueChange = { value ->
                    onUpdate { it.copy(bookGroupStyle = value.toInt()) }
                },
            )

            CompactSwitchSettingItem(
                title = stringResource(R.string.hide_empty_groups),
                checked = settings.hideEmptyGroups,
                color = LegadoTheme.colorScheme.surface,
                onCheckedChange = { value ->
                    onUpdate { it.copy(hideEmptyGroups = value) }
                },
            )

            // 2. 排序
            PillHeaderDivider(title = stringResource(R.string.sort))

            val sortEntries = stringArrayResource(R.array.bookshelf_px_array)
            val sortEntryValues = remember(sortEntries.size) {
                Array(sortEntries.size) { it.toString() }
            }
            CompactDropdownSettingItem(
                title = stringResource(R.string.sort),
                selectedValue = settings.bookshelfSort.toString(),
                displayEntries = sortEntries,
                entryValues = sortEntryValues,
                onValueChange = { value ->
                    onUpdate { it.copy(bookshelfSort = value.toInt()) }
                },
            )

            CompactDropdownSettingItem(
                title = stringResource(R.string.sort_order),
                selectedValue = settings.bookshelfSortOrder.toString(),
                displayEntries = arrayOf(
                    stringResource(R.string.ascending_order),
                    stringResource(R.string.descending_order),
                ),
                entryValues = arrayOf("0", "1"),
                onValueChange = { value ->
                    onUpdate { it.copy(bookshelfSortOrder = value.toInt()) }
                },
            )

            // 3. 布局
            PillHeaderDivider(title = stringResource(R.string.bookshelf_section_layout))

            CompactDropdownSettingItem(
                title = stringResource(R.string.layout_mode),
                description = stringResource(
                    if (isLandscape) R.string.screen_landscape else R.string.screen_portrait
                ),
                selectedValue = layoutMode.toString(),
                displayEntries = arrayOf(
                    stringResource(R.string.layout_mode_list),
                    stringResource(R.string.layout_mode_grid),
                ),
                entryValues = arrayOf("0", "1"),
                onValueChange = { value ->
                    onUpdate {
                        if (isLandscape) {
                            it.copy(bookshelfLayoutModeLandscape = value.toInt())
                        } else {
                            it.copy(bookshelfLayoutModePortrait = value.toInt())
                        }
                    }
                },
            )

            AnimatedVisibility(visible = layoutMode == 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val gridLayoutEntries = stringArrayResource(R.array.bookshelf_grid_layout)
                    val gridLayoutValues = remember(gridLayoutEntries.size) {
                        Array(gridLayoutEntries.size) { it.toString() }
                    }
                    CompactDropdownSettingItem(
                        title = stringResource(R.string.grid_style),
                        selectedValue = settings.bookshelfGridLayout.toString(),
                        displayEntries = gridLayoutEntries,
                        entryValues = gridLayoutValues,
                        onValueChange = { value ->
                            onUpdate { it.copy(bookshelfGridLayout = value.toInt()) }
                        },
                    )

                    CompactSliderSettingItem(
                        title = stringResource(R.string.number_rows_columns),
                        value = gridCount.coerceIn(2, 6).toFloat(),
                        valueRange = 2f..6f,
                        steps = 3,
                        onValueChange = { value ->
                            val columns = value.toInt()
                            // 原子开启固定列数，避免历史勾选“固定封面宽度”的用户调节列数后不生效
                            onUpdate {
                                if (isLandscape) {
                                    it.copy(
                                        bookshelfGridFixedColumns = true,
                                        bookshelfLayoutGridLandscape = columns,
                                    )
                                } else {
                                    it.copy(
                                        bookshelfGridFixedColumns = true,
                                        bookshelfLayoutGridPortrait = columns,
                                    )
                                }
                            }
                        },
                    )
                }
            }

            AnimatedVisibility(visible = layoutMode != 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchSettingItem(
                        title = stringResource(R.string.compact_details),
                        checked = settings.bookshelfLayoutCompact,
                        color = LegadoTheme.colorScheme.surface,
                        onCheckedChange = { value ->
                            onUpdate { it.copy(bookshelfLayoutCompact = value) }
                        },
                    )

                    CompactSwitchSettingItem(
                        title = stringResource(R.string.show_more_info),
                        checked = settings.showBookIntro,
                        color = LegadoTheme.colorScheme.surface,
                        onCheckedChange = { value ->
                            onUpdate { it.copy(showBookIntro = value) }
                        },
                    )
                }
            }

            CompactSliderSettingItem(
                title = stringResource(R.string.max_title_lines),
                value = settings.bookshelfTitleMaxLines.coerceIn(1, 3).toFloat(),
                valueRange = 1f..3f,
                steps = 1,
                onValueChange = { value ->
                    onUpdate { it.copy(bookshelfTitleMaxLines = value.toInt()) }
                },
            )

            // 4. 角标与信息
            PillHeaderDivider(title = stringResource(R.string.bookshelf_section_badge))

            CompactSwitchSettingItem(
                title = stringResource(R.string.show_unread),
                checked = settings.showUnread,
                color = LegadoTheme.colorScheme.surface,
                onCheckedChange = { value ->
                    onUpdate { it.copy(showUnread = value) }
                },
            )

            CompactSwitchSettingItem(
                title = stringResource(R.string.show_last_update_time),
                checked = settings.showLastUpdateTime,
                color = LegadoTheme.colorScheme.surface,
                onCheckedChange = { value ->
                    onUpdate { it.copy(showLastUpdateTime = value) }
                },
            )

            CompactSwitchSettingItem(
                title = stringResource(R.string.show_book_count),
                checked = settings.showBookCount,
                color = LegadoTheme.colorScheme.surface,
                onCheckedChange = { value ->
                    onUpdate { it.copy(showBookCount = value) }
                },
            )

            // 5. 其他
            PillHeaderDivider(title = stringResource(R.string.other))

            CompactSwitchSettingItem(
                title = stringResource(R.string.show_bookshelf_fast_scroller),
                checked = settings.showBookshelfFastScroller,
                color = LegadoTheme.colorScheme.surface,
                onCheckedChange = { value ->
                    onUpdate { it.copy(showBookshelfFastScroller = value) }
                },
            )

            CompactSliderSettingItem(
                title = stringResource(R.string.bookshelf_update_limit),
                description = if (settings.bookshelfRefreshingLimit <= 0) {
                    stringResource(R.string.refresh_limit_unlimited)
                } else {
                    stringResource(R.string.refresh_limit_books, settings.bookshelfRefreshingLimit)
                },
                value = settings.bookshelfRefreshingLimit.coerceIn(0, 100).toFloat(),
                valueRange = 0f..100f,
                steps = 99,
                onValueChange = { value ->
                    onUpdate { it.copy(bookshelfRefreshingLimit = value.toInt()) }
                },
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
