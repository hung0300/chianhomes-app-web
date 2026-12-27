package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChianCatalog
import com.example.data.LocalizedContent
import com.example.model.CapacityFilter
import com.example.model.RoomFilterBranch
import com.example.model.RoomType
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MediterraneanOliveDivider
import com.example.ui.components.ScientificMetricCell
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.launchExternalUri
import com.example.ui.viewmodel.ChianUiState

@Composable
fun RoomsScreen(
    uiState: ChianUiState,
    isDarkMode: Boolean,
    onSelectBranchFilter: (RoomFilterBranch) -> Unit,
    onSelectCapacityFilter: (CapacityFilter) -> Unit,
    onToggleCompareTable: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenRoomDetail: (String) -> Unit,
    onBookRoom: (String) -> Unit,
    onOpenHotelBooking: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val l10n = uiState.l10n
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                SectionHeader(
                    eyebrow = l10n.roomsEyebrow,
                    title = l10n.roomsTitle,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ThemeToggleButton(
                        isDarkMode = isDarkMode,
                        onToggle = onToggleTheme,
                        contentDescription = if (l10n.isEn) {
                            if (isDarkMode) "Switch to light mode" else "Switch to dark mode"
                        } else {
                            if (isDarkMode) "Chuyển giao diện ban ngày" else "Chuyển giao diện ban đêm"
                        },
                    )
                    LanguageTogglePill(
                        currentLanguage = uiState.language,
                        onToggle = onToggleLanguage,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RoomFilterBranch.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.branchFilter == filter,
                            onClick = { onSelectBranchFilter(filter) },
                            label = { Text(l10n.label(filter)) },
                            modifier = Modifier.testTag("room_filter_branch_${filter.name.lowercase()}"),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CapacityFilter.entries.forEach { cap ->
                        FilterChip(
                            selected = uiState.capacityFilter == cap,
                            onClick = { onSelectCapacityFilter(cap) },
                            label = { Text(l10n.label(cap)) },
                            modifier = Modifier.testTag("room_filter_cap_${cap.name.lowercase()}"),
                        )
                    }
                    FilterChip(
                        selected = uiState.showCompareTable,
                        onClick = onToggleCompareTable,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text(if (uiState.showCompareTable) l10n.hideCompare else l10n.showCompare) },
                        modifier = Modifier.testTag("rooms_compare_toggle"),
                    )
                }
            }
        }

        item {
            MediterraneanOliveDivider(modifier = Modifier.padding(vertical = 2.dp))
        }

        item {
            AnimatedVisibility(visible = uiState.showCompareTable && uiState.filteredRooms.isNotEmpty()) {
                RoomComparisonMatrix(
                    rooms = uiState.filteredRooms,
                    l10n = l10n,
                    onSelectRoom = onOpenRoomDetail,
                )
            }
        }

        if (uiState.branchFilter == RoomFilterBranch.CHIAN_HOTEL) {
            item {
                val context = LocalContext.current
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rooms_chian_hotel_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.real_chian1_night_walk),
                                contentDescription = "Chian Hotel 75 Trịnh Tú",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = if (l10n.isEn) "Coming soon" else "Sắp đi vào hoạt động",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Chian Hotel • 75 Trịnh Tú",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (l10n.isEn) {
                                    "75 Trinh Tu St, Xuan Thanh Urban Area, Hoa Lu City, Ninh Binh. Opening soon with modern boutique rooms — you can already check rates and reserve online."
                                } else {
                                    "75 Đường Trịnh Tú, Khu đô thị Xuân Thành, TP. Hoa Lư, Ninh Bình. Khách sạn boutique sắp đi vào hoạt động — quý khách đã có thể xem phòng & đặt trước trực tuyến."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = onOpenHotelBooking,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("rooms_book_chian_hotel_btn"),
                                    shape = MaterialTheme.shapes.medium,
                                ) {
                                    Text(if (l10n.isEn) "Book Chian Hotel" else "Đặt Chian Hotel")
                                }
                                OutlinedButton(
                                    onClick = { context.launchExternalUri("https://maps.app.goo.gl/zynbY59mpFyYX5Pt5") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("rooms_chian_hotel_map_btn"),
                                    shape = MaterialTheme.shapes.medium,
                                ) {
                                    Text(if (l10n.isEn) "Google Maps" else "Xem bản đồ")
                                }
                            }
                        }
                    }
                }
            }
        } else if (uiState.filteredRooms.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Hotel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = l10n.emptyRoomsTitle,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = l10n.emptyRoomsDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                onSelectBranchFilter(RoomFilterBranch.ALL)
                                onSelectCapacityFilter(CapacityFilter.ANY)
                            },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text(l10n.resetFilters)
                        }
                    }
                }
            }
        } else {
            items(uiState.filteredRooms, key = { it.id }) { room ->
                RoomFullCard(
                    room = room,
                    l10n = l10n,
                    nights = uiState.bookingDraft.nights,
                    isFavorite = room.id in uiState.favoriteRoomIds,
                    onToggleFavorite = { onToggleFavorite(room.id) },
                    onOpenDetail = { onOpenRoomDetail(room.id) },
                    onBookClick = { onBookRoom(room.id) },
                )
            }
        }
    }
}

@Composable
private fun RoomComparisonMatrix(
    rooms: List<RoomType>,
    l10n: LocalizedContent,
    onSelectRoom: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = l10n.compareMatrixTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.small)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(l10n.colRoom, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.7f))
                Text(l10n.colArea, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.7f))
                Text(l10n.colGuests, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.65f))
                Text(l10n.colRate, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.1f))
            }
            rooms.forEachIndexed { idx, room ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectRoom(room.id) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1.7f)) {
                        Text(
                            text = l10n.roomName(room),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = l10n.roomView(room),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text("${room.areaSqm}m²", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.7f))
                    Text("${room.maxGuests}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.65f))
                    Text(
                        text = ChianCatalog.formatVnd(room.pricePerNightVnd),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1.1f),
                    )
                }
                if (idx < rooms.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }
}

@Composable
private fun RoomFullCard(
    room: RoomType,
    l10n: LocalizedContent,
    nights: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    onBookClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("room_card_${room.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(id = room.imageRes),
                    contentDescription = stringResource(R.string.cd_room_image),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = "${l10n.branchShort(room.branchId)} • ${l10n.roomView(room)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("fav_room_${room.id}"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_favorite),
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = l10n.roomName(room),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = l10n.roomSubtitle(room),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        ScientificMetricCell(l10n.areaLabel, "${room.areaSqm} m²", Modifier.weight(0.8f))
                        ScientificMetricCell(l10n.capacityLabel, l10n.maxGuestsValue(room.maxGuests), Modifier.weight(1f))
                        ScientificMetricCell(l10n.bedLabel, l10n.roomBedSummary(room), Modifier.weight(1.4f))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    l10n.roomAmenities(room).take(3).forEach { amenity ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = amenity,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        if (room.originalPricePerNightVnd != null) {
                            Text(
                                text = ChianCatalog.formatVnd(room.originalPricePerNightVnd),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough,
                            )
                        }
                        Text(
                            text = "${ChianCatalog.formatVnd(room.pricePerNightVnd)} ${l10n.perNight}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = l10n.estimateNights(nights, ChianCatalog.formatVnd(room.pricePerNightVnd * nights)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenDetail,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("room_detail_btn_${room.id}"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(l10n.detailBtn)
                        }
                        Button(
                            onClick = onBookClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("room_book_btn_${room.id}"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(l10n.bookBtn)
                        }
                    }
                }
            }
        }
    }
}

