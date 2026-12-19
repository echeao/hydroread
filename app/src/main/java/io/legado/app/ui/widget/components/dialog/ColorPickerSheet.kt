package io.legado.app.ui.widget.components.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.AppSlider
import io.legado.app.ui.widget.components.AppTextField
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.components.modalBottomSheet.SheetAction
import io.legado.app.ui.widget.components.text.AppText
import io.legado.app.utils.isHex

/**
 * 纯原生 HyperOS 4 风格取色抽屉面板。
 *
 * 内置 8×12 HSV 精选网格色盘、透明度调节滑块与 HEX 颜色值双向同步输入框。
 *
 * @param windowPresentation 调用点位于独立窗口（如划词浮层 Popup）时置 true，强制使用独立窗口呈现
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerSheet(
    show: Boolean,
    initialColor: Int,
    onDismissRequest: () -> Unit,
    onColorSelected: (Int) -> Unit,
    windowPresentation: Boolean = false,
) {
    val hyperColors = LocalHyperColors.current
    var currentColor by remember { mutableStateOf(Color(initialColor)) }
    var hexInput by remember { mutableStateOf(initialColor.asHexColorString()) }
    var isHexInputError by remember { mutableStateOf(false) }

    LaunchedEffect(show, initialColor) {
        if (show) {
            currentColor = Color(initialColor)
            hexInput = initialColor.asHexColorString()
            isHexInputError = false
        }
    }

    val parsedHexColor = parseHexColor(hexInput)

    AppModalBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        windowPresentation = windowPresentation,
        title = stringResource(R.string.select_color),
        startSheetAction = SheetAction(
            onClick = {
                currentColor = Color.Transparent
                hexInput = "#00000000"
                isHexInputError = false
            },
            icon = Icons.Default.Restore,
            contentDescription = stringResource(R.string.reset),
        ),
        endSheetAction = SheetAction(
            onClick = {
                onColorSelected(currentColor.toArgb())
                onDismissRequest()
            },
            icon = Icons.Default.Save,
            enabled = parsedHexColor != null && !isHexInputError,
            contentDescription = stringResource(R.string.action_save),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NativeColorPaletteGrid(
                selectedColor = currentColor,
                onColorSelected = { color ->
                    val withAlpha = color.copy(alpha = if (currentColor.alpha == 0f) 1f else currentColor.alpha)
                    currentColor = withAlpha
                    hexInput = withAlpha.toArgb().asHexColorString()
                    isHexInputError = false
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 透明度调节条
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppText(
                    text = "A ${(currentColor.alpha * 100).toInt()}%",
                    color = hyperColors.textSecondary,
                    modifier = Modifier.width(56.dp),
                )
                AppSlider(
                    value = currentColor.alpha,
                    onValueChange = { alpha ->
                        val updated = currentColor.copy(alpha = alpha)
                        currentColor = updated
                        hexInput = updated.toArgb().asHexColorString()
                        isHexInputError = false
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(HyperShapes.Small)
                        .background(currentColor)
                        .border(1.dp, hyperColors.hairline, HyperShapes.Small),
                )
                Spacer(modifier = Modifier.width(12.dp))
                AppTextField(
                    value = hexInput,
                    onValueChange = { value ->
                        hexInput = normalizeHexInput(value)
                        val parsedColor = parseHexColor(hexInput)
                        if (parsedColor != null) {
                            currentColor = Color(parsedColor)
                            isHexInputError = false
                        } else {
                            isHexInputError = hexInput.isNotBlank()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.color_value),
                    singleLine = true,
                    isError = isHexInputError,
                    backgroundColor = hyperColors.surfaceSubtle,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done,
                    ),
                )
            }
        }
    }
}

/**
 * 纯原生 8×12 精选色盘（第 1 行为灰度阶梯，第 2~8 行为 12 色相的明度/饱和度矩阵）。
 */
@Composable
private fun NativeColorPaletteGrid(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    val paletteRows = remember { buildNativeColorPalette(rows = 8, columns = 12) }
    val selectedRgb = selectedColor.toArgb() and 0x00FFFFFF

    Column(
        modifier = modifier
            .clip(HyperShapes.Medium)
            .border(0.5.dp, hyperColors.hairline, HyperShapes.Medium),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        paletteRows.forEach { rowColors ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowColors.forEach { swatch ->
                    val isSelected = (swatch.toArgb() and 0x00FFFFFF) == selectedRgb && selectedColor.alpha > 0f
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(swatch)
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, Color.White)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable {
                                HyperHaptics.tick(view)
                                onColorSelected(swatch)
                            },
                    )
                }
            }
        }
    }
}

private fun buildNativeColorPalette(rows: Int, columns: Int): List<List<Color>> {
    val result = ArrayList<List<Color>>(rows)
    // 第一行：纯白到纯黑的 12 级中性灰阶
    val grayRow = List(columns) { col ->
        val v = 1f - col.toFloat() / (columns - 1).coerceAtLeast(1)
        Color(v, v, v, 1f)
    }
    result.add(grayRow)

    // 其余行：12 个均匀色相，纵向从高明度浅色过渡到深沉暗色
    val colorRows = (rows - 1).coerceAtLeast(1)
    for (r in 0 until colorRows) {
        val t = r.toFloat() / (colorRows - 1).coerceAtLeast(1)
        val saturation = if (t < 0.5f) 0.25f + t * 1.4f else 0.95f
        val value = if (t < 0.5f) 0.98f else 0.98f - (t - 0.5f) * 1.25f
        val row = List(columns) { col ->
            val hue = (col.toFloat() / columns) * 360f
            Color.hsv(hue = hue, saturation = saturation.coerceIn(0f, 1f), value = value.coerceIn(0.2f, 1f))
        }
        result.add(row)
    }
    return result
}

private fun normalizeHexInput(input: String): String {
    val trimmed = input.trim().uppercase()
    return if (trimmed.startsWith("#")) {
        "#${trimmed.removePrefix("#")}"
    } else {
        trimmed
    }
}

private fun parseHexColor(input: String): Int? {
    val hex = input.trim().removePrefix("#")
    if (hex.length !in setOf(6, 8) || !hex.isHex()) return null
    val argb = if (hex.length == 6) "FF$hex" else hex
    return argb.toLong(16).toInt()
}

private fun Int.asHexColorString(): String =
    "#${Integer.toHexString(this).uppercase().padStart(8, '0')}"
