export type GameState = 'TITLE_MENU' | 'PLAYING' | 'GAME_OVER';

export type Difficulty = 'easy' | 'classic' | 'pro';

export type TargetKind = 'standard' | 'bonus';

export interface TargetPalette {
  id: string;
  outer: string;
  middle: string;
  core: string;
  ring: string;
  text: string;
}

export interface TargetEntity {
  id: number;
  x: number;
  y: number;
  size: number;
  kind: TargetKind;
  palette: TargetPalette;
  points: number;
  spawnedAt: number;
  lifetimeMs: number;
}

export interface BurstParticle {
  id: number;
  x: number;
  y: number;
  dx: number;
  dy: number;
  size: number;
  color: string;
}

export interface RippleEffect {
  id: number;
  x: number;
  y: number;
  size: number;
  color: string;
}

export interface FloatingScore {
  id: number;
  x: number;
  y: number;
  label: string;
  color: string;
}

export interface DifficultyConfig {
  id: Difficulty;
  label: string;
  description: string;
  baseSize: number;
  minSize: number;
  lifetimeMs: number;
  bonusChance: number;
}

export interface RoundStats {
  score: number;
  hits: number;
  misses: number;
  expired: number;
  bestStreak: number;
  avgReactionMs: number | null;
  isNewBest: boolean;
  previousBest: number;
}
