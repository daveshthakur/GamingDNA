package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ScanlineOverlay
import com.example.ui.screens.AiConciergeScreen
import com.example.ui.screens.DnaAnalyzerScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PriceTrackerScreen
import com.example.ui.screens.RecommendationsScreen
import com.example.ui.screens.SaleIntelligenceDetailSheet
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberSynthPink
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.GamingDnaTheme
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.viewmodel.GamingDnaViewModel
import com.example.util.configureAppCheck
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check setup with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // Initialize Wishlist Push Notification Channel
        com.example.notification.WishlistNotificationHelper.createNotificationChannel(this)

        // Schedule periodic background price drop monitoring via WorkManager
        com.example.service.WishlistPriceMonitorWorker.schedulePeriodic(this)

        enableEdgeToEdge()

        setContent {
            GamingDnaTheme {
                GamingDnaApp()
            }
        }
    }
}

data class NavItem(
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamingDnaApp(
    viewModel: GamingDnaViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? androidx.activity.ComponentActivity
    val initialTab = remember {
        val navTo = activity?.intent?.getStringExtra("EXTRA_NAVIGATE_TO")
        if (navTo == "wishlist") 2 else 0
    }

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val currency by viewModel.selectedCurrency.collectAsState()
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    val selectedGame by viewModel.selectedGameForDetail.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val favoriteGameIds by viewModel.favoriteGameIds.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // Official Gamer Authentication & Verification Flow
    if (!isLoggedIn) {
        com.example.ui.screens.SteamAuthScreen(
            viewModel = viewModel,
            onAuthSuccess = {
                selectedTab = 0
            }
        )
        return
    }

    val navItems = listOf(
        NavItem("DNA LAB", Icons.Default.Fingerprint, "nav_dna_lab"),
        NavItem("STORE", Icons.Default.SportsEsports, "nav_matches"),
        NavItem("WISHLIST", Icons.Default.Bookmark, "nav_wishlist"),
        NavItem("PRICE RADAR", Icons.Default.TrendingDown, "nav_price_tracker"),
        NavItem("CONCIERGE", Icons.Default.Psychology, "nav_ai_concierge")
    )

    // Handle Back Press when in detail modal or sub-screens
    BackHandler(enabled = selectedGame != null || selectedTab != 0) {
        if (selectedGame != null) {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                viewModel.selectGameForDetail(null)
            }
        } else if (selectedTab != 0) {
            selectedTab = 0
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            NavigationBar(
                containerColor = com.example.ui.theme.SteamHeaderBg,
                contentColor = com.example.ui.theme.SteamBlueLight,
                modifier = Modifier.testTag("main_bottom_nav")
            ) {
                navItems.forEachIndexed { index, item ->
                    val isSelected = selectedTab == index
                    val isWishlist = index == 2
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = index },
                        icon = {
                            if (isWishlist && wishlistItems.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = com.example.ui.theme.SteamGreenDiscount,
                                            contentColor = com.example.ui.theme.SteamGreenHighlight
                                        ) {
                                            Text(
                                                text = "${wishlistItems.size}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.testTag("${item.testTag}_icon")
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    modifier = Modifier.testTag("${item.testTag}_icon")
                                )
                            }
                        },
                        label = {
                            Text(
                                text = item.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = com.example.ui.theme.SteamBlueLight,
                            selectedTextColor = com.example.ui.theme.SteamBlueLight,
                            indicatorColor = com.example.ui.theme.SteamSurfaceLight,
                            unselectedIconColor = com.example.ui.theme.SteamTextMuted,
                            unselectedTextColor = com.example.ui.theme.SteamTextMuted
                        ),
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(com.example.ui.theme.SteamDarkBg)
                .padding(innerPadding)
        ) {
            // Screen content transition
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition"
            ) { targetIndex ->
                when (targetIndex) {
                    0 -> DnaAnalyzerScreen(
                        viewModel = viewModel,
                        onNavigateToRecommendations = { selectedTab = 1 }
                    )
                    1 -> RecommendationsScreen(
                        viewModel = viewModel,
                        onOpenGameDetail = { game ->
                            viewModel.selectGameForDetail(game)
                        }
                    )
                    2 -> WishlistScreen(
                        viewModel = viewModel,
                        onOpenGameDetail = { game ->
                            viewModel.selectGameForDetail(game)
                        },
                        onNavigateToMatches = { selectedTab = 1 }
                    )
                    3 -> PriceTrackerScreen(
                        viewModel = viewModel,
                        onOpenGameDetail = { game ->
                            viewModel.selectGameForDetail(game)
                        }
                    )
                    4 -> AiConciergeScreen(
                        viewModel = viewModel
                    )
                }
            }

            // Price Intelligence & Seasonality Detail Sheet Modal
            selectedGame?.let { game ->
                val isTracked = wishlistItems.any { it.id == game.id }
                val isFavorite = favoriteGameIds.contains(game.id)
                SaleIntelligenceDetailSheet(
                    game = game,
                    isTracked = isTracked,
                    isFavorite = isFavorite,
                    currency = currency,
                    onToggleWatchlist = { viewModel.toggleWishlist(game) },
                    onToggleFavorite = { viewModel.toggleFavorite(game) },
                    onDismiss = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            viewModel.selectGameForDetail(null)
                        }
                    },
                    sheetState = sheetState
                )
            }
        }
    }
}
