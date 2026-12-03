package com.example.data.repository

import android.content.Context
import androidx.room.Room
import com.example.data.local.GamingDnaDatabase
import com.example.data.local.WatchlistGameEntity
import com.example.data.local.DnaProfileEntity
import com.example.data.model.GameItem
import com.example.data.model.GamingDnaProfile
import com.example.data.model.SaleDecision
import com.example.data.model.SalePrediction
import com.example.data.model.StoreDeal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(context: Context) {

    private val db = GamingDnaDatabase.getInstance(context)
    private val dao = db.dao()
    val userAccountDao = db.userAccountDao()

    suspend fun findAccount(identifier: String): com.example.data.local.UserAccountEntity? =
        userAccountDao.findAccount(identifier.trim())

    suspend fun registerAccount(account: com.example.data.local.UserAccountEntity) {
        userAccountDao.insertAccount(account)
    }

    suspend fun getAccountByGamerTag(gamerTag: String): com.example.data.local.UserAccountEntity? =
        userAccountDao.getAccountByGamerTag(gamerTag.trim())

    fun getAllAccountsFlow() = userAccountDao.getAllAccountsFlow()

    suspend fun seedDemoAccountsIfEmpty() {
        val existing = userAccountDao.getAllAccounts()
        if (existing.isEmpty()) {
            userAccountDao.insertAccount(
                com.example.data.local.UserAccountEntity(
                    gamerTag = "Valkyrie",
                    mobileNumber = "+15551234567",
                    email = "valkyrie.gamer@steam.com",
                    authProvider = "STEAM_GUARD",
                    displayName = "Valkyrie Prime",
                    avatarUrl = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=200",
                    primaryPlatform = "PC (Steam)",
                    favoriteGenre = "Souls-like / RPG",
                    steamLevel = 42,
                    xp = 41840,
                    unlockedBadgesJson = """{"data_hunter":1704067200000,"sale_sniper":1704153600000,"deck_specialist":1704240000000}""",
                    statsJson = """{"priceTrendsViewed":8,"wishlistCount":5,"atlDealsSniped":4,"priceAlertsSet":3,"dnaScansRun":2,"storeDealsInspected":5,"deckGamesExplored":4,"totalXp":41840}""",
                    isVerified = true
                )
            )
            userAccountDao.insertAccount(
                com.example.data.local.UserAccountEntity(
                    gamerTag = "AlexVance",
                    mobileNumber = "+15559876543",
                    email = "alex.vance@gmail.com",
                    authProvider = "GOOGLE",
                    displayName = "Alex Vance",
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
                    primaryPlatform = "PC (Steam)",
                    favoriteGenre = "Tactical Action",
                    steamLevel = 28,
                    xp = 27450,
                    unlockedBadgesJson = """{"data_hunter":1704067200000,"wishlist_tactician":1704153600000}""",
                    statsJson = """{"priceTrendsViewed":4,"wishlistCount":4,"atlDealsSniped":1,"priceAlertsSet":2,"dnaScansRun":1,"storeDealsInspected":3,"deckGamesExplored":2,"totalXp":27450}""",
                    isVerified = true
                )
            )
        }
    }

    suspend fun updateGamerProgress(
        gamerTag: String,
        xp: Int,
        level: Int,
        badgesJson: String,
        statsJson: String
    ) {
        userAccountDao.updateGamerProgress(gamerTag, xp, level, badgesJson, statsJson)
    }


    fun getWatchlist(): Flow<List<WatchlistGameEntity>> = dao.getAllWatchlist()

    suspend fun toggleWatchlist(game: GameItem, targetPrice: Double? = null) {
        val inWatchlist = dao.isGameInWatchlist(game.id)
        if (inWatchlist) {
            dao.removeFromWatchlist(game.id)
        } else {
            dao.insertWatchlist(
                WatchlistGameEntity(
                    id = game.id,
                    title = game.title,
                    currentPrice = game.currentPrice,
                    originalPrice = game.originalPrice,
                    targetAlertPrice = targetPrice ?: (game.currentPrice * 0.8),
                    steamUrl = game.steamUrl,
                    psStoreUrl = game.psStoreUrl,
                    bannerUrl = game.bannerUrl,
                    isAllTimeLow = game.isAllTimeLow
                )
            )
        }
    }

    suspend fun removeFromWatchlist(gameId: String) {
        dao.removeFromWatchlist(gameId)
    }

    suspend fun isGameInWatchlist(gameId: String): Boolean = dao.isGameInWatchlist(gameId)

    suspend fun clearDatabase() {
        dao.clearWatchlist()
        dao.clearProfile()
    }

    fun getSavedProfile(): Flow<GamingDnaProfile?> {
        return dao.getProfile().map { entity ->
            entity?.let {
                GamingDnaProfile(
                    gamerTag = it.gamerTag,
                    archetype = it.archetype,
                    description = it.description,
                    primaryPlatform = it.primaryPlatform,
                    stats = mapOf(
                        "Reflexes" to it.reflexes,
                        "Strategy" to it.strategy,
                        "Narrative" to it.narrative,
                        "Grinding" to it.grinding,
                        "Creativity" to it.creativity,
                        "Competition" to it.competition
                    ),
                    favoriteGenres = it.favoriteGenresJson.split(",").filter { g -> g.isNotBlank() },
                    playstyle = it.playstyle,
                    budgetPreference = it.budgetPreference,
                    hoursPerWeek = it.hoursPerWeek,
                    hasCompletedOnboarding = it.hasCompletedOnboarding
                )
            }
        }
    }

    suspend fun saveProfile(profile: GamingDnaProfile) {
        dao.saveProfile(
            DnaProfileEntity(
                id = 1,
                gamerTag = profile.gamerTag,
                archetype = profile.archetype,
                description = profile.description,
                primaryPlatform = profile.primaryPlatform,
                reflexes = profile.stats["Reflexes"] ?: 0.5f,
                strategy = profile.stats["Strategy"] ?: 0.5f,
                narrative = profile.stats["Narrative"] ?: 0.5f,
                grinding = profile.stats["Grinding"] ?: 0.5f,
                creativity = profile.stats["Creativity"] ?: 0.5f,
                competition = profile.stats["Competition"] ?: 0.5f,
                favoriteGenresJson = profile.favoriteGenres.joinToString(","),
                playstyle = profile.playstyle,
                budgetPreference = profile.budgetPreference,
                hoursPerWeek = profile.hoursPerWeek,
                hasCompletedOnboarding = profile.hasCompletedOnboarding
            )
        )
    }

    // Default Seed Catalog of Top PC & PlayStation titles with verified direct URLs and historical price cycles
    fun getInitialGames(): List<GameItem> = listOf(
        GameItem(
            id = "elden_ring",
            title = "ELDEN RING",
            tagline = "The Lands Between await. Master punishing combat & legendary lore.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
            steamAppId = "1245620",
            steamUrl = "https://store.steampowered.com/app/1245620/ELDEN_RING/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10000078",
            originalPrice = 59.99,
            currentPrice = 35.99,
            discountPercent = 40,
            isAllTimeLow = false,
            metacriticScore = 96,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("Souls-like", "Action RPG", "Open World", "Dark Fantasy"),
            dnaMatchPercent = 98,
            whyRecommended = "Aligns with your 92% Reflex and 85% Tactical stats. Unforgiving boss choreography and open build experimentation.",
            prediction = SalePrediction(
                decision = SaleDecision.WAIT_FOR_SALE,
                confidence = 88,
                expectedLowestPrice = 29.99,
                estimatedNextSale = "Steam Summer Sale / Days of Play",
                potentialSavings = 6.00,
                historicalBestMonth = "December (Steam Winter Sale) - $35.99",
                analysisDetail = "FromSoftware / Bandai Namco sales adhere to rigid 3-month cadence (Spring, Summer, Autumn, Winter). Next projected drop to $29.99 in upcoming major seasonal sale."
            ),
            monthlyPrices = listOf(59.99, 59.99, 41.99, 59.99, 59.99, 35.99, 35.99, 59.99, 59.99, 41.99, 35.99, 35.99),
            publisher = "FromSoftware / Bandai Namco"
        ),
        GameItem(
            id = "cyberpunk_2077",
            title = "Cyberpunk 2077: Phantom Liberty",
            tagline = "Night City spy-thriller with cutting edge ray tracing & deep cybernetics.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1091500/header.jpg",
            steamAppId = "1091500",
            steamUrl = "https://store.steampowered.com/app/1091500/Cyberpunk_2077/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/233076",
            originalPrice = 79.99,
            currentPrice = 39.99,
            discountPercent = 50,
            isAllTimeLow = true,
            metacriticScore = 89,
            platforms = listOf("Steam (PC)", "PS5"),
            genres = listOf("Cyberpunk", "RPG", "First-Person", "Story-Rich"),
            dnaMatchPercent = 96,
            whyRecommended = "High narrative immersion (78%) and futuristic cyberpunk aesthetic. Ultimate audio-visual spectacle.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 94,
                expectedLowestPrice = 39.99,
                estimatedNextSale = "Currently at Historic Minimum",
                potentialSavings = 40.00,
                historicalBestMonth = "Current (-50%) matches all-time lowest price record",
                analysisDetail = "CD Projekt RED bundle discount matches all-time low. Historical data indicates price floor won't go lower until late 2027."
            ),
            monthlyPrices = listOf(79.99, 59.99, 59.99, 79.99, 59.99, 47.99, 47.99, 79.99, 59.99, 59.99, 39.99, 39.99),
            publisher = "CD PROJEKT RED"
        ),
        GameItem(
            id = "helldivers_2",
            title = "HELLDIVERS 2",
            tagline = "Galactic liberation warfare with intense 4-player tactical squad action.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/553850/header.jpg",
            steamAppId = "553850",
            steamUrl = "https://store.steampowered.com/app/553850/HELLDIVERS_2/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10007455",
            originalPrice = 39.99,
            currentPrice = 31.99,
            discountPercent = 20,
            isAllTimeLow = true,
            metacriticScore = 82,
            platforms = listOf("Steam (PC)", "PS5"),
            genres = listOf("Third-Person Shooter", "Co-op", "PvE", "Tactical Sci-Fi"),
            dnaMatchPercent = 94,
            whyRecommended = "Matches your 88% Competition/Co-op drive and strategic squad loadout optimization.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 89,
                expectedLowestPrice = 31.99,
                estimatedNextSale = "PlayStation Critics' Choice Sale",
                potentialSavings = 8.00,
                historicalBestMonth = "Current ($31.99) is inaugural 20% discount",
                analysisDetail = "Sony Interactive Entertainment live-service games rarely drop beyond 20% within their first 18 months of explosive concurrent player counts."
            ),
            monthlyPrices = listOf(39.99, 39.99, 39.99, 39.99, 39.99, 39.99, 39.99, 39.99, 39.99, 35.99, 31.99, 31.99),
            publisher = "PlayStation Publishing LLC"
        ),
        GameItem(
            id = "baldurs_gate_3",
            title = "Baldur's Gate 3",
            tagline = "The pinnacle of reactive story crafting, turn-based tactics & D&D freedom.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1086940/header.jpg",
            steamAppId = "1086940",
            steamUrl = "https://store.steampowered.com/app/1086940/Baldurs_Gate_3/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10006240",
            originalPrice = 59.99,
            currentPrice = 47.99,
            discountPercent = 20,
            isAllTimeLow = false,
            metacriticScore = 96,
            platforms = listOf("Steam (PC)", "PS5"),
            genres = listOf("CRPG", "Strategy", "Story-Rich", "Turn-Based Tactics"),
            dnaMatchPercent = 95,
            whyRecommended = "Matches 85% Strategy and 78% Narrative. Unmatched dialogue consequence and combat versatility.",
            prediction = SalePrediction(
                decision = SaleDecision.WAIT_FOR_SALE,
                confidence = 85,
                expectedLowestPrice = 41.99,
                estimatedNextSale = "Steam Winter Sale / Holiday Sale",
                potentialSavings = 6.00,
                historicalBestMonth = "Winter (-25% to -30% expected)",
                analysisDetail = "Larian Studios operates on gradual discounts. A 25%-30% price tier ($41.99-$44.99) is anticipated for the upcoming holiday season."
            ),
            monthlyPrices = listOf(59.99, 59.99, 59.99, 53.99, 59.99, 47.99, 59.99, 59.99, 47.99, 59.99, 47.99, 41.99),
            publisher = "Larian Studios"
        ),
        GameItem(
            id = "ghost_of_tsushima",
            title = "Ghost of Tsushima DIRECTOR'S CUT",
            tagline = "Kurosawa cinematic samurai mastery with fluid stance katana combat.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2215430/header.jpg",
            steamAppId = "2215430",
            steamUrl = "https://store.steampowered.com/app/2215430/Ghost_of_Tsushima_DIRECTORS_CUT/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/230198",
            originalPrice = 69.99,
            currentPrice = 41.99,
            discountPercent = 40,
            isAllTimeLow = true,
            metacriticScore = 87,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("Action-Adventure", "Open World", "Samurai", "Cinematic"),
            dnaMatchPercent = 93,
            whyRecommended = "Parry timing rewards high reflexes. Breathtaking art direction and seamless PC ultrawide support.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 92,
                expectedLowestPrice = 41.99,
                estimatedNextSale = "Historic Low Point",
                potentialSavings = 28.00,
                historicalBestMonth = "Black Friday / Autumn Sale ($41.99)",
                analysisDetail = "Sony PC ports reach 40% discount within year 1, which represents their maximum price cut for at least 12 months."
            ),
            monthlyPrices = listOf(69.99, 69.99, 69.99, 69.99, 59.99, 55.99, 69.99, 55.99, 48.99, 69.99, 41.99, 41.99),
            publisher = "PlayStation Publishing LLC"
        ),
        GameItem(
            id = "black_myth_wukong",
            title = "Black Myth: Wukong",
            tagline = "Chinese mythology epic powered by Unreal Engine 5 & fluid staff martial arts.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2358720/header.jpg",
            steamAppId = "2358720",
            steamUrl = "https://store.steampowered.com/app/2358720/Black_Myth_Wukong/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10007489",
            originalPrice = 59.99,
            currentPrice = 53.99,
            discountPercent = 10,
            isAllTimeLow = true,
            metacriticScore = 81,
            platforms = listOf("Steam (PC)", "PS5"),
            genres = listOf("Action RPG", "Souls-lite", "Mythology", "Fast-Paced"),
            dnaMatchPercent = 91,
            whyRecommended = "Staff transformation combos challenge reflexes and timing against dozens of boss encounters.",
            prediction = SalePrediction(
                decision = SaleDecision.WAIT_FOR_SALE,
                confidence = 90,
                expectedLowestPrice = 44.99,
                estimatedNextSale = "Lunar New Year / Steam Spring Sale",
                potentialSavings = 9.00,
                historicalBestMonth = "January / February (Lunar New Year - $44.99)",
                analysisDetail = "Game Science historically times flagship promotions around Lunar New Year celebrations with expected 25% off."
            ),
            monthlyPrices = listOf(59.99, 59.99, 59.99, 59.99, 59.99, 59.99, 59.99, 59.99, 59.99, 59.99, 53.99, 53.99),
            publisher = "Game Science"
        ),
        GameItem(
            id = "god_of_war_ragnarok",
            title = "God of War Ragnarök",
            tagline = "Kratos and Atreus journey through the Nine Realms as Fimbulwinter takes hold.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2322010/header.jpg",
            steamAppId = "2322010",
            steamUrl = "https://store.steampowered.com/app/2322010/God_of_War_Ragnarok/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10001099",
            originalPrice = 69.99,
            currentPrice = 39.99,
            discountPercent = 43,
            isAllTimeLow = true,
            metacriticScore = 94,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("Action-Adventure", "Mythology", "Hack & Slash", "Story-Driven"),
            dnaMatchPercent = 92,
            whyRecommended = "Leviathan Axe physics, visceral combat choreography, and unmatched emotional father-son story arc.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 96,
                expectedLowestPrice = 39.99,
                estimatedNextSale = "Historic Minimum",
                potentialSavings = 30.00,
                historicalBestMonth = "November (PlayStation Black Friday) - $39.99",
                analysisDetail = "At $39.99 (-43%), this matches the lowest price recorded across both PSN and Steam."
            ),
            monthlyPrices = listOf(69.99, 69.99, 49.99, 69.99, 49.99, 69.99, 49.99, 49.99, 69.99, 49.99, 39.99, 39.99),
            publisher = "PlayStation Publishing LLC"
        ),
        GameItem(
            id = "armored_core_6",
            title = "ARMORED CORE VI FIRES OF RUBICON",
            tagline = "High-velocity 3D mech combat with intricate customized parts engineering.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1888010/header.jpg",
            steamAppId = "1888010",
            steamUrl = "https://store.steampowered.com/app/1888010/ARMORED_CORE_VI_FIRES_OF_RUBICON/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10005742",
            originalPrice = 59.99,
            currentPrice = 35.99,
            discountPercent = 40,
            isAllTimeLow = true,
            metacriticScore = 86,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("Mecha", "Action", "Customization", "Difficult"),
            dnaMatchPercent = 97,
            whyRecommended = "Ideal for players with high Reflexes (92%) and Strategy (85%). Fine-tuning energy load and thruster velocity.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 93,
                expectedLowestPrice = 35.99,
                estimatedNextSale = "Bandai Namco Publisher Weekend",
                potentialSavings = 24.00,
                historicalBestMonth = "Autumn Sale / Tokyo Game Show ($35.99)",
                analysisDetail = "Bandai Namco maintains 40% discount as the historical basement for Armored Core VI."
            ),
            monthlyPrices = listOf(59.99, 59.99, 47.99, 59.99, 41.99, 59.99, 41.99, 59.99, 35.99, 59.99, 35.99, 35.99),
            publisher = "FromSoftware / Bandai Namco"
        ),
        GameItem(
            id = "persona_3_reload",
            title = "Persona 3 Reload",
            tagline = "Step into the Dark Hour and awaken the depths of your heart in stylized anime JRPG perfection.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2161700/header.jpg",
            steamAppId = "2161700",
            steamUrl = "https://store.steampowered.com/app/2161700/Persona_3_Reload/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10007797",
            originalPrice = 69.99,
            currentPrice = 41.99,
            discountPercent = 40,
            isAllTimeLow = true,
            metacriticScore = 87,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("JRPG", "Turn-Based", "Anime", "Story-Rich"),
            dnaMatchPercent = 94,
            whyRecommended = "High Strategy and Narrative resonance. Stylish UI with hypnotic jazz-hop soundtrack.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 91,
                expectedLowestPrice = 41.99,
                estimatedNextSale = "Sega / Atlus Publisher Sale",
                potentialSavings = 28.00,
                historicalBestMonth = "Tokyo Game Show / Autumn Sale ($41.99)",
                analysisDetail = "Atlus titles hit 40% discount within 8 months of launch before stabilizing for long intervals."
            ),
            monthlyPrices = listOf(69.99, 69.99, 69.99, 55.99, 55.99, 48.99, 48.99, 69.99, 41.99, 41.99, 41.99, 41.99),
            publisher = "SEGA / ATLUS"
        ),
        GameItem(
            id = "resident_evil_4",
            title = "Resident Evil 4 Remake",
            tagline = "Survival is just the beginning. The revolutionary survival horror re-imagined with modern parry combat.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2050650/header.jpg",
            steamAppId = "2050650",
            steamUrl = "https://store.steampowered.com/app/2050650/Resident_Evil_4/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/10004473",
            originalPrice = 39.99,
            currentPrice = 19.99,
            discountPercent = 50,
            isAllTimeLow = true,
            metacriticScore = 93,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("Survival Horror", "Action", "Third-Person", "Zombies"),
            dnaMatchPercent = 95,
            whyRecommended = "Incredible knife-parry mechanics testing fast reflexes with intense resource management.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 98,
                expectedLowestPrice = 19.99,
                estimatedNextSale = "Capcom Halloween / Autumn Sale",
                potentialSavings = 20.00,
                historicalBestMonth = "Halloween Sale (-50% at $19.99)",
                analysisDetail = "Capcom's signature 50% discount milestone is officially live. Greatest value per dollar in horror gaming."
            ),
            monthlyPrices = listOf(39.99, 39.99, 29.99, 39.99, 29.99, 24.99, 24.99, 39.99, 24.99, 19.99, 19.99, 19.99),
            publisher = "Capcom"
        ),
        GameItem(
            id = "monster_hunter_world",
            title = "Monster Hunter: World",
            tagline = "Track down apex beasts in living, breathing ecosystems with deep 14-weapon mastery.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/582010/header.jpg",
            steamAppId = "582010",
            steamUrl = "https://store.steampowered.com/app/582010/Monster_Hunter_World/",
            psStoreUrl = "https://store.playstation.com/en-us/concept/229088",
            originalPrice = 29.99,
            currentPrice = 9.89,
            discountPercent = 67,
            isAllTimeLow = true,
            metacriticScore = 90,
            platforms = listOf("Steam (PC)", "PS5", "PS4"),
            genres = listOf("Action RPG", "Co-op", "Hunting", "Grinding"),
            dnaMatchPercent = 96,
            whyRecommended = "Rewardingly satisfies Grinding (65%) and Co-op Strategy (85%) with hundreds of hours of deep equipment crafting.",
            prediction = SalePrediction(
                decision = SaleDecision.BUY_NOW,
                confidence = 97,
                expectedLowestPrice = 9.89,
                estimatedNextSale = "All-Time Low Active",
                potentialSavings = 20.10,
                historicalBestMonth = "Current Promotion (-67% at $9.89)",
                analysisDetail = "Deepest discount in Capcom history in anticipation of the upcoming Monster Hunter Wilds."
            ),
            monthlyPrices = listOf(29.99, 19.99, 19.99, 29.99, 14.99, 14.99, 14.99, 29.99, 14.99, 9.89, 9.89, 9.89),
            publisher = "Capcom"
        ),
        GameItem(
            id = "hades_2",
            title = "Hades II",
            tagline = "Battle beyond the Underworld using dark sorcery against the Titan of Time in the bewitching rogue-like sequel.",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1145350/header.jpg",
            steamAppId = "1145350",
            steamUrl = "https://store.steampowered.com/app/1145350/Hades_II/",
            psStoreUrl = "https://store.playstation.com/en-us/search/hades%202",
            originalPrice = 29.99,
            currentPrice = 26.99,
            discountPercent = 10,
            isAllTimeLow = true,
            metacriticScore = 91,
            platforms = listOf("Steam (PC)", "PS5"),
            genres = listOf("Roguelike", "Action", "Mythology", "Fast-Paced"),
            dnaMatchPercent = 97,
            whyRecommended = "Breathtaking hand-painted art, razor-sharp dodge mechanics, and infinite build diversity.",
            prediction = SalePrediction(
                decision = SaleDecision.WAIT_FOR_SALE,
                confidence = 86,
                expectedLowestPrice = 23.99,
                estimatedNextSale = "Steam Seasonal Promotion",
                potentialSavings = 3.00,
                historicalBestMonth = "Early Access Introductory Price ($26.99)",
                analysisDetail = "Supergiant Games maintains high price resilience during early release cycles with modest 10%-15% cuts."
            ),
            monthlyPrices = listOf(29.99, 29.99, 29.99, 29.99, 29.99, 29.99, 29.99, 29.99, 29.99, 29.99, 26.99, 26.99),
            publisher = "Supergiant Games"
        )
    )

    fun getStoreDeals(): List<StoreDeal> = listOf(
        StoreDeal(
            id = "deal_1",
            title = "Capcom Golden Action Publisher Sale",
            store = "Steam",
            saleName = "Capcom Publisher Weekend",
            discountUpTo = 75,
            endsIn = "3 Days",
            directUrl = "https://store.steampowered.com/sale/capcompublisher",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2050650/header.jpg",
            description = "Save up to 75% on Monster Hunter: World, Resident Evil 4, and Devil May Cry."
        ),
        StoreDeal(
            id = "deal_2",
            title = "PlayStation Critics' Choice & PS Plus Double Discounts",
            store = "PlayStation Store",
            saleName = "Critics' Choice Sale",
            discountUpTo = 65,
            endsIn = "5 Days",
            directUrl = "https://store.playstation.com/en-us/category/3c5b52a1-cf88-466d-96f3-1888a7db30eb",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2215430/header.jpg",
            description = "Top rated PS5 & PS4 exclusives discounted with bonus discounts for PlayStation Plus members."
        ),
        StoreDeal(
            id = "deal_3",
            title = "Cyberpunk 2077 + Phantom Liberty Expansion Bundle",
            store = "Cross-Platform",
            saleName = "Night City Complete Edition",
            discountUpTo = 50,
            endsIn = "6 Days",
            directUrl = "https://store.steampowered.com/bundle/32470/Cyberpunk_2077__Phantom_Liberty_Bundle/",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1091500/header.jpg",
            description = "The complete Night City experience at an all-time low price point across both platforms."
        )
    )
}
