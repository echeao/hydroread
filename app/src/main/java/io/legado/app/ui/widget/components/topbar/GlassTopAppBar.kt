package io.legado.app.ui.widget.components.topbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.LocalAppUiConfiguration
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.hyperGlassSurface

/**
 * 氢阅读标准单行毛玻璃顶栏（HyperOS 4 纯原生 Material 3 实现）。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GlassTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val configuration = LocalAppUiConfiguration.current
    val hyperColors = LocalHyperColors.current
    val containerColor = GlassTopAppBarDefaults.containerColor()
    val finalModifier = if (configuration.isEInkTheme) {
        modifier.background(hyperColors.surfaceBase)
    } else {
        modifier.hyperGlassSurface(
            shape = RectangleShape,
            tintColor = containerColor,
            fallbackColor = containerColor.copy(alpha = containerColor.alpha.coerceAtLeast(0.94f)),
            borderColor = Color.Transparent,
        )
    }

    Column(modifier = finalModifier) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge,
                    color = hyperColors.textPrimary,
                )
            },
            navigationIcon = navigationIcon ?: {},
            actions = {
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    TopBarActionsRow { actions() }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            ),
        )
    }
}
