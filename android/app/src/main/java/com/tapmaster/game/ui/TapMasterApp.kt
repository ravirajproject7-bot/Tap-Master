package com.tapmaster.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tapmaster.game.game.GamePhase
import com.tapmaster.game.game.GameViewModel
import com.tapmaster.game.ui.components.GameArena
import com.tapmaster.game.ui.components.GameOverScreen
import com.tapmaster.game.ui.components.TitleScreen
import com.tapmaster.game.ui.components.TopHudBar
import com.tapmaster.game.ui.theme.ArenaGridBackground

@Composable
fun TapMasterApp(
    viewModel: GameViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Lock the simulation loop to the display's VSync refresh rate while playing
    LaunchedEffect(uiState.phase) {
        if (uiState.phase == GamePhase.PLAYING) {
            while (true) {
                withFrameNanos {
                    viewModel.onFrame()
                }
            }
        }
    }

    // Pressing system back returns to the title menu instead of closing mid-round
    BackHandler(enabled = uiState.phase != GamePhase.TITLE_MENU) {
        viewModel.returnToTitle()
    }

    ArenaGridBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                uiState = uiState,
                onRestart = viewModel::startGame,
                onToggleMute = viewModel::toggleMute,
            )

            Box(modifier = Modifier.weight(1f)) {
                when (uiState.phase) {
                    GamePhase.TITLE_MENU -> {
                        TitleScreen(
                            difficulty = uiState.difficulty,
                            bestScore = uiState.currentBest,
                            onSelectDifficulty = viewModel::selectDifficulty,
                            onStart = viewModel::startGame,
                        )
                    }

                    GamePhase.PLAYING -> {
                        GameArena(
                            uiState = uiState,
                            onArenaSized = viewModel::updateArenaSize,
                            onTapDown = viewModel::onArenaTapDown,
                        )
                    }

                    GamePhase.GAME_OVER -> {
                        val stats = uiState.roundStats
                        if (stats != null) {
                            GameOverScreen(
                                difficulty = uiState.difficulty,
                                stats = stats,
                                bestScore = uiState.currentBest,
                                onRestart = viewModel::startGame,
                                onChangeDifficulty = viewModel::returnToTitle,
                            )
                        }
                    }
                }
            }
        }
    }
}
