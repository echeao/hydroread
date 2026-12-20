package io.legado.app.ui.book.read

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.legado.app.ui.animation.DampedDragAnimation
import io.legado.app.ui.theme.HyperBackdropState
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.text.AppText
import kotlin.math.roundToInt
import io.legado.app.ui.widget.components.reader.ReaderMenuSlider as BaseReaderMenuSlider

@Composable
internal fun ReadMenuSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    onValueCommit: ((Float) -> Unit)? = null,
    backdrop: Any?,
    glassThumbEnabled: Boolean,
    accessibilityLabel: String? = null,
    accessibilityValue: String? = null,
) {
    if (glassThumbEnabled && backdrop != null) {
        ReadMenuLiquidSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            visibilityThreshold = 0.001f,
            backdrop = backdrop,
            modifier = modifier,
            enabled = enabled,
            onValueChangeFinished = onValueChangeFinished,
            onValueCommit = onValueCommit,
            accessibilityLabel = accessibilityLabel,
            accessibilityValue = accessibilityValue,
        )
        return
    }

    val commitAction = onValueChangeFinished ?: onValueCommit?.let { commit -> { commit(value) } }

    BaseReaderMenuSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.padding(horizontal = 5.dp),
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = commitAction,
        accessibilityLabel = accessibilityLabel,
        accessibilityValue = accessibilityValue,
    )
}

@Composable
private fun ReadMenuLiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    visibilityThreshold: Float,
    backdrop: Any?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    onValueCommit: ((Float) -> Unit)? = null,
    accessibilityLabel: String? = null,
    accessibilityValue: String? = null,
) {
    val hyperColors = LocalHyperColors.current
    val accentColor = LegadoTheme.colorScheme.primary
    // 提高未完成滑轨对比度：避免极简纯白等浅色主题下 0% 进度时轨道与底板融为一体
    val trackColor = if (hyperColors.isDark) {
        hyperColors.surfaceSubtle
    } else {
        hyperColors.textPrimary.copy(alpha = 0.12f)
    }
    val thumbColor =
        Color.White.copy(alpha = 0.95f).compositeOver(hyperColors.surfaceCard)
    val enabledAlpha = if (enabled) 1f else 0.38f

    // Keep callbacks fresh without recreating an in-flight drag animation.
    val currentEnabled by rememberUpdatedState(enabled)
    // BrightnessBar passes ::commitSliderValue. References from successive compositions
    // can compare equal despite different captures, so rememberUpdatedState can keep the old callback.
    var currentOnValueChange by remember {
        mutableStateOf(onValueChange, referentialEqualityPolicy())
    }
    var currentOnValueCommit by remember {
        mutableStateOf(onValueCommit, referentialEqualityPolicy())
    }
    var currentOnValueChangeFinished by remember {
        mutableStateOf(onValueChangeFinished, referentialEqualityPolicy())
    }
    currentOnValueChange = onValueChange
    currentOnValueCommit = onValueCommit
    currentOnValueChangeFinished = onValueChangeFinished
    val resolvedBackdrop = backdrop as? HyperBackdropState

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .semantics {
                accessibilityLabel?.let { contentDescription = it }
                accessibilityValue?.let { stateDescription = it }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(valueRange),
                    range = valueRange,
                    steps = steps,
                )
                if (!enabled) {
                    disabled()
                }
                setProgress { target ->
                    if (!currentEnabled) {
                        false
                    } else {
                        val nextValue = target.coerceIn(valueRange)
                        currentOnValueChange(nextValue)
                        currentOnValueCommit?.invoke(nextValue) ?: currentOnValueChangeFinished?.invoke()
                        true
                    }
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackWidth = constraints.maxWidth
        val rangeStart = valueRange.start
        val rangeEnd = valueRange.endInclusive
        val range = rangeEnd - rangeStart
        val animationScope = rememberCoroutineScope()
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        var currentDragAnimation by remember { mutableStateOf<DampedDragAnimation?>(null) }
        val dampedDragAnimation =
            remember(animationScope, trackWidth, rangeStart, rangeEnd, isLtr) {
                DampedDragAnimation(
                    animationScope = animationScope,
                    initialValue = value,
                    valueRange = valueRange,
                    visibilityThreshold = visibilityThreshold,
                    initialScale = 1f,
                    pressedScale = 1.5f,
                    onDragStarted = {},
                    onDragStopped = {
                        if (currentEnabled && this === currentDragAnimation) {
                            currentOnValueChange(targetValue)
                            currentOnValueCommit?.invoke(targetValue) ?: currentOnValueChangeFinished?.invoke()
                        }
                    },
                    onDrag = { _, dragAmount ->
                        if (currentEnabled && this === currentDragAnimation) {
                            val delta = range * (dragAmount.x / trackWidth)
                            val nextValue = if (isLtr) {
                                (targetValue + delta).coerceIn(valueRange)
                            } else {
                                (targetValue - delta).coerceIn(valueRange)
                            }
                            updateValue(nextValue)
                            currentOnValueChange(nextValue)
                        }
                    },
                )
            }

        // A replaced thumb can receive a cancellation while its old node is detached.
        // Ignore that gesture before it can submit an old chapter's value to fresh callbacks.
        currentDragAnimation = dampedDragAnimation

        LaunchedEffect(dampedDragAnimation, value) {
            if (dampedDragAnimation.targetValue != value) {
                dampedDragAnimation.updateValue(value)
            }
        }

        val progress = if (range == 0f) {
            0f
        } else {
            ((dampedDragAnimation.value - rangeStart) / range).coerceIn(0f, 1f)
        }

        Box {
            Box(
                Modifier
                    .shadow(
                        elevation = 2.dp,
                        shape = HyperShapes.Pill,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.12f),
                    )
                    .clip(HyperShapes.Pill)
                    .background(trackColor.copy(alpha = enabledAlpha))
                    .pointerInput(enabled, dampedDragAnimation) {
                        if (!enabled) return@pointerInput
                        detectTapGestures { position ->
                            if (!currentEnabled) return@detectTapGestures
                            val delta = range * (position.x / trackWidth)
                            val targetValue =
                                (if (isLtr) rangeStart + delta else rangeEnd - delta)
                                    .coerceIn(valueRange)
                            dampedDragAnimation.animateToValue(targetValue)
                            currentOnValueChange(targetValue)
                            currentOnValueCommit?.invoke(targetValue) ?: currentOnValueChangeFinished?.invoke()
                        }
                    }
                    .height(6f.dp)
                    .fillMaxWidth(),
            )
            Box(
                Modifier
                    .clip(HyperShapes.Pill)
                    .background(accentColor.copy(alpha = enabledAlpha))
                    .height(6f.dp)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val width = (constraints.maxWidth * progress).roundToInt()
                        layout(width, placeable.height) {
                            placeable.place(0, 0)
                        }
                    },
            )
        }

        // Its pointer-input modifier captures the animation instance for the gesture lifetime.
        key(dampedDragAnimation) {
            val pressProgress = dampedDragAnimation.pressProgress
            val thumbBorderColor = if (hyperColors.isDark) {
                hyperColors.hairline
            } else {
                Color.White.copy(alpha = 0.65f)
            }
            Box(
                Modifier
                    // 先应用位移让触摸热区跟随滑块，再挂接手势，最后应用缩放动画；
                    // 避免按压放大（pressedScale = 1.5f）将 pointerInput 局部 dragAmount 缩小 1.5 倍导致跟手漂移
                    .graphicsLayer {
                        translationX =
                            (-size.width / 2f + trackWidth * progress)
                                .coerceIn(-size.width / 4f, trackWidth - size.width * 3f / 4f) *
                                    if (isLtr) 1f else -1f
                    }
                    .then(if (enabled) dampedDragAnimation.modifier else Modifier)
                    .graphicsLayer {
                        alpha = enabledAlpha
                        val velocity = dampedDragAnimation.velocity / 10f
                        scaleX = dampedDragAnimation.scaleX / (1f - (velocity * 0.75f).coerceIn(-0.2f, 0.2f))
                        scaleY = dampedDragAnimation.scaleY * (1f - (velocity * 0.25f).coerceIn(-0.2f, 0.2f))
                    }
                    .shadow(
                        elevation = 6.dp,
                        shape = HyperShapes.Pill,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.14f),
                        spotColor = Color.Black.copy(alpha = 0.14f),
                    )
                    .hyperGlassSurface(
                        shape = HyperShapes.Pill,
                        backdropState = resolvedBackdrop,
                        blurRadius = (10f * (1f - pressProgress * 0.5f)).dp,
                        tintColor = thumbColor.copy(alpha = (0.94f - 0.35f * pressProgress).coerceIn(0.45f, 0.96f)),
                        fallbackColor = thumbColor,
                        borderColor = thumbBorderColor,
                    )
                    .border(width = 0.75.dp, color = thumbBorderColor, shape = HyperShapes.Pill)
                    .size(40f.dp, 24f.dp),
            )
        }
    }
}

@Composable
internal fun ToolButtonItem(
    button: ToolButtonDef,
    state: ReadBookUiState,
    colors: ReadMenuColors,
    backdrop: Any?,
    glassEnabled: Boolean,
    labelColor: Color,
    onIntent: (ReadBookIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeCount = when (button.id) {
        "replace_badge" -> state.effectiveReplaceCount
        else -> 0
    }
    var expandedMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            ReadMenuGlassButtonSurface(
                onClick = button.onClick,
                colors = colors,
                backdrop = backdrop,
                menuConfig = state.menuConfig,
                glassEnabled = glassEnabled,
                selected = button.isActive,
                onLongClick = when {
                    button.longPressMenu != null -> ({ expandedMenu = true })
                    else -> button.onLongClick
                },
                contentDescription = button.description,
            ) { tint ->
                ToolButtonContent(
                    button = button,
                    tint = tint,
                    badgeCount = badgeCount,
                )
            }
            ReadMenuLongPressDropdown(
                menu = button.longPressMenu,
                expanded = expandedMenu,
                modifier = Modifier.matchParentSize(),
                onDismissRequest = { expandedMenu = false },
                onIntent = onIntent,
            )
        }
        if (state.menuConfig.readMenuIconShowText) {
            Spacer(Modifier.height(2.dp))
            AppText(
                text = button.description,
                style = LegadoTheme.typography.labelSmall.copy(
                    shadow = menuTextShadow
                ),
                color = labelColor,
                maxLines = 1,
                modifier = Modifier.wrapContentWidth(
                    align = Alignment.CenterHorizontally,
                    unbounded = true,
                ),
            )
        }
    }
}

@Composable
private fun ToolButtonContent(
    button: ToolButtonDef,
    tint: Color,
    badgeCount: Int,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (button.customIconPath.isNullOrBlank()) {
            AppIcon(
                imageVector = button.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = tint,
            )
        } else {
            AsyncImage(
                model = button.customIconPath,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape),
            )
        }
        if (badgeCount > 0) {
            AppText(
                text = badgeCount.toString(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(
                        LegadoTheme.colorScheme.error,
                        RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                style = LegadoTheme.typography.labelSmall,
                color = LegadoTheme.colorScheme.onError,
            )
        }
    }
}

internal data class ToolButtonDef(
    val id: String,
    val icon: ImageVector,
    val description: String,
    val customIconPath: String?,
    val isActive: Boolean = false,
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)? = null,
    /** 与顶栏同一按钮保持一致的长按二级菜单。 */
    val longPressMenu: ReadMenuLongPressMenu? = null,
)

internal fun loadToolButtons(
    context: Context,
    state: ReadBookUiState,
    eyeProtectionEnabled: Boolean,
    onIntent: (ReadBookIntent) -> Unit,
): List<ToolButtonDef> {
    val customIcons = state.menuConfig.readMenuCustomIcons
    val defs = buildAllReadMenuActionDefs(
        context = context,
        state = state,
        eyeProtectionActive = eyeProtectionEnabled,
        onIntent = onIntent,
    )
    return state.menuConfig.bottomBarButtons
        .asSequence()
        .filter { it.enabled }
        .mapNotNull { defs[it.id] }
        .filter { it.applicable }
        .map { def ->
            ToolButtonDef(
                id = def.id,
                icon = def.icon,
                description = def.label,
                customIconPath = customIcons[def.id],
                isActive = def.isActive,
                onClick = def.onClick,
                onLongClick = def.onLongClick,
                longPressMenu = def.longPressMenu,
            )
        }
        .toList()
}
