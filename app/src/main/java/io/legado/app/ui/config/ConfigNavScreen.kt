package io.legado.app.ui.config

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import io.legado.app.R
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarActionButton
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton

/**
 * 氢阅读设置首页（HyperOS 4 家族分组布局）。
 *
 * 按「显示与阅读 / 数据与同步 / 高级与隐私」三组归类并统一配备线性图标与 56dp 缩进分割线。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigNavScreen(
    onBackClick: () -> Unit,
    onNavigateToOther: () -> Unit,
    onNavigateToRead: () -> Unit,
    onNavigateToReadAloud: () -> Unit,
    onNavigateToCover: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToDownloadCache: () -> Unit,
    onNavigateToTranslation: () -> Unit,
    onNavigateToLab: () -> Unit,
    onNavigateToPrivate: () -> Unit,
    onNavigateToBubble: () -> Unit,
    onSearchSettings: () -> Unit,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()

    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.setting),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    TopBarNavigationButton(onClick = onBackClick)
                },
                actions = {
                    TopBarActionButton(
                        onClick = dropUnlessResumed(block = onSearchSettings),
                        imageVector = AppIcons.Search,
                        contentDescription = stringResource(R.string.settings_search_title),
                    )
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = adaptiveContentPadding(
                top = paddingValues.calculateTopPadding(),
                bottom = 120.dp
            )
        ) {
            // 第一组：显示与阅读体验
            item(key = "group_display_read") {
                SplicedColumnGroup(title = "显示与阅读") {
                    ClickableSettingItem(
                        title = stringResource(R.string.theme_setting),
                        imageVector = Icons.Outlined.Palette,
                        onClick = onNavigateToTheme,
                    )
                    ClickableSettingItem(
                        title = stringResource(R.string.read_config),
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        onClick = onNavigateToRead,
                    )
                    ClickableSettingItem(
                        title = stringResource(R.string.aloud_config),
                        description = stringResource(R.string.multi_role_rule_summary),
                        imageVector = Icons.Outlined.RecordVoiceOver,
                        onClick = onNavigateToReadAloud,
                    )
                    ClickableSettingItem(
                        title = stringResource(R.string.cover_config),
                        imageVector = Icons.Outlined.Image,
                        onClick = onNavigateToCover,
                    )
                }
            }

            // 第二组：数据、缓存与云同步
            item(key = "group_data_sync") {
                SplicedColumnGroup(title = "数据与同步") {
                    ClickableSettingItem(
                        title = stringResource(R.string.download_cache_config),
                        imageVector = Icons.Outlined.Download,
                        onClick = onNavigateToDownloadCache,
                    )
                    ClickableSettingItem(
                        title = stringResource(R.string.backup_restore),
                        imageVector = Icons.Outlined.CloudSync,
                        onClick = onNavigateToBackup,
                    )
                }
            }

            // 第三组：AI、隐私与高级选项
            item(key = "group_advanced_privacy") {
                SplicedColumnGroup(title = "高级与隐私") {
                    ClickableSettingItem(
                        title = stringResource(R.string.ai_config),
                        imageVector = Icons.Outlined.AutoAwesome,
                        onClick = onNavigateToAi,
                    )
                    ClickableSettingItem(
                        title = stringResource(R.string.privacy),
                        imageVector = Icons.Outlined.Security,
                        onClick = onNavigateToPrivate,
                    )
                    ClickableSettingItem(
                        title = stringResource(R.string.other_setting),
                        imageVector = Icons.Outlined.Tune,
                        onClick = onNavigateToOther,
                    )
                }
            }
        }
    }
}
