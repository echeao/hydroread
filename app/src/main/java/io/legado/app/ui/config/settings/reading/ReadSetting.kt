package io.legado.app.ui.config.settings.reading

import androidx.annotation.StringRes
import io.legado.app.R

/** Presentation metadata only: these IDs are independent of preference/storage keys. */
enum class ReadSettingSection(@param:StringRes val titleRes: Int) {
    Screen(R.string.screen_settings),
    PageControl(R.string.page_control),
    Other(R.string.other),
}

enum class ReadSetting(
    val id: String,
    @param:StringRes val titleRes: Int,
    val section: ReadSettingSection,
    @param:StringRes val descriptionRes: Int? = null,
    @param:StringRes val keywordsRes: Int? = null,
) {
    Orientation("reading.orientation", R.string.screen_direction, ReadSettingSection.Screen),
    KeepLight("reading.keep_light", R.string.keep_light, ReadSettingSection.Screen),
    HideStatusBar("reading.hide_status_bar", R.string.pt_hide_status_bar, ReadSettingSection.Screen),
    HideNavigationBar("reading.hide_navigation_bar", R.string.pt_hide_navigation_bar, ReadSettingSection.Screen),
    DisplayCutouts("reading.display_cutouts", R.string.padding_display_cutouts, ReadSettingSection.Screen),
    EyeProtection("reading.eye_protection", R.string.eye_protection, ReadSettingSection.Screen,
        keywordsRes = R.string.settings_search_eye_keywords),
    BrightnessMode("reading.brightness_mode", R.string.show_brightness_view, ReadSettingSection.Screen,
        keywordsRes = R.string.settings_search_brightness_keywords),
    BrightnessPosition("reading.brightness_position", R.string.brightness_bar_position, ReadSettingSection.Screen,
        R.string.settings_search_brightness_condition),
    DoublePage("reading.double_page", R.string.double_page_horizontal, ReadSettingSection.PageControl),
    ProgressBar("reading.progress_bar", R.string.progress_bar_behavior, ReadSettingSection.PageControl),
    VolumeKeys("reading.volume_keys", R.string.volume_key_page, ReadSettingSection.PageControl,
        keywordsRes = R.string.settings_search_volume_keywords),
    VolumeKeysWhilePlaying("reading.volume_keys_playing", R.string.volume_key_page_on_play, ReadSettingSection.PageControl),
    ClickRegions("reading.click_regions", R.string.click_regional_config, ReadSettingSection.PageControl,
        keywordsRes = R.string.settings_search_touch_keywords),
    PageKeys("reading.page_keys", R.string.custom_page_key, ReadSettingSection.PageControl,
        keywordsRes = R.string.settings_search_key_keywords),
    AutoChangeSource("reading.auto_change_source", R.string.auto_change_source, ReadSettingSection.Other),
    SelectText("reading.select_text", R.string.selectText, ReadSettingSection.Other),
    ImageClick("reading.image_click", R.string.click_image_way, ReadSettingSection.Other),
    DisableBack("reading.disable_back", R.string.disable_return_key, ReadSettingSection.Other),
    TocSplitLength("reading.toc_split_length", R.string.no_toc_split_length_title, ReadSettingSection.Other);

    /** Searching must never enable a prerequisite on the user's behalf. */
    fun navigationTarget(brightnessMode: String): ReadSetting =
        if (this == BrightnessPosition && brightnessMode != "2") BrightnessMode else this

    companion object {
        fun fromId(id: String?): ReadSetting? = entries.firstOrNull { it.id == id }
    }
}
