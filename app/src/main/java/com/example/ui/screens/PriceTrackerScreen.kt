package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.DisposableEffect
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.util.AudioRecorderHelper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableStateOf
import com.example.data.local.WishlistItemEntity
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.ui.components.CurrencySelectorChip
import com.example.ui.components.CurrencySelectorDialog
import coil.compose.AsyncImage
import com.example.data.model.GameItem
import com.example.data.model.StoreDeal
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlitchText
import com.example.ui.components.MultiGamePriceTrendSection
import com.example.ui.components.ParallaxCyberCard
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberCardSurface
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberElectricPurple
import com.example.ui.theme.CyberGlitchRed
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberSynthPink
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.CyberWarningAmber
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SteamNavy
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis
import com.example.ui.viewmodel.GamingDnaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceTrackerScreen(
    viewModel: GamingDnaViewModel,
    onOpenGameDetail: (GameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val deals by viewModel.storeDeals.collectAsState()
    val allGames by viewModel.recommendedGames.collectAsState()
    val wishlist by viewModel.wishlistItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val platformFilter by viewModel.selectedPlatformFilter.collectAsState()
    val currency by viewModel.selectedCurrency.collectAsState()
    val reputationEvent by viewModel.reputationEvent.collectAsState()
    var showCurrencyDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val isTranscribing by viewModel.isAudioTranscribing.collectAsState()
    val audioRecorder = remember { AudioRecorderHelper(context) }
    var isRecording by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (audioRecorder.isRecording) {
                audioRecorder.cancelRecording()
            }
        }
    }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = audioRecorder.startRecording()
            if (file != null) {
                isRecording = true
            }
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Live Sales & Bundles", "Seasonality Guide", "Price Watchlist (${wishlist.size})")

    if (showCurrencyDialog) {
        CurrencySelectorDialog(
            selectedCurrency = currency,
            onSelectCurrency = { viewModel.setCurrency(it) },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    val filteredGames = allGames.filter { game ->
        val matchesSearch = game.title.contains(searchQuery, ignoreCase = true) ||
                game.genres.any { it.contains(searchQuery, ignoreCase = true) }
        val matchesPlatform = when (platformFilter) {
            "Steam" -> game.platforms.any { it.contains("Steam", ignoreCase = true) }
            "PlayStation" -> game.platforms.any { it.contains("PS", ignoreCase = true) }
            else -> true
        }
        matchesSearch && matchesPlatform
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("price_tracker_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            com.example.ui.components.GamerReputationToastBanner(
                event = reputationEvent,
                onDismiss = { viewModel.dismissReputationEvent() }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = com.example.ui.theme.SteamSurfaceLight,
                        border = BorderStroke(1.dp, com.example.ui.theme.SteamBorder),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = null,
                                tint = com.example.ui.theme.SteamGreenHighlight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STEAM PRICE RADAR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = com.example.ui.theme.SteamTextWhite
                        )
                        Text(
                            text = "Historical Trend Curves & Seasonal Sale Cycles",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.SteamBlueLight
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    CurrencySelectorChip(
                        selectedCurrency = currency,
                        onClick = { showCurrencyDialog = true }
                    )
                }
            }
        }

        // Steam Seasonal Sale Radar Card
        item {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = com.example.ui.theme.SteamSurface,
                border = BorderStroke(1.dp, com.example.ui.theme.SteamGreenHighlight.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = com.example.ui.theme.SteamGreenHighlight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "NEXT MAJOR STEAM SALE EVENT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = com.example.ui.theme.SteamGreenHighlight
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = com.example.ui.theme.SteamGreenDiscount
                        ) {
                            Text(
                                text = "UPCOMING",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                color = com.example.ui.theme.SteamGreenHighlight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Steam Summer Sale 2026",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = com.example.ui.theme.SteamTextWhite
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Historically 65% average discount across 30,000+ catalog titles. Add games to your Wishlist to receive background price drop notifications!",
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.SteamTextMuted
                    )
                }
            }
        }

        // Search Bar
        item {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search any game, publisher, or genre...", color = TextDisabled) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CyberNeonCyan)
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            if (isTranscribing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = CyberNeonCyan,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (isRecording) {
                                        val file = audioRecorder.stopRecording()
                                        isRecording = false
                                        if (file != null) {
                                            viewModel.transcribeAudio(file) { transcribedText ->
                                                if (transcribedText.isNotBlank()) {
                                                    val cleanQuery = transcribedText.trim().removeSuffix(".")
                                                    viewModel.setSearchQuery(cleanQuery)
                                                }
                                            }
                                        }
                                    } else {
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED

                                        if (hasPermission) {
                                            val file = audioRecorder.startRecording()
                                            if (file != null) {
                                                isRecording = true
                                            }
                                        } else {
                                            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("price_tracker_voice_search_btn")
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = if (isRecording) "Stop voice search recording" else "Voice search with Gemini AI",
                                    tint = if (isRecording) CyberSynthPink else CyberNeonCyan
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("price_tracker_search_field"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isRecording) CyberSynthPink else CyberNeonCyan,
                        unfocusedBorderColor = if (isRecording) CyberSynthPink else CyberBorderSubtle,
                        focusedTextColor = TextHighEmphasis,
                        unfocusedTextColor = TextHighEmphasis,
                        cursorColor = CyberNeonCyan,
                        focusedContainerColor = CyberCardSurface,
                        unfocusedContainerColor = CyberCardSurface
                    ),
                    singleLine = true
                )

                if (isRecording) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = CyberSynthPink.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberSynthPink),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(CyberSynthPink, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "LISTENING... Speak title/genre (e.g. Cyberpunk 2077)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberSynthPink
                                )
                            }
                            Text(
                                text = "TAP MIC TO FINISH",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberNeonCyan
                            )
                        }
                    }
                }

                if (isTranscribing) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "⚡ Transcribing voice query with gemini-3.5-transcribe...",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberNeonCyan
                    )
                }
            }
        }

        // Tabs
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = CyberDarkSurface,
                contentColor = CyberNeonCyan,
                edgePadding = 0.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = CyberNeonCyan,
                        height = 3.dp
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Black else FontWeight.Normal,
                                    fontSize = 11.sp
                                ),
                                color = if (selectedTabIndex == index) CyberNeonCyan else TextMediumEmphasis
                            )
                        }
                    )
                }
            }
        }

        when (selectedTabIndex) {
            0 -> {
                // Live Ongoing Deals & Bundles
                item {
                    Text(
                        text = "FEATURED STORE CAMPAIGNS & BUNDLES",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextHighEmphasis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(deals, key = { it.id }) { deal ->
                            StoreDealCard(
                                deal = deal,
                                onOpenStore = {
                                    viewModel.onStoreDealInspected(deal)
                                    com.example.util.SecuritySanitizer.openSecureExternalUrl(context, deal.directUrl)
                                }
                            )
                        }
                    }
                }

                // Platform Filter Chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FILTER:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDisabled
                        )
                        listOf("All", "Steam", "PlayStation").forEach { platform ->
                            val isSelected = platformFilter == platform
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setPlatformFilter(platform) },
                                label = { Text(platform) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberNeonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = CyberNeonCyan,
                                    containerColor = CyberCardSurface,
                                    labelColor = TextMediumEmphasis
                                )
                            )
                        }
                    }
                }

                // Game List with Prices
                items(filteredGames, key = { it.id }) { game ->
                    GamePriceItemRow(
                        game = game,
                        currency = currency,
                        onClick = {
                            viewModel.onPriceTrendAnalyzed(game.id)
                            onOpenGameDetail(game)
                        },
                        onLaunchSteam = {
                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, game.steamUrl)
                        },
                        onLaunchPS = {
                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, game.psStoreUrl)
                        }
                    )
                }
            }

            1 -> {
                // Interactive D3/Recharts-grade Historical Price Trend Graphs & Seasonality Guide
                item {
                    MultiGamePriceTrendSection(games = allGames, currency = currency)
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    SeasonalityIntelligenceGuide()
                }
            }

            2 -> {
                // Watchlist
                if (wishlist.isEmpty()) {
                    item {
                        Surface(
                            color = CyberCardSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = TextDisabled,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "NO TRACKED GAMES YET",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextHighEmphasis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap the bookmark icon on any game to set a target price alert and track historical price cycles.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMediumEmphasis,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                } else {
                    items(wishlist, key = { it.id }) { item ->
                        Surface(
                            color = CyberCardSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    allGames.find { it.id == item.id }?.let { onOpenGameDetail(it) }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = item.bannerUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextHighEmphasis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "CURRENT: ${Currencies.format(item.currentPrice, currency)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = CyberNeonLime
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "TARGET: ${Currencies.format(item.targetAlertPrice, currency)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = CyberWarningAmber
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        onClick = {
                                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, item.steamUrl)
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        color = SteamNavy,
                                        modifier = Modifier.padding(end = 6.dp)
                                    ) {
                                        Text(
                                            text = "STEAM",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = CyberNeonCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                                        )
                                    }

                                    Surface(
                                        onClick = {
                                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, item.psStoreUrl)
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        color = PlayStationBlue,
                                        modifier = Modifier.padding(end = 6.dp)
                                    ) {
                                        Text(
                                            text = "PS",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = TextHighEmphasis,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                                        )
                                    }

                                    Surface(
                                        onClick = {
                                            viewModel.removeFromWishlist(item.id)
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        color = CyberVoidBlack.copy(alpha = 0.7f),
                                        border = BorderStroke(1.dp, CyberGlitchRed.copy(alpha = 0.4f)),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Bookmark,
                                                contentDescription = "Remove from wishlist",
                                                tint = CyberGlitchRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StoreDealCard(
    deal: StoreDeal,
    onOpenStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenStore,
        shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
        color = CyberCardSurface,
        border = BorderStroke(1.dp, CyberBorderSubtle),
        modifier = modifier
            .width(260.dp)
            .height(180.dp)
            .testTag("store_deal_${deal.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
            ) {
                AsyncImage(
                    model = deal.bannerUrl,
                    contentDescription = deal.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = CyberDarkSurface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "ENDS IN ${deal.endsIn.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CyberWarningAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deal.store.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (deal.store == "Steam") CyberNeonCyan else PlayStationBlue
                        )
                    )
                    Text(
                        text = "UP TO -${deal.discountUpTo}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = CyberNeonLime
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = deal.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextHighEmphasis,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun GamePriceItemRow(
    game: GameItem,
    onClick: () -> Unit,
    onLaunchSteam: () -> Unit,
    onLaunchPS: () -> Unit,
    modifier: Modifier = Modifier,
    currency: Currency = Currencies.USD
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = CyberCardSurface,
        border = BorderStroke(1.dp, CyberBorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .testTag("game_price_row_${game.id}")
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = game.bannerUrl,
                contentDescription = game.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextHighEmphasis,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = Currencies.format(game.currentPrice, currency),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black
                        ),
                        color = CyberNeonLime
                    )
                    if (game.discountPercent > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "-${game.discountPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberNeonLime
                        )
                    }
                }
                Text(
                    text = "Lowest in: ${game.prediction.historicalBestMonth}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextDisabled
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    onClick = onLaunchSteam,
                    shape = RoundedCornerShape(4.dp),
                    color = SteamNavy,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = "STEAM ↗",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = CyberNeonCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    onClick = onLaunchPS,
                    shape = RoundedCornerShape(4.dp),
                    color = PlayStationBlue
                ) {
                    Text(
                        text = "PS STORE ↗",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = TextHighEmphasis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/**
 * Annual Seasonality Guide explaining the exact times of the year
 * prices hit their lowest records.
 */
@Composable
fun SeasonalityIntelligenceGuide() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberCardSurface, RoundedCornerShape(12.dp))
            .border(1.dp, CyberBorderSubtle, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = CyberNeonCyan)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ANNUAL PRICE CYCLE PLAYBOOK",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = TextHighEmphasis
            )
        }

        Text(
            text = "Historical analytics across 50,000+ Steam and PlayStation Store transactions show distinct discount windows. Use this calendar to schedule purchases:",
            style = MaterialTheme.typography.bodySmall,
            color = TextMediumEmphasis
        )

        SeasonalPeriodCard(
            period = "JUNE - JULY (SUMMER MAXIMUM)",
            events = "Steam Summer Sale + PlayStation Days of Play",
            avgDiscount = "-50% to -75%",
            strategy = "The #1 best time for PC backlogs & PlayStation first-party exclusives. All publishers align."
        )

        SeasonalPeriodCard(
            period = "LATE NOVEMBER (BLACK FRIDAY)",
            events = "Steam Autumn Sale + PS Black Friday & Cyber Week",
            avgDiscount = "-35% to -60%",
            strategy = "First major discounts on games released earlier that spring. Huge PlayStation Plus subscription discounts."
        )

        SeasonalPeriodCard(
            period = "LATE DECEMBER (WINTER / HOLIDAYS)",
            events = "Steam Winter Sale + PS Holiday Sale",
            avgDiscount = "-50% to -80%",
            strategy = "The biggest catalog-wide sale of the year. Historically matches or exceeds Summer discounts."
        )

        SeasonalPeriodCard(
            period = "MARCH / MAY (SPRING / GOLDEN WEEK)",
            events = "Steam Spring Sale + PS Big in Japan & Golden Week",
            avgDiscount = "-30% to -50%",
            strategy = "Best window for JRPGs, anime fighters, FromSoftware, Capcom, and Square Enix titles."
        )
    }
}

@Composable
fun SeasonalPeriodCard(
    period: String,
    events: String,
    avgDiscount: String,
    strategy: String
) {
    Surface(
        color = CyberDarkSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, CyberBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = period,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = CyberNeonCyan
                )
                Text(
                    text = avgDiscount,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = CyberNeonLime
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = events,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextHighEmphasis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strategy,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = TextMediumEmphasis
            )
        }
    }
}
