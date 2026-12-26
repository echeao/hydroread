package io.legado.app.ui.main.my

import android.Manifest
import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Source
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Web
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.legado.app.BuildConfig
import io.legado.app.R
import io.legado.app.help.LauncherIconHelp
import io.legado.app.ui.config.themeConfig.LauncherIconPickerSheet
import io.legado.app.ui.config.themeConfig.LauncherIcons
import io.legado.app.ui.config.themeConfig.ThemeConfigEffect
import io.legado.app.ui.config.themeConfig.ThemeConfigIntent
import io.legado.app.ui.config.themeConfig.ThemeConfigViewModel
import io.legado.app.ui.file.FileManageActivity
import io.legado.app.ui.main.LocalMainPageIndex
import io.legado.app.ui.main.LocalMainPagerTopBarHost
import io.legado.app.ui.main.MainPagerPageChromeEffect
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.HyperThemePalette
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalBottomOverlayPadding
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.ThemeResolver
import io.legado.app.ui.theme.adaptiveContentPadding
import io.legado.app.ui.theme.hyperPressScale
import io.legado.app.ui.theme.tabularNums
import io.legado.app.ui.widget.components.AppScaffold
import io.legado.app.ui.widget.components.SplicedColumnGroup
import io.legado.app.ui.widget.components.button.series.SmallPlainButton
import io.legado.app.ui.widget.components.appVerticalScroll
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.settingItem.ClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.SwitchSettingItem
import io.legado.app.ui.widget.components.text.AppText
import io.legado.app.ui.widget.components.topbar.GlassMediumFlexibleTopAppBar
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.TopBarNavigationButton
import io.legado.app.help.config.ThemeConfigStore
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@SuppressLint("InlinedApi")
@Composable
fun MyRouteScreen(
    viewModel: MyViewModel = koinViewModel(),
    themeViewModel: ThemeConfigViewModel = koinViewModel(),
    onOpenSettings: () -> Unit,
    onNavigate: (PrefClickEvent) -> Unit,
    onBackClick: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeState by themeViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onIntent(MyIntent.StartWebService)
        } else {
            Toast.makeText(
                context,
                R.string.web_service_local_network_permission_denied,
                Toast.LENGTH_LONG
            ).show()
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                MyEffect.RequestLocalNetworkPermission -> localNetworkPermissionLauncher.launch(
                    Manifest.permission.ACCESS_LOCAL_NETWORK
                )
            }
        }
    }
    LaunchedEffect(themeViewModel) {
        themeViewModel.effects.collectLatest { effect ->
            when (effect) {
                ThemeConfigEffect.ApplyDayNight -> ThemeConfigStore.applyDayNightLive()
                is ThemeConfigEffect.ChangeLauncherIcon -> LauncherIconHelp.changeIcon(effect.value)
                else -> Unit
            }
        }
    }
    MyScreen(
        state = uiState,
        selectedPaletteId = themeState.theme.appTheme,
        selectedThemeMode = themeState.appShell.themeMode,
        selectedLauncherIcon = themeState.appShell.launcherIcon,
        onSelectPalette = { palette ->
            themeViewModel.onIntent(ThemeConfigIntent.SelectTheme(palette.id))
        },
        onSelectThemeMode = { mode ->
            themeViewModel.onIntent(ThemeConfigIntent.SetThemeMode(mode))
        },
        onSelectLauncherIcon = { iconValue ->
            themeViewModel.onIntent(ThemeConfigIntent.SelectLauncherIcon(iconValue))
        },
        onIntent = viewModel::onIntent,
        onOpenSettings = onOpenSettings,
        onNavigate = onNavigate,
        onBackClick = onBackClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MyScreen(
    state: MyUiState,
    selectedPaletteId: String = HyperThemePalette.WARM_PAPER.id,
    selectedThemeMode: String = "0",
    selectedLauncherIcon: String = "ic_launcher",
    onSelectPalette: (HyperThemePalette) -> Unit = {},
    onSelectThemeMode: (String) -> Unit = {},
    onSelectLauncherIcon: (String) -> Unit = {},
    onIntent: (MyIntent) -> Unit,
    onOpenSettings: () -> Unit,
    onNavigate: (PrefClickEvent) -> Unit,
    onBackClick: (() -> Unit)? = null,
) {
    val scrollBehavior = GlassTopAppBarDefaults.defaultScrollBehavior()
    val pagerTopBarHost = LocalMainPagerTopBarHost.current
    val mainPageIndex = LocalMainPageIndex.current
    val hyperColors = LocalHyperColors.current
    if (pagerTopBarHost != null) {
        MainPagerPageChromeEffect(
            host = pagerTopBarHost,
            pageIndex = mainPageIndex,
            subtitle = null,
            actions = {},
        )
    }
    AppScaffold(
        modifier = if (pagerTopBarHost != null) {
            Modifier
        } else {
            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        },
        contentWindowInsets = if (pagerTopBarHost != null) {
            WindowInsets(0)
        } else {
            WindowInsets.systemBars
                .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
        },
        topBar = {
            if (pagerTopBarHost == null) {
                GlassMediumFlexibleTopAppBar(
                    title = stringResource(R.string.my),
                    // 仅当存在返回回调时传入 navigationIcon，一级 Tab 传入 null 以触发单行 48dp 中轴对齐大标题栏
                    navigationIcon = onBackClick?.let { back ->
                        { TopBarNavigationButton(onClick = back) }
                    },
                    actions = {},
                    scrollBehavior = scrollBehavior
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appVerticalScroll(rememberScrollState())
                .padding(
                    adaptiveContentPadding(
                        top = padding.calculateTopPadding(),
                        bottom = 112.dp.coerceAtLeast(LocalBottomOverlayPadding.current)
                    )
                )
        ) {
            // 外观折叠卡：默认单行摘要，点击原地展开 8 色盘 4x2 网格 + 三段深浅模式切换器 + 桌面图标入口
            AppearanceCollapsibleCard(
                selectedPaletteId = selectedPaletteId,
                selectedThemeMode = selectedThemeMode,
                selectedLauncherIcon = selectedLauncherIcon,
                onSelectPalette = onSelectPalette,
                onSelectThemeMode = onSelectThemeMode,
                onSelectLauncherIcon = onSelectLauncherIcon,
            )

            // 传输与云同步组：云备份与同步（WebDAV / 本地） + 局域网 Web 传书（原地展开地址）
            SplicedColumnGroup(
                title = "同步与传书",
            ) {
                ClickableSettingItem(
                    title = "云备份与同步",
                    description = "WebDAV 云端同步与本地备份恢复",
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.CloudSync),
                    onClick = { onNavigate(PrefClickEvent.OpenBackupSettings) }
                )
                WebServiceSettingBlock(
                    uiState = state,
                    onToggleWebService = {
                        onIntent(MyIntent.ToggleWebService)
                    },
                    onNavigate = onNavigate
                )
            }

            // 规则与书源组：降噪后仅保留「书源管理」与「规则与净化」聚合入口，统一采用轻盈线性图标
            SplicedColumnGroup(
                title = stringResource(R.string.rule_segment),
            ) {
                ClickableSettingItem(
                    title = stringResource(R.string.book_source_manage),
                    description = stringResource(R.string.book_source_manage_desc),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.Source),
                    onClick = {
                        onNavigate(PrefClickEvent.OpenBookSourceManage)
                    }
                )
                ClickableSettingItem(
                    title = "规则与净化",
                    description = "替换净化、TXT 目录、词典与高亮标签",
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.Tune),
                    onClick = {
                        onNavigate(PrefClickEvent.OpenRulesHub)
                    }
                )
            }

            // 阅读资产组（含收拢后的订阅源阅读入口，移除多余「退出」项）
            SplicedColumnGroup(
                title = "阅读资产",
            ) {
                ClickableSettingItem(
                    title = "订阅源阅读",
                    description = "RSS 订阅文章与规则订阅",
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.RssFeed),
                    onClick = { onNavigate(PrefClickEvent.OpenRss) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.read_record),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.History),
                    onClick = { onNavigate(PrefClickEvent.OpenReadRecord) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.bookmark),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.BookmarkBorder),
                    onClick = { onNavigate(PrefClickEvent.OpenAllBookmark) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.cache_management),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.Download),
                    onClick = { onNavigate(PrefClickEvent.OpenBookCacheManage) }
                )
                ClickableSettingItem(
                    title = stringResource(R.string.file_manage),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.Folder),
                    onClick = {
                        onNavigate(PrefClickEvent.StartActivity(FileManageActivity::class.java))
                    }
                )
            }

            SplicedColumnGroup(
                title = stringResource(R.string.other),
            ) {
                ClickableSettingItem(
                    title = stringResource(R.string.setting),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.Settings),
                    onClick = onOpenSettings
                )
                ClickableSettingItem(
                    title = stringResource(R.string.about),
                    imageVector = AppIcons.leadingOrNull(Icons.Outlined.Info),
                    onClick = { onNavigate(PrefClickEvent.OpenAbout) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AppText(
                text = "氢阅读 · v${BuildConfig.VERSION_NAME}",
                style = LegadoTheme.typography.labelSmall.tabularNums(),
                color = hyperColors.textTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun AppearanceCollapsibleCard(
    selectedPaletteId: String,
    selectedThemeMode: String,
    selectedLauncherIcon: String,
    onSelectPalette: (HyperThemePalette) -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onSelectLauncherIcon: (String) -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    val activePalette = ThemeResolver.resolvePalette(selectedPaletteId)
    var expanded by rememberSaveable { mutableStateOf(false) }
    var showIconPicker by remember { mutableStateOf(false) }
    val activeIconLabel = remember(selectedLauncherIcon) {
        LauncherIcons.find(selectedLauncherIcon)?.label ?: "默认"
    }

    val modeSummary = when (selectedThemeMode) {
        "1" -> "浅色"
        "2" -> "暗色 OLED 纯黑"
        else -> "跟随系统"
    }

    SplicedColumnGroup(title = "外观主题") {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 折叠态单行摘要
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        HyperHaptics.keyTap(view)
                        expanded = !expanded
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppIcon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = hyperColors.brand,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    AppText(
                        text = activePalette.displayName,
                        style = LegadoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = hyperColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AppText(
                        text = modeSummary,
                        style = LegadoTheme.typography.bodySmall,
                        color = hyperColors.textSecondary,
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (hyperColors.isDark) activePalette.brandDark else activePalette.brandLight
                        )
                        .border(1.dp, hyperColors.hairline, CircleShape)
                )
                AppIcon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = hyperColors.textTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }

            // 原地展开 8 色盘 4x2 等宽网格 + 三段深浅胶囊切换器
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val palettes = HyperThemePalette.entries
                    val rows = palettes.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowItems.forEach { palette ->
                                    val isSelected = palette == activePalette
                                    val interaction = remember { MutableInteractionSource() }
                                    val swatchColor = if (hyperColors.isDark) {
                                        palette.brandDark
                                    } else {
                                        palette.brandLight
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .hyperPressScale(interaction, pressedScale = 0.94f)
                                            .clip(HyperShapes.Small)
                                            .background(
                                                if (isSelected) hyperColors.brandContainer
                                                else hyperColors.surfaceSubtle
                                            )
                                            .clickable(
                                                interactionSource = interaction,
                                                indication = null,
                                            ) {
                                                HyperHaptics.segmentTick(view)
                                                onSelectPalette(palette)
                                            }
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(
                                                    width = if (isSelected) 2.dp else 0.5.dp,
                                                    color = if (isSelected) hyperColors.surfaceCard else hyperColors.hairline,
                                                    shape = CircleShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (isSelected) {
                                                AppIcon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = if (palette == HyperThemePalette.PURE_WHITE && hyperColors.isDark) {
                                                        Color(0xFF18181B)
                                                    } else {
                                                        Color.White
                                                    },
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        AppText(
                                            text = palette.displayName,
                                            style = LegadoTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (isSelected) hyperColors.brand else hyperColors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 三段胶囊深浅切换器（跟随系统 / 浅色 / 暗色 OLED 纯黑）
                    val modeOptions = listOf(
                        "0" to "跟随系统",
                        "1" to "浅色",
                        "2" to "暗色纯黑",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(HyperShapes.Pill)
                            .background(hyperColors.surfaceSubtle, HyperShapes.Pill)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        modeOptions.forEach { (value, label) ->
                            val selected = selectedThemeMode == value ||
                                (value == "0" && selectedThemeMode !in listOf("1", "2"))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(HyperShapes.Pill)
                                    .background(
                                        if (selected) hyperColors.surfaceCard else Color.Transparent,
                                        HyperShapes.Pill,
                                    )
                                    .clickable {
                                        HyperHaptics.segmentTick(view)
                                        onSelectThemeMode(value)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                AppText(
                                    text = label,
                                    style = LegadoTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = if (selected) hyperColors.textPrimary else hyperColors.textSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // 桌面图标快捷入口（点击弹出三套新增拟物图标 + 传统图标选择器）
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(HyperShapes.Medium)
                            .background(hyperColors.surfaceSubtle, HyperShapes.Medium)
                            .clickable {
                                HyperHaptics.keyTap(view)
                                showIconPicker = true
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AppText(
                            text = stringResource(R.string.change_icon),
                            style = LegadoTheme.typography.bodyMedium,
                            color = hyperColors.textPrimary,
                        )
                        AppText(
                            text = "$activeIconLabel ›",
                            style = LegadoTheme.typography.labelMedium,
                            color = hyperColors.textSecondary,
                        )
                    }
                }
            }
        }
    }

    LauncherIconPickerSheet(
        show = showIconPicker,
        selectedValue = selectedLauncherIcon,
        onDismissRequest = { showIconPicker = false },
        onValueChange = onSelectLauncherIcon,
    )
}

@Composable
fun WebServiceSettingBlock(
    uiState: MyUiState,
    onToggleWebService: () -> Unit,
    onNavigate: (PrefClickEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SwitchSettingItem(
            title = "局域网 Web 传书",
            description = if (uiState.isWebServiceRun) {
                uiState.webServiceAddress
            } else {
                stringResource(R.string.web_service_desc)
            },
            imageVector = AppIcons.leadingOrNull(Icons.Outlined.Web),
            checked = uiState.isWebServiceRun,
            onCheckedChange = { onToggleWebService() }
        )

        AnimatedVisibility(
            visible = uiState.isWebServiceRun,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                SmallPlainButton(
                    onClick = {
                        onNavigate(PrefClickEvent.CopyUrl(uiState.webServiceAddress))
                    },
                    icon = Icons.Default.ContentCopy,
                    text = stringResource(R.string.copy_url)
                )

                Spacer(modifier = Modifier.width(12.dp))

                SmallPlainButton(
                    onClick = {
                        onNavigate(PrefClickEvent.OpenUrl(uiState.webServiceAddress))
                    },
                    icon = Icons.Default.OpenInBrowser,
                    text = stringResource(R.string.open_in_browser)
                )
            }
        }
    }
}
