// Portions of this file are derived from weishu/KernelSU
// (https://github.com/tiann/KernelSU)
// Copyright (C) KernelSU contributors
// Licensed under GPL-3.0
package io.legado.app.ui.widget.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import io.legado.app.R
import io.legado.app.domain.model.settings.customColors
import io.legado.app.ui.animation.DampedDragAnimation
import io.legado.app.ui.theme.HyperBackdropState
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.HyperSprings
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperBackdropState
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

private val LocalFloatingBottomBarTabInteractive = staticCompositionLocalOf { true }

val LocalFloatingBottomBarTabScale = staticCompositionLocalOf { { 1f } }

/**
 * 悬浮胶囊底栏的单个 Tab 项。
 *
 * 点击时提供轻度触感反馈并遵循父容器下发的交互开关与缩放比例。
 */
@Composable
fun RowScope.FloatingBottomBarItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") selected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scale = LocalFloatingBottomBarTabScale.current
    val interactive = enabled && LocalFloatingBottomBarTabInteractive.current
    val view = LocalView.current
    val interaction = if (interactive) {
        Modifier.clickable(
            interactionSource = null,
            indication = null,
            role = Role.Tab,
            onClick = {
                HyperHaptics.segmentTick(view)
                onClick()
            },
        )
    } else {
        Modifier
    }
    Column(
        modifier
            .clip(HyperShapes.Pill)
            .then(interaction)
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val currentScale = scale()
                scaleX = currentScale
                scaleY = currentScale
            },
        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/**
 * 纯原生 HyperOS 4 悬浮毛玻璃胶囊底栏（支持跟手滑块切换与紧凑折叠态）。
 *
 * 使用家族 [hyperGlassSurface] 替代所有第三方模糊库，API 31+ 实时高斯模糊，
 * 低版本或 E-Ink 主题自动优雅降级为高纯度半透/描边胶囊。
 */
@Composable
fun FloatingBottomBar(
    modifier: Modifier = Modifier,
    selectedIndex: () -> Int,
    onSelected: (index: Int) -> Unit,
    onReselected: (index: Int) -> Unit = {},
    backdrop: Any? = null,
    tabsCount: Int,
    isBlurEnabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") hasCustomIcons: Boolean = false,
    compactProgress: Float = 0f,
    expandedWidth: Dp? = null,
    onRestoreNavigation: () -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    val hyperColors = LocalHyperColors.current
    val navigationAlpha = (1f - compactProgress * 3f).coerceIn(0f, 1f)
    val menuAlpha = ((compactProgress - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val isInLightTheme = !hyperColors.isDark
    val themeSettings = LocalAppUiConfiguration.current.theme
    val isEInkTheme = themeSettings.isEInkAppTheme
    val capsuleShape = HyperShapes.Pill
    val horizontalPadding = 4.dp
    val barHeight = 56.dp
    val view = LocalView.current

    val resolvedBackdrop = (backdrop as? HyperBackdropState) ?: LocalHyperBackdropState.current
    val customColors = themeSettings.customColors(hyperColors.isDark)
    val hasCustomColors = themeSettings.appTheme == "12" && themeSettings.enableDeepPersonalization
    val containerColor = if (hasCustomColors && customColors.secondary != 0) {
        Color(customColors.secondary).copy(
            alpha = if (isBlurEnabled) themeSettings.bottomBarBlurAlpha / 100f else 1f,
        )
    } else if (isBlurEnabled) {
        hyperColors.surfaceCard.copy(
            alpha = (themeSettings.bottomBarBlurAlpha / 100f).coerceIn(0.65f, 0.94f),
        )
    } else {
        hyperColors.surfaceCard
    }

    val indicatorColor = if (isInLightTheme) {
        hyperColors.brand.copy(alpha = 0.12f)
    } else {
        Color.White.copy(alpha = 0.12f)
    }

    val density = LocalDensity.current
    val totalPaddingPx = with(density) { (horizontalPadding * 2).toPx() }
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()

    var tabWidthPx by remember { mutableFloatStateOf(0f) }
    var totalWidthPx by remember { mutableFloatStateOf(0f) }

    val offsetAnimation = remember { Animatable(0f) }
    val panelOffset by remember(density) {
        derivedStateOf {
            if (totalWidthPx == 0f) {
                0f
            } else {
                val fraction = (offsetAnimation.value / totalWidthPx).fastCoerceIn(-1f, 1f)
                with(density) {
                    4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }
    }

    var currentIndex by remember { mutableIntStateOf(selectedIndex()) }

    class DampedDragAnimationHolder {
        var instance: DampedDragAnimation? = null
    }

    val holder = remember { DampedDragAnimationHolder() }

    val dampedDragAnimation = remember(animationScope, tabsCount, totalPaddingPx, isLtr) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = selectedIndex().toFloat(),
            valueRange = 0f..(tabsCount - 1).coerceAtLeast(0).toFloat(),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.06f,
            canDrag = { offset ->
                val anim = holder.instance ?: return@DampedDragAnimation true
                if (tabWidthPx == 0f) return@DampedDragAnimation false

                val currentValue = anim.value
                val indicatorX = currentValue * tabWidthPx
                val padding = totalPaddingPx / 2f
                val globalTouchX = if (isLtr) {
                    padding + indicatorX + offset.x
                } else {
                    totalWidthPx - padding - tabWidthPx - indicatorX + offset.x
                }
                globalTouchX in 0f..totalWidthPx
            },
            onDragStarted = {},
            onDragStopped = {
                val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, (tabsCount - 1).coerceAtLeast(0))
                currentIndex = targetIndex
                animateToValue(targetIndex.toFloat())
                HyperHaptics.segmentTick(view)
                if (targetIndex != selectedIndex()) {
                    onSelected(targetIndex)
                } else {
                    onReselected(targetIndex)
                }
                animationScope.launch {
                    offsetAnimation.animateTo(0f, HyperSprings.bouncyDetent())
                }
            },
            onDrag = { _, dragAmount ->
                if (tabWidthPx > 0f) {
                    updateValue(
                        (targetValue + dragAmount.x / tabWidthPx * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).coerceAtLeast(0).toFloat()),
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            },
        ).also { holder.instance = it }
    }

    LaunchedEffect(selectedIndex, dampedDragAnimation) {
        snapshotFlow { selectedIndex() }.collectLatest { index ->
            currentIndex = index
            dampedDragAnimation.animateToValue(index.toFloat())
        }
    }

    val surfaceModifier = when {
        isEInkTheme -> Modifier
            .background(hyperColors.surfaceBase, capsuleShape)
            .border(1.5.dp, hyperColors.textPrimary, capsuleShape)
        isBlurEnabled -> Modifier
            .shadow(
                elevation = if (isInLightTheme) 6.dp else 10.dp,
                shape = capsuleShape,
                ambientColor = Color.Black.copy(alpha = if (isInLightTheme) 0.08f else 0.35f),
                spotColor = Color.Black.copy(alpha = if (isInLightTheme) 0.12f else 0.45f),
                clip = false,
            )
            .hyperGlassSurface(
                shape = capsuleShape,
                backdropState = resolvedBackdrop,
                blurRadius = themeSettings.bottomBarBlurRadius.dp.coerceAtLeast(16.dp),
                tintColor = containerColor,
                fallbackColor = hyperColors.surfaceCard.copy(alpha = 0.96f),
            )
            .border(0.5.dp, hyperColors.hairline, capsuleShape)
        else -> Modifier
            .shadow(4.dp, capsuleShape, clip = false)
            .background(containerColor.copy(alpha = 1f), capsuleShape)
            .then(
                if (hyperColors.isDark) Modifier.border(0.5.dp, hyperColors.hairline, capsuleShape) else Modifier
            )
    }

    Box(
        modifier = modifier.width(IntrinsicSize.Min),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = panelOffset }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .then(surfaceModifier)
                .height(barHeight)
                .then(if (compactProgress > 0f) Modifier.clip(capsuleShape) else Modifier),
        ) {
            Row(
                Modifier
                    .then(
                        if (expandedWidth != null) {
                            Modifier
                                .wrapContentWidth(Alignment.Start, unbounded = true)
                                .requiredWidth(expandedWidth)
                        } else {
                            Modifier
                        },
                    )
                    .height(barHeight)
                    .onGloballyPositioned { coords ->
                        totalWidthPx = coords.size.width.toFloat()
                        tabWidthPx = if (tabsCount > 0) {
                            (totalWidthPx - totalPaddingPx).coerceAtLeast(0f) / tabsCount
                        } else {
                            0f
                        }
                    }
                    .graphicsLayer { alpha = navigationAlpha }
                    .then(if (compactProgress > 0f) Modifier.clearAndSetSemantics {} else Modifier)
                    .selectableGroup()
                    .padding(horizontal = horizontalPadding, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }

        // 选中项弹簧滑动胶囊指示器
        if (tabWidthPx > 0f) {
            Box(
                Modifier
                    .matchParentSize()
                    .then(if (compactProgress > 0f) Modifier.clip(capsuleShape) else Modifier),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = horizontalPadding)
                        .graphicsLayer {
                            alpha = navigationAlpha
                            val progressOffset = dampedDragAnimation.value * tabWidthPx
                            translationX = if (isLtr) {
                                progressOffset + panelOffset
                            } else {
                                -progressOffset + panelOffset
                            }
                            scaleX = dampedDragAnimation.scaleX
                            scaleY = dampedDragAnimation.scaleY
                        }
                        .then(if (compactProgress <= 0f) dampedDragAnimation.modifier else Modifier)
                        .then(
                            if (isEInkTheme) {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = hyperColors.textPrimary,
                                    shape = capsuleShape,
                                )
                            } else {
                                Modifier.background(indicatorColor, capsuleShape)
                            },
                        )
                        .height(barHeight - 8.dp)
                        .width(with(density) { tabWidthPx.toDp() }),
                )
            }
        }

        // 紧凑折叠态下展示恢复导航菜单按钮
        if (compactProgress > 0f) {
            IconButton(
                onClick = {
                    HyperHaptics.keyTap(view)
                    onRestoreNavigation()
                },
                enabled = compactProgress > 0.35f,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(barHeight)
                    .graphicsLayer { alpha = menuAlpha },
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.home_capsule_restore_navigation),
                    tint = LegadoTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
