package com.example.data.repository

import android.content.Context
import com.example.data.local.FavoriteGameDao
import com.example.data.local.FavoriteGameEntity
import com.example.data.local.GamingDnaDatabase
import com.example.data.model.GameItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository pattern implementation for Favorite Games.
 * Decouples the UI and ViewModel from direct Room DAO calls per Android Architecture guidelines.
 */
class FavoriteGameRepository(
    private val favoriteGameDao: FavoriteGameDao
) {
    companion object {
        @Volatile
        private var instance: FavoriteGameRepository? = null

        fun getInstance(context: Context): FavoriteGameRepository {
            return instance ?: synchronized(this) {
                instance ?: run {
                    val db = GamingDnaDatabase.getInstance(context)
                    FavoriteGameRepository(db.favoriteGameDao()).also { instance = it }
                }
            }
        }
    }

    val allFavoritesFlow: Flow<List<FavoriteGameEntity>> = favoriteGameDao.getAllFavoritesFlow()

    val quickAccessFavoritesFlow: Flow<List<FavoriteGameEntity>> = favoriteGameDao.getQuickAccessFavoritesFlow()

    val favoritesCountFlow: Flow<Int> = favoriteGameDao.getFavoritesCountFlow()

    suspend fun getAllFavorites(): List<FavoriteGameEntity> = favoriteGameDao.getAllFavorites()

    suspend fun getFavoriteById(id: String): FavoriteGameEntity? = favoriteGameDao.getFavoriteById(id)

    fun getFavoriteByIdFlow(id: String): Flow<FavoriteGameEntity?> = favoriteGameDao.getFavoriteByIdFlow(id)

    suspend fun isFavorite(id: String): Boolean = favoriteGameDao.isFavorite(id)

    fun isFavoriteFlow(id: String): Flow<Boolean> = favoriteGameDao.isFavoriteFlow(id)

    suspend fun saveFavorite(
        game: GameItem,
        isPinned: Boolean = true,
        userNotes: String = "",
        targetAlert: Double = 0.0
    ) {
        val entity = FavoriteGameEntity(
            id = game.id,
            title = game.title,
            bannerUrl = game.bannerUrl,
            currentPrice = game.currentPrice,
            originalPrice = game.originalPrice,
            discountPercent = game.discountPercent,
            metacriticScore = game.metacriticScore,
            genre = game.genres.joinToString(", "),
            platforms = game.platforms.joinToString(", "),
            steamUrl = game.steamUrl,
            psStoreUrl = game.psStoreUrl,
            isDeckVerified = game.platforms.any { it.contains("Steam", ignoreCase = true) },
            isAllTimeLow = game.isAllTimeLow,
            isPinnedForQuickAccess = isPinned,
            userNotes = userNotes,
            targetPriceAlert = if (targetAlert > 0.0) targetAlert else (game.prediction.expectedLowestPrice.takeIf { it > 0 } ?: (game.currentPrice * 0.8)),
            lastTrackedPrice = game.currentPrice,
            lastTrackedTimestamp = System.currentTimeMillis(),
            savedAtTimestamp = System.currentTimeMillis()
        )
        favoriteGameDao.insertFavorite(entity)
    }

    suspend fun saveFavoriteEntity(entity: FavoriteGameEntity) {
        favoriteGameDao.insertFavorite(entity)
    }

    suspend fun removeFavorite(id: String) {
        favoriteGameDao.deleteFavoriteById(id)
    }

    suspend fun toggleFavorite(game: GameItem): Boolean {
        val exists = favoriteGameDao.isFavorite(game.id)
        if (exists) {
            favoriteGameDao.deleteFavoriteById(game.id)
            return false
        } else {
            saveFavorite(game)
            return true
        }
    }

    suspend fun togglePinStatus(id: String, isPinned: Boolean) {
        favoriteGameDao.updatePinStatus(id, isPinned)
    }

    suspend fun updatePriceTracking(
        id: String,
        currentPrice: Double,
        discountPercent: Int,
        isAllTimeLow: Boolean
    ) {
        favoriteGameDao.updatePriceTracking(
            id = id,
            currentPrice = currentPrice,
            discountPercent = discountPercent,
            isAllTimeLow = isAllTimeLow,
            lastTrackedTimestamp = System.currentTimeMillis()
        )
    }

    suspend fun updateUserNotes(id: String, notes: String) {
        favoriteGameDao.updateUserNotes(id, notes)
    }

    suspend fun updateTargetAlertPrice(id: String, targetPrice: Double) {
        favoriteGameDao.updateTargetAlertPrice(id, targetPrice)
    }

    suspend fun clearAllFavorites() {
        favoriteGameDao.clearAllFavorites()
    }
}
