package io.legado.app.ui.book.readaloud.cast

import io.legado.app.ui.config.settings.search.SearchableSetting
import io.legado.app.ui.config.settings.search.SearchableSettingsList
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton

/**
 * 朗读设置 hub（设置 → 朗读设置）。
 *
 * 精简保留语音引擎与音色、朗读悬浮胶囊外观两个核心入口；其余多角色与配乐回调保留签名以兼容导航调用方。
 */
@Composable
fun MultiRoleRuleRouteScreen(
    onBackClick: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToVoicePool: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToRecognition: () -> Unit,
    onNavigateToEngines: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToBgmPool: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToVoiceEffect: () -> Unit,
    onNavigateToCapsuleStyle: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToRegexCast: () -> Unit,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        // Miuix 引擎分支不套 contentColor，隐式 LocalContentColor 会落到 Unspecified → 深色下文字发黑
        contentColor = LegadoTheme.colorScheme.onSurface,
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.aloud_config),
                scrollBehavior = scrollBehavior,
                navigationIcon = { TopBarNavigationButton(onClick = onBackClick) },
            )
        },
    ) { paddingValues ->
        SearchableSettingsList(
            modifier = Modifier.fillMaxSize(),
            contentPadding = adaptiveContentPadding(
                top = paddingValues.calculateTopPadding(),
                bottom = 120.dp,
            ),
        ) {
            item("aloud-general") {
                SplicedColumnGroup {
                    SearchableSetting("aloud.read_aloud_engines_and_voices") {
                        ClickableSettingItem(
                            title = stringResource(R.string.read_aloud_engines_and_voices),
                            description = stringResource(R.string.cast_tts_engines_summary),
                            onClick = onNavigateToEngines,
                        )
                    }
                    SearchableSetting("aloud.capsule_style_title") {
                        ClickableSettingItem(
                            title = stringResource(R.string.capsule_style_title),
                            description = stringResource(R.string.capsule_style_hub_summary),
                            onClick = onNavigateToCapsuleStyle,
                        )
                    }
                }
            }
        }
    }
}
