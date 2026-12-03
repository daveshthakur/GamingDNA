package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a registered Gamer account in the local Room database.
 * Supports Phone+OTP verification, Google authentication, and manual registration.
 */
@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey
    val gamerTag: String,
    val mobileNumber: String = "",
    val email: String = "",
    val authProvider: String = "MANUAL", // "PHONE_OTP", "GOOGLE", "MANUAL"
    val displayName: String = "",
    val avatarUrl: String = "",
    val primaryPlatform: String = "PC (Steam)",
    val favoriteGenre: String = "RPG",
    val steamLevel: Int = 1,
    val xp: Int = 0,
    val unlockedBadgesJson: String = "{}",
    val statsJson: String = "{}",
    val isVerified: Boolean = true,
    val createdTimestamp: Long = System.currentTimeMillis()
)

