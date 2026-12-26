package io.legado.app.ui.book.read.sheet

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
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatLineSpacing
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewHeadline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.constant.ReadTipType
import io.legado.app.ui.book.read.ConfigUpdate
import io.legado.app.ui.book.read.ReadBookIntent
import io.legado.app.ui.book.read.ReadBookStyleConfig
import io.legado.app.ui.book.read.ReadSheetConfigUiState
import io.legado.app.ui.widget.components.SectionTitle
import io.legado.app.ui.widget.components.settingItem.TinyClickableSettingItem
import io.legado.app.ui.widget.components.settingItem.TinyDropdownSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySliderSettingItem
import io.legado.app.ui.widget.components.settingItem.TinySwitchSettingItem

/**
 * 阅读设置 ·「排版」统一单页（Tab 1）。
 *
 * 将原本分散在正文排版、页边距、页眉/页脚 3 个独立路由 7 个子 Tab 的高频能力收拢为一页 3 分区滚动，
 * 拖动滑块时上方正文实时可见，消除多层跳转与嵌套 Tab 割裂感。
 */
@Composable
internal fun ReadTypographyUnifiedPage(
    config: ReadSheetConfigUiState,
    styleConfig: ReadBookStyleConfig,
    onIntent: (ReadBookIntent) -> Unit,
    onOpenFontSelect: () -> Unit,
    onOpenAdvancedTypography: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var textBold by remember(config.textBold) { mutableIntStateOf(config.textBold) }
    var letterSpacing by remember(config.letterSpacing) { mutableFloatStateOf(config.letterSpacing) }
    var lineSpacing by remember(config.lineSpacing) { mutableFloatStateOf(config.lineSpacing.toFloat()) }
    var paragraphSpacing by remember(config.paragraphSpacing) { mutableFloatStateOf(config.paragraphSpacing.toFloat()) }
    var indentCount by remember(config.paragraphIndentCount) { mutableIntStateOf(config.paragraphIndentCount) }
    var horizontalPadding by remember(config.paddingLeft) { mutableFloatStateOf(config.paddingLeft.toFloat()) }
    var verticalPadding by remember(config.paddingTop) { mutableFloatStateOf(config.paddingTop.toFloat()) }
    var activeCustomTip by remember { mutableStateOf<CustomTipTarget?>(null) }

    val tipNames = stringArrayResource(R.array.read_tip).toList()
    val tipValues = tipTypeValues

    fun clearRepeat(repeat: Int) {
        if (repeat == ReadTipType.tipNone) return
        if (config.tipHeaderLeft == repeat) {
            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TipHeaderLeft(ReadTipType.tipNone)))
        }
        if (config.tipHeaderMiddle == repeat) {
            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TipHeaderMiddle(ReadTipType.tipNone)))
        }
        if (config.tipHeaderRight == repeat) {
            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TipHeaderRight(ReadTipType.tipNone)))
        }
        if (config.tipFooterLeft == repeat) {
            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TipFooterLeft(ReadTipType.tipNone)))
        }
        if (config.tipFooterMiddle == repeat) {
            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TipFooterMiddle(ReadTipType.tipNone)))
        }
        if (config.tipFooterRight == repeat) {
            onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TipFooterRight(ReadTipType.tipNone)))
        }
    }

    fun handleTipChange(target: CustomTipTarget, value: Int) {
        if (value == ReadTipType.tipCustom) {
            activeCustomTip = target
            return
        }
        clearRepeat(value)
        val update = when (target) {
            CustomTipTarget.HEADER_LEFT -> ConfigUpdate.TipHeaderLeft(value)
            CustomTipTarget.HEADER_MIDDLE -> ConfigUpdate.TipHeaderMiddle(value)
            CustomTipTarget.HEADER_RIGHT -> ConfigUpdate.TipHeaderRight(value)
            CustomTipTarget.FOOTER_LEFT -> ConfigUpdate.TipFooterLeft(value)
            CustomTipTarget.FOOTER_MIDDLE -> ConfigUpdate.TipFooterMiddle(value)
            CustomTipTarget.FOOTER_RIGHT -> ConfigUpdate.TipFooterRight(value)
        }
        onIntent(ReadBookIntent.UpdateConfig(update))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        // 分区 1：字体与文字
        SectionTitle(title = stringResource(R.string.text_font))
        TinyClickableSettingItem(
            title = stringResource(R.string.select_font),
            imageVector = Icons.Default.TextFields,
            onClick = onOpenFontSelect,
        )
        val selectedWeight = when (textBold) {
            in 0..2 -> textBold.toString()
            else -> when {
                textBold <= 350 -> "2"
                textBold >= 600 -> "1"
                else -> "0"
            }
        }
        val weightEntries = stringArrayResource(R.array.text_font_weight)
        TinyDropdownSettingItem(
            title = stringResource(R.string.font_weight_text),
            selectedValue = selectedWeight,
            displayEntries = arrayOf(weightEntries[2], weightEntries[0], weightEntries[1]),
            entryValues = arrayOf("2", "0", "1"),
            imageVector = Icons.Default.LineWeight,
            onValueChange = {
                val parsed = it.toInt()
                textBold = parsed
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.TextBold(parsed)))
            },
        )
        val chineseConvertEntries = stringArrayResource(R.array.chinese_mode)
        TinyDropdownSettingItem(
            title = stringResource(R.string.chinese_converter),
            selectedValue = config.chineseConverterType.toString(),
            displayEntries = chineseConvertEntries,
            entryValues = arrayOf("0", "1", "2"),
            imageVector = Icons.Default.Translate,
            onValueChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ChineseConverterType(it.toInt())))
            },
        )
        TinySwitchSettingItem(
            title = stringResource(R.string.share_layout),
            checked = styleConfig.shareLayout,
            imageVector = Icons.Default.GridView,
            onCheckedChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ShareLayout(it)))
            },
        )

        // 分区 2：间距与页边距
        SectionTitle(title = "间距与页边距")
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
            title = "左右边距",
            value = horizontalPadding,
            valueRange = 0f..50f,
            steps = 49,
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalLeft,
            onValueChange = { value ->
                horizontalPadding = value
                val px = value.toInt()
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingLeft(px)))
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingRight(px)))
            },
        )
        TinySliderSettingItem(
            title = "上下边距",
            value = verticalPadding,
            valueRange = 0f..50f,
            steps = 49,
            imageVector = Icons.Default.VerticalAlignTop,
            onValueChange = { value ->
                verticalPadding = value
                val px = value.toInt()
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingTop(px)))
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.PaddingBottom(px)))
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

        // 分区 3：页眉与页脚
        SectionTitle(title = "页眉与页脚")
        val headerModesMap = headerModes(context)
        TinyDropdownSettingItem(
            title = stringResource(R.string.header),
            selectedValue = config.headerMode.toString(),
            displayEntries = headerModesMap.values.toTypedArray(),
            entryValues = headerModesMap.keys.map { it.toString() }.toTypedArray(),
            imageVector = Icons.Default.ViewHeadline,
            onValueChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.HeaderMode(it.toInt())))
            },
        )
        TinyDropdownSettingItem(
            title = "页眉左侧",
            selectedValue = config.tipHeaderLeft.toString(),
            displayEntries = tipNames.toTypedArray(),
            entryValues = tipValues.map { it.toString() }.toTypedArray(),
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalLeft,
            onValueChange = { handleTipChange(CustomTipTarget.HEADER_LEFT, it.toInt()) },
        )
        TinyDropdownSettingItem(
            title = "页眉右侧",
            selectedValue = config.tipHeaderRight.toString(),
            displayEntries = tipNames.toTypedArray(),
            entryValues = tipValues.map { it.toString() }.toTypedArray(),
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalRight,
            onValueChange = { handleTipChange(CustomTipTarget.HEADER_RIGHT, it.toInt()) },
        )
        TinySwitchSettingItem(
            title = "页眉分隔线",
            checked = config.showHeaderLine,
            imageVector = Icons.Default.Minimize,
            onCheckedChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ShowHeaderLine(it)))
            },
        )

        val footerModesMap = footerModes(context)
        TinyDropdownSettingItem(
            title = stringResource(R.string.footer),
            selectedValue = config.footerMode.toString(),
            displayEntries = footerModesMap.values.toTypedArray(),
            entryValues = footerModesMap.keys.map { it.toString() }.toTypedArray(),
            imageVector = Icons.Default.ViewAgenda,
            onValueChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.FooterMode(it.toInt())))
            },
        )
        TinyDropdownSettingItem(
            title = "页脚左侧",
            selectedValue = config.tipFooterLeft.toString(),
            displayEntries = tipNames.toTypedArray(),
            entryValues = tipValues.map { it.toString() }.toTypedArray(),
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalLeft,
            onValueChange = { handleTipChange(CustomTipTarget.FOOTER_LEFT, it.toInt()) },
        )
        TinyDropdownSettingItem(
            title = "页脚右侧",
            selectedValue = config.tipFooterRight.toString(),
            displayEntries = tipNames.toTypedArray(),
            entryValues = tipValues.map { it.toString() }.toTypedArray(),
            imageVector = Icons.AutoMirrored.Filled.AlignHorizontalRight,
            onValueChange = { handleTipChange(CustomTipTarget.FOOTER_RIGHT, it.toInt()) },
        )
        TinySwitchSettingItem(
            title = "页脚分隔线",
            checked = config.showFooterLine,
            imageVector = Icons.Default.VerticalAlignBottom,
            onCheckedChange = {
                onIntent(ReadBookIntent.UpdateConfig(ConfigUpdate.ShowFooterLine(it)))
            },
        )

        // 进阶入口收口（章节标题样式 / 独立四边边距等）
        SectionTitle(title = "精细排版")
        TinyClickableSettingItem(
            title = "标题样式与进阶排版",
            description = "章节标题字号、居中、文字颜色等",
            imageVector = Icons.Default.Tune,
            onClick = onOpenAdvancedTypography,
        )

        Spacer(Modifier.height(8.dp))
    }

    activeCustomTip?.let { target ->
        TypographyCustomTipDialog(
            target = target,
            config = config,
            onDismiss = { activeCustomTip = null },
            onIntent = onIntent,
        )
    }
}
