package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.DnaRadarChart
import com.example.ui.components.GamingDnaBrandMark
import com.example.ui.components.GamerReputationToastBanner
import com.example.ui.components.GamerReputationVaultDialog
import com.example.ui.components.GlitchText
import com.example.ui.components.ParallaxCyberCard
import com.example.ui.theme.CyberBorderGlow
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberCardSurface
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberElectricPurple
import com.example.ui.theme.CyberGlitchRed
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberSynthPink
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis
import com.example.ui.viewmodel.AiAnalysisState
import com.example.ui.viewmodel.GamingDnaViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DnaAnalyzerScreen(
    viewModel: GamingDnaViewModel,
    onNavigateToRecommendations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profile.collectAsState()
    val aiState by viewModel.aiAnalysisState.collectAsState()
    val account by viewModel.currentAccount.collectAsState()
    val gamerStats by viewModel.gamerStats.collectAsState()
    val gamerLevelInfo by viewModel.gamerLevelInfo.collectAsState()
    val badges by viewModel.badges.collectAsState()
    val reputationEvent by viewModel.reputationEvent.collectAsState()
    var customNotes by remember { mutableStateOf("") }
    var showBadgeVaultDialog by remember { mutableStateOf(false) }

    val availableGenres = listOf(
        "Souls-like", "Cyberpunk RPG", "Tactical Action", "Roguelike",
        "Open World", "Mecha / Sci-Fi", "CRPG / Turn-Based", "Horror",
        "Competitive Shooter", "Co-op PvE", "Indie Masterpiece"
    )

    val platforms = listOf("PC & PlayStation", "PC (Steam)", "PlayStation (PS5/PS4)")
    var showSecurityDialog by remember { mutableStateOf(false) }

    if (showSecurityDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = CyberNeonCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DATA SECURITY & ISOLATION",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = TextHighEmphasis
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "This application implements strict security safeguards to guarantee complete device safety and privacy:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMediumEmphasis
                    )

                    SecurityBullet(
                        title = "App Sandboxing (Zero App Conflicts)",
                        detail = "All player data is stored inside a private Linux UID sandbox. No other apps on your phone can inspect or access your profile."
                    )
                    SecurityBullet(
                        title = "Encrypted HTTPS Store Whitelisting",
                        detail = "Outbound store links are verified and restricted exclusively to official Steam and PlayStation domains."
                    )
                    SecurityBullet(
                        title = "AI Prompt Injection Guard",
                        detail = "All player input fields undergo multi-pass sanitization before neural synthesis."
                    )
                    SecurityBullet(
                        title = "No Trackers / Telemetry",
                        detail = "Zero third-party tracking, ad IDs, or invasive analytics."
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        onClick = {
                            viewModel.clearAllData()
                            showSecurityDialog = false
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = CyberGlitchRed.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberGlitchRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "RESET & WIPE ALL STORED LOCAL DATA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberGlitchRed,
                            modifier = Modifier.padding(10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            },
            confirmButton = {
                CyberButton(
                    text = "CLOSE",
                    onClick = { showSecurityDialog = false },
                    primaryColor = CyberNeonCyan,
                    modifier = Modifier.height(40.dp)
                )
            },
            containerColor = CyberCardSurface
        )
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("dna_analyzer_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            GamerReputationToastBanner(
                event = reputationEvent,
                onDismiss = { viewModel.dismissReputationEvent() }
            )
            Spacer(modifier = Modifier.height(10.dp))
            // Official Steam Brand Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GamingDnaBrandMark(
                        size = 42.dp,
                        cornerRadius = 10.dp,
                        contentDescription = "GamingDNA Logo",
                        testTagName = "dna_lab_brand_logo"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STEAM DNA LAB",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = com.example.ui.theme.SteamTextWhite
                        )
                        Text(
                            text = "Gamer Intelligence & Preference Radar",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.SteamBlueLight
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { viewModel.logoutGamer() },
                        shape = RoundedCornerShape(6.dp),
                        color = com.example.ui.theme.SteamSurfaceLight,
                        border = BorderStroke(1.dp, com.example.ui.theme.SteamBorder),
                        modifier = Modifier.testTag("switch_gamer_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SWITCH GAMER ↺",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = com.example.ui.theme.SteamBlueLight
                            )
                        }
                    }

                    Surface(
                        onClick = { showSecurityDialog = true },
                        shape = RoundedCornerShape(6.dp),
                        color = com.example.ui.theme.SteamGreenDiscount,
                        border = BorderStroke(1.dp, com.example.ui.theme.SteamGreenHighlight),
                        modifier = Modifier.testTag("security_shield_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = com.example.ui.theme.SteamGreenHighlight,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SANDBOXED",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                color = com.example.ui.theme.SteamGreenHighlight
                            )
                        }
                    }
                }
            }
        }

        // Active Steam Gamer Profile Card
        item {
            val account by viewModel.currentAccount.collectAsState()
            val activeGamerTag = account?.gamerTag ?: profile.gamerTag
            val activeLevel = account?.steamLevel ?: 1
            val activePlatform = account?.primaryPlatform ?: profile.primaryPlatform

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = com.example.ui.theme.SteamSurface,
                border = BorderStroke(1.2.dp, com.example.ui.theme.SteamBlueLight.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar with Steam online ring
                        Surface(
                            shape = CircleShape,
                            color = com.example.ui.theme.SteamHeaderBg,
                            border = BorderStroke(2.dp, com.example.ui.theme.SteamBlueLight),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = "Avatar",
                                    tint = com.example.ui.theme.SteamBlueLight,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeGamerTag,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = com.example.ui.theme.SteamTextWhite
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = com.example.ui.theme.SteamBlue.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, com.example.ui.theme.SteamBlueLight)
                                ) {
                                    Text(
                                        text = "LVL ${gamerLevelInfo.level} • ${gamerLevelInfo.title.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                        color = com.example.ui.theme.SteamBlueLight,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "● Online • In-Game: Steam DNA Radar",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = com.example.ui.theme.SteamGreenHighlight
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = com.example.ui.theme.SteamSurfaceLight,
                            border = BorderStroke(1.dp, com.example.ui.theme.SteamBorder)
                        ) {
                            Text(
                                text = activePlatform,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = com.example.ui.theme.SteamTextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = com.example.ui.theme.SteamBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = profile.archetype.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        ),
                        color = com.example.ui.theme.SteamBlueLight
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = profile.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.SteamTextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AttributePill("PLAYSTYLE", profile.playstyle)
                        AttributePill("HOURS / WEEK", "${profile.hoursPerWeek} hrs")
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = com.example.ui.theme.SteamBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Steam Level XP Progression Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STEAM LEVEL XP PROGRESSION",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = com.example.ui.theme.SteamTextMuted
                        )
                        Text(
                            text = "${gamerLevelInfo.xpInCurrentLevel} / ${gamerLevelInfo.xpRequiredForNextLevel} XP (Total: ${"%,d".format(gamerLevelInfo.totalXp)})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                            color = com.example.ui.theme.SteamBlueLight
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { gamerLevelInfo.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = com.example.ui.theme.SteamBlueLight,
                        trackColor = com.example.ui.theme.SteamHeaderBg,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dynamic Gamer Badges Showcase & Interactive Vault Launcher
                    val unlockedBadges = badges.filter { it.isUnlocked }
                    val displayBadges = if (unlockedBadges.isNotEmpty()) unlockedBadges.take(3) else badges.take(3)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "REPUTATION BADGES (${badges.count { it.isUnlocked }} / ${badges.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = com.example.ui.theme.SteamTextMuted
                        )
                        Surface(
                            onClick = { showBadgeVaultDialog = true },
                            shape = RoundedCornerShape(4.dp),
                            color = com.example.ui.theme.SteamBlue.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, com.example.ui.theme.SteamBlueLight),
                            modifier = Modifier.testTag("open_badge_vault_button")
                        ) {
                            Text(
                                text = "BADGE VAULT 🏆",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                color = com.example.ui.theme.SteamBlueLight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        displayBadges.forEach { badge ->
                            val tierColor = Color(badge.tier.colorHex)
                            Surface(
                                onClick = { showBadgeVaultDialog = true },
                                shape = RoundedCornerShape(6.dp),
                                color = if (badge.isUnlocked) tierColor.copy(alpha = 0.15f) else com.example.ui.theme.SteamSurfaceLight,
                                border = BorderStroke(1.dp, if (badge.isUnlocked) tierColor else com.example.ui.theme.SteamBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = badge.iconEmoji, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = badge.name.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 9.sp
                                        ),
                                        color = if (badge.isUnlocked) tierColor else com.example.ui.theme.SteamTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }


        // 6-Axis Radar Chart
        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = com.example.ui.theme.SteamSurface),
                border = BorderStroke(1.dp, com.example.ui.theme.SteamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TACTICAL PLAYSTYLE ATTRIBUTES",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = com.example.ui.theme.SteamTextWhite
                    )
                    Text(
                        text = "Real-Time 6-Axis Preference Calibration",
                        style = MaterialTheme.typography.labelSmall,
                        color = com.example.ui.theme.SteamBlueLight
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    DnaRadarChart(
                        stats = profile.stats,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        chartColor = com.example.ui.theme.SteamBlueLight
                    )
                }
            }
        }

        // Interactive Attribute Sliders
        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = com.example.ui.theme.SteamSurface),
                border = BorderStroke(1.dp, com.example.ui.theme.SteamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "TUNE YOUR GAMING ATTRIBUTES",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = com.example.ui.theme.SteamTextWhite
                    )
                    Text(
                        text = "Adjust sliders to instantly recalibrate recommendations & radar",
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.SteamTextMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                profile.stats.forEach { (statName, statVal) ->
                    StatSlider(
                        label = statName,
                        value = statVal,
                        onValueChange = { newVal ->
                            viewModel.updateStat(statName, newVal)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

        // Platforms Selector
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "PREFERRED GAMING ECOSYSTEM",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextHighEmphasis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    platforms.forEach { platform ->
                        val isSelected = profile.primaryPlatform == platform
                        Surface(
                            onClick = {
                                viewModel.updateProfile(profile.copy(primaryPlatform = platform))
                            },
                            shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                            color = if (isSelected) CyberNeonCyan.copy(alpha = 0.2f) else CyberCardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) CyberNeonCyan else CyberBorderSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = platform,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) CyberNeonCyan else TextMediumEmphasis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Favorite Genres FlowRow
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "FAVORITE GENRES & THEMES",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextHighEmphasis
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableGenres.forEach { genre ->
                        val isSelected = profile.favoriteGenres.contains(genre)
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.toggleGenre(genre) },
                            label = {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberElectricPurple.copy(alpha = 0.3f),
                                selectedLabelColor = CyberNeonCyan,
                                containerColor = CyberCardSurface,
                                labelColor = TextMediumEmphasis
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) CyberNeonCyan else CyberBorderSubtle
                            )
                        )
                    }
                }
            }
        }

        // Custom AI Prompt Note
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "AI NEURAL DIRECTIVE (OPTIONAL)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextHighEmphasis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "E.g.: 'Look for Souls-likes under $30 with dark fantasy lore' or 'Best PS5 exclusives for weekend sessions'",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDisabled
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customNotes,
                    onValueChange = { customNotes = it },
                    placeholder = { Text("Enter prompt for GamingDNA AI...", color = TextDisabled) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_ai_notes_field"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberNeonCyan,
                        unfocusedBorderColor = CyberBorderSubtle,
                        focusedTextColor = TextHighEmphasis,
                        unfocusedTextColor = TextHighEmphasis,
                        cursorColor = CyberNeonCyan,
                        focusedContainerColor = CyberCardSurface,
                        unfocusedContainerColor = CyberCardSurface
                    ),
                    maxLines = 3
                )
            }
        }

        // AI Synthesis Trigger Button
        item {
            val isLoading = aiState is AiAnalysisState.Loading
            CyberButton(
                text = if (isLoading) "SYNTHESIZING NEURAL DNA..." else "SYNTHESIZE WITH GEMINI AI",
                onClick = {
                    viewModel.runAiDnaAnalysis(customNotes)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("synthesize_dna_button"),
                primaryColor = CyberNeonCyan,
                enabled = !isLoading,
                icon = {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = CyberNeonCyan,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = CyberNeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            // Status message
            AnimatedVisibility(
                visible = aiState is AiAnalysisState.Success || aiState is AiAnalysisState.Error,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                when (val state = aiState) {
                    is AiAnalysisState.Success -> {
                        Surface(
                            color = CyberNeonLime.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberNeonLime.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .clickable { onNavigateToRecommendations() }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = CyberNeonLime)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextHighEmphasis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "TAP TO VIEW RECOMMENDATIONS →",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberNeonLime
                                    )
                                }
                            }
                        }
                    }
                    is AiAnalysisState.Error -> {
                        Surface(
                            color = CyberGlitchRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberGlitchRed.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberGlitchRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    else -> {}
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showBadgeVaultDialog) {
        GamerReputationVaultDialog(
            levelInfo = gamerLevelInfo,
            stats = gamerStats,
            badges = badges,
            gamerTag = account?.gamerTag ?: profile.gamerTag,
            onDismiss = { showBadgeVaultDialog = false }
        )
    }
}

@Composable
private fun SecurityBullet(title: String, detail: String) {
    Column {
        Text(
            text = "• $title",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CyberNeonCyan
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = TextMediumEmphasis,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun StatSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMediumEmphasis
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                color = CyberNeonCyan
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.1f..1.0f,
            colors = SliderDefaults.colors(
                thumbColor = CyberNeonCyan,
                activeTrackColor = CyberNeonCyan,
                inactiveTrackColor = CyberBorderSubtle
            )
        )
    }
}

@Composable
private fun AttributePill(title: String, value: String) {
    Surface(
        color = CyberDarkSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, CyberBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextDisabled
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextHighEmphasis
            )
        }
    }
}

@Composable
private fun GamerBadgePill(title: String, textColor: Color, bgColor: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = bgColor,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.5f))
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
            color = textColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}
