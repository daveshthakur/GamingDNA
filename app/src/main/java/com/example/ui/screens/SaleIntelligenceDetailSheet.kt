package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TrendingDown
import com.example.util.SocialShareHelper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GameItem
import com.example.data.model.SaleDecision
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.GlitchText
import com.example.ui.components.PriceTrendChart
import com.example.ui.components.PriceTrendGraph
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleIntelligenceDetailSheet(
    game: GameItem,
    isTracked: Boolean,
    isFavorite: Boolean = false,
    onToggleWatchlist: () -> Unit,
    onToggleFavorite: () -> Unit = {},
    onDismiss: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier,
    currency: Currency = Currencies.USD
) {
    val context = LocalContext.current
    val isBuyNow = game.prediction.decision == SaleDecision.BUY_NOW

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = com.example.ui.theme.SteamDarkBg,
        dragHandle = null,
        modifier = modifier.testTag("sale_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            // Header Image & Close Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                AsyncImage(
                    model = game.bannerUrl,
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    CyberVoidBlack.copy(alpha = 0.5f),
                                    CyberVoidBlack.copy(alpha = 0.95f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberBadge(
                        text = "HISTORICAL PRICE PREDICTOR",
                        color = CyberNeonCyan
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = onToggleFavorite,
                            shape = RoundedCornerShape(8.dp),
                            color = if (isFavorite) com.example.ui.theme.SteamSaleAmber.copy(alpha = 0.2f) else CyberDarkSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, if (isFavorite) com.example.ui.theme.SteamSaleAmber else CyberBorderSubtle),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("sheet_favorite_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) com.example.ui.theme.SteamSaleAmber else TextMediumEmphasis,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isFavorite) "FAVORITE" else "+ FAVORITE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isFavorite) com.example.ui.theme.SteamSaleAmber else TextMediumEmphasis
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleWatchlist,
                            shape = RoundedCornerShape(8.dp),
                            color = if (isTracked) CyberSynthPink.copy(alpha = 0.2f) else CyberDarkSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, if (isTracked) CyberSynthPink else CyberBorderSubtle),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("sheet_wishlist_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isTracked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = if (isTracked) CyberSynthPink else TextMediumEmphasis,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isTracked) "WISHLISTED" else "+ WISHLIST",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isTracked) CyberSynthPink else TextMediumEmphasis
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                SocialShareHelper.shareGameItem(context, game, currency)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = CyberDarkSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("game_detail_share_btn")
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Game Deal",
                                    tint = CyberNeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .background(CyberDarkSurface.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextHighEmphasis,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Title Overlay at Bottom of Banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    GlitchText(
                        text = game.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = "Publisher: ${game.publisher}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMediumEmphasis
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Decision Banner
                Surface(
                    color = if (isBuyNow) CyberNeonLime.copy(alpha = 0.15f) else CyberWarningAmber.copy(alpha = 0.15f),
                    shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isBuyNow) CyberNeonLime else CyberWarningAmber
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isBuyNow) Icons.Default.ShoppingCart else Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (isBuyNow) CyberNeonLime else CyberWarningAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBuyNow) "BUY NOW // HISTORIC ALL-TIME LOW" else "WAIT FOR SALE // UPCOMING DROP",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    color = if (isBuyNow) CyberNeonLime else CyberWarningAmber
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "AI Confidence Rating: ${game.prediction.confidence}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMediumEmphasis
                            )
                        }

                        IconButton(onClick = onToggleWatchlist) {
                            Icon(
                                imageVector = if (isTracked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Watchlist",
                                tint = if (isTracked) CyberNeonLime else TextMediumEmphasis,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // 4 Intelligence Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        title = "LOWEST EVER",
                        value = Currencies.format(game.prediction.expectedLowestPrice, currency),
                        highlightColor = CyberNeonLime,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = "BEST TIME OF YEAR",
                        value = game.prediction.historicalBestMonth,
                        highlightColor = CyberNeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        title = "NEXT PROJECTED SALE",
                        value = game.prediction.estimatedNextSale,
                        highlightColor = CyberWarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = "POTENTIAL SAVINGS",
                        value = Currencies.format(game.prediction.potentialSavings, currency),
                        highlightColor = CyberSynthPink,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Interactive D3/Recharts-Style Historical Price Trend Graph
                PriceTrendGraph(
                    game = game,
                    currency = currency,
                    modifier = Modifier.fillMaxWidth()
                )

                // Publisher Rhythm Analysis Card
                Surface(
                    color = CyberDarkSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = CyberNeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "HISTORICAL TREND & PUBLISHER CADENCE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberNeonCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = game.prediction.analysisDetail,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMediumEmphasis,
                            lineHeight = 18.sp
                        )
                    }
                }

                // Direct Working Steam & PlayStation Purchase Launcher Buttons
                Text(
                    text = "PURCHASE DIRECTLY THROUGH OFFICIAL STORES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextDisabled
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Steam Launch
                    Surface(
                        onClick = {
                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, game.steamUrl)
                        },
                        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        color = SteamNavy,
                        border = BorderStroke(1.5.dp, SteamAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = SteamBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STEAM STORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = SteamBlue
                            )
                        }
                    }

                    // PlayStation Launch
                    Surface(
                        onClick = {
                            com.example.util.SecuritySanitizer.openSecureExternalUrl(context, game.psStoreUrl)
                        },
                        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        color = PlayStationBlue,
                        border = BorderStroke(1.5.dp, PlayStationCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = TextHighEmphasis, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PS STORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = TextHighEmphasis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberDarkSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, CyberBorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextDisabled
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                ),
                color = highlightColor,
                maxLines = 1
            )
        }
    }
}
