package com.tapmaster.game.game

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

sealed interface GameEvent {
    data object RoundStarted : GameEvent
    data class TargetHit(val streak: Int, val isBonus: Boolean) : GameEvent
    data object ArenaMissed : GameEvent
    data object UrgentTick : GameEvent
    data class RoundEnded(val isNewBest: Boolean, val difficulty: Difficulty, val newBestScore: Int) : GameEvent
}

data class EngineStepResult(
    val state: GameUiState,
    val events: List<GameEvent> = emptyList(),
)

/**
 * Pure Kotlin game simulation matching the exact TAP MASTER web gameplay rules,
 * progressive target scaling, streak bonuses, expiry, and visual effect spawning.
 *
 * Uses caller-supplied timestamps and Random so every mechanic is unit-testable on JVM.
 */
class GameEngine(
    initialBestScores: Map<Difficulty, Int> = defaultBestScores(),
    initialMuted: Boolean = false,
    private val random: Random = Random.Default,
) {
    private var arenaWidthPx: Float = 360f * 2.75f
    private var arenaHeightPx: Float = 560f * 2.75f
    private var density: Float = 2.75f

    private var state: GameUiState = GameUiState(
        bestScores = normalizeBestScores(initialBestScores),
        muted = initialMuted,
    )

    private var endTimeMs: Long = 0L
    private var lastWholeSecond: Int = 30
    private var lastDisplayTenth: Int = 300
    private var bestStreak: Int = 0
    private var hits: Int = 0
    private var misses: Int = 0
    private var expired: Int = 0
    private var reactionSumMs: Long = 0L
    private var nextId: Long = 1L
    private var lastPaletteId: String? = null

    fun currentState(): GameUiState = state

    fun updateArenaSize(widthPx: Float, heightPx: Float, density: Float) {
        if (widthPx <= 0f || heightPx <= 0f || density <= 0f) return
        this.arenaWidthPx = widthPx
        this.arenaHeightPx = heightPx
        this.density = density

        // If the first target was spawned before layout measured (or screen rotated),
        // clamp it safely inside the new arena bounds.
        val current = state.activeTarget
        if (state.phase == GamePhase.PLAYING && current != null) {
            val padding = current.hitBoxPx / 2f + 12f * density
            val minX = min(padding, widthPx / 2f)
            val maxX = max(minX, widthPx - padding)
            val minY = min(padding, heightPx / 2f)
            val maxY = max(minY, heightPx - padding)
            val clampedX = current.xPx.coerceIn(minX, maxX)
            val clampedY = current.yPx.coerceIn(minY, maxY)
            if (clampedX != current.xPx || clampedY != current.yPx) {
                state = state.copy(
                    activeTarget = current.copy(xPx = clampedX, yPx = clampedY),
                )
            }
        }
    }

    fun selectDifficulty(difficulty: Difficulty): EngineStepResult {
        state = state.copy(difficulty = difficulty)
        return EngineStepResult(state)
    }

    fun setMuted(muted: Boolean): EngineStepResult {
        state = state.copy(muted = muted)
        return EngineStepResult(state)
    }

    fun startRound(nowMs: Long): EngineStepResult {
        bestStreak = 0
        hits = 0
        misses = 0
        expired = 0
        reactionSumMs = 0L
        lastPaletteId = null
        lastWholeSecond = 30
        lastDisplayTenth = 300
        endTimeMs = nowMs + GameConstants.GAME_DURATION_MS

        val firstTarget = createNextTarget(
            nowMs = nowMs,
            elapsedRatio = 0f,
            previousTarget = null,
        )

        state = state.copy(
            phase = GamePhase.PLAYING,
            score = 0,
            streak = 0,
            timeLeftMs = GameConstants.GAME_DURATION_MS,
            timerRatio = 1f,
            frameNowMs = nowMs,
            activeTarget = firstTarget,
            ripples = emptyList(),
            particles = emptyList(),
            floatingScores = emptyList(),
            missFlashAtMs = null,
            roundStats = null,
        )
        return EngineStepResult(state, listOf(GameEvent.RoundStarted))
    }

    fun returnToTitle(): EngineStepResult {
        state = state.copy(
            phase = GamePhase.TITLE_MENU,
            activeTarget = null,
            ripples = emptyList(),
            particles = emptyList(),
            floatingScores = emptyList(),
            missFlashAtMs = null,
            roundStats = null,
        )
        return EngineStepResult(state)
    }

    fun onFrame(nowMs: Long): EngineStepResult {
        if (state.phase != GamePhase.PLAYING) {
            return EngineStepResult(state)
        }

        val events = mutableListOf<GameEvent>()
        val remainingMs = (endTimeMs - nowMs).coerceAtLeast(0L)
        val ratio = remainingMs.toFloat() / GameConstants.GAME_DURATION_MS.toFloat()
        val elapsedRatio = 1f - ratio

        val displayTenth = ceil(remainingMs / 100.0).toInt()
        val displayedTimeLeft = if (displayTenth != lastDisplayTenth) {
            lastDisplayTenth = displayTenth
            remainingMs
        } else {
            state.timeLeftMs
        }

        val wholeSecond = ceil(remainingMs / 1000.0).toInt()
        if (wholeSecond < lastWholeSecond) {
            lastWholeSecond = wholeSecond
            if (wholeSecond in 1..5) {
                events.add(GameEvent.UrgentTick)
            }
        }

        var nextTarget = state.activeTarget
        var nextStreak = state.streak
        if (nextTarget != null && (nowMs - nextTarget.spawnedAtMs) >= nextTarget.lifetimeMs) {
            expired += 1
            nextStreak = 0
            nextTarget = createNextTarget(
                nowMs = nowMs,
                elapsedRatio = elapsedRatio,
                previousTarget = nextTarget,
            )
        }

        val activeRipples = state.ripples.filter { nowMs - it.createdAtMs < it.durationMs }
        val activeParticles = state.particles.filter { nowMs - it.createdAtMs < it.durationMs }
        val activeScores = state.floatingScores.filter { nowMs - it.createdAtMs < it.durationMs }
        val activeFlash = state.missFlashAtMs?.takeIf {
            nowMs - it < GameConstants.MISS_FLASH_DURATION_MS
        }

        if (remainingMs <= 0L) {
            return finishRound(
                nowMs = nowMs,
                ripples = activeRipples,
                particles = activeParticles,
                floatingScores = activeScores,
                existingEvents = events,
            )
        }

        state = state.copy(
            streak = nextStreak,
            timeLeftMs = displayedTimeLeft,
            timerRatio = ratio,
            frameNowMs = nowMs,
            activeTarget = nextTarget,
            ripples = activeRipples,
            particles = activeParticles,
            floatingScores = activeScores,
            missFlashAtMs = activeFlash,
        )
        return EngineStepResult(state, events)
    }

    fun handleTapDown(tapXPx: Float, tapYPx: Float, nowMs: Long): EngineStepResult {
        if (state.phase != GamePhase.PLAYING) {
            return EngineStepResult(state)
        }

        val target = state.activeTarget
        if (target != null && isHit(target, tapXPx, tapYPx)) {
            return handleTargetHit(target, tapXPx, tapYPx, nowMs)
        }
        return handleMiss(tapXPx, tapYPx, nowMs)
    }

    private fun isHit(target: TargetEntity, tapXPx: Float, tapYPx: Float): Boolean {
        val hitRadius = target.hitBoxPx / 2f
        return hypot(tapXPx - target.xPx, tapYPx - target.yPx) <= hitRadius
    }

    private fun handleTargetHit(
        target: TargetEntity,
        tapXPx: Float,
        tapYPx: Float,
        nowMs: Long,
    ): EngineStepResult {
        val reactionMs = (nowMs - target.spawnedAtMs).coerceAtLeast(0L)
        reactionSumMs += reactionMs
        hits += 1

        val newStreak = state.streak + 1
        if (newStreak > bestStreak) {
            bestStreak = newStreak
        }

        val isBonus = target.kind == TargetKind.BONUS
        val pointsEarned = when {
            isBonus -> 3
            newStreak >= 5 -> 2
            else -> 1
        }
        val nextScore = state.score + pointsEarned
        val label = "+$pointsEarned"

        val ripple = RippleEffect(
            id = nextId++,
            xPx = tapXPx,
            yPx = tapYPx,
            baseSizePx = target.sizePx * 1.05f,
            colorHex = target.palette.textHex,
            createdAtMs = nowMs,
            durationMs = GameConstants.HIT_RIPPLE_DURATION_MS,
        )

        val particleCount = if (isBonus) 12 else 8
        val newParticles = List(particleCount) { index ->
            val angle = (2.0 * PI * index) / particleCount + (random.nextDouble() - 0.5) * 0.45
            val distanceDp = 36f + random.nextFloat() * if (isBonus) 52f else 36f
            val distancePx = distanceDp * density
            BurstParticle(
                id = nextId++,
                xPx = tapXPx,
                yPx = tapYPx,
                dxPx = (cos(angle) * distancePx).toFloat(),
                dyPx = (sin(angle) * distancePx).toFloat(),
                sizePx = (if (isBonus) 7f else 5.5f) * density,
                colorHex = if (index % 2 == 0) target.palette.textHex else GameConstants.PARTICLE_ALT_WHITE_HEX,
                createdAtMs = nowMs,
                durationMs = GameConstants.PARTICLE_DURATION_MS,
            )
        }

        val scorePopup = FloatingScore(
            id = nextId++,
            xPx = tapXPx,
            yPx = tapYPx - target.sizePx * 0.35f,
            label = label,
            colorHex = target.palette.textHex,
            createdAtMs = nowMs,
            durationMs = GameConstants.FLOATING_SCORE_DURATION_MS,
        )

        val remainingMs = (endTimeMs - nowMs).coerceAtLeast(0L)
        val elapsedRatio = 1f - remainingMs.toFloat() / GameConstants.GAME_DURATION_MS.toFloat()
        val nextTarget = createNextTarget(
            nowMs = nowMs,
            elapsedRatio = elapsedRatio,
            previousTarget = target,
        )

        state = state.copy(
            score = nextScore,
            streak = newStreak,
            frameNowMs = nowMs,
            activeTarget = nextTarget,
            ripples = state.ripples + ripple,
            particles = state.particles + newParticles,
            floatingScores = state.floatingScores + scorePopup,
        )
        return EngineStepResult(
            state = state,
            events = listOf(GameEvent.TargetHit(streak = newStreak, isBonus = isBonus)),
        )
    }

    private fun handleMiss(
        tapXPx: Float,
        tapYPx: Float,
        nowMs: Long,
    ): EngineStepResult {
        misses += 1
        val ripple = RippleEffect(
            id = nextId++,
            xPx = tapXPx,
            yPx = tapYPx,
            baseSizePx = 32f * density,
            colorHex = GameConstants.MISS_RIPPLE_COLOR_HEX,
            createdAtMs = nowMs,
            durationMs = GameConstants.RIPPLE_DURATION_MS,
        )

        state = state.copy(
            streak = 0,
            frameNowMs = nowMs,
            missFlashAtMs = nowMs,
            ripples = state.ripples + ripple,
        )
        return EngineStepResult(
            state = state,
            events = listOf(GameEvent.ArenaMissed),
        )
    }

    private fun finishRound(
        nowMs: Long,
        ripples: List<RippleEffect>,
        particles: List<BurstParticle>,
        floatingScores: List<FloatingScore>,
        existingEvents: MutableList<GameEvent>,
    ): EngineStepResult {
        val mode = state.difficulty
        val finalScore = state.score
        val previousBest = state.bestScores[mode] ?: 0
        val isNewBest = finalScore > previousBest

        val updatedBestScores = if (isNewBest) {
            state.bestScores.toMutableMap().apply { put(mode, finalScore) }
        } else {
            state.bestScores
        }

        val avgReactionMs = if (hits > 0) {
            (reactionSumMs.toFloat() / hits.toFloat()).roundToInt()
        } else {
            null
        }

        val stats = RoundStats(
            score = finalScore,
            hits = hits,
            misses = misses,
            expired = expired,
            bestStreak = bestStreak,
            avgReactionMs = avgReactionMs,
            isNewBest = isNewBest,
            previousBest = previousBest,
        )

        state = state.copy(
            phase = GamePhase.GAME_OVER,
            bestScores = updatedBestScores,
            timeLeftMs = 0L,
            timerRatio = 0f,
            frameNowMs = nowMs,
            activeTarget = null,
            ripples = ripples,
            particles = particles,
            floatingScores = floatingScores,
            missFlashAtMs = null,
            roundStats = stats,
        )

        existingEvents.add(
            GameEvent.RoundEnded(
                isNewBest = isNewBest,
                difficulty = mode,
                newBestScore = updatedBestScores[mode] ?: finalScore,
            ),
        )
        return EngineStepResult(state, existingEvents)
    }

    private fun createNextTarget(
        nowMs: Long,
        elapsedRatio: Float,
        previousTarget: TargetEntity?,
    ): TargetEntity {
        val config = GameConstants.configFor(state.difficulty)
        val progress = elapsedRatio.coerceIn(0f, 1f)

        val sizeDp = (config.baseSizeDp - (config.baseSizeDp - config.minSizeDp) * progress).roundToInt().toFloat()
        val lifetimeMs = (config.lifetimeMs * (1f - 0.22f * progress)).roundToInt().toLong()

        val isBonus = random.nextFloat() < config.bonusChance
        val palette = if (isBonus) {
            GameConstants.BONUS_PALETTE
        } else {
            val candidates = GameConstants.STANDARD_PALETTES.filter { it.id != lastPaletteId }
            val picked = if (candidates.isNotEmpty()) {
                candidates[random.nextInt(candidates.size)]
            } else {
                GameConstants.STANDARD_PALETTES.first()
            }
            lastPaletteId = picked.id
            picked
        }

        val sizePx = sizeDp * density
        val hitBoxDp = max(sizeDp + 14f, 68f)
        val hitBoxPx = hitBoxDp * density
        val hitPaddingPx = (hitBoxDp / 2f + 12f) * density

        val minX = min(hitPaddingPx, arenaWidthPx / 2f)
        val maxX = max(minX, arenaWidthPx - hitPaddingPx)
        val minY = min(hitPaddingPx, arenaHeightPx / 2f)
        val maxY = max(minY, arenaHeightPx - hitPaddingPx)

        val minJumpDistPx = min(
            max(sizeDp * 1.45f, 96f) * density,
            min(arenaWidthPx, arenaHeightPx) * 0.42f,
        )

        var chosenX = arenaWidthPx / 2f
        var chosenY = arenaHeightPx / 2f
        for (attempt in 0 until 18) {
            val candX = minX + random.nextFloat() * (maxX - minX)
            val candY = minY + random.nextFloat() * (maxY - minY)
            chosenX = candX
            chosenY = candY
            if (previousTarget == null) break
            val dist = hypot(candX - previousTarget.xPx, candY - previousTarget.yPx)
            if (dist >= minJumpDistPx) break
        }

        return TargetEntity(
            id = nextId++,
            xPx = chosenX,
            yPx = chosenY,
            sizeDp = sizeDp,
            sizePx = sizePx,
            hitBoxPx = hitBoxPx,
            kind = if (isBonus) TargetKind.BONUS else TargetKind.STANDARD,
            palette = palette,
            points = if (isBonus) 3 else 1,
            spawnedAtMs = nowMs,
            lifetimeMs = lifetimeMs,
        )
    }

    companion object {
        fun defaultBestScores(): Map<Difficulty, Int> = mapOf(
            Difficulty.EASY to 0,
            Difficulty.CLASSIC to 0,
            Difficulty.PRO to 0,
        )

        fun normalizeBestScores(scores: Map<Difficulty, Int>): Map<Difficulty, Int> = mapOf(
            Difficulty.EASY to (scores[Difficulty.EASY] ?: 0).coerceAtLeast(0),
            Difficulty.CLASSIC to (scores[Difficulty.CLASSIC] ?: 0).coerceAtLeast(0),
            Difficulty.PRO to (scores[Difficulty.PRO] ?: 0).coerceAtLeast(0),
        )
    }
}
