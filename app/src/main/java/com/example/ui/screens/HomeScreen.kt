package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChianCatalog
import com.example.data.LocalizedContent
import com.example.model.BranchId
import com.example.model.GalleryPhoto
import com.example.model.PropertyBranch
import com.example.model.RoomFilterBranch
import com.example.model.RoomType
import com.example.ui.components.FullscreenImageDialog
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MediterraneanOliveDivider
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadge
import com.example.ui.components.StepperRow
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.launchExternalUri
import com.example.ui.theme.LocalChianColors
import com.example.ui.viewmodel.ChianUiState

@Composable
fun HomeScreen(
    uiState: ChianUiState,
    isDarkMode: Boolean,
    onQuickSearchRooms: (RoomFilterBranch, Int, Int) -> Unit,
    onOpenRoomDetail: (String) -> Unit,
    onBookRoom: (String) -> Unit,
    onNavigateToDining: () -> Unit,
    onNavigateToContact: () -> Unit,
    onOpenHotelBooking: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val chianColors = LocalChianColors.current
    val l10n = uiState.l10n
    var quickBranch by remember { mutableStateOf(RoomFilterBranch.ALL) }
    var quickNights by remember { mutableIntStateOf(uiState.bookingDraft.nights) }
    var quickAdults by remember { mutableIntStateOf(uiState.bookingDraft.adults) }
    var selectedGalleryPhoto by remember { mutableStateOf<GalleryPhoto?>(null) }

    selectedGalleryPhoto?.let { photo ->
        FullscreenImageDialog(
            imageRes = photo.imageRes,
            title = l10n.photoTitle(photo),
            subtitle = "${l10n.label(photo.album)} • chianhomes.com",
            closeText = l10n.closeBtn,
            onDismiss = { selectedGalleryPhoto = null },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(318.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.real_hero_night),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        chianColors.heroScrimTop,
                                        chianColors.heroScrimBottom,
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.28f),
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = l10n.locationBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                            Row(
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
                                    currentLanguage = uiState.language,
                                    onToggle = onToggleLanguage,
                                    darkOverlay = true,
                                )
                                Surface(
                                    onClick = { context.launchExternalUri(ChianCatalog.WEBSITE_URL) },
                                    color = Color.Black.copy(alpha = 0.28f),
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                    modifier = Modifier.testTag("hero_website_chip"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Language,
                                            contentDescription = "chianhomes.com",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(bottom = 36.dp)) {
                            Surface(
                                color = Color(0xFFF6EFE4).copy(alpha = 0.94f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                shadowElevation = 4.dp,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.chian_logo_wordmark),
                                    contentDescription = "Chian Homes",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                        .height(64.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = l10n.heroSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Overlapping Quick Booking Card with warm linen surface
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 18.dp)
                        .widthIn(max = 720.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = l10n.quickSearchTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = chianColors.goldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${ChianCatalog.RATING_SCORE}/10 (${l10n.reviewsLabel(ChianCatalog.REVIEW_COUNT)})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                RoomFilterBranch.ALL to l10n.branchAllShort,
                                RoomFilterBranch.CHIAN_1 to l10n.branch1Short,
                                RoomFilterBranch.CHIAN_2 to l10n.branch2Short,
                            ).forEach { (branchOpt, label) ->
                                val selected = quickBranch == branchOpt
                                Surface(
                                    onClick = { quickBranch = branchOpt },
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_branch_${branchOpt.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(6.dp))

                        StepperRow(
                            title = l10n.nightsLabel,
                            subtitle = l10n.checkInOutHint,
                            valueText = l10n.nightValue(quickNights),
                            onDecrement = { quickNights = (quickNights - 1).coerceAtLeast(1) },
                            onIncrement = { quickNights = (quickNights + 1).coerceAtMost(14) },
                            decrementTag = "home_nights_minus",
                            incrementTag = "home_nights_plus",
                            canDecrement = quickNights > 1,
                            canIncrement = quickNights < 14,
                        )

                        StepperRow(
                            title = l10n.guestsLabel,
                            subtitle = l10n.guestsHint,
                            valueText = l10n.guestValue(quickAdults),
                            onDecrement = { quickAdults = (quickAdults - 1).coerceAtLeast(1) },
                            onIncrement = { quickAdults = (quickAdults + 1).coerceAtMost(6) },
                            decrementTag = "home_guests_minus",
                            incrementTag = "home_guests_plus",
                            canDecrement = quickAdults > 1,
                            canIncrement = quickAdults < 6,
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onQuickSearchRooms(quickBranch, quickNights, quickAdults) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_search_rooms_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(
                                text = l10n.viewMatchingRooms,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(26.dp))
            MediterraneanOliveDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            SectionHeader(
                eyebrow = l10n.eyebrowBranches,
                title = l10n.titleBranches,
                actionText = l10n.actionMapContact,
                actionTag = "home_to_contact_button",
                onActionClick = onNavigateToContact,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.branches, key = { it.id.name }) { branch ->
                    BranchHighlightCard(
                        branch = branch,
                        l10n = l10n,
                        onSelectBranch = {
                            if (branch.isComingSoon) {
                                onOpenHotelBooking()
                            } else {
                                val filter = if (branch.id == BranchId.CHIAN_1) {
                                    RoomFilterBranch.CHIAN_1
                                } else {
                                    RoomFilterBranch.CHIAN_2
                                }
                                onQuickSearchRooms(filter, quickNights, quickAdults)
                            }
                        },
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            MediterraneanOliveDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            SectionHeader(
                eyebrow = l10n.eyebrowFeatured,
                title = l10n.titleFeatured,
                actionText = l10n.actionAllRooms,
                actionTag = "home_all_rooms_button",
                onActionClick = { onQuickSearchRooms(RoomFilterBranch.ALL, quickNights, quickAdults) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(uiState.allRooms.take(4), key = { it.id }) { room ->
                    FeaturedRoomCard(
                        room = room,
                        l10n = l10n,
                        onDetailClick = { onOpenRoomDetail(room.id) },
                        onBookClick = { onBookRoom(room.id) },
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            MediterraneanOliveDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            SectionHeader(
                eyebrow = l10n.eyebrowGallery,
                title = l10n.titleGallery,
                actionText = l10n.actionViewAll(uiState.allGalleryPhotos.size),
                actionTag = "home_open_full_gallery",
                onActionClick = onNavigateToDining,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            val mixedPreviewPhotos = remember(uiState.allGalleryPhotos) {
                val c1 = uiState.allGalleryPhotos.filter { it.branchId == BranchId.CHIAN_1 }.take(6)
                val c2 = uiState.allGalleryPhotos.filter { it.branchId == BranchId.CHIAN_2 }.take(6)
                val combined = mutableListOf<GalleryPhoto>()
                val maxLen = maxOf(c1.size, c2.size)
                for (i in 0 until maxLen) {
                    if (i < c1.size) combined.add(c1[i])
                    if (i < c2.size) combined.add(c2[i])
                }
                combined
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(mixedPreviewPhotos, key = { it.id }) { photo ->
                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { selectedGalleryPhoto = photo }
                            .testTag("gallery_photo_${photo.id}"),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = photo.imageRes),
                                contentDescription = l10n.photoTitle(photo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(142.dp),
                            )
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${l10n.branchShort(photo.branchId)} • ${l10n.label(photo.album)}".uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = l10n.photoTitle(photo),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            MediterraneanOliveDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            SectionHeader(
                eyebrow = l10n.eyebrowAmenities,
                title = l10n.titleAmenities,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            AmenitiesGrid(
                l10n = l10n,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun BranchHighlightCard(
    branch: PropertyBranch,
    l10n: LocalizedContent,
    onSelectBranch: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(300.dp)
            .testTag("branch_card_${branch.id.name.lowercase()}"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(id = branch.imageRes),
                    contentDescription = l10n.branchName(branch),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                )
                if (branch.isComingSoon) {
                    Surface(
                        color = LocalChianColors.current.goldAccent,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = l10n.comingSoonBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF28180E),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = l10n.branchDistanceNote(branch),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = l10n.branchName(branch),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = l10n.branchAddress(branch),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                l10n.branchHighlights(branch).take(3).forEach { point ->
                    Text(
                        text = "• $point",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSelectBranch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("branch_action_${branch.id.name.lowercase()}"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                ) {
                    Text(
                        if (branch.isComingSoon) {
                            if (l10n.isEn) "Book Chian Hotel" else "Đặt Chian Hotel"
                        } else {
                            l10n.viewRoomsAtBranch
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedRoomCard(
    room: RoomType,
    l10n: LocalizedContent,
    onDetailClick: () -> Unit,
    onBookClick: () -> Unit,
) {
    val badge = l10n.roomBadge(room)
    Card(
        modifier = Modifier
            .width(276.dp)
            .clickable(onClick = onDetailClick)
            .testTag("featured_room_${room.id}"),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(id = room.imageRes),
                    contentDescription = l10n.roomName(room),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(162.dp),
                )
                if (badge != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = l10n.branchShort(room.branchId),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = l10n.roomName(room),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpecBadge(icon = Icons.Outlined.SquareFoot, label = "${room.areaSqm}m²")
                    SpecBadge(icon = Icons.Outlined.Person, label = l10n.guestValue(room.maxGuests))
                }
                Spacer(modifier = Modifier.height(6.dp))
                SpecBadge(icon = Icons.Outlined.Bed, label = l10n.roomBedSummary(room))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = ChianCatalog.formatVnd(room.pricePerNightVnd),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = l10n.perNight,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onBookClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(48.dp),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(l10n.bookNowShort)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmenitiesGrid(
    l10n: LocalizedContent,
    modifier: Modifier = Modifier,
) {
    val icons = listOf(
        Icons.Filled.Pool,
        Icons.Filled.Wifi,
        Icons.Filled.Coffee,
        Icons.Filled.Restaurant,
        Icons.Filled.DirectionsBike,
        Icons.Filled.LocalParking,
    )
    val items = l10n.amenitiesList.zip(icons) { (title, subtitle), icon ->
        Triple(icon, title, subtitle)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { (icon, title, subtitle) ->
                    AmenityTile(
                        icon = icon,
                        title = title,
                        subtitle = subtitle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AmenityTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val oliveColor = LocalChianColors.current.oliveAccent
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                color = oliveColor.copy(alpha = 0.16f),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = oliveColor,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}


