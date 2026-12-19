package io.legado.app.ui.widget.components.alert

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.ProvideAppDensity
import io.legado.app.ui.widget.components.button.PrimaryButton
import io.legado.app.ui.widget.components.button.SecondaryButton

/**
 * 纯原生 HyperOS 4 风格对话框。
 *
 * 采用 `HyperShapes.Sheet`（28.dp）平滑圆角与 `surfaceCard` 容器色；
 * 暗色 OLED 下叠加 0.5.dp `hairline` 微轮廓，E-Ink 模式下自动关闭窗口过渡动画。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppAlertDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    text: String? = null,
    content: (@Composable () -> Unit)? = null,
    confirmText: String = "确定",
    onConfirm: (() -> Unit)? = null,
    /** 确定按钮是否可点：表单校验未通过时置 false */
    confirmEnabled: Boolean = true,
    dismissText: String = "取消",
    onDismiss: (() -> Unit)? = null,
) {
    if (!show) return
    val hyperColors = LocalHyperColors.current
    val isEInkTheme = LocalAppUiConfiguration.current.isEInkTheme
    val shape = HyperShapes.Sheet
    val outlineModifier = when {
        isEInkTheme -> Modifier.border(1.dp, hyperColors.textPrimary, shape)
        hyperColors.isDark -> Modifier.border(0.5.dp, hyperColors.hairline, shape)
        else -> Modifier
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.then(outlineModifier),
        shape = shape,
        containerColor = hyperColors.surfaceCard,
        iconContentColor = hyperColors.brand,
        titleContentColor = hyperColors.textPrimary,
        textContentColor = hyperColors.textSecondary,
        tonalElevation = 0.dp,
        title = title?.let { { ProvideAppDensity { Text(text = it) } } },
        text = {
            DisableEInkDialogWindowEffects()
            ProvideAppDensity {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (text != null) {
                        SelectionContainer {
                            Text(
                                text = text,
                                modifier = Modifier.padding(bottom = if (content != null) 16.dp else 0.dp),
                            )
                        }
                    }
                    content?.invoke()
                }
            }
        },
        confirmButton = {
            if (onConfirm != null) {
                ProvideAppDensity {
                    PrimaryButton(
                        onClick = onConfirm,
                        enabled = confirmEnabled,
                        text = confirmText,
                    )
                }
            }
        },
        dismissButton = {
            if (onDismiss != null) {
                ProvideAppDensity {
                    SecondaryButton(
                        onClick = onDismiss,
                        text = dismissText,
                    )
                }
            }
        },
    )
}

/**
 * 专为可空数据设计的 [AppAlertDialog] 重载。
 *
 * 当 [data] 不为 null 时展示弹窗；当 [data] 变为 null 时保留最后一次有效数据，避免退出瞬间闪烁空白。
 */
@Composable
fun <T> AppAlertDialog(
    data: T?,
    onDismissRequest: () -> Unit,
    title: String? = null,
    text: String? = null,
    textProvider: @Composable (T.() -> String)? = null,
    confirmText: String = "确定",
    onConfirm: ((T) -> Unit)? = null,
    confirmEnabled: Boolean = true,
    dismissText: String = "取消",
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: (@Composable (T) -> Unit)? = null,
) {
    var cachedData by remember { mutableStateOf(data) }

    if (data != null) {
        cachedData = data
    }

    val currentData = cachedData
    if (currentData != null) {
        val currentText = text ?: textProvider?.invoke(currentData)
        var lastValidText by remember { mutableStateOf(currentText) }

        if (currentText != null) {
            lastValidText = currentText
        }

        AppAlertDialog(
            show = data != null,
            onDismissRequest = onDismissRequest,
            title = title,
            text = currentText ?: lastValidText,
            modifier = modifier,
            confirmText = confirmText,
            onConfirm = onConfirm?.let { { it(currentData) } },
            confirmEnabled = confirmEnabled,
            dismissText = dismissText,
            onDismiss = onDismiss,
            content = content?.let { { it(currentData) } },
        )
    }
}

/**
 * 全局电纸书模式下禁用 Compose Dialog / BottomSheet 宿主窗口自带的淡入淡出过渡与渐变遮罩，
 * 避免独立 Window 未继承父窗口 Recomposer 缩放而仍残留渐显动画。
 */
@Composable
internal fun DisableEInkDialogWindowEffects() {
    if (!LocalAppUiConfiguration.current.appShell.eInkGlobalMode) return
    val view = LocalView.current
    SideEffect {
        val window = generateSequence(view.parent) { it.parent }
            .filterIsInstance<DialogWindowProvider>()
            .firstOrNull()
            ?.window
            ?: return@SideEffect
        if (window.attributes.windowAnimations != 0) {
            window.setWindowAnimations(0)
        }
    }
}
