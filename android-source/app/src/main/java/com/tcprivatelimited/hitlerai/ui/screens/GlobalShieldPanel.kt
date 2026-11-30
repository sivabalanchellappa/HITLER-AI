package com.tcprivatelimited.hitlerai.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tcprivatelimited.hitlerai.R
import com.tcprivatelimited.hitlerai.ui.theme.LocalWorkspacePreset
import com.tcprivatelimited.hitlerai.ui.theme.LogoViolet
import com.tcprivatelimited.hitlerai.ui.theme.StatusGreen

private val ShieldAmber = Color(0xFFF59E0B)

/**
 * Full Global Shield Status dashboard hosted inside Plugins.
 * Lets users toggle ad & tracker blocking globally or per individual streaming,
 * music, and social service (Netflix, Amazon Prime, Disney+, ZEE5, Sun Next,
 * MX Player, YouTube, YouTube Music, Spotify, WhatsApp, Instagram, Snapchat, Telegram).
 */
@Composable
fun GlobalShieldPanel(
    globalShieldEnabled: Boolean,
    disabledShieldServiceIds: Set<String>,
    totalBlockedAdsCount: Int,
    externalSearchQuery: String = "",
    onSetGlobalShield: (Boolean) -> Unit,
    onToggleServiceShield: (String, Boolean) -> Unit,
    onSetAllShieldServices: (Boolean) -> Unit,
    onSetCategoryShieldServices: (ShieldCategory, Boolean) -> Unit,
    onOpenServiceInShield: (String) -> Unit
) {
    val preset = LocalWorkspacePreset.current
    var localSearchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ShieldCategory?>(null) }

    val effectiveQuery = (externalSearchQuery.ifBlank { localSearchQuery }).trim()
    val allServices = adBlockerShieldShortcuts
    val enabledServiceCount = allServices.count { !disabledShieldServiceIds.contains(it.id) }
    val activeProtectedCount = if (globalShieldEnabled) enabledServiceCount else 0
    val protectionRatio = if (allServices.isEmpty()) 0f else activeProtectedCount.toFloat() / allServices.size.toFloat()

    val filteredServices = remember(effectiveQuery, selectedCategory) {
        allServices.filter { service ->
            val matchesCat = selectedCategory == null || service.category == selectedCategory
            val matchesQuery = effectiveQuery.isEmpty() ||
                service.label.contains(effectiveQuery, ignoreCase = true) ||
                service.category.title.contains(effectiveQuery, ignoreCase = true) ||
                service.hostPatterns.any { it.contains(effectiveQuery, ignoreCase = true) }
            matchesCat && matchesQuery
        }
    }

    val groupedServices = remember(filteredServices) {
        ShieldCategory.entries.mapNotNull { cat ->
            val items = filteredServices.filter { it.category == cat }
            if (items.isEmpty()) null else cat to items
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlobalShieldStatusHeroCard(
            globalShieldEnabled = globalShieldEnabled,
            activeProtectedCount = activeProtectedCount,
            enabledServiceCount = enabledServiceCount,
            totalServices = allServices.size,
            protectionRatio = protectionRatio,
            totalBlockedAdsCount = totalBlockedAdsCount,
            onSetGlobalShield = onSetGlobalShield,
            onProtectAll = { onSetAllShieldServices(true) },
            onPauseAll = { onSetAllShieldServices(false) },
            onOpenShieldHub = { onOpenServiceInShield(SHIELD_HUB_URL) }
        )

        if (externalSearchQuery.isBlank()) {
            OutlinedTextField(
                value = localSearchQuery,
                onValueChange = { localSearchQuery = it },
                singleLine = true,
                shape = CircleShape,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (localSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { localSearchQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.shield_search_hint),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StatusGreen,
                    unfocusedBorderColor = preset.borderColor,
                    focusedContainerColor = preset.surfaceColor.copy(alpha = 0.85f),
                    unfocusedContainerColor = preset.surfaceColor.copy(alpha = 0.72f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shield_service_search_input")
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShieldFilterChip(
                label = "All (${allServices.size})",
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                tag = "shield_filter_all"
            )
            ShieldCategory.entries.forEach { category ->
                val catApps = allServices.filter { it.category == category }
                val catOn = if (globalShieldEnabled) {
                    catApps.count { !disabledShieldServiceIds.contains(it.id) }
                } else 0
                ShieldFilterChip(
                    label = "${category.title} ($catOn/${catApps.size})",
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    tag = "shield_filter_${category.name.lowercase()}"
                )
            }
        }

        if (groupedServices.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = preset.surfaceColor.copy(alpha = 0.86f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, preset.borderColor, RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = "No services match \"$effectiveQuery\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            groupedServices.forEach { (category, services) ->
                val catProtectedCount = services.count { !disabledShieldServiceIds.contains(it.id) }
                val allCatEnabled = catProtectedCount == services.size

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (globalShieldEnabled && catProtectedCount > 0) {
                                StatusGreen.copy(alpha = 0.16f)
                            } else {
                                preset.elevatedSurfaceColor
                            }
                        ) {
                            Text(
                                text = "$catProtectedCount/${services.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (globalShieldEnabled && catProtectedCount > 0) {
                                    StatusGreen
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    TextButton(
                        onClick = { onSetCategoryShieldServices(category, !allCatEnabled) },
                        modifier = Modifier.testTag("shield_category_toggle_${category.name.lowercase()}")
                    ) {
                        Text(
                            text = if (allCatEnabled) "Pause group" else "Enable group",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (allCatEnabled) MaterialTheme.colorScheme.onSurfaceVariant else StatusGreen
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    services.forEach { service ->
                        val isServiceEnabled = !disabledShieldServiceIds.contains(service.id)
                        ShieldServiceToggleRow(
                            service = service,
                            globalShieldEnabled = globalShieldEnabled,
                            serviceEnabled = isServiceEnabled,
                            onToggle = { enabled -> onToggleServiceShield(service.id, enabled) },
                            onLaunch = { onOpenServiceInShield(service.url) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalShieldStatusHeroCard(
    globalShieldEnabled: Boolean,
    activeProtectedCount: Int,
    enabledServiceCount: Int,
    totalServices: Int,
    protectionRatio: Float,
    totalBlockedAdsCount: Int,
    onSetGlobalShield: (Boolean) -> Unit,
    onProtectAll: () -> Unit,
    onPauseAll: () -> Unit,
    onOpenShieldHub: () -> Unit
) {
    val preset = LocalWorkspacePreset.current
    val animatedRatio by animateFloatAsState(
        targetValue = protectionRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "shieldProtectionRatio"
    )
    val accentTint = when {
        !globalShieldEnabled || activeProtectedCount == 0 -> ShieldAmber
        activeProtectedCount < totalServices -> Color(0xFF38BDF8)
        else -> StatusGreen
    }
    val statusBadgeText = when {
        !globalShieldEnabled -> "PAUSED"
        activeProtectedCount == 0 -> "ALL OFF"
        activeProtectedCount == totalServices -> "FULL SHIELD"
        else -> "CUSTOM"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = preset.surfaceColor.copy(alpha = 0.92f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.25.dp,
                color = accentTint.copy(alpha = 0.55f),
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("global_shield_status_dashboard")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentTint.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.14f, size.height * 0.18f),
                            radius = size.width * 0.65f
                        )
                    )
                }
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = preset.borderColor.copy(alpha = 0.45f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 6.dp.toPx()
                        val pad = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentTint,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedRatio,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = accentTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${(animatedRatio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shield_dashboard_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = CircleShape,
                        color = accentTint.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = statusBadgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentTint,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = if (globalShieldEnabled) {
                            "$activeProtectedCount of $totalServices services actively shielded"
                        } else {
                            "Master shield paused ($enabledServiceCount selected)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = globalShieldEnabled,
                    onCheckedChange = onSetGlobalShield,
                    modifier = Modifier.testTag("global_shield_master_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShieldMetricPill(
                    label = "Protected",
                    value = "$activeProtectedCount/$totalServices",
                    accent = accentTint,
                    modifier = Modifier.weight(1f)
                )
                ShieldMetricPill(
                    label = "Ads Blocked",
                    value = totalBlockedAdsCount.toString(),
                    accent = StatusGreen,
                    modifier = Modifier.weight(1f)
                )
                ShieldMetricPill(
                    label = "Engine",
                    value = "In-App",
                    accent = LogoViolet,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onProtectAll,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("shield_enable_all_button")
                ) {
                    Text(
                        text = "Protect All",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onPauseAll,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("shield_pause_all_button")
                ) {
                    Text(
                        text = "Pause All",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onOpenShieldHub,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusGreen,
                        contentColor = Color(0xFF062018)
                    ),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(44.dp)
                        .testTag("shield_open_hub_from_plugins")
                ) {
                    Text(
                        text = "Shield Hub",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ShieldMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val preset = LocalWorkspacePreset.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = preset.elevatedSurfaceColor.copy(alpha = 0.85f),
        modifier = modifier.border(1.dp, preset.borderColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShieldFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val preset = LocalWorkspacePreset.current
    Surface(
        shape = CircleShape,
        color = if (selected) StatusGreen.copy(alpha = 0.2f) else preset.surfaceColor.copy(alpha = 0.82f),
        modifier = Modifier
            .clip(CircleShape)
            .border(
                width = 1.dp,
                color = if (selected) StatusGreen else preset.borderColor.copy(alpha = 0.7f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) StatusGreen else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun ShieldServiceToggleRow(
    service: ShieldAppShortcut,
    globalShieldEnabled: Boolean,
    serviceEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onLaunch: () -> Unit
) {
    val preset = LocalWorkspacePreset.current
    val effectivelyProtected = globalShieldEnabled && serviceEnabled
    val statusColor = when {
        effectivelyProtected -> StatusGreen
        serviceEnabled && !globalShieldEnabled -> ShieldAmber
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusLabel = when {
        effectivelyProtected -> "Protected"
        serviceEnabled && !globalShieldEnabled -> "Standby (Global off)"
        else -> "Paused"
    }
    val primaryHost = service.hostPatterns.firstOrNull() ?: service.url.removePrefix("https://")

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = preset.surfaceColor.copy(alpha = 0.9f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (effectivelyProtected) {
                    service.accentColor.copy(alpha = 0.42f)
                } else {
                    preset.borderColor.copy(alpha = 0.65f)
                },
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("global_shield_service_row_${service.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(service.accentColor.copy(alpha = if (effectivelyProtected) 0.2f else 0.1f))
                    .border(
                        width = 1.dp,
                        color = service.accentColor.copy(alpha = if (effectivelyProtected) 0.55f else 0.25f),
                        shape = RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = service.badgeText,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (effectivelyProtected) service.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = service.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = "$statusLabel · $primaryHost",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onLaunch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("global_shield_launch_${service.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Launch,
                    contentDescription = stringResource(R.string.cd_open_service_in_shield),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            Switch(
                checked = serviceEnabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("global_shield_service_switch_${service.id}")
            )
        }
    }
}
