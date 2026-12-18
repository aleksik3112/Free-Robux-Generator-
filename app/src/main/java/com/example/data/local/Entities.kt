package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val pointsBalance: Int = 0,
    val lifetimeEarned: Int = 0,
    val streakDays: Int = 0,
    val lastCheckInDate: String = "",
    val lastDailyQuizDate: String = "",
    val lastWheelSpinDate: String = "",
    val dailyGamePointsEarned: Int = 0,
    val dailyGamePointsDate: String = "",
    val gamesPlayedToday: Int = 0,
    val quizzesCompletedTotal: Int = 0,
    val equippedAccent: String = "emerald",
    val equippedTitle: String = "Rookie Explorer",
    val hasCrownBadge: Boolean = false,
    val hasAvatarFrame: Boolean = false,
)

@Entity(tableName = "point_transactions")
data class PointTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "CHECK_IN", "QUIZ", "ARCADE", "WHEEL", "REWARD"
    val delta: Int,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "game_scores")
data class GameScore(
    @PrimaryKey val gameId: String, // "gem_catch", "block_match"
    val bestScore: Int = 0,
    val totalPlays: Int = 0,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "unlocked_rewards")
data class UnlockedReward(
    @PrimaryKey val rewardId: String,
    val unlockedAtMs: Long = System.currentTimeMillis(),
)
