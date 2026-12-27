package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.HistoricalFigure
import com.example.data.HistoryChapter
import com.example.data.HistorySourceTag
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ThemeToggleButton
import com.example.ui.theme.LocalChianColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KenBurnsArtwork(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    zoomRange: ClosedFloatingPointRange<Float> = 1.0f..1.12f,
    panDistanceDp: Float = 14f,
    durationMs: Int = 14000,
) {
    val transition = rememberInfiniteTransition(label = "ken_burns")
    val scale by transition.animateFloat(
        initialValue = zoomRange.start,
        targetValue = zoomRange.endInclusive,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_scale",
    )
    val panX by transition.animateFloat(
        initialValue = -panDistanceDp,
        targetValue = panDistanceDp,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (durationMs * 1.15f).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_pan_x",
    )
    val panY by transition.animateFloat(
        initialValue = -panDistanceDp * 0.35f,
        targetValue = panDistanceDp * 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (durationMs * 0.9f).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_pan_y",
    )

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = panX * density
                translationY = panY * density
            },
    )
}

@Composable
fun DongSonSunMotif(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    spinDurationMs: Int = 46000,
) {
    val transition = rememberInfiniteTransition(label = "dong_son_spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spinDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drum_angle",
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        rotate(degrees = angle, pivot = center) {
            drawCircle(
                color = color.copy(alpha = 0.25f),
                radius = radius * 0.96f,
                center = center,
                style = Stroke(width = 1.6f),
            )
            drawCircle(
                color = color.copy(alpha = 0.35f),
                radius = radius * 0.78f,
                center = center,
                style = Stroke(width = 2.0f),
            )
            drawCircle(
                color = color.copy(alpha = 0.28f),
                radius = radius * 0.56f,
                center = center,
                style = Stroke(width = 1.4f),
            )
            // Tick notches along outer ring
            val ticks = 28
            for (i in 0 until ticks) {
                val theta = (2.0 * PI * i / ticks).toFloat()
                val p1 = Offset(center.x + cos(theta) * radius * 0.81f, center.y + sin(theta) * radius * 0.81f)
                val p2 = Offset(center.x + cos(theta) * radius * 0.92f, center.y + sin(theta) * radius * 0.92f)
                drawLine(color = color.copy(alpha = 0.32f), start = p1, end = p2, strokeWidth = 1.4f)
            }
            // Iconic 14-point Dong Son solar star
            val rays = 14
            val starPath = Path()
            for (i in 0 until rays * 2) {
                val theta = (PI * i / rays).toFloat()
                val r = if (i % 2 == 0) radius * 0.52f else radius * 0.20f
                val x = center.x + cos(theta) * r
                val y = center.y + sin(theta) * r
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(path = starPath, color = color.copy(alpha = 0.22f))
            drawPath(path = starPath, color = color.copy(alpha = 0.48f), style = Stroke(width = 1.3f))
            drawCircle(color = color.copy(alpha = 0.55f), radius = radius * 0.12f, center = center)
        }
    }
}

@Composable
fun HistoryPhotoGalleryPager(
    images: List<Int>,
    contentDescription: String,
    isEn: Boolean,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 200.dp,
    testTagPrefix: String = "history_gallery",
    overlayContent: (@Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)? = null,
) {
    val safeImages = if (images.isNotEmpty()) images else return
    val pagerState = rememberPagerState(pageCount = { safeImages.size })
    val scope = rememberCoroutineScope()
    val chianColors = LocalChianColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .clip(MaterialTheme.shapes.medium)
                .testTag("${testTagPrefix}_pager"),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                Image(
                    painter = painterResource(id = safeImages[page]),
                    contentDescription = if (isEn) {
                        "$contentDescription — photo ${page + 1} of ${safeImages.size}"
                    } else {
                        "$contentDescription — ảnh ${page + 1}/${safeImages.size}"
                    },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            if (overlayContent != null) {
                overlayContent()
            }

            if (safeImages.size > 1) {
                Surface(
                    color = Color(0xBB1E120B),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, Color(0xFFE0B978).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${safeImages.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF5E6),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (safeImages.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                safeImages.forEachIndexed { idx, resId ->
                    val isSelected = pagerState.currentPage == idx
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) chianColors.goldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                            .testTag("${testTagPrefix}_thumb_${idx + 1}"),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = if (isEn) {
                                    "Select photo ${idx + 1} of $contentDescription"
                                } else {
                                    "Chọn ảnh ${idx + 1} của $contentDescription"
                                },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = if (isSelected) 1f else 0.65f },
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(chianColors.goldAccent),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun AnimatedHeritageHero(
    language: AppLanguage,
    isDarkMode: Boolean,
    chapterCount: Int,
    figureCount: Int,
    siteCount: Int,
    stampedCount: Int,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val isEn = language == AppLanguage.EN
    val chianColors = LocalChianColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(MaterialTheme.shapes.large),
    ) {
        KenBurnsArtwork(
            imageRes = R.drawable.hist_den_vua_dinh,
            contentDescription = if (isEn) "Temple of King Dinh Tien Hoang in Hoa Lu" else "Đền Vua Đinh Tiên Hoàng tại Cố đô Hoa Lư – Ninh Bình",
            modifier = Modifier.fillMaxSize(),
            zoomRange = 1.0f..1.14f,
            panDistanceDp = 16f,
            durationMs = 15000,
        )

        // Warm heritage scrim for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x6622130B),
                            0.42f to Color(0x5522130B),
                            1.0f to Color(0xE81C110A),
                        ),
                    ),
                ),
        )

        // Rotating antique gold Dong Son motif floating subtly on the top-left/right horizon
        DongSonSunMotif(
            color = Color(0xFFF0C982),
            size = 180.dp,
            spinDurationMs = 52000,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 44.dp, end = 6.dp),
        )

        // Top controls row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color(0xCC5A3B2B),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, Color(0xFFE0B978).copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFF2CC85),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (isEn) "VIETNAMESE HISTORY • HOA LU" else "SỬ VIỆT • CỐ ĐÔ HOA LƯ",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFF4E0),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ThemeToggleButton(
                    isDarkMode = isDarkMode,
                    onToggle = onToggleTheme,
                    darkOverlay = true,
                    contentDescription = if (isEn) "Toggle light/dark theme" else "Đổi giao diện ngày/đêm",
                )
                LanguageTogglePill(
                    currentLanguage = language,
                    onToggle = onToggleLanguage,
                    darkOverlay = true,
                )
            }
        }

        // Bottom hero copy + compact heritage stats
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = if (isEn) "Vietnamese History" else "Hào khí Sử Việt",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFFFFF5E6),
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isEn) {
                    "Animated chronicles from Dong Son to Hoa Lu Ancient Capital, figures, authentic treasures & Heritage Passport."
                } else {
                    "Dòng chảy lịch sử từ Đông Sơn, Cố đô Hoa Lư – Ninh Bình, danh nhân, di vật có thật & Hộ chiếu Di sản."
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF0DFC8),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroStatPill(
                    value = "$chapterCount",
                    label = if (isEn) "Eras" else "Hồi sử",
                    accentColor = Color(0xFFF0C982),
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    value = "$figureCount",
                    label = if (isEn) "Figures" else "Danh nhân",
                    accentColor = Color(0xFFF0C982),
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    value = "$siteCount",
                    label = if (isEn) "Relics" else "Di sản",
                    accentColor = Color(0xFFF0C982),
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    value = "$stampedCount/$siteCount",
                    label = if (isEn) "Passport" else "Hộ chiếu",
                    accentColor = chianColors.goldAccent.copy(alpha = 1f),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = Color(0xAA261810),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, Color(0xFFE0B978).copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFEDE0CE),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
fun SourceTagChip(
    sourceTag: HistorySourceTag,
    isEn: Boolean,
    modifier: Modifier = Modifier,
) {
    val chianColors = LocalChianColors.current
    val (bg, fg) = when (sourceTag) {
        HistorySourceTag.OFFICIAL_HISTORY -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        HistorySourceTag.ANECDOTE -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        HistorySourceTag.LEGEND -> chianColors.goldAccent.copy(alpha = 0.22f) to MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = sourceTag.label(isEn),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDetailSheet(
    chapter: HistoryChapter,
    isEn: Boolean,
    hasPrev: Boolean = false,
    hasNext: Boolean = false,
    onPrevChapter: () -> Unit = {},
    onNextChapter: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val chianColors = LocalChianColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (chapter.highlightHoaLu) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = "${chapter.orderLabel} • ${chapter.yearSpan}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (chapter.highlightHoaLu) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_chapter_sheet"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isEn) "Close" else "Đóng",
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HistoryPhotoGalleryPager(
                images = chapter.galleryImages.ifEmpty { listOf(chapter.imageRes) },
                contentDescription = if (isEn) chapter.titleEn else chapter.titleVi,
                isEn = isEn,
                imageHeight = 215.dp,
                testTagPrefix = "chapter_${chapter.id}_gallery",
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isEn) chapter.titleEn else chapter.titleVi,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = (if (isEn) "Capital: " else "Kinh đô: ") + if (isEn) chapter.capitalEn else chapter.capitalVi,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isEn) chapter.storyEn else chapter.storyVi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 23.sp,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, chianColors.goldAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (isEn) "SAME ERA: VIETNAM VS WORLD" else "CÙNG THỜI KỲ: VIỆT NAM & THẾ GIỚI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = chianColors.goldAccent,
                    )
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (isEn) chapter.vietnamEventEn else chapter.vietnamEventVi,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (isEn) chapter.worldEventEn else chapter.worldEventVi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (chapter.highlightHoaLu) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isEn) {
                            "Right next door: Chian Homes sits in Hoa Lu – Ninh Binh, minutes from King Dinh & King Le temples and the Sao Khe River."
                        } else {
                            "Dấu ấn ngay gần bạn: Chian Homes nằm tại Hoa Lư – Ninh Bình, rất thuận tiện ghé thăm Đền Vua Đinh, Đền Vua Lê & sông Sào Khê."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onPrevChapter,
                    enabled = hasPrev,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("chapter_prev_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isEn) "Prev Era" else "Hồi trước")
                }
                Button(
                    onClick = onNextChapter,
                    enabled = hasNext,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("chapter_next_btn"),
                ) {
                    Text(if (isEn) "Next Era" else "Hồi tiếp")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isEn) {
                    "Authentic heritage photographs sourced from Wikimedia Commons; dates and events follow documented history."
                } else {
                    "Ảnh chụp di tích, tư liệu thực tế từ Wikimedia Commons; mốc thời gian và sự kiện bám sát sử liệu."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FigureDetailSheet(
    figure: HistoricalFigure,
    isEn: Boolean,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SourceTagChip(sourceTag = figure.sourceTag, isEn = isEn)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_figure_sheet"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isEn) "Close" else "Đóng",
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HistoryPhotoGalleryPager(
                images = figure.galleryImages.ifEmpty { listOf(figure.imageRes) },
                contentDescription = if (isEn) figure.nameEn else figure.nameVi,
                isEn = isEn,
                imageHeight = 200.dp,
                testTagPrefix = "figure_${figure.id}_gallery",
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isEn) figure.nameEn else figure.nameVi,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${if (isEn) figure.dynastyEn else figure.dynastyVi} • ${figure.years}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isEn) figure.roleEn else figure.roleVi,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isEn) figure.bioEn else figure.bioVi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 23.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isEn) figure.sourceNoteEn else figure.sourceNoteVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp,
                    )
                }
            }
        }
    }
}

