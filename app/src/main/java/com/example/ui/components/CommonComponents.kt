package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

fun Context.launchExternalUri(uriString: String, fallbackMessage: String = "Không tìm thấy ứng dụng phù hợp để mở.") {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
        startActivity(intent)
    }.onFailure {
        Toast.makeText(this, fallbackMessage, Toast.LENGTH_SHORT).show()
    }
}

fun Context.launchDialer(telUri: String) {
    runCatching {
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse(telUri)))
    }.onFailure {
        Toast.makeText(this, "Không thể mở trình quay số.", Toast.LENGTH_SHORT).show()
    }
}

fun Context.launchEmail(email: String, subject: String, body: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        startActivity(intent)
    }.onFailure {
        Toast.makeText(this, "Không tìm thấy ứng dụng Email trên thiết bị.", Toast.LENGTH_SHORT).show()
    }
}

fun Context.launchSms(smsUri: String, body: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(smsUri)).apply {
            putExtra("sms_body", body)
        }
        startActivity(intent)
    }.onFailure {
        Toast.makeText(this, "Không thể mở ứng dụng tin nhắn.", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    actionTag: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actionText != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.then(
                    if (actionTag != null) Modifier.testTag(actionTag) else Modifier,
                ),
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
fun SpecBadge(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ScientificMetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StepperRow(
    title: String,
    subtitle: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decrementTag: String,
    incrementTag: String,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onDecrement,
                enabled = canDecrement,
                modifier = Modifier.testTag(decrementTag),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = "Giảm $title",
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            IconButton(
                onClick = onIncrement,
                enabled = canIncrement,
                modifier = Modifier.testTag(incrementTag),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Tăng $title",
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun FullscreenImageDialog(
    imageRes: Int,
    title: String,
    subtitle: String? = null,
    closeText: String = "Đóng",
    onDismiss: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Text(
                            text = closeText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(520.dp),
                )
            }
        }
    }
}

@Composable
fun MediterraneanOliveDivider(
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val leafColor = com.example.ui.theme.LocalChianColors.current.oliveAccent
    val dotColor = MaterialTheme.colorScheme.secondary

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp),
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val gap = 46f
        // Hairline beige-brown rules
        drawLine(
            color = lineColor,
            start = androidx.compose.ui.geometry.Offset(0f, midY),
            end = androidx.compose.ui.geometry.Offset(midX - gap, midY),
            strokeWidth = 1.5f,
        )
        drawLine(
            color = lineColor,
            start = androidx.compose.ui.geometry.Offset(midX + gap, midY),
            end = androidx.compose.ui.geometry.Offset(size.width, midY),
            strokeWidth = 1.5f,
        )
        // Center terracotta sun-dot
        drawCircle(
            color = dotColor,
            radius = 5f,
            center = androidx.compose.ui.geometry.Offset(midX, midY),
        )
        // Left & right olive leaves
        val leafPathLeft = androidx.compose.ui.graphics.Path().apply {
            moveTo(midX - 10f, midY)
            quadraticTo(midX - 24f, midY - 12f, midX - 38f, midY - 2f)
            quadraticTo(midX - 24f, midY + 9f, midX - 10f, midY)
            close()
        }
        val leafPathRight = androidx.compose.ui.graphics.Path().apply {
            moveTo(midX + 10f, midY)
            quadraticTo(midX + 24f, midY - 12f, midX + 38f, midY - 2f)
            quadraticTo(midX + 24f, midY + 9f, midX + 10f, midY)
            close()
        }
        drawPath(leafPathLeft, color = leafColor.copy(alpha = 0.85f))
        drawPath(leafPathRight, color = leafColor.copy(alpha = 0.85f))
    }
}

@Composable
fun LanguageTogglePill(
    currentLanguage: com.example.data.AppLanguage,
    onToggle: () -> Unit,
    darkOverlay: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (darkOverlay) {
        androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.36f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = if (darkOverlay) {
        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val activeBg = if (darkOverlay) {
        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f)
    } else {
        MaterialTheme.colorScheme.primary
    }
    val activeFg = if (darkOverlay) {
        androidx.compose.ui.graphics.Color(0xFF432A1C)
    } else {
        MaterialTheme.colorScheme.onPrimary
    }
    val inactiveFg = if (darkOverlay) {
        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onToggle,
        color = bgColor,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            listOf(com.example.data.AppLanguage.VI, com.example.data.AppLanguage.EN).forEach { lang ->
                val isSelected = currentLanguage == lang
                Surface(
                    color = if (isSelected) activeBg else androidx.compose.ui.graphics.Color.Transparent,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = lang.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) activeFg else inactiveFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeToggleButton(
    isDarkMode: Boolean,
    onToggle: () -> Unit,
    darkOverlay: Boolean = false,
    contentDescription: String = if (isDarkMode) "Chuyển giao diện ban ngày" else "Chuyển giao diện ban đêm",
    modifier: Modifier = Modifier,
) {
    val bgColor = if (darkOverlay) {
        androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.36f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = if (darkOverlay) {
        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val iconTint = when {
        darkOverlay && isDarkMode -> androidx.compose.ui.graphics.Color(0xFFFFD89A)
        darkOverlay -> androidx.compose.ui.graphics.Color.White
        isDarkMode -> com.example.ui.theme.LocalChianColors.current.goldAccent
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        onClick = onToggle,
        color = bgColor,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("theme_toggle_button"),
    ) {
        Icon(
            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .size(18.dp),
        )
    }
}
