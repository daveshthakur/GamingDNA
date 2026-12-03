package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.FavoriteGameEntity
import com.example.data.model.Currencies
import com.example.data.model.Currency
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
import com.example.ui.theme.SteamTextMuted
import com.example.ui.theme.SteamTextWhite

/**
 * Horizontal quick access shelf displaying saved Favorite Games from Room database.
 * Allows instant 1-tap navigation, store launching, and price drop inspection.
 */
@Composable
fun QuickAccessFavoritesShelf(
    favorites: List<FavoriteGameEntity>,
    currency: Currency,
    onSelectGame: (FavoriteGameEntity) -> Unit,
    onLaunchSteam: (FavoriteGameEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quick_access_favorites_shelf")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SteamSaleAmber.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, SteamSaleAmber)
                ) {
                    Box(modifier = Modifier.padding(4.dp)) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SteamSaleAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "QUICK ACCESS FAVORITES (${favorites.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        ),
                        color = SteamTextWhite
                    )
                    Text(
                        text = "Room-Persisted Quick Shelf & Live Price Tracking",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = SteamSaleAmber
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(4.dp),
                color = SteamSurfaceLight,
                border = BorderStroke(1.dp, SteamBorder)
            ) {
                Text(
                    text = "PINNED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = SteamBlueLight,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(favorites, key = { it.id }) { item ->
                QuickFavoriteCard(
                    item = item,
                    currency = currency,
                    onClick = { onSelectGame(item) },
                    onLaunchSteam = { onLaunchSteam(item) }
                )
            }
        }
    }
}

@Composable
fun QuickFavoriteCard(
    item: FavoriteGameEntity,
    currency: Currency,
    onClick: () -> Unit,
    onLaunchSteam: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SteamSurface),
        border = BorderStroke(
            1.2.dp,
            if (item.isAllTimeLow) SteamGreenHighlight.copy(alpha = 0.7f) else SteamSaleAmber.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .width(220.dp)
            .clickable(onClick = onClick)
            .testTag("quick_favorite_card_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.bannerUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SteamSurface.copy(alpha = 0.95f)
                                )
                            )
                        )
                )

                // Top Discount / ATL Badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.discountPercent > 0) {
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = SteamGreenDiscount,
                            border = BorderStroke(1.dp, SteamGreenHighlight)
                        ) {
                            Text(
                                text = "-${item.discountPercent}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp
                                ),
                                color = SteamGreenHighlight,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(1.dp))
                    }

                    Surface(
                        shape = CircleShape,
                        color = SteamHeaderBg.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, SteamSaleAmber),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = SteamSaleAmber,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SteamTextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Currencies.format(item.currentPrice, currency),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                        color = if (item.discountPercent > 0) SteamGreenHighlight else SteamTextWhite
                    )

                    Surface(
                        onClick = onLaunchSteam,
                        shape = RoundedCornerShape(4.dp),
                        color = SteamBlue.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, SteamBlueLight),
                        modifier = Modifier.testTag("launch_favorite_steam_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = SteamBlueLight,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "LAUNCH",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = SteamBlueLight
                            )
                        }
                    }
                }
            }
        }
    }
}
