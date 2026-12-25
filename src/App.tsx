import {useCallback, useEffect, useRef, useState, type PointerEvent} from 'react';
import {AlertCircle, RotateCcw, Volume2, VolumeX} from 'lucide-react';
import {arcadeAudio} from './game/audio';
import {
  BEST_SCORE_STORAGE_KEY,
  BONUS_PALETTE,
  DIFFICULTY_CONFIGS,
  GAME_DURATION_MS,
  MUTE_STORAGE_KEY,
  STANDARD_PALETTES,
  URGENT_THRESHOLD_MS,
} from './game/constants';
import type {
  BurstParticle,
  Difficulty,
  FloatingScore,
  GameState,
  RippleEffect,
  RoundStats,
  TargetEntity,
} from './game/types';
import {EffectsLayer} from './components/EffectsLayer';
import {GameOverScreen} from './components/GameOverScreen';
import {TargetView} from './components/TargetView';
import {TitleScreen} from './components/TitleScreen';

type BestScoreMap = Record<Difficulty, number>;

const DEFAULT_BEST_SCORES: BestScoreMap = {
  easy: 0,
  classic: 0,
  pro: 0,
};

function readBestScores(): BestScoreMap {
  try {
    const raw = window.localStorage.getItem(BEST_SCORE_STORAGE_KEY);
    if (!raw) return {...DEFAULT_BEST_SCORES};
    const parsed = JSON.parse(raw) as Partial<BestScoreMap>;
    return {
      easy: typeof parsed.easy === 'number' && parsed.easy >= 0 ? Math.floor(parsed.easy) : 0,
      classic: typeof parsed.classic === 'number' && parsed.classic >= 0 ? Math.floor(parsed.classic) : 0,
      pro: typeof parsed.pro === 'number' && parsed.pro >= 0 ? Math.floor(parsed.pro) : 0,
    };
  } catch {
    return {...DEFAULT_BEST_SCORES};
  }
}

function writeBestScores(scores: BestScoreMap) {
  try {
    window.localStorage.setItem(BEST_SCORE_STORAGE_KEY, JSON.stringify(scores));
  } catch {
    // Ignore storage quota or privacy restrictions
  }
}

function readMuted(): boolean {
  try {
    return window.localStorage.getItem(MUTE_STORAGE_KEY) === 'true';
  } catch {
    return false;
  }
}

function writeMuted(muted: boolean) {
  try {
    window.localStorage.setItem(MUTE_STORAGE_KEY, String(muted));
  } catch {
    // Ignore storage restrictions
  }
}

export default function App() {
  const [gameState, setGameState] = useState<GameState>('TITLE_MENU');
  const [difficulty, setDifficulty] = useState<Difficulty>('classic');
  const [bestScores, setBestScores] = useState<BestScoreMap>(() => readBestScores());
  const [muted, setMuted] = useState<boolean>(() => {
    const initial = readMuted();
    arcadeAudio.setMuted(initial);
    return initial;
  });

  const [score, setScore] = useState(0);
  const [streak, setStreak] = useState(0);
  const [timeLeftMs, setTimeLeftMs] = useState(GAME_DURATION_MS);
  const [activeTarget, setActiveTarget] = useState<TargetEntity | null>(null);
  const [ripples, setRipples] = useState<RippleEffect[]>([]);
  const [particles, setParticles] = useState<BurstParticle[]>([]);
  const [floatingScores, setFloatingScores] = useState<FloatingScore[]>([]);
  const [missFlashKey, setMissFlashKey] = useState(0);
  const [roundStats, setRoundStats] = useState<RoundStats | null>(null);

  const arenaRef = useRef<HTMLDivElement | null>(null);
  const progressBarRef = useRef<HTMLDivElement | null>(null);
  const arenaSizeRef = useRef({width: 360, height: 520});

  // Mutable live refs for accurate 60fps loop without stale closures
  const gameStateRef = useRef<GameState>('TITLE_MENU');
  const difficultyRef = useRef<Difficulty>('classic');
  const bestScoresRef = useRef<BestScoreMap>(bestScores);
  const endTimeRef = useRef(0);
  const rafIdRef = useRef<number | null>(null);
  const lastWholeSecondRef = useRef(30);
  const lastDisplayTenthRef = useRef(300);

  const scoreRef = useRef(0);
  const streakRef = useRef(0);
  const bestStreakRef = useRef(0);
  const hitsRef = useRef(0);
  const missesRef = useRef(0);
  const expiredRef = useRef(0);
  const reactionSumMsRef = useRef(0);
  const nextIdRef = useRef(1);
  const activeTargetRef = useRef<TargetEntity | null>(null);
  const lastPaletteIdRef = useRef<string | null>(null);
  const cleanupTimersRef = useRef<number[]>([]);

  useEffect(() => {
    gameStateRef.current = gameState;
  }, [gameState]);

  useEffect(() => {
    difficultyRef.current = difficulty;
  }, [difficulty]);

  useEffect(() => {
    bestScoresRef.current = bestScores;
  }, [bestScores]);

  const scheduleCleanup = useCallback((fn: () => void, delayMs: number) => {
    const id = window.setTimeout(() => {
      cleanupTimersRef.current = cleanupTimersRef.current.filter((t) => t !== id);
      fn();
    }, delayMs);
    cleanupTimersRef.current.push(id);
  }, []);

  const clearScheduledCleanups = useCallback(() => {
    for (const id of cleanupTimersRef.current) {
      window.clearTimeout(id);
    }
    cleanupTimersRef.current = [];
  }, []);

  const stopLoop = useCallback(() => {
    if (rafIdRef.current !== null) {
      window.cancelAnimationFrame(rafIdRef.current);
      rafIdRef.current = null;
    }
  }, []);

  useEffect(() => {
    if (gameState !== 'PLAYING') return;
    const el = arenaRef.current;
    if (!el) return;

    const updateSize = () => {
      const rect = el.getBoundingClientRect();
      if (rect.width > 0 && rect.height > 0) {
        arenaSizeRef.current = {width: rect.width, height: rect.height};
      }
    };

    updateSize();
    const observer = new ResizeObserver(updateSize);
    observer.observe(el);

    return () => {
      observer.disconnect();
    };
  }, [gameState]);

  useEffect(() => {
    return () => {
      stopLoop();
      clearScheduledCleanups();
    };
  }, [stopLoop, clearScheduledCleanups]);

  const spawnNextTarget = useCallback((now: number, elapsedRatio: number) => {
    const config = DIFFICULTY_CONFIGS[difficultyRef.current];
    const {width, height} = arenaSizeRef.current;

    const progress = Math.min(1, Math.max(0, elapsedRatio));
    const size = Math.round(config.baseSize - (config.baseSize - config.minSize) * progress);
    const lifetimeMs = Math.round(config.lifetimeMs * (1 - 0.22 * progress));

    const isBonus = Math.random() < config.bonusChance;
    let palette = BONUS_PALETTE;
    if (!isBonus) {
      const candidates = STANDARD_PALETTES.filter((p) => p.id !== lastPaletteIdRef.current);
      palette = candidates[Math.floor(Math.random() * candidates.length)] ?? STANDARD_PALETTES[0];
      lastPaletteIdRef.current = palette.id;
    }

    const hitPadding = Math.max(size + 14, 68) / 2 + 12;
    const minX = Math.min(hitPadding, width / 2);
    const maxX = Math.max(minX, width - hitPadding);
    const minY = Math.min(hitPadding, height / 2);
    const maxY = Math.max(minY, height - hitPadding);

    const prev = activeTargetRef.current;
    const minJumpDist = Math.min(Math.max(size * 1.45, 96), Math.min(width, height) * 0.42);

    let x = width / 2;
    let y = height / 2;
    for (let attempt = 0; attempt < 18; attempt++) {
      const candX = minX + Math.random() * (maxX - minX);
      const candY = minY + Math.random() * (maxY - minY);
      x = candX;
      y = candY;
      if (!prev) break;
      const dist = Math.hypot(candX - prev.x, candY - prev.y);
      if (dist >= minJumpDist) break;
    }

    const nextTarget: TargetEntity = {
      id: nextIdRef.current++,
      x: Math.round(x),
      y: Math.round(y),
      size,
      kind: isBonus ? 'bonus' : 'standard',
      palette,
      points: isBonus ? 3 : 1,
      spawnedAt: now,
      lifetimeMs,
    };

    activeTargetRef.current = nextTarget;
    setActiveTarget(nextTarget);
  }, []);

  const spawnHitEffects = useCallback(
    (x: number, y: number, size: number, color: string, label: string, isBonus: boolean) => {
      const rippleId = nextIdRef.current++;
      setRipples((prev) => [...prev, {id: rippleId, x, y, size: size * 1.05, color}]);
      scheduleCleanup(() => {
        setRipples((prev) => prev.filter((item) => item.id !== rippleId));
      }, 360);

      const particleCount = isBonus ? 12 : 8;
      const newParticles: BurstParticle[] = [];
      for (let i = 0; i < particleCount; i++) {
        const angle = (Math.PI * 2 * i) / particleCount + (Math.random() - 0.5) * 0.45;
        const distance = 36 + Math.random() * (isBonus ? 52 : 36);
        newParticles.push({
          id: nextIdRef.current++,
          x,
          y,
          dx: Math.round(Math.cos(angle) * distance),
          dy: Math.round(Math.sin(angle) * distance),
          size: isBonus ? 7 : 5.5,
          color: i % 2 === 0 ? color : '#f8fafc',
        });
      }
      const particleIds = new Set(newParticles.map((p) => p.id));
      setParticles((prev) => [...prev, ...newParticles]);
      scheduleCleanup(() => {
        setParticles((prev) => prev.filter((item) => !particleIds.has(item.id)));
      }, 420);

      const scoreId = nextIdRef.current++;
      setFloatingScores((prev) => [...prev, {id: scoreId, x, y: y - size * 0.35, label, color}]);
      scheduleCleanup(() => {
        setFloatingScores((prev) => prev.filter((item) => item.id !== scoreId));
      }, 650);
    },
    [scheduleCleanup],
  );

  const finishRound = useCallback(() => {
    stopLoop();
    gameStateRef.current = 'GAME_OVER';
    activeTargetRef.current = null;
    setActiveTarget(null);
    setTimeLeftMs(0);

    if (progressBarRef.current) {
      progressBarRef.current.style.transform = 'scaleX(0)';
    }

    const mode = difficultyRef.current;
    const finalScore = scoreRef.current;
    const previousBest = bestScoresRef.current[mode];
    const isNewBest = finalScore > previousBest;

    if (isNewBest) {
      const updated = {...bestScoresRef.current, [mode]: finalScore};
      bestScoresRef.current = updated;
      setBestScores(updated);
      writeBestScores(updated);
    }

    const avgReactionMs =
      hitsRef.current > 0 ? Math.round(reactionSumMsRef.current / hitsRef.current) : null;

    setRoundStats({
      score: finalScore,
      hits: hitsRef.current,
      misses: missesRef.current,
      expired: expiredRef.current,
      bestStreak: bestStreakRef.current,
      avgReactionMs,
      isNewBest,
      previousBest,
    });
    setGameState('GAME_OVER');
    arcadeAudio.playGameOver(isNewBest);
  }, [stopLoop]);

  const startLoop = useCallback(() => {
    stopLoop();

    const tick = (now: number) => {
      if (gameStateRef.current !== 'PLAYING') return;

      const remaining = Math.max(0, endTimeRef.current - now);
      const ratio = remaining / GAME_DURATION_MS;
      const elapsedRatio = 1 - ratio;

      if (progressBarRef.current) {
        progressBarRef.current.style.transform = `scaleX(${ratio})`;
      }

      const displayTenth = Math.ceil(remaining / 100);
      if (displayTenth !== lastDisplayTenthRef.current) {
        lastDisplayTenthRef.current = displayTenth;
        setTimeLeftMs(remaining);
      }

      const wholeSecond = Math.ceil(remaining / 1000);
      if (wholeSecond < lastWholeSecondRef.current) {
        lastWholeSecondRef.current = wholeSecond;
        if (wholeSecond >= 1 && wholeSecond <= 5) {
          arcadeAudio.playTick(true);
        }
      }

      const currentTarget = activeTargetRef.current;
      if (currentTarget && now - currentTarget.spawnedAt >= currentTarget.lifetimeMs) {
        expiredRef.current += 1;
        streakRef.current = 0;
        setStreak(0);
        spawnNextTarget(now, elapsedRatio);
      }

      if (remaining <= 0) {
        finishRound();
        return;
      }

      rafIdRef.current = window.requestAnimationFrame(tick);
    };

    rafIdRef.current = window.requestAnimationFrame(tick);
  }, [finishRound, spawnNextTarget, stopLoop]);

  const startGame = useCallback(() => {
    stopLoop();
    clearScheduledCleanups();
    arcadeAudio.playStart();

    scoreRef.current = 0;
    streakRef.current = 0;
    bestStreakRef.current = 0;
    hitsRef.current = 0;
    missesRef.current = 0;
    expiredRef.current = 0;
    reactionSumMsRef.current = 0;
    activeTargetRef.current = null;
    lastPaletteIdRef.current = null;
    lastWholeSecondRef.current = 30;
    lastDisplayTenthRef.current = 300;

    setScore(0);
    setStreak(0);
    setTimeLeftMs(GAME_DURATION_MS);
    setRipples([]);
    setParticles([]);
    setFloatingScores([]);
    setRoundStats(null);
    setActiveTarget(null);

    if (progressBarRef.current) {
      progressBarRef.current.style.transform = 'scaleX(1)';
    }

    const now = performance.now();
    endTimeRef.current = now + GAME_DURATION_MS;
    gameStateRef.current = 'PLAYING';
    setGameState('PLAYING');

    // Measure live arena size on next frame when active play layout mounts
    window.requestAnimationFrame(() => {
      if (arenaRef.current) {
        const rect = arenaRef.current.getBoundingClientRect();
        if (rect.width > 0 && rect.height > 0) {
          arenaSizeRef.current = {width: rect.width, height: rect.height};
        }
      }
      const spawnNow = performance.now();
      endTimeRef.current = spawnNow + GAME_DURATION_MS;
      spawnNextTarget(spawnNow, 0);
      startLoop();
    });
  }, [clearScheduledCleanups, spawnNextTarget, startLoop, stopLoop]);

  const handleTargetHit = useCallback(
    (target: TargetEntity, clientX: number, clientY: number) => {
      if (gameStateRef.current !== 'PLAYING') return;
      if (!activeTargetRef.current || activeTargetRef.current.id !== target.id) return;

      const now = performance.now();
      const reactionMs = Math.max(0, Math.round(now - target.spawnedAt));
      reactionSumMsRef.current += reactionMs;
      hitsRef.current += 1;

      const newStreak = streakRef.current + 1;
      streakRef.current = newStreak;
      if (newStreak > bestStreakRef.current) {
        bestStreakRef.current = newStreak;
      }

      const isBonus = target.kind === 'bonus';
      const pointsEarned = isBonus ? 3 : newStreak >= 5 ? 2 : 1;
      const nextScore = scoreRef.current + pointsEarned;
      scoreRef.current = nextScore;

      setScore(nextScore);
      setStreak(newStreak);

      arcadeAudio.playHit(newStreak, isBonus);
      if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
        navigator.vibrate(isBonus ? [14, 18, 14] : 10);
      }

      const arenaRect = arenaRef.current?.getBoundingClientRect();
      const effectX = arenaRect ? clientX - arenaRect.left : target.x;
      const effectY = arenaRect ? clientY - arenaRect.top : target.y;
      const label = isBonus ? `+${pointsEarned}` : pointsEarned === 2 ? `+2` : `+1`;
      spawnHitEffects(
        effectX,
        effectY,
        target.size,
        target.palette.text,
        label,
        isBonus,
      );

      const elapsedRatio = 1 - Math.max(0, endTimeRef.current - now) / GAME_DURATION_MS;
      spawnNextTarget(now, elapsedRatio);
    },
    [spawnHitEffects, spawnNextTarget],
  );

  const handleArenaMiss = useCallback((e: PointerEvent<HTMLDivElement>) => {
    if (gameStateRef.current !== 'PLAYING') return;
    if (e.target !== e.currentTarget) return;

    missesRef.current += 1;
    streakRef.current = 0;
    setStreak(0);
    setMissFlashKey((k) => k + 1);
    arcadeAudio.playMiss();

    const arenaRect = arenaRef.current?.getBoundingClientRect();
    if (arenaRect) {
      const x = e.clientX - arenaRect.left;
      const y = e.clientY - arenaRect.top;
      const rippleId = nextIdRef.current++;
      setRipples((prev) => [
        ...prev,
        {id: rippleId, x, y, size: 32, color: 'rgba(248, 113, 113, 0.7)'},
      ]);
      scheduleCleanup(() => {
        setRipples((prev) => prev.filter((item) => item.id !== rippleId));
      }, 340);
    }
  }, [scheduleCleanup]);

  const toggleMute = useCallback(() => {
    setMuted((prev) => {
      const next = !prev;
      arcadeAudio.setMuted(next);
      writeMuted(next);
      return next;
    });
  }, []);

  const handleReturnToTitle = useCallback(() => {
    stopLoop();
    clearScheduledCleanups();
    gameStateRef.current = 'TITLE_MENU';
    activeTargetRef.current = null;
    setActiveTarget(null);
    setRoundStats(null);
    setGameState('TITLE_MENU');
  }, [clearScheduledCleanups, stopLoop]);

  const isUrgent = gameState === 'PLAYING' && timeLeftMs > 0 && timeLeftMs <= URGENT_THRESHOLD_MS;
  const formattedTime = (timeLeftMs / 1000).toFixed(1);
  const currentBest = bestScores[difficulty];

  return (
    <div className="flex h-[100dvh] w-full flex-col overflow-hidden bg-[#0b1220] text-[#f8fafc] game-arena-grid">
      {/* Compact Top Bar (keeps mobile sticky chrome well under 15% of viewport) */}
      <header className="relative z-30 shrink-0 border-b border-white/[0.08] bg-[#0b1220]/90 backdrop-blur-md safe-area-top safe-area-x pb-3">
        {gameState === 'PLAYING' ? (
          <div className="mx-auto flex w-full max-w-5xl items-center justify-between gap-3">
            {/* Live Score Counter */}
            <div className="flex min-w-0 flex-col">
              <div className="flex items-baseline gap-2">
                <span className="font-mono text-2xl sm:text-3xl font-bold leading-none tabular-nums text-white">
                  {score}
                </span>
                <span className="text-xs font-medium text-slate-400">Score</span>
              </div>
              <div className="mt-1 h-4 text-[11px] font-medium leading-none text-slate-400 tabular-nums whitespace-nowrap">
                {streak >= 5 ? (
                  <span className="text-amber-300 font-semibold">{streak} streak · +2 pts</span>
                ) : streak >= 2 ? (
                  <span className="text-sky-300">{streak} streak</span>
                ) : (
                  <span>Best {currentBest}</span>
                )}
              </div>
            </div>

            {/* 30-second Countdown Timer */}
            <div
              className={`flex flex-col items-center justify-center ${
                isUrgent ? 'animate-timer-urgent' : ''
              }`}
            >
              <div
                className={`flex items-center gap-1.5 font-mono text-2xl sm:text-3xl font-bold leading-none tabular-nums ${
                  isUrgent ? 'text-[#ff6b4a]' : 'text-white'
                }`}
                aria-live="polite"
                aria-label={`${formattedTime} seconds remaining`}
              >
                {isUrgent ? (
                  <AlertCircle className="h-5 w-5 shrink-0 text-[#ff6b4a]" aria-hidden="true" />
                ) : null}
                <span>{formattedTime}s</span>
              </div>
              <span
                className={`mt-1 text-[11px] font-medium leading-none ${
                  isUrgent ? 'text-[#ff8a70]' : 'text-slate-400'
                }`}
              >
                {isUrgent ? 'Final seconds' : 'Time left'}
              </span>
            </div>

            {/* Controls: Sound & Instant Restart */}
            <div className="flex shrink-0 items-center gap-1">
              <button
                type="button"
                onClick={startGame}
                aria-label="Restart round"
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-300 transition-colors duration-150 hover:bg-white/[0.08] hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-white/80 cursor-pointer"
              >
                <RotateCcw className="h-5 w-5" aria-hidden="true" />
              </button>
              <button
                type="button"
                onClick={toggleMute}
                aria-label={muted ? 'Unmute sound' : 'Mute sound'}
                aria-pressed={muted}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-300 transition-colors duration-150 hover:bg-white/[0.08] hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-white/80 cursor-pointer"
              >
                {muted ? (
                  <VolumeX className="h-5 w-5 text-slate-400" aria-hidden="true" />
                ) : (
                  <Volume2 className="h-5 w-5" aria-hidden="true" />
                )}
              </button>
            </div>
          </div>
        ) : (
          <div className="mx-auto flex w-full max-w-5xl items-center justify-between gap-4">
            <span className="text-lg font-extrabold tracking-[-0.02em] text-white whitespace-nowrap shrink-0">
              TAP MASTER
            </span>
            <button
              type="button"
              onClick={toggleMute}
              aria-label={muted ? 'Unmute sound' : 'Mute sound'}
              aria-pressed={muted}
              className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-300 transition-colors duration-150 hover:bg-white/[0.08] hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-white/80 cursor-pointer"
            >
              {muted ? (
                <VolumeX className="h-5 w-5 text-slate-400" aria-hidden="true" />
              ) : (
                <Volume2 className="h-5 w-5" aria-hidden="true" />
              )}
            </button>
          </div>
        )}

        {/* Compositor-only linear countdown progress bar */}
        {gameState === 'PLAYING' ? (
          <div className="pointer-events-none absolute inset-x-0 bottom-0 h-[3px] bg-white/[0.08]">
            <div
              ref={progressBarRef}
              className={`h-full w-full origin-left transition-colors duration-150 ${
                isUrgent ? 'bg-[#ff5a36]' : 'bg-[#0ea5e9]'
              }`}
              style={{transform: 'scaleX(1)'}}
            />
          </div>
        ) : null}
      </header>

      {/* Main Full-Viewport Play Area */}
      <main className="relative flex-1 overflow-hidden">
        {gameState === 'TITLE_MENU' ? (
          <TitleScreen
            difficulty={difficulty}
            bestScore={currentBest}
            onSelectDifficulty={setDifficulty}
            onStart={startGame}
          />
        ) : null}

        {gameState === 'PLAYING' ? (
          <div
            ref={arenaRef}
            onPointerDown={handleArenaMiss}
            className="relative h-full w-full overflow-hidden touch-game-surface safe-area-bottom"
            role="application"
            aria-label="TAP MASTER game arena"
          >
            {/* Subtle miss feedback flash */}
            {missFlashKey > 0 ? (
              <div
                key={missFlashKey}
                className="pointer-events-none absolute inset-0 bg-red-500/20 animate-miss-flash"
                aria-hidden="true"
              />
            ) : null}

            {activeTarget ? (
              <TargetView
                key={activeTarget.id}
                target={activeTarget}
                onHit={handleTargetHit}
              />
            ) : null}

            <EffectsLayer
              ripples={ripples}
              particles={particles}
              floatingScores={floatingScores}
            />
          </div>
        ) : null}

        {gameState === 'GAME_OVER' && roundStats ? (
          <GameOverScreen
            difficulty={difficulty}
            stats={roundStats}
            bestScore={currentBest}
            onRestart={startGame}
            onChangeDifficulty={handleReturnToTitle}
          />
        ) : null}
      </main>
    </div>
  );
}
