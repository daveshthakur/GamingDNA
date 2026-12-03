package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Badge rarity tiers with specific gamer accent colors.
 */
enum class BadgeTier(val displayName: String, val colorHex: Long, val borderGlowHex: Long) {
    BRONZE("Bronze", 0xFFCD7F32, 0xFF8C531B),
    SILVER("Silver", 0xFFC0C0C0, 0xFFE0E0E0),
    GOLD("Gold", 0xFFFFD700, 0xFFFFA000),
    DIAMOND("Diamond", 0xFF00E5FF, 0xFF00FF87)
}

/**
 * Functional category for gamer badges.
 */
enum class BadgeCategory(val title: String) {
    DATA_HUNTING("Data & Analytics"),
    SALE_SNIPING("Deals & Sniping"),
    WISHLIST("Wishlist Radar"),
    DNA_PROFILE("Gamer Intelligence")
}

/**
 * Represents an individual achievement badge in the Gamer Profile.
 */
data class GamerBadge(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val iconEmoji: String,
    val tier: BadgeTier,
    val category: BadgeCategory,
    val xpReward: Int,
    val isUnlocked: Boolean = false,
    val currentProgress: Int = 0,
    val targetProgress: Int = 1,
    val progressLabel: String = "",
    val unlockedTimestamp: Long? = null
) {
    val progressFraction: Float
        get() = if (targetProgress <= 0) 1f else (currentProgress.toFloat() / targetProgress).coerceIn(0f, 1f)

    val formattedUnlockedDate: String?
        get() = unlockedTimestamp?.let {
            SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(it))
        }
}

/**
 * Interaction counters used to calculate badge unlock conditions and gamer XP.
 */
data class GamerStats(
    val priceTrendsViewed: Int = 0,
    val wishlistCount: Int = 0,
    val atlDealsSniped: Int = 0,
    val priceAlertsSet: Int = 0,
    val dnaScansRun: Int = 0,
    val storeDealsInspected: Int = 0,
    val deckGamesExplored: Int = 0,
    val totalXp: Int = 0
)

/**
 * Calculated level, rank, and XP progress for display.
 */
data class GamerLevelInfo(
    val level: Int,
    val title: String,
    val totalXp: Int,
    val xpInCurrentLevel: Int,
    val xpRequiredForNextLevel: Int,
    val progressFraction: Float
)

/**
 * Event published when XP is earned, a badge is unlocked, or a level up occurs.
 */
sealed interface GamerReputationEvent {
    data class XpGained(val amount: Int, val reason: String) : GamerReputationEvent
    data class BadgeUnlocked(val badge: GamerBadge) : GamerReputationEvent
    data class LevelUp(val newLevel: Int, val title: String) : GamerReputationEvent
}

object GamerLevelSystem {

    private const val XP_PER_LEVEL = 1000

    /**
     * Calculates the Gamer's Level, Title, and XP progress bar based on total XP.
     */
    fun calculateLevel(totalXp: Int, baseMinLevel: Int = 1): GamerLevelInfo {
        // Enforce minimum base level (e.g. seeded accounts like Valkyrie at level 42)
        val computedLevel = 1 + (totalXp / XP_PER_LEVEL)
        val effectiveLevel = maxOf(baseMinLevel, computedLevel)

        val xpInCurrentLevel = totalXp % XP_PER_LEVEL
        val progressFraction = (xpInCurrentLevel.toFloat() / XP_PER_LEVEL).coerceIn(0f, 1f)

        val title = when {
            effectiveLevel >= 50 -> "Cyber Vaultmaster"
            effectiveLevel >= 40 -> "Elite Data Hunter"
            effectiveLevel >= 30 -> "Master Sale Sniper"
            effectiveLevel >= 20 -> "Tactical Deal Infiltrator"
            effectiveLevel >= 10 -> "Wishlist Tactician"
            effectiveLevel >= 5 -> "Data Scout"
            else -> "Novice Gamer"
        }

        return GamerLevelInfo(
            level = effectiveLevel,
            title = title,
            totalXp = totalXp,
            xpInCurrentLevel = xpInCurrentLevel,
            xpRequiredForNextLevel = XP_PER_LEVEL,
            progressFraction = progressFraction
        )
    }

    /**
     * Evaluates all gamer badges against the current interaction stats and unlocks badges.
     */
    fun evaluateBadges(
        stats: GamerStats,
        previouslyUnlockedMap: Map<String, Long> = emptyMap()
    ): List<GamerBadge> {
        val now = System.currentTimeMillis()

        return listOf(
            // 1. Data Hunter (Chart analysis & historical data inspection)
            createBadge(
                id = "data_hunter",
                name = "Data Hunter",
                subtitle = "Historical Price Chart Analyst",
                description = "Inspect historical price trends, seasonal discount cycles, and cubic curves.",
                iconEmoji = "📊",
                tier = BadgeTier.DIAMOND,
                category = BadgeCategory.DATA_HUNTING,
                xpReward = 250,
                currentProgress = stats.priceTrendsViewed,
                targetProgress = 3,
                progressLabel = "Price Charts Analyzed",
                unlockedAt = previouslyUnlockedMap["data_hunter"],
                currentCondition = stats.priceTrendsViewed >= 3,
                timestamp = now
            ),

            // 2. Sale Sniper (Tracking games at All-Time Low)
            createBadge(
                id = "sale_sniper",
                name = "Sale Sniper",
                subtitle = "All-Time Low Hunter",
                description = "Track and target games at their verified All-Time Low (ATL) prices.",
                iconEmoji = "🎯",
                tier = BadgeTier.GOLD,
                category = BadgeCategory.SALE_SNIPING,
                xpReward = 300,
                currentProgress = stats.atlDealsSniped,
                targetProgress = 2,
                progressLabel = "ATL Deals Sniped",
                unlockedAt = previouslyUnlockedMap["sale_sniper"],
                currentCondition = stats.atlDealsSniped >= 2,
                timestamp = now
            ),

            // 3. Wishlist Tactician (Curating games on Wishlist Radar)
            createBadge(
                id = "wishlist_tactician",
                name = "Wishlist Tactician",
                subtitle = "Curated Radar Sentinel",
                description = "Add games to your tactical wishlist radar to monitor future discounts.",
                iconEmoji = "⭐",
                tier = BadgeTier.SILVER,
                category = BadgeCategory.WISHLIST,
                xpReward = 200,
                currentProgress = stats.wishlistCount,
                targetProgress = 3,
                progressLabel = "Games Wishlisted",
                unlockedAt = previouslyUnlockedMap["wishlist_tactician"],
                currentCondition = stats.wishlistCount >= 3,
                timestamp = now
            ),

            // 4. Price Sentinel (Configuring target price alerts for background notifications)
            createBadge(
                id = "price_sentinel",
                name = "Price Sentinel",
                subtitle = "Custom Discount Watcher",
                description = "Configure custom target alert prices to trigger instant price drop notifications.",
                iconEmoji = "🔔",
                tier = BadgeTier.BRONZE,
                category = BadgeCategory.WISHLIST,
                xpReward = 150,
                currentProgress = stats.priceAlertsSet,
                targetProgress = 2,
                progressLabel = "Price Alerts Configured",
                unlockedAt = previouslyUnlockedMap["price_sentinel"],
                currentCondition = stats.priceAlertsSet >= 2,
                timestamp = now
            ),

            // 5. DNA Pioneer (Running gamer psychological profile scans)
            createBadge(
                id = "dna_pioneer",
                name = "DNA Pioneer",
                subtitle = "Neural Profile Calibrator",
                description = "Calibrate and analyze your 6-axis Gamer Intelligence & Preference Radar.",
                iconEmoji = "🧬",
                tier = BadgeTier.DIAMOND,
                category = BadgeCategory.DNA_PROFILE,
                xpReward = 200,
                currentProgress = stats.dnaScansRun,
                targetProgress = 1,
                progressLabel = "DNA Scans Completed",
                unlockedAt = previouslyUnlockedMap["dna_pioneer"],
                currentCondition = stats.dnaScansRun >= 1,
                timestamp = now
            ),

            // 6. Deck Specialist (Inspecting Steam Deck verified catalog)
            createBadge(
                id = "deck_specialist",
                name = "Deck Specialist",
                subtitle = "Handheld Performance Scout",
                description = "Explore and track Steam Deck Verified titles in the catalog.",
                iconEmoji = "🎮",
                tier = BadgeTier.SILVER,
                category = BadgeCategory.DATA_HUNTING,
                xpReward = 150,
                currentProgress = stats.deckGamesExplored,
                targetProgress = 2,
                progressLabel = "Deck Verified Titles Explored",
                unlockedAt = previouslyUnlockedMap["deck_specialist"],
                currentCondition = stats.deckGamesExplored >= 2,
                timestamp = now
            ),

            // 7. Deal Infiltrator (Discovering active store specials)
            createBadge(
                id = "deal_infiltrator",
                name = "Deal Infiltrator",
                subtitle = "Flash Sale Scout",
                description = "Inspect live store specials and flash offers with >50% discount.",
                iconEmoji = "⚡",
                tier = BadgeTier.BRONZE,
                category = BadgeCategory.SALE_SNIPING,
                xpReward = 150,
                currentProgress = stats.storeDealsInspected,
                targetProgress = 3,
                progressLabel = "Store Deals Inspected",
                unlockedAt = previouslyUnlockedMap["deal_infiltrator"],
                currentCondition = stats.storeDealsInspected >= 3,
                timestamp = now
            ),

            // 8. Cyber Vaultmaster (Grandmaster Gamer)
            createBadge(
                id = "cyber_vaultmaster",
                name = "Cyber Vaultmaster",
                subtitle = "Grandmaster Collector",
                description = "Unlock at least 4 badges and demonstrate elite Steam store mastery.",
                iconEmoji = "👑",
                tier = BadgeTier.GOLD,
                category = BadgeCategory.DNA_PROFILE,
                xpReward = 500,
                currentProgress = previouslyUnlockedMap.size,
                targetProgress = 4,
                progressLabel = "Badges Unlocked",
                unlockedAt = previouslyUnlockedMap["cyber_vaultmaster"],
                currentCondition = previouslyUnlockedMap.size >= 4,
                timestamp = now
            )
        )
    }

    private fun createBadge(
        id: String,
        name: String,
        subtitle: String,
        description: String,
        iconEmoji: String,
        tier: BadgeTier,
        category: BadgeCategory,
        xpReward: Int,
        currentProgress: Int,
        targetProgress: Int,
        progressLabel: String,
        unlockedAt: Long?,
        currentCondition: Boolean,
        timestamp: Long
    ): GamerBadge {
        val isUnlocked = unlockedAt != null || currentCondition
        val finalUnlockedTimestamp = unlockedAt ?: if (currentCondition) timestamp else null
        return GamerBadge(
            id = id,
            name = name,
            subtitle = subtitle,
            description = description,
            iconEmoji = iconEmoji,
            tier = tier,
            category = category,
            xpReward = xpReward,
            isUnlocked = isUnlocked,
            currentProgress = if (isUnlocked) targetProgress else currentProgress.coerceAtMost(targetProgress),
            targetProgress = targetProgress,
            progressLabel = progressLabel,
            unlockedTimestamp = finalUnlockedTimestamp
        )
    }

    fun statsToJson(stats: GamerStats): String {
        val obj = org.json.JSONObject()
        obj.put("priceTrendsViewed", stats.priceTrendsViewed)
        obj.put("wishlistCount", stats.wishlistCount)
        obj.put("atlDealsSniped", stats.atlDealsSniped)
        obj.put("priceAlertsSet", stats.priceAlertsSet)
        obj.put("dnaScansRun", stats.dnaScansRun)
        obj.put("storeDealsInspected", stats.storeDealsInspected)
        obj.put("deckGamesExplored", stats.deckGamesExplored)
        obj.put("totalXp", stats.totalXp)
        return obj.toString()
    }

    fun jsonToStats(json: String, fallbackXp: Int = 0): GamerStats {
        if (json.isBlank() || json == "{}") return GamerStats(totalXp = fallbackXp)
        return try {
            val obj = org.json.JSONObject(json)
            GamerStats(
                priceTrendsViewed = obj.optInt("priceTrendsViewed", 0),
                wishlistCount = obj.optInt("wishlistCount", 0),
                atlDealsSniped = obj.optInt("atlDealsSniped", 0),
                priceAlertsSet = obj.optInt("priceAlertsSet", 0),
                dnaScansRun = obj.optInt("dnaScansRun", 0),
                storeDealsInspected = obj.optInt("storeDealsInspected", 0),
                deckGamesExplored = obj.optInt("deckGamesExplored", 0),
                totalXp = obj.optInt("totalXp", fallbackXp)
            )
        } catch (_: Exception) {
            GamerStats(totalXp = fallbackXp)
        }
    }

    fun badgesToJson(map: Map<String, Long>): String {
        val obj = org.json.JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun jsonToBadges(json: String): Map<String, Long> {
        if (json.isBlank() || json == "{}") return emptyMap()
        return try {
            val obj = org.json.JSONObject(json)
            val result = mutableMapOf<String, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optLong(key, System.currentTimeMillis())
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }
}

