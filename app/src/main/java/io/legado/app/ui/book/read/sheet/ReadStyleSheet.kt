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
import androidx.compose.ui.unit.dp
import io.legado.app.data.repository.ReadPreferences
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookButtonConfigItem
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookStyleConfig
import io.legado.app.ui.book.read.ReadSheetConfigUiState
import io.legado.app.ui.widget.components.tabRow.CardTabRow

/**
 * 阅读界面底部设置面板（统一 3-Tab 极简分层架构：外观 / 排版 / 偏好）。
 *
 * - 外观：字号、日夜/护眼、8 套纸感背景快选、1 步直选翻页方式与速度；
 * - 排版：单页整合字体、间距与页边距、页眉与页脚，彻底消除多层跳页与嵌套子 Tab；
 * - 偏好：高频屏幕与交互开关直铺，低频菜单外观/按钮定制收纳于底部折叠区。
 */
@Composable
fun ReadStyleContent(
    onOpenTypographyConfig: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenPaddingConfig: () -> Unit = {},
    onOpenBgTextConfig: (Int) -> Unit,
    onOpenFontSelect: () -> Unit = {},
    onToggleDayNight: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onPickBookmarkBadgeImage: () -> Unit = {},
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
    val safePage = currentPage.coerceIn(0, 2)

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        AnimatedContent(
            targetState = safePage,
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
                        onStyleSelect = { index ->
                            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.StyleSelect(index)))
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                        onIntent = onIntent,
                        styleConfig = styleConfig,
                        preferences = preferences,
                    )

                    1 -> ReadTypographyUnifiedPage(
                        config = sheetConfig,
                        styleConfig = styleConfig,
                        onIntent = onIntent,
                        onOpenFontSelect = onOpenFontSelect,
                        onOpenAdvancedTypography = onOpenTypographyConfig,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )

                    else -> ReadPreferenceUnifiedPage(
                        preferences = preferences,
                        styleConfig = styleConfig,
                        customIcons = readMenuCustomIcons,
                        bottomBarButtons = bottomBarButtons,
                        onIntent = onIntent,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }

        val tabTitles = listOf("外观", "排版", "偏好")
        CardTabRow(
            tabTitles = tabTitles,
            selectedTabIndex = safePage,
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
