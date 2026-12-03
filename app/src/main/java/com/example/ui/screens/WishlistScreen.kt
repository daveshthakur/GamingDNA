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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.util.SocialShareHelper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.WishlistItemEntity
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GameItem
import com.example.ui.components.CurrencySelectorChip
import com.example.ui.components.CurrencySelectorDialog
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.GlitchText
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
import com.example.ui.theme.PlayStationCyan
import com.example.ui.theme.SteamAccent
import com.example.ui.theme.SteamBlue
import com.example.ui.theme.SteamNavy
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis
import com.example.ui.viewmodel.GamingDnaViewModel

@Composable
fun WishlistScreen(
    viewModel: GamingDnaViewModel,
    onOpenGameDetail: (GameItem) -> Unit,
    onNavigateToMatches: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wishlist by viewModel.wishlistItems.collectAsState()
    val allGames by viewModel.recommendedGames.collectAsState()
    val currency by viewModel.selectedCurrency.collectAsState()
    val reputationEvent by viewModel.reputationEvent.collectAsState()
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }
    val context = LocalContext.current

    val isScanningPrices by viewModel.isScanningPrices.collectAsState()
    val lastScanMessage by viewModel.lastScanMessage.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    // Dialog state for editing target alert price
    var itemToEditTargetPrice by remember { mutableStateOf<WishlistItemEntity?>(null) }
    var itemToEditNote by remember { mutableStateOf<WishlistItemEntity?>(null) }

    if (showCurrencyDialog) {
        CurrencySelectorDialog(
            selectedCurrency = currency,
            onSelectCurrency = { viewModel.setCurrency(it) },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    // Target Alert Price Dialog
    itemToEditTargetPrice?.let { item ->
        EditTargetPriceDialog(
            item = item,
            currency = currency,
            onDismiss = { itemToEditTargetPrice = null },
            onSave = { newPriceUsd ->
                viewModel.updateWishlistTargetPrice(item.id, newPriceUsd)
                itemToEditTargetPrice = null
            }
        )
    }

    // Custom Note Dialog
    itemToEditNote?.let { item ->
        EditNoteDialog(
            item = item,
            onDismiss = { itemToEditNote = null },
            onSave = { newNote ->
                viewModel.updateWishlistNote(item.id, newNote)
                itemToEditNote = null
            }
        )
    }

    val filteredList = remember(wishlist, selectedFilter) {
        when (selectedFilter) {
            "Ready to Buy" -> wishlist.filter { it.currentPrice <= it.targetAlertPrice }
            "All-Time Lows" -> wishlist.filter { it.isAllTimeLow }
            "Discounted" -> wishlist.filter { it.discountPercent > 0 }
            else -> wishlist
        }
    }

    val totalPotentialSavings = remember(wishlist) {
        wishlist.sumOf { maxOf(0.0, it.originalPrice - it.currentPrice) }
    }

    val readyToBuyCount = remember(wishlist) {
        wishlist.count { it.currentPrice <= it.targetAlertPrice }
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("wishlist_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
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
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = com.example.ui.theme.SteamBlueLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STEAM WISHLIST RADAR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = com.example.ui.theme.SteamTextWhite
                        )
                        Text(
                            text = "Background Price Drop Monitor & Target Alerts",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.SteamBlueLight
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (wishlist.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                SocialShareHelper.shareEntireWishlist(context, wishlist, currency)
                            },
                            modifier = Modifier.testTag("wishlist_share_all_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Wishlist",
                                tint = com.example.ui.theme.SteamBlueLight
                            )
                        }
                    }
                    CurrencySelectorChip(
                        selectedCurrency = currency,
                        onClick = { showCurrencyDialog = true }
                    )
                }
            }
        }

        // Summary KPI Metrics Row
        if (wishlist.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Metric 1: Saved Count
                    WishlistMetricCard(
                        title = "SAVED TITLES",
                        value = "${wishlist.size}",
                        accentColor = CyberNeonCyan,
                        modifier = Modifier.weight(1f)
                    )

                    // Metric 2: Potential Savings
                    WishlistMetricCard(
                        title = "TOTAL SAVINGS",
                        value = Currencies.format(totalPotentialSavings, currency),
                        accentColor = CyberNeonLime,
                        modifier = Modifier.weight(1.3f)
                    )

                    // Metric 3: Ready to Buy
                    WishlistMetricCard(
                        title = "TARGET HIT",
                        value = "$readyToBuyCount",
                        accentColor = if (readyToBuyCount > 0) CyberNeonLime else CyberWarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Background Price Drop Monitor Control Card
            item {
                WishlistMonitorControlCard(
                    isScanning = isScanningPrices,
                    lastScanMessage = lastScanMessage,
                    onScanNow = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!hasPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        viewModel.scanWishlistPrices()
                    },
                    onSimulateTest = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!hasPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        viewModel.simulatePriceDropAlert()
                    }
                )
            }

            // Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filterOptions = listOf(
                        "All" to "All (${wishlist.size})",
                        "Ready to Buy" to "Ready to Buy ($readyToBuyCount)",
                        "All-Time Lows" to "All-Time Lows (${wishlist.count { it.isAllTimeLow }})",
                        "Discounted" to "On Sale (${wishlist.count { it.discountPercent > 0 }})"
                    )

                    items(filterOptions) { (key, label) ->
                        val isSelected = selectedFilter == key
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilter = key },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberNeonCyan.copy(alpha = 0.18f),
                                selectedLabelColor = CyberNeonCyan,
                                containerColor = CyberCardSurface,
                                labelColor = TextMediumEmphasis
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CyberBorderSubtle,
                                selectedBorderColor = CyberNeonCyan,
                                borderWidth = 1.2.dp
                            ),
                            modifier = Modifier.testTag("wishlist_filter_$key")
                        )
                    }
                }
            }
        }

        // Empty State or List of Wishlist Cards
        if (wishlist.isEmpty()) {
            item {
                Surface(
                    color = CyberCardSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyberBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CyberSynthPink.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, CyberSynthPink.copy(alpha = 0.3f)),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = CyberSynthPink,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "NO GAMES IN WISHLIST",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = TextHighEmphasis
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Save PC & PlayStation games from your DNA Matches to track real-time price drops, set custom alert thresholds, and jump straight to Steam or PS Store checkout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMediumEmphasis,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        CyberButton(
                            text = "EXPLORE DNA MATCHES",
                            onClick = onNavigateToMatches,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wishlist_explore_matches_btn"),
                            primaryColor = CyberSynthPink
                        )
                    }
                }
            }
        } else {
            items(filteredList, key = { it.id }) { item ->
                val fullGame = allGames.find { it.id == item.id }

                WishlistGameCard(
                    item = item,
                    currency = currency,
                    onOpenDetail = {
                        if (fullGame != null) {
                            viewModel.onPriceTrendAnalyzed(fullGame.id)
                            onOpenGameDetail(fullGame)
                        }
                    },
                    onDelete = {
                        viewModel.removeFromWishlist(item.id)
                    },
                    onEditTargetPrice = {
                        itemToEditTargetPrice = item
                    },
                    onEditNote = {
                        itemToEditNote = item
                    },
                    onLaunchSteam = {
                        com.example.util.SecuritySanitizer.openSecureExternalUrl(context, item.steamUrl)
                    },
                    onLaunchPS = {
                        com.example.util.SecuritySanitizer.openSecureExternalUrl(context, item.psStoreUrl)
                    },
                    onShare = {
                        SocialShareHelper.shareWishlistGame(context, item, currency)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun WishlistMetricCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberCardSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CyberBorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextDisabled,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                ),
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun WishlistGameCard(
    item: WishlistItemEntity,
    currency: Currency,
    onOpenDetail: () -> Unit,
    onDelete: () -> Unit,
    onEditTargetPrice: () -> Unit,
    onEditNote: () -> Unit,
    onLaunchSteam: () -> Unit,
    onLaunchPS: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTargetReached = item.currentPrice <= item.targetAlertPrice
    val savings = maxOf(0.0, item.originalPrice - item.currentPrice)

    ParallaxCyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wishlist_card_${item.id}"),
        onClick = onOpenDetail,
        borderColor = if (isTargetReached) CyberNeonLime.copy(alpha = 0.7f) else CyberBorderSubtle
    ) {
        Column {
            // Header Image with Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = item.bannerUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CyberVoidBlack.copy(alpha = 0.85f)),
                                startY = 50f
                            )
                        )
                )

                // Top row badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.isAllTimeLow) {
                        CyberBadge(
                            text = "ALL-TIME LOW",
                            color = CyberNeonLime,
                            backgroundColor = CyberVoidBlack.copy(alpha = 0.8f)
                        )
                    } else if (item.discountPercent > 0) {
                        CyberBadge(
                            text = "-${item.discountPercent}% OFF",
                            color = CyberWarningAmber,
                            backgroundColor = CyberVoidBlack.copy(alpha = 0.8f)
                        )
                    } else {
                        CyberBadge(
                            text = "TRACKED",
                            color = CyberNeonCyan,
                            backgroundColor = CyberVoidBlack.copy(alpha = 0.8f)
                        )
                    }

                    // Delete / Un-wishlist button
                    Surface(
                        onClick = onDelete,
                        shape = RoundedCornerShape(8.dp),
                        color = CyberVoidBlack.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CyberGlitchRed.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("wishlist_delete_${item.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove from wishlist",
                                tint = CyberGlitchRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Platforms at bottom left of banner
                if (item.platforms.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Surface(
                            color = SteamNavy.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, SteamAccent)
                        ) {
                            Text(
                                text = item.platforms,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextHighEmphasis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Card Body
            Column(modifier = Modifier.padding(14.dp)) {
                // Title
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    color = TextHighEmphasis,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Price and Savings Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Current Price
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = Currencies.format(item.currentPrice, currency),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = if (item.discountPercent > 0) CyberNeonLime else TextHighEmphasis
                        )

                        if (item.discountPercent > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Currencies.format(item.originalPrice, currency),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = TextDisabled
                            )
                        }
                    }

                    // Target Alert Price Chip
                    Surface(
                        onClick = onEditTargetPrice,
                        shape = RoundedCornerShape(6.dp),
                        color = if (isTargetReached) CyberNeonLime.copy(alpha = 0.15f) else CyberWarningAmber.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, if (isTargetReached) CyberNeonLime else CyberWarningAmber),
                        modifier = Modifier.testTag("wishlist_target_price_btn_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isTargetReached) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = if (isTargetReached) CyberNeonLime else CyberWarningAmber,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "GOAL: ${Currencies.format(item.targetAlertPrice, currency)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = if (isTargetReached) CyberNeonLime else CyberWarningAmber
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goal",
                                tint = if (isTargetReached) CyberNeonLime else CyberWarningAmber,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Target Price Status Alert Banner
                Surface(
                    color = if (isTargetReached) CyberNeonLime.copy(alpha = 0.12f) else CyberDarkSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isTargetReached) CyberNeonLime.copy(alpha = 0.6f) else CyberBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isTargetReached) Icons.Default.ShoppingCart else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = if (isTargetReached) CyberNeonLime else CyberNeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isTargetReached) {
                                "PRICE GOAL REACHED! Save ${Currencies.format(savings, currency)}"
                            } else {
                                "Lowest on Record: ${Currencies.format(item.lowestPrice, currency)}"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isTargetReached) CyberNeonLime else TextMediumEmphasis,
                            fontSize = 11.sp
                        )
                    }
                }

                // Custom User Note (if exists or button to add)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditNote() }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = TextDisabled,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (item.note.isNotBlank()) item.note else "+ Add tracking note (e.g. Wait for Winter Sale)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            fontStyle = if (item.note.isBlank()) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal
                        ),
                        color = if (item.note.isNotBlank()) CyberSynthPink else TextDisabled,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Direct Working Steam & PlayStation Purchase Launcher Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Steam Direct Button
                    Surface(
                        onClick = onLaunchSteam,
                        shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                        color = SteamNavy,
                        border = BorderStroke(1.dp, SteamAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("wishlist_steam_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = SteamBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "STEAM",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = SteamAccent
                            )
                        }
                    }

                    // PlayStation Store Direct Button
                    Surface(
                        onClick = onLaunchPS,
                        shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                        color = PlayStationBlue,
                        border = BorderStroke(1.dp, PlayStationCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("wishlist_ps_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = TextHighEmphasis,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "PS STORE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = TextHighEmphasis
                            )
                        }
                    }

                    // Intel / Details Button
                    Surface(
                        onClick = onOpenDetail,
                        shape = RoundedCornerShape(6.dp),
                        color = CyberDarkSurface,
                        border = BorderStroke(1.dp, CyberBorderSubtle),
                        modifier = Modifier
                            .height(40.dp)
                            .padding(start = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.QueryStats,
                                contentDescription = "View Details",
                                tint = CyberNeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Social Share Button (Intent.ACTION_SEND)
                    Surface(
                        onClick = onShare,
                        shape = RoundedCornerShape(6.dp),
                        color = CyberDarkSurface,
                        border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(40.dp)
                            .padding(start = 2.dp)
                            .testTag("wishlist_share_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Game Deal",
                                tint = CyberNeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditTargetPriceDialog(
    item: WishlistItemEntity,
    currency: Currency,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    // Current target in selected currency
    val initialTargetSelectedCurrency = (item.targetAlertPrice * currency.rateAgainstUsd)
    var textInput by remember { mutableStateOf(String.format(java.util.Locale.US, "%.2f", initialTargetSelectedCurrency)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberCardSurface,
        title = {
            Column {
                Text(
                    text = "TARGET ALERT PRICE",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = CyberNeonLime
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMediumEmphasis,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column {
                Text(
                    text = "Notify when price drops at or below target in ${currency.code}:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextHighEmphasis
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("Target Price (${currency.symbol})") },
                    prefix = { Text("${currency.symbol} ") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberNeonLime,
                        unfocusedBorderColor = CyberBorderSubtle,
                        focusedTextColor = TextHighEmphasis,
                        unfocusedTextColor = TextHighEmphasis,
                        focusedContainerColor = CyberDarkSurface,
                        unfocusedContainerColor = CyberDarkSurface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("target_price_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Quick Presets:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDisabled
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        "20% OFF" to (item.currentPrice * 0.8),
                        "35% OFF" to (item.currentPrice * 0.65),
                        "50% OFF" to (item.originalPrice * 0.5)
                    )

                    presets.forEach { (label, priceInUsd) ->
                        val priceInSelectedCurrency = priceInUsd * currency.rateAgainstUsd
                        Surface(
                            onClick = {
                                textInput = String.format(java.util.Locale.US, "%.2f", priceInSelectedCurrency)
                            },
                            shape = RoundedCornerShape(4.dp),
                            color = CyberDarkSurface,
                            border = BorderStroke(1.dp, CyberBorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CyberNeonCyan,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = textInput.toDoubleOrNull()
                    if (parsed != null && parsed > 0) {
                        val usdEquivalent = parsed / currency.rateAgainstUsd
                        onSave(usdEquivalent)
                    }
                },
                modifier = Modifier.testTag("save_target_price_btn")
            ) {
                Text("SAVE ALERT", color = CyberNeonLime, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextDisabled)
            }
        }
    )
}

@Composable
fun EditNoteDialog(
    item: WishlistItemEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var noteInput by remember { mutableStateOf(item.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberCardSurface,
        title = {
            Text(
                text = "WISHLIST NOTE",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = CyberSynthPink
            )
        },
        text = {
            Column {
                Text(
                    text = "Add a personal shopping note for ${item.title}:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextHighEmphasis
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { if (it.length <= 120) noteInput = it },
                    placeholder = { Text("E.g., Wait for Steam Summer Sale, great on Steam Deck", color = TextDisabled) },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberSynthPink,
                        unfocusedBorderColor = CyberBorderSubtle,
                        focusedTextColor = TextHighEmphasis,
                        unfocusedTextColor = TextHighEmphasis,
                        focusedContainerColor = CyberDarkSurface,
                        unfocusedContainerColor = CyberDarkSurface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("wishlist_note_input")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${noteInput.length}/120 characters",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDisabled,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(noteInput) },
                modifier = Modifier.testTag("save_wishlist_note_btn")
            ) {
                Text("SAVE NOTE", color = CyberSynthPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextDisabled)
            }
        }
    )
}

@Composable
fun WishlistMonitorControlCard(
    isScanning: Boolean,
    lastScanMessage: String?,
    onScanNow: () -> Unit,
    onSimulateTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberDarkSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CyberNeonLime.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = null,
                        tint = CyberNeonLime,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PRICE RADAR AUTO-MONITOR",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = CyberNeonLime
                    )
                }

                CyberBadge(
                    text = "WORKER ACTIVE (15M)",
                    color = CyberNeonLime,
                    backgroundColor = CyberNeonLime.copy(alpha = 0.12f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Background service scans Room database for price drops & threshold alerts, sending instant Push Notifications.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextMediumEmphasis
            )

            if (lastScanMessage != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = CyberVoidBlack.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, CyberBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "STATUS: $lastScanMessage",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = CyberNeonCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Scan Now Button
                Surface(
                    onClick = onScanNow,
                    enabled = !isScanning,
                    shape = RoundedCornerShape(6.dp),
                    color = CyberNeonCyan.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, CyberNeonCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("wishlist_scan_now_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = CyberNeonCyan,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SCANNING...",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberNeonCyan
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = CyberNeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SCAN PRICES NOW",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberNeonCyan
                            )
                        }
                    }
                }

                // Simulate Price Drop Test Button
                Surface(
                    onClick = onSimulateTest,
                    shape = RoundedCornerShape(6.dp),
                    color = CyberSynthPink.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, CyberSynthPink),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("wishlist_test_notification_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = CyberSynthPink,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TEST PUSH ALERT",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberSynthPink
                        )
                    }
                }
            }
        }
    }
}
