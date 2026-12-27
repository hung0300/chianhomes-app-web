package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NinhBinhAttractionsData
import com.example.data.NinhBinhOrigin
import com.example.data.NinhBinhSpot
import com.example.data.SpotCategory
import com.example.ui.components.SectionHeader
import com.example.ui.components.launchExternalUri
import com.example.ui.theme.LocalChianColors
import java.util.Locale
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.tan

private data class MapBounds(
    val imageRes: Int,
    val aspectRatio: Float,
    val latNorth: Double,
    val latSouth: Double,
    val lngWest: Double,
    val lngEast: Double,
) {
    fun contains(lat: Double, lng: Double): Boolean =
        lat in latSouth..latNorth && lng in lngWest..lngEast

    private fun mercY(lat: Double): Double {
        val rad = Math.toRadians(lat)
        return ln(tan(rad) + 1.0 / cos(rad))
    }

    fun project(lat: Double, lng: Double, widthPx: Float, heightPx: Float): Offset {
        val nx = ((lng - lngWest) / (lngEast - lngWest)).toFloat()
        val myN = mercY(latNorth)
        val myS = mercY(latSouth)
        val ny = ((myN - mercY(lat)) / (myN - myS)).toFloat()
        return Offset(x = nx * widthPx, y = ny * heightPx)
    }
}

private val HOA_LU_MAP_BOUNDS = MapBounds(
    imageRes = R.drawable.map_ninh_binh_hoalu,
    aspectRatio = 1080f / 1007f,
    latNorth = 20.305,
    latSouth = 20.200,
    lngWest = 105.875,
    lngEast = 105.995,
)

private val OVERVIEW_MAP_BOUNDS = MapBounds(
    imageRes = R.drawable.map_ninh_binh_overview,
    aspectRatio = 1080f / 796f,
    latNorth = 20.415,
    latSouth = 20.055,
    lngWest = 105.595,
    lngEast = 106.115,
)

private fun shortPinLabel(spotId: String, isEn: Boolean): String = when (spotId) {
    "hang_mua" -> if (isEn) "Mua Cave" else "Hang Múa"
    "pho_co_hoa_lu" -> if (isEn) "Old Town" else "Phố cổ"
    "trang_an" -> "Tràng An"
    "tam_coc" -> "Tam Cốc"
    "bich_dong" -> "Bích Động"
    "co_do_hoa_lu" -> if (isEn) "Hoa Lu Cap." else "Cố đô"
    "am_tien" -> "Am Tiên"
    "thung_nham" -> "Thung Nham"
    "bai_dinh" -> "Bái Đính"
    "van_long" -> "Vân Long"
    "dong_chuong" -> "Đồng Chương"
    "cuc_phuong" -> "Cúc Phương"
    "phat_diem" -> "Phát Diệm"
    else -> ""
}

private fun formatKm(km: Double): String = String.format(Locale.US, "%.1f km", km)

@Composable
fun NinhBinhDistanceGuideSection(
    isEn: Boolean,
) {
    val context = LocalContext.current
    val chianColors = LocalChianColors.current
    val spots = NinhBinhAttractionsData.spots

    var selectedOrigin by rememberSaveable { mutableStateOf(NinhBinhOrigin.CHIAN_1) }
    var selectedCategory by rememberSaveable { mutableStateOf<SpotCategory?>(null) }
    var selectedSpotId by rememberSaveable { mutableStateOf(spots.first().id) }
    var showOverviewMap by rememberSaveable { mutableStateOf(false) }
    var showFullscreenMap by remember { mutableStateOf(false) }
    var popupSpotId by remember { mutableStateOf<String?>(null) }
    val popupSpot = popupSpotId?.let { id -> spots.firstOrNull { it.id == id } }

    val filteredSpots = remember(spots, selectedCategory) {
        if (selectedCategory == null) spots else spots.filter { it.category == selectedCategory }
    }

    val selectedSpot = remember(spots, selectedSpotId, filteredSpots) {
        filteredSpots.firstOrNull { it.id == selectedSpotId }
            ?: filteredSpots.firstOrNull()
            ?: spots.first()
    }

    // Automatically show province map when the selected spot is outside the zoomed Hoa Lu frame
    val effectiveBounds = if (showOverviewMap || !HOA_LU_MAP_BOUNDS.contains(selectedSpot.lat, selectedSpot.lng)) {
        OVERVIEW_MAP_BOUNDS
    } else {
        HOA_LU_MAP_BOUNDS
    }

    val selectedDistanceKm = selectedSpot.distanceFrom(selectedOrigin)
    val selectedMinutes = selectedSpot.minutesEstimate(selectedDistanceKm)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = if (isEn) "Explore Ninh Binh" else "Cẩm nang du lịch Ninh Bình",
            title = if (isEn) "Famous Attractions in Ninh Binh" else "Các địa điểm nổi tiếng tại Ninh Bình",
        )

        Text(
            text = if (isEn) {
                "Real photos, 2025–2026 ticket prices, and accurate pinned map with distances from Chian 1, Chian 2 & Chian Hotel (opening soon)."
            } else {
                "Ảnh chụp thực tế, giá vé tham khảo 2025–2026 và bản đồ địa hình định vị chính xác khoảng cách từ Chian 1, Chian 2 & Chian Hotel (sắp khai trương)."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Origin switcher: Chian 1, Chian 2 & Chian Hotel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NinhBinhOrigin.entries.forEach { origin ->
                val active = selectedOrigin == origin
                Surface(
                    onClick = { selectedOrigin = origin },
                    shape = MaterialTheme.shapes.medium,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("nb_origin_${origin.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (isEn) origin.shortEn else origin.shortVi,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Accurate pinned real topographic map card (offline-ready, exact Web Mercator pins)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${if (isEn) selectedOrigin.shortEn else selectedOrigin.shortVi} → ${if (isEn) selectedSpot.nameEn.substringBefore(" (") else selectedSpot.nameVi.substringBefore(" (")}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "~${formatKm(selectedDistanceKm)} • ~$selectedMinutes ${if (isEn) "min drive" else "phút di chuyển"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    IconButton(
                        onClick = { context.launchExternalUri(selectedSpot.googleMapsDirectionsUrl(selectedOrigin)) },
                        modifier = Modifier.testTag("nb_open_google_maps_app"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = if (isEn) "Open in Google Maps" else "Mở trong Google Maps",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Map scope toggle: Hoa Lu close-up vs Full Ninh Binh province
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        false to (if (isEn) "Hoa Lu Zoom" else "Hoa Lư & lân cận"),
                        true to (if (isEn) "Full Province" else "Toàn tỉnh Ninh Bình"),
                    ).forEach { (overview, label) ->
                        val active = (effectiveBounds == OVERVIEW_MAP_BOUNDS) == overview
                        Surface(
                            onClick = {
                                showOverviewMap = overview
                                if (!overview && !HOA_LU_MAP_BOUNDS.contains(selectedSpot.lat, selectedSpot.lng)) {
                                    selectedSpotId = "hang_mua"
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            color = if (active) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag(if (overview) "nb_map_mode_overview" else "nb_map_mode_hoalu"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Map,
                                    contentDescription = null,
                                    tint = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                InteractiveNinhBinhMap(
                    effectiveBounds = effectiveBounds,
                    filteredSpots = filteredSpots,
                    selectedSpot = selectedSpot,
                    selectedOrigin = selectedOrigin,
                    isEn = isEn,
                    isFullscreen = false,
                    onSelectOrigin = { selectedOrigin = it },
                    onTapSpotPin = { spot ->
                        selectedSpotId = spot.id
                        popupSpotId = spot.id
                    },
                    onToggleFullscreen = { showFullscreenMap = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(effectiveBounds.aspectRatio)
                        .clip(MaterialTheme.shapes.small),
                )

                if (showFullscreenMap) {
                    var fullscreenPopupId by remember { mutableStateOf<String?>(null) }
                    val fsPopupSpot = fullscreenPopupId?.let { id -> spots.firstOrNull { it.id == id } }
                    Dialog(
                        onDismissRequest = {
                            showFullscreenMap = false
                            fullscreenPopupId = null
                        },
                        properties = DialogProperties(
                            usePlatformDefaultWidth = false,
                            decorFitsSystemWindows = false,
                        ),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 42.dp, bottom = 16.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEn) "Ninh Binh Map" else "Bản đồ du lịch Ninh Bình",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = if (isEn) "Pinch with 2 fingers to zoom • Tap pin for details" else "Chụm 2 ngón để phóng to • Chạm điểm để xem chi tiết",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            showFullscreenMap = false
                                            fullscreenPopupId = null
                                        },
                                        modifier = Modifier.testTag("nb_map_fullscreen_close"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = if (isEn) "Close fullscreen map" else "Đóng bản đồ toàn màn hình",
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(
                                        false to (if (isEn) "Hoa Lu Zoom" else "Hoa Lư & lân cận"),
                                        true to (if (isEn) "Full Province" else "Toàn tỉnh Ninh Bình"),
                                    ).forEach { (overview, label) ->
                                        val active = (effectiveBounds == OVERVIEW_MAP_BOUNDS) == overview
                                        Surface(
                                            onClick = {
                                                showOverviewMap = overview
                                                if (!overview && !HOA_LU_MAP_BOUNDS.contains(selectedSpot.lat, selectedSpot.lng)) {
                                                    selectedSpotId = "hang_mua"
                                                }
                                            },
                                            shape = MaterialTheme.shapes.small,
                                            color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .background(Color(0xFFDFD8CA).copy(alpha = 0.35f))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val targetRatio = effectiveBounds.aspectRatio
                                    val boxRatio = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else targetRatio
                                    val fittedMapModifier = if (boxRatio > targetRatio) {
                                        Modifier
                                            .height(maxHeight)
                                            .aspectRatio(targetRatio)
                                    } else {
                                        Modifier
                                            .width(maxWidth)
                                            .aspectRatio(targetRatio)
                                    }

                                    InteractiveNinhBinhMap(
                                        effectiveBounds = effectiveBounds,
                                        filteredSpots = filteredSpots,
                                        selectedSpot = selectedSpot,
                                        selectedOrigin = selectedOrigin,
                                        isEn = isEn,
                                        isFullscreen = true,
                                        onSelectOrigin = { selectedOrigin = it },
                                        onTapSpotPin = { spot ->
                                            selectedSpotId = spot.id
                                            fullscreenPopupId = spot.id
                                        },
                                        onToggleFullscreen = {
                                            showFullscreenMap = false
                                            fullscreenPopupId = null
                                        },
                                        modifier = fittedMapModifier
                                            .clip(MaterialTheme.shapes.medium),
                                    )

                                    // Translucent bottom card inside fullscreen map (keeps map clear above)
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = fsPopupSpot != null,
                                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                    ) {
                                        if (fsPopupSpot != null) {
                                            FullscreenSpotBottomCard(
                                                spot = fsPopupSpot,
                                                selectedOrigin = selectedOrigin,
                                                isEn = isEn,
                                                onDismiss = { fullscreenPopupId = null },
                                                onOpenDirections = {
                                                    context.launchExternalUri(fsPopupSpot.googleMapsDirectionsUrl(selectedOrigin))
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (popupSpot != null && !showFullscreenMap) {
                    NinhBinhSpotPopupDialog(
                        spot = popupSpot,
                        selectedOrigin = selectedOrigin,
                        isEn = isEn,
                        onDismiss = { popupSpotId = null },
                        onOpenDirections = {
                            context.launchExternalUri(popupSpot.googleMapsDirectionsUrl(selectedOrigin))
                        },
                    )
                }

                // Quick origin distance comparison strip right below map
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val closest = NinhBinhOrigin.entries.minByOrNull { selectedSpot.distanceFrom(it) }
                    NinhBinhOrigin.entries.forEach { origin ->
                        val km = selectedSpot.distanceFrom(origin)
                        val isClosest = origin == closest
                        val label = when (origin) {
                            NinhBinhOrigin.CHIAN_1 -> "Chian 1"
                            NinhBinhOrigin.CHIAN_2 -> "Chian 2"
                            NinhBinhOrigin.CHIAN_HOTEL -> "Chian Hotel*"
                        }
                        Surface(
                            onClick = { selectedOrigin = origin },
                            shape = MaterialTheme.shapes.small,
                            color = if (isClosest) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selectedOrigin == origin) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = if (isClosest) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isClosest) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = formatKm(km),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text(if (isEn) "All (${spots.size})" else "Tất cả (${spots.size})", maxLines = 1) },
                modifier = Modifier.testTag("nb_cat_all"),
            )
            SpotCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label(isEn), maxLines = 1) },
                    modifier = Modifier.testTag("nb_cat_${cat.name.lowercase()}"),
                )
            }
        }

        // Ordered attraction cards: selected spot first, then closest to chosen Chian origin
        val orderedSpots = remember(filteredSpots, selectedOrigin, selectedSpot.id) {
            filteredSpots.sortedWith(
                compareByDescending<NinhBinhSpot> { it.id == selectedSpot.id }
                    .thenBy { it.distanceFrom(selectedOrigin) },
            )
        }

        orderedSpots.forEach { spot ->
            NinhBinhSpotCard(
                spot = spot,
                isSelected = spot.id == selectedSpot.id,
                selectedOrigin = selectedOrigin,
                isEn = isEn,
                onSelect = { selectedSpotId = spot.id },
                onOpenDirections = {
                    context.launchExternalUri(spot.googleMapsDirectionsUrl(selectedOrigin))
                },
            )
        }

        Text(
            text = if (isEn) {
                "* Chian Hotel (75 Trinh Tu) is opening soon. Map © Esri / OpenStreetMap. Real photos from Wikimedia Commons; ticket prices & distances are reference estimates (2025–2026)."
            } else {
                "* Chian Hotel (75 Trịnh Tú) sắp đi vào hoạt động. Bản đồ nền © Esri / OpenStreetMap. Ảnh thực tế từ Wikimedia Commons; giá vé và khoảng cách mang tính tham khảo (2025–2026)."
            },
            style = MaterialTheme.typography.labelSmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BranchMapPin(
    label: String,
    bg: Color,
    pt: Offset,
    active: Boolean,
    textColor: Color = Color.White,
    onClick: () -> Unit,
) {
    val halfPx = with(LocalDensity.current) { 24.dp.toPx() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset { IntOffset((pt.x - halfPx).roundToInt(), (pt.y - halfPx).roundToInt()) }
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Surface(
            shape = CircleShape,
            color = bg,
            border = BorderStroke(if (active) 2.5.dp else 1.5.dp, Color.White),
            shadowElevation = if (active) 6.dp else 3.dp,
            modifier = Modifier.size(if (active) 28.dp else 23.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                )
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF28180E),
        )
    }
}

@Composable
private fun NinhBinhSpotCard(
    spot: NinhBinhSpot,
    isSelected: Boolean,
    selectedOrigin: NinhBinhOrigin,
    isEn: Boolean,
    onSelect: () -> Unit,
    onOpenDirections: () -> Unit,
) {
    val chianColors = LocalChianColors.current
    val closerToC2 = spot.roadKmChian2 < spot.roadKmChian1

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("nb_spot_card_${spot.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        ),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
            ) {
                Image(
                    painter = painterResource(id = spot.imageRes),
                    contentDescription = if (isEn) spot.nameEn else spot.nameVi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC1E120B)),
                                startY = 110f,
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = Color(0xCC432A1C),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = spot.category.label(isEn),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF5E6),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = if (spot.isFreeEntry) chianColors.success else chianColors.goldAccent,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = if (isEn) spot.ticketEn else spot.ticketVi,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (spot.isFreeEntry) Color.White else Color(0xFF28180E),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = if (isEn) spot.nameEn else spot.nameVi,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF5E6),
                    )
                    Text(
                        text = if (isEn) "Real photo • ${spot.photoSource}" else "Ảnh thực tế • ${spot.photoSource}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Color(0xFFEDE0CE).copy(alpha = 0.85f),
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) spot.descriptionEn else spot.descriptionVi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 19.sp,
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ConfirmationNumber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (isEn) spot.ticketDetailEn else spot.ticketDetailVi,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (isEn) spot.openHoursEn else spot.openHoursVi,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Dual distance pills from Chian 1 and Chian 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DistancePill(
                        branchLabel = "Chian 1",
                        distance = formatKm(spot.roadKmChian1),
                        minutes = "~${spot.minutesEstimate(spot.roadKmChian1)} ${if (isEn) "min" else "phút"}",
                        isCloser = !closerToC2,
                        isEn = isEn,
                        modifier = Modifier.weight(1f),
                    )
                    DistancePill(
                        branchLabel = "Chian 2",
                        distance = formatKm(spot.roadKmChian2),
                        minutes = "~${spot.minutesEstimate(spot.roadKmChian2)} ${if (isEn) "min" else "phút"}",
                        isCloser = closerToC2,
                        isEn = isEn,
                        modifier = Modifier.weight(1f),
                    )
                }

                Button(
                    onClick = onOpenDirections,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("nb_directions_${spot.id}"),
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEn) {
                            "Directions from ${selectedOrigin.shortEn.substringBefore(" (")}"
                        } else {
                            "Chỉ đường từ ${selectedOrigin.shortVi.substringBefore(" (")}"
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DistancePill(
    branchLabel: String,
    distance: String,
    minutes: String,
    isCloser: Boolean,
    isEn: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (isCloser) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            1.dp,
            if (isCloser) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = if (isCloser) "$branchLabel • ${if (isEn) "Closer" else "Gần hơn"}" else branchLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = if (isCloser) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isCloser) FontWeight.Bold else FontWeight.Medium,
            )
            Text(
                text = "$distance ($minutes)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun InteractiveNinhBinhMap(
    effectiveBounds: MapBounds,
    filteredSpots: List<NinhBinhSpot>,
    selectedSpot: NinhBinhSpot,
    selectedOrigin: NinhBinhOrigin,
    isEn: Boolean,
    isFullscreen: Boolean,
    onSelectOrigin: (NinhBinhOrigin) -> Unit,
    onTapSpotPin: (NinhBinhSpot) -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chianColors = LocalChianColors.current
    val chian1Color = MaterialTheme.colorScheme.primary
    val chian2Color = chianColors.oliveAccent
    val chianHotelColor = chianColors.goldAccent
    val routeColor = MaterialTheme.colorScheme.secondary

    var mapZoom by remember(effectiveBounds) { mutableFloatStateOf(1f) }
    var mapPanX by remember(effectiveBounds) { mutableFloatStateOf(0f) }
    var mapPanY by remember(effectiveBounds) { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier = modifier) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val density = LocalDensity.current
        val pinHalfPx = with(density) { 24.dp.toPx() }
        val maxPanX = (widthPx * (mapZoom - 1f)) / 2f
        val maxPanY = (heightPx * (mapZoom - 1f)) / 2f

        val clampedPanX = mapPanX.coerceIn(-maxPanX, maxPanX)
        val clampedPanY = mapPanY.coerceIn(-maxPanY, maxPanY)
        fun toScreen(pt: Offset): Offset = Offset(
            x = (pt.x - widthPx / 2f) * mapZoom + widthPx / 2f + clampedPanX,
            y = (pt.y - heightPx / 2f) * mapZoom + heightPx / 2f + clampedPanY,
        )

        val c1Pt = toScreen(effectiveBounds.project(NinhBinhOrigin.CHIAN_1.lat, NinhBinhOrigin.CHIAN_1.lng, widthPx, heightPx))
        val c2Pt = toScreen(effectiveBounds.project(NinhBinhOrigin.CHIAN_2.lat, NinhBinhOrigin.CHIAN_2.lng, widthPx, heightPx))
        val chPt = toScreen(effectiveBounds.project(NinhBinhOrigin.CHIAN_HOTEL.lat, NinhBinhOrigin.CHIAN_HOTEL.lng, widthPx, heightPx))
        val originPt = when (selectedOrigin) {
            NinhBinhOrigin.CHIAN_1 -> c1Pt
            NinhBinhOrigin.CHIAN_2 -> c2Pt
            NinhBinhOrigin.CHIAN_HOTEL -> chPt
        }
        val targetPt = toScreen(effectiveBounds.project(selectedSpot.lat, selectedSpot.lng, widthPx, heightPx))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(effectiveBounds, widthPx, heightPx) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount >= 2) {
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                if (zoomChange != 1f || centroidSize > 0f) {
                                    val nextZoom = (mapZoom * zoomChange).coerceIn(1f, 4f)
                                    val mx = (widthPx * (nextZoom - 1f)) / 2f
                                    val my = (heightPx * (nextZoom - 1f)) / 2f
                                    mapZoom = nextZoom
                                    mapPanX = if (nextZoom <= 1f) 0f else (mapPanX + panChange.x).coerceIn(-mx, mx)
                                    mapPanY = if (nextZoom <= 1f) 0f else (mapPanY + panChange.y).coerceIn(-my, my)
                                    event.changes.forEach { if (it.pressed) it.consume() }
                                }
                            } else if (pressedCount == 1 && mapZoom > 1f) {
                                val panChange = event.calculatePan()
                                if (panChange != Offset.Zero) {
                                    val mx = (widthPx * (mapZoom - 1f)) / 2f
                                    val my = (heightPx * (mapZoom - 1f)) / 2f
                                    mapPanX = (mapPanX + panChange.x).coerceIn(-mx, mx)
                                    mapPanY = (mapPanY + panChange.y).coerceIn(-my, my)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
        ) {
            Image(
                painter = painterResource(id = effectiveBounds.imageRes),
                contentDescription = if (isEn) {
                    "Topographic map of Ninh Binh showing Chian Homes properties and landmarks"
                } else {
                    "Bản đồ địa hình Ninh Bình định vị cơ sở Chian Homes và các địa danh nổi tiếng"
                },
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = mapZoom
                        scaleY = mapZoom
                        translationX = clampedPanX
                        translationY = clampedPanY
                    },
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = originPt,
                    end = targetPt,
                    strokeWidth = 6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                )
                drawLine(
                    color = routeColor,
                    start = originPt,
                    end = targetPt,
                    strokeWidth = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                )
            }

            filteredSpots
                .filter { effectiveBounds.contains(it.lat, it.lng) }
                .forEach { spot ->
                    val pt = toScreen(effectiveBounds.project(spot.lat, spot.lng, widthPx, heightPx))
                    if (pt.x !in -24f..(widthPx + 24f) || pt.y !in -24f..(heightPx + 24f)) return@forEach
                    val isSelected = spot.id == selectedSpot.id
                    val shortName = shortPinLabel(spot.id, isEn)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (pt.x - pinHalfPx).roundToInt(),
                                    (pt.y - pinHalfPx).roundToInt(),
                                )
                            }
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onTapSpotPin(spot) }
                            .testTag("nb_map_pin_${spot.id}"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) routeColor else Color(0xFFB85C3E),
                            border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, Color.White),
                            shadowElevation = if (isSelected) 6.dp else 3.dp,
                            modifier = Modifier.size(if (isSelected) 24.dp else 13.dp),
                        ) {
                            if (isSelected) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = if (isEn) spot.nameEn else spot.nameVi,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (shortName.isNotEmpty() && (isSelected || isFullscreen || mapZoom >= 1.4f || effectiveBounds == HOA_LU_MAP_BOUNDS || spot.id in listOf("bai_dinh", "van_long", "cuc_phuong", "phat_diem", "dong_chuong"))) {
                        val labelOffsetX = if (pt.x > widthPx * 0.72f) -76.dp else 12.dp
                        Surface(
                            onClick = { onTapSpotPin(spot) },
                            color = if (isSelected) Color(0xEB5A3B2B) else Color(0xE8FFFFFF),
                            shape = MaterialTheme.shapes.extraSmall,
                            shadowElevation = if (isSelected) 4.dp else 1.dp,
                            modifier = Modifier.offset {
                                IntOffset(
                                    (pt.x + with(density) { labelOffsetX.toPx() }).roundToInt(),
                                    (pt.y - with(density) { 10.dp.toPx() }).roundToInt(),
                                )
                            },
                        ) {
                            Text(
                                text = shortName,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color(0xFFFFF5E6) else Color(0xFF28180E),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

            if (c1Pt.x in -24f..(widthPx + 24f) && c1Pt.y in -24f..(heightPx + 24f)) {
                BranchMapPin(
                    label = "C1",
                    bg = chian1Color,
                    pt = c1Pt,
                    active = selectedOrigin == NinhBinhOrigin.CHIAN_1,
                    onClick = { onSelectOrigin(NinhBinhOrigin.CHIAN_1) },
                )
            }
            if (c2Pt.x in -24f..(widthPx + 24f) && c2Pt.y in -24f..(heightPx + 24f)) {
                BranchMapPin(
                    label = "C2",
                    bg = chian2Color,
                    pt = c2Pt,
                    active = selectedOrigin == NinhBinhOrigin.CHIAN_2,
                    onClick = { onSelectOrigin(NinhBinhOrigin.CHIAN_2) },
                )
            }
            if (chPt.x in -24f..(widthPx + 24f) && chPt.y in -24f..(heightPx + 24f)) {
                BranchMapPin(
                    label = "CH",
                    bg = chianHotelColor,
                    pt = chPt,
                    active = selectedOrigin == NinhBinhOrigin.CHIAN_HOTEL,
                    textColor = Color(0xFF28180E),
                    onClick = { onSelectOrigin(NinhBinhOrigin.CHIAN_HOTEL) },
                )
            }
        }

        // Top-right map controls: Fullscreen + Zoom In + Zoom Out + Reset (all 48.dp touch targets)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = Color(0xF0F4ECE0),
                border = BorderStroke(1.dp, Color(0x445A3B2B)),
                shadowElevation = 4.dp,
            ) {
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag(if (isFullscreen) "nb_map_fullscreen_exit" else "nb_map_fullscreen"),
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                        contentDescription = if (isFullscreen) {
                            if (isEn) "Exit fullscreen map" else "Thoát toàn màn hình"
                        } else {
                            if (isEn) "Open fullscreen map" else "Phóng to toàn màn hình"
                        },
                        tint = Color(0xFF2A1D16),
                    )
                }
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = Color(0xF0F4ECE0),
                border = BorderStroke(1.dp, Color(0x445A3B2B)),
                shadowElevation = 4.dp,
            ) {
                IconButton(
                    onClick = {
                        val next = (mapZoom + 0.5f).coerceAtMost(4f)
                        mapZoom = next
                        val mx = (widthPx * (next - 1f)) / 2f
                        val my = (heightPx * (next - 1f)) / 2f
                        mapPanX = mapPanX.coerceIn(-mx, mx)
                        mapPanY = mapPanY.coerceIn(-my, my)
                    },
                    enabled = mapZoom < 4f,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("nb_map_zoom_in"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = if (isEn) "Zoom in map" else "Phóng to bản đồ",
                        tint = if (mapZoom < 4f) Color(0xFF2A1D16) else Color(0x882A1D16),
                    )
                }
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = Color(0xF0F4ECE0),
                border = BorderStroke(1.dp, Color(0x445A3B2B)),
                shadowElevation = 4.dp,
            ) {
                IconButton(
                    onClick = {
                        val next = (mapZoom - 0.5f).coerceAtLeast(1f)
                        mapZoom = next
                        if (next <= 1f) {
                            mapPanX = 0f
                            mapPanY = 0f
                        } else {
                            val mx = (widthPx * (next - 1f)) / 2f
                            val my = (heightPx * (next - 1f)) / 2f
                            mapPanX = mapPanX.coerceIn(-mx, mx)
                            mapPanY = mapPanY.coerceIn(-my, my)
                        }
                    },
                    enabled = mapZoom > 1f,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("nb_map_zoom_out"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = if (isEn) "Zoom out map" else "Thu nhỏ bản đồ",
                        tint = if (mapZoom > 1f) Color(0xFF2A1D16) else Color(0x882A1D16),
                    )
                }
            }
            if (mapZoom > 1f) {
                Surface(
                    onClick = {
                        mapZoom = 1f
                        mapPanX = 0f
                        mapPanY = 0f
                    },
                    shape = MaterialTheme.shapes.small,
                    color = Color(0xF05A3B2B),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("nb_map_zoom_reset"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Text(
                            text = "${(mapZoom * 100).roundToInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF8F0),
                        )
                    }
                }
            }
        }

        // Legend pill bottom-left
        Surface(
            color = Color(0xEEFFFFFF),
            shape = MaterialTheme.shapes.small,
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MapLegendDot(color = chian1Color, text = "C1")
                MapLegendDot(color = chian2Color, text = "C2")
                MapLegendDot(color = chianHotelColor, text = "CH*")
                MapLegendDot(color = Color(0xFFB85C3E), text = if (isEn) "Spot" else "Điểm DL")
            }
        }

        // Tiny Esri attribution bottom-right
        Surface(
            color = Color(0xCCFFFFFF),
            shape = MaterialTheme.shapes.extraSmall,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp),
        ) {
            Text(
                text = "© Esri • OpenStreetMap",
                fontSize = 8.sp,
                color = Color(0xFF3E3028),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun NinhBinhSpotPopupDialog(
    spot: NinhBinhSpot,
    selectedOrigin: NinhBinhOrigin,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onOpenDirections: () -> Unit,
) {
    val chianColors = LocalChianColors.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                ) {
                    Image(
                        painter = painterResource(id = spot.imageRes),
                        contentDescription = if (isEn) spot.nameEn else spot.nameVi,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x55000000), Color.Transparent, Color(0xCC1E120B)),
                                ),
                            ),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .testTag("nb_popup_close"),
                    ) {
                        Surface(shape = CircleShape, color = Color(0xCC1E120B)) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isEn) "Close" else "Đóng",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(color = Color(0xCC432A1C), shape = MaterialTheme.shapes.small) {
                            Text(
                                text = spot.category.label(isEn),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFF5E6),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            color = if (spot.isFreeEntry) chianColors.success else chianColors.goldAccent,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = if (isEn) spot.ticketEn else spot.ticketVi,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (spot.isFreeEntry) Color.White else Color(0xFF28180E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = if (isEn) spot.nameEn else spot.nameVi,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF5E6),
                        )
                        Text(
                            text = if (isEn) "Photo • ${spot.photoSource}" else "Ảnh thực tế • ${spot.photoSource}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color(0xFFEDE0CE),
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (isEn) spot.descriptionEn else spot.descriptionVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 19.sp,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "🎟 ${if (isEn) spot.ticketDetailEn else spot.ticketDetailVi}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "🕒 ${if (isEn) spot.openHoursEn else spot.openHoursVi}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NinhBinhOrigin.entries.forEach { origin ->
                            val km = spot.distanceFrom(origin)
                            val label = when (origin) {
                                NinhBinhOrigin.CHIAN_1 -> "Chian 1"
                                NinhBinhOrigin.CHIAN_2 -> "Chian 2"
                                NinhBinhOrigin.CHIAN_HOTEL -> "Hotel*"
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (origin == selectedOrigin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatKm(km), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.height(48.dp),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(if (isEn) "Close" else "Đóng")
                        }
                        Button(
                            onClick = onOpenDirections,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("nb_popup_directions"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Google Maps" else "Chỉ đường", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FullscreenSpotBottomCard(
    spot: NinhBinhSpot,
    selectedOrigin: NinhBinhOrigin,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onOpenDirections: () -> Unit,
) {
    val chianColors = LocalChianColors.current
    val km = spot.distanceFrom(selectedOrigin)
    val mins = spot.minutesEstimate(km)
    val originShort = when (selectedOrigin) {
        NinhBinhOrigin.CHIAN_1 -> "Chian 1"
        NinhBinhOrigin.CHIAN_2 -> "Chian 2"
        NinhBinhOrigin.CHIAN_HOTEL -> "Chian Hotel*"
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nb_fs_bottom_popup"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = spot.imageRes),
                    contentDescription = if (isEn) spot.nameEn else spot.nameVi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(MaterialTheme.shapes.small),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isEn) spot.nameEn else spot.nameVi,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = if (spot.isFreeEntry) chianColors.success.copy(alpha = 0.9f) else chianColors.goldAccent.copy(alpha = 0.92f),
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                text = if (isEn) spot.ticketEn else spot.ticketVi,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (spot.isFreeEntry) Color.White else Color(0xFF28180E),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = "$originShort: ${formatKm(km)} (~$mins')",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = "🕒 ${if (isEn) spot.openHoursEn else spot.openHoursVi}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("nb_fs_popup_close"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isEn) "Close popup" else "Đóng thông tin điểm",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Button(
                onClick = onOpenDirections,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("nb_fs_popup_directions"),
            ) {
                Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEn) "Directions from $originShort" else "Chỉ đường từ $originShort",
                    maxLines = 1,
                )
            }
        }
    }
}
