import {RotateCcw, Trophy} from 'lucide-react';
import type {Difficulty, RoundStats} from '../game/types';
import {DIFFICULTY_CONFIGS} from '../game/constants';

interface GameOverScreenProps {
  difficulty: Difficulty;
  stats: RoundStats;
  bestScore: number;
  onRestart: () => void;
  onChangeDifficulty: () => void;
}

export function GameOverScreen({
  difficulty,
  stats,
  bestScore,
  onRestart,
  onChangeDifficulty,
}: GameOverScreenProps) {
  const totalTaps = stats.hits + stats.misses;
  const accuracy = totalTaps > 0 ? Math.round((stats.hits / totalTaps) * 100) : 0;

  return (
    <div className="flex h-full w-full flex-col items-center justify-center px-6 py-8">
      <div className="w-full max-w-sm rounded-2xl border border-white/10 bg-[#111a2e]/95 p-6 text-center shadow-[0_24px_64px_rgba(0,0,0,0.55)]">
        <p className="text-sm font-semibold tracking-wide text-slate-300">
          Time&apos;s Up · {DIFFICULTY_CONFIGS[difficulty].label}
        </p>

        <div className="mt-4 flex flex-col items-center">
          <span className="font-mono text-[clamp(3.25rem,12vw,4.5rem)] font-bold leading-none tabular-nums text-white">
            {stats.score}
          </span>
          <span className="mt-1.5 text-sm font-medium text-slate-400">
            Final Score
          </span>

          {stats.isNewBest ? (
            <div className="mt-3 inline-flex items-center gap-1.5 text-sm font-semibold text-amber-300">
              <Trophy className="h-4 w-4" aria-hidden="true" />
              <span>New Best Record</span>
            </div>
          ) : (
            <p className="mt-3 text-sm text-slate-400 tabular-nums">
              Best Score: <span className="font-semibold text-slate-200">{bestScore}</span>
            </p>
          )}
        </div>

        {/* Clean tabular stat grid separated by hairlines */}
        <div className="mt-6 grid grid-cols-2 divide-x divide-y divide-white/10 rounded-xl border border-white/10 bg-white/[0.02] text-center">
          <div className="px-3 py-3.5">
            <div className="font-mono text-xl font-bold tabular-nums text-white">
              {stats.hits}
            </div>
            <div className="mt-0.5 text-xs text-slate-400">Targets Hit</div>
          </div>
          <div className="px-3 py-3.5">
            <div className="font-mono text-xl font-bold tabular-nums text-white">
              {accuracy}%
            </div>
            <div className="mt-0.5 text-xs text-slate-400">Accuracy</div>
          </div>
          <div className="px-3 py-3.5">
            <div className="font-mono text-xl font-bold tabular-nums text-white">
              {stats.bestStreak}
            </div>
            <div className="mt-0.5 text-xs text-slate-400">Best Streak</div>
          </div>
          <div className="px-3 py-3.5">
            <div className="font-mono text-xl font-bold tabular-nums text-white">
              {stats.avgReactionMs !== null ? `${stats.avgReactionMs}ms` : '—'}
            </div>
            <div className="mt-0.5 text-xs text-slate-400">Avg Tap</div>
          </div>
        </div>

        <div className="mt-6 flex flex-col gap-2.5">
          <button
            type="button"
            onClick={onRestart}
            className="flex min-h-[54px] w-full items-center justify-center gap-2 rounded-xl bg-[#ff5a36] px-6 py-3 text-base font-bold text-white shadow-[0_12px_28px_rgba(255,90,54,0.34)] transition-transform duration-150 hover:bg-[#ff6d4c] active:scale-[0.97] focus:outline-none focus-visible:ring-2 focus-visible:ring-white focus-visible:ring-offset-2 focus-visible:ring-offset-[#111a2e] whitespace-nowrap cursor-pointer"
          >
            <RotateCcw className="h-5 w-5" aria-hidden="true" />
            Restart
          </button>

          <button
            type="button"
            onClick={onChangeDifficulty}
            className="min-h-[44px] w-full rounded-xl px-4 py-2 text-sm font-medium text-slate-300 transition-colors duration-150 hover:bg-white/[0.06] hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-white/80 whitespace-nowrap cursor-pointer"
          >
            Change Difficulty
          </button>
        </div>
      </div>
    </div>
  );
}
