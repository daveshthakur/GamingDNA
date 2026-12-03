package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {

    @Query("SELECT * FROM user_accounts WHERE LOWER(gamerTag) = LOWER(:identifier) OR mobileNumber = :identifier OR LOWER(email) = LOWER(:identifier) LIMIT 1")
    suspend fun findAccount(identifier: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE LOWER(gamerTag) = LOWER(:gamerTag) LIMIT 1")
    suspend fun getAccountByGamerTag(gamerTag: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE mobileNumber = :phone LIMIT 1")
    suspend fun getAccountByPhone(phone: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccountEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM user_accounts WHERE LOWER(gamerTag) = LOWER(:gamerTag))")
    suspend fun gamerExists(gamerTag: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: UserAccountEntity)

    @Query("UPDATE user_accounts SET xp = :xp, steamLevel = :level, unlockedBadgesJson = :badgesJson, statsJson = :statsJson WHERE LOWER(gamerTag) = LOWER(:gamerTag)")
    suspend fun updateGamerProgress(gamerTag: String, xp: Int, level: Int, badgesJson: String, statsJson: String)

    @Query("SELECT * FROM user_accounts ORDER BY createdTimestamp DESC")
    fun getAllAccountsFlow(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts ORDER BY createdTimestamp DESC")
    suspend fun getAllAccounts(): List<UserAccountEntity>

    @Query("DELETE FROM user_accounts WHERE LOWER(gamerTag) = LOWER(:gamerTag)")
    suspend fun deleteAccount(gamerTag: String)

    @Query("DELETE FROM user_accounts")
    suspend fun clearAccounts()
}
