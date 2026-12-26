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
    @Suppress("UNUSED_PARAMETER") onOpenPageKeyConfig: () -> Unit,
    onOpenTextSelectMenuConfig: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onPickBookmarkBadgeImage: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onResetBookmarkBadge: () -> Unit,
) {
    AppModalBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.more_setting),
    ) {
        MoreConfigContent(
            preferences = preferences,
            onIntent = onIntent,
            onOpenClickRegionalConfig = onOpenClickRegionalConfig,
            onOpenPageKeyConfig = onOpenPageKeyConfig,
            onOpenTextSelectMenuConfig = onOpenTextSelectMenuConfig,
            onPickBookmarkBadgeImage = onPickBookmarkBadgeImage,
            onResetBookmarkBadge = onResetBookmarkBadge,
            modifier = Modifier.padding(bottom = 16.dp),
        )
    }
}

/**
 * 阅读「更多设置」可复用内容区。
 * 同时用于独立抽屉 [MoreConfigSheet] 与阅读样式面板 [ReadStyleContent] 的「更多」同容器 Tab，
 * 避免在底部浮岛之上再叠弹一层全宽系统 BottomSheet。
 */
@Composable
fun MoreConfigContent(
    preferences: ReadPreferences,
    onIntent: (ReadBookIntent) -> Unit,
    onOpenClickRegionalConfig: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenPageKeyConfig: () -> Unit,
    onOpenTextSelectMenuConfig: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onPickBookmarkBadgeImage: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onResetBookmarkBadge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
            // 屏幕设置（5 项）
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
            TinyClickableSettingItem(
                title = stringResource(R.string.eye_protection),
                onClick = { onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.EyeProtection)) },
            )

            // 翻页与交互（3 项）
            SectionTitle(stringResource(R.string.page_control))
            TinySwitchSettingItem(
                title = stringResource(R.string.volume_key_page),
                checked = preferences.volumeKeyPage,
                onCheckedChange = {
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.VolumeKeyPage(it)))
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

            // 其他（3 项，编辑选词菜单随允许选择文本展开）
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
            if (preferences.selectText) {
                TinyClickableSettingItem(
                    title = stringResource(R.string.edit_select_menu),
                    onClick = onOpenTextSelectMenuConfig,
                )
            }
    }
}
