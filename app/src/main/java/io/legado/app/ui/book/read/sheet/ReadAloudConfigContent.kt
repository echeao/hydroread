package io.legado.app.ui.book.read.sheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.constant.ReadAloudBgMode
import io.legado.app.feature.readaloud.overlay.ReadAloudOverlayPermissionRoute
import io.legado.app.ui.book.read.ReadAloudSubPage
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookUiState
import io.legado.app.ui.book.readaloud.player.ReadAloudPlayerIntent
import io.legado.app.ui.book.readaloud.player.ReadAloudPlayerUiState
import io.legado.app.ui.widget.components.SectionTitle
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.components.settingItem.SliderSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySwitchSettingItem

@Composable
fun ReadAloudConfigContent(
    state: ReadBookUiState,
    playerState: ReadAloudPlayerUiState,
    onIntent: (ReadBookIntent) -> Unit,
    onPlayerIntent: (ReadAloudPlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
    /**
     * true 表示内容被整页宿主承载，数值项就地铺开成滑块；
     * false（默认）表示宿主是卡片弹层，数值项继续打开选择器弹层。
     */
    asPage: Boolean = false,
    /** 保留签名以兼容阅读器与听书播放页宿主；精简后不再分 Tab。 */
    @Suppress("UNUSED_PARAMETER") selectedTab: Int = 0,
    @Suppress("UNUSED_PARAMETER") onTabSelected: (Int) -> Unit = {},
    /** 保留签名以兼容宿主；配乐场景入口已从设置面板精简移除。 */
    @Suppress("UNUSED_PARAMETER") bgmSceneActionsEnabled: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 16.dp),
    ) {
        SectionTitle(stringResource(R.string.read_aloud_settings_general_tab))
        TinyDropdownSettingItem(
            title = stringResource(R.string.default_read_aloud_interface),
            selectedValue = state.defaultReadAloudInterface,
            displayEntries = arrayOf(
                stringResource(R.string.read_aloud_interface_classic),
                stringResource(R.string.read_aloud_interface_player),
            ),
            entryValues = arrayOf("classic", "player"),
            description = stringResource(R.string.default_read_aloud_interface_summary),
            onValueChange = { onIntent(ReadBookIntent.SetDefaultReadAloudInterface(it)) },
        )
        TinyDropdownSettingItem(
            title = stringResource(R.string.read_aloud_player_background),
            selectedValue = playerState.bgMode.toString(),
            displayEntries = arrayOf(
                stringResource(R.string.read_aloud_bg_solid),
                stringResource(R.string.read_aloud_bg_blur),
                stringResource(R.string.read_aloud_bg_flowing_light),
                stringResource(R.string.read_aloud_bg_transparent),
            ),
            entryValues = arrayOf(
                ReadAloudBgMode.Solid.toString(),
                ReadAloudBgMode.Blur.toString(),
                ReadAloudBgMode.FlowingLight.toString(),
                ReadAloudBgMode.Transparent.toString(),
            ),
            onValueChange = { onPlayerIntent(ReadAloudPlayerIntent.SetBgMode(it.toInt())) },
        )
        // 与阅读器的「标题位置=隐藏」互不影响：那边管正文渲染，这边管朗读队列
        TinySwitchSettingItem(
            title = stringResource(R.string.read_aloud_chapter_title),
            description = stringResource(R.string.read_aloud_chapter_title_summary),
            checked = state.readChapterTitle,
            onCheckedChange = {
                onIntent(ReadBookIntent.SetReadChapterTitle(it))
            },
        )
        TinySwitchSettingItem(
            title = stringResource(R.string.read_aloud_keep_on_exit),
            description = stringResource(R.string.read_aloud_keep_on_exit_summary),
            checked = state.readAloudKeepOnExit,
            onCheckedChange = {
                onIntent(ReadBookIntent.SetReadAloudKeepOnExit(it))
            },
        )
        TinySwitchSettingItem(
            title = stringResource(R.string.show_read_aloud_capsule),
            description = stringResource(R.string.show_read_aloud_capsule_summary),
            checked = state.showReadAloudCapsule,
            onCheckedChange = {
                onIntent(ReadBookIntent.SetShowReadAloudCapsule(it))
            },
        )
        if (state.showReadAloudCapsule) {
            ReadAloudOverlayPermissionRoute()
            // 胶囊的圆角/背景/头像形状：只在胶囊开着时才有意义，跟着上面的开关一起出现
            TinyClickableSettingItem(
                title = stringResource(R.string.capsule_style_title),
                description = stringResource(R.string.capsule_style_hub_summary),
                onClick = {
                    onIntent(
                        ReadBookIntent.OpenReadAloudSubPage(ReadAloudSubPage.CapsuleStyle)
                    )
                },
            )
        }

        SectionTitle(stringResource(R.string.read_aloud_section_engine))
        TinyClickableSettingItem(
            title = stringResource(R.string.read_aloud_engines_and_voices),
            description = stringResource(R.string.read_aloud_engines_and_voices_summary),
            onClick = { onIntent(ReadBookIntent.OpenTtsEnginesAndVoices) },
        )
        TinyClickableSettingItem(
            title = stringResource(R.string.sys_tts_config),
            onClick = { onIntent(ReadBookIntent.OpenSystemTtsSettings) },
        )
        if (asPage) {
            // 整页宿主自己就是一层，数值项直接铺开成滑块：
            // 再叠一层选择器 sheet 会重新引入「sheet 套 sheet」的层级问题。
            ReadAloudNumberSliderItem(
                title = stringResource(R.string.read_aloud_preload),
                description = stringResource(
                    R.string.read_aloud_preload_summary, state.preDownloadNum,
                ),
                value = state.preDownloadNum,
                defaultValue = 10,
                valueRange = 0f..100f,
                onValueChange = { onIntent(ReadBookIntent.ApplyPreDownloadNum(it)) },
            )
            ReadAloudNumberSliderItem(
                title = stringResource(R.string.tts_paragraph_interval),
                description = stringResource(
                    R.string.tts_paragraph_interval_summary,
                    state.readAloudParagraphInterval,
                ),
                value = state.readAloudParagraphInterval,
                defaultValue = 0,
                valueRange = 0f..5000f,
                onValueChange = { onIntent(ReadBookIntent.ApplyParagraphInterval(it)) },
            )
        } else {
            TinyClickableSettingItem(
                title = stringResource(R.string.read_aloud_preload),
                onClick = { onIntent(ReadBookIntent.OpenPreDownloadNumPicker) },
            )
            TinyClickableSettingItem(
                title = stringResource(R.string.tts_paragraph_interval),
                onClick = { onIntent(ReadBookIntent.OpenParagraphIntervalPicker) },
            )
        }
        TinyClickableSettingItem(
            title = stringResource(R.string.clear_cache),
            onClick = { onIntent(ReadBookIntent.ClearTtsCache) },
        )
    }
}

/**
 * 整页宿主用的数值项：直接铺开滑块，不再叠一层选择器弹层。
 */
@Composable
private fun ReadAloudNumberSliderItem(
    title: String,
    description: String,
    value: Int,
    defaultValue: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
) {
    SliderSettingItem(
        title = title,
        description = description,
        value = value.toFloat(),
        defaultValue = defaultValue.toFloat(),
        valueRange = valueRange,
        onValueChange = { onValueChange(it.toInt()) },
    )
}

@Composable
fun ReadAloudNumberConfigSheet(
    show: Boolean,
    title: String,
    description: String,
    value: Int,
    defaultValue: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    AppModalBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        title = title,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            SliderSettingItem(
                title = title,
                description = description,
                value = value.toFloat(),
                defaultValue = defaultValue.toFloat(),
                valueRange = valueRange,
                onValueChange = { onValueChange(it.toInt()) },
            )
        }
    }
}
