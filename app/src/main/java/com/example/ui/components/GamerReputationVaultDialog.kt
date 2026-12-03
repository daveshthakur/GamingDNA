package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BadgeCategory
import com.example.data.model.BadgeTier
import com.example.data.model.GamerBadge
import com.example.data.model.GamerLevelInfo
import com.example.data.model.GamerReputationEvent
import com.example.data.model.GamerStats
import com.example.ui.theme.SteamBlue
import com.example.ui.theme.SteamBlueLight
import com.example.ui.theme.SteamBorder
import com.example.ui.theme.SteamDarkBg
import com.example.ui.theme.SteamGreenDiscount
import com.example.ui.theme.SteamGreenHighlight
import com.example.ui.theme.SteamHeaderBg
import com.example.ui.theme.SteamSurface
import com.example.ui.theme.SteamSurfaceLight
import com.example.ui.theme.SteamTextMuted
import com.example.ui.theme.SteamTextWhite

/**
 * Interactive Gamer Reputation & Badge Vault dialog.
 * Displays real-time levels, XP progress, unlocked badges (e.g. Data Hunter, Sale Sniper),
 * and interactive activity breakdown.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamerReputationVaultDialog(
    levelInfo: GamerLevelInfo,
    stats: GamerStats,
    badges: List<GamerBadge>,
    gamerTag: String,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var inspectingBadge by remember { mutableStateOf<GamerBadge?>(null) }

    val unlockedCount = badges.count { it.isUnlocked }
    val filteredBadges = remember(badges, selectedFilter) {
        when (selectedFilter) {
            "UNLOCKED" -> badges.filter { it.isUnlocked }
            "IN_PROGRESS" -> badges.filter { !it.isUnlocked }
            "DATA" -> badges.filter { it.category == BadgeCategory.DATA_HUNTING }
            "DEALS" -> badges.filter { it.category == BadgeCategory.SALE_SNIPING }
            "WISHLIST" -> badges.filter { it.category == BadgeCategory.WISHLIST }
            else -> badges
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(16.dp))
                .testTag("gamer_reputation_vault_dialog"),
            color = SteamDarkBg,
            border = BorderStroke(1.5.dp, SteamBlueLight.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SteamSurfaceLight,
                            border = BorderStroke(1.5.dp, SteamBlueLight),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = SteamBlueLight,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "GAMER BADGE VAULT",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                ),
                                color = SteamTextWhite
                            )
                            Text(
                                text = "$gamerTag • Reputation & Achievements",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = SteamBlueLight
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_vault_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Vault",
                            tint = SteamTextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = SteamBorder)
                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Level Rank Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SteamSurface,
                            border = BorderStroke(1.2.dp, SteamBlueLight.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "CURRENT RANK & TITLE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = SteamTextMuted
                                        )
                                        Text(
                                            text = levelInfo.title.uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = SteamGreenHighlight
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SteamBlue.copy(alpha = 0.3f),
                                        border = BorderStroke(1.dp, SteamBlueLight)
                                    ) {
                                        Text(
                                            text = "LEVEL ${levelInfo.level}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 16.sp
                                            ),
                                            color = SteamBlueLight,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // XP Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total XP: ${"%,d".format(levelInfo.totalXp)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = SteamTextWhite
                                    )
                                    Text(
                                        text = "${levelInfo.xpInCurrentLevel} / ${levelInfo.xpRequiredForNextLevel} XP to Level ${levelInfo.level + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SteamBlueLight
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                LinearProgressIndicator(
                                    progress = { levelInfo.progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = SteamBlueLight,
                                    trackColor = SteamHeaderBg
                                )
                            }
                        }
                    }

                    // Gamer Interaction Metrics Strip
                    item {
                        Column {
                            Text(
                                text = "INTERACTION ACTIVITY TELEMETRY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 10.sp
                                ),
                                color = SteamTextMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ActivityMetricPill(
                                    label = "Charts Analyzed",
                                    value = "${stats.priceTrendsViewed}",
                                    accentColor = Color(BadgeTier.DIAMOND.colorHex)
                                )
                                ActivityMetricPill(
                                    label = "Wishlist Radar",
                                    value = "${stats.wishlistCount}",
                                    accentColor = Color(BadgeTier.SILVER.colorHex)
                                )
                                ActivityMetricPill(
                                    label = "ATL Deals Sniped",
                                    value = "${stats.atlDealsSniped}",
                                    accentColor = Color(BadgeTier.GOLD.colorHex)
                                )
                                ActivityMetricPill(
                                    label = "Price Alerts Set",
                                    value = "${stats.priceAlertsSet}",
                                    accentColor = Color(BadgeTier.BRONZE.colorHex)
                                )
                                ActivityMetricPill(
                                    label = "DNA Neural Scans",
                                    value = "${stats.dnaScansRun}",
                                    accentColor = SteamBlueLight
                                )
                                ActivityMetricPill(
                                    label = "Deck Explored",
                                    value = "${stats.deckGamesExplored}",
                                    accentColor = SteamGreenHighlight
                                )
                            }
                        }
                    }

                    // Filter Chips Strip
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BADGES CATALOG ($unlockedCount / ${badges.size} UNLOCKED)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp,
                                        fontSize = 10.sp
                                    ),
                                    color = SteamTextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VaultFilterPill("ALL", "All (${badges.size})", selectedFilter == "ALL") { selectedFilter = "ALL" }
                                VaultFilterPill("UNLOCKED", "Unlocked ($unlockedCount)", selectedFilter == "UNLOCKED") { selectedFilter = "UNLOCKED" }
                                VaultFilterPill("IN_PROGRESS", "In Progress", selectedFilter == "IN_PROGRESS") { selectedFilter = "IN_PROGRESS" }
                                VaultFilterPill("DATA", "Data Hunter", selectedFilter == "DATA") { selectedFilter = "DATA" }
                                VaultFilterPill("DEALS", "Sale Sniper", selectedFilter == "DEALS") { selectedFilter = "DEALS" }
                            }
                        }
                    }

                    // Badges Cards
                    items(filteredBadges, key = { it.id }) { badge ->
                        GamerBadgeCard(
                            badge = badge,
                            onClick = { inspectingBadge = badge }
                        )
                    }
                }
            }
        }
    }

    // Inspect Lore Modal
    inspectingBadge?.let { badge ->
        BadgeDetailDialog(badge = badge, onDismiss = { inspectingBadge = null })
    }
}

@Composable
private fun GamerBadgeCard(
    badge: GamerBadge,
    onClick: () -> Unit
) {
    val tierColor = Color(badge.tier.colorHex)
    val borderColor = if (badge.isUnlocked) tierColor.copy(alpha = 0.7f) else SteamBorder

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = SteamSurface,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_item_${badge.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Badge Crest Icon
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (badge.isUnlocked) tierColor.copy(alpha = 0.15f) else SteamSurfaceLight,
                border = BorderStroke(
                    1.5.dp,
                    if (badge.isUnlocked) tierColor else SteamBorder
                ),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badge.iconEmoji,
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = badge.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = if (badge.isUnlocked) SteamTextWhite else SteamTextMuted
                    )

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (badge.isUnlocked) SteamGreenDiscount else SteamSurfaceLight,
                        border = BorderStroke(
                            1.dp,
                            if (badge.isUnlocked) SteamGreenHighlight else SteamBorder
                        )
                    ) {
                        Text(
                            text = if (badge.isUnlocked) "UNLOCKED • +${badge.xpReward} XP" else "${badge.currentProgress}/${badge.targetProgress}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = if (badge.isUnlocked) SteamGreenHighlight else SteamTextMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = badge.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SteamBlueLight
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SteamTextMuted
                )

                if (!badge.isUnlocked) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { badge.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = tierColor,
                        trackColor = SteamHeaderBg
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityMetricPill(
    label: String,
    value: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SteamSurfaceLight,
        border = BorderStroke(1.dp, SteamBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: ",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = SteamTextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = accentColor
            )
        }
    }
}

@Composable
private fun VaultFilterPill(
    id: String,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) SteamBlue.copy(alpha = 0.3f) else SteamSurfaceLight,
        border = BorderStroke(1.dp, if (isSelected) SteamBlueLight else SteamBorder),
        modifier = Modifier.testTag("vault_filter_$id")
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                fontSize = 10.sp
            ),
            color = if (isSelected) SteamBlueLight else SteamTextMuted,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun BadgeDetailDialog(
    badge: GamerBadge,
    onDismiss: () -> Unit
) {
    val tierColor = Color(badge.tier.colorHex)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SteamDarkBg,
            border = BorderStroke(1.5.dp, tierColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("badge_detail_modal")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = tierColor.copy(alpha = 0.2f),
                    border = BorderStroke(2.dp, tierColor),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = badge.iconEmoji,
                            fontSize = 36.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = badge.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = SteamTextWhite
                )

                Text(
                    text = "${badge.tier.displayName.uppercase()} TIER • ${badge.category.title.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = tierColor
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SteamTextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = SteamBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Reward XP:",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteamTextMuted
                    )
                    Text(
                        text = "+${badge.xpReward} XP",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Black),
                        color = SteamGreenHighlight
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Status:",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteamTextMuted
                    )
                    Text(
                        text = if (badge.isUnlocked) "UNLOCKED ${badge.formattedUnlockedDate ?: ""}" else "${badge.currentProgress}/${badge.targetProgress} ${badge.progressLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = if (badge.isUnlocked) SteamGreenHighlight else SteamBlueLight
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    color = SteamSurfaceLight,
                    border = BorderStroke(1.dp, SteamBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CLOSE DETAILS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SteamTextWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Toast banner displayed whenever XP is gained or a Badge is unlocked.
 */
@Composable
fun GamerReputationToastBanner(
    event: GamerReputationEvent?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
    ) {
        if (event != null) {
            Surface(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                color = SteamHeaderBg,
                border = BorderStroke(
                    1.5.dp,
                    when (event) {
                        is GamerReputationEvent.BadgeUnlocked -> Color(BadgeTier.GOLD.colorHex)
                        is GamerReputationEvent.LevelUp -> SteamGreenHighlight
                        is GamerReputationEvent.XpGained -> SteamBlueLight
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("reputation_toast_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (event) {
                        is GamerReputationEvent.BadgeUnlocked -> {
                            Text(
                                text = event.badge.iconEmoji,
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🎖️ BADGE UNLOCKED: ${event.badge.name.uppercase()}!",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    ),
                                    color = Color(BadgeTier.GOLD.colorHex)
                                )
                                Text(
                                    text = "${event.badge.subtitle} • +${event.badge.xpReward} Bonus XP",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = SteamTextWhite
                                )
                            }
                        }
                        is GamerReputationEvent.LevelUp -> {
                            Text(
                                text = "🎉",
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LEVEL UP! REACHED LEVEL ${event.newLevel}!",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    ),
                                    color = SteamGreenHighlight
                                )
                                Text(
                                    text = "New Title: ${event.title}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = SteamTextWhite
                                )
                            }
                        }
                        is GamerReputationEvent.XpGained -> {
                            Text(
                                text = "⚡",
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "+${event.amount} XP EARNED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    ),
                                    color = SteamBlueLight
                                )
                                Text(
                                    text = event.reason,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = SteamTextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = SteamTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
