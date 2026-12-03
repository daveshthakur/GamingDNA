package com.example.service

import android.content.Context
import android.util.Log
import com.example.data.local.WishlistItemEntity
import com.example.data.repository.GameRepository
import com.example.data.repository.WishlistRepository
import com.example.notification.WishlistNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PriceDropEvent(
    val gameId: String,
    val title: String,
    val oldPrice: Double,
    val newPrice: Double,
    val discountPercent: Int,
    val targetAlertPrice: Double,
    val isAllTimeLow: Boolean
)

object WishlistPriceMonitor {

    private const val TAG = "WishlistPriceMonitor"

    /**
     * Checks all favorited games in the Room database against latest store prices.
     * Dispatches Push Notifications when a price drop occurs.
     * Updates Room database with the new discounted price.
     */
    suspend fun checkWishlistPriceDrops(context: Context): List<PriceDropEvent> = withContext(Dispatchers.IO) {
        val wishlistRepo = WishlistRepository.getInstance(context)
        val gameRepo = GameRepository(context)

        val wishlistedGames = wishlistRepo.getAllWishlist()
        if (wishlistedGames.isEmpty()) {
            Log.d(TAG, "Wishlist is empty. No price checks needed.")
            return@withContext emptyList()
        }

        val catalogGames = gameRepo.getInitialGames().associateBy { it.id }
        val priceDrops = mutableListOf<PriceDropEvent>()

        for (item in wishlistedGames) {
            val catalogGame = catalogGames[item.id] ?: continue
            val hasDropped = catalogGame.currentPrice < item.currentPrice
            val hitTargetThreshold = item.targetAlertPrice > 0 && catalogGame.currentPrice <= item.targetAlertPrice
            val newAllTimeLow = catalogGame.isAllTimeLow && !item.isAllTimeLow

            if (hasDropped || hitTargetThreshold || newAllTimeLow) {
                Log.i(TAG, "Price drop detected for ${item.title}: was ${item.currentPrice}, now ${catalogGame.currentPrice}")

                // Dispatch push notification
                WishlistNotificationHelper.sendPriceDropNotification(
                    context = context,
                    gameId = item.id,
                    gameTitle = item.title,
                    currentPrice = catalogGame.currentPrice,
                    previousPrice = item.currentPrice,
                    originalPrice = catalogGame.originalPrice,
                    discountPercent = catalogGame.discountPercent,
                    targetAlertPrice = item.targetAlertPrice,
                    storeUrl = catalogGame.steamUrl.ifBlank { catalogGame.psStoreUrl },
                    isAllTimeLow = catalogGame.isAllTimeLow
                )

                // Update Room database entity with new pricing
                val updatedEntity = item.copy(
                    currentPrice = catalogGame.currentPrice,
                    originalPrice = catalogGame.originalPrice,
                    discountPercent = catalogGame.discountPercent,
                    isAllTimeLow = catalogGame.isAllTimeLow || item.isAllTimeLow
                )
                val db = com.example.data.repository.WishlistRepository.getInstance(context)
                // Save updated record
                db.addToWishlist(catalogGame, item.targetAlertPrice, item.note)

                priceDrops.add(
                    PriceDropEvent(
                        gameId = item.id,
                        title = item.title,
                        oldPrice = item.currentPrice,
                        newPrice = catalogGame.currentPrice,
                        discountPercent = catalogGame.discountPercent,
                        targetAlertPrice = item.targetAlertPrice,
                        isAllTimeLow = catalogGame.isAllTimeLow
                    )
                )
            }
        }

        priceDrops
    }

    /**
     * Simulates a test price drop on a wishlisted item to verify push notifications and Room updates.
     */
    suspend fun simulatePriceDropForTest(context: Context, targetGameId: String? = null): PriceDropEvent? = withContext(Dispatchers.IO) {
        val wishlistRepo = WishlistRepository.getInstance(context)
        val wishlistedGames = wishlistRepo.getAllWishlist()
        if (wishlistedGames.isEmpty()) {
            return@withContext null
        }

        val targetItem = if (targetGameId != null) {
            wishlistedGames.find { it.id == targetGameId } ?: wishlistedGames.first()
        } else {
            wishlistedGames.first()
        }

        // Drop price by 25% or down to target
        val oldPrice = targetItem.currentPrice
        val droppedPrice = ((oldPrice * 0.70) * 100).toInt() / 100.0
        val newDiscount = minOf(90, targetItem.discountPercent + 25)

        WishlistNotificationHelper.sendPriceDropNotification(
            context = context,
            gameId = targetItem.id,
            gameTitle = targetItem.title,
            currentPrice = droppedPrice,
            previousPrice = oldPrice,
            originalPrice = targetItem.originalPrice,
            discountPercent = newDiscount,
            targetAlertPrice = targetItem.targetAlertPrice,
            storeUrl = targetItem.steamUrl.ifBlank { targetItem.psStoreUrl },
            isAllTimeLow = true
        )

        val updatedEntity = targetItem.copy(
            currentPrice = droppedPrice,
            discountPercent = newDiscount,
            isAllTimeLow = true
        )

        // Save in Room
        val db = com.example.data.repository.WishlistRepository.getInstance(context)
        db.addToWishlist(
            game = GameRepository(context).getInitialGames().find { it.id == targetItem.id }?.copy(
                currentPrice = droppedPrice,
                discountPercent = newDiscount,
                isAllTimeLow = true
            ) ?: return@withContext null,
            targetPrice = targetItem.targetAlertPrice,
            note = targetItem.note
        )

        PriceDropEvent(
            gameId = targetItem.id,
            title = targetItem.title,
            oldPrice = oldPrice,
            newPrice = droppedPrice,
            discountPercent = newDiscount,
            targetAlertPrice = targetItem.targetAlertPrice,
            isAllTimeLow = true
        )
    }
}
