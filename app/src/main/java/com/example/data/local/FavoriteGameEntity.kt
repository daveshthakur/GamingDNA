package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local Room Database Entity representing a user's saved Favorite Game.
 * Enables instant one-tap quick access, pinned launch shelf, and price drop tracking.
 */
@Entity(tableName = "favorite_games")
data class FavoriteGameEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val bannerUrl: String,
    val currentPrice: Double,
    val originalPrice: Double,
    val discountPercent: Int = 0,
    val metacriticScore: Int = 85,
    val genre: String = "Action / RPG",
    val platforms: String = "PC & PlayStation",
    val steamUrl: String = "",
    val psStoreUrl: String = "",
    val isDeckVerified: Boolean = true,
    val isAllTimeLow: Boolean = false,
    val isPinnedForQuickAccess: Boolean = true,
    val userNotes: String = "",
    val targetPriceAlert: Double = 0.0,
    val lastTrackedPrice: Double = currentPrice,
    val lastTrackedTimestamp: Long = System.currentTimeMillis(),
    val savedAtTimestamp: Long = System.currentTimeMillis()
)
