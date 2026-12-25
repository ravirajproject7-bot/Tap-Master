package com.tapmaster.game.game

enum class GamePhase {
    TITLE_MENU,
    PLAYING,
    GAME_OVER,
}

enum class Difficulty(val key: String) {
    EASY("easy"),
    CLASSIC("classic"),
    PRO("pro"),
}

enum class TargetKind {
    STANDARD,
    BONUS,
}

data class TargetPalette(
    val id: String,
    val outerHex: Long,
    val middleHex: Long,
    val coreHex: Long,
    val ringHex: Long,
    val textHex: Long,
)

data class DifficultyConfig(
    val id: Difficulty,
    val label: String,
    val description: String,
    val baseSizeDp: Float,
    val minSizeDp: Float,
    val lifetimeMs: Long,
    val bonusChance: Float,
)

data class TargetEntity(
    val id: Long,
    val xPx: Float,
    val yPx: Float,
    val sizeDp: Float,
    val sizePx: Float,
    val hitBoxPx: Float,
    val kind: TargetKind,
    val palette: TargetPalette,
    val points: Int,
    val spawnedAtMs: Long,
    val lifetimeMs: Long,
)

data class RippleEffect(
    val id: Long,
    val xPx: Float,
    val yPx: Float,
    val baseSizePx: Float,
    val colorHex: Long,
    val createdAtMs: Long,
    val durationMs: Long,
)

data class BurstParticle(
    val id: Long,
    val xPx: Float,
    val yPx: Float,
    val dxPx: Float,
    val dyPx: Float,
    val sizePx: Float,
    val colorHex: Long,
    val createdAtMs: Long,
    val durationMs: Long,
)

data class FloatingScore(
    val id: Long,
    val xPx: Float,
    val yPx: Float,
    val label: String,
    val colorHex: Long,
    val createdAtMs: Long,
    val durationMs: Long,
)

data class RoundStats(
    val score: Int,
    val hits: Int,
    val misses: Int,
    val expired: Int,
    val bestStreak: Int,
    val avgReactionMs: Int?,
    val isNewBest: Boolean,
    val previousBest: Int,
) {
    val totalTaps: Int
        get() = hits + misses

    val accuracyPercent: Int
        get() = if (totalTaps > 0) {
            kotlin.math.round((hits.toFloat() / totalTaps.toFloat()) * 100f).toInt()
        } else {
            0
        }
}

data class GameUiState(
    val phase: GamePhase = GamePhase.TITLE_MENU,
    val difficulty: Difficulty = Difficulty.CLASSIC,
    val bestScores: Map<Difficulty, Int> = mapOf(
        Difficulty.EASY to 0,
        Difficulty.CLASSIC to 0,
        Difficulty.PRO to 0,
    ),
    val muted: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val timeLeftMs: Long = GameConstants.GAME_DURATION_MS,
    val timerRatio: Float = 1f,
    val frameNowMs: Long = 0L,
    val activeTarget: TargetEntity? = null,
    val ripples: List<RippleEffect> = emptyList(),
    val particles: List<BurstParticle> = emptyList(),
    val floatingScores: List<FloatingScore> = emptyList(),
    val missFlashAtMs: Long? = null,
    val roundStats: RoundStats? = null,
) {
    val currentBest: Int
        get() = bestScores[difficulty] ?: 0

    val isUrgent: Boolean
        get() = phase == GamePhase.PLAYING &&
            timeLeftMs > 0L &&
            timeLeftMs <= GameConstants.URGENT_THRESHOLD_MS

    val formattedTime: String
        get() {
            val tenths = kotlin.math.ceil(timeLeftMs.coerceAtLeast(0L) / 100.0).toLong()
            val whole = tenths / 10L
            val frac = tenths % 10L
            return "$whole.$frac"
        }
}
