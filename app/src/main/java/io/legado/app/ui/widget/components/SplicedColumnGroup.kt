package io.legado.app.ui.widget.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.SmoothRoundedCornerShape
import io.legado.app.ui.widget.components.title.AdaptiveTitle

/** 保留向后兼容的分组内部状态 Local，默认始终为非第三方引擎态。 */
internal val LocalMochiSettingsGroup = staticCompositionLocalOf { false }
internal val LocalCouiSettingsGroup = staticCompositionLocalOf<CouiSettingsGroupState?> { null }

internal class CouiSettingsGroupState {
    var coordinates: LayoutCoordinates? = null
}

val LocalSplicedColumnGroupState = compositionLocalOf {
    SplicedColumnGroupState(
        enableItemDivider = true,
        currentIndex = { 0 },
        incrementIndex = {},
    )
}

data class SplicedColumnGroupState(
    val enableItemDivider: Boolean,
    val currentIndex: () -> Int,
    val incrementIndex: () -> Unit,
)

/**
 * 纯原生 HyperOS 4 风格分组卡片容器。
 *
 * 严格遵循家族规范：
 * - 默认采用 `HyperShapes.Card`（20.dp）平滑圆角与 `surfaceCard` 明度分层；
 * - 浅色模式无生硬描边，暗色 OLED 模式自动叠加 `0.5.dp` `hairline` 微轮廓；
 * - 组内条目使用 1px `hairline` 极细分割线衔接。
 */
@Composable
fun SplicedColumnGroup(
    modifier: Modifier = Modifier,
    title: String = "",
    items: @Composable ColumnScope.() -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    val uiConfig = LocalAppUiConfiguration.current
    val themeSettings = uiConfig.theme
    val isEInkTheme = uiConfig.isEInkTheme
    val enableItemDivider = themeSettings.enableItemDivider

    val shape = when {
        themeSettings.disableSplicedColumnGroupCornerRadius -> SmoothRoundedCornerShape(0.dp)
        themeSettings.overrideBaseCardCornerRadius -> SmoothRoundedCornerShape(themeSettings.baseCardCornerRadius.dp)
        else -> HyperShapes.Card
    }

    val border = when {
        themeSettings.overrideBaseCardBorder -> {
            val configuredColor = if (hyperColors.isDark) {
                themeSettings.baseCardBorderColorNight
            } else {
                themeSettings.baseCardBorderColor
            }
            BorderStroke(
                themeSettings.baseCardBorderWidth.dp,
                configuredColor.takeIf { it != 0 }?.let(::Color) ?: hyperColors.hairline,
            )
        }
        isEInkTheme -> BorderStroke(
            1.dp,
            hyperColors.textPrimary.copy(alpha = if (hyperColors.isDark) 0.55f else 0.25f),
        )
        hyperColors.isDark -> BorderStroke(0.5.dp, hyperColors.hairline)
        else -> null
    }

    // 组内序号仅在同一轮组合内递增，避免使用 MutableState 引发额外重组
    val currentIndex = remember { IntArray(1) }
    val groupState = remember(enableItemDivider) {
        SplicedColumnGroupState(
            enableItemDivider = enableItemDivider,
            currentIndex = { currentIndex[0] },
            incrementIndex = { currentIndex[0]++ },
        )
    }

    Column(modifier = modifier.padding(top = 8.dp, bottom = 8.dp)) {
        if (title.isNotEmpty()) {
            AdaptiveTitle(
                text = title,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
            )
        }

        CompositionLocalProvider(LocalSplicedColumnGroupState provides groupState) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .clip(shape)
                    .background(hyperColors.surfaceCard, shape)
                    .then(border?.let { Modifier.border(it, shape) } ?: Modifier),
            ) {
                Spacer(
                    modifier = Modifier
                        .matchParentSize()
                        .appContainerBackground(AppContainerBackgroundType.Large),
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    currentIndex[0] = 0
                    items()
                }
            }
        }
    }
}

/** 分组卡片内 1px `hairline` 细分割线，支持带图标条目缩进至文字起点对齐。 */
@Composable
fun SplicedColumnDivider(startPadding: Dp = 16.dp) {
    val groupState = LocalSplicedColumnGroupState.current
    if (groupState.enableItemDivider && groupState.currentIndex() > 0) {
        HyperGroupHairlineDivider(startPadding = startPadding)
    }
    groupState.incrementIndex()
}

/** 带自动前置 1px `hairline` 分割线的设置条目包装容器。 */
@Composable
fun SettingItemWithDivider(
    modifier: Modifier = Modifier,
    startPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val groupState = LocalSplicedColumnGroupState.current
    if (groupState.enableItemDivider && groupState.currentIndex() > 0) {
        HyperGroupHairlineDivider(startPadding = startPadding)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        groupState.incrementIndex()
        content()
    }
}

@Composable
private fun HyperGroupHairlineDivider(startPadding: Dp = 16.dp) {
    val hyperColors = LocalHyperColors.current
    val theme = LocalAppUiConfiguration.current.theme
    val color = if (theme.itemDividerColor != 0) {
        Color(theme.itemDividerColor)
    } else {
        hyperColors.hairline
    }
    HorizontalDivider(
        modifier = Modifier.padding(start = startPadding, end = 16.dp),
        thickness = Dp.Hairline,
        color = color,
    )
}
