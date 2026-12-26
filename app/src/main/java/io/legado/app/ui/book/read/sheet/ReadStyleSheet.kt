package io.legado.app.ui.book.read.sheet

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.data.repository.ReadPreferences
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookButtonConfigItem
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookSheet
import io.legado.app.ui.book.read.ReadBookStyleConfig
import io.legado.app.ui.book.read.ReadSheetConfigUiState
import io.legado.app.ui.widget.components.tabRow.CardTabRow

/**
 * 阅读界面底部设置面板（统一 4-Tab 同容器原地切换）。
 *
 * 底部 4 个标签（全局 / 菜单 / 信息 / 更多）全部挂载在同一个底部浮岛容器内，
 * 使用 [AnimatedContent] 原地平滑切换并常驻底部标签栏，消除此前“切页 / 居中飞出 / 叠弹抽屉”
 * 三种割裂载体与嵌套横滑手势冲突。
 */
@Composable
fun ReadStyleContent(
    onOpenTypographyConfig: () -> Unit,
    onOpenPaddingConfig: () -> Unit,
    onOpenBgTextConfig: (Int) -> Unit,
    onToggleDayNight: () -> Unit,
    onPickBookmarkBadgeImage: () -> Unit = {},
    onPageChanged: (Int) -> Unit = {},
    readMenuCustomIcons: Map<String, String> = emptyMap(),
    bottomBarButtons: List<ReadBookButtonConfigItem> = emptyList(),
    preferences: ReadPreferences,
    eyeProtectionEnabled: Boolean,
    sheetConfig: ReadSheetConfigUiState = ReadSheetConfigUiState(),
    modifier: Modifier = Modifier,
    onIntent: (ReadBookIntent) -> Unit,
    styleConfig: ReadBookStyleConfig = ReadBookStyleConfig(),
) {
    var currentPage by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        AnimatedContent(
            targetState = currentPage,
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = 180))
                    .togetherWith(fadeOut(animationSpec = tween(durationMillis = 120)))
                    .using(SizeTransform(clip = true))
            },
            label = "ReadStyleTabContent",
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth(),
        ) { page ->
            Box(modifier = Modifier.fillMaxWidth()) {
                when (page) {
                    0 -> GlobalThemePage(
                        onToggleDayNight = onToggleDayNight,
                        eyeProtectionEnabled = eyeProtectionEnabled,
                        onOpenBgTextConfig = onOpenBgTextConfig,
                        onOpenTypographyConfig = onOpenTypographyConfig,
                        onOpenPaddingConfig = onOpenPaddingConfig,
                        onShareLayoutChange = { shareLayout ->
                            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ShareLayout(shareLayout)))
                        },
                        onStyleSelect = { index ->
                            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.StyleSelect(index)))
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                        onIntent = onIntent,
                        styleConfig = styleConfig,
                        preferences = preferences,
                    )

                    1 -> SystemMenuPage(
                        preferences = preferences,
                        styleConfig = styleConfig,
                        customIcons = readMenuCustomIcons,
                        bottomBarButtons = bottomBarButtons,
                        onIntent = onIntent,
                    )

                    2 -> TypographyPage(
                        config = sheetConfig,
                        onIntent = onIntent,
                        onOpenFontSelect = {},
                        onOpenTitleFontSelect = {},
                        onOpenShadowSet = {},
                        onOpenUnderlineConfig = {},
                        onOpenHighlightRule = {},
                        section = TypographySection.Information,
                        onOpenPaddingConfig = onOpenPaddingConfig,
                    )

                    else -> MoreConfigContent(
                        preferences = preferences,
                        onIntent = onIntent,
                        onOpenClickRegionalConfig = {
                            onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.ClickActionConfig))
                        },
                        onOpenPageKeyConfig = {
                            onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.PageKeyConfig))
                        },
                        onOpenTextSelectMenuConfig = {
                            onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.TextSelectMenuConfig))
                        },
                        onPickBookmarkBadgeImage = onPickBookmarkBadgeImage,
                        onResetBookmarkBadge = {
                            onIntent(ReadBookIntent.ClearBookmarkBadgeImage)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }

        val tabTitles = listOf(
            stringResource(R.string.read_config_global_theme),
            stringResource(R.string.read_config_menu_system),
            stringResource(R.string.information),
            stringResource(R.string.more_setting),
        )
        CardTabRow(
            tabTitles = tabTitles,
            selectedTabIndex = currentPage,
            onTabSelected = { index ->
                if (currentPage != index) {
                    currentPage = index
                    onPageChanged(index)
                }
            },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        )
    }
}
