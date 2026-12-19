package io.legado.app.ui.widget.components.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.SmoothRoundedCornerShape
import io.legado.app.ui.widget.components.AppContainerBackgroundType
import io.legado.app.ui.widget.components.appContainerBackground

/** 紧凑方卡（TinySettingItem 等）的默认圆角，卡片与菜单触发裁剪形状共用。 */
val CompactCardCornerRadius: Dp = 12.dp

/** HyperOS 4 家族主体卡片默认圆角（与 `HyperShapes.Card` 对齐）。 */
private val DefaultCardCornerRadius: Dp = 20.dp

/**
 * [BaseCard] 系列卡片实际采用的平滑圆角形状。
 *
 * 半径受「覆盖卡片圆角」设置控制，统一采用 G2 连续曲率 [SmoothRoundedCornerShape]。
 */
@Composable
@ReadOnlyComposable
fun resolveBaseCardShape(cornerRadius: Dp = DefaultCardCornerRadius): Shape {
    val themeSettings = LocalAppUiConfiguration.current.theme
    val resolvedCornerRadius = if (themeSettings.overrideBaseCardCornerRadius) {
        themeSettings.baseCardCornerRadius.dp
    } else {
        cornerRadius
    }
    return SmoothRoundedCornerShape(resolvedCornerRadius)
}

@Composable
private fun BaseCardContent(
    modifier: Modifier = Modifier,
    shape: Shape,
    useItemBackground: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!useItemBackground) {
        Column(modifier = modifier, content = content)
        return
    }

    Box(modifier = modifier) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .appContainerBackground(type = AppContainerBackgroundType.Item),
        )
        Column(content = content)
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun BaseCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    cornerRadius: Dp = DefaultCardCornerRadius,
    containerColor: Color? = null,
    contentColor: Color? = null,
    elevation: Dp = 0.dp,
    border: BorderStroke? = null,
    /** 全局「覆盖卡片边框」打开时优先使用的边框颜色（如选中主色框） */
    forcedBorderColor: Color? = null,
    /** 全局「覆盖卡片边框」打开时在全局粗细之上额外增加的线宽 */
    forcedBorderWidthExtra: Dp = 0.dp,
    alpha: Float = 1f,
    useItemBackground: Boolean = false,
    defaultEInkBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    val uiConfig = LocalAppUiConfiguration.current
    val resolvedContainerColor = (containerColor ?: hyperColors.surfaceCard)
        .let { it.copy(alpha = it.alpha * alpha) }
    val themeSettings = uiConfig.theme
    val isEInkTheme = uiConfig.isEInkTheme
    val isTransparent = containerColor == Color.Transparent
    val resolvedShape = resolveBaseCardShape(cornerRadius)
    val resolvedBorder = when {
        themeSettings.overrideBaseCardBorder -> {
            val configuredColor = if (hyperColors.isDark) {
                themeSettings.baseCardBorderColorNight
            } else {
                themeSettings.baseCardBorderColor
            }
            BorderStroke(
                themeSettings.baseCardBorderWidth.dp + forcedBorderWidthExtra,
                forcedBorderColor
                    ?: configuredColor.takeIf { it != 0 }?.let(::Color)
                    ?: hyperColors.hairline,
            )
        }
        border != null -> border
        defaultEInkBorder && isEInkTheme && !isTransparent -> BorderStroke(
            1.dp,
            hyperColors.textPrimary.copy(alpha = if (hyperColors.isDark) 0.55f else 0.28f),
        )
        hyperColors.isDark && !isTransparent -> BorderStroke(0.5.dp, hyperColors.hairline)
        else -> null
    }
    val clickableModifier = if (onClick != null || onLongClick != null) {
        modifier
            .clip(resolvedShape)
            .combinedClickable(
                onClick = { onClick?.invoke() },
                onLongClick = onLongClick,
            )
    } else {
        modifier
    }

    Surface(
        modifier = clickableModifier,
        shape = resolvedShape,
        color = if (isTransparent) Color.Transparent else resolvedContainerColor,
        contentColor = contentColor ?: hyperColors.textPrimary,
        tonalElevation = 0.dp,
        shadowElevation = elevation,
        border = resolvedBorder,
    ) {
        BaseCardContent(
            shape = resolvedShape,
            useItemBackground = useItemBackground,
            content = content,
        )
    }
}

/**
 * 纯原生 HyperOS 4 风格透明质感卡片（支持容器透明度与背景纹样叠加）。
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    cornerRadius: Dp = DefaultCardCornerRadius,
    containerColor: Color? = null,
    contentColor: Color? = null,
    elevation: Dp = 0.dp,
    border: BorderStroke? = null,
    forcedBorderColor: Color? = null,
    forcedBorderWidthExtra: Dp = 0.dp,
    defaultEInkBorder: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    BaseCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation,
        border = border,
        forcedBorderColor = forcedBorderColor,
        forcedBorderWidthExtra = forcedBorderWidthExtra,
        alpha = LocalAppUiConfiguration.current.theme.containerOpacity / 100f,
        useItemBackground = true,
        defaultEInkBorder = defaultEInkBorder,
        content = content,
    )
}

/**
 * 纯原生 HyperOS 4 风格常规不透明卡片（`surfaceCard` 明度分层，暗色模式带 0.5.dp 微轮廓）。
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun NormalCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    cornerRadius: Dp = DefaultCardCornerRadius,
    containerColor: Color? = null,
    contentColor: Color? = null,
    elevation: Dp = 0.dp,
    border: BorderStroke? = null,
    forcedBorderColor: Color? = null,
    forcedBorderWidthExtra: Dp = 0.dp,
    defaultEInkBorder: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    BaseCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation,
        border = border,
        forcedBorderColor = forcedBorderColor,
        forcedBorderWidthExtra = forcedBorderWidthExtra,
        alpha = 1f,
        useItemBackground = false,
        defaultEInkBorder = defaultEInkBorder,
        content = content,
    )
}
