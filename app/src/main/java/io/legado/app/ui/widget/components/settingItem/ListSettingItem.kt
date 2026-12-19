package io.legado.app.ui.widget.components.settingItem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import io.legado.app.ui.widget.components.SplicedColumnDivider
import io.legado.app.ui.widget.components.menu.AppChoiceOption
import kotlinx.collections.immutable.toImmutableList

/**
 * 下拉单选设置行（HyperOS 4 纯原生实现）。
 *
 * 完整保留 [unavailableValues]、[onUnavailableSelected] 与 [commitAfterDismiss] 兼容签名。
 */
@Composable
fun DropdownListSettingItem(
    title: String,
    selectedValue: String,
    displayEntries: Array<String>,
    entryValues: Array<String>,
    description: String? = null,
    imageVector: ImageVector? = null,
    enabled: Boolean = true,
    unavailableValues: Set<String> = emptySet(),
    onUnavailableSelected: ((String) -> Unit)? = null,
    commitAfterDismiss: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    SplicedColumnDivider()

    val currentEntry =
        displayEntries.getOrNull(entryValues.indexOf(selectedValue)) ?: selectedValue

    SettingItem(
        title = title,
        description = description,
        option = currentEntry,
        imageVector = imageVector,
        enabled = enabled,
        onClick = { },
        choiceOptions = remember(displayEntries, entryValues) {
            displayEntries.mapIndexed { index, display ->
                AppChoiceOption(id = entryValues[index], label = display)
            }.toImmutableList()
        },
        choiceSelectedId = selectedValue,
        onChoiceSelect = onValueChange,
        choiceUnavailableIds = unavailableValues,
        onChoiceUnavailableSelected = onUnavailableSelected,
        choiceCommitAfterDismiss = commitAfterDismiss,
    )
}
