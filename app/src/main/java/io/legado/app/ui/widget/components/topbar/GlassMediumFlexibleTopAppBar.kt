package io.legado.app.ui.widget.components.topbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface
import io.legado.app.ui.widget.components.GlassDefaults
import io.legado.app.ui.widget.components.text.AdaptiveAnimatedText
import io.legado.app.ui.widget.components.text.AnimatedTextLine

/**
 * 氢阅读可变高度毛玻璃顶栏（HyperOS 4 纯原生 Material 3 实现）。
 *
 * - 支持大标题折叠（[MediumFlexibleTopAppBar]）与标准紧凑顶栏（[TopAppBar]）自动切换；
 * - 背景采用家族 [hyperGlassSurface] 实时毛玻璃，暗色模式使用 `surfaceCard` 半透面 + `hairline` 微线；
 * - 完整保留全部对外参数签名与 [bottomContent] 扩展槽。
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun GlassMediumFlexibleTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    useCharMode: Boolean = false,
    subtitle: String? = null,
    scrollBehavior: GlassTopAppBarScrollBehavior? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    isContentScrolled: Boolean? = null,
    compactMiuixActions: Boolean = false,
    bottomContent: @Composable (ColumnScope.() -> Unit)? = null,
) {
    val configuration = LocalAppUiConfiguration.current
    val themeSettings = configuration.theme
    val hyperColors = LocalHyperColors.current
    val subtitleText = subtitle?.takeIf { it.isNotBlank() }

    val m3State = (scrollBehavior as? M3GlassScrollBehavior)?.m3Behavior?.state
    if (navigationIcon == null && m3State != null) {
        // 固定 52dp 一级 Tab 顶栏不会挂载 M3 MediumFlexibleTopAppBar，
        // 必须主动将 heightOffsetLimit 锁为 0f，避免 ExitUntilCollapsedScrollBehavior 的 onPreScroll 吞噬全部上滑手势
        SideEffect {
            if (m3State.heightOffsetLimit != 0f) {
                m3State.heightOffsetLimit = 0f
            }
            if (m3State.heightOffset != 0f) {
                m3State.heightOffset = 0f
            }
        }
    }
    val fraction = if (navigationIcon == null && m3State != null) {
        m3State.overlappedFraction.coerceIn(0f, 1f)
    } else {
        scrollBehavior?.collapsedFraction ?: 0f
    }
    val topBarOpacity = (themeSettings.topBarOpacity.coerceIn(0, 100)) / 100f
    val glassBase = hyperColors.surfaceBase

    // HyperOS 4 纯正顶栏光学材质：
    // - 未滚动时与画布 surfaceBase 100% 融为一体，杜绝无谓脏雾；
    // - 列表滚入顶栏下方后，采用 18dp 细腻模糊 + 高纯度垂直磨砂染色（顶 0.97 -> 底 0.85），
    //   并随滚动淡入 1px 底部 hairline 微晶收口线，彻底消除脏黑污斑与生硬刀切感。
    val topAlpha = ((1f - 0.03f * fraction) * topBarOpacity).coerceIn(0.88f, 1f)
    val midTarget = if (hyperColors.isDark) 0.90f else 0.92f
    val midAlpha = ((1f - (1f - midTarget) * fraction) * topBarOpacity).coerceIn(0.82f, 1f)
    val bottomTarget = if (hyperColors.isDark) 0.84f else 0.86f
    val bottomAlpha = ((1f - (1f - bottomTarget) * fraction) * topBarOpacity).coerceIn(0.78f, 1f)
    val frostedBrush = remember(glassBase, topAlpha, midAlpha, bottomAlpha) {
        Brush.verticalGradient(
            0.0f to glassBase.copy(alpha = topAlpha),
            0.55f to glassBase.copy(alpha = midAlpha),
            1.0f to glassBase.copy(alpha = bottomAlpha),
        )
    }
    val bottomHairline = hyperColors.hairline.copy(
        alpha = (hyperColors.hairline.alpha * fraction).coerceIn(0f, 1f),
    )

    val finalModifier = if (configuration.isEInkTheme || fraction <= 0.01f) {
        modifier.background(glassBase)
    } else {
        modifier.hyperGlassSurface(
            shape = RectangleShape,
            blurRadius = 18.dp,
            tintBrush = frostedBrush,
            fallbackColor = glassBase.copy(alpha = 0.96f),
            borderColor = Color.Transparent,
            bottomBorderColor = bottomHairline,
        )
    }

    val transparentColors = TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
    )

    Column(modifier = finalModifier) {
        if (navigationIcon == null) {
            // HyperOS 4 一级 Tab 0px 中轴对齐协议：无返回按钮时渲染单行 48dp 大标题栏，
            // 左侧大标题与右侧 40dp 按钮/胶囊严格处于同一水平中轴线，彻底消除顶部 48dp 空白荒漠
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(52.dp)
                    .padding(start = 16.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveAnimatedText(
                        text = title,
                        useCharMode = useCharMode,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp,
                        ),
                        color = hyperColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    subtitleText?.let { text ->
                        Spacer(modifier = Modifier.width(8.dp))
                        AnimatedTextLine(
                            text = text,
                            style = MaterialTheme.typography.labelMedium,
                            color = hyperColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                TopBarActionsRow { actions() }
            }
        } else if (themeSettings.useFlexibleTopAppBar) {
            MediumFlexibleTopAppBar(
                modifier = Modifier,
                title = {
                    AdaptiveAnimatedText(
                        text = title,
                        useCharMode = useCharMode,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                subtitle = subtitleText?.let { text ->
                    { AnimatedTextLine(text = text) }
                },
                navigationIcon = navigationIcon ?: {},
                actions = {
                    Box(modifier = Modifier.padding(end = 12.dp)) {
                        TopBarActionsRow { actions() }
                    }
                },
                scrollBehavior = (scrollBehavior as? M3GlassScrollBehavior)?.m3Behavior,
                colors = transparentColors,
            )
        } else {
            TopAppBar(
                modifier = Modifier,
                title = {
                    Column {
                        AdaptiveAnimatedText(
                            text = title,
                            useCharMode = useCharMode,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        subtitleText?.let { text ->
                            AnimatedTextLine(
                                text = text,
                                style = MaterialTheme.typography.labelSmall,
                                color = hyperColors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                navigationIcon = navigationIcon ?: {},
                actions = {
                    Box(modifier = Modifier.padding(end = 12.dp)) {
                        TopBarActionsRow { actions() }
                    }
                },
                scrollBehavior = (scrollBehavior as? M3GlassScrollBehavior)?.m3Behavior,
                colors = transparentColors,
            )
        }
        bottomContent?.invoke(this)
    }
}

/**
 * 顶栏默认配色与滚动行为工厂（HyperOS 4 纯原生实现）。
 */
object GlassTopAppBarDefaults {

    /** 兼容历史方法名：返回家族语义毛玻璃顶栏背景色。 */
    @Composable
    fun getMiuixAppBarColor(): Color = containerColor()

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun defaultScrollBehavior(): GlassTopAppBarScrollBehavior {
        val configuration = LocalAppUiConfiguration.current
        return if (configuration.theme.useFlexibleTopAppBar) {
            val m3Behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
            remember(m3Behavior) { M3GlassScrollBehavior(m3Behavior) }
        } else {
            val m3Behavior = TopAppBarDefaults.pinnedScrollBehavior()
            remember(m3Behavior) { M3GlassScrollBehavior(m3Behavior) }
        }
    }

    @Composable
    fun glassColors(): TopAppBarColors {
        return TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor(),
            scrolledContainerColor = scrolledContainerColor(),
        )
    }

    @Composable
    fun containerColor(): Color {
        val hyperColors = LocalHyperColors.current
        val baseColor = GlassDefaults.secondaryColorOr { hyperColors.surfaceBase }
        return applyTopBarOpacity(baseColor)
    }

    @Composable
    fun scrolledContainerColor(): Color {
        val hyperColors = LocalHyperColors.current
        val baseColor = GlassDefaults.secondaryColorOr { hyperColors.surfaceBase }
        val glassColor = GlassDefaults.glassColor(
            noBlurColor = baseColor,
            blurAlpha = if (hyperColors.isDark) 0.86f else 0.88f,
        )
        return applyTopBarOpacity(glassColor)
    }

    @Composable
    fun controlContainerColor(): Color {
        val hyperColors = LocalHyperColors.current
        val baseColor = GlassDefaults.glassColor(
            noBlurColor = hyperColors.surfaceSubtle,
            blurAlpha = GlassDefaults.DefaultBlurAlpha,
        )
        return applyTopBarOpacity(baseColor)
    }

    @Composable
    private fun applyTopBarOpacity(color: Color): Color {
        val opacity = (LocalAppUiConfiguration.current.theme.topBarOpacity.coerceIn(0, 100)) / 100f
        return color.copy(alpha = (color.alpha * opacity).coerceIn(0f, 1f))
    }
}
