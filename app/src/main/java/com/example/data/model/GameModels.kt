package com.example.data.model

enum class SaleDecision(val label: String, val badgeColorHex: Long) {
    BUY_NOW("BUY NOW // ALL-TIME LOW", 0xFF00FF87),
    WAIT_FOR_SALE("WAIT FOR SALE // UPCOMING DROP", 0xFFFFB300),
    HISTORICAL_STABLE("FAIR PRICE // SLOW CYCLING", 0xFF00F0FF)
}

data class SalePrediction(
    val decision: SaleDecision,
    val confidence: Int, // e.g. 92%
    val expectedLowestPrice: Double,
    val estimatedNextSale: String, // e.g. "Steam Summer Sale (Late June)"
    val potentialSavings: Double,
    val historicalBestMonth: String, // e.g. "December ($14.99)"
    val analysisDetail: String
)

data class GameItem(
    val id: String,
    val title: String,
    val tagline: String,
    val bannerUrl: String,
    val steamAppId: String? = null,
    val steamUrl: String,
    val psStoreUrl: String,
    val originalPrice: Double,
    val currentPrice: Double,
    val discountPercent: Int,
    val isAllTimeLow: Boolean,
    val metacriticScore: Int,
    val platforms: List<String>,
    val genres: List<String>,
    val dnaMatchPercent: Int = 95,
    val whyRecommended: String = "",
    val prediction: SalePrediction,
    val monthlyPrices: List<Double>, // 12-month array Jan - Dec
    val publisher: String = "",
    val isTrackedInWatchlist: Boolean = false,
    val targetAlertPrice: Double? = null
)

data class GamingDnaProfile(
    val gamerTag: String = "CyberGhost_77",
    val archetype: String = "Neural Reflex Void-Strider",
    val description: String = "Thrives in fast-paced high-difficulty environments with deep tactical builds and atmospheric lore.",
    val primaryPlatform: String = "PC & PlayStation",
    val stats: Map<String, Float> = mapOf(
        "Reflexes" to 0.92f,
        "Strategy" to 0.85f,
        "Narrative" to 0.78f,
        "Grinding" to 0.65f,
        "Creativity" to 0.70f,
        "Competition" to 0.88f
    ),
    val favoriteGenres: List<String> = listOf("Souls-like", "Cyberpunk RPG", "Tactical Action", "Roguelike"),
    val playstyle: String = "High Challenge & Narrative Immersion",
    val budgetPreference: String = "Target 50%+ Historical Sale Drops",
    val hoursPerWeek: Int = 18,
    val hasCompletedOnboarding: Boolean = false
)

data class StoreDeal(
    val id: String,
    val title: String,
    val store: String, // "Steam", "PlayStation Store", "Cross-Platform"
    val saleName: String,
    val discountUpTo: Int,
    val endsIn: String,
    val directUrl: String,
    val bannerUrl: String,
    val description: String
)

data class WebSourceCitation(
    val title: String,
    val url: String
)

data class AiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isFromUser: Boolean,
    val text: String,
    val recommendedGame: GameItem? = null,
    val searchQueries: List<String> = emptyList(),
    val sources: List<WebSourceCitation> = emptyList(),
    val isAudioTranscribed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
