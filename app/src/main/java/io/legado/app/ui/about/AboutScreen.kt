package io.legado.app.ui.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.legado.app.R
import io.legado.app.constant.AppConst.appInfo
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.tabularNums
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.alert.AppAlertDialog
import io.legado.app.ui.widget.components.card.TextCard
import io.legado.app.ui.widget.components.log.CrashLogSheet
import io.legado.app.ui.widget.components.modalBottomSheet.MarkdownSheet
import io.legado.app.ui.widget.components.progressIndicator.AppCircularProgressIndicator
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.text.AppText
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutScreen(
    state: AboutUiState,
    onIntent: (AboutIntent) -> Unit,
    onOpenLicenses: () -> Unit,
    onBack: () -> Unit = {},
    versionName: String = appInfo.versionName,
) {
    MaterialAboutScreen(
        state = state,
        onIntent = onIntent,
        onOpenLicenses = onOpenLicenses,
        onBack = onBack,
        versionName = versionName,
    )

    AboutOverlays(
        state = state,
        onIntent = onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialAboutScreen(
    state: AboutUiState,
    onIntent: (AboutIntent) -> Unit,
    onOpenLicenses: () -> Unit,
    onBack: () -> Unit,
    versionName: String,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
    val privacyPolicyTitle = stringResource(R.string.about_privacy_policy_title)
    val licenseTitle = stringResource(R.string.about_license_title)
    val disclaimerTitle = stringResource(R.string.about_disclaimer_title)

    AppScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            GlassMediumFlexibleTopAppBar(
                title = stringResource(R.string.about),
                navigationIcon = {
                    TopBarNavigationButton(onClick = onBack)
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(120.dp)
                    .width(160.dp)
                    .align(Alignment.CenterHorizontally)
            )
            AppText(
                text = stringResource(R.string.app_name),
                style = LegadoTheme.typography.bodyLarge,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )
            TextCard(
                text = versionName,
                textStyle = LegadoTheme.typography.labelMedium.tabularNums(),
                cornerRadius = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .padding(vertical = 4.dp)
            )
            AppText(
                text = stringResource(R.string.about_description),
                style = LegadoTheme.typography.bodyLarge,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp)
            )
            // 顶部快捷按钮：去重同链接网页图标，仅保留 GitHub 仓库与检查更新
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                FilledTonalIconButton(onClick = { onIntent(AboutIntent.OpenUrl("https://github.com/echeao/hydroread")) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_github),
                        contentDescription = stringResource(R.string.about_open_github)
                    )
                }
                FilledTonalIconButton(onClick = { onIntent(AboutIntent.CheckUpdate) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_import),
                        contentDescription = stringResource(R.string.check_update)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 统一使用带线性图标与右侧箭头的 ClickableSettingItem，并移除普通用户易误触的「创建堆转储」
            SplicedColumnGroup(
                modifier = Modifier.padding(horizontal = 16.dp),
                title = ""
            ) {
                ClickableSettingItem(
                    title = stringResource(R.string.contributors),
                    imageVector = Icons.Outlined.Groups,
                    onClick = { onIntent(AboutIntent.OpenUrl("https://github.com/echeao/hydroread")) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.privacy_policy),
                    imageVector = Icons.Outlined.Shield,
                    onClick = {
                        onIntent(
                            AboutIntent.ShowMdFile(
                                privacyPolicyTitle,
                                "privacyPolicy.md"
                            )
                        )
                    }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.license),
                    imageVector = Icons.Outlined.Gavel,
                    onClick = { onIntent(AboutIntent.ShowMdFile(licenseTitle, "LICENSE.md")) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.about_third_party_licenses),
                    imageVector = Icons.AutoMirrored.Outlined.LibraryBooks,
                    onClick = onOpenLicenses,
                )
                ClickableSettingItem(
                    title = stringResource(R.string.disclaimer),
                    imageVector = Icons.Outlined.Description,
                    onClick = { onIntent(AboutIntent.ShowMdFile(disclaimerTitle, "disclaimer.md")) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.crash_log),
                    imageVector = Icons.Outlined.BugReport,
                    onClick = { onIntent(AboutIntent.ShowCrashLogs) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.save_log),
                    imageVector = Icons.Outlined.SaveAlt,
                    onClick = { onIntent(AboutIntent.SaveLog) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AboutOverlays(
    state: AboutUiState,
    onIntent: (AboutIntent) -> Unit,
) {
    val currentSheet = state.sheet
    var renderedSheet by remember { mutableStateOf<AboutSheet>(AboutSheet.None) }
    LaunchedEffect(currentSheet) {
        if (currentSheet is AboutSheet.None) {
            delay(300)
            renderedSheet = AboutSheet.None
        } else {
            renderedSheet = currentSheet
        }
    }

    when (val sheet = renderedSheet) {
        is AboutSheet.None -> Unit
        is AboutSheet.Markdown -> MarkdownSheet(
            show = currentSheet is AboutSheet.Markdown,
            title = sheet.title,
            content = sheet.content,
            onDismissRequest = { onIntent(AboutIntent.DismissSheet) },
        )

        is AboutSheet.CrashLogs -> CrashLogSheet(
            show = currentSheet is AboutSheet.CrashLogs,
            logFiles = state.crashLogFiles,
            onDismissRequest = { onIntent(AboutIntent.DismissSheet) },
            onReadFile = { onIntent(AboutIntent.ReadCrashFile(it)) },
            onClear = { onIntent(AboutIntent.ClearCrashLogs) },
        )

        is AboutSheet.Update -> UpdateSheet(
            show = currentSheet is AboutSheet.Update,
            updateInfo = sheet.updateInfo,
            updateToVariant = state.updateToVariant,
            mode = sheet.mode,
            onDismissRequest = { onIntent(AboutIntent.DismissSheet) },
            onStartDownload = { onIntent(AboutIntent.StartDownload) },
        )
    }

    AppAlertDialog(
        show = state.dialog is AboutDialog.CheckingUpdate,
        onDismissRequest = {},
        content = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AppCircularProgressIndicator()
            }
        }
    )
}
