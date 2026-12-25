package com.tapmaster.game.game

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = GamePreferences(application)
    private val audioEngine = ArcadeAudioEngine()
    private val vibrator: Vibrator? = resolveVibrator(application)

    private val engine = GameEngine(
        initialBestScores = preferences.readBestScores(),
        initialMuted = preferences.readMuted(),
    )

    private val _uiState = MutableStateFlow(engine.currentState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        audioEngine.setMuted(engine.currentState().muted)
    }

    fun updateArenaSize(widthPx: Float, heightPx: Float, density: Float) {
        engine.updateArenaSize(widthPx, heightPx, density)
        _uiState.value = engine.currentState()
    }

    fun selectDifficulty(difficulty: Difficulty) {
        applyResult(engine.selectDifficulty(difficulty))
    }

    fun startGame() {
        applyResult(engine.startRound(nowMs()))
    }

    fun returnToTitle() {
        applyResult(engine.returnToTitle())
    }

    fun toggleMute() {
        val nextMuted = !engine.currentState().muted
        audioEngine.setMuted(nextMuted)
        preferences.writeMuted(nextMuted)
        applyResult(engine.setMuted(nextMuted))
    }

    fun onFrame(nowMs: Long = nowMs()) {
        applyResult(engine.onFrame(nowMs))
    }

    fun onArenaTapDown(xPx: Float, yPx: Float) {
        applyResult(engine.handleTapDown(xPx, yPx, nowMs()))
    }

    private fun applyResult(result: EngineStepResult) {
        _uiState.value = result.state
        for (event in result.events) {
            handleEvent(event)
        }
    }

    private fun handleEvent(event: GameEvent) {
        when (event) {
            is GameEvent.RoundStarted -> {
                audioEngine.playStart()
            }
            is GameEvent.TargetHit -> {
                audioEngine.playHit(event.streak, event.isBonus)
                vibrateHit(event.isBonus)
            }
            is GameEvent.ArenaMissed -> {
                audioEngine.playMiss()
            }
            is GameEvent.UrgentTick -> {
                audioEngine.playUrgentTick()
            }
            is GameEvent.RoundEnded -> {
                if (event.isNewBest) {
                    preferences.writeBestScore(event.difficulty, event.newBestScore)
                }
                audioEngine.playGameOver(event.isNewBest)
            }
        }
    }

    private fun vibrateHit(isBonus: Boolean) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (isBonus) {
                    v.vibrate(
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, 14L, 18L, 14L),
                            -1,
                        ),
                    )
                } else {
                    v.vibrate(
                        VibrationEffect.createOneShot(10L, VibrationEffect.DEFAULT_AMPLITUDE),
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(if (isBonus) 28L else 10L)
            }
        } catch (_: SecurityException) {
            // Ignore if vibration permission is revoked by device policy
        }
    }

    private fun nowMs(): Long = SystemClock.elapsedRealtime()

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }

    companion object {
        private fun resolveVibrator(context: Context): Vibrator? {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }
    }
}
