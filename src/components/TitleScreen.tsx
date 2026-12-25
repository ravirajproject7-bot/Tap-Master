import {Play, Star} from 'lucide-react';
import {DIFFICULTY_CONFIGS, DIFFICULTY_ORDER} from '../game/constants';
import type {Difficulty} from '../game/types';

interface TitleScreenProps {
  difficulty: Difficulty;
  bestScore: number;
  onSelectDifficulty: (difficulty: Difficulty) => void;
  onStart: () => void;
}

export function TitleScreen({
  difficulty,
  bestScore,
  onSelectDifficulty,
  onStart,
}: TitleScreenProps) {
  const activeConfig = DIFFICULTY_CONFIGS[difficulty];

  return (
    <div className="flex h-full w-full flex-col items-center justify-center px-6 py-8">
      <div className="flex w-full max-w-md flex-col items-center text-center">
        {/* Crisp geometric arcade emblem */}
        <div
          className="mb-6 relative flex h-20 w-20 items-center justify-center rounded-full bg-[#ff5a36] shadow-[0_14px_38px_rgba(255,90,54,0.34)]"
          aria-hidden="true"
        >
          <span className="flex h-13 w-13 items-center justify-center rounded-full bg-[#f8fafc]">
            <span className="flex h-7 w-7 items-center justify-center rounded-full bg-[#0b1220]">
              <span className="h-2.5 w-2.5 rounded-full bg-[#f59e0b]" />
            </span>
          </span>
        </div>

        <h1 className="text-[clamp(2.5rem,9vw,4rem)] font-extrabold leading-[0.98] tracking-[-0.03em] text-white [text-wrap:balance]">
          TAP MASTER
        </h1>

        <p className="mt-3 max-w-xs text-[15px] leading-relaxed text-slate-300">
          Tap every colorful target before the 30-second clock hits zero.
        </p>

        {/* Quiet unboxed rule summary */}
        <div className="mt-4 flex flex-wrap items-center justify-center gap-x-2.5 gap-y-1 text-xs font-medium text-slate-400">
          <span>30s round</span>
          <span aria-hidden="true">·</span>
          <span>5+ streak scores +2</span>
          <span aria-hidden="true">·</span>
          <span className="inline-flex items-center gap-1 text-amber-300">
            <Star className="h-3.5 w-3.5 fill-amber-300" aria-hidden="true" />
            Gold scores +3
          </span>
        </div>

        {/* Difficulty segmented control */}
        <div
          className="mt-7 grid w-full grid-cols-3 gap-1 rounded-xl bg-white/[0.06] p-1 border border-white/[0.08]"
          role="radiogroup"
          aria-label="Game difficulty"
        >
          {DIFFICULTY_ORDER.map((mode) => {
            const config = DIFFICULTY_CONFIGS[mode];
            const isActive = mode === difficulty;
            return (
              <button
                key={mode}
                type="button"
                role="radio"
                aria-checked={isActive}
                onClick={() => onSelectDifficulty(mode)}
                className={`min-h-[44px] rounded-lg px-3 py-2 text-sm font-semibold whitespace-nowrap transition-colors duration-150 focus:outline-none focus-visible:ring-2 focus-visible:ring-white/80 cursor-pointer ${
                  isActive
                    ? 'bg-white text-[#0b1220] shadow-sm'
                    : 'text-slate-300 hover:text-white hover:bg-white/[0.05]'
                }`}
              >
                {config.label}
              </button>
            );
          })}
        </div>

        <p className="mt-2.5 text-xs text-slate-400 tabular-nums">
          {activeConfig.description}
          {bestScore > 0 ? (
            <>
              <span className="mx-2" aria-hidden="true">·</span>
              <span className="text-slate-200 font-medium">
                Best {bestScore}
              </span>
            </>
          ) : null}
        </p>

        {/* Primary Start Game CTA */}
        <button
          type="button"
          onClick={onStart}
          className="mt-7 flex min-h-[56px] w-full items-center justify-center gap-2.5 rounded-xl bg-[#ff5a36] px-8 py-3.5 text-base font-bold text-white shadow-[0_12px_30px_rgba(255,90,54,0.38)] transition-transform duration-150 hover:bg-[#ff6d4c] active:scale-[0.97] focus:outline-none focus-visible:ring-2 focus-visible:ring-white focus-visible:ring-offset-2 focus-visible:ring-offset-[#0b1220] whitespace-nowrap cursor-pointer"
        >
          <Play className="h-5 w-5 fill-current" aria-hidden="true" />
          Start Game
        </button>
      </div>
    </div>
  );
}
