package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {

    @Query("SELECT * FROM wishlist_items ORDER BY addedAtTimestamp DESC")
    fun getAllWishlistFlow(): Flow<List<WishlistItemEntity>>

    @Query("SELECT * FROM wishlist_items ORDER BY addedAtTimestamp DESC")
    suspend fun getAllWishlist(): List<WishlistItemEntity>

    @Query("SELECT * FROM wishlist_items WHERE id = :id LIMIT 1")
    suspend fun getWishlistItemById(id: String): WishlistItemEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE id = :id)")
    fun isWishlistedFlow(id: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE id = :id)")
    suspend fun isWishlisted(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(item: WishlistItemEntity)

    @Query("DELETE FROM wishlist_items WHERE id = :id")
    suspend fun deleteWishlistById(id: String)

    @Query("UPDATE wishlist_items SET targetAlertPrice = :targetPrice WHERE id = :id")
    suspend fun updateTargetPrice(id: String, targetPrice: Double)

    @Query("UPDATE wishlist_items SET note = :note WHERE id = :id")
    suspend fun updateNote(id: String, note: String)

    @Query("DELETE FROM wishlist_items")
    suspend fun clearWishlist()
}
