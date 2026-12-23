package io.legado.app.ui.book.read.sheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.data.repository.ReadPreferences
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookSheet
import io.legado.app.ui.widget.components.SectionTitle
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.components.settingItem.TinyClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySwitchSettingItem

@Composable
fun MoreConfigSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    preferences: ReadPreferences,
    onIntent: (ReadBookIntent) -> Unit,
    onOpenClickRegionalConfig: () -> Unit,
    onOpenPageKeyConfig: () -> Unit,
    onOpenTextSelectMenuConfig: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onPickBookmarkBadgeImage: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onResetBookmarkBadge: () -> Unit,
) {
    AppModalBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.more_setting),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // 屏幕设置（6 项）
            SectionTitle(stringResource(R.string.screen_settings))
            TinyDropdownSettingItem(
                title = stringResource(R.string.screen_direction),
                selectedValue = preferences.screenOrientation,
                displayEntries = stringArrayResource(R.array.screen_direction_title),
                entryValues = stringArrayResource(R.array.screen_direction_value),
                onValueChange = { onIntent(ReadBookIntent.SetOrientation(it)) },
            )
            TinyDropdownSettingItem(
                title = stringResource(R.string.keep_light),
                selectedValue = preferences.keepLight,
                displayEntries = stringArrayResource(R.array.screen_time_out),
                entryValues = stringArrayResource(R.array.screen_time_out_value),
                onValueChange = { onIntent(ReadBookIntent.KeepLightChanged(it)) },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.pt_hide_status_bar),
                checked = preferences.hideStatusBar,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.HideStatusBar(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.pt_hide_navigation_bar),
                checked = preferences.hideNavigationBar,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.HideNavigationBar(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.padding_display_cutouts),
                checked = preferences.paddingDisplayCutouts,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingDisplayCutouts(it)))
                },
            )
            TinyClickableSettingItem(
                title = stringResource(R.string.eye_protection),
                onClick = { onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.EyeProtection)) },
            )

            // 翻页控制（7 项）
            SectionTitle(stringResource(R.string.page_control))
            TinyDropdownSettingItem(
                title = stringResource(R.string.double_page_horizontal),
                selectedValue = preferences.doubleHorizontalPage,
                displayEntries = stringArrayResource(R.array.double_page_title),
                entryValues = stringArrayResource(R.array.double_page_value),
                onValueChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.DoubleHorizontalPage(it)))
                },
            )
            TinyDropdownSettingItem(
                title = stringResource(R.string.progress_bar_behavior),
                selectedValue = preferences.progressBarBehavior,
                displayEntries = stringArrayResource(R.array.progress_bar_behavior_title),
                entryValues = stringArrayResource(R.array.progress_bar_behavior_value),
                onValueChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ProgressBarBehavior(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.volume_key_page),
                checked = preferences.volumeKeyPage,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.VolumeKeyPage(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.volume_key_page_on_play),
                checked = preferences.volumeKeyPageOnPlay,
                enabled = preferences.volumeKeyPage,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.VolumeKeyPageOnPlay(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.swipe_to_add_bookmark),
                checked = preferences.swipeToAddBookmark,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.SwipeToAddBookmark(it)))
                },
            )
            TinyClickableSettingItem(
                title = stringResource(R.string.click_regional_config),
                onClick = onOpenClickRegionalConfig,
            )
            TinyClickableSettingItem(
                title = stringResource(R.string.custom_page_key),
                onClick = onOpenPageKeyConfig,
            )

            // 其他（5 项）
            SectionTitle(stringResource(R.string.other))
            TinySwitchSettingItem(
                title = stringResource(R.string.auto_change_source),
                checked = preferences.autoChangeSource,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.AutoChangeSource(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.selectText),
                checked = preferences.selectText,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.SelectText(it)))
                },
            )
            TinyClickableSettingItem(
                title = stringResource(R.string.edit_select_menu),
                onClick = onOpenTextSelectMenuConfig,
            )
            TinyDropdownSettingItem(
                title = stringResource(R.string.click_image_way),
                selectedValue = preferences.clickImgWay,
                displayEntries = stringArrayResource(R.array.click_image_way_title),
                entryValues = stringArrayResource(R.array.click_image_way_value),
                onValueChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ClickImgWay(it)))
                },
            )
            TinySwitchSettingItem(
                title = stringResource(R.string.disable_return_key),
                checked = preferences.disableReturnKey,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.DisableReturnKey(it)))
                },
            )
        }
    }
}
