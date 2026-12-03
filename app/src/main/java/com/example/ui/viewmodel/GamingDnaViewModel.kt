package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GamingDnaAiService
import com.example.data.local.FavoriteGameEntity
import com.example.data.local.WatchlistGameEntity
import com.example.data.local.WishlistItemEntity
import com.example.data.model.AiChatMessage
import com.example.data.model.GameItem
import com.example.data.model.GamingDnaProfile
import com.example.data.model.StoreDeal
import com.example.data.repository.FavoriteGameRepository
import com.example.data.repository.GameRepository
import com.example.data.repository.WishlistRepository
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GamerBadge
import com.example.data.model.GamerStats
import com.example.data.model.GamerLevelInfo
import com.example.data.model.GamerLevelSystem
import com.example.data.model.GamerReputationEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.service.WishlistPriceMonitor
import com.example.service.PriceDropEvent

private const val TAG = "GamingDnaViewModel"

sealed interface AiAnalysisState {
    data object Idle : AiAnalysisState
    data object Loading : AiAnalysisState
    data class Success(val message: String) : AiAnalysisState
    data class Error(val errorMessage: String) : AiAnalysisState
}

class GamingDnaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val wishlistRepository = WishlistRepository.getInstance(application)
    private val aiService = GamingDnaAiService()

    private val _profile = MutableStateFlow(GamingDnaProfile())
    val profile: StateFlow<GamingDnaProfile> = _profile.asStateFlow()

    private val _recommendedGames = MutableStateFlow<List<GameItem>>(emptyList())
    val recommendedGames: StateFlow<List<GameItem>> = _recommendedGames.asStateFlow()

    private val _storeDeals = MutableStateFlow<List<StoreDeal>>(emptyList())
    val storeDeals: StateFlow<List<StoreDeal>> = _storeDeals.asStateFlow()

    private val _selectedGameForDetail = MutableStateFlow<GameItem?>(null)
    val selectedGameForDetail: StateFlow<GameItem?> = _selectedGameForDetail.asStateFlow()

    private val _aiAnalysisState = MutableStateFlow<AiAnalysisState>(AiAnalysisState.Idle)
    val aiAnalysisState: StateFlow<AiAnalysisState> = _aiAnalysisState.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(
        listOf(
            AiChatMessage(
                isFromUser = false,
                text = "⚡ DNA-CORE ONLINE. I have calibrated your gaming neural profile. Ask me anything about upcoming Steam / PS sales, price cycle predictions, or deep genre recommendations!"
            )
        )
    )
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isAudioTranscribing = MutableStateFlow(false)
    val isAudioTranscribing: StateFlow<Boolean> = _isAudioTranscribing.asStateFlow()

    private val _transcriptionError = MutableStateFlow<String?>(null)
    val transcriptionError: StateFlow<String?> = _transcriptionError.asStateFlow()

    private val _isScanningPrices = MutableStateFlow(false)
    val isScanningPrices: StateFlow<Boolean> = _isScanningPrices.asStateFlow()

    private val _lastScanMessage = MutableStateFlow<String?>(null)
    val lastScanMessage: StateFlow<String?> = _lastScanMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPlatformFilter = MutableStateFlow("All")
    val selectedPlatformFilter: StateFlow<String> = _selectedPlatformFilter.asStateFlow()

    private val _selectedCurrency = MutableStateFlow<Currency>(Currencies.INR)
    val selectedCurrency: StateFlow<Currency> = _selectedCurrency.asStateFlow()

    fun setCurrency(currency: Currency) {
        _selectedCurrency.value = currency
    }

    fun formatPrice(amountInUsd: Double): String {
        return Currencies.format(amountInUsd, _selectedCurrency.value)
    }

    val watchlistGames: StateFlow<List<WatchlistGameEntity>> = repository.getWatchlist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItemEntity>> = wishlistRepository.wishlistFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistGameIds: StateFlow<Set<String>> = wishlistRepository.wishlistFlow
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val favoriteRepository = FavoriteGameRepository.getInstance(application)

    val favoriteGames: StateFlow<List<FavoriteGameEntity>> = favoriteRepository.allFavoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quickAccessFavorites: StateFlow<List<FavoriteGameEntity>> = favoriteRepository.quickAccessFavoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteGameIds: StateFlow<Set<String>> = favoriteRepository.allFavoritesFlow
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())


    private val _currentAccount = MutableStateFlow<com.example.data.local.UserAccountEntity?>(null)
    val currentAccount: StateFlow<com.example.data.local.UserAccountEntity?> = _currentAccount.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _welcomeGamerEvent = MutableStateFlow<com.example.data.local.UserAccountEntity?>(null)
    val welcomeGamerEvent: StateFlow<com.example.data.local.UserAccountEntity?> = _welcomeGamerEvent.asStateFlow()

    private val _currentOtpCode = MutableStateFlow<String?>(null)
    val currentOtpCode: StateFlow<String?> = _currentOtpCode.asStateFlow()

    private val _otpSentPhone = MutableStateFlow<String?>(null)
    val otpSentPhone: StateFlow<String?> = _otpSentPhone.asStateFlow()

    val registeredAccounts: StateFlow<List<com.example.data.local.UserAccountEntity>> = repository.getAllAccountsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Gamer Level & Badge Reputation System Flows
    private val _gamerStats = MutableStateFlow(
        GamerStats(
            priceTrendsViewed = 8,
            wishlistCount = 5,
            atlDealsSniped = 4,
            priceAlertsSet = 3,
            dnaScansRun = 2,
            storeDealsInspected = 5,
            deckGamesExplored = 4,
            totalXp = 41840
        )
    )
    val gamerStats: StateFlow<GamerStats> = _gamerStats.asStateFlow()

    private val _gamerLevelInfo = MutableStateFlow(
        GamerLevelSystem.calculateLevel(41840, baseMinLevel = 42)
    )
    val gamerLevelInfo: StateFlow<GamerLevelInfo> = _gamerLevelInfo.asStateFlow()

    private val _badges = MutableStateFlow<List<GamerBadge>>(
        GamerLevelSystem.evaluateBadges(
            GamerStats(
                priceTrendsViewed = 8,
                wishlistCount = 5,
                atlDealsSniped = 4,
                priceAlertsSet = 3,
                dnaScansRun = 2,
                storeDealsInspected = 5,
                deckGamesExplored = 4,
                totalXp = 41840
            ),
            mapOf(
                "data_hunter" to 1704067200000L,
                "sale_sniper" to 1704153600000L,
                "deck_specialist" to 1704240000000L
            )
        )
    )
    val badges: StateFlow<List<GamerBadge>> = _badges.asStateFlow()

    private val _reputationEvent = MutableStateFlow<GamerReputationEvent?>(null)
    val reputationEvent: StateFlow<GamerReputationEvent?> = _reputationEvent.asStateFlow()

    fun dismissReputationEvent() {
        _reputationEvent.value = null
    }

    fun loadAccountReputation(account: com.example.data.local.UserAccountEntity) {
        val stats = GamerLevelSystem.jsonToStats(
            account.statsJson,
            fallbackXp = if (account.xp > 0) account.xp else account.steamLevel * 1000
        )
        val unlockedMap = GamerLevelSystem.jsonToBadges(account.unlockedBadgesJson)
        val levelInfo = GamerLevelSystem.calculateLevel(stats.totalXp, baseMinLevel = account.steamLevel)
        val evaluatedBadges = GamerLevelSystem.evaluateBadges(stats, unlockedMap)

        _gamerStats.value = stats
        _gamerLevelInfo.value = levelInfo
        _badges.value = evaluatedBadges
    }

    private fun processReputationUpdate(newStats: GamerStats, reason: String) {
        val account = _currentAccount.value
        val unlockedMap = account?.let { GamerLevelSystem.jsonToBadges(it.unlockedBadgesJson).toMutableMap() } ?: mutableMapOf()
        val oldLevel = _gamerLevelInfo.value.level
        val evaluatedBadges = GamerLevelSystem.evaluateBadges(newStats, unlockedMap)

        var newlyUnlockedBadge: GamerBadge? = null
        evaluatedBadges.forEach { badge ->
            if (badge.isUnlocked && !unlockedMap.containsKey(badge.id)) {
                unlockedMap[badge.id] = badge.unlockedTimestamp ?: System.currentTimeMillis()
                newlyUnlockedBadge = badge
            }
        }

        val bonusXp = newlyUnlockedBadge?.xpReward ?: 0
        val finalXp = newStats.totalXp + bonusXp
        val finalStats = newStats.copy(totalXp = finalXp)
        val finalLevelInfo = GamerLevelSystem.calculateLevel(finalXp, baseMinLevel = account?.steamLevel ?: 1)
        val finalBadges = GamerLevelSystem.evaluateBadges(finalStats, unlockedMap)

        val xpDiff = newStats.totalXp - _gamerStats.value.totalXp
        _gamerStats.value = finalStats
        _gamerLevelInfo.value = finalLevelInfo
        _badges.value = finalBadges

        if (newlyUnlockedBadge != null) {
            _reputationEvent.value = GamerReputationEvent.BadgeUnlocked(newlyUnlockedBadge!!)
        } else if (finalLevelInfo.level > oldLevel) {
            _reputationEvent.value = GamerReputationEvent.LevelUp(finalLevelInfo.level, finalLevelInfo.title)
        } else if (xpDiff > 0) {
            _reputationEvent.value = GamerReputationEvent.XpGained(xpDiff, reason)
        }

        if (account != null) {
            val statsJson = GamerLevelSystem.statsToJson(finalStats)
            val badgesJson = GamerLevelSystem.badgesToJson(unlockedMap)
            viewModelScope.launch {
                repository.updateGamerProgress(
                    account.gamerTag,
                    finalXp,
                    finalLevelInfo.level,
                    badgesJson,
                    statsJson
                )
                _currentAccount.value = account.copy(
                    xp = finalXp,
                    steamLevel = finalLevelInfo.level,
                    statsJson = statsJson,
                    unlockedBadgesJson = badgesJson
                )
            }
        }
    }

    fun onPriceTrendAnalyzed(gameId: String) {
        val current = _gamerStats.value
        val updated = current.copy(
            priceTrendsViewed = current.priceTrendsViewed + 1,
            totalXp = current.totalXp + 40
        )
        processReputationUpdate(updated, reason = "Historical Price Chart Analyzed (+40 XP)")
    }

    fun onPriceAlertConfigured(gameId: String, alertPrice: Double) {
        val current = _gamerStats.value
        val updated = current.copy(
            priceAlertsSet = current.priceAlertsSet + 1,
            totalXp = current.totalXp + 50
        )
        processReputationUpdate(updated, reason = "Custom Price Alert Configured (+50 XP)")
    }

    fun onDnaCalibrated() {
        val current = _gamerStats.value
        val updated = current.copy(
            dnaScansRun = current.dnaScansRun + 1,
            totalXp = current.totalXp + 50
        )
        processReputationUpdate(updated, reason = "Gamer Neural Radar Calibrated (+50 XP)")
    }

    fun onStoreDealInspected(deal: StoreDeal) {
        val current = _gamerStats.value
        val updated = current.copy(
            storeDealsInspected = current.storeDealsInspected + 1,
            totalXp = current.totalXp + 30
        )
        processReputationUpdate(updated, reason = "Store Deal Inspected (+30 XP)")
    }

    fun onDeckGameInspected(gameId: String) {
        val current = _gamerStats.value
        val updated = current.copy(
            deckGamesExplored = current.deckGamesExplored + 1,
            totalXp = current.totalXp + 30
        )
        processReputationUpdate(updated, reason = "Steam Deck Verified Game Explored (+30 XP)")
    }

    init {
        // Load initial catalog & stored profile
        _recommendedGames.value = repository.getInitialGames()
        _storeDeals.value = repository.getStoreDeals()

        viewModelScope.launch {
            repository.seedDemoAccountsIfEmpty()
            repository.getSavedProfile().collect { saved ->
                if (saved != null) {
                    _profile.value = saved
                }
            }
        }

        viewModelScope.launch {
            // Initialize default active account if not set
            repository.getAllAccountsFlow().collect { accounts ->
                if (_currentAccount.value == null && accounts.isNotEmpty()) {
                    val primary = accounts.first()
                    _currentAccount.value = primary
                    loadAccountReputation(primary)
                }
            }
        }
    }


    fun sendMobileOtp(phone: String): String {
        val sanitizedPhone = phone.trim()
        val randomOtp = (100000..999999).random().toString()
        _currentOtpCode.value = randomOtp
        _otpSentPhone.value = sanitizedPhone
        _authError.value = null
        return randomOtp
    }

    fun verifyOtpAndCreateAccount(
        gamerTag: String,
        phone: String,
        inputOtp: String,
        platform: String = "PC (Steam)",
        favoriteGenre: String = "RPG",
        onSuccess: () -> Unit = {}
    ): Boolean {
        val expected = _currentOtpCode.value
        if (expected == null || inputOtp.trim() != expected.trim()) {
            _authError.value = "Invalid OTP code. Please check the 6-digit code sent to your phone."
            return false
        }
        val cleanTag = com.example.util.SecuritySanitizer.sanitizeGamerTag(gamerTag)
        if (cleanTag.isBlank()) {
            _authError.value = "Please choose a valid Gamer Tag (letters and numbers)."
            return false
        }
        val newAccount = com.example.data.local.UserAccountEntity(
            gamerTag = cleanTag,
            mobileNumber = phone.trim(),
            email = "$cleanTag@steamcommunity.com",
            authProvider = "PHONE_OTP",
            displayName = cleanTag,
            avatarUrl = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=200",
            primaryPlatform = platform,
            favoriteGenre = favoriteGenre,
            steamLevel = 1,
            isVerified = true
        )
        viewModelScope.launch {
            repository.registerAccount(newAccount)
            _currentAccount.value = newAccount
            loadAccountReputation(newAccount)
            _profile.value = _profile.value.copy(
                gamerTag = cleanTag,
                primaryPlatform = platform,
                favoriteGenres = listOf(favoriteGenre),
                hasCompletedOnboarding = true
            )
            repository.saveProfile(_profile.value)
            _authError.value = null
            _welcomeGamerEvent.value = newAccount
            _isLoggedIn.value = true
            onSuccess()
        }
        return true
    }

    fun loginWithIdentifier(identifier: String, onSuccess: () -> Unit = {}): Boolean {
        val query = identifier.trim()
        if (query.isBlank()) {
            _authError.value = "Please enter your Gamer Tag, Mobile Number, or Email."
            return false
        }
        viewModelScope.launch {
            val account = repository.findAccount(query)
            if (account != null) {
                _currentAccount.value = account
                loadAccountReputation(account)
                _profile.value = _profile.value.copy(
                    gamerTag = account.gamerTag,
                    primaryPlatform = account.primaryPlatform,
                    hasCompletedOnboarding = true
                )
                repository.saveProfile(_profile.value)
                _authError.value = null
                _welcomeGamerEvent.value = account
                _isLoggedIn.value = true
                onSuccess()
            } else {
                _authError.value = "\"Gamer doesn't exists\", Signup to the App, GAMER!"
            }
        }
        return true
    }

    fun signupWithGoogle(
        email: String,
        displayName: String,
        gamerTag: String,
        platform: String = "PC (Steam)",
        onSuccess: () -> Unit = {}
    ) {
        val cleanTag = com.example.util.SecuritySanitizer.sanitizeGamerTag(gamerTag.ifBlank { displayName.replace(" ", "") })
        val account = com.example.data.local.UserAccountEntity(
            gamerTag = cleanTag,
            email = email.trim(),
            displayName = displayName.trim(),
            authProvider = "GOOGLE",
            avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
            primaryPlatform = platform,
            steamLevel = 10,
            xp = 9500,
            isVerified = true
        )
        viewModelScope.launch {
            repository.registerAccount(account)
            _currentAccount.value = account
            loadAccountReputation(account)
            _profile.value = _profile.value.copy(
                gamerTag = cleanTag,
                primaryPlatform = platform,
                hasCompletedOnboarding = true
            )
            repository.saveProfile(_profile.value)
            _authError.value = null
            _welcomeGamerEvent.value = account
            _isLoggedIn.value = true
            onSuccess()
        }
    }


    fun signupManual(
        gamerTag: String,
        email: String,
        mobile: String,
        platform: String = "PC (Steam)",
        favoriteGenre: String = "RPG",
        onSuccess: () -> Unit = {}
    ) {
        val cleanTag = com.example.util.SecuritySanitizer.sanitizeGamerTag(gamerTag)
        if (cleanTag.isBlank()) {
            _authError.value = "Please choose a valid Gamer Tag (letters and numbers)."
            return
        }
        viewModelScope.launch {
            val existing = repository.getAccountByGamerTag(cleanTag)
            if (existing != null) {
                _authError.value = "Gamer Tag '$cleanTag' is already taken. Please choose another or Login."
                return@launch
            }
            val account = com.example.data.local.UserAccountEntity(
                gamerTag = cleanTag,
                email = email.trim(),
                mobileNumber = mobile.trim(),
                authProvider = "MANUAL",
                displayName = cleanTag,
                avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=200",
                primaryPlatform = platform,
                favoriteGenre = favoriteGenre,
                steamLevel = 5,
                isVerified = true
            )
            repository.registerAccount(account)
            _currentAccount.value = account
            loadAccountReputation(account)
            _profile.value = _profile.value.copy(
                gamerTag = cleanTag,
                primaryPlatform = platform,
                favoriteGenres = listOf(favoriteGenre),
                hasCompletedOnboarding = true
            )
            repository.saveProfile(_profile.value)
            _authError.value = null
            _welcomeGamerEvent.value = account
            _isLoggedIn.value = true
            onSuccess()
        }
    }

    fun dismissWelcomeAnimation() {
        _welcomeGamerEvent.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun logoutGamer() {
        _currentAccount.value = null
        _isLoggedIn.value = false
        _welcomeGamerEvent.value = null
        _authError.value = null
    }

    fun selectGameForDetail(game: GameItem?) {
        _selectedGameForDetail.value = game
    }

    fun updateProfile(newProfile: GamingDnaProfile) {
        val sanitized = newProfile.copy(
            gamerTag = com.example.util.SecuritySanitizer.sanitizeGamerTag(newProfile.gamerTag),
            playstyle = com.example.util.SecuritySanitizer.sanitizeTextInput(newProfile.playstyle, 60),
            favoriteGenres = newProfile.favoriteGenres.map {
                com.example.util.SecuritySanitizer.sanitizeTextInput(it, 30)
            }
        )
        _profile.value = sanitized
        viewModelScope.launch {
            repository.saveProfile(sanitized)
        }
    }

    fun completeOnboarding() {
        val updated = _profile.value.copy(hasCompletedOnboarding = true)
        updateProfile(updated)
    }

    fun restartOnboarding() {
        val updated = _profile.value.copy(hasCompletedOnboarding = false)
        updateProfile(updated)
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearDatabase()
            wishlistRepository.clearWishlist()
            val resetProfile = GamingDnaProfile()
            _profile.value = resetProfile
            _recommendedGames.value = repository.getInitialGames()
        }
    }

    fun updateStat(statName: String, value: Float) {
        val currentStats = _profile.value.stats.toMutableMap()
        currentStats[statName] = value.coerceIn(0.1f, 1.0f)
        val updated = _profile.value.copy(stats = currentStats)
        updateProfile(updated)
    }

    fun toggleGenre(genre: String) {
        val current = _profile.value.favoriteGenres.toMutableList()
        val cleanGenre = com.example.util.SecuritySanitizer.sanitizeTextInput(genre, 30)
        if (current.contains(cleanGenre)) {
            if (current.size > 1) current.remove(cleanGenre)
        } else {
            current.add(cleanGenre)
        }
        updateProfile(_profile.value.copy(favoriteGenres = current))
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = com.example.util.SecuritySanitizer.sanitizeSearchQuery(query)
    }

    fun setPlatformFilter(filter: String) {
        _selectedPlatformFilter.value = filter
    }

    fun toggleWatchlist(game: GameItem, targetPrice: Double? = null) {
        toggleWishlist(game, targetPrice)
    }

    fun toggleWishlist(game: GameItem, targetPrice: Double? = null) {
        val wasWishlisted = wishlistGameIds.value.contains(game.id)
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(game, targetPrice)
            repository.toggleWatchlist(game, targetPrice)

            if (!wasWishlisted) {
                // Award XP and increment stats for adding to wishlist
                val current = _gamerStats.value
                val updated = current.copy(
                    wishlistCount = current.wishlistCount + 1,
                    atlDealsSniped = if (game.isAllTimeLow) current.atlDealsSniped + 1 else current.atlDealsSniped,
                    totalXp = current.totalXp + 60
                )
                processReputationUpdate(
                    updated,
                    reason = if (game.isAllTimeLow) "All-Time Low Game Tracked! (+60 XP)" else "Game Added to Wishlist Radar (+60 XP)"
                )
            }
        }
    }

    fun updateWishlistTargetPrice(gameId: String, targetPrice: Double) {
        viewModelScope.launch {
            wishlistRepository.updateTargetAlertPrice(gameId, targetPrice)
            onPriceAlertConfigured(gameId, targetPrice)
        }
    }


    fun updateWishlistNote(gameId: String, note: String) {
        viewModelScope.launch {
            val sanitized = com.example.util.SecuritySanitizer.sanitizeTextInput(note, 120)
            wishlistRepository.updateNote(gameId, sanitized)
        }
    }

    fun removeFromWishlist(gameId: String) {
        viewModelScope.launch {
            wishlistRepository.removeFromWishlist(gameId)
            repository.removeFromWatchlist(gameId)
        }
    }

    fun toggleFavorite(game: GameItem) {
        val wasFavorite = favoriteGameIds.value.contains(game.id)
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(game)
            if (!wasFavorite) {
                val current = _gamerStats.value
                val updated = current.copy(
                    totalXp = current.totalXp + 50
                )
                processReputationUpdate(
                    updated,
                    reason = "Saved '${game.title}' to Favorites for Quick Access! (+50 XP)"
                )
            }
        }
    }

    fun saveFavorite(
        game: GameItem,
        isPinned: Boolean = true,
        userNotes: String = "",
        targetAlert: Double = 0.0
    ) {
        viewModelScope.launch {
            favoriteRepository.saveFavorite(
                game = game,
                isPinned = isPinned,
                userNotes = userNotes,
                targetAlert = targetAlert
            )
            val current = _gamerStats.value
            val updated = current.copy(
                totalXp = current.totalXp + 50
            )
            processReputationUpdate(
                updated,
                reason = "Pinned '${game.title}' to Quick Access! (+50 XP)"
            )
        }
    }

    fun removeFavorite(gameId: String) {
        viewModelScope.launch {
            favoriteRepository.removeFavorite(gameId)
        }
    }

    fun togglePinQuickAccess(gameId: String, isPinned: Boolean) {
        viewModelScope.launch {
            favoriteRepository.togglePinStatus(gameId, isPinned)
        }
    }

    fun updateFavoriteNotes(gameId: String, notes: String) {
        viewModelScope.launch {
            val sanitized = com.example.util.SecuritySanitizer.sanitizeTextInput(notes, 120)
            favoriteRepository.updateUserNotes(gameId, sanitized)
        }
    }

    fun updateFavoriteTargetPrice(gameId: String, targetPrice: Double) {
        viewModelScope.launch {
            favoriteRepository.updateTargetAlertPrice(gameId, targetPrice)
            onPriceAlertConfigured(gameId, targetPrice)
        }
    }

    fun isGameFavorite(gameId: String): Boolean {
        return favoriteGameIds.value.contains(gameId)
    }


    fun scanWishlistPrices(onCompleted: ((Int) -> Unit)? = null) {
        viewModelScope.launch {
            _isScanningPrices.value = true
            try {
                val drops = WishlistPriceMonitor.checkWishlistPriceDrops(getApplication())
                _lastScanMessage.value = if (drops.isNotEmpty()) {
                    "Dispatched ${drops.size} price drop alert(s) via Push Notification!"
                } else {
                    "Wishlist scan complete: All favorited games verified at latest prices."
                }
                onCompleted?.invoke(drops.size)
            } catch (e: Exception) {
                Log.e(TAG, "Error scanning wishlist prices", e)
                _lastScanMessage.value = "Price scan failed: ${e.localizedMessage}"
            } finally {
                _isScanningPrices.value = false
            }
        }
    }

    fun simulatePriceDropAlert(targetGameId: String? = null, onCompleted: ((PriceDropEvent?) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val event = WishlistPriceMonitor.simulatePriceDropForTest(getApplication(), targetGameId)
                if (event != null) {
                    _lastScanMessage.value = "🔥 Alert sent: ${event.title} price dropped to $${String.format("%.2f", event.newPrice)}!"
                } else {
                    _lastScanMessage.value = "Add games to your wishlist first to simulate price drops."
                }
                onCompleted?.invoke(event)
            } catch (e: Exception) {
                Log.e(TAG, "Error simulating price drop alert", e)
                _lastScanMessage.value = "Simulation failed: ${e.localizedMessage}"
            }
        }
    }

    fun runAiDnaAnalysis(customNotes: String = "") {
        viewModelScope.launch {
            _aiAnalysisState.value = AiAnalysisState.Loading
            try {
                val (updatedProfile, recs) = aiService.analyzeAndRecommend(_profile.value, customNotes)
                _profile.value = updatedProfile
                repository.saveProfile(updatedProfile)
                if (recs.isNotEmpty()) {
                    _recommendedGames.value = recs
                }
                _aiAnalysisState.value = AiAnalysisState.Success(
                    "GamingDNA recalibrated: Archetype assigned [${updatedProfile.archetype}] with ${recs.size} customized PC & PlayStation titles!"
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Analysis timed out", e)
                _aiAnalysisState.value = AiAnalysisState.Error("DNA Neural Synthesis timed out after 60s. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Analysis failed", e)
                _aiAnalysisState.value = AiAnalysisState.Error(
                    e.localizedMessage ?: "Neural Analysis failed to complete."
                )
            }
        }
    }

    fun sendAiChatMessage(userMessage: String, isAudioTranscribed: Boolean = false) {
        if (userMessage.isBlank()) return
        val currentList = _aiChatMessages.value.toMutableList()
        currentList.add(AiChatMessage(isFromUser = true, text = userMessage, isAudioTranscribed = isAudioTranscribed))
        _aiChatMessages.value = currentList
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                val result = aiService.chatWithConcierge(userMessage, _profile.value)
                val updated = _aiChatMessages.value.toMutableList()
                updated.add(
                    AiChatMessage(
                        isFromUser = false,
                        text = result.text,
                        searchQueries = result.searchQueries,
                        sources = result.sources
                    )
                )
                _aiChatMessages.value = updated
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                val updated = _aiChatMessages.value.toMutableList()
                updated.add(
                    AiChatMessage(
                        isFromUser = false,
                        text = "Neural uplink failed: ${e.localizedMessage ?: "Unknown network interruption"}"
                    )
                )
                _aiChatMessages.value = updated
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun transcribeAudio(file: java.io.File, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _isAudioTranscribing.value = true
            _transcriptionError.value = null
            try {
                val bytes = file.readBytes()
                val text = aiService.transcribeAudio(bytes, "audio/mp4")
                if (text.isNotBlank()) {
                    onResult(text)
                } else {
                    _transcriptionError.value = "No clear speech detected. Please speak closer to the mic."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Transcription timeout", e)
                _transcriptionError.value = "Transcription timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Transcription failed", e)
                _transcriptionError.value = "Transcription failed: ${e.localizedMessage ?: "Audio error"}"
            } finally {
                _isAudioTranscribing.value = false
                try {
                    file.delete()
                } catch (_: Exception) {}
            }
        }
    }

    fun clearTranscriptionError() {
        _transcriptionError.value = null
    }
}
