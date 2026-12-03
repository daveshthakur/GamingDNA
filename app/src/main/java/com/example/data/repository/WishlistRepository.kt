package com.example.data.repository

import android.content.Context
import androidx.room.Room
import com.example.data.local.GamingDnaDatabase
import com.example.data.local.WishlistDao
import com.example.data.local.WishlistItemEntity
import com.example.data.model.GameItem
import kotlinx.coroutines.flow.Flow

class WishlistRepository(
    private val wishlistDao: WishlistDao
) {
    companion object {
        @Volatile
        private var instance: WishlistRepository? = null

        fun getInstance(context: Context): WishlistRepository {
            return instance ?: synchronized(this) {
                instance ?: run {
                    val db = GamingDnaDatabase.getInstance(context)
                    WishlistRepository(db.wishlistDao()).also { instance = it }
                }
            }
        }
    }

    val wishlistFlow: Flow<List<WishlistItemEntity>> = wishlistDao.getAllWishlistFlow()

    suspend fun getAllWishlist(): List<WishlistItemEntity> = wishlistDao.getAllWishlist()

    suspend fun isWishlisted(gameId: String): Boolean = wishlistDao.isWishlisted(gameId)

    fun isWishlistedFlow(gameId: String): Flow<Boolean> = wishlistDao.isWishlistedFlow(gameId)

    suspend fun addToWishlist(game: GameItem, targetPrice: Double? = null, note: String = "") {
        val target = targetPrice ?: (game.prediction.expectedLowestPrice.takeIf { it > 0 } ?: (game.currentPrice * 0.8))
        val entity = WishlistItemEntity(
            id = game.id,
            title = game.title,
            bannerUrl = game.bannerUrl,
            currentPrice = game.currentPrice,
            originalPrice = game.originalPrice,
            discountPercent = game.discountPercent,
            lowestPrice = game.prediction.expectedLowestPrice,
            targetAlertPrice = target,
            steamUrl = game.steamUrl,
            psStoreUrl = game.psStoreUrl,
            platforms = game.platforms.joinToString(", "),
            note = note,
            isAllTimeLow = game.isAllTimeLow,
            addedAtTimestamp = System.currentTimeMillis()
        )
        wishlistDao.insertWishlist(entity)
    }

    suspend fun removeFromWishlist(gameId: String) {
        wishlistDao.deleteWishlistById(gameId)
    }

    suspend fun toggleWishlist(game: GameItem, targetPrice: Double? = null) {
        if (wishlistDao.isWishlisted(game.id)) {
            wishlistDao.deleteWishlistById(game.id)
        } else {
            addToWishlist(game, targetPrice)
        }
    }

    suspend fun updateTargetAlertPrice(gameId: String, targetPrice: Double) {
        wishlistDao.updateTargetPrice(gameId, targetPrice)
    }

    suspend fun updateNote(gameId: String, note: String) {
        wishlistDao.updateNote(gameId, note)
    }

    suspend fun clearWishlist() {
        wishlistDao.clearWishlist()
    }
}
