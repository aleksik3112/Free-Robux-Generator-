package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BloxDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfile?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfile)

    @Query("SELECT * FROM point_transactions ORDER BY timestampMs DESC LIMIT 50")
    fun observeTransactions(): Flow<List<PointTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: PointTransaction)

    @Query("SELECT * FROM game_scores")
    fun observeGameScores(): Flow<List<GameScore>>

    @Query("SELECT * FROM game_scores WHERE gameId = :gameId")
    suspend fun getGameScoreOnce(gameId: String): GameScore?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameScore(score: GameScore)

    @Query("SELECT * FROM unlocked_rewards")
    fun observeUnlockedRewards(): Flow<List<UnlockedReward>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlockedReward(reward: UnlockedReward)

    @Query("DELETE FROM point_transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM game_scores")
    suspend fun clearGameScores()

    @Query("DELETE FROM unlocked_rewards")
    suspend fun clearUnlockedRewards()

    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()
}
