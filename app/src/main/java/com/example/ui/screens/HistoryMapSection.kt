package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Approval
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HeritageRegion
import com.example.data.HeritageSiteArtifact
import com.example.ui.theme.LocalChianColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HeritageMapSection(
    sites: List<HeritageSiteArtifact>,
    stamps: Map<String, String>,
    isEn: Boolean,
    onToggleStamp: (String) -> Unit,
) {
    var selectedRegion by rememberSaveable { mutableStateOf<HeritageRegion?>(null) }
    var selectedSiteId by rememberSaveable { mutableStateOf(sites.first().id) }
    val chianColors = LocalChianColors.current

    val visibleSites = remember(sites, selectedRegion) {
        if (selectedRegion == null) sites else sites.filter { it.region == selectedRegion }
    }

    val selectedSite = remember(sites, selectedSiteId, visibleSites) {
        visibleSites.firstOrNull { it.id == selectedSiteId }
            ?: visibleSites.firstOrNull()
            ?: sites.first()
    }

    val pulseTransition = rememberInfiniteTransition(label = "hoalu_pulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 10f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_r",
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_a",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (isEn) {
                "Interactive Heritage Atlas — tap any pin to preview the site and stamp your Heritage Passport."
            } else {
                "Bản đồ Di sản Việt Nam — chạm vào từng mốc son để xem tư liệu và đóng dấu Hộ chiếu Di sản."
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
            FilterChip(
                selected = selectedRegion == null,
                onClick = { selectedRegion = null },
                label = { Text(if (isEn) "All Vietnam" else "Toàn quốc", maxLines = 1) },
                modifier = Modifier.testTag("map_region_all"),
            )
            HeritageRegion.entries.forEach { region ->
                FilterChip(
                    selected = selectedRegion == region,
                    onClick = {
                        selectedRegion = region
                        sites.firstOrNull { it.region == region }?.let { selectedSiteId = it.id }
                    },
                    label = { Text(region.label(isEn), maxLines = 1) },
                    modifier = Modifier.testTag("map_region_${region.name.lowercase()}"),
                )
            }
        }

        // Stylized editorial parchment atlas
        val landFill = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
        val landStroke = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        val gridLine = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        val riverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
        val gold = chianColors.goldAccent
        val hoaLuBeacon = MaterialTheme.colorScheme.secondary

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.5.dp, gold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.80f),
            ) {
                val boxWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val boxHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                val pinHalfPx = with(androidx.compose.ui.platform.LocalDensity.current) { 24.dp.toPx() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Parchment radial gradient sheen
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(gold.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(w * 0.48f, h * 0.35f),
                            radius = w * 0.9f,
                        ),
                    )

                    // Subtle lat/long dashed grid
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f))
                    for (i in 1..4) {
                        val y = h * i / 5f
                        drawLine(gridLine, Offset(0f, y), Offset(w, y), strokeWidth = 1f, pathEffect = dash)
                        val x = w * i / 5f
                        drawLine(gridLine, Offset(x, 0f), Offset(x, h), strokeWidth = 1f, pathEffect = dash)
                    }

                    // Stylized S-shaped Vietnam silhouette
                    val vnPath = Path().apply {
                        moveTo(w * 0.31f, h * 0.08f)
                        lineTo(w * 0.47f, h * 0.07f)
                        lineTo(w * 0.60f, h * 0.14f)
                        lineTo(w * 0.62f, h * 0.21f)
                        lineTo(w * 0.52f, h * 0.24f)
                        lineTo(w * 0.47f, h * 0.30f)
                        lineTo(w * 0.46f, h * 0.38f)
                        lineTo(w * 0.55f, h * 0.45f)
                        lineTo(w * 0.63f, h * 0.53f)
                        lineTo(w * 0.66f, h * 0.61f)
                        lineTo(w * 0.63f, h * 0.69f)
                        lineTo(w * 0.56f, h * 0.74f)
                        lineTo(w * 0.52f, h * 0.79f)
                        lineTo(w * 0.43f, h * 0.85f)
                        lineTo(w * 0.36f, h * 0.92f)
                        lineTo(w * 0.32f, h * 0.88f)
                        lineTo(w * 0.34f, h * 0.80f)
                        lineTo(w * 0.41f, h * 0.75f)
                        lineTo(w * 0.47f, h * 0.68f)
                        lineTo(w * 0.52f, h * 0.60f)
                        lineTo(w * 0.49f, h * 0.50f)
                        lineTo(w * 0.40f, h * 0.41f)
                        lineTo(w * 0.33f, h * 0.31f)
                        lineTo(w * 0.26f, h * 0.22f)
                        lineTo(w * 0.25f, h * 0.14f)
                        close()
                    }
                    drawPath(vnPath, color = landFill)
                    drawPath(vnPath, color = landStroke, style = Stroke(width = 2.6f))

                    // Red River & Mekong decorative ribbons
                    val redRiver = Path().apply {
                        moveTo(w * 0.29f, h * 0.11f)
                        quadraticTo(w * 0.40f, h * 0.17f, w * 0.52f, h * 0.22f)
                    }
                    drawPath(redRiver, color = riverColor, style = Stroke(width = 2.2f))

                    val mekongRiver = Path().apply {
                        moveTo(w * 0.35f, h * 0.79f)
                        quadraticTo(w * 0.44f, h * 0.83f, w * 0.48f, h * 0.86f)
                    }
                    drawPath(mekongRiver, color = riverColor, style = Stroke(width = 2.2f))

                    // Hoàng Sa archipelago cluster
                    listOf(
                        Offset(w * 0.80f, h * 0.46f),
                        Offset(w * 0.84f, h * 0.48f),
                        Offset(w * 0.82f, h * 0.51f),
                        Offset(w * 0.78f, h * 0.49f),
                    ).forEach { pt ->
                        drawCircle(color = landFill, radius = 5f, center = pt)
                        drawCircle(color = landStroke, radius = 5f, center = pt, style = Stroke(width = 1.4f))
                    }

                    // Trường Sa archipelago cluster
                    listOf(
                        Offset(w * 0.79f, h * 0.70f),
                        Offset(w * 0.84f, h * 0.73f),
                        Offset(w * 0.82f, h * 0.78f),
                        Offset(w * 0.75f, h * 0.76f),
                        Offset(w * 0.87f, h * 0.76f),
                    ).forEach { pt ->
                        drawCircle(color = landFill, radius = 4.5f, center = pt)
                        drawCircle(color = landStroke, radius = 4.5f, center = pt, style = Stroke(width = 1.4f))
                    }

                    // Compass rose top-right
                    val cx = w * 0.84f
                    val cy = h * 0.14f
                    val cr = w * 0.085f
                    drawCircle(color = gold.copy(alpha = 0.45f), radius = cr, center = Offset(cx, cy), style = Stroke(width = 1.4f))
                    for (i in 0..7) {
                        val theta = (PI * i / 4.0).toFloat()
                        val r = if (i % 2 == 0) cr * 0.92f else cr * 0.52f
                        drawLine(
                            color = gold.copy(alpha = 0.75f),
                            start = Offset(cx, cy),
                            end = Offset(cx + cos(theta) * r, cy + sin(theta) * r),
                            strokeWidth = if (i % 2 == 0) 2.2f else 1.2f,
                        )
                    }

                    // Pulsing Hoa Lu – Ninh Binh beacon
                    val hlCenter = Offset(w * 0.43f, h * 0.27f)
                    drawCircle(
                        color = hoaLuBeacon.copy(alpha = pulseAlpha),
                        radius = pulseRadius,
                        center = hlCenter,
                    )
                    drawCircle(
                        color = hoaLuBeacon.copy(alpha = pulseAlpha * 0.6f),
                        radius = pulseRadius * 0.62f,
                        center = hlCenter,
                        style = Stroke(width = 2f),
                    )
                }

                // Geographic labels
                Text(
                    text = if (isEn) "EAST SEA" else "BIỂN ĐÔNG",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 18.dp, bottom = 90.dp),
                )
                Text(
                    text = if (isEn) "Hoang Sa" else "Hoàng Sa",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier
                        .offset {
                            IntOffset((boxWidthPx * 0.72f).roundToInt(), (boxHeightPx * 0.525f).roundToInt())
                        },
                )
                Text(
                    text = if (isEn) "Truong Sa" else "Trường Sa",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier
                        .offset {
                            IntOffset((boxWidthPx * 0.71f).roundToInt(), (boxHeightPx * 0.80f).roundToInt())
                        },
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .offset {
                            IntOffset((boxWidthPx * 0.04f).roundToInt(), (boxHeightPx * 0.255f).roundToInt())
                        },
                ) {
                    Text(
                        text = if (isEn) "★ Hoa Lu (Chian)" else "★ Hoa Lư (Chian)",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }

                // Tappable heritage pins (48.dp touch target centered on pin)
                visibleSites.forEach { site ->
                    val isSelected = site.id == selectedSite.id
                    val isStamped = site.id in stamps
                    val pinColor = when {
                        isSelected -> MaterialTheme.colorScheme.secondary
                        isStamped -> gold
                        site.isHoaLuNinhBinh -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val dotSize = if (isSelected) 24.dp else 16.dp

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (boxWidthPx * site.mapX - pinHalfPx).roundToInt(),
                                    y = (boxHeightPx * site.mapY - pinHalfPx).roundToInt(),
                                )
                            }
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { selectedSiteId = site.id }
                            .testTag("map_pin_${site.id}"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = pinColor,
                            border = BorderStroke(
                                width = if (isSelected) 2.5.dp else 1.5.dp,
                                color = Color.White,
                            ),
                            shadowElevation = if (isSelected) 6.dp else 2.dp,
                            modifier = Modifier.size(dotSize),
                        ) {
                            if (isSelected) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = if (isEn) site.nameEn else site.nameVi,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact legend at bottom-left
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.9f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LegendDot(color = MaterialTheme.colorScheme.secondary, label = if (isEn) "Selected/HL" else "Chọn/Hoa Lư")
                        LegendDot(color = gold, label = if (isEn) "Stamped" else "Đã đóng dấu")
                        LegendDot(color = MaterialTheme.colorScheme.primary, label = if (isEn) "Site" else "Di tích")
                    }
                }
            }
        }

        // Quick horizontal site jumper pills for effortless switching among clustered Hoa Lu pins
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visibleSites.forEach { site ->
                val isSelected = site.id == selectedSite.id
                Surface(
                    onClick = { selectedSiteId = site.id },
                    shape = MaterialTheme.shapes.small,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    ),
                ) {
                    Text(
                        text = if (isEn) site.nameEn else site.nameVi,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // Selected site detail card with instant stamp action
        val stampDate = stamps[selectedSite.id]
        val isStamped = stampDate != null

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                ) {
                    Image(
                        painter = painterResource(id = selectedSite.imageRes),
                        contentDescription = if (isEn) selectedSite.nameEn else selectedSite.nameVi,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC1E120B)),
                                    startY = 90f,
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = if (isEn) selectedSite.nameEn else selectedSite.nameVi,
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
                                text = "${if (isEn) selectedSite.locationEn else selectedSite.locationVi} • ${if (isEn) selectedSite.periodEn else selectedSite.periodVi}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFEDE0CE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isEn) selectedSite.descriptionEn else selectedSite.descriptionVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 19.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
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
                            text = if (isEn) selectedSite.observationTipEn else selectedSite.observationTipVi,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onToggleStamp(selectedSite.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isStamped) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("map_stamp_button"),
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
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
