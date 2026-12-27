package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChianCatalog
import com.example.data.LocalizedContent
import com.example.model.PolicyFaq
import com.example.model.PropertyBranch
import com.example.model.WebsiteCheckState
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MediterraneanOliveDivider
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.launchDialer
import com.example.ui.components.launchEmail
import com.example.ui.components.launchExternalUri
import com.example.ui.theme.LocalChianColors
import com.example.ui.viewmodel.ChianUiState

@Composable
fun ContactScreen(
    uiState: ChianUiState,
    isDarkMode: Boolean,
    onCheckWebsite: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semanticColors = LocalChianColors.current
    val l10n = uiState.l10n

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                SectionHeader(
                    eyebrow = l10n.contactEyebrow,
                    title = l10n.contactTitle,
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(
                        color = Color(0xFFF6EFE4),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.chian_logo_wordmark),
                            contentDescription = "Chian Homes",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                                .height(92.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { context.launchDialer(ChianCatalog.HOTLINE_URI) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_call_hotline"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(ChianCatalog.HOTLINE_DISPLAY)
                        }
                        OutlinedButton(
                            onClick = {
                                context.launchEmail(
                                    email = ChianCatalog.EMAIL_ADDRESS,
                                    subject = "Liên hệ tư vấn lưu trú tại Chian Homes",
                                    body = "Xin chào Chian Homes,\nTôi muốn hỏi thông tin phòng nghỉ tại Ninh Bình.",
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_send_email"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Email")
                        }
                    }
                }
            }
        }

        // Website portal card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = l10n.websiteCardTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = l10n.websiteCardBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    when (val checkState = uiState.websiteCheckState) {
                        WebsiteCheckState.Idle -> Unit
                        WebsiteCheckState.Checking -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(l10n.checkingWeb, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        is WebsiteCheckState.Reachable -> {
                            Text(
                                text = "HTTP ${checkState.statusCode} • ${checkState.finalUrl}",
                                style = MaterialTheme.typography.bodySmall,
                                color = semanticColors.success,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        is WebsiteCheckState.Unreachable -> {
                            Text(
                                text = checkState.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { context.launchExternalUri(ChianCatalog.WEBSITE_URL) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_open_website"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(l10n.openWebBtn)
                        }
                        OutlinedButton(
                            onClick = onCheckWebsite,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_check_website"),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(l10n.checkWebBtn)
                        }
                    }
                }
            }
        }

        item {
            MediterraneanOliveDivider(modifier = Modifier.padding(vertical = 2.dp))
        }

        item {
            SectionHeader(
                eyebrow = l10n.addressesEyebrow,
                title = l10n.addressesTitle,
            )
        }

        items(uiState.branches, key = { it.id.name }) { branch ->
            BranchAddressCard(
                branch = branch,
                l10n = l10n,
                onOpenMap = { context.launchExternalUri(branch.geoUri) },
            )
        }

        item {
            MediterraneanOliveDivider(modifier = Modifier.padding(vertical = 2.dp))
        }

        item {
            NinhBinhDistanceGuideSection(isEn = l10n.isEn)
        }

        item {
            MediterraneanOliveDivider(modifier = Modifier.padding(vertical = 2.dp))
        }

        item {
            SectionHeader(
                eyebrow = l10n.faqEyebrow,
                title = l10n.faqTitle,
            )
        }

        items(uiState.policies, key = { it.id }) { policy ->
            FaqAccordionCard(policy = policy, l10n = l10n)
        }
    }
}

@Composable
private fun BranchAddressCard(
    branch: PropertyBranch,
    l10n: LocalizedContent,
    onOpenMap: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = l10n.branchName(branch),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (branch.isComingSoon) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = LocalChianColors.current.goldAccent,
                        shape = MaterialTheme.shapes.small,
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
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = l10n.branchAddress(branch),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenMap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_map_${branch.id.name.lowercase()}"),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(l10n.openMapsBtn)
            }
        }
    }
}

@Composable
private fun FaqAccordionCard(
    policy: PolicyFaq,
    l10n: LocalizedContent,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("faq_${policy.id}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = l10n.policyQuestion(policy),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = l10n.policyAnswer(policy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
