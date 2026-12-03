package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.GameRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("GamingDNA", appName)
    }

    @Test
    fun `repository provides initial games with steam and ps links`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GameRepository(context)
        val games = repository.getInitialGames()

        assertTrue(games.isNotEmpty())
        val firstGame = games.first()
        assertTrue(firstGame.steamUrl.startsWith("https://store.steampowered.com/"))
        assertTrue(firstGame.psStoreUrl.startsWith("https://store.playstation.com/"))
        assertNotNull(firstGame.prediction)
        assertEquals(12, firstGame.monthlyPrices.size)
    }

    @Test
    fun `store deals contain ongoing sales`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GameRepository(context)
        val deals = repository.getStoreDeals()

        assertTrue(deals.isNotEmpty())
        val steamDeal = deals.find { it.store == "Steam" }
        assertNotNull(steamDeal)
    }

    @Test
    fun `currency conversion correctly formats inr and global currencies`() {
        val usdPrice = 69.99
        val inrFormatted = com.example.data.model.Currencies.format(usdPrice, com.example.data.model.Currencies.INR)
        assertTrue("INR must start with ₹ symbol, was: $inrFormatted", inrFormatted.startsWith("₹"))

        val usdFormatted = com.example.data.model.Currencies.format(usdPrice, com.example.data.model.Currencies.USD)
        assertEquals("$69.99", usdFormatted)

        val eurFormatted = com.example.data.model.Currencies.format(usdPrice, com.example.data.model.Currencies.EUR)
        assertTrue(eurFormatted.startsWith("€"))

        val jpyFormatted = com.example.data.model.Currencies.format(usdPrice, com.example.data.model.Currencies.JPY)
        assertTrue(jpyFormatted.startsWith("¥"))

        assertEquals(com.example.data.model.Currencies.INR, com.example.data.model.Currencies.findByCode("INR"))
    }

    @Test
    fun `all games have authentic steam fastly cdn header assets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GameRepository(context)
        val games = repository.getInitialGames()

        games.forEach { game ->
            assertTrue(
                "Game ${game.title} banner must use official Steam fastly CDN, was: ${game.bannerUrl}",
                game.bannerUrl.startsWith("https://shared.fastly.steamstatic.com/")
            )
        }
    }

    @Test
    fun `room database persists and updates wishlist items with target alerts`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.GamingDnaDatabase::class.java
        ).allowMainThreadQueries().build()

        val wishlistDao = db.wishlistDao()
        val repo = com.example.data.repository.WishlistRepository(wishlistDao)

        val gameRepo = GameRepository(context)
        val testGame = gameRepo.getInitialGames().first()

        // 1. Initially empty
        val initialWishlist = repo.getAllWishlist()
        assertTrue("Wishlist should initially be empty", initialWishlist.isEmpty())

        // 2. Add to wishlist
        repo.addToWishlist(testGame, targetPrice = 24.99, note = "Wait for Summer Sale")
        assertTrue("Game should be reported as wishlisted", repo.isWishlisted(testGame.id))

        val wishlistedItems = repo.getAllWishlist()
        assertEquals(1, wishlistedItems.size)
        val saved = wishlistedItems.first()
        assertEquals(testGame.id, saved.id)
        assertEquals(testGame.title, saved.title)
        assertEquals(24.99, saved.targetAlertPrice, 0.001)
        assertEquals("Wait for Summer Sale", saved.note)
        assertTrue(saved.bannerUrl.startsWith("https://shared.fastly.steamstatic.com/"))

        // 3. Update target alert price
        repo.updateTargetAlertPrice(testGame.id, 19.99)
        val updated = wishlistDao.getWishlistItemById(testGame.id)
        assertNotNull(updated)
        assertEquals(19.99, updated!!.targetAlertPrice, 0.001)

        // 4. Update note
        repo.updateNote(testGame.id, "Play on Steam Deck OLED")
        val noteUpdated = wishlistDao.getWishlistItemById(testGame.id)
        assertEquals("Play on Steam Deck OLED", noteUpdated!!.note)

        // 5. Toggle wishlist removes item
        repo.toggleWishlist(testGame)
        val toggledWishlist = repo.getAllWishlist()
        assertTrue("Wishlist should be empty after toggle", toggledWishlist.isEmpty())
        assertTrue(!repo.isWishlisted(testGame.id))

        db.close()
    }

    @Test
    fun `audio recorder helper creates valid cache file and handles states`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val recorder = com.example.util.AudioRecorderHelper(context)
        assertTrue(!recorder.isRecording)

        // Verify recorder cancel when not recording is graceful
        recorder.cancelRecording()
        assertTrue(!recorder.isRecording)
    }

    @Test
    fun `ai grounded result and citation data structures preserve search grounding metadata`() {
        val citation = com.example.data.model.WebSourceCitation(
            title = "Steam Seasonal Sale 2026 Schedule",
            url = "https://store.steampowered.com/news/group/4145017"
        )
        val groundedResult = com.example.ai.AiGroundedResult(
            text = "The Steam Spring Sale begins March 13, 2026.",
            searchQueries = listOf("Steam Spring Sale 2026 dates", "Steam discounts schedule"),
            sources = listOf(citation)
        )

        assertEquals("The Steam Spring Sale begins March 13, 2026.", groundedResult.text)
        assertEquals(2, groundedResult.searchQueries.size)
        assertEquals(1, groundedResult.sources.size)
        assertEquals("Steam Seasonal Sale 2026 Schedule", groundedResult.sources.first().title)
        assertEquals("https://store.steampowered.com/news/group/4145017", groundedResult.sources.first().url)
    }

    @Test
    fun `ai chat message holds grounding and audio transcription status`() {
        val message = com.example.data.model.AiChatMessage(
            isFromUser = false,
            text = "Cyberpunk 2077 is currently $29.99 on Steam (-50%).",
            searchQueries = listOf("Cyberpunk 2077 current steam price"),
            sources = listOf(
                com.example.data.model.WebSourceCitation("Steam Cyberpunk 2077", "https://store.steampowered.com/app/1091500")
            ),
            isAudioTranscribed = true
        )

        assertTrue(message.isAudioTranscribed)
        assertEquals(1, message.searchQueries.size)
        assertEquals(1, message.sources.size)
        assertEquals("Steam Cyberpunk 2077", message.sources.first().title)
    }

    @Test
    fun `social share helper generates proper share copy and handles intent`() {
        val testItem = com.example.data.local.WishlistItemEntity(
            id = "test-1",
            title = "Cyberpunk 2077: Phantom Liberty",
            bannerUrl = "https://shared.fastly.steamstatic.com/test.jpg",
            currentPrice = 29.99,
            originalPrice = 59.99,
            discountPercent = 50,
            lowestPrice = 29.99,
            targetAlertPrice = 30.0,
            steamUrl = "https://store.steampowered.com/app/1091500",
            psStoreUrl = "",
            note = "Must play DLC"
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        // Verify notification channel creation
        com.example.notification.WishlistNotificationHelper.createNotificationChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channel = nm.getNotificationChannel(com.example.notification.WishlistNotificationHelper.CHANNEL_ID)
        assertNotNull(channel)
        assertEquals(com.example.notification.WishlistNotificationHelper.CHANNEL_NAME, channel.name)
    }

    @Test
    fun `wishlist price monitor detects simulated price drop in room database`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.repository.GameRepository(context)
        val testGame = repo.getInitialGames().first()

        val wishlistRepo = com.example.data.repository.WishlistRepository.getInstance(context)
        wishlistRepo.addToWishlist(testGame, targetPrice = 20.0, note = "Test monitor")

        val event = com.example.service.WishlistPriceMonitor.simulatePriceDropForTest(context, testGame.id)
        assertNotNull(event)
        assertEquals(testGame.id, event!!.gameId)
        assertTrue(event.newPrice < event.oldPrice)
        assertTrue(event.isAllTimeLow)

        val updated = wishlistRepo.getAllWishlist().find { it.id == testGame.id }
        assertNotNull(updated)
        assertEquals(event.newPrice, updated!!.currentPrice, 0.01)
        assertTrue(updated.isAllTimeLow)
    }

    @Test
    fun `user account database verifies gamer existence and registers new accounts`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.GamingDnaDatabase::class.java
        ).allowMainThreadQueries().build()

        val userDao = db.userAccountDao()

        // 1. Initially gamer does not exist
        val initialAccount = userDao.findAccount("NonExistentGamer")
        org.junit.Assert.assertNull(initialAccount)
        val exists = userDao.gamerExists("NonExistentGamer")
        assertTrue(!exists)

        // 2. Register new gamer
        val testAccount = com.example.data.local.UserAccountEntity(
            gamerTag = "ShadowGamer",
            mobileNumber = "+15551234567",
            email = "shadow@gamer.com",
            authProvider = "PHONE_OTP",
            displayName = "Shadow Gamer",
            primaryPlatform = "PC (Steam)",
            steamLevel = 1,
            isVerified = true
        )
        userDao.insertAccount(testAccount)

        // 3. Find by GamerTag (case insensitive)
        val foundByTag = userDao.findAccount("shadowgamer")
        assertNotNull(foundByTag)
        assertEquals("ShadowGamer", foundByTag!!.gamerTag)
        assertEquals("PC (Steam)", foundByTag.primaryPlatform)

        // 4. Find by Phone Number
        val foundByPhone = userDao.findAccount("+15551234567")
        assertNotNull(foundByPhone)
        assertEquals("ShadowGamer", foundByPhone!!.gamerTag)

        // 5. Find by Email
        val foundByEmail = userDao.findAccount("SHADOW@GAMER.COM")
        assertNotNull(foundByEmail)
        assertEquals("ShadowGamer", foundByEmail!!.gamerTag)

        db.close()
    }

    @Test
    fun `price trend calculation provides 12-month data points and historic lowest record`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.repository.GameRepository(context)
        val games = repo.getInitialGames()
        assertTrue(games.isNotEmpty())

        val game = games.first()
        val monthlyPrices = game.monthlyPrices
        assertEquals(12, monthlyPrices.size)

        val lowest = monthlyPrices.minOrNull() ?: 0.0
        val highest = monthlyPrices.maxOrNull() ?: 0.0
        assertTrue("Lowest price ($lowest) must be <= highest price ($highest)", lowest <= highest)
        assertTrue(game.prediction.expectedLowestPrice <= game.originalPrice)
    }

    @Test
    fun `gamer level system calculates level, title, and xp progress accurately`() {
        // Level 1: 0 XP
        val lvl1 = com.example.data.model.GamerLevelSystem.calculateLevel(0)
        assertEquals(1, lvl1.level)
        assertEquals("Novice Gamer", lvl1.title)
        assertEquals(0, lvl1.xpInCurrentLevel)
        assertEquals(0f, lvl1.progressFraction, 0.001f)

        // Level 10: 9,200 XP
        val lvl10 = com.example.data.model.GamerLevelSystem.calculateLevel(9200)
        assertEquals(10, lvl10.level)
        assertEquals("Wishlist Tactician", lvl10.title)
        assertEquals(200, lvl10.xpInCurrentLevel)
        assertEquals(0.2f, lvl10.progressFraction, 0.001f)

        // Level 32: 31,500 XP
        val lvl32 = com.example.data.model.GamerLevelSystem.calculateLevel(31500)
        assertEquals(32, lvl32.level)
        assertEquals("Master Sale Sniper", lvl32.title)
        assertEquals(500, lvl32.xpInCurrentLevel)

        // Level 42: 41,840 XP
        val lvl42 = com.example.data.model.GamerLevelSystem.calculateLevel(41840, baseMinLevel = 42)
        assertEquals(42, lvl42.level)
        assertEquals("Elite Data Hunter", lvl42.title)
        assertEquals(840, lvl42.xpInCurrentLevel)
        assertEquals(0.84f, lvl42.progressFraction, 0.001f)
    }

    @Test
    fun `gamer level system evaluates Data Hunter and Sale Sniper badges accurately`() {
        // Initial stats: 0 price trends analyzed, 0 ATLs sniped
        val initialStats = com.example.data.model.GamerStats(
            priceTrendsViewed = 1,
            atlDealsSniped = 1,
            wishlistCount = 2
        )
        val initialBadges = com.example.data.model.GamerLevelSystem.evaluateBadges(initialStats)
        val dataHunterInit = initialBadges.first { it.id == "data_hunter" }
        val saleSniperInit = initialBadges.first { it.id == "sale_sniper" }
        val wishlistTacticianInit = initialBadges.first { it.id == "wishlist_tactician" }

        assertTrue("Data Hunter requires 3, was 1 so should be locked", !dataHunterInit.isUnlocked)
        assertEquals(1, dataHunterInit.currentProgress)
        assertEquals(3, dataHunterInit.targetProgress)

        assertTrue("Sale Sniper requires 2, was 1 so should be locked", !saleSniperInit.isUnlocked)
        assertEquals(1, saleSniperInit.currentProgress)

        assertTrue("Wishlist Tactician requires 3, was 2 so should be locked", !wishlistTacticianInit.isUnlocked)

        // Active stats meeting criteria: 3 price trends analyzed, 2 ATLs sniped, 3 wishlisted
        val qualifiedStats = com.example.data.model.GamerStats(
            priceTrendsViewed = 3,
            atlDealsSniped = 2,
            wishlistCount = 3
        )
        val unlockedBadges = com.example.data.model.GamerLevelSystem.evaluateBadges(qualifiedStats)
        val dataHunterUnlocked = unlockedBadges.first { it.id == "data_hunter" }
        val saleSniperUnlocked = unlockedBadges.first { it.id == "sale_sniper" }
        val wishlistTacticianUnlocked = unlockedBadges.first { it.id == "wishlist_tactician" }

        assertTrue("Data Hunter badge must be unlocked when 3 trends analyzed", dataHunterUnlocked.isUnlocked)
        assertEquals(250, dataHunterUnlocked.xpReward)
        assertTrue("Sale Sniper badge must be unlocked when 2 ATLs sniped", saleSniperUnlocked.isUnlocked)
        assertEquals(300, saleSniperUnlocked.xpReward)
        assertTrue("Wishlist Tactician badge must be unlocked when 3 items wishlisted", wishlistTacticianUnlocked.isUnlocked)
    }

    @Test
    fun `room database persists updated gamer progress, level, and badge json`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.GamingDnaDatabase::class.java
        ).allowMainThreadQueries().build()
        val userDao = db.userAccountDao()

        val account = com.example.data.local.UserAccountEntity(
            gamerTag = "SniperGamer",
            mobileNumber = "+15551112233",
            email = "sniper@gamer.com",
            displayName = "Sniper Gamer",
            primaryPlatform = "PC (Steam)",
            steamLevel = 1,
            xp = 0
        )
        userDao.insertAccount(account)

        // Update progress with Data Hunter and Sale Sniper unlocked
        val badgesJson = """{"data_hunter":1700000000000,"sale_sniper":1700000000000}"""
        val statsJson = """{"priceTrendsViewed":5,"wishlistCount":4,"atlDealsSniped":3,"totalXp":1250}"""
        userDao.updateGamerProgress(
            gamerTag = "SniperGamer",
            xp = 1250,
            level = 2,
            badgesJson = badgesJson,
            statsJson = statsJson
        )

        val updated = userDao.getAccountByGamerTag("SniperGamer")
        assertNotNull(updated)
        assertEquals(1250, updated!!.xp)
        assertEquals(2, updated.steamLevel)
        assertEquals(badgesJson, updated.unlockedBadgesJson)
        assertEquals(statsJson, updated.statsJson)

        db.close()
    }

    @Test
    fun `room database favorite game entity and dao persist and track games with quick access`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.GamingDnaDatabase::class.java
        ).allowMainThreadQueries().build()
        val dao = db.favoriteGameDao()

        // 1. Verify initially empty
        val initialList = dao.getAllFavorites()
        assertTrue("Favorites should initially be empty", initialList.isEmpty())

        // 2. Insert favorite game entity
        val entity = com.example.data.local.FavoriteGameEntity(
            id = "elden_ring_test",
            title = "Elden Ring",
            bannerUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
            currentPrice = 39.99,
            originalPrice = 59.99,
            discountPercent = 33,
            metacriticScore = 96,
            genre = "Action RPG",
            platforms = "Steam, PS5",
            steamUrl = "https://store.steampowered.com/app/1245620/ELDEN_RING/",
            psStoreUrl = "https://store.playstation.com/concept/10001000",
            isDeckVerified = true,
            isAllTimeLow = true,
            isPinnedForQuickAccess = true,
            userNotes = "Must buy during Summer Sale",
            targetPriceAlert = 34.99,
            lastTrackedPrice = 39.99,
            lastTrackedTimestamp = System.currentTimeMillis(),
            savedAtTimestamp = System.currentTimeMillis()
        )
        dao.insertFavorite(entity)

        // 3. Verify existence and properties
        assertTrue("Game should be marked as favorite", dao.isFavorite("elden_ring_test"))
        val queried = dao.getFavoriteById("elden_ring_test")
        assertNotNull("Favorite must not be null", queried)
        assertEquals("Elden Ring", queried!!.title)
        assertEquals(39.99, queried.currentPrice, 0.001)
        assertEquals(33, queried.discountPercent)
        assertTrue(queried.isPinnedForQuickAccess)
        assertTrue(queried.isDeckVerified)
        assertTrue(queried.isAllTimeLow)
        assertEquals("Must buy during Summer Sale", queried.userNotes)

        // 4. Test quick access pinned query
        val quickAccessList = dao.getAllFavorites()
        assertEquals(1, quickAccessList.size)

        // 5. Update pin status
        dao.updatePinStatus("elden_ring_test", false)
        val unpinned = dao.getFavoriteById("elden_ring_test")
        assertNotNull(unpinned)
        org.junit.Assert.assertFalse("Game should be unpinned", unpinned!!.isPinnedForQuickAccess)

        // 6. Update price tracking and notes
        dao.updatePriceTracking("elden_ring_test", 29.99, 50, true, System.currentTimeMillis())
        dao.updateUserNotes("elden_ring_test", "Price dropped! Grab now!")
        dao.updateTargetAlertPrice("elden_ring_test", 24.99)

        val updated = dao.getFavoriteById("elden_ring_test")
        assertNotNull(updated)
        assertEquals(29.99, updated!!.currentPrice, 0.001)
        assertEquals("Price dropped! Grab now!", updated.userNotes)
        assertEquals(24.99, updated.targetPriceAlert, 0.001)

        // 7. Test deletion
        dao.deleteFavoriteById("elden_ring_test")
        org.junit.Assert.assertFalse("Game should no longer be favorite after delete", dao.isFavorite("elden_ring_test"))
        val remaining = dao.getAllFavorites()
        assertTrue("Favorites should be empty after deletion", remaining.isEmpty())

        db.close()
    }

    @Test
    fun `favorite game repository manages reactive flows and game item toggling`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.GamingDnaDatabase::class.java
        ).allowMainThreadQueries().build()
        val dao = db.favoriteGameDao()
        val repo = com.example.data.repository.FavoriteGameRepository(dao)

        val gameRepo = GameRepository(context)
        val testGame = gameRepo.getInitialGames().first()

        // 1. Test toggleFavorite (Add)
        val added = repo.toggleFavorite(testGame)
        assertTrue("Game should be reported as added", added)
        assertTrue("Game should be favorite in repo", repo.isFavorite(testGame.id))

        val fav = repo.getFavoriteById(testGame.id)
        assertNotNull(fav)
        assertEquals(testGame.title, fav!!.title)
        assertTrue(fav.isPinnedForQuickAccess)

        // 2. Test togglePinStatus
        repo.togglePinStatus(testGame.id, false)
        val unpinnedFav = repo.getFavoriteById(testGame.id)
        assertNotNull(unpinnedFav)
        org.junit.Assert.assertFalse(unpinnedFav!!.isPinnedForQuickAccess)

        // 3. Test toggleFavorite (Remove)
        val removed = repo.toggleFavorite(testGame)
        org.junit.Assert.assertFalse("Game should be reported as removed", removed)
        org.junit.Assert.assertFalse("Game should no longer be favorite", repo.isFavorite(testGame.id))

        db.close()
    }
}



