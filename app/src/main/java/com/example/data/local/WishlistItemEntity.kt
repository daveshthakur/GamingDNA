package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val bannerUrl: String,
    val currentPrice: Double,
    val originalPrice: Double,
    val discountPercent: Int,
    val lowestPrice: Double,
    val targetAlertPrice: Double,
    val steamUrl: String,
    val psStoreUrl: String,
    val platforms: String = "",
    val note: String = "",
    val isAllTimeLow: Boolean = false,
    val addedAtTimestamp: Long = System.currentTimeMillis()
)
