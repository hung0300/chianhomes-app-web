package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ChianGalleryData
import com.example.data.LocalizedContent
import com.example.model.BranchId
import com.example.model.GalleryAlbum
import com.example.model.GalleryBranchFilter
import com.example.model.GalleryPhoto
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MediterraneanOliveDivider
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.launchExternalUri
import com.example.ui.theme.LocalChianColors
import com.example.ui.viewmodel.ChianUiState
import kotlinx.coroutines.launch

private enum class PixiesetLayoutMode {
    FINE_GRID,
    LOOKBOOK,
}

@Composable
fun GalleryScreen(
    uiState: ChianUiState,
    isDarkMode: Boolean,
    onSelectBranchFilter: (GalleryBranchFilter) -> Unit,
    onSelectAlbumFilter: (GalleryAlbum?) -> Unit,
    onOpenHotelBooking: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val l10n = uiState.l10n
    val photos = uiState.filteredGalleryPhotos
    var lightboxInitialIndex by remember { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val availableAlbums = remember(uiState.galleryBranchFilter) {
        when (uiState.galleryBranchFilter) {
            GalleryBranchFilter.ALL -> GalleryAlbum.entries
            GalleryBranchFilter.CHIAN_1 -> GalleryAlbum.entries.filter { it.branchId == BranchId.CHIAN_1 }
            GalleryBranchFilter.CHIAN_2 -> GalleryAlbum.entries.filter { it.branchId == BranchId.CHIAN_2 }
            GalleryBranchFilter.CHIAN_HOTEL -> emptyList()
        }
    }

    val coverImageRes = remember(uiState.galleryBranchFilter) {
        when (uiState.galleryBranchFilter) {
            GalleryBranchFilter.CHIAN_2 -> R.drawable.real_chian2_aerial
            GalleryBranchFilter.CHIAN_HOTEL -> R.drawable.real_chian1_night_walk
            else -> R.drawable.real_hero_night
        }
    }

    lightboxInitialIndex?.let { initialIdx ->
        if (photos.isNotEmpty()) {
            PixiesetLightboxDialog(
                photos = photos,
                initialIndex = initialIdx.coerceIn(0, photos.lastIndex),
                l10n = l10n,
                onDismiss = { lightboxInitialIndex = null },
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                PixiesetCoverAndHeader(
                    coverImageRes = coverImageRes,
                    showingCount = photos.size,
                    branchFilter = uiState.galleryBranchFilter,
                    albumFilter = uiState.galleryAlbumFilter,
                    availableAlbums = availableAlbums,
                    language = uiState.language,
                    isDarkMode = isDarkMode,
                    l10n = l10n,
                    onToggleLanguage = onToggleLanguage,
                    onToggleTheme = onToggleTheme,
                    onViewCollectionClick = {
                        scope.launch { listState.animateScrollToItem(1) }
                    },
                    onSelectBranchFilter = onSelectBranchFilter,
                    onSelectAlbumFilter = onSelectAlbumFilter,
                )
            }

                if (uiState.galleryBranchFilter == GalleryBranchFilter.CHIAN_HOTEL && photos.isEmpty()) {
                    item(key = "chian_hotel_placeholder_lb") {
                        ChianHotelGalleryPlaceholderCard(
                            l10n = l10n,
                            onOpenHotelBooking = onOpenHotelBooking,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                } else {
                // Refined Pixieset Lookbook rhythm: spacious matted single & paired spreads
                var cursor = 0
                val chunks = mutableListOf<List<Pair<Int, GalleryPhoto>>>()
                var takeSingle = true
                while (cursor < photos.size) {
                    if (takeSingle || cursor + 1 >= photos.size) {
                        chunks.add(listOf(cursor to photos[cursor]))
                        cursor += 1
                    } else {
                        chunks.add(listOf(cursor to photos[cursor], (cursor + 1) to photos[cursor + 1]))
                        cursor += 2
                    }
                    takeSingle = !takeSingle
                }

                itemsIndexed(
                    items = chunks,
                    key = { _, group -> group.first().second.id + "_lb" },
                ) { _, group ->
                    if (group.size == 1) {
                        val (idx, photo) = group.first()
                        PixiesetLookbookSingleSpread(
                            photo = photo,
                            displayIndex = idx + 1,
                            l10n = l10n,
                            onClick = { lightboxInitialIndex = idx },
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            group.forEach { (idx, photo) ->
                                PixiesetLookbookPairFrame(
                                    photo = photo,
                                    l10n = l10n,
                                    onClick = { lightboxInitialIndex = idx },
                                    modifier = Modifier.weight(1f),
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
private fun PixiesetCoverAndHeader(
    coverImageRes: Int,
    showingCount: Int,
    branchFilter: GalleryBranchFilter,
    albumFilter: GalleryAlbum?,
    availableAlbums: List<GalleryAlbum>,
    language: AppLanguage,
    isDarkMode: Boolean,
    l10n: LocalizedContent,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onViewCollectionClick: () -> Unit,
    onSelectBranchFilter: (GalleryBranchFilter) -> Unit,
    onSelectAlbumFilter: (GalleryAlbum?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Signature Pixieset Full-Bleed Cover
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = coverImageRes),
                contentDescription = l10n.galleryCoverTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x6622160F),
                                Color(0x9922160F),
                                Color(0xAA1B110B),
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ThemeToggleButton(
                    isDarkMode = isDarkMode,
                    onToggle = onToggleTheme,
                    darkOverlay = true,
                    contentDescription = if (l10n.isEn) {
                        if (isDarkMode) "Switch to light mode" else "Switch to dark mode"
                    } else {
                        if (isDarkMode) "Chuyển giao diện ban ngày" else "Chuyển giao diện ban đêm"
                    },
                )
                LanguageTogglePill(
                    currentLanguage = language,
                    onToggle = onToggleLanguage,
                    darkOverlay = true,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = l10n.galleryCoverEyebrow,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.4.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.65f)),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = l10n.galleryCoverTitle,
                    style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 1.5.sp),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${l10n.galleryCoverSubtitle}  •  ${l10n.photosCountLabel(showingCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.4.sp,
                    color = Color.White.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = onViewCollectionClick,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(2.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.88f)),
                    modifier = Modifier.testTag("pixieset_view_collection"),
                ) {
                    Text(
                        text = l10n.galleryCoverCta,
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    )
                }
            }
        }

        // Minimalist Pixieset Collection Navigation Bar (Underline Tabs!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 12.dp, bottom = 6.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                ) {
                    GalleryBranchFilter.entries.forEach { filter ->
                        val selected = branchFilter == filter
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { onSelectBranchFilter(filter) }
                                .padding(vertical = 8.dp)
                                .testTag("gallery_branch_${filter.name.lowercase()}"),
                        ) {
                            Text(
                                text = l10n.label(filter),
                                style = MaterialTheme.typography.labelLarge,
                                letterSpacing = 1.4.sp,
                                maxLines = 1,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 36.dp else 0.dp)
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Delicate Horizontal Album Sub-bar (Pixieset Set Names)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (branchFilter != GalleryBranchFilter.CHIAN_2) {
                    PixiesetAlbumTextTab(
                        label = "${l10n.allPhotosTab} (${if (branchFilter == GalleryBranchFilter.CHIAN_1) ChianGalleryData.countByBranch(BranchId.CHIAN_1) else ChianGalleryData.allPhotos.size})",
                        selected = albumFilter == null,
                        onClick = { onSelectAlbumFilter(null) },
                        testTag = "gallery_album_all",
                    )
                }
                availableAlbums.forEach { album ->
                    val count = remember(album) { ChianGalleryData.countByAlbum(album) }
                    PixiesetAlbumTextTab(
                        label = "${l10n.label(album)} ($count)",
                        selected = albumFilter == album,
                        onClick = { onSelectAlbumFilter(album) },
                        testTag = "gallery_album_${album.name.lowercase()}",
                    )
                }
            }

            MediterraneanOliveDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
private fun PixiesetAlbumTextTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.testTag(testTag),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}

@Composable
private fun PixiesetCleanTile(
    photo: GalleryPhoto,
    l10n: LocalizedContent,
    onClick: () -> Unit,
) {
    // Pure, uncluttered fine-art print tile with zero noisy overlays (signature Pixieset aesthetic)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(photo.aspectRatio)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .testTag("gal_tile_${photo.id}"),
    ) {
        Image(
            painter = painterResource(id = photo.imageRes),
            contentDescription = l10n.photoTitle(photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PixiesetLookbookSingleSpread(
    photo: GalleryPhoto,
    displayIndex: Int,
    l10n: LocalizedContent,
    onClick: () -> Unit,
) {
    // Creamy matted print spread
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
            .testTag("gal_editorial_${photo.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Image(
                painter = painterResource(id = photo.imageRes),
                contentDescription = l10n.photoTitle(photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(photo.aspectRatio.coerceIn(0.85f, 1.72f)),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = l10n.photoTitle(photo),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${String.format("%02d", displayIndex)}  •  ${l10n.branchShort(photo.branchId).uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PixiesetLookbookPairFrame(
    photo: GalleryPhoto,
    l10n: LocalizedContent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("gal_pair_${photo.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Image(
                painter = painterResource(id = photo.imageRes),
                contentDescription = l10n.photoTitle(photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.88f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = l10n.label(photo.album).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PixiesetLightboxDialog(
    photos: List<GalleryPhoto>,
    initialIndex: Int,
    l10n: LocalizedContent,
    onDismiss: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { photos.size })
    val scope = rememberCoroutineScope()
    val stripState = rememberLazyListState()
    val currentPhoto = photos[pagerState.currentPage]
    var autoRotateLandscape by remember { mutableStateOf(true) }

    LaunchedEffect(pagerState.currentPage) {
        stripState.animateScrollToItem((pagerState.currentPage - 2).coerceAtLeast(0))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF81A130F)),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val photo = photos[page]
                val painter = painterResource(id = photo.imageRes)
                val isLandscapePhoto = painter.intrinsicSize.width > painter.intrinsicSize.height * 1.12f ||
                    photo.aspectRatio > 1.12f
                var scale by remember(page) { mutableFloatStateOf(1f) }
                var offset by remember(page) { mutableStateOf(Offset.Zero) }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.4f
                                    }
                                },
                            )
                        }
                        .pointerInput(page, scale) {
                            if (scale > 1f) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextScale = (scale * zoom).coerceIn(1f, 4f)
                                    scale = nextScale
                                    offset = if (nextScale > 1f) offset + pan else Offset.Zero
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val isPortraitScreen = maxHeight > maxWidth
                    val shouldRotate = autoRotateLandscape && isPortraitScreen && isLandscapePhoto
                    val imgModifier = if (shouldRotate) {
                        Modifier
                            .requiredSize(
                                width = (maxHeight - 130.dp).coerceAtLeast(240.dp),
                                height = (maxWidth - 16.dp).coerceAtLeast(200.dp),
                            )
                            .graphicsLayer(
                                rotationZ = 90f,
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y,
                            )
                    } else {
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 72.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y,
                            )
                    }
                    Image(
                        painter = painter,
                        contentDescription = l10n.photoTitle(photo),
                        contentScale = ContentScale.Fit,
                        modifier = imgModifier,
                    )
                }
            }

            // Minimalist top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = l10n.photoTitle(currentPhoto),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF6EFE3),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${pagerState.currentPage + 1} / ${photos.size}  •  ${l10n.branchShort(currentPhoto.branchId)}  •  ${l10n.doubleTapHint}",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.5.sp,
                        color = Color(0xFFDCCBB3),
                    )
                }
                IconButton(
                    onClick = { autoRotateLandscape = !autoRotateLandscape },
                    modifier = Modifier.testTag("lightbox_rotate_toggle"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ScreenRotation,
                        contentDescription = if (l10n.isEn) "Toggle auto-rotate landscape photos" else "Bật/tắt tự xoay ảnh ngang",
                        tint = if (autoRotateLandscape) Color(0xFFF6EFE3) else Color(0xFF9C8D7E),
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("lightbox_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = l10n.closeBtn,
                        tint = Color(0xFFF6EFE3),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            if (pagerState.currentPage > 0) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp),
                ) {
                    IconButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        },
                        modifier = Modifier.testTag("lightbox_prev"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous",
                            tint = Color(0xFFF6EFE3),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
            if (pagerState.currentPage < photos.lastIndex) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp),
                ) {
                    IconButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        },
                        modifier = Modifier.testTag("lightbox_next"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = Color(0xFFF6EFE3),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            // Minimalist bottom filmstrip
            LazyRow(
                state = stripState,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                        ),
                    )
                    .padding(top = 18.dp, bottom = 24.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(photos) { idx, photo ->
                    val selected = idx == pagerState.currentPage
                    Surface(
                        shape = RoundedCornerShape(2.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 0.5.dp,
                            color = if (selected) Color(0xFFF6EFE3) else Color.White.copy(alpha = 0.25f),
                        ),
                        modifier = Modifier
                            .size(width = if (selected) 62.dp else 48.dp, height = 46.dp)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            },
                    ) {
                        Image(
                            painter = painterResource(id = photo.imageRes),
                            contentDescription = l10n.photoTitle(photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(2.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChianHotelGalleryPlaceholderCard(
    l10n: LocalizedContent,
    onOpenHotelBooking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val chianColors = LocalChianColors.current
    val isEn = l10n.isEn

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gallery_chian_hotel_placeholder"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.real_chian1_night_walk),
                    contentDescription = if (isEn) "Chian Hotel preview" else "Hình đại diện Chian Hotel",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Black.copy(alpha = 0.62f),
                                ),
                            ),
                        ),
                )
                Surface(
                    color = chianColors.goldAccent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                ) {
                    Text(
                        text = l10n.comingSoonBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF28180E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(
                        text = if (isEn) "Chian Hotel • 75 Trinh Tu" else "Chian Hotel • 75 Trịnh Tú",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF8F0),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isEn) {
                            "Photo album will be updated upon grand opening"
                        } else {
                            "Bộ sưu tập ảnh thực tế sẽ cập nhật ngay khi khai trương"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF6EFE3).copy(alpha = 0.92f),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isEn) {
                        "Chian Hotel is preparing to welcome guests at 75 Trinh Tu, Hoa Lu, Ninh Binh. You can already check availability and reserve early online or preview the map location."
                    } else {
                        "Chian Hotel đang hoàn thiện tại số 75 Trịnh Tú, Hoa Lư, Ninh Bình. Quý khách có thể xem lịch phòng & đặt sớm trực tuyến hoặc xem vị trí trên bản đồ."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onOpenHotelBooking,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gallery_hotel_book_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Book Hotel" else "Đặt Chian Hotel",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            context.launchExternalUri(
                                "https://www.google.com/maps/search/?api=1&query=20.2732,105.9641",
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gallery_hotel_map_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Location" else "Xem vị trí",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

