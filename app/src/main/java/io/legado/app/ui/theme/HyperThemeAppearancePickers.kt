package io.legado.app.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.widget.components.text.AppText

private val PALETTE_ROWS: List<List<HyperThemePalette>> = HyperThemePalette.entries.chunked(4)

@StringRes
fun HyperThemePalette.labelRes(): Int = when (this) {
    HyperThemePalette.WARM_PAPER -> R.string.hyper_palette_warm_paper
    HyperThemePalette.PURE_WHITE -> R.string.hyper_palette_pure_white
    HyperThemePalette.TERRACOTTA -> R.string.hyper_palette_terracotta
    HyperThemePalette.SEA_SALT -> R.string.hyper_palette_sea_salt
    HyperThemePalette.BAMBOO -> R.string.hyper_palette_bamboo
    HyperThemePalette.SAKURA -> R.string.hyper_palette_sakura
    HyperThemePalette.WISTERIA -> R.string.hyper_palette_wisteria
    HyperThemePalette.AMBER -> R.string.hyper_palette_amber
}

/**
 * HyperOS 4 家族 8 套主题色盘 4×2 选择网格。
 *
 * 供「外观」设置页与首次启动引导页共用，确保全应用主题选择视觉与触感反馈完全一致。
 *
 * @param activePaletteId 当前激活的色盘 ID（兼容历史值，内部经 [HyperThemePalette.fromId] 归一化）
 * @param onSelectPalette 选中新色盘时的回调，返回规范色盘 ID
 * @param modifier 外层修饰符
 */
@Composable
fun HyperThemePaletteGrid(
    activePaletteId: String,
    onSelectPalette: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hyperColors = HyperTheme.colors
    val activePalette = HyperThemePalette.fromId(activePaletteId)
    val view = LocalView.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PALETTE_ROWS.forEach { rowPalettes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowPalettes.forEach { palette ->
                    val selected = palette == activePalette
                    val swatchColor = if (hyperColors.isDark) palette.brandDark else palette.brandLight
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(HyperShapes.Small)
                            .background(
                                if (selected) swatchColor.copy(alpha = 0.16f)
                                else hyperColors.surfaceSubtle,
                            )
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = {
                                    HyperHaptics.tick(view)
                                    onSelectPalette(palette.id)
                                },
                            )
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 2.dp else 0.5.dp,
                                    color = if (selected) hyperColors.textPrimary else hyperColors.hairline,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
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
                        Spacer(modifier = Modifier.height(6.dp))
                        AppText(
                            text = stringResource(palette.labelRes()),
                            style = HyperTheme.typography.labelSmall,
                            color = if (selected) swatchColor else hyperColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * HyperOS 4 三段式深浅模式切换器（跟随系统 / 浅色 / 暗色纯黑）。
 *
 * 暗色模式在氢阅读中默认锁定 OLED 纯黑，供「外观」设置页与首次启动引导页共用。
 *
 * @param selectedMode 当前模式枚举
 * @param onSelectMode 切换模式回调
 * @param modifier 外层修饰符
 */
@Composable
fun HyperThemeModeSegmentedBar(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hyperColors = HyperTheme.colors
    val view = LocalView.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(hyperColors.surfaceSubtle)
            .selectableGroup()
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ThemeMode.entries.forEach { mode ->
            val selected = selectedMode == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (selected) hyperColors.surfaceCard else Color.Transparent)
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = {
                            HyperHaptics.tick(view)
                            onSelectMode(mode)
                        },
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                AppText(
                    text = stringResource(mode.labelRes),
                    style = HyperTheme.typography.labelMedium,
                    color = if (selected) hyperColors.textPrimary else hyperColors.textSecondary,
                )
            }
        }
    }
}
