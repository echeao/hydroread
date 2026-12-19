package io.legado.app.ui.widget.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import io.legado.app.domain.model.settings.customColors
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface
import io.legado.app.ui.widget.components.text.AnimatedText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * 氢阅读底部导航栏（HyperOS 4 纯原生实现）。
 *
 * - 使用纯原生 M3 [ShortNavigationBar] 叠加家族 [hyperGlassSurface] 实时毛玻璃；
 * - 暗色模式采用深炭半透面 + 顶部 `hairline` 微晶切边，浅色模式采用高纯度暖纸/纯白玻璃面；
 * - 支持自定义底栏透明度与电纸书无动效高对比模式。
 */
@Composable
fun AppNavigationBar(
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    alwaysShowLabel: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val configuration = LocalAppUiConfiguration.current
    val themeSettings = configuration.theme
    val hyperColors = LocalHyperColors.current
    val isEInkTheme = configuration.isEInkTheme
    val opacity = (themeSettings.bottomBarOpacity.coerceIn(0, 100)) / 100f
    val customSecondaryColor = themeSettings.customColors(LegadoTheme.isDark).secondary
    val hasCustomSecondary = themeSettings.appTheme == "12" &&
        themeSettings.enableDeepPersonalization && customSecondaryColor != 0

    val baseColor = when {
        isEInkTheme -> hyperColors.surfaceBase
        hasCustomSecondary -> Color(customSecondaryColor)
        else -> hyperColors.surfaceCard
    }
    val glassTint = baseColor.copy(alpha = (if (hyperColors.isDark) 0.78f else 0.84f) * opacity)
    val fallbackColor = baseColor.copy(alpha = (0.96f * opacity).coerceIn(0f, 1f))
    val barModifier = if (isEInkTheme) {
        modifier.background(baseColor)
    } else {
        modifier.hyperGlassSurface(
            shape = RectangleShape,
            tintColor = glassTint,
            fallbackColor = fallbackColor,
            borderColor = if (hyperColors.isDark) hyperColors.hairline else Color.White.copy(alpha = 0.65f),
        )
    }

    ShortNavigationBar(
        modifier = barModifier,
        containerColor = Color.Transparent,
        content = {
            ShortNavigationBarRowScope.content()
        },
    )
}

private object ShortNavigationBarRowScope : RowScope {
    override fun Modifier.weight(weight: Float, fill: Boolean): Modifier = this
    override fun Modifier.align(alignment: Alignment.Vertical): Modifier = this
    override fun Modifier.alignBy(alignmentLine: HorizontalAlignmentLine): Modifier = this
    override fun Modifier.alignByBaseline(): Modifier = this
    override fun Modifier.alignBy(alignmentLineBlock: (Measured) -> Int): Modifier = this
}

internal object NoOpMutableInteractionSource : MutableInteractionSource {
    override val interactions: Flow<Interaction> = emptyFlow()
    override suspend fun emit(interaction: Interaction) = Unit
    override fun tryEmit(interaction: Interaction): Boolean = true
}

/**
 * 底部导航栏单项（纯原生实现）。
 *
 * 保持对外参数签名完全向后兼容，选中切换时提供 HyperOS 4 分段振感反馈。
 */
@Composable
fun RowScope.AppNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelString: String,
    iconVector: ImageVector,
    m3Icon: @Composable () -> Unit,
    m3IndicatorColor: Color,
    m3ShowLabel: Boolean,
    m3AlwaysShowLabel: Boolean = true,
    useCustomIcon: Boolean = false,
) {
    val configuration = LocalAppUiConfiguration.current
    val isEInkTheme = configuration.isEInkTheme
    val eInkOutlineColor = LegadoTheme.colorScheme.onSurface
    val view = LocalView.current
    val useCustomIconBox = useCustomIcon && configuration.appShell.useFloatingBottomBar

    if (useCustomIconBox) {
        Box(
            modifier = modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    // 导航项专用的无界 32dp 反馈：电纸书模式下关闭
                    indication = if (configuration.appShell.eInkGlobalMode) {
                        null
                    } else {
                        ripple(bounded = false, radius = 32.dp)
                    },
                    onClick = {
                        if (!selected) HyperHaptics.segmentTick(view)
                        onClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(32.dp)
                        .then(
                            if (isEInkTheme) {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = LegadoTheme.colorScheme.onSurface,
                                    shape = HyperShapes.Medium,
                                )
                            } else {
                                Modifier
                                    .clip(HyperShapes.Medium)
                                    .background(m3IndicatorColor)
                            }
                        ),
                )
            }
            m3Icon()
        }
    } else {
        ShortNavigationBarItem(
            selected = selected,
            onClick = {
                if (!selected) HyperHaptics.segmentTick(view)
                onClick()
            },
            modifier = modifier,
            interactionSource = if (configuration.appShell.eInkGlobalMode) {
                NoOpMutableInteractionSource
            } else {
                null
            },
            icon = {
                EInkSelectedIndicatorBox(
                    selected = isEInkTheme && selected,
                    outlineColor = eInkOutlineColor,
                    content = m3Icon,
                )
            },
            colors = ShortNavigationBarItemDefaults.colors(
                selectedIndicatorColor = if (isEInkTheme) Color.Transparent else m3IndicatorColor,
            ),
            label = if (m3ShowLabel && (m3AlwaysShowLabel || selected)) {
                { AnimatedText(labelString) }
            } else null,
        )
    }
}

@Composable
private fun EInkSelectedIndicatorBox(
    selected: Boolean,
    outlineColor: Color,
    content: @Composable () -> Unit,
) {
    if (!selected) {
        content()
        return
    }
    Box(
        modifier = Modifier.drawBehind {
            val strokeWidth = 1.5.dp.toPx()
            val w = 64.dp.toPx()
            val h = 32.dp.toPx()
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset((size.width - w) / 2f, (size.height - h) / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f),
                style = Stroke(width = strokeWidth),
            )
        },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
