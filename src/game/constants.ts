import type {Difficulty, DifficultyConfig, TargetPalette} from './types';

export const GAME_DURATION_MS = 30_000;
export const URGENT_THRESHOLD_MS = 5_000;
export const BEST_SCORE_STORAGE_KEY = 'tap_master_best_scores_v1';
export const MUTE_STORAGE_KEY = 'tap_master_muted_v1';

export const DIFFICULTY_CONFIGS: Record<Difficulty, DifficultyConfig> = {
  easy: {
    id: 'easy',
    label: 'Easy',
    description: 'Larger targets · 2.8s',
    baseSize: 84,
    minSize: 70,
    lifetimeMs: 2800,
    bonusChance: 0.16,
  },
  classic: {
    id: 'classic',
    label: 'Classic',
    description: 'Balanced pace · 2.2s',
    baseSize: 72,
    minSize: 58,
    lifetimeMs: 2200,
    bonusChance: 0.18,
  },
  pro: {
    id: 'pro',
    label: 'Pro',
    description: 'Fast & nimble · 1.5s',
    baseSize: 60,
    minSize: 50,
    lifetimeMs: 1550,
    bonusChance: 0.22,
  },
};

export const DIFFICULTY_ORDER: Difficulty[] = ['easy', 'classic', 'pro'];

export const STANDARD_PALETTES: TargetPalette[] = [
  {
    id: 'coral',
    outer: '#ff5a36',
    middle: '#f8fafc',
    core: '#ff5a36',
    ring: '#ff8a70',
    text: '#ff5a36',
  },
  {
    id: 'emerald',
    outer: '#10b981',
    middle: '#f8fafc',
    core: '#059669',
    ring: '#6ee7b7',
    text: '#34d399',
  },
  {
    id: 'sky',
    outer: '#0ea5e9',
    middle: '#f8fafc',
    core: '#0284c7',
    ring: '#7dd3fc',
    text: '#38bdf8',
  },
  {
    id: 'berry',
    outer: '#ec4899',
    middle: '#f8fafc',
    core: '#db2777',
    ring: '#f9a8d4',
    text: '#f472b6',
  },
];

export const BONUS_PALETTE: TargetPalette = {
  id: 'gold',
  outer: '#f59e0b',
  middle: '#fffbeb',
  core: '#d97706',
  ring: '#fde68a',
  text: '#fbbf24',
};
