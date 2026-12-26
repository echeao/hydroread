package io.legado.app.ui.book.read.sheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import coil3.compose.AsyncImage
import io.legado.app.R
import io.legado.app.constant.PageAnim
import io.legado.app.data.repository.ReadPreferences
import io.legado.app.domain.model.settings.ReadStyleItem
import io.legado.app.help.config.ReadStyleResolver
import io.legado.app.model.ReadBook
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookMenuRoute
import io.legado.app.ui.book.read.ReadBookSheet
import io.legado.app.ui.book.read.ReadBookStyleConfig
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.fadingEdge
import io.legado.app.ui.widget.components.button.series.SmallTonalButton
import io.legado.app.ui.widget.components.card.NormalCard
import io.legado.app.ui.widget.components.card.TextCard
import io.legado.app.ui.widget.components.card.resolveBaseCardShape
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.menu.AppChoiceDropdown
import io.legado.app.ui.widget.components.menu.AppChoiceOption
import io.legado.app.ui.widget.components.settingItem.TinySliderSettingItem
import io.legado.app.ui.widget.components.text.AppText
import kotlinx.collections.immutable.toImmutableList

// ========== Tab 0: 外观 ==========

/**
 * 阅读设置 ·「外观」页面（Tab 0）。
 *
 * 聚焦阅读时 80% 的高频动作：字号、护眼/日夜、8 套纸感背景快选、常用翻页方式一键胶囊直选。
 */
@Composable
fun GlobalThemePage(
    onToggleDayNight: () -> Unit,
    eyeProtectionEnabled: Boolean,
    onOpenBgTextConfig: (Int) -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenTypographyConfig: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onOpenPaddingConfig: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onShareLayoutChange: (Boolean) -> Unit = {},
    onStyleSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onIntent: (ReadBookIntent) -> Unit,
    styleConfig: ReadBookStyleConfig = ReadBookStyleConfig(),
    @Suppress("UNUSED_PARAMETER") preferences: ReadPreferences = ReadPreferences(),
) {
    val textSize = styleConfig.textSize
    val pageAnim = styleConfig.pageAnim
    val pageAnimSpeed = styleConfig.pageAnimSpeed
    val styleSelect = styleConfig.styleSelect
    val isNightTheme = LegadoTheme.isDark
    // 暗色浮岛内卡片用 surfaceContainer (#18181A) 浮于深炭外框 (#121214) 之上；浅色维持纯白卡片
    val innerCardColor = if (isNightTheme) {
        LegadoTheme.colorScheme.surfaceContainer
    } else {
        LegadoTheme.colorScheme.surfaceContainerLow
    }

    val configList = styleConfig.styleItems

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 1. 字号通栏调节
        TinySliderSettingItem(
            title = stringResource(R.string.text_size),
            value = textSize.toFloat(),
            valueRange = 5f..50f,
            steps = 44,
            color = innerCardColor,
            modifier = Modifier.fillMaxWidth(),
            onValueChange = { value ->
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TextSize(value.toInt())))
            },
        )

        // 2. 阅读背景卡片（8 套纸感预设快选 + 日夜/护眼 + 全部主题库入口）
        NormalCard(
            containerColor = innerCardColor,
            cornerRadius = 12.dp,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AppText(
                        text = stringResource(R.string.text_bg_style),
                        style = LegadoTheme.typography.titleSmallEmphasized,
                    )
                    AppText(
                        text = stringResource(R.string.long_click_to_custom),
                        style = LegadoTheme.typography.labelSmall,
                        color = LegadoTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SmallTonalButton(
                    onClick = { onIntent(ReadBookIntent.ToggleEyeProtection) },
                    onLongClick = {
                        onIntent(ReadBookIntent.ShowSheet(ReadBookSheet.EyeProtection))
                    },
                    selected = eyeProtectionEnabled,
                    icon = Icons.Default.Visibility,
                    contentColor = LegadoTheme.colorScheme.onSurfaceVariant,
                    containerColor = LegadoTheme.colorScheme.surfaceContainerHigh,
                    contentDescription = stringResource(R.string.eye_protection),
                )
                SmallTonalButton(
                    onClick = onToggleDayNight,
                    icon = if (isNightTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentColor = LegadoTheme.colorScheme.onSurfaceVariant,
                    containerColor = LegadoTheme.colorScheme.surfaceContainerHigh,
                    selectedContainerColor = LegadoTheme.colorScheme.surfaceContainerHigh,
                    selectedContentColor = LegadoTheme.colorScheme.onSurfaceVariant,
                    contentDescription = stringResource(R.string.theme_mode),
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            ) {
                val styleListState = rememberLazyListState()

                LaunchedEffect(styleSelect) {
                    styleListState.animateScrollToItem(maxOf(0, styleSelect - 1))
                }

                var previousSize by remember { mutableStateOf(configList.size) }
                LaunchedEffect(configList.size) {
                    if (configList.size > previousSize) {
                        styleListState.animateScrollToItem(configList.size)
                    }
                    previousSize = configList.size
                }

                LazyRow(
                    state = styleListState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fadingEdge(styleListState),
                ) {
                    itemsIndexed(configList) { index, config ->
                        StyleCard(
                            config = config,
                            isSelected = styleSelect == index,
                            isNightTheme = isNightTheme,
                            imageContentScale = ContentScale.FillBounds,
                            onClick = {
                                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.StyleSelect(index)))
                                onStyleSelect(index)
                            },
                            onLongClick = {
                                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.StyleSelect(index)))
                                onStyleSelect(index)
                                onOpenBgTextConfig(index)
                            },
                        )
                    }
                    item {
                        NormalCard(
                            onClick = {
                                onIntent(ReadBookIntent.AddReadStyleConfig)
                            },
                            modifier = Modifier
                                .width(44.dp)
                                .height(56.dp),
                            cornerRadius = 8.dp,
                            containerColor = LegadoTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(0.5.dp, LegadoTheme.colorScheme.outlineVariant),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    Icons.Default.Add,
                                    contentDescription = stringResource(R.string.theme_list_add_theme),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // 打开全部阅读主题库弹窗
                NormalCard(
                    onClick = {
                        onIntent(ReadBookIntent.OpenReadMenuRoute(ReadBookMenuRoute.ThemeList))
                    },
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .width(38.dp)
                        .height(56.dp),
                    cornerRadius = 8.dp,
                    containerColor = LegadoTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(0.5.dp, LegadoTheme.colorScheme.outlineVariant),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            Icons.Default.ChevronRight,
                            contentDescription = stringResource(R.string.theme_list_title),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // 3. 翻页方式（常用 5 档一键胶囊直选 + 右上角更多动画与速度切换）
        val quickPageAnims = listOf(
            R.string.page_anim_cover to PageAnim.coverPageAnim,
            R.string.page_anim_slide to PageAnim.slidePageAnim,
            R.string.page_anim_simulation to PageAnim.simulationPageAnim,
            R.string.page_anim_scroll to PageAnim.scrollPageAnim,
            R.string.page_anim_none to PageAnim.noAnim,
        )
        val allPageAnimOptions = listOf(
            R.string.page_anim_cover to PageAnim.coverPageAnim,
            R.string.page_anim_slide to PageAnim.slidePageAnim,
            R.string.page_anim_simulation to PageAnim.simulationPageAnim,
            R.string.page_anim_ios_curl to PageAnim.iosCurlPageAnim,
            R.string.page_anim_google_curl to PageAnim.googleCurlPageAnim,
            R.string.page_anim_parallax to PageAnim.parallaxPageAnim,
            R.string.page_anim_scroll to PageAnim.scrollPageAnim,
            R.string.page_anim_fade to PageAnim.fadePageAnim,
            R.string.page_anim_none to PageAnim.noAnim,
        )
        val allPageAnimChoices = allPageAnimOptions.map { (resId, value) ->
            AppChoiceOption(id = value.toString(), label = stringResource(resId))
        }.toImmutableList()
        val isCustomAnimSelected = quickPageAnims.none { it.second == pageAnim }
        val currentAnimLabel = allPageAnimOptions.firstOrNull { it.second == pageAnim }
            ?.let { stringResource(it.first) } ?: stringResource(R.string.more)

        val pageAnimSpeedLabels = listOf(
            R.string.page_anim_speed_fastest,
            R.string.page_anim_speed_fast,
            R.string.page_anim_speed_moderate,
            R.string.page_anim_speed_elegant,
        ).map { stringResource(it) }
        val pageAnimSpeedChoices = pageAnimSpeedLabels.mapIndexed { index, label ->
            AppChoiceOption(id = index.toString(), label = label)
        }.toImmutableList()
        val currentSpeedLabel = pageAnimSpeedLabels.getOrElse(pageAnimSpeed) { pageAnimSpeedLabels[2] }

        NormalCard(
            containerColor = innerCardColor,
            cornerRadius = 12.dp,
        ) {
            val pillShape = resolveBaseCardShape(8.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp),
            ) {
                AppText(
                    text = stringResource(R.string.page_anim),
                    style = LegadoTheme.typography.titleSmallEmphasized,
                    modifier = Modifier.weight(1f),
                )
                AppChoiceDropdown(
                    options = allPageAnimChoices,
                    selectedId = pageAnim.toString(),
                    onSelect = { id ->
                        ReadBook.book?.setPageAnim(-1)
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PageAnim(id.toInt())))
                    },
                    title = stringResource(R.string.page_anim),
                    compact = true,
                    triggerShape = pillShape,
                ) {
                    TextCard(
                        cornerRadius = 8.dp,
                        horizontalPadding = 8.dp,
                        verticalPadding = 4.dp,
                        text = if (isCustomAnimSelected) currentAnimLabel else "更多",
                        backgroundColor = if (isCustomAnimSelected) {
                            LegadoTheme.colorScheme.secondaryContainer
                        } else {
                            LegadoTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (isCustomAnimSelected) {
                            LegadoTheme.colorScheme.onSecondaryContainer
                        } else {
                            LegadoTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = this.modifier,
                    )
                }
                AppChoiceDropdown(
                    options = pageAnimSpeedChoices,
                    selectedId = pageAnimSpeed.toString(),
                    onSelect = { id ->
                        onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PageAnimSpeed(id.toInt())))
                    },
                    title = stringResource(R.string.page_anim_speed),
                    compact = true,
                    triggerShape = pillShape,
                ) {
                    TextCard(
                        cornerRadius = 8.dp,
                        horizontalPadding = 8.dp,
                        verticalPadding = 4.dp,
                        text = currentSpeedLabel,
                        backgroundColor = LegadoTheme.colorScheme.surfaceContainerHigh,
                        contentColor = LegadoTheme.colorScheme.onSurfaceVariant,
                        modifier = this.modifier,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickPageAnims.forEach { (labelRes, animValue) ->
                    val selected = pageAnim == animValue
                    NormalCard(
                        onClick = {
                            ReadBook.book?.setPageAnim(-1)
                            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PageAnim(animValue)))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp),
                        cornerRadius = 8.dp,
                        containerColor = if (selected) {
                            LegadoTheme.colorScheme.secondaryContainer
                        } else {
                            LegadoTheme.colorScheme.surfaceContainerHigh
                        },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppText(
                                text = stringResource(labelRes),
                                style = LegadoTheme.typography.labelMedium,
                                color = if (selected) {
                                    LegadoTheme.colorScheme.onSecondaryContainer
                                } else {
                                    LegadoTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ========== Shared Components ==========

@Composable
fun StyleCard(
    config: ReadStyleItem,
    isSelected: Boolean,
    isNightTheme: Boolean,
    // 默认尺寸 = 横排卡 64×56，避免 3~4 字主题名折行断字；弹窗网格传自己的 modifier 铺满格子
    modifier: Modifier = Modifier
        .width(64.dp)
        .height(56.dp),
    imageContentScale: ContentScale = ContentScale.Crop,
    onClick: () -> Unit,
    // 传 null 才不装内层长按监听（管理模式的长按要留给外层拖动）
    onLongClick: (() -> Unit)? = null,
) {
    val mode = ReadStyleResolver.currentMode(isNightTheme)
    val bgType = when (mode) {
        ReadStyleResolver.ReadStyleMode.Day -> config.bgType
        ReadStyleResolver.ReadStyleMode.Night -> config.bgTypeNight
        ReadStyleResolver.ReadStyleMode.EInk -> config.bgTypeEInk
    }
    val bgValue = when (mode) {
        ReadStyleResolver.ReadStyleMode.Day -> config.bgValue
        ReadStyleResolver.ReadStyleMode.Night -> config.bgValueNight
        ReadStyleResolver.ReadStyleMode.EInk -> config.bgValueEInk
    }
    val bgColor = if (bgType == 0) {
        try {
            Color(bgValue.toColorInt())
        } catch (_: Exception) {
            LegadoTheme.colorScheme.surface
        }
    } else {
        LegadoTheme.colorScheme.surface
    }
    val textColor = Color(
        when (mode) {
            ReadStyleResolver.ReadStyleMode.Day -> config.textColor
            ReadStyleResolver.ReadStyleMode.Night -> config.textColorNight
            ReadStyleResolver.ReadStyleMode.EInk -> config.textColorEInk
        }
    )
    val name = config.name.ifBlank { stringResource(R.string.text_bg_style) }
    val bgPath = ReadStyleResolver.backgroundPath(bgType, bgValue)

    NormalCard(
        modifier = modifier,
        cornerRadius = 8.dp,
        containerColor = bgColor,
        // 0.5dp 极淡中性微轮廓，防止夜间纯黑 (#000000) 或浅色纯白 (#FAFAFA) 缩略图融进底板边界不清
        border = BorderStroke(0.5.dp, LegadoTheme.colorScheme.outlineVariant),
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bgPath != null) {
                AsyncImage(
                    model = bgPath,
                    contentDescription = null,
                    contentScale = imageContentScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            AppText(
                text = name,
                style = LegadoTheme.typography.labelSmall,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 6.dp),
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(
                            color = LegadoTheme.colorScheme.secondaryContainer
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        tint = LegadoTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}
