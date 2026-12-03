package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for managing saved Favorite Games in Room.
 * Provides reactive Flow observers and suspend functions for fast local querying,
 * quick-access filtering, and real-time price tracking.
 */
@Dao
interface FavoriteGameDao {

    @Query("SELECT * FROM favorite_games ORDER BY isPinnedForQuickAccess DESC, savedAtTimestamp DESC")
    fun getAllFavoritesFlow(): Flow<List<FavoriteGameEntity>>

    @Query("SELECT * FROM favorite_games ORDER BY isPinnedForQuickAccess DESC, savedAtTimestamp DESC")
    suspend fun getAllFavorites(): List<FavoriteGameEntity>

    @Query("SELECT * FROM favorite_games WHERE isPinnedForQuickAccess = 1 ORDER BY savedAtTimestamp DESC")
    fun getQuickAccessFavoritesFlow(): Flow<List<FavoriteGameEntity>>

    @Query("SELECT * FROM favorite_games WHERE id = :id LIMIT 1")
    suspend fun getFavoriteById(id: String): FavoriteGameEntity?

    @Query("SELECT * FROM favorite_games WHERE id = :id LIMIT 1")
    fun getFavoriteByIdFlow(id: String): Flow<FavoriteGameEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_games WHERE id = :id)")
    suspend fun isFavorite(id: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_games WHERE id = :id)")
    fun isFavoriteFlow(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(game: FavoriteGameEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(games: List<FavoriteGameEntity>)

    @Delete
    suspend fun deleteFavorite(game: FavoriteGameEntity)

    @Query("DELETE FROM favorite_games WHERE id = :id")
    suspend fun deleteFavoriteById(id: String)

    @Query("UPDATE favorite_games SET isPinnedForQuickAccess = :isPinned WHERE id = :id")
    suspend fun updatePinStatus(id: String, isPinned: Boolean)

    @Query("UPDATE favorite_games SET currentPrice = :currentPrice, discountPercent = :discountPercent, isAllTimeLow = :isAllTimeLow, lastTrackedPrice = :currentPrice, lastTrackedTimestamp = :lastTrackedTimestamp WHERE id = :id")
    suspend fun updatePriceTracking(
        id: String,
        currentPrice: Double,
        discountPercent: Int,
        isAllTimeLow: Boolean,
        lastTrackedTimestamp: Long = System.currentTimeMillis()
    )

    @Query("UPDATE favorite_games SET userNotes = :notes WHERE id = :id")
    suspend fun updateUserNotes(id: String, notes: String)

    @Query("UPDATE favorite_games SET targetPriceAlert = :targetPrice WHERE id = :id")
    suspend fun updateTargetAlertPrice(id: String, targetPrice: Double)

    @Query("SELECT COUNT(*) FROM favorite_games")
    fun getFavoritesCountFlow(): Flow<Int>

    @Query("DELETE FROM favorite_games")
    suspend fun clearAllFavorites()
}
