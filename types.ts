
export enum GameView {
  MAIN = 'MAIN',
  LEADERBOARD = 'LEADERBOARD',
  DAILY_SPIN = 'DAILY_SPIN',
  VICTORY = 'VICTORY',
  DAILY_STREAK = 'DAILY_STREAK',
  DIFFICULTY_SELECT = 'DIFFICULTY_SELECT',
  SETTINGS = 'SETTINGS'
}

export enum Difficulty {
  EASY = 'EASY',
  MEDIUM = 'MEDIUM',
  HARD = 'HARD',
  INSANE = 'INSANE'
}

export interface Player {
  id: string;
  name: string;
  rank: number;
  points: number;
  level: number;
  avatar: string;
  country: string;
  league: string;
}

export interface LevelData {
  id: number;
  difficulty: Difficulty;
  letters: string[];
  words: string[];
  baseTime: number;
}

export interface GameState {
  currentLevel: number;
  coins: number;
  xp: number;
  solvedWords: string[];
  foundBonusWords: string[];
  lastResult?: {
    time: string;
    accuracy: number;
    bonusCount: number;
  };
}
