package com.example.data

import com.example.data.local.BloxDao
import com.example.data.local.GameScore
import com.example.data.local.PlayerProfile
import com.example.data.local.PointTransaction
import com.example.data.local.UnlockedReward
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BloxRepository(private val dao: BloxDao) {

    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    fun daySeed(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    val profile: Flow<PlayerProfile> = dao.observeProfile().map { it ?: PlayerProfile() }
    val transactions: Flow<List<PointTransaction>> = dao.observeTransactions()
    val gameScores: Flow<List<GameScore>> = dao.observeGameScores()
    val unlockedRewards: Flow<List<UnlockedReward>> = dao.observeUnlockedRewards()

    private suspend fun getOrCreateProfile(): PlayerProfile {
        val existing = dao.getProfileOnce()
        if (existing != null) return existing
        val created = PlayerProfile()
        dao.upsertProfile(created)
        return created
    }

    suspend fun claimDailyCheckIn(): Int {
        val today = todayKey()
        val profile = getOrCreateProfile()
        if (profile.lastCheckInDate == today) return 0

        val newStreak = if (profile.lastCheckInDate == yesterdayKey()) {
            profile.streakDays + 1
        } else {
            1
        }
        val streakBonus = ((newStreak - 1).coerceAtMost(7)) * 10
        val reward = ContentCatalog.DAILY_CHECK_IN_BASE + streakBonus

        dao.upsertProfile(
            profile.copy(
                pointsBalance = profile.pointsBalance + reward,
                lifetimeEarned = profile.lifetimeEarned + reward,
                streakDays = newStreak,
                lastCheckInDate = today,
            ),
        )
        dao.insertTransaction(
            PointTransaction(
                title = "Daily Check-In (Day $newStreak)",
                category = "CHECK_IN",
                delta = reward,
            ),
        )
        return reward
    }

    suspend fun completeQuiz(
        topic: QuizTopic,
        correctCount: Int,
        totalQuestions: Int,
    ): Int {
        val today = todayKey()
        val profile = getOrCreateProfile()
        val accuracy = if (totalQuestions > 0) correctCount.toFloat() / totalQuestions else 0f

        val isDailyBonus = topic == QuizTopic.DAILY && profile.lastDailyQuizDate != today
        val earned = when {
            isDailyBonus -> {
                val base = (topic.rewardPoints * accuracy).toInt().coerceAtLeast(30)
                val streakBonus = (profile.streakDays.coerceAtMost(5)) * 10
                base + streakBonus
            }
            topic == QuizTopic.DAILY -> (40 * accuracy).toInt().coerceAtLeast(10)
            else -> (topic.rewardPoints * accuracy).toInt().coerceAtLeast(15)
        }

        val updated = profile.copy(
            pointsBalance = profile.pointsBalance + earned,
            lifetimeEarned = profile.lifetimeEarned + earned,
            lastDailyQuizDate = if (topic == QuizTopic.DAILY) today else profile.lastDailyQuizDate,
            quizzesCompletedTotal = profile.quizzesCompletedTotal + 1,
        )
        dao.upsertProfile(updated)
        val label = if (isDailyBonus) {
            "Daily Challenge ($correctCount/$totalQuestions)"
        } else {
            "${topic.title} ($correctCount/$totalQuestions)"
        }
        dao.insertTransaction(
            PointTransaction(
                title = label,
                category = "QUIZ",
                delta = earned,
            ),
        )
        return earned
    }

    suspend fun recordMiniGameResult(
        gameId: String,
        gameTitle: String,
        rawScore: Int,
        requestedPoints: Int,
        higherIsBetter: Boolean = true,
    ): Int {
        val today = todayKey()
        val profile = getOrCreateProfile()

        val earnedToday = if (profile.dailyGamePointsDate == today) profile.dailyGamePointsEarned else 0
        val gamesToday = if (profile.dailyGamePointsDate == today) profile.gamesPlayedToday else 0
        val remainingCap = (ContentCatalog.DAILY_GAME_POINTS_CAP - earnedToday).coerceAtLeast(0)
        val awarded = requestedPoints.coerceIn(0, remainingCap)

        val currentBest = dao.getGameScoreOnce(gameId)
        val newBest = when {
            currentBest == null -> rawScore
            higherIsBetter -> maxOf(currentBest.bestScore, rawScore)
            rawScore == 0 -> currentBest.bestScore
            currentBest.bestScore == 0 -> rawScore
            else -> minOf(currentBest.bestScore, rawScore)
        }
        dao.upsertGameScore(
            GameScore(
                gameId = gameId,
                bestScore = newBest,
                totalPlays = (currentBest?.totalPlays ?: 0) + 1,
            ),
        )

        dao.upsertProfile(
            profile.copy(
                pointsBalance = profile.pointsBalance + awarded,
                lifetimeEarned = profile.lifetimeEarned + awarded,
                dailyGamePointsEarned = earnedToday + awarded,
                dailyGamePointsDate = today,
                gamesPlayedToday = gamesToday + 1,
            ),
        )
        if (awarded > 0) {
            dao.insertTransaction(
                PointTransaction(
                    title = "$gameTitle (Score $rawScore)",
                    category = "ARCADE",
                    delta = awarded,
                ),
            )
        }
        return awarded
    }

    suspend fun claimWheelSpin(points: Int): Int {
        val today = todayKey()
        val profile = getOrCreateProfile()
        if (profile.lastWheelSpinDate == today) return 0

        dao.upsertProfile(
            profile.copy(
                pointsBalance = profile.pointsBalance + points,
                lifetimeEarned = profile.lifetimeEarned + points,
                lastWheelSpinDate = today,
            ),
        )
        dao.insertTransaction(
            PointTransaction(
                title = "Daily Bonus Wheel",
                category = "WHEEL",
                delta = points,
            ),
        )
        return points
    }

    suspend fun redeemReward(item: RewardItem): Boolean {
        val profile = getOrCreateProfile()
        if (profile.pointsBalance < item.cost) return false

        dao.insertUnlockedReward(UnlockedReward(rewardId = item.id))
        val updated = when (item.type) {
            RewardType.THEME_ACCENT -> profile.copy(
                pointsBalance = profile.pointsBalance - item.cost,
                equippedAccent = item.payload,
            )
            RewardType.BADGE -> profile.copy(
                pointsBalance = profile.pointsBalance - item.cost,
                hasCrownBadge = true,
            )
            RewardType.TITLE -> profile.copy(
                pointsBalance = profile.pointsBalance - item.cost,
                equippedTitle = item.payload,
            )
            RewardType.FRAME -> profile.copy(
                pointsBalance = profile.pointsBalance - item.cost,
                hasAvatarFrame = true,
            )
            RewardType.TROPHY -> profile.copy(
                pointsBalance = profile.pointsBalance - item.cost,
            )
        }
        dao.upsertProfile(updated)
        dao.insertTransaction(
            PointTransaction(
                title = "Unlocked: ${item.title}",
                category = "REWARD",
                delta = -item.cost,
            ),
        )
        return true
    }

    suspend fun equipAccent(accentId: String) {
        val profile = getOrCreateProfile()
        dao.upsertProfile(profile.copy(equippedAccent = accentId))
    }

    suspend fun equipTitle(title: String) {
        val profile = getOrCreateProfile()
        dao.upsertProfile(profile.copy(equippedTitle = title))
    }

    suspend fun resetAllProgress() {
        dao.clearTransactions()
        dao.clearGameScores()
        dao.clearUnlockedRewards()
        dao.clearProfile()
        dao.upsertProfile(PlayerProfile())
    }
}
