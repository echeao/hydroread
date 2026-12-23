package io.legado.app.ui.book.read.sheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import io.legado.app.ui.widget.components.SectionTitle
import io.legado.app.ui.widget.components.settingItem.TinyClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySwitchSettingItem

@Composable
internal fun SystemMenuPage(
    preferences: ReadPreferences,
    @Suppress("UNUSED_PARAMETER") styleConfig: ReadBookStyleConfig,
    customIcons: Map<String, String>,
    bottomBarButtons: List<ReadBookButtonConfigItem>,
    modifier: Modifier = Modifier,
    onIntent: (ReadBookIntent) -> Unit,
) {
    var showIconSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        SectionTitle("菜单样式")

        TinyDropdownSettingItem(
            title = stringResource(R.string.tool_bar_style),
            // 兼容历史保存过 "2"（自定义色）的旧配置，统一收敛为跟随系统或跟随阅读背景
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

        SectionTitle(stringResource(R.string.read_menu_bottom_bar_layout))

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

        SectionTitle(stringResource(R.string.title_bar_layout))

        TinyDropdownSettingItem(
            title = stringResource(R.string.title_bar_mode),
            selectedValue = preferences.titleBarMode,
            displayEntries = stringArrayResource(R.array.title_bar_mode),
            entryValues = stringArrayResource(R.array.title_bar_mode_value),
            onValueChange = { value ->
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TitleBarMode(value)))
            },
        )
        TinyClickableSettingItem(
            title = stringResource(R.string.title_bar_action_buttons),
            onClick = {
                onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.TitleBarActionConfig))
            },
        )
    }

    BottomBarIconSheet(
        show = showIconSheet,
        items = bottomBarButtons,
        customIcons = customIcons,
        onDismissRequest = { showIconSheet = false },
        onIntent = onIntent,
    )
}
