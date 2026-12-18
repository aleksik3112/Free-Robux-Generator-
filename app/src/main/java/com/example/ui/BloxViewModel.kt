package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BloxRepository
import com.example.data.ContentCatalog
import com.example.data.QuizQuestion
import com.example.data.QuizTopic
import com.example.data.RewardItem
import com.example.data.local.GameScore
import com.example.data.local.PlayerProfile
import com.example.data.local.PointTransaction
import com.example.ui.theme.AccentTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    QUIZZES,
    ARCADE,
    VAULT,
}

enum class ActiveGame {
    NONE,
    GEM_CATCH,
    BLOCK_MATCH,
}

data class QuizSessionState(
    val topic: QuizTopic,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val correctCount: Int = 0,
    val isFinished: Boolean = false,
    val earnedPoints: Int = 0,
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
}

data class MainUiState(
    val profile: PlayerProfile = PlayerProfile(),
    val transactions: List<PointTransaction> = emptyList(),
    val gameScores: Map<String, GameScore> = emptyMap(),
    val unlockedRewardIds: Set<String> = emptySet(),
    val todayKey: String = "",
) {
    val isCheckInClaimedToday: Boolean get() = profile.lastCheckInDate == todayKey
    val isDailyQuizDoneToday: Boolean get() = profile.lastDailyQuizDate == todayKey
    val isWheelSpunToday: Boolean get() = profile.lastWheelSpinDate == todayKey
    val gamePointsToday: Int
        get() = if (profile.dailyGamePointsDate == todayKey) profile.dailyGamePointsEarned else 0
    val gamesPlayedToday: Int
        get() = if (profile.dailyGamePointsDate == todayKey) profile.gamesPlayedToday else 0
    val remainingGamePointsCap: Int
        get() = (ContentCatalog.DAILY_GAME_POINTS_CAP - gamePointsToday).coerceAtLeast(0)
    val level: Int get() = (profile.lifetimeEarned / 500) + 1
    val levelProgress: Float get() = (profile.lifetimeEarned % 500) / 500f
    val pointsToNextLevel: Int get() = 500 - (profile.lifetimeEarned % 500)
    val accentTheme: AccentTheme
        get() = AccentTheme.entries.firstOrNull { it.id == profile.equippedAccent } ?: AccentTheme.EMERALD
}

class BloxViewModel(private val repository: BloxRepository) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        repository.profile,
        repository.transactions,
        repository.gameScores,
        repository.unlockedRewards,
    ) { profile, txs, scores, unlocked ->
        MainUiState(
            profile = profile,
            transactions = txs,
            gameScores = scores.associateBy { it.gameId },
            unlockedRewardIds = unlocked.map { it.rewardId }.toSet(),
            todayKey = repository.todayKey(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MainUiState(todayKey = repository.todayKey()),
    )

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _quizSession = MutableStateFlow<QuizSessionState?>(null)
    val quizSession: StateFlow<QuizSessionState?> = _quizSession.asStateFlow()

    private val _activeGame = MutableStateFlow(ActiveGame.NONE)
    val activeGame: StateFlow<ActiveGame> = _activeGame.asStateFlow()

    private val _showSafeInfo = MutableStateFlow(false)
    val showSafeInfo: StateFlow<Boolean> = _showSafeInfo.asStateFlow()

    private val _showWheelDialog = MutableStateFlow(false)
    val showWheelDialog: StateFlow<Boolean> = _showWheelDialog.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setSafeInfoVisible(visible: Boolean) {
        _showSafeInfo.value = visible
    }

    fun setWheelDialogVisible(visible: Boolean) {
        _showWheelDialog.value = visible
    }

    fun openGame(game: ActiveGame) {
        _activeGame.value = game
    }

    fun closeGame() {
        _activeGame.value = ActiveGame.NONE
    }

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            val reward = repository.claimDailyCheckIn()
            if (reward > 0) {
                _messages.emit("Daily check-in claimed! +$reward virtual pts")
            } else {
                _messages.emit("You already claimed today's check-in bonus.")
            }
        }
    }

    fun startQuiz(topic: QuizTopic) {
        val questions = ContentCatalog.questionsForTopic(topic, repository.daySeed())
        _quizSession.value = QuizSessionState(topic = topic, questions = questions)
    }

    fun selectQuizAnswer(optionIndex: Int) {
        _quizSession.update { session ->
            if (session == null || session.selectedOption != null || session.isFinished) return@update session
            val question = session.currentQuestion ?: return@update session
            val isCorrect = optionIndex == question.correctIndex
            session.copy(
                selectedOption = optionIndex,
                correctCount = if (isCorrect) session.correctCount + 1 else session.correctCount,
            )
        }
    }

    fun nextQuizStep() {
        val current = _quizSession.value ?: return
        if (current.selectedOption == null) return

        val isLast = current.currentIndex >= current.questions.lastIndex
        if (!isLast) {
            _quizSession.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOption = null,
            )
        } else {
            viewModelScope.launch {
                val earned = repository.completeQuiz(
                    topic = current.topic,
                    correctCount = current.correctCount,
                    totalQuestions = current.questions.size,
                )
                _quizSession.value = current.copy(
                    isFinished = true,
                    earnedPoints = earned,
                )
            }
        }
    }

    fun closeQuiz() {
        _quizSession.value = null
    }

    fun finishMiniGame(
        gameId: String,
        gameTitle: String,
        rawScore: Int,
        requestedPoints: Int,
        higherIsBetter: Boolean = true,
        onResult: (Int) -> Unit = {},
    ) {
        viewModelScope.launch {
            val awarded = repository.recordMiniGameResult(
                gameId = gameId,
                gameTitle = gameTitle,
                rawScore = rawScore,
                requestedPoints = requestedPoints,
                higherIsBetter = higherIsBetter,
            )
            onResult(awarded)
            if (awarded > 0) {
                _messages.emit("Earned +$awarded virtual pts from $gameTitle!")
            } else {
                _messages.emit("Daily Arcade point cap reached! High score still saved.")
            }
        }
    }

    fun claimWheelSpin(points: Int) {
        viewModelScope.launch {
            val awarded = repository.claimWheelSpin(points)
            if (awarded > 0) {
                _messages.emit("Bonus Wheel landed on +$awarded virtual pts!")
            }
        }
    }

    fun redeemOrEquip(item: RewardItem) {
        val state = uiState.value
        if (state.unlockedRewardIds.contains(item.id)) {
            viewModelScope.launch {
                when (item.type) {
                    com.example.data.RewardType.THEME_ACCENT -> {
                        repository.equipAccent(item.payload)
                        _messages.emit("${item.title} applied!")
                    }
                    com.example.data.RewardType.TITLE -> {
                        repository.equipTitle(item.payload)
                        _messages.emit("Title changed to '${item.payload}'!")
                    }
                    else -> _messages.emit("${item.title} is already unlocked!")
                }
            }
            return
        }

        if (state.profile.pointsBalance < item.cost) {
            viewModelScope.launch {
                _messages.emit("Need ${item.cost - state.profile.pointsBalance} more virtual pts.")
            }
            return
        }

        viewModelScope.launch {
            val success = repository.redeemReward(item)
            if (success) {
                _messages.emit("Unlocked ${item.title}!")
            }
        }
    }

    fun equipDefaultEmeraldAccent() {
        viewModelScope.launch {
            repository.equipAccent(AccentTheme.EMERALD.id)
            _messages.emit("Emerald Mint theme applied!")
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _messages.emit("Local progress reset.")
        }
    }

    class Factory(private val repository: BloxRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BloxViewModel(repository) as T
        }
    }
}
