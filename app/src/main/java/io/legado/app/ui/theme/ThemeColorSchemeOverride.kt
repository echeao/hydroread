package io.legado.app.ui.theme

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

/** 将 Material 3 [ColorScheme] 转换为 [LegadoColorScheme]。 */
fun ColorScheme.toLegadoColorScheme(
    customBgColor: Color = background,
    customFontColor: Color = onSurface,
    surfaceInput: Color = surfaceVariant,
): LegadoColorScheme {
    return LegadoColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = customBgColor,
        onBackground = customFontColor,
        surface = surface,
        onSurface = customFontColor,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = Color.Transparent,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
        primaryFixed = primaryFixed,
        primaryFixedDim = primaryFixedDim,
        onPrimaryFixed = onPrimaryFixed,
        onPrimaryFixedVariant = onPrimaryFixedVariant,
        secondaryFixed = secondaryFixed,
        secondaryFixedDim = secondaryFixedDim,
        onSecondaryFixed = onSecondaryFixed,
        onSecondaryFixedVariant = onSecondaryFixedVariant,
        tertiaryFixed = tertiaryFixed,
        tertiaryFixedDim = tertiaryFixedDim,
        onTertiaryFixed = onTertiaryFixed,
        onTertiaryFixedVariant = onTertiaryFixedVariant,
        cardContainer = surfaceContainer,
        onCardContainer = customFontColor,
        // onSheetContent 语义为 BottomSheet 内部次级控件的容器底色，统一使用 surfaceVariant 避免与前景文字撞色
        onSheetContent = surfaceVariant,
        cardPrimaryContainer = primaryContainer,
        surfaceInput = if (surfaceInput == Color.Unspecified) surfaceVariant else surfaceInput,
    )
}

/** 为局部页面（如书籍详情跟随封面色、听书播放器）提供纯原生配色覆盖。 */
@Composable
fun ProvideColorSchemeOverride(
    colorScheme: ColorScheme,
    seedColor: Color = colorScheme.primary,
    overrideIsDark: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val baseThemeMode = LocalLegadoThemeColors.current
    val resolvedIsDark = overrideIsDark ?: baseThemeMode.isDark
    val legadoColorScheme = remember(colorScheme) {
        colorScheme.toLegadoColorScheme()
    }
    val overrideThemeMode = remember(baseThemeMode, colorScheme, seedColor, resolvedIsDark) {
        baseThemeMode.copy(
            colorScheme = colorScheme,
            seedColor = seedColor,
            isDark = resolvedIsDark,
        )
    }
    val overrideState = remember(colorScheme, seedColor, resolvedIsDark) {
        ThemeOverrideState(
            seedColor = seedColor,
            colorScheme = colorScheme,
            isDark = resolvedIsDark,
        )
    }

    CompositionLocalProvider(
        LocalLegadoThemeColors provides overrideThemeMode,
        LocalLegadoColorScheme provides legadoColorScheme,
        LocalThemeOverride provides overrideState,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MaterialTheme.typography,
            shapes = MaterialTheme.shapes,
            content = content,
        )
    }
}

/** 平滑过渡整个 [ColorScheme]，用于封面取色页面切换。 */
@Composable
fun ColorScheme.animateColorSchemeAsState(
    animationSpec: FiniteAnimationSpec<Color> = tween(
        durationMillis = 480,
        easing = FastOutSlowInEasing,
    ),
): ColorScheme {
    val transition = updateTransition(
        targetState = this,
        label = "theme_color_scheme_transition",
    )

    @Composable
    fun animateColor(label: String, color: ColorScheme.() -> Color): Color {
        return transition.animateColor(
            transitionSpec = { animationSpec },
            label = label,
        ) { scheme ->
            scheme.color()
        }.value
    }

    return copy(
        primary = animateColor("scheme-primary") { primary },
        onPrimary = animateColor("scheme-onPrimary") { onPrimary },
        primaryContainer = animateColor("scheme-primaryContainer") { primaryContainer },
        onPrimaryContainer = animateColor("scheme-onPrimaryContainer") { onPrimaryContainer },
        secondary = animateColor("scheme-secondary") { secondary },
        onSecondary = animateColor("scheme-onSecondary") { onSecondary },
        secondaryContainer = animateColor("scheme-secondaryContainer") { secondaryContainer },
        onSecondaryContainer = animateColor("scheme-onSecondaryContainer") { onSecondaryContainer },
        background = animateColor("scheme-background") { background },
        onBackground = animateColor("scheme-onBackground") { onBackground },
        surface = animateColor("scheme-surface") { surface },
        onSurface = animateColor("scheme-onSurface") { onSurface },
        surfaceVariant = animateColor("scheme-surfaceVariant") { surfaceVariant },
        onSurfaceVariant = animateColor("scheme-onSurfaceVariant") { onSurfaceVariant },
        surfaceContainer = animateColor("scheme-surfaceContainer") { surfaceContainer },
        surfaceContainerLow = animateColor("scheme-surfaceContainerLow") { surfaceContainerLow },
        surfaceContainerHigh = animateColor("scheme-surfaceContainerHigh") { surfaceContainerHigh },
        outlineVariant = animateColor("scheme-outlineVariant") { outlineVariant },
    )
}
