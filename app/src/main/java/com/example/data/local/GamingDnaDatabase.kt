package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "watchlist_games")
data class WatchlistGameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val currentPrice: Double,
    val originalPrice: Double,
    val targetAlertPrice: Double,
    val steamUrl: String,
    val psStoreUrl: String,
    val bannerUrl: String,
    val isAllTimeLow: Boolean,
    val addedAtTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "gaming_dna_profile")
data class DnaProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gamerTag: String,
    val archetype: String,
    val description: String,
    val primaryPlatform: String,
    val reflexes: Float,
    val strategy: Float,
    val narrative: Float,
    val grinding: Float,
    val creativity: Float,
    val competition: Float,
    val favoriteGenresJson: String,
    val playstyle: String,
    val budgetPreference: String,
    val hoursPerWeek: Int,
    val hasCompletedOnboarding: Boolean = false
)

@Dao
interface GamingDnaDao {
    @Query("SELECT * FROM watchlist_games ORDER BY addedAtTimestamp DESC")
    fun getAllWatchlist(): Flow<List<WatchlistGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(game: WatchlistGameEntity)

    @Query("DELETE FROM watchlist_games WHERE id = :gameId")
    suspend fun removeFromWatchlist(gameId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist_games WHERE id = :gameId)")
    suspend fun isGameInWatchlist(gameId: String): Boolean

    @Query("SELECT * FROM gaming_dna_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<DnaProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: DnaProfileEntity)

    @Query("DELETE FROM watchlist_games")
    suspend fun clearWatchlist()

    @Query("DELETE FROM gaming_dna_profile")
    suspend fun clearProfile()
}

@Database(
    entities = [
        WishlistItemEntity::class,
        WatchlistGameEntity::class,
        DnaProfileEntity::class,
        UserAccountEntity::class,
        FavoriteGameEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class GamingDnaDatabase : RoomDatabase() {
    abstract fun dao(): GamingDnaDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun favoriteGameDao(): FavoriteGameDao

    companion object {
        @Volatile
        private var INSTANCE: GamingDnaDatabase? = null

        fun getInstance(context: Context): GamingDnaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GamingDnaDatabase::class.java,
                    "gaming_dna.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
