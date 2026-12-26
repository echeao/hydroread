package io.legado.app.ui.config.themeConfig

import android.content.ComponentName
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.legado.app.R
import io.legado.app.ui.main.Launcher0
import io.legado.app.ui.main.Launcher1
import io.legado.app.ui.main.Launcher2
import io.legado.app.ui.main.Launcher3
import io.legado.app.ui.main.Launcher4
import io.legado.app.ui.main.Launcher5
import io.legado.app.ui.main.Launcher6
import io.legado.app.ui.main.LauncherW
import io.legado.app.ui.main.MainActivity
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.components.text.AppText
import io.legado.app.utils.getCompatDrawable
import io.legado.app.utils.toastOnUi
import splitties.init.appCtx

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherIconPickerSheet(
    show: Boolean,
    selectedValue: String,
    onDismissRequest: () -> Unit,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val hyperColors = LocalHyperColors.current
    val icons = LauncherIcons.list

    AppModalBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.change_icon)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(icons, key = { it.value }) { item ->
                    val isSelected = item.value.equals(selectedValue, ignoreCase = true) ||
                        (item.value == "ic_launcher" && selectedValue.isBlank())

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(HyperShapes.Medium)
                            .background(
                                if (isSelected) hyperColors.brandContainer
                                else hyperColors.surfaceSubtle
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 1.5.dp,
                                        color = hyperColors.brand,
                                        shape = HyperShapes.Medium
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable {
                                HyperHaptics.tick(view)
                                onValueChange(item.value)
                                context.toastOnUi("桌面图标已更换，系统桌面可能需要 1-2 秒刷新")
                                onDismissRequest()
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .aspectRatio(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (item.previewResId != null) {
                                Image(
                                    painter = painterResource(item.previewResId),
                                    contentDescription = item.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(HyperShapes.Small),
                                )
                            } else {
                                val drawable = remember(item.resId) {
                                    context.getCompatDrawable(item.resId)
                                }
                                AndroidView(
                                    factory = { ctx ->
                                        ImageView(ctx).apply {
                                            scaleType = ImageView.ScaleType.FIT_CENTER
                                        }
                                    },
                                    update = { imageView ->
                                        imageView.setImageDrawable(drawable)
                                    },
                                    modifier = Modifier.size(50.dp)
                                )
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(hyperColors.brand),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AppIcon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        AppText(
                            text = item.label,
                            style = LegadoTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (isSelected) hyperColors.brand else hyperColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

data class LauncherIconItem(
    val value: String,
    val label: String,
    val resId: Int,
    val component: ComponentName,
    val previewResId: Int? = null,
)

object LauncherIcons {

    val list = listOf(
        LauncherIconItem(
            value = "ic_launcher",
            label = "默认",
            resId = R.mipmap.ic_launcher,
            component = ComponentName(appCtx, MainActivity::class.java)
        ),
        LauncherIconItem(
            value = "launchermorning",
            label = "晨曦展卷",
            resId = R.mipmap.ic_launcher_morning,
            previewResId = R.drawable.icon_preview_morning,
            component = ComponentName(appCtx, "io.legado.app.ui.main.LauncherMorning")
        ),
        LauncherIconItem(
            value = "launcherdark",
            label = "暗夜流光",
            resId = R.mipmap.ic_launcher_dark,
            previewResId = R.drawable.icon_preview_dark,
            component = ComponentName(appCtx, "io.legado.app.ui.main.LauncherDark")
        ),
        LauncherIconItem(
            value = "launcheroatmeal",
            label = "雅致燕麦",
            resId = R.mipmap.ic_launcher_oatmeal,
            previewResId = R.drawable.icon_preview_oatmeal,
            component = ComponentName(appCtx, "io.legado.app.ui.main.LauncherOatmeal")
        ),
        LauncherIconItem(
            value = "launcherw",
            label = "纯白",
            resId = R.mipmap.launcherw,
            component = ComponentName(appCtx, LauncherW::class.java)
        ),
        LauncherIconItem(
            value = "launcher0",
            label = "经典 1",
            resId = R.mipmap.launcher0,
            component = ComponentName(appCtx, Launcher0::class.java)
        ),
        LauncherIconItem(
            value = "launcher1",
            label = "经典 2",
            resId = R.mipmap.launcher1,
            component = ComponentName(appCtx, Launcher1::class.java)
        ),
        LauncherIconItem(
            value = "launcher2",
            label = "经典 3",
            resId = R.mipmap.launcher2,
            component = ComponentName(appCtx, Launcher2::class.java)
        ),
        LauncherIconItem(
            value = "launcher3",
            label = "经典 4",
            resId = R.mipmap.launcher3,
            component = ComponentName(appCtx, Launcher3::class.java)
        ),
        LauncherIconItem(
            value = "launcher4",
            label = "经典 5",
            resId = R.mipmap.launcher4,
            component = ComponentName(appCtx, Launcher4::class.java)
        ),
        LauncherIconItem(
            value = "launcher5",
            label = "经典 6",
            resId = R.mipmap.launcher5,
            component = ComponentName(appCtx, Launcher5::class.java)
        ),
        LauncherIconItem(
            value = "launcher6",
            label = "经典 7",
            resId = R.mipmap.launcher6,
            component = ComponentName(appCtx, Launcher6::class.java)
        ),
    )

    fun find(value: String?): LauncherIconItem? {
        return list.find { it.value.equals(value, ignoreCase = true) }
    }
}
