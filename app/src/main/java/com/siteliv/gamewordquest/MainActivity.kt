package com.siteliv.gamewordquest

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siteliv.gamewordquest.model.GameView
import com.siteliv.gamewordquest.ui.screens.DailySpinScreen
import com.siteliv.gamewordquest.ui.screens.DailyStreakScreen
import com.siteliv.gamewordquest.ui.screens.DifficultySelectorScreen
import com.siteliv.gamewordquest.ui.screens.LeaderboardScreen
import com.siteliv.gamewordquest.ui.screens.MainGameScreen
import com.siteliv.gamewordquest.ui.screens.SettingsScreen
import com.siteliv.gamewordquest.ui.screens.VictoryScreen
import com.siteliv.gamewordquest.ui.theme.WordQuestTheme
import com.siteliv.gamewordquest.viewmodel.WordQuestViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            WordQuestTheme {
                WordQuestApp()
            }
        }
    }
}

@Composable
fun WordQuestApp(
    viewModel: WordQuestViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        MainGameScreen(
            uiState = uiState,
            onNavigate = viewModel::navigate,
            onWordComplete = viewModel::onWordComplete,
            onWordUpdate = viewModel::updateActiveWord,
            onLetterTouch = viewModel::playLetterTouch,
            onRequestHint = viewModel::requestHint,
            onRetryTimer = viewModel::retryLevelTimer
        )

        AnimatedVisibility(
            visible = uiState.view == GameView.LEADERBOARD,
            enter = slideInVertically { it / 3 } + fadeIn(),
            exit = slideOutVertically { it / 3 } + fadeOut()
        ) {
            LeaderboardScreen(
                playerXp = uiState.xp,
                onClose = { viewModel.navigate(GameView.MAIN) }
            )
        }

        AnimatedVisibility(
            visible = uiState.view == GameView.DAILY_SPIN,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            DailySpinScreen(
                coins = uiState.coins,
                onClose = { viewModel.navigate(GameView.MAIN) },
                onWin = viewModel::onSpinWin
            )
        }

        AnimatedVisibility(
            visible = uiState.view == GameView.VICTORY,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            VictoryScreen(
                level = uiState.currentLevel,
                coinsEarned = uiState.victoryCoinsEarned,
                xpBonus = 150,
                foundWords = uiState.solvedWords,
                onNext = viewModel::nextLevel,
                onBragBonus = viewModel::awardBragBonus
            )
        }

        AnimatedVisibility(
            visible = uiState.view == GameView.DAILY_STREAK,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            DailyStreakScreen(
                currentDay = uiState.currentStreakDay,
                onClaim = viewModel::claimStreak,
                onDismiss = { viewModel.navigate(GameView.MAIN) }
            )
        }

        AnimatedVisibility(
            visible = uiState.view == GameView.DIFFICULTY_SELECT,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            DifficultySelectorScreen(
                currentDifficulty = uiState.currentLevelData.difficulty,
                onSelect = viewModel::selectDifficulty,
                onClose = { viewModel.navigate(GameView.MAIN) }
            )
        }

        AnimatedVisibility(
            visible = uiState.view == GameView.SETTINGS,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SettingsScreen(
                musicEnabled = uiState.musicEnabled,
                musicVolume = uiState.musicVolume,
                hapticsEnabled = uiState.hapticsEnabled,
                onToggleMusic = viewModel::toggleMusic,
                onVolumeChange = viewModel::setMusicVolume,
                onToggleHaptics = viewModel::toggleHaptics,
                onClose = { viewModel.navigate(GameView.MAIN) }
            )
        }
    }
}
