package com.tapmaster.game

import com.tapmaster.game.game.Difficulty
import com.tapmaster.game.game.GameConstants
import com.tapmaster.game.game.GameEngine
import com.tapmaster.game.game.GameEvent
import com.tapmaster.game.game.GamePhase
import com.tapmaster.game.game.TargetKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun startRound_initializesTimerAndSpawnsTargetInBounds() {
        val engine = GameEngine(random = Random(42))
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)

        val result = engine.startRound(nowMs = 1_000L)
        assertEquals(GamePhase.PLAYING, result.state.phase)
        assertEquals(0, result.state.score)
        assertEquals(0, result.state.streak)
        assertEquals(GameConstants.GAME_DURATION_MS, result.state.timeLeftMs)
        assertTrue(result.events.contains(GameEvent.RoundStarted))

        val target = result.state.activeTarget
        assertNotNull(target)
        val padding = target!!.hitBoxPx / 2f + 12f * 3f
        assertTrue(target.xPx >= padding && target.xPx <= 1080f - padding)
        assertTrue(target.yPx >= padding && target.yPx <= 1920f - padding)
    }

    @Test
    fun scoring_awardsStreakBonusAtFiveAndGoldBonusThree() {
        val engine = GameEngine(random = Random(7))
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)
        var now = 0L
        engine.startRound(now)

        var expectedScore = 0
        var expectedStreak = 0

        repeat(8) {
            val target = engine.currentState().activeTarget!!
            now += 250L
            val hitResult = engine.handleTapDown(target.xPx, target.yPx, now)
            expectedStreak += 1
            val points = when {
                target.kind == TargetKind.BONUS -> 3
                expectedStreak >= 5 -> 2
                else -> 1
            }
            expectedScore += points

            assertEquals(expectedScore, hitResult.state.score)
            assertEquals(expectedStreak, hitResult.state.streak)
            assertTrue(hitResult.events.any { it is GameEvent.TargetHit })
        }
    }

    @Test
    fun miss_resetsStreakAndTriggersMissEvent() {
        val engine = GameEngine(random = Random(12))
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)
        engine.startRound(0L)

        // Hit first target to build streak
        val target = engine.currentState().activeTarget!!
        engine.handleTapDown(target.xPx, target.yPx, 200L)
        assertEquals(1, engine.currentState().streak)

        // Tap far corner guaranteed outside next target
        val next = engine.currentState().activeTarget!!
        val missX = if (next.xPx > 540f) 5f else 1075f
        val missY = if (next.yPx > 960f) 5f else 1915f
        val missResult = engine.handleTapDown(missX, missY, 400L)

        assertEquals(0, missResult.state.streak)
        assertTrue(missResult.events.contains(GameEvent.ArenaMissed))
        assertNotNull(missResult.state.missFlashAtMs)
    }

    @Test
    fun expiry_resetsStreakAndSpawnsReplacementTarget() {
        val engine = GameEngine(random = Random(3))
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)
        engine.selectDifficulty(Difficulty.PRO)
        engine.startRound(0L)

        val first = engine.currentState().activeTarget!!
        engine.handleTapDown(first.xPx, first.yPx, 200L)
        val second = engine.currentState().activeTarget!!
        assertEquals(1, engine.currentState().streak)

        val afterExpiry = engine.onFrame(second.spawnedAtMs + second.lifetimeMs + 10L)
        assertEquals(0, afterExpiry.state.streak)
        assertNotEquals(second.id, afterExpiry.state.activeTarget!!.id)
    }

    @Test
    fun standardTargets_neverRepeatSamePaletteConsecutively() {
        val engine = GameEngine(random = Random(99))
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)
        engine.startRound(0L)

        var lastStandardPaletteId: String? = null
        var now = 0L
        repeat(40) {
            val target = engine.currentState().activeTarget!!
            if (target.kind == TargetKind.STANDARD) {
                if (lastStandardPaletteId != null) {
                    assertNotEquals(lastStandardPaletteId, target.palette.id)
                }
                lastStandardPaletteId = target.palette.id
            }
            now += 150L
            engine.handleTapDown(target.xPx, target.yPx, now)
        }
    }

    @Test
    fun roundEnd_calculatesStatsAndDetectsNewBest() {
        val engine = GameEngine(
            initialBestScores = mapOf(
                Difficulty.EASY to 0,
                Difficulty.CLASSIC to 2,
                Difficulty.PRO to 0,
            ),
            random = Random(1),
        )
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)
        engine.startRound(0L)

        // Hit 3 targets at 300ms reaction each
        var now = 0L
        repeat(3) {
            val target = engine.currentState().activeTarget!!
            now += 300L
            engine.handleTapDown(target.xPx, target.yPx, now)
        }

        // Advance through urgent final 5 seconds and end
        val urgentTick = engine.onFrame(25_100L)
        assertTrue(urgentTick.events.contains(GameEvent.UrgentTick))
        assertTrue(urgentTick.state.isUrgent)

        val endResult = engine.onFrame(30_000L)
        assertEquals(GamePhase.GAME_OVER, endResult.state.phase)
        assertEquals(0L, endResult.state.timeLeftMs)
        assertEquals(0f, endResult.state.timerRatio, 0.0001f)

        val stats = endResult.state.roundStats!!
        assertEquals(3, stats.hits)
        assertEquals(0, stats.misses)
        assertEquals(100, stats.accuracyPercent)
        assertEquals(3, stats.bestStreak)
        assertEquals(300, stats.avgReactionMs)
        assertTrue(stats.isNewBest)
        assertTrue(endResult.state.score > 2)
    }

    @Test
    fun restart_resetsRoundCountersWithoutLosingBestScore() {
        val engine = GameEngine(random = Random(5))
        engine.updateArenaSize(widthPx = 1080f, heightPx = 1920f, density = 3f)
        engine.startRound(0L)

        val target = engine.currentState().activeTarget!!
        engine.handleTapDown(target.xPx, target.yPx, 200L)
        val endState = engine.onFrame(30_000L).state
        val savedBest = endState.currentBest
        assertTrue(savedBest > 0)

        val restarted = engine.startRound(31_000L).state
        assertEquals(GamePhase.PLAYING, restarted.phase)
        assertEquals(0, restarted.score)
        assertEquals(0, restarted.streak)
        assertEquals(savedBest, restarted.currentBest)
        assertFalse(restarted.isUrgent)
    }
}
