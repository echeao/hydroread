package io.legado.app.ui.widget.components.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.legado.app.ui.main.MainDestination

/**
 * 氢阅读统一纯原生图标门面。
 *
 * 全面收敛至 Compose Material Icons 与自绘矢量图，移除所有第三方图标库依赖，
 * 同时保持所有属性与方法签名完全向后兼容。
 */
object AppIcons {

    /** 行首图标辅助方法（纯原生模式下原样返回）。 */
    @Composable
    fun leadingOrNull(icon: ImageVector): ImageVector? = icon

    val Search: ImageVector
        @Composable get() = Icons.Default.Search

    val MoreVert: ImageVector
        @Composable get() = Icons.Default.MoreVert

    val Edit: ImageVector
        @Composable get() = Icons.Default.Edit

    val Delete: ImageVector
        @Composable get() = Icons.Default.Delete

    val Close: ImageVector
        @Composable get() = Icons.Default.Clear

    val Back: ImageVector
        @Composable get() = Icons.AutoMirrored.Filled.ArrowBack

    val Filter: ImageVector
        @Composable get() = Icons.Outlined.FilterAlt

    val Settings: ImageVector
        @Composable get() = Icons.Default.Settings

    val BugReport: ImageVector
        @Composable get() = Icons.Default.BugReport

    val PrecisionSearch: ImageVector
        @Composable get() = Icons.Default.MyLocation

    val UnPrecisionSearch: ImageVector
        @Composable get() = Icons.Default.LocationSearching

    val History: ImageVector
        @Composable get() = Icons.Default.History

    val Replay: ImageVector
        @Composable get() = Icons.Default.Replay

    val MoreCircle: ImageVector
        @Composable get() = Icons.Default.MoreHoriz

    val Check: ImageVector
        @Composable get() = Icons.Default.Check

    val Add: ImageVector
        @Composable get() = Icons.Default.Add

    val Info: ImageVector
        @Composable get() = Icons.Outlined.Info

    val Group: ImageVector
        @Composable get() = Icons.Outlined.Sell

    val Previous: ImageVector
        @Composable get() = Icons.Default.SkipPrevious

    val Next: ImageVector
        @Composable get() = Icons.Default.SkipNext

    val Speed: ImageVector
        @Composable get() = Icons.Default.Speed

    val Episodes: ImageVector
        @Composable get() = Icons.AutoMirrored.Filled.List

    val Fullscreen: ImageVector
        @Composable get() = Icons.Default.Fullscreen

    val FullscreenExit: ImageVector
        @Composable get() = Icons.Default.FullscreenExit

    val PictureInPicture: ImageVector
        @Composable get() = Icons.Default.PictureInPictureAlt

    val MiniWindow: ImageVector
        @Composable get() = Icons.Default.OpenInNew

    val ExpandLess: ImageVector
        @Composable get() = Icons.Default.KeyboardArrowUp

    val ExpandMore: ImageVector
        @Composable get() = Icons.Default.KeyboardArrowDown

    /** 极简电纸书阅读器矢量图标：圆角机身、内嵌文字屏与底部窄下巴指示点。 */
    val EInkReader: ImageVector by lazy {
        ImageVector.Builder(
            name = "EInkReader",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(6f, 2f)
                horizontalLineTo(18f)
                curveTo(19.1f, 2f, 20f, 2.9f, 20f, 4f)
                verticalLineTo(20f)
                curveTo(20f, 21.1f, 19.1f, 22f, 18f, 22f)
                horizontalLineTo(6f)
                curveTo(4.9f, 22f, 4f, 21.1f, 4f, 20f)
                verticalLineTo(4f)
                curveTo(4f, 2.9f, 4.9f, 2f, 6f, 2f)
                close()
                moveTo(6f, 4f)
                horizontalLineTo(18f)
                verticalLineTo(17f)
                horizontalLineTo(6f)
                close()
                moveTo(10.5f, 18.75f)
                horizontalLineTo(13.5f)
                verticalLineTo(20.25f)
                horizontalLineTo(10.5f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.5f, 6.5f)
                horizontalLineTo(16.5f)
                verticalLineTo(8f)
                horizontalLineTo(7.5f)
                close()
                moveTo(7.5f, 9.75f)
                horizontalLineTo(16.5f)
                verticalLineTo(11.25f)
                horizontalLineTo(7.5f)
                close()
                moveTo(7.5f, 13f)
                horizontalLineTo(13.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(7.5f)
                close()
            }
        }.build()
    }

    /** 底部主导航目的地对应的选中/未选中图标。 */
    @Composable
    fun mainDestination(destination: MainDestination, selected: Boolean): ImageVector {
        return when (destination) {
            MainDestination.Home -> if (selected) Icons.Default.Home else Icons.Outlined.Home
            MainDestination.Bookshelf -> if (selected) {
                Icons.AutoMirrored.Filled.LibraryBooks
            } else {
                Icons.AutoMirrored.Outlined.LibraryBooks
            }
            MainDestination.Explore -> if (selected) Icons.Default.Explore else Icons.Outlined.Explore
            MainDestination.Rss -> if (selected) Icons.Default.RssFeed else Icons.Outlined.RssFeed
            MainDestination.My -> if (selected) Icons.Default.Person else Icons.Outlined.Person
        }
    }
}
