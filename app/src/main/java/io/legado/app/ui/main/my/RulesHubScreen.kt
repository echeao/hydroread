package io.legado.app.ui.main.my

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.coui.appVerticalScroll
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton

/**
 * 规则与净化聚合页：收纳低频规则配置（替换净化、TXT 目录规则、字典规则、高亮标签配置），
 * 降低「我的」主屏视觉噪音。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RulesHubScreen(
    onBackClick: () -> Unit,
    onOpenReplaceRules: () -> Unit,
    onOpenTxtTocRule: () -> Unit,
    onOpenDictRule: () -> Unit,
    onOpenHighlightTagRule: () -> Unit,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.systemBars
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = "规则与净化",
                navigationIcon = {
                    TopBarNavigationButton(onClick = onBackClick)
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appVerticalScroll(rememberScrollState())
                .padding(
                    adaptiveContentPadding(
                        top = padding.calculateTopPadding(),
                        bottom = 48.dp,
                    )
                ),
        ) {
            SplicedColumnGroup(
                title = stringResource(R.string.rule_segment),
            ) {
                ClickableSettingItem(
                    title = stringResource(R.string.replace_purify),
                    description = "正文替换与广告净化规则",
                    imageVector = AppIcons.leadingOrNull(Icons.Default.FindReplace),
                    onClick = onOpenReplaceRules,
                )
                ClickableSettingItem(
                    title = stringResource(R.string.txt_toc_rule),
                    description = "本地 TXT 章节切分正则表达式",
                    imageVector = AppIcons.leadingOrNull(Icons.AutoMirrored.Filled.Rule),
                    onClick = onOpenTxtTocRule,
                )
                ClickableSettingItem(
                    title = stringResource(R.string.dict_rule),
                    description = "阅读器划词查词与词典源",
                    imageVector = AppIcons.leadingOrNull(Icons.AutoMirrored.Filled.LibraryBooks),
                    onClick = onOpenDictRule,
                )
                ClickableSettingItem(
                    title = stringResource(R.string.highlight_tag_config),
                    description = "阅读划线批注分类标签",
                    imageVector = AppIcons.leadingOrNull(Icons.Default.Sell),
                    onClick = onOpenHighlightTagRule,
                )
            }
        }
    }
}
