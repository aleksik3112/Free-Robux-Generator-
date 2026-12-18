package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BloxRepository
import com.example.data.local.AppDatabase
import com.example.ui.ActiveGame
import com.example.ui.AppTab
import com.example.ui.BloxViewModel
import com.example.ui.components.SafeInfoDialog
import com.example.ui.screens.ArcadeScreen
import com.example.ui.screens.BlockMatchGame
import com.example.ui.screens.GemCatchGame
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LuckyWheelDialog
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.BloxPointsTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = BloxRepository(db.bloxDao())

        setContent {
            val viewModel: BloxViewModel = viewModel(factory = BloxViewModel.Factory(repository))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            BloxPointsTheme(accentTheme = uiState.accentTheme) {
                BloxPointsApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.QUIZZES, "Quizzes", Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_quizzes"),
    NavDestination(AppTab.ARCADE, "Arcade", Icons.Rounded.Casino, Icons.Outlined.Casino, "nav_arcade"),
    NavDestination(AppTab.VAULT, "Vault", Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium, "nav_vault"),
)

@Composable
private fun BloxPointsApp(viewModel: BloxViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val showSafeInfo by viewModel.showSafeInfo.collectAsStateWithLifecycle()
    val showWheel by viewModel.showWheelDialog.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val isInFullScreenActivity = quizSession != null || activeGame != ActiveGame.NONE

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp && !isInFullScreenActivity

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isInFullScreenActivity && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when {
                        quizSession != null -> {
                            val session = quizSession!!
                            QuizPlayScreen(
                                session = session,
                                onSelectOption = viewModel::selectQuizAnswer,
                                onNext = viewModel::nextQuizStep,
                                onPlayAgain = { viewModel.startQuiz(session.topic) },
                                onExit = viewModel::closeQuiz,
                            )
                        }

                        activeGame == ActiveGame.GEM_CATCH -> {
                            GemCatchGame(
                                bestScore = state.gameScores["gem_catch"]?.bestScore ?: 0,
                                onFinishGame = { raw, pts, cb ->
                                    viewModel.finishMiniGame(
                                        gameId = "gem_catch",
                                        gameTitle = "Gem Catch",
                                        rawScore = raw,
                                        requestedPoints = pts,
                                        higherIsBetter = true,
                                        onResult = cb,
                                    )
                                },
                                onExit = viewModel::closeGame,
                            )
                        }

                        activeGame == ActiveGame.BLOCK_MATCH -> {
                            BlockMatchGame(
                                bestMoves = state.gameScores["block_match"]?.bestScore ?: 0,
                                onFinishGame = { moves, pts, cb ->
                                    viewModel.finishMiniGame(
                                        gameId = "block_match",
                                        gameTitle = "Block Match",
                                        rawScore = moves,
                                        requestedPoints = pts,
                                        higherIsBetter = false,
                                        onResult = cb,
                                    )
                                },
                                onExit = viewModel::closeGame,
                            )
                        }

                        else -> {
                            Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    when (tab) {
                                        AppTab.HOME -> HomeScreen(
                                            state = state,
                                            onClaimCheckIn = viewModel::claimDailyCheckIn,
                                            onOpenSafeInfo = { viewModel.setSafeInfoVisible(true) },
                                            onStartDailyQuiz = { viewModel.startQuiz(com.example.data.QuizTopic.DAILY) },
                                            onOpenArcade = { viewModel.selectTab(AppTab.ARCADE) },
                                            onOpenGame = viewModel::openGame,
                                            onOpenWheel = { viewModel.setWheelDialogVisible(true) },
                                            onOpenVault = { viewModel.selectTab(AppTab.VAULT) },
                                        )

                                        AppTab.QUIZZES -> QuizzesScreen(
                                            state = state,
                                            onStartTopic = viewModel::startQuiz,
                                        )

                                        AppTab.ARCADE -> ArcadeScreen(
                                            state = state,
                                            onOpenGame = viewModel::openGame,
                                            onOpenWheel = { viewModel.setWheelDialogVisible(true) },
                                        )

                                        AppTab.VAULT -> VaultScreen(
                                            state = state,
                                            onRedeemOrEquip = viewModel::redeemOrEquip,
                                            onEquipDefaultEmerald = viewModel::equipDefaultEmeraldAccent,
                                            onResetProgress = viewModel::resetProgress,
                                            onOpenSafeInfo = { viewModel.setSafeInfoVisible(true) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSafeInfo) {
        SafeInfoDialog(onDismiss = { viewModel.setSafeInfoVisible(false) })
    }

    if (showWheel) {
        LuckyWheelDialog(
            alreadySpunToday = state.isWheelSpunToday,
            onClaimPrize = viewModel::claimWheelSpin,
            onDismiss = { viewModel.setWheelDialogVisible(false) },
        )
    }
}
