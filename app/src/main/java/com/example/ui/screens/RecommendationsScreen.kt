package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GameItem
import com.example.data.model.SaleDecision
import com.example.ui.components.CurrencySelectorChip
import com.example.ui.components.CurrencySelectorDialog
import com.example.ui.components.GamingDnaBrandMark
import com.example.ui.components.QuickAccessFavoritesShelf
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SteamBlue
import com.example.ui.theme.SteamBlueLight
import com.example.ui.theme.SteamBorder
import com.example.ui.theme.SteamDarkBg
import com.example.ui.theme.SteamGreenDiscount
import com.example.ui.theme.SteamGreenHighlight
import com.example.ui.theme.SteamHeaderBg
import com.example.ui.theme.SteamSaleAmber
import com.example.ui.theme.SteamSurface
import com.example.ui.theme.SteamSurfaceLight
import com.example.ui.theme.SteamTextDim
import com.example.ui.theme.SteamTextMuted
import com.example.ui.theme.SteamTextWhite
import com.example.ui.viewmodel.GamingDnaViewModel

@Composable
fun RecommendationsScreen(
    viewModel: GamingDnaViewModel,
    onOpenGameDetail: (GameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val games by viewModel.recommendedGames.collectAsState()
    val wishlistIds by viewModel.wishlistGameIds.collectAsState()
    val favoriteIds by viewModel.favoriteGameIds.collectAsState()
    val quickFavorites by viewModel.quickAccessFavorites.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val currency by viewModel.selectedCurrency.collectAsState()
    var showCurrencyDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    if (showCurrencyDialog) {
        CurrencySelectorDialog(
            selectedCurrency = currency,
            onSelectCurrency = { viewModel.setCurrency(it) },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("recommendations_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Steam Brand Header
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GamingDnaBrandMark(
                        size = 42.dp,
                        cornerRadius = 10.dp,
                        contentDescription = "GamingDNA Store Logo",
                        testTagName = "store_brand_logo"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STEAM STORE & RADAR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = SteamTextWhite
                        )
                        Text(
                            text = "Curated for ${profile.gamerTag} • Deck Verified Deals",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteamBlueLight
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

        // Quick Access Favorites Shelf (Room Database)
        if (quickFavorites.isNotEmpty()) {
            item {
                QuickAccessFavoritesShelf(
                    favorites = quickFavorites,
                    currency = currency,
                    onSelectGame = { fav ->
                        val matchedGame = games.find { it.id == fav.id }
                        if (matchedGame != null) {
                            viewModel.onPriceTrendAnalyzed(matchedGame.id)
                            onOpenGameDetail(matchedGame)
                        } else {
                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, fav.steamUrl)
                        }
                    },
                    onLaunchSteam = { fav ->
                        com.example.util.SecuritySanitizer.openSecureExternalUrl(context, fav.steamUrl)
                    }
                )
            }
        }

        // Steam Special Deals Flash Bar
        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SteamSurfaceLight,
                border = BorderStroke(1.dp, SteamSaleAmber.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Hot Deals",
                            tint = SteamSaleAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SPECIAL OFFERS RADAR",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = SteamTextWhite
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = SteamGreenDiscount,
                        border = BorderStroke(1.dp, SteamGreenHighlight)
                    ) {
                        Text(
                            text = "${games.count { it.discountPercent > 0 }} DEALS UP TO -75%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                            color = SteamGreenHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Steam Game Cards
        items(games, key = { it.id }) { game ->
            val isTracked = wishlistIds.contains(game.id)
            val isFavorite = favoriteIds.contains(game.id)
            SteamGameCard(
                game = game,
                isTracked = isTracked,
                isFavorite = isFavorite,
                currency = currency,
                onToggleWatchlist = { viewModel.toggleWatchlist(game) },
                onToggleFavorite = { viewModel.toggleFavorite(game) },
                onInspectPriceTrend = {
                    viewModel.onPriceTrendAnalyzed(game.id)
                    onOpenGameDetail(game)
                },
                onLaunchSteam = {
                    com.example.util.SecuritySanitizer.openSecureExternalUrl(context, game.steamUrl)
                },
                onLaunchPlayStation = {
                    com.example.util.SecuritySanitizer.openSecureExternalUrl(context, game.psStoreUrl)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SteamGameCard(
    game: GameItem,
    isTracked: Boolean,
    isFavorite: Boolean = false,
    onToggleWatchlist: () -> Unit,
    onToggleFavorite: () -> Unit = {},
    onInspectPriceTrend: () -> Unit,
    onLaunchSteam: () -> Unit,
    onLaunchPlayStation: () -> Unit,
    modifier: Modifier = Modifier,
    currency: Currency = Currencies.USD
) {
    val cardBorder = when {
        game.prediction.decision == SaleDecision.BUY_NOW -> BorderStroke(1.5.dp, SteamGreenHighlight.copy(alpha = 0.65f))
        game.dnaMatchPercent >= 90 -> BorderStroke(1.2.dp, SteamBlueLight.copy(alpha = 0.5f))
        else -> BorderStroke(1.dp, SteamBorder)
    }

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SteamSurface),
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}")
    ) {
        Column {
            // Hero Game Banner with Vignette
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = coil.request.ImageRequest.Builder(LocalContext.current)
                        .data(game.bannerUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Smooth Steam dark vignette
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.3f),
                                    Color.Transparent,
                                    SteamSurface.copy(alpha = 0.95f)
                                ),
                                startY = 0f
                            )
                        )
                )

                // Top Floating Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Discount Badge
                        if (game.discountPercent > 0) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SteamGreenDiscount,
                                border = BorderStroke(1.dp, SteamGreenHighlight)
                            ) {
                                Text(
                                    text = "-${game.discountPercent}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 11.sp),
                                    color = SteamGreenHighlight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Steam Deck Verified Pill
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = SteamHeaderBg.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, SteamBlueLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SteamBlueLight,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "DECK VERIFIED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                    color = SteamBlueLight
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Quick Access Favorite Toggle (Room DB)
                        Surface(
                            onClick = onToggleFavorite,
                            shape = CircleShape,
                            color = SteamHeaderBg.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (isFavorite) SteamSaleAmber else SteamBorder),
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("favorite_toggle_${game.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = if (isFavorite) "Remove from quick access favorites" else "Add to quick access favorites",
                                    tint = if (isFavorite) SteamSaleAmber else SteamTextWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Wishlist Bookmark Toggle
                        Surface(
                            onClick = onToggleWatchlist,
                            shape = CircleShape,
                            color = SteamHeaderBg.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (isTracked) SteamGreenHighlight else SteamBorder),
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("wishlist_toggle_${game.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isTracked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (isTracked) "Remove from wishlist" else "Add to wishlist",
                                    tint = if (isTracked) SteamGreenHighlight else SteamTextWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Banner Metadata (Metacritic + Match)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFF66CC33).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFF66CC33))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFF66CC33),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${game.metacriticScore} METASCORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                color = Color(0xFF66CC33)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = SteamBlue.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, SteamBlueLight)
                    ) {
                        Text(
                            text = "${game.dnaMatchPercent}% DNA MATCH",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            color = SteamBlueLight,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Game Details Body
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    color = SteamTextWhite
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Overall Reviews: Very Positive (92% of 148,200)",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SteamBlueLight
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = game.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SteamTextMuted,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Price Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = Currencies.format(game.currentPrice, currency),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black
                            ),
                            color = if (game.discountPercent > 0) SteamGreenHighlight else SteamTextWhite
                        )

                        if (game.discountPercent > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Currencies.format(game.originalPrice, currency),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = SteamTextDim
                            )
                        }
                    }

                    val isBuyNow = game.prediction.decision == SaleDecision.BUY_NOW
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isBuyNow) SteamGreenDiscount else SteamSurfaceLight,
                        border = BorderStroke(1.dp, if (isBuyNow) SteamGreenHighlight else SteamSaleAmber)
                    ) {
                        Text(
                            text = if (isBuyNow) "ALL-TIME LOW" else "UPCOMING SALE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                            color = if (isBuyNow) SteamGreenHighlight else SteamSaleAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Recommendation insight
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SteamSurfaceLight,
                    border = BorderStroke(1.dp, SteamBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${game.whyRecommended}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = SteamTextMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Direct Working Steam & PlayStation Purchase Launcher Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onLaunchSteam,
                        shape = RoundedCornerShape(6.dp),
                        color = SteamHeaderBg,
                        border = BorderStroke(1.dp, SteamBlueLight),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("launch_steam_${game.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = SteamBlueLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STEAM STORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SteamBlueLight
                            )
                        }
                    }

                    Surface(
                        onClick = onLaunchPlayStation,
                        shape = RoundedCornerShape(6.dp),
                        color = PlayStationBlue,
                        border = BorderStroke(1.dp, Color(0xFF0070D1)),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("launch_ps_${game.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PS STORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Price Intel & Seasonality Inspector Button
                Surface(
                    onClick = onInspectPriceTrend,
                    shape = RoundedCornerShape(6.dp),
                    color = SteamBlue.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, SteamBlueLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("inspect_price_${game.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.QueryStats,
                            contentDescription = null,
                            tint = SteamBlueLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PRICE TREND & SEASONAL CYCLE →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SteamBlueLight
                            )
                        )
                    }
                }
            }
        }
    }
}
