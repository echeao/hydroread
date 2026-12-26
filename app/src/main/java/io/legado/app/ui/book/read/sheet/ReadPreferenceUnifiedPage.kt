package io.legado.app.ui.book.read.sheet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.data.repository.ReadPreferences
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookButtonConfigItem
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookSheet
import io.legado.app.ui.book.read.ReadBookStyleConfig
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.widget.components.SectionTitle
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.settingItem.TinyClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySettingItem
import io.legado.app.ui.widget.components.settingItem.TinySwitchSettingItem

/**
 * 阅读设置 ·「偏好」统一页面（Tab 2）。
 *
 * 将日常高频的屏幕显示与翻页交互直铺呈现，同时把低频的菜单样式、亮度条位置、
 * 底栏/顶栏按钮定制与点击区域划分收纳进底部默认折叠的「界面与高级定制」分区，
 * 既大幅降低首屏信息密度，又保留完整极客定制能力。
 */
@Composable
internal fun ReadPreferenceUnifiedPage(
    preferences: ReadPreferences,
    @Suppress("UNUSED_PARAMETER") styleConfig: ReadBookStyleConfig,
    customIcons: Map<String, String>,
    bottomBarButtons: List<ReadBookButtonConfigItem>,
    onIntent: (ReadBookIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var advancedExpanded by remember { mutableStateOf(false) }
    var showIconSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 高频区 1：屏幕显示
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

        // 高频区 2：阅读交互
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
                onClick = { onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.TextSelectMenuConfig)) },
            )
        }

        // 低频收纳区：界面与高级定制（默认折叠，按需展开）
        Spacer(Modifier.height(8.dp))
        TinySettingItem(
            title = "界面与高级定制",
            description = "菜单样式、亮度条、底栏/顶栏按钮、点击区域",
            imageVector = Icons.Default.Tune,
            onClick = { advancedExpanded = !advancedExpanded },
            trailingContent = {
                AppIcon(
                    imageVector = if (advancedExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = LegadoTheme.colorScheme.onSurfaceVariant,
                )
            },
        )

        AnimatedVisibility(visible = advancedExpanded) {
            Column(modifier = Modifier.fillMaxWidth()) {
                TinyClickableSettingItem(
                    title = stringResource(R.string.click_regional_config),
                    onClick = { onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.ClickActionConfig)) },
                )
                TinyDropdownSettingItem(
                    title = stringResource(R.string.tool_bar_style),
                    selectedValue = if (preferences.readBarStyle == 1) "1" else "0",
                    displayEntries = arrayOf(
                        stringResource(R.string.flow_sys),
                        stringResource(R.string.follow_read_background),
                    ),
                    entryValues = arrayOf("0", "1"),
                    onValueChange = {
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ReadBarStyle(it.toInt())))
                    },
                )
                TinyDropdownSettingItem(
                    title = stringResource(R.string.show_brightness_view),
                    selectedValue = preferences.showBrightnessView,
                    displayEntries = stringArrayResource(R.array.brightness_bar_mode_title),
                    entryValues = stringArrayResource(R.array.brightness_bar_mode_value),
                    onValueChange = {
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ShowBrightnessView(it)))
                    },
                )
                if (preferences.showBrightnessView == "2") {
                    TinyDropdownSettingItem(
                        title = stringResource(R.string.brightness_bar_position),
                        selectedValue = preferences.brightnessVwPos,
                        displayEntries = stringArrayResource(R.array.brightness_bar_position_title),
                        entryValues = stringArrayResource(R.array.brightness_bar_position_value),
                        onValueChange = {
                            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.BrightnessVwPos(it)))
                        },
                    )
                }
                TinySwitchSettingItem(
                    title = stringResource(R.string.read_menu_floating_bottom_bar),
                    checked = preferences.readMenuFloatingBottomBar,
                    onCheckedChange = {
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.FloatingBottomBar(it)))
                    },
                )
                TinyDropdownSettingItem(
                    title = stringResource(R.string.read_slider_mode),
                    selectedValue = preferences.readSliderMode,
                    displayEntries = stringArrayResource(R.array.read_slider_mode),
                    entryValues = stringArrayResource(R.array.read_slider_mode_value),
                    onValueChange = {
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ReadSliderMode(it)))
                    },
                )
                TinySwitchSettingItem(
                    title = stringResource(R.string.read_menu_show_icon_text),
                    checked = preferences.readMenuIconShowText,
                    onCheckedChange = {
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.MenuIconShowText(it)))
                    },
                )
                TinyClickableSettingItem(
                    title = stringResource(R.string.config_btn),
                    description = if (customIcons.isEmpty()) {
                        stringResource(R.string.read_menu_custom_icons_none)
                    } else {
                        stringResource(R.string.read_menu_custom_icons_count, customIcons.size)
                    },
                    onClick = { showIconSheet = true },
                )
                TinyDropdownSettingItem(
                    title = stringResource(R.string.title_bar_mode),
                    selectedValue = preferences.titleBarMode,
                    displayEntries = stringArrayResource(R.array.title_bar_mode),
                    entryValues = stringArrayResource(R.array.title_bar_mode_value),
                    onValueChange = {
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TitleBarMode(it)))
                    },
                )
                TinyClickableSettingItem(
                    title = stringResource(R.string.title_bar_action_buttons),
                    onClick = {
                        onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.TitleBarActionConfig))
                    },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    BottomBarIconSheet(
        show = showIconSheet,
        items = bottomBarButtons,
        customIcons = customIcons,
        onDismissRequest = { showIconSheet = false },
        onIntent = onIntent,
    )
}
