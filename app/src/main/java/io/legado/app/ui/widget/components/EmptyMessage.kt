package io.legado.app.ui.widget.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.button.series.SmallTonalButton
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.progressIndicator.AppContainedLoadingIndicator
import io.legado.app.ui.widget.components.text.AnimatedTextLine

/**
 * 全仓统一的 HyperOS 4 家族化空态引导卡组件。
 *
 * 保留既有参数签名向后兼容全仓 45+ 调用方；内部将历史随机颜文字升级为
 * 温润纸书/深炭 G2 圆角卡片 + 品牌色圆底矢量图标 + 清晰居中提示文案。
 */
@Composable
fun EmptyMessage(
    message: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    buttonText: String? = null,
    buttonImageVector: ImageVector = AppIcons.Search,
    onButtonClick: (() -> Unit)? = null,
    faces: List<String> = emptyList(),
    faceTextSize: TextUnit = 32.sp,
    onFaceClick: (() -> Unit)? = null
) {
    val hyperColors = LocalHyperColors.current
    val primaryColor = LegadoTheme.colorScheme.primary

    Box(
        modifier = modifier
            .wrapContentSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 240.dp, max = 360.dp)
                .fillMaxWidth()
                .clip(HyperShapes.Sheet)
                .background(hyperColors.surfaceCard)
                .then(
                    if (hyperColors.isDark) {
                        Modifier.border(0.5.dp, hyperColors.hairline, HyperShapes.Sheet)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedContent(
                targetState = isLoading,
                label = "LoadingStateAnimation",
            ) { loading ->
                if (loading) {
                    AppContainedLoadingIndicator()
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.14f))
                            .then(
                                if (onFaceClick != null) {
                                    Modifier.clickable(onClick = onFaceClick)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            imageVector = Icons.Outlined.Inbox,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            AnimatedTextLine(
                text = message,
                style = LegadoTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = hyperColors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 3,
                softWrap = true,
                modifier = Modifier.widthIn(max = 260.dp),
            )

            if (buttonText != null && onButtonClick != null) {
                Spacer(modifier = Modifier.height(4.dp))
                SmallTonalButton(
                    onClick = onButtonClick,
                    text = buttonText,
                    icon = buttonImageVector,
                )
            }
        }
    }
}

@Composable
fun EmptyMessage(
    @StringRes messageResId: Int,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    buttonText: String? = null,
    buttonImageVector: ImageVector = AppIcons.Search,
    onButtonClick: (() -> Unit)? = null,
    faces: List<String> = emptyList(),
    faceTextSize: TextUnit = 32.sp,
    onFaceClick: (() -> Unit)? = null
) {
    val message = stringResource(id = messageResId)
    EmptyMessage(
        message = message,
        modifier = modifier,
        isLoading = isLoading,
        buttonText = buttonText,
        buttonImageVector = buttonImageVector,
        onButtonClick = onButtonClick,
        faces = faces,
        faceTextSize = faceTextSize,
        onFaceClick = onFaceClick,
    )
}
