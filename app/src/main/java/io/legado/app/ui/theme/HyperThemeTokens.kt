package io.legado.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 氢阅读（HydroRead）HyperOS 4 家族化预设主题色盘。
 *
 * 严格遵循家族设计规范：
 * - 浅色模式采用“明度分层替代生硬描边”，默认推荐使用极具纸书温润呼吸感的「浅色暖纸（WARM_PAPER）」；
 * - 其余 7 套色盘与家族产品线（柴米记账、SnippetStudio）保持像素级一致的色值；
 * - 暗色模式统一锁定 OLED 纯黑画布（#000000）+ 温润深炭卡片（#18181A）+ 0.5dp 中性微轮廓（#14FFFFFF）。
 */
enum class HyperThemePalette(
    val id: String,
    val displayName: String,
    val brandLight: Color,
    val brandContainerLight: Color,
    val surfaceBaseLight: Color,
    val surfaceCardLight: Color,
    val surfaceSubtleLight: Color,
    val ambientGlowLight: Color,
    val hairlineLight: Color,
    val brandDark: Color,
    val brandContainerDark: Color,
    val ambientGlowDark: Color,
) {
    /** 默认推荐：浅色暖纸（HyperNote 温润纸书基底） */
    WARM_PAPER(
        id = "warm_paper",
        displayName = "暖纸素笺",
        brandLight = Color(0xFFC46D4E),
        brandContainerLight = Color(0xFFF6E6DE),
        surfaceBaseLight = Color(0xFFF7F6F2),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFEFEEE9),
        ambientGlowLight = Color.Transparent,
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFFE08D6E),
        brandContainerDark = Color(0xFF36221B),
        ambientGlowDark = Color.Transparent,
    ),

    /** 极简纯白：真正纯白画布 + 极浅灰卡片 + 炭黑强调色 + 零染色环境光 */
    PURE_WHITE(
        id = "pure_white",
        displayName = "极简纯白",
        brandLight = Color(0xFF18181B),
        brandContainerLight = Color(0xFFEBEBEF),
        surfaceBaseLight = Color(0xFFFFFFFF),
        surfaceCardLight = Color(0xFFF6F6F8),
        surfaceSubtleLight = Color(0xFFECECF0),
        ambientGlowLight = Color.Transparent,
        hairlineLight = Color(0x12000000),
        brandDark = Color(0xFFF5F5F7),
        brandContainerDark = Color(0xFF27272A),
        ambientGlowDark = Color.Transparent,
    ),

    /** 柴米陶土：家族经典暖瓷陶土色盘 */
    TERRACOTTA(
        id = "terracotta",
        displayName = "柴米陶土",
        brandLight = Color(0xFFC46D4E),
        brandContainerLight = Color(0xFFF6E6DE),
        surfaceBaseLight = Color(0xFFF5F5F7),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFEEEEF0),
        ambientGlowLight = Color(0x4CECC3B2),
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFFE08D6E),
        brandContainerDark = Color(0xFF36221B),
        ambientGlowDark = Color(0x335B3527),
    ),

    /** 海盐雾蓝 */
    SEA_SALT(
        id = "sea_salt",
        displayName = "海盐雾蓝",
        brandLight = Color(0xFF3B78A8),
        brandContainerLight = Color(0xFFE2EEF8),
        surfaceBaseLight = Color(0xFFF3F6FA),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFE9EFF5),
        ambientGlowLight = Color(0x4CB9D7F0),
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFF6BA6D6),
        brandContainerDark = Color(0xFF1B2B3A),
        ambientGlowDark = Color(0x33203A52),
    ),

    /** 松间竹青 */
    BAMBOO(
        id = "bamboo",
        displayName = "松间竹青",
        brandLight = Color(0xFF3E8463),
        brandContainerLight = Color(0xFFE0F2E8),
        surfaceBaseLight = Color(0xFFF2F7F4),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFE6EFEA),
        ambientGlowLight = Color(0x4AB8DFC9),
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFF6EC197),
        brandContainerDark = Color(0xFF162820),
        ambientGlowDark = Color(0x331B3B2B),
    ),

    /** 樱落绯粉 */
    SAKURA(
        id = "sakura",
        displayName = "樱落绯粉",
        brandLight = Color(0xFFC86D85),
        brandContainerLight = Color(0xFFF8E5EB),
        surfaceBaseLight = Color(0xFFFAF4F6),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFF2E8EC),
        ambientGlowLight = Color(0x4CF2C8D5),
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFFE58FA6),
        brandContainerDark = Color(0xFF381E26),
        ambientGlowDark = Color(0x334D2230),
    ),

    /** 暮山紫藤 */
    WISTERIA(
        id = "wisteria",
        displayName = "暮山紫藤",
        brandLight = Color(0xFF7460A8),
        brandContainerLight = Color(0xFFECE6F8),
        surfaceBaseLight = Color(0xFFF6F4FA),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFECE8F4),
        ambientGlowLight = Color(0x4CD4C8EE),
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFFA28FD6),
        brandContainerDark = Color(0xFF28203A),
        ambientGlowDark = Color(0x33352852),
    ),

    /** 曜石琥珀 */
    AMBER(
        id = "amber",
        displayName = "曜石琥珀",
        brandLight = Color(0xFFB58238),
        brandContainerLight = Color(0xFFF7EEDB),
        surfaceBaseLight = Color(0xFFF8F5EE),
        surfaceCardLight = Color(0xFFFFFFFF),
        surfaceSubtleLight = Color(0xFFEFEAE0),
        ambientGlowLight = Color(0x52EEDAB4),
        hairlineLight = Color(0x0D000000),
        brandDark = Color(0xFFE2C185),
        brandContainerDark = Color(0xFF2E2416),
        ambientGlowDark = Color(0x33463419),
    );

    companion object {
        /** 按持久化字符串解析主题色盘，未知或旧版历史值安全回退为「暖纸素笺」。 */
        fun fromId(id: String?): HyperThemePalette =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: WARM_PAPER
    }
}

/**
 * HyperOS 4 家族语义色彩 Token 集合。
 *
 * 所有页面与组件禁止硬编码冷灰（如 0xFFEDEDEF），统一经由 [LocalHyperColors] 消费。
 */
@Immutable
data class HyperColors(
    val palette: HyperThemePalette,
    val isDark: Boolean,
    val brand: Color,
    val onBrand: Color,
    val brandContainer: Color,
    val onBrandContainer: Color,
    val surfaceBase: Color,
    val surfaceCard: Color,
    val surfaceSubtle: Color,
    val ambientGlow: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    // 语义状态色：跨所有主题色盘严格锁定，确保高辨识度不漂移
    val danger: Color,
    val dangerContainer: Color,
    val success: Color,
    val successContainer: Color,
    val accentGold: Color,
    val accentGoldContainer: Color,
)

/** 根据色盘与深浅状态生成稳定的 [HyperColors] 实例。 */
@Stable
fun resolveHyperColors(
    palette: HyperThemePalette,
    isDark: Boolean,
): HyperColors {
    return if (isDark) {
        HyperColors(
            palette = palette,
            isDark = true,
            brand = palette.brandDark,
            onBrand = if (palette == HyperThemePalette.PURE_WHITE) Color(0xFF18181B) else Color(0xFF0A0A0C),
            brandContainer = palette.brandContainerDark,
            onBrandContainer = Color(0xFFF5F5F7),
            surfaceBase = Color(0xFF000000), // OLED 严格纯黑
            surfaceCard = Color(0xFF18181A),
            surfaceSubtle = Color(0xFF222225),
            ambientGlow = palette.ambientGlowDark,
            hairline = Color(0x14FFFFFF),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFFA1A1AA),
            textTertiary = Color(0xFF71717A),
            danger = Color(0xFFEC847C),
            dangerContainer = Color(0xFF2C1B1B),
            success = Color(0xFF6EC197),
            successContainer = Color(0xFF162820),
            accentGold = Color(0xFFE2C185),
            accentGoldContainer = Color(0xFF29241B),
        )
    } else {
        HyperColors(
            palette = palette,
            isDark = false,
            brand = palette.brandLight,
            onBrand = Color(0xFFFFFFFF),
            brandContainer = palette.brandContainerLight,
            onBrandContainer = Color(0xFF18181B),
            surfaceBase = palette.surfaceBaseLight,
            surfaceCard = palette.surfaceCardLight,
            surfaceSubtle = palette.surfaceSubtleLight,
            ambientGlow = palette.ambientGlowLight,
            hairline = palette.hairlineLight,
            textPrimary = Color(0xFF18181B),
            textSecondary = Color(0xFF636369),
            textTertiary = Color(0xFF98989F),
            danger = Color(0xFFC85A53),
            dangerContainer = Color(0xFFFBECEB),
            success = Color(0xFF3E8463),
            successContainer = Color(0xFFE6F4EC),
            accentGold = Color(0xFFC79B50),
            accentGoldContainer = Color(0xFFF8F0E0),
        )
    }
}

/** 将 [HyperColors] 映射为标准 Material 3 [ColorScheme]，确保所有既有 M3 组件无痛获得家族视觉。 */
fun HyperColors.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = brand,
            onPrimary = onBrand,
            primaryContainer = brandContainer,
            onPrimaryContainer = onBrandContainer,
            secondary = brand,
            onSecondary = onBrand,
            secondaryContainer = brandContainer,
            onSecondaryContainer = onBrandContainer,
            tertiary = accentGold,
            onTertiary = Color(0xFF1A140B),
            tertiaryContainer = accentGoldContainer,
            onTertiaryContainer = accentGold,
            background = surfaceBase,
            onBackground = textPrimary,
            surface = surfaceBase,
            onSurface = textPrimary,
            surfaceVariant = surfaceSubtle,
            onSurfaceVariant = textSecondary,
            surfaceTint = Color.Transparent,
            inverseSurface = Color(0xFFF5F5F7),
            inverseOnSurface = Color(0xFF18181B),
            error = danger,
            onError = Color(0xFF1C0C0C),
            errorContainer = dangerContainer,
            onErrorContainer = danger,
            outline = Color(0x33FFFFFF),
            outlineVariant = hairline,
            scrim = Color(0x99000000),
            surfaceBright = Color(0xFF26262A),
            surfaceDim = Color(0xFF000000),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF121214),
            surfaceContainer = surfaceCard,
            surfaceContainerHigh = surfaceSubtle,
            surfaceContainerHighest = Color(0xFF2C2C30),
        )
    } else {
        lightColorScheme(
            primary = brand,
            onPrimary = onBrand,
            primaryContainer = brandContainer,
            onPrimaryContainer = onBrandContainer,
            secondary = brand,
            onSecondary = onBrand,
            secondaryContainer = brandContainer,
            onSecondaryContainer = onBrandContainer,
            tertiary = accentGold,
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = accentGoldContainer,
            onTertiaryContainer = Color(0xFF3E2D0F),
            background = surfaceBase,
            onBackground = textPrimary,
            surface = surfaceBase,
            onSurface = textPrimary,
            surfaceVariant = surfaceSubtle,
            onSurfaceVariant = textSecondary,
            surfaceTint = Color.Transparent,
            inverseSurface = Color(0xFF18181B),
            inverseOnSurface = Color(0xFFF5F5F7),
            error = danger,
            onError = Color(0xFFFFFFFF),
            errorContainer = dangerContainer,
            onErrorContainer = danger,
            outline = Color(0x26000000),
            outlineVariant = hairline,
            scrim = Color(0x52000000),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceDim = surfaceSubtle,
            surfaceContainerLowest = surfaceCard,
            surfaceContainerLow = surfaceCard,
            surfaceContainer = surfaceCard,
            surfaceContainerHigh = surfaceSubtle,
            surfaceContainerHighest = surfaceSubtle,
        )
    }
}

val LocalHyperColors = staticCompositionLocalOf<HyperColors> {
    resolveHyperColors(HyperThemePalette.WARM_PAPER, isDark = false)
}
