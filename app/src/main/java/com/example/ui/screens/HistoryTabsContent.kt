package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Approval
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EraGroup
import com.example.data.HeritageRegion
import com.example.data.HeritageSiteArtifact
import com.example.data.HistoricalFigure
import com.example.data.HistoryChapter
import com.example.data.HistoryQuizQuestion
import com.example.data.HistorySourceTag
import com.example.ui.theme.LocalChianColors

private enum class TimelineFilter { ALL, HOA_LU, ANCIENT, MEDIEVAL, MODERN }

@Composable
fun TimelineSection(
    chapters: List<HistoryChapter>,
    isEn: Boolean,
    onSelectChapter: (HistoryChapter) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(TimelineFilter.ALL) }
    val chianColors = LocalChianColors.current

    val filteredChapters = remember(chapters, filter) {
        chapters.filter { ch ->
            when (filter) {
                TimelineFilter.ALL -> true
                TimelineFilter.HOA_LU -> ch.highlightHoaLu
                TimelineFilter.ANCIENT -> ch.eraGroup == EraGroup.ANCIENT
                TimelineFilter.MEDIEVAL -> ch.eraGroup == EraGroup.MEDIEVAL
                TimelineFilter.MODERN -> ch.eraGroup == EraGroup.MODERN
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (isEn) {
                "Tap any of the 20 chapters to read its animated illustration and compare Vietnam vs World history."
            } else {
                "Chạm vào 20 hồi sử để xem tranh minh họa chuyển động và đối chiếu sự kiện Việt Nam – Thế giới."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                TimelineFilter.ALL to (if (isEn) "All (${chapters.size})" else "Tất cả (${chapters.size})"),
                TimelineFilter.HOA_LU to (if (isEn) "Hoa Lu – NB" else "Hoa Lư – NB"),
                TimelineFilter.ANCIENT to EraGroup.ANCIENT.label(isEn),
                TimelineFilter.MEDIEVAL to EraGroup.MEDIEVAL.label(isEn),
                TimelineFilter.MODERN to EraGroup.MODERN.label(isEn),
            ).forEach { (item, label) ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("timeline_filter_${item.name.lowercase()}"),
                )
            }
        }

        filteredChapters.forEachIndexed { index, chapter ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight(),
                ) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .size(if (chapter.highlightHoaLu) 14.dp else 10.dp)
                            .clip(CircleShape)
                            .background(
                                if (chapter.highlightHoaLu) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    chianColors.goldAccent
                                },
                            ),
                    )
                    if (index < filteredChapters.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = { onSelectChapter(chapter) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (chapter.highlightHoaLu) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (chapter.highlightHoaLu) 1.5.dp else 1.dp,
                        color = if (chapter.highlightHoaLu) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("timeline_chapter_${chapter.id}"),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${chapter.orderLabel} • ${chapter.yearSpan}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chapter.highlightHoaLu) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        chianColors.goldAccent
                                    },
                                )
                                if (chapter.highlightHoaLu) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        Text(
                                            text = if (isEn) "HOA LU" else "HOA LƯ",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondary,
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(MaterialTheme.shapes.small),
                            ) {
                                Image(
                                    painter = painterResource(id = chapter.imageRes),
                                    contentDescription = if (isEn) chapter.titleEn else chapter.titleVi,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (chapter.galleryImages.size > 1) {
                                    Surface(
                                        color = Color(0xCC1E120B),
                                        shape = MaterialTheme.shapes.extraSmall,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(3.dp),
                                    ) {
                                        Text(
                                            text = "${chapter.galleryImages.size} ${if (isEn) "img" else "ảnh"}",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFF5E6),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) chapter.titleEn else chapter.titleVi,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isEn) chapter.summaryEn else chapter.summaryVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalance,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = if (isEn) chapter.vietnamEventEn else chapter.vietnamEventVi,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = if (isEn) chapter.worldEventEn else chapter.worldEventVi,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class FigureFilter { ALL, HOA_LU, OFFICIAL, ANECDOTE, LEGEND }

@Composable
fun FiguresSection(
    figures: List<HistoricalFigure>,
    isEn: Boolean,
    onSelectFigure: (HistoricalFigure) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(FigureFilter.ALL) }

    val filtered = remember(figures, query, filter) {
        val q = query.trim().lowercase()
        figures.filter { fig ->
            val matchesFilter = when (filter) {
                FigureFilter.ALL -> true
                FigureFilter.HOA_LU -> fig.highlightHoaLu
                FigureFilter.OFFICIAL -> fig.sourceTag == HistorySourceTag.OFFICIAL_HISTORY
                FigureFilter.ANECDOTE -> fig.sourceTag == HistorySourceTag.ANECDOTE
                FigureFilter.LEGEND -> fig.sourceTag == HistorySourceTag.LEGEND
            }
            val matchesQuery = q.isEmpty() ||
                fig.nameVi.lowercase().contains(q) ||
                fig.nameEn.lowercase().contains(q) ||
                fig.dynastyVi.lowercase().contains(q) ||
                fig.dynastyEn.lowercase().contains(q) ||
                fig.roleVi.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = {
                Text(if (isEn) "Search ${figures.size} figures or dynasties..." else "Tìm trong ${figures.size} danh nhân, triều đại...")
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("history_figure_search"),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                FigureFilter.ALL to (if (isEn) "All (${figures.size})" else "Tất cả (${figures.size})"),
                FigureFilter.HOA_LU to (if (isEn) "Hoa Lu" else "Hoa Lư – NB"),
                FigureFilter.OFFICIAL to HistorySourceTag.OFFICIAL_HISTORY.label(isEn),
                FigureFilter.ANECDOTE to HistorySourceTag.ANECDOTE.label(isEn),
                FigureFilter.LEGEND to HistorySourceTag.LEGEND.label(isEn),
            ).forEach { (item, label) ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("figure_filter_${item.name.lowercase()}"),
                )
            }
        }

        if (filtered.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isEn) "No matching figures found." else "Chưa tìm thấy danh nhân phù hợp.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp),
                )
            }
        } else {
            filtered.forEach { fig ->
                Surface(
                    onClick = { onSelectFigure(fig) },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (fig.highlightHoaLu) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("figure_card_${fig.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(MaterialTheme.shapes.small),
                        ) {
                            Image(
                                painter = painterResource(id = fig.imageRes),
                                contentDescription = if (isEn) fig.nameEn else fig.nameVi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (fig.galleryImages.size > 1) {
                                Surface(
                                    color = Color(0xCC1E120B),
                                    shape = MaterialTheme.shapes.extraSmall,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(3.dp),
                                ) {
                                    Text(
                                        text = "${fig.galleryImages.size} ${if (isEn) "img" else "ảnh"}",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFF5E6),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SourceTagChip(sourceTag = fig.sourceTag, isEn = isEn)
                                if (fig.highlightHoaLu) {
                                    Text(
                                        text = if (isEn) "• Hoa Lu" else "• Hoa Lư",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isEn) fig.nameEn else fig.nameVi,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${if (isEn) fig.dynastyEn else fig.dynastyVi} • ${fig.years}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isEn) fig.roleEn else fig.roleVi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private enum class SiteFilter { ALL, HOA_LU, NORTH, CENTRAL, SOUTH, TREASURES, STAMPED }

@Composable
fun HeritagePassportSection(
    sites: List<HeritageSiteArtifact>,
    stamps: Map<String, String>,
    isEn: Boolean,
    onToggleStamp: (String) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(SiteFilter.ALL) }
    val chianColors = LocalChianColors.current
    val stampedCount = sites.count { it.id in stamps }
    val progress = if (sites.isEmpty()) 0f else stampedCount.toFloat() / sites.size.toFloat()

    val rankTitle = when {
        stampedCount >= 18 -> if (isEn) "Master Historian of Dai Viet" else "Bậc Thông Sử Đại Việt"
        stampedCount >= 10 -> if (isEn) "Heritage Guardian" else "Người Gìn Giữ Di Sản"
        stampedCount >= 4 -> if (isEn) "Hoa Lu Pilgrim" else "Du Khách Cố Đô Hoa Lư"
        else -> if (isEn) "New Explorer" else "Tân Du Khách Di Sản"
    }

    val filtered = remember(sites, stamps, filter) {
        sites.filter { site ->
            when (filter) {
                SiteFilter.ALL -> true
                SiteFilter.HOA_LU -> site.region == HeritageRegion.HOA_LU
                SiteFilter.NORTH -> site.region == HeritageRegion.NORTH
                SiteFilter.CENTRAL -> site.region == HeritageRegion.CENTRAL
                SiteFilter.SOUTH -> site.region == HeritageRegion.SOUTH
                SiteFilter.TREASURES -> site.isNationalTreasure
                SiteFilter.STAMPED -> site.id in stamps
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, chianColors.goldAccent.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(68.dp),
                ) {
                    DongSonSunMotif(
                        color = MaterialTheme.colorScheme.primary,
                        size = 68.dp,
                        spinDurationMs = 32000,
                    )
                    Text(
                        text = "$stampedCount/${sites.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = chianColors.goldAccent.copy(alpha = 0.24f),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = rankTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = if (isEn) {
                            "Stamp all 20 heritage relics across North, Hoa Lu, Central & South — saved on your device."
                        } else {
                            "Thu thập 20 dấu mộc Bắc – Hoa Lư – Trung – Nam lưu ngay trên máy (không cần GPS)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.86f),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                SiteFilter.ALL to (if (isEn) "All (${sites.size})" else "Tất cả (${sites.size})"),
                SiteFilter.HOA_LU to (if (isEn) "Hoa Lu – NB" else "Hoa Lư – NB"),
                SiteFilter.NORTH to (if (isEn) "North" else "Miền Bắc"),
                SiteFilter.CENTRAL to (if (isEn) "Central" else "Miền Trung"),
                SiteFilter.SOUTH to (if (isEn) "South" else "Miền Nam"),
                SiteFilter.TREASURES to (if (isEn) "Treasures" else "Bảo vật QG"),
                SiteFilter.STAMPED to (if (isEn) "Stamped ($stampedCount)" else "Đã đóng dấu ($stampedCount)"),
            ).forEach { (item, label) ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("site_filter_${item.name.lowercase()}"),
                )
            }
        }

        filtered.forEach { site ->
            val stampDate = stamps[site.id]
            val isStamped = stampDate != null
            val stampScale by animateFloatAsState(
                targetValue = if (isStamped) 1f else 0.96f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
                label = "stamp_scale",
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = if (isStamped) 1.5.dp else 1.dp,
                    color = if (isStamped) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("heritage_site_card_${site.id}"),
            ) {
                Column {
                    HistoryPhotoGalleryPager(
                        images = site.galleryImages.ifEmpty { listOf(site.imageRes) },
                        contentDescription = if (isEn) site.nameEn else site.nameVi,
                        isEn = isEn,
                        imageHeight = 180.dp,
                        testTagPrefix = "site_${site.id}_gallery",
                        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp),
                        overlayContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xCC1E120B)),
                                            startY = 120f,
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (site.isNationalTreasure) {
                                    Surface(
                                        color = chianColors.goldAccent,
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        Text(
                                            text = if (isEn) "National Treasure" else "Bảo vật Quốc gia",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF28180E),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                if (site.isHoaLuNinhBinh) {
                                    Surface(
                                        color = Color(0xD95A3B2B),
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        Text(
                                            text = if (isEn) "Near Chian Homes" else "Gần Chian Homes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFFF4E4),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = if (isEn) site.nameEn else site.nameVi,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFF5E6),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = Color(0xFFF0C982),
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "${if (isEn) site.locationEn else site.locationVi} • ${if (isEn) site.periodEn else site.periodVi}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFEDE0CE),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        },
                    )

                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isEn) site.descriptionEn else site.descriptionVi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 19.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = chianColors.goldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (isEn) site.observationTipEn else site.observationTipVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onToggleStamp(site.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isStamped) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                contentColor = if (isStamped) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .graphicsLayer {
                                    scaleX = stampScale
                                    scaleY = stampScale
                                }
                                .testTag("stamp_site_${site.id}"),
                        ) {
                            Icon(
                                imageVector = if (isStamped) Icons.Filled.Approval else Icons.Outlined.Approval,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isStamped) {
                                    if (isEn) "Stamped on $stampDate" else "Đã đóng dấu ngày $stampDate"
                                } else {
                                    if (isEn) "Stamp Heritage Passport" else "Đóng dấu Hộ chiếu Di sản"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class QuizMode { QUICK_5, HOA_LU, FULL_20 }

@Composable
fun QuizSection(
    questions: List<HistoryQuizQuestion>,
    isEn: Boolean,
) {
    var mode by rememberSaveable { mutableStateOf(QuizMode.HOA_LU) }
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var isFinished by rememberSaveable { mutableStateOf(false) }

    val activeQuestions = remember(questions, mode) {
        when (mode) {
            QuizMode.QUICK_5 -> questions.take(5)
            QuizMode.HOA_LU -> questions.filter { it.isHoaLuTopic }
            QuizMode.FULL_20 -> questions
        }
    }
    val chianColors = LocalChianColors.current

    fun resetForMode(newMode: QuizMode) {
        mode = newMode
        currentIndex = 0
        selectedOption = -1
        score = 0
        isFinished = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                QuizMode.QUICK_5 to (if (isEn) "Quick 5" else "Nhanh 5 câu"),
                QuizMode.HOA_LU to (if (isEn) "Hoa Lu (8)" else "Hoa Lư – NB (8)"),
                QuizMode.FULL_20 to (if (isEn) "Full (${questions.size})" else "Toàn bộ (${questions.size})"),
            ).forEach { (item, label) ->
                FilterChip(
                    selected = mode == item,
                    onClick = { resetForMode(item) },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("quiz_mode_${item.name.lowercase()}"),
                )
            }
        }

        if (isFinished) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.5.dp, chianColors.goldAccent.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                        DongSonSunMotif(
                            color = chianColors.goldAccent,
                            size = 100.dp,
                            spinDurationMs = 20000,
                        )
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = chianColors.goldAccent,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEn) "Quiz Complete!" else "Hoàn thành trắc nghiệm!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$score / ${activeQuestions.size}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            score >= activeQuestions.size - 1 -> if (isEn) "Master historian of Hoa Lu & Dai Viet!" else "Bạn đúng là bậc thông sử đất Cố đô Hoa Lư!"
                            score >= activeQuestions.size / 2 -> if (isEn) "Great recall of Vietnamese history!" else "Kiến thức Sử Việt rất vững vàng!"
                            else -> if (isEn) "Explore the Timeline tab and try again!" else "Khám phá thêm Dòng thời gian rồi thử lại nhé!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { resetForMode(mode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("quiz_restart_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEn) "Play again" else "Làm lại bộ câu hỏi")
                    }
                }
            }
            return@Column
        }

        val safeIndex = currentIndex.coerceIn(0, (activeQuestions.size - 1).coerceAtLeast(0))
        val question = activeQuestions[safeIndex]
        val options = if (isEn) question.optionsEn else question.optionsVi
        val hasAnswered = selectedOption >= 0
        val isCorrect = selectedOption == question.correctIndex

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isEn) "Question ${safeIndex + 1} / ${activeQuestions.size}" else "Câu ${safeIndex + 1} / ${activeQuestions.size}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = if (isEn) "Score: $score" else "Điểm: $score",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
            )
        }
        LinearProgressIndicator(
            progress = { (safeIndex + 1).toFloat() / activeQuestions.size.toFloat() },
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape),
        )

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (isEn) question.questionEn else question.questionVi,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 24.sp,
                )

                options.forEachIndexed { idx, optText ->
                    val isThisSelected = selectedOption == idx
                    val isThisCorrect = idx == question.correctIndex
                    val bgColor = when {
                        hasAnswered && isThisCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                        hasAnswered && isThisSelected && !isThisCorrect -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }
                    val borderColor = when {
                        hasAnswered && isThisCorrect -> chianColors.success
                        hasAnswered && isThisSelected && !isThisCorrect -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = bgColor,
                        border = BorderStroke(if (hasAnswered && (isThisCorrect || isThisSelected)) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !hasAnswered) {
                                selectedOption = idx
                                if (idx == question.correctIndex) {
                                    score += 1
                                }
                            }
                            .testTag("quiz_option_$idx"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "${'A' + idx}.",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (hasAnswered && isThisCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = chianColors.success,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = hasAnswered,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = if (isCorrect) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isCorrect) {
                                        if (isEn) "Correct!" else "Chính xác!"
                                    } else {
                                        if (isEn) "Good try — historical note:" else "Chưa đúng — ghi chú lịch sử:"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isEn) question.explanationEn else question.explanationVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        if (safeIndex < activeQuestions.lastIndex) {
                            Button(
                                onClick = {
                                    currentIndex = safeIndex + 1
                                    selectedOption = -1
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("quiz_next_button"),
                            ) {
                                Text(if (isEn) "Next question" else "Câu tiếp theo")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { isFinished = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("quiz_finish_button"),
                            ) {
                                Text(if (isEn) "View score summary" else "Xem tổng kết điểm")
                            }
                        }
                    }
                }
            }
        }
    }
}
