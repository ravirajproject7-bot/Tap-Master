package com.tapmaster.game.game

import android.content.Context

class GamePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(GameConstants.PREFS_NAME, Context.MODE_PRIVATE)

    fun readBestScores(): Map<Difficulty, Int> {
        return Difficulty.entries.associateWith { difficulty ->
            prefs.getInt("${GameConstants.KEY_BEST_PREFIX}${difficulty.key}", 0).coerceAtLeast(0)
        }
    }

    fun writeBestScore(difficulty: Difficulty, score: Int) {
        prefs.edit()
            .putInt("${GameConstants.KEY_BEST_PREFIX}${difficulty.key}", score.coerceAtLeast(0))
            .apply()
    }

    fun readMuted(): Boolean {
        return prefs.getBoolean(GameConstants.KEY_MUTED, false)
    }

    fun writeMuted(muted: Boolean) {
        prefs.edit()
            .putBoolean(GameConstants.KEY_MUTED, muted)
            .apply()
    }
}
