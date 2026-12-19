package io.legado.app.ui.widget.components.text

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import io.legado.app.domain.model.settings.TextAnimationLevel
import io.legado.app.ui.theme.HyperSprings
import io.legado.app.ui.theme.LocalAppUiConfiguration

/**
 * 纯原生逐字符动画文本组件（支持计数滚动与物理弹簧过渡）。
 */
@Composable
fun AnimatedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val level = LocalAppUiConfiguration.current.appShell.textAnimationLevel
    Row(
        modifier = modifier.clearAndSetSemantics { this.text = AnnotatedString(text) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in text.indices) {
            val character = text[i].toString()
            AnimatedTextReplacement(
                text = character,
                level = level,
            ) { target ->
                AppText(
                    style = style,
                    color = color,
                    softWrap = softWrap,
                    text = target,
                    fontSize = fontSize,
                    fontStyle = fontStyle,
                    fontWeight = fontWeight,
                    fontFamily = fontFamily,
                    letterSpacing = letterSpacing,
                    textDecoration = textDecoration,
                    textAlign = textAlign,
                    lineHeight = lineHeight,
                    overflow = overflow,
                    maxLines = maxLines,
                    minLines = minLines,
                    onTextLayout = onTextLayout.takeIf { target == character },
                )
            }
        }
    }
}

/**
 * 纯原生整行切换动画文本组件（文本变化时执行平滑弹簧位移与淡入淡出）。
 */
@Composable
fun AnimatedTextLine(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val level = LocalAppUiConfiguration.current.appShell.textAnimationLevel
    val alignment = when (textAlign ?: style.textAlign) {
        TextAlign.Center -> Alignment.Center
        TextAlign.End -> Alignment.CenterEnd
        TextAlign.Left -> AbsoluteAlignment.CenterLeft
        TextAlign.Right -> AbsoluteAlignment.CenterRight
        else -> Alignment.CenterStart
    }
    AnimatedTextReplacement(
        text = text,
        modifier = modifier,
        level = level,
        alignment = alignment,
    ) { targetText ->
        val isCurrent = targetText == text
        Box(
            modifier = if (isCurrent) Modifier else Modifier.clearAndSetSemantics {},
            propagateMinConstraints = true,
        ) {
            AppText(
                text = targetText,
                style = style,
                color = color,
                softWrap = softWrap,
                fontSize = fontSize,
                fontStyle = fontStyle,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                letterSpacing = letterSpacing,
                textDecoration = textDecoration,
                textAlign = textAlign,
                lineHeight = lineHeight,
                overflow = overflow,
                maxLines = maxLines,
                minLines = minLines,
                onTextLayout = onTextLayout.takeIf { isCurrent },
            )
        }
    }
}

@Composable
private fun AnimatedTextReplacement(
    text: String,
    level: TextAnimationLevel,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.CenterStart,
    content: @Composable (String) -> Unit,
) {
    if (level == TextAnimationLevel.Off) {
        Box(modifier, contentAlignment = alignment) { content(text) }
        return
    }
    AnimatedContent(
        targetState = text,
        modifier = modifier,
        contentAlignment = alignment,
        transitionSpec = {
            when (level) {
                TextAnimationLevel.Slide -> {
                    slideInVertically(animationSpec = HyperSprings.tabSwitch()) { it } togetherWith
                        slideOutVertically(animationSpec = HyperSprings.tabSwitch()) { -it }
                }
                TextAnimationLevel.Subtle -> {
                    (fadeIn(HyperSprings.tabSwitch()) + slideInVertically(HyperSprings.tabSwitch()) { it / 3 })
                        .togetherWith(
                            fadeOut(HyperSprings.tabSwitch()) + slideOutVertically(HyperSprings.tabSwitch()) { -it / 3 },
                        )
                }
                TextAnimationLevel.Standard -> {
                    (
                        fadeIn(HyperSprings.tabSwitch()) +
                            slideInVertically(HyperSprings.tabSwitch()) { it / 2 } +
                            scaleIn(HyperSprings.tabSwitch(), initialScale = 0.96f)
                        ).togetherWith(
                        fadeOut(HyperSprings.tabSwitch()) +
                            slideOutVertically(HyperSprings.tabSwitch()) { -it / 2 } +
                            scaleOut(HyperSprings.tabSwitch(), targetScale = 0.96f),
                    )
                }
                TextAnimationLevel.Strong -> {
                    (
                        fadeIn(HyperSprings.tabSwitch()) +
                            slideInVertically(HyperSprings.tabSwitch()) { it } +
                            scaleIn(HyperSprings.tabSwitch(), initialScale = 0.92f)
                        ).togetherWith(
                        fadeOut(HyperSprings.tabSwitch()) +
                            slideOutVertically(HyperSprings.tabSwitch()) { -it } +
                            scaleOut(HyperSprings.tabSwitch(), targetScale = 0.92f),
                    )
                }
                TextAnimationLevel.Off -> fadeIn() togetherWith fadeOut()
            }
        },
        label = "HyperAnimatedText",
    ) { content(it) }
}

/**
 * 自适应在逐字符动画与整行动画之间切换的文本控件。
 */
@Composable
fun AdaptiveAnimatedText(
    text: String,
    useCharMode: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val content: @Composable (Boolean) -> Unit = { currentMode ->
        if (currentMode) {
            AnimatedText(
                text = text,
                color = color,
                fontSize = fontSize,
                fontStyle = fontStyle,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                letterSpacing = letterSpacing,
                textDecoration = textDecoration,
                textAlign = textAlign,
                lineHeight = lineHeight,
                overflow = overflow,
                softWrap = softWrap,
                maxLines = maxLines,
                minLines = minLines,
                onTextLayout = onTextLayout,
                style = style,
            )
        } else {
            AnimatedTextLine(
                text = text,
                color = color,
                fontSize = fontSize,
                fontStyle = fontStyle,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                letterSpacing = letterSpacing,
                textDecoration = textDecoration,
                textAlign = textAlign,
                lineHeight = lineHeight,
                overflow = overflow,
                softWrap = softWrap,
                maxLines = maxLines,
                minLines = minLines,
                onTextLayout = onTextLayout,
                style = style,
            )
        }
    }
    if (LocalAppUiConfiguration.current.appShell.textAnimationLevel == TextAnimationLevel.Off) {
        Box(modifier) { content(useCharMode) }
    } else {
        AnimatedContent(
            targetState = useCharMode,
            transitionSpec = {
                (slideInVertically(HyperSprings.tabSwitch()) { it } + fadeIn(HyperSprings.tabSwitch()))
                    .togetherWith(
                        slideOutVertically(HyperSprings.tabSwitch()) { -it } + fadeOut(HyperSprings.tabSwitch()),
                    )
            },
            label = "ModeSwitchAnimation",
            modifier = modifier,
        ) { content(it) }
    }
}
