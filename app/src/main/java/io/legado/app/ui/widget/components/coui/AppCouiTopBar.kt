package io.legado.app.ui.widget.components.coui

import android.view.View
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.text.style.TextOverflow
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.text.AdaptiveAnimatedText
import io.legado.app.ui.widget.components.text.AnimatedTextLine
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarDefaults
import io.legado.app.ui.widget.components.topbar.GlassTopAppBarScrollBehavior
import io.legado.app.ui.widget.components.topbar.M3GlassScrollBehavior

/** 顶栏兼容宿主空壳（已移除第三方 COUI 依赖，保留符号供外部尚未迁移的顶栏文件兼容）。 */
internal val LocalAppCouiTopBarHost = staticCompositionLocalOf<AppCouiTopBarHost?> { null }
internal val LocalAppCouiNativeToolbar = staticCompositionLocalOf { false }

internal class AppCouiTopBarHost(
    val backdrop: Any? = null,
    val view: View? = null,
) {
    var scrollBehavior by mutableStateOf<Any?>(null)
}

internal class CouiGlassScrollBehavior(
    val nativeBehavior: Any? = null,
) : GlassTopAppBarScrollBehavior {
    override val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {}
    override val collapsedFraction: Float = 0f
}

/** 纯原生顶栏转发实现。 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AppCouiTopBar(
    title: String,
    modifier: Modifier,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    subtitle: String? = null,
    useCharMode: Boolean = false,
    expanded: Boolean = false,
    scrollBehavior: GlassTopAppBarScrollBehavior? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val hyperColors = LocalHyperColors.current
    val container = GlassTopAppBarDefaults.containerColor()
    val solidColors = TopAppBarDefaults.topAppBarColors(
        containerColor = container,
        scrolledContainerColor = container,
        navigationIconContentColor = hyperColors.textPrimary,
        actionIconContentColor = hyperColors.textPrimary,
        titleContentColor = hyperColors.textPrimary,
    )
    val subtitleContent: (@Composable () -> Unit)? = subtitle?.takeIf { it.isNotBlank() }?.let { value ->
        {
            AnimatedTextLine(
                text = value,
                style = LegadoTheme.typography.labelSmall,
                color = hyperColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    val solidTitle: @Composable () -> Unit = {
        AdaptiveAnimatedText(
            text = title,
            useCharMode = useCharMode,
            color = hyperColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

    Column(modifier.fillMaxWidth()) {
        if (expanded) {
            MediumFlexibleTopAppBar(
                title = solidTitle,
                subtitle = subtitleContent,
                navigationIcon = navigationIcon,
                actions = actions,
                scrollBehavior = (scrollBehavior as? M3GlassScrollBehavior)?.m3Behavior,
                colors = solidColors,
            )
        } else {
            TopAppBar(
                title = {
                    Column {
                        solidTitle()
                        subtitleContent?.invoke()
                    }
                },
                navigationIcon = navigationIcon,
                actions = actions,
                colors = solidColors,
            )
        }
        bottomContent?.invoke(this)
    }
}
