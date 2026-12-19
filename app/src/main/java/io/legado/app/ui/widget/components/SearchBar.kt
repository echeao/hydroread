package io.legado.app.ui.widget.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.button.series.SmallPlainButton
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.icon.AppIcons
import io.legado.app.ui.widget.components.text.AppText
import kotlinx.coroutines.CoroutineScope

private val DefaultSearchLeadingIcon: @Composable () -> Unit = {
    AppIcon(
        modifier = Modifier.padding(horizontal = 12.dp),
        imageVector = AppIcons.Search,
        contentDescription = null,
    )
}

/**
 * 纯原生 HyperOS 4 风格内嵌搜索框。
 *
 * 底色默认采用 `LocalHyperColors.current.surfaceSubtle`，圆角采用 `HyperShapes.Medium`（16.dp），
 * 暗色 OLED 下叠加 0.5.dp `hairline` 微轮廓。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit = {},
    placeholder: String? = null,
    leadingIcon: @Composable (() -> Unit)? = DefaultSearchLeadingIcon,
    backgroundColor: Color = Color.Unspecified,
    @Suppress("UNUSED_PARAMETER") scrollState: LazyListState? = null,
    @Suppress("UNUSED_PARAMETER") scope: CoroutineScope = rememberCoroutineScope(),
    trailingIcon: @Composable (() -> Unit)? = null,
    autoFocus: Boolean = true,
    @Suppress("UNUSED_PARAMETER") dropdownMenu: (@Composable (onDismiss: () -> Unit) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    clearDescription: String = stringResource(R.string.clear),
) {
    val hyperColors = LocalHyperColors.current
    val resolvedPlaceholder = placeholder ?: stringResource(R.string.search_placeholder)
    val clearIcon: (@Composable () -> Unit)? = if (onClear != null && query.isNotEmpty()) {
        {
            SmallPlainButton(
                onClick = onClear,
                icon = AppIcons.Close,
                contentDescription = clearDescription,
            )
        }
    } else {
        null
    }

    val textFieldState = rememberTextFieldState(initialText = query)
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)
    var hasFocused by rememberSaveable { mutableStateOf(false) }

    val submitSearch: (String) -> Unit = { value ->
        onSearch(value)
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    LaunchedEffect(autoFocus) {
        if (autoFocus && !hasFocused) {
            focusRequester.requestFocus()
            keyboardController?.show()
            hasFocused = true
        } else if (!autoFocus && hasFocused) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }

    LaunchedEffect(query) {
        if (query != textFieldState.text.toString()) {
            textFieldState.edit {
                replace(0, length, query)
            }
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { newText ->
                if (newText != latestQuery) {
                    latestOnQueryChange(newText)
                }
            }
    }

    val resolvedTrailingIcon = trailingIcon ?: clearIcon
    val isEInkTheme = LocalAppUiConfiguration.current.isEInkTheme
    val shape = HyperShapes.Medium
    val border = when {
        isEInkTheme -> BorderStroke(1.dp, hyperColors.textPrimary.copy(alpha = 0.45f))
        hyperColors.isDark -> BorderStroke(0.5.dp, hyperColors.hairline)
        else -> null
    }
    val resolvedBg = if (backgroundColor == Color.Unspecified) {
        hyperColors.surfaceSubtle
    } else {
        backgroundColor
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        shape = shape,
        border = border,
        color = resolvedBg,
    ) {
        AppDenseTextField(
            state = textFieldState,
            modifier = modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            placeholder = { AppText(resolvedPlaceholder) },
            placeholderText = resolvedPlaceholder,
            leadingIcon = leadingIcon,
            trailingIcon = resolvedTrailingIcon,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = {
                submitSearch(textFieldState.text.toString())
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            backgroundColor = Color.Transparent,
        )
    }
}
