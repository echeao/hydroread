package io.legado.app.ui.widget.components.button

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalHyperColors

/**
 * 纯原生 HyperOS 4 风格可切换筛选芯片。
 *
 * 选中态采用家族强调色容器 `brandContainer` 与强调文字色 `brand`，并附带清晰的无障碍状态描述。
 */
@Composable
fun ToggleChip(
    label: String,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedContentDescription: String = "已选择",
    uncheckedContentDescription: String = "未选择",
) {
    val hyperColors = LocalHyperColors.current
    val view = LocalView.current
    FilterChip(
        selected = selected,
        onClick = {
            HyperHaptics.tick(view)
            onToggle()
        },
        modifier = modifier.semantics {
            stateDescription = if (selected) checkedContentDescription else uncheckedContentDescription
        },
        enabled = enabled,
        shape = HyperShapes.Small,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = hyperColors.surfaceSubtle,
            labelColor = hyperColors.textPrimary,
            selectedContainerColor = hyperColors.brandContainer,
            selectedLabelColor = hyperColors.brand,
            selectedLeadingIconColor = hyperColors.brand,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = hyperColors.hairline,
            selectedBorderColor = Color.Transparent,
        ),
        label = { Text(label) },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = checkedContentDescription,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}
