package io.legado.app.ui.main.bookshelf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.legado.app.R
import io.legado.app.domain.model.HomeReadingBook
import io.legado.app.ui.theme.HyperHaptics
import io.legado.app.ui.theme.HyperShapes
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.LocalHyperColors
import io.legado.app.ui.theme.tabularNums
import io.legado.app.ui.widget.components.icon.AppIcon
import io.legado.app.ui.widget.components.progressIndicator.CapsuleProgressBar
import io.legado.app.ui.widget.components.progressIndicator.formatHyperProgressPercent
import io.legado.app.ui.widget.components.text.AppText

/**
 * 书架顶部「继续阅读」HyperOS 4 微岛卡片。
 *
 * 将最近阅读书籍、阅读进度胶囊与今日阅读时长收拢于单张 28dp 柔润卡片中，
 * 既替代独立「首页」Tab 的高频直达能力，又保持书架为默认首屏。
 */
@Composable
fun BookshelfContinueReadingIsland(
    book: HomeReadingBook,
    todayReadMinutes: Int,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHyperColors.current
    val view = LocalView.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(HyperShapes.Sheet)
            .background(colors.surfaceCard, HyperShapes.Sheet)
            .then(
                if (colors.isDark) {
                    Modifier.border(0.5.dp, colors.hairline, HyperShapes.Sheet)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Button) {
                HyperHaptics.tick(view)
                onContinueClick()
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(68.dp)
                .clip(HyperShapes.Small)
                .background(colors.surfaceSubtle, HyperShapes.Small),
            contentAlignment = Alignment.Center,
        ) {
            if (!book.coverPath.isNullOrBlank()) {
                AsyncImage(
                    model = book.coverPath,
                    contentDescription = book.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                AppIcon(
                    imageVector = Icons.Default.Bookmarks,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.brandContainer, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    AppText(
                        text = "继续阅读",
                        style = LegadoTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.brand,
                        maxLines = 1,
                    )
                }
                if (todayReadMinutes > 0) {
                    AppText(
                        text = "今日 ${todayReadMinutes} 分钟",
                        style = LegadoTheme.typography.labelSmall.tabularNums(),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            AppText(
                text = book.name,
                style = LegadoTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            val subtitle = book.chapterTitle?.takeIf { it.isNotBlank() } ?: book.author
            if (subtitle.isNotBlank()) {
                AppText(
                    text = subtitle,
                    style = LegadoTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val progress = book.chapterProgress
            if (progress != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CapsuleProgressBar(
                        progress = progress,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp),
                    )
                    AppText(
                        text = formatHyperProgressPercent(progress),
                        style = LegadoTheme.typography.labelSmall.tabularNums(),
                        color = colors.textTertiary,
                        maxLines = 1,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.brand, CircleShape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            AppText(
                text = "继续",
                style = LegadoTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

/**
 * HyperOS 4 暖意书架空状态引导卡片：提供本地导入与全网搜索快捷入口。
 */
@Composable
fun BookshelfEmptyGuideCard(
    onLocalImport: () -> Unit,
    onGlobalSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHyperColors.current
    val view = LocalView.current

    Box(
        modifier = modifier.padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(HyperShapes.Card)
                .background(colors.surfaceCard, HyperShapes.Card)
                .then(
                    if (colors.isDark) {
                        Modifier.border(0.5.dp, colors.hairline, HyperShapes.Card)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.brandContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    imageVector = Icons.Default.Bookmarks,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            AppText(
                text = stringResource(R.string.bookshelf_empty),
                style = LegadoTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )

            AppText(
                text = "导入本地电子书，或使用全网搜索发现你想读的作品",
                style = LegadoTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.brand, CircleShape)
                        .clickable(role = Role.Button) {
                            HyperHaptics.tick(view)
                            onLocalImport()
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AppIcon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    AppText(
                        text = stringResource(R.string.book_local),
                        style = LegadoTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.surfaceSubtle, CircleShape)
                        .clickable(role = Role.Button) {
                            HyperHaptics.tick(view)
                            onGlobalSearch()
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AppIcon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    AppText(
                        text = stringResource(R.string.search),
                        style = LegadoTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
