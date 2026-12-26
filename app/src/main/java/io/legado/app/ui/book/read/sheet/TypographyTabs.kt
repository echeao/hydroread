package io.legado.app.ui.book.read.sheet

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AlignHorizontalLeft
import androidx.compose.material.icons.automirrored.filled.AlignHorizontalRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.Segment
import androidx.compose.material.icons.filled.AlignHorizontalCenter
import androidx.compose.material.icons.filled.CleanHands
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatLineSpacing
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewHeadline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.constant.ReadTipType
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadSheetConfigUiState
import io.legado.app.ui.widget.components.SectionTitle
import io.legado.app.ui.widget.components.dialog.ColorPickerSheet
import io.legado.app.ui.widget.components.dialog.CustomTipDialog
import io.legado.app.ui.widget.components.settingItem.TinyClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyColorSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySliderSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySwitchSettingItem

// region Modal target sealed interface

/** Identifies which color picker to show in the typography page. */
internal sealed interface TypographyColorTarget {
    data object Text : TypographyColorTarget
}

// endregion

// region Dropdown & Slider helpers

@Composable
private fun FontWeightSetting(
    value: Int,
    onValueChange: (Int) -> Unit,
) {
    // 0 常规 / 1 粗体 / 2 细体；历史自定义字重 100..900 就近归档到三档预设。
    val selectedPreset = when (value) {
        in 0..2 -> value.toString()
        else -> when {
            value <= 350 -> "2"
            value >= 600 -> "1"
            else -> "0"
        }
    }
    val weightEntries = stringArrayResource(R.array.text_font_weight)

    TinyDropdownSettingItem(
        title = stringResource(R.string.font_weight_text),
        selectedValue = selectedPreset,
        displayEntries = arrayOf(
            weightEntries[2],
            weightEntries[0],
            weightEntries[1],
        ),
        entryValues = arrayOf("2", "0", "1"),
        imageVector = Icons.Default.LineWeight,
        onValueChange = { onValueChange(it.toInt()) },
    )
}

@Composable
private fun TipPositionDropdown(
    label: String,
    value: Int,
    tipNames: List<String>,
    tipValues: Array<Int>,
    imageVector: ImageVector? = null,
    onValueChange: (Int) -> Unit,
) {
    TinyDropdownSettingItem(
        title = label,
        selectedValue = value.toString(),
        displayEntries = tipNames.toTypedArray(),
        entryValues = tipValues.map { it.toString() }.toTypedArray(),
        imageVector = imageVector,
        onValueChange = { onValueChange(it.toInt()) },
    )
}

@Composable
private fun PaddingSliders(
    top: Float,
    bottom: Float,
    left: Float,
    right: Float,
    maxValue: Float = 200f,
    onTopChange: (Float) -> Unit,
    onBottomChange: (Float) -> Unit,
    onLeftChange: (Float) -> Unit,
    onRightChange: (Float) -> Unit,
) {
    TinySliderSettingItem(
        title = stringResource(R.string.padding_top),
        value = top,
        valueRange = 0f..maxValue,
        imageVector = Icons.Default.VerticalAlignTop,
        onValueChange = onTopChange,
    )
    TinySliderSettingItem(
        title = stringResource(R.string.padding_bottom),
        value = bottom,
        valueRange = 0f..maxValue,
        imageVector = Icons.Default.VerticalAlignBottom,
        onValueChange = onBottomChange,
    )
    TinySliderSettingItem(
        title = stringResource(R.string.padding_left),
        value = left,
        valueRange = 0f..maxValue,
        imageVector = Icons.AutoMirrored.Filled.AlignHorizontalLeft,
        onValueChange = onLeftChange,
    )
    TinySliderSettingItem(
        title = stringResource(R.string.padding_right),
        value = right,
        valueRange = 0f..maxValue,
        imageVector = Icons.AutoMirrored.Filled.AlignHorizontalRight,
        onValueChange = onRightChange,
    )
}

// endregion

// region Tab composables

@Composable
internal fun TypographyBodyTab(
    config: ReadSheetConfigUiState,
    onIntent: (ReadBookIntent) -> Unit,
    onOpenFontSelect: () -> Unit,
    onOpenColorPicker: (TypographyColorTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    var textBold by remember(config.textBold) { mutableIntStateOf(config.textBold) }
    var letterSpacing by remember(config.letterSpacing) { mutableFloatStateOf(config.letterSpacing) }
    var lineSpacing by remember(config.lineSpacing) { mutableFloatStateOf(config.lineSpacing.toFloat()) }
    var paragraphSpacing by remember(config.paragraphSpacing) { mutableFloatStateOf(config.paragraphSpacing.toFloat()) }
    var indentCount by remember(config.paragraphIndentCount) { mutableIntStateOf(config.paragraphIndentCount) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 字体组
        SectionTitle(title = stringResource(R.string.text_font))
        TinyClickableSettingItem(
            title = stringResource(R.string.select_font),
            imageVector = Icons.Default.TextFields,
            onClick = onOpenFontSelect,
        )
        FontWeightSetting(
            value = textBold,
            onValueChange = { value ->
                textBold = value
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TextBold(value)))
            },
        )
        val chineseConvertEntries = stringArrayResource(R.array.chinese_mode)
        val chineseConvertValues = remember { arrayOf("0", "1", "2") }
        TinyDropdownSettingItem(
            title = stringResource(R.string.chinese_converter),
            selectedValue = config.chineseConverterType.toString(),
            displayEntries = chineseConvertEntries,
            entryValues = chineseConvertValues,
            imageVector = Icons.Default.Translate,
            onValueChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ChineseConverterType(it.toInt())))
            },
        )
        TinyColorSettingItem(
            title = stringResource(R.string.text_color),
            colorValue = config.textColor,
            imageVector = Icons.Default.FormatColorText,
            onClick = { onOpenColorPicker(TypographyColorTarget.Text) },
        )

        // 间距组
        SectionTitle(title = stringResource(R.string.read_config_body_spacing))
        TinySliderSettingItem(
            title = stringResource(R.string.text_indent),
            value = indentCount.toFloat(),
            valueRange = 0f..4f,
            steps = 3,
            imageVector = Icons.AutoMirrored.Filled.FormatIndentIncrease,
            onValueChange = { value ->
                indentCount = value.toInt()
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ParagraphIndent("　".repeat(indentCount))))
            },
        )
        TinySliderSettingItem(
            title = stringResource(R.string.text_letter_spacing),
            value = (letterSpacing * 100) + 50,
            valueRange = 0f..100f,
            steps = 99,
            imageVector = Icons.Default.SpaceBar,
            valueFormat = { ((it - 50) / 100f).toString() },
            onValueChange = { value ->
                letterSpacing = (value - 50) / 100f
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.LetterSpacing(letterSpacing)))
            },
        )
        TinySliderSettingItem(
            title = stringResource(R.string.line_size),
            value = lineSpacing,
            valueRange = 0f..20f,
            steps = 19,
            imageVector = Icons.Default.FormatLineSpacing,
            valueFormat = { ((it - 10) / 10f).toString() },
            onValueChange = { value ->
                lineSpacing = value
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.LineSpacing(value.toInt())))
            },
        )
        TinySliderSettingItem(
            title = stringResource(R.string.paragraph_size),
            value = paragraphSpacing,
            valueRange = 0f..20f,
            steps = 19,
            imageVector = Icons.AutoMirrored.Filled.Segment,
            valueFormat = { (it / 10f).toString() },
            onValueChange = { value ->
                paragraphSpacing = value
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ParagraphSpacing(value.toInt())))
            },
        )
        TinySwitchSettingItem(
            title = stringResource(R.string.text_full_justify),
            checked = config.textFullJustify,
            imageVector = Icons.Default.FormatAlignJustify,
            onCheckedChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TextFullJustify(it)))
            },
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun TypographyTitleTab(
    config: ReadSheetConfigUiState,
    onIntent: (ReadBookIntent) -> Unit,
    sameTitleRemoved: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var titleMode by remember(config.titleMode) { mutableIntStateOf(config.titleMode) }
    var titleBold by remember(config.titleBold) { mutableIntStateOf(config.titleBold) }
    var titleTopSpacing by remember(config.titleTopSpacing) { mutableIntStateOf(config.titleTopSpacing) }
    var titleBottomSpacing by remember(config.titleBottomSpacing) { mutableIntStateOf(config.titleBottomSpacing) }
    var titleSize by remember(config.titleSize) { mutableIntStateOf(config.titleSize) }
    val titleSizeRelative = config.titleSizeRelative
    val minTitleSize = if (titleSizeRelative) 0 else 1

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 样式组
        SectionTitle(title = stringResource(R.string.style))
        TinyDropdownSettingItem(
            title = stringResource(R.string.title_position),
            selectedValue = titleMode.toString(),
            displayEntries = arrayOf(
                stringResource(R.string.title_left),
                stringResource(R.string.title_center),
                stringResource(R.string.title_hide),
            ),
            entryValues = arrayOf("0", "1", "2"),
            imageVector = Icons.Default.Title,
            onValueChange = {
                titleMode = it.toInt()
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TitleMode(titleMode)))
            },
        )
        TinySliderSettingItem(
            // 保留对历史相对/绝对模式的兼容解释，避免隐藏开关后滑块含义失配。
            title = stringResource(
                if (titleSizeRelative) R.string.title_size_offset else R.string.font_size,
            ),
            value = titleSize.coerceIn(minTitleSize, 60).toFloat(),
            valueRange = if (titleSizeRelative) 0f..60f else 1f..60f,
            steps = if (titleSizeRelative) 59 else 58,
            imageVector = Icons.Default.FormatSize,
            valueFormat = { value ->
                val size = value.toInt()
                if (titleSizeRelative && size > 0) "+${size}sp" else "${size}sp"
            },
            onValueChange = { value ->
                titleSize = value.toInt().coerceIn(minTitleSize, 60)
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TitleSize(titleSize)))
            },
        )
        FontWeightSetting(
            value = titleBold,
            onValueChange = { value ->
                titleBold = value
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TitleBold(value)))
            },
        )
        TinySwitchSettingItem(
            title = stringResource(R.string.same_title_removed),
            checked = sameTitleRemoved,
            imageVector = Icons.Default.CleanHands,
            onCheckedChange = {
                onIntent(ReadBookIntent.MenuSameTitleRemoved)
            },
        )

        // 边距组
        SectionTitle(title = stringResource(R.string.title_padding))
        TinySliderSettingItem(
            title = stringResource(R.string.title_margin_top),
            value = titleTopSpacing.toFloat(),
            valueRange = 0f..200f,
            imageVector = Icons.Default.VerticalAlignTop,
            onValueChange = { value ->
                titleTopSpacing = value.toInt()
                onIntent(
                    ReadBookIntent.UpdateConfig(
                        ConfigUpdate.TitleTopSpacing(titleTopSpacing)
                    )
                )
            },
        )
        TinySliderSettingItem(
            title = stringResource(R.string.title_margin_bottom),
            value = titleBottomSpacing.toFloat(),
            valueRange = 0f..200f,
            imageVector = Icons.Default.VerticalAlignBottom,
            onValueChange = { value ->
                titleBottomSpacing = value.toInt()
                onIntent(
                    ReadBookIntent.UpdateConfig(
                        ConfigUpdate.TitleBottomSpacing(titleBottomSpacing)
                    )
                )
            },
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun TypographyHeaderTab(
    headerMode: Int,
    headerLeft: Int,
    headerMiddle: Int,
    headerRight: Int,
    onHeaderModeChange: (Int) -> Unit,
    onTipChange: (CustomTipTarget, Int) -> Unit,
    showHeaderLine: Boolean,
    onShowHeaderLineChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val tipNames = stringArrayResource(R.array.read_tip).toList()
    val tipValues = tipTypeValues

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 内容组
        SectionTitle(title = stringResource(R.string.content))
        val headerModes = headerModes(context)
        TinyDropdownSettingItem(
            title = stringResource(R.string.header),
            selectedValue = headerMode.toString(),
            displayEntries = headerModes.values.toTypedArray(),
            entryValues = headerModes.keys.map { it.toString() }.toTypedArray(),
            imageVector = Icons.Default.ViewHeadline,
            onValueChange = { onHeaderModeChange(it.toInt()) },
        )
        TipPositionDropdown(
            label = stringResource(R.string.left),
            value = headerLeft,
            tipNames = tipNames,
            tipValues = tipValues,
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalLeft,
            onValueChange = { onTipChange(CustomTipTarget.HEADER_LEFT, it) },
        )
        TipPositionDropdown(
            label = stringResource(R.string.middle),
            value = headerMiddle,
            tipNames = tipNames,
            tipValues = tipValues,
            imageVector = Icons.Default.AlignHorizontalCenter,
            onValueChange = { onTipChange(CustomTipTarget.HEADER_MIDDLE, it) },
        )
        TipPositionDropdown(
            label = stringResource(R.string.right),
            value = headerRight,
            tipNames = tipNames,
            tipValues = tipValues,
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalRight,
            onValueChange = { onTipChange(CustomTipTarget.HEADER_RIGHT, it) },
        )

        // 分隔线组
        SectionTitle(title = stringResource(R.string.read_config_divider_line))
        TinySwitchSettingItem(
            title = stringResource(R.string.showLine),
            checked = showHeaderLine,
            imageVector = Icons.Default.Minimize,
            onCheckedChange = { onShowHeaderLineChange(it) },
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun TypographyFooterTab(
    footerMode: Int,
    footerLeft: Int,
    footerMiddle: Int,
    footerRight: Int,
    onFooterModeChange: (Int) -> Unit,
    onTipChange: (CustomTipTarget, Int) -> Unit,
    showFooterLine: Boolean,
    onShowFooterLineChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val tipNames = stringArrayResource(R.array.read_tip).toList()
    val tipValues = tipTypeValues

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 内容组
        SectionTitle(title = stringResource(R.string.content))
        val footerModes = footerModes(context)
        TinyDropdownSettingItem(
            title = stringResource(R.string.footer),
            selectedValue = footerMode.toString(),
            displayEntries = footerModes.values.toTypedArray(),
            entryValues = footerModes.keys.map { it.toString() }.toTypedArray(),
            imageVector = Icons.Default.ViewAgenda,
            onValueChange = { onFooterModeChange(it.toInt()) },
        )
        TipPositionDropdown(
            label = stringResource(R.string.left),
            value = footerLeft,
            tipNames = tipNames,
            tipValues = tipValues,
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalLeft,
            onValueChange = { onTipChange(CustomTipTarget.FOOTER_LEFT, it) },
        )
        TipPositionDropdown(
            label = stringResource(R.string.middle),
            value = footerMiddle,
            tipNames = tipNames,
            tipValues = tipValues,
            imageVector = Icons.Default.AlignHorizontalCenter,
            onValueChange = { onTipChange(CustomTipTarget.FOOTER_MIDDLE, it) },
        )
        TipPositionDropdown(
            label = stringResource(R.string.right),
            value = footerRight,
            tipNames = tipNames,
            tipValues = tipValues,
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalRight,
            onValueChange = { onTipChange(CustomTipTarget.FOOTER_RIGHT, it) },
        )

        // 分隔线组
        SectionTitle(title = stringResource(R.string.read_config_divider_line))
        TinySwitchSettingItem(
            title = stringResource(R.string.showLine),
            checked = showFooterLine,
            imageVector = Icons.Default.Minimize,
            onCheckedChange = { onShowFooterLineChange(it) },
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun TypographyMarginTab(
    config: ReadSheetConfigUiState,
    onIntent: (ReadBookIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var paddingTop by remember(config.paddingTop) { mutableFloatStateOf(config.paddingTop.toFloat()) }
    var paddingBottom by remember(config.paddingBottom) { mutableFloatStateOf(config.paddingBottom.toFloat()) }
    var paddingLeft by remember(config.paddingLeft) { mutableFloatStateOf(config.paddingLeft.toFloat()) }
    var paddingRight by remember(config.paddingRight) { mutableFloatStateOf(config.paddingRight.toFloat()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp),
    ) {
        PaddingSliders(
            top = paddingTop,
            bottom = paddingBottom,
            left = paddingLeft,
            right = paddingRight,
            onTopChange = {
                paddingTop = it
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingTop(it.toInt())))
            },
            onBottomChange = {
                paddingBottom = it
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingBottom(it.toInt())))
            },
            onLeftChange = {
                paddingLeft = it
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingLeft(it.toInt())))
            },
            onRightChange = {
                paddingRight = it
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingRight(it.toInt())))
            },
        )
        Spacer(Modifier.height(8.dp))
    }
}

// endregion

// region Hoisted modal sheet composables

@Composable
internal fun TypographyColorPickerSheet(
    target: TypographyColorTarget,
    config: ReadSheetConfigUiState,
    onDismiss: () -> Unit,
    onIntent: (ReadBookIntent) -> Unit,
) {
    val initialColor = remember(target, config) {
        when (target) {
            TypographyColorTarget.Text -> config.textColor
        }
    }

    ColorPickerSheet(
        show = true,
        initialColor = initialColor,
        onDismissRequest = onDismiss,
        onColorSelected = { color ->
            when (target) {
                TypographyColorTarget.Text ->
                    onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TextColor(color)))
            }
            onDismiss()
        },
    )
}

@Composable
internal fun TypographyCustomTipDialog(
    target: CustomTipTarget,
    config: ReadSheetConfigUiState,
    onDismiss: () -> Unit,
    onIntent: (ReadBookIntent) -> Unit,
) {
    val initialTemplate = target.customTemplateOf(config)

    CustomTipDialog(
        show = true,
        initialTemplate = initialTemplate,
        onConfirm = { template ->
            applyTipValue(target, ReadTipType.tipCustom, onIntent)
            target.applyTemplate(template, onIntent)
            onDismiss()
        },
        onDismissRequest = onDismiss,
    )
}

// endregion

// region Private helpers

private fun applyTipValue(
    target: CustomTipTarget,
    value: Int,
    onIntent: (ReadBookIntent) -> Unit,
) {
    val configUpdate = when (target) {
        CustomTipTarget.HEADER_LEFT -> ConfigUpdate.TipHeaderLeft(value)
        CustomTipTarget.HEADER_MIDDLE -> ConfigUpdate.TipHeaderMiddle(value)
        CustomTipTarget.HEADER_RIGHT -> ConfigUpdate.TipHeaderRight(value)
        CustomTipTarget.FOOTER_LEFT -> ConfigUpdate.TipFooterLeft(value)
        CustomTipTarget.FOOTER_MIDDLE -> ConfigUpdate.TipFooterMiddle(value)
        CustomTipTarget.FOOTER_RIGHT -> ConfigUpdate.TipFooterRight(value)
    }
    onIntent(ReadBookIntent.UpdateConfig(configUpdate))
}

// endregion

/**
 * 页眉页脚每个位置的可选项取值。**顺序必须与 `R.array.read_tip` 一致**——
 * 下拉项的显示名从那个数组取、取值从这里取，两者按下标配对。
 *
 * 放在唯一消费方旁边而不是 `ReadBookConfig` 里：它是静态选项表，不是配置状态，
 * 留在那个全局 object 上会让「弹层不得直读 ReadBookConfig」的护栏被迫开白名单。
 */
internal val tipTypeValues = with(ReadTipType) {
    arrayOf(
        tipNone, tipBookName, tipChapterTitle, tipChapterTitleArrow, tipChapterTitleArrowClassic,
        tipTime, tipBattery, tipBatteryClassic, tipBatteryInside, tipBatteryIcon,
        tipBatteryPercentage, tipPage, tipTotalProgress, tipTotalProgress1, tipPageAndTotal,
        tipTimeBattery, tipTimeBatteryClassic, tipTimeBatteryPercentage, tipWholeBookPage,
        tipWholeBookPageAndProgress, tipCustom
    )
}

internal fun headerModes(context: Context): LinkedHashMap<Int, String> = linkedMapOf(
    Pair(0, context.getString(R.string.hide_when_status_bar_show)),
    Pair(1, context.getString(R.string.show)),
    Pair(2, context.getString(R.string.hide))
)

internal fun footerModes(context: Context): LinkedHashMap<Int, String> = linkedMapOf(
    Pair(0, context.getString(R.string.show)),
    Pair(1, context.getString(R.string.hide))
)
