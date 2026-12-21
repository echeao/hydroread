package io.legado.app.ui.theme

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.ui.widget.components.text.AppText

private val PALETTE_ROWS: List<List<HyperThemePalette>> = HyperThemePalette.entries.chunked(4)

// TODO(i18n): 将硬编码中文迁移至 strings.xml，并将 modeValue 收敛为强类型 ThemeMode 枚举
private val THEME_MODES: List<Pair<String, String>> = listOf(
    "0" to "跟随系统",
    "1" to "浅色",
    "2" to "暗色纯黑",
)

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
    val hyperColors = LocalHyperColors.current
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
                            text = palette.displayName,
                            style = LegadoTheme.typography.labelSmall,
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
 * @param selectedMode 当前模式值："0"=跟随系统，"1"=浅色，"2"=暗色纯黑
 * @param onSelectMode 切换模式回调
 * @param modifier 外层修饰符
 */
@Composable
fun HyperThemeModeSegmentedBar(
    selectedMode: String,
    onSelectMode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hyperColors = LocalHyperColors.current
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
        THEME_MODES.forEach { (modeValue, label) ->
            val selected = selectedMode == modeValue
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
                            onSelectMode(modeValue)
                        },
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                AppText(
                    text = label,
                    style = LegadoTheme.typography.labelMedium,
                    color = if (selected) hyperColors.textPrimary else hyperColors.textSecondary,
                )
            }
        }
    }
}
