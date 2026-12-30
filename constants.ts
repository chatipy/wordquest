
import { LevelData, Player, Difficulty } from './types';

export const LEVELS: LevelData[] = [
  {
    id: 1,
    difficulty: Difficulty.EASY,
    letters: ['C', 'A', 'T'],
    words: ['CAT', 'ACT'],
    baseTime: 60
  },
  {
    id: 42,
    difficulty: Difficulty.MEDIUM,
    letters: ['S', 'T', 'A', 'R', 'E'],
    words: ['STAR', 'STARE', 'RATE', 'TEAR', 'ART', 'EAT', 'SEA'],
    baseTime: 45
  },
  {
    id: 43,
    difficulty: Difficulty.HARD,
    letters: ['F', 'O', 'R', 'E', 'S', 'T'],
    words: ['FOREST', 'FORTE', 'STORE', 'TREE', 'FREE', 'SOFT', 'REST'],
    baseTime: 30
  },
  {
    id: 44,
    difficulty: Difficulty.INSANE,
    letters: ['P', 'L', 'A', 'N', 'E', 'T', 'S'],
    words: ['PLANETS', 'PLANET', 'PLANES', 'PLANS', 'PLANE', 'PLATE', 'PANTS', 'PANEL', 'LEAST', 'STALE'],
    baseTime: 20
  }
];

export const MOCK_LEADERBOARD: Player[] = [
  { id: '1', name: 'Alex_Zen', rank: 1, points: 52100, level: 95, avatar: 'https://picsum.photos/seed/p1/100/100', country: '🇺🇸', league: 'Grandmaster' },
  { id: '2', name: 'MarcusV', rank: 2, points: 48290, level: 92, avatar: 'https://picsum.photos/seed/p2/100/100', country: '🇧🇷', league: 'Elite' },
  { id: '3', name: 'Elena_Q', rank: 3, points: 45920, level: 90, avatar: 'https://picsum.photos/seed/p3/100/100', country: '🇷🇺', league: 'Elite' },
  { id: '4', name: 'Hiroshi.K', rank: 4, points: 42800, level: 88, avatar: 'https://picsum.photos/seed/p4/100/100', country: '🇯🇵', league: 'Pro' },
  { id: '5', name: 'Dev_Sarah', rank: 5, points: 41250, level: 85, avatar: 'https://picsum.photos/seed/p5/100/100', country: '🇬🇧', league: 'Pro' },
];

export const DIFFICULTY_COLORS = {
  [Difficulty.EASY]: 'text-emerald-400',
  [Difficulty.MEDIUM]: 'text-amber-400',
  [Difficulty.HARD]: 'text-orange-500',
  [Difficulty.INSANE]: 'text-rose-500',
};

export const DIFFICULTY_BG = {
  [Difficulty.EASY]: 'bg-emerald-500/20 border-emerald-500/30',
  [Difficulty.MEDIUM]: 'bg-amber-500/20 border-amber-500/30',
  [Difficulty.HARD]: 'bg-orange-500/20 border-orange-500/30',
  [Difficulty.INSANE]: 'bg-rose-500/20 border-rose-500/30',
};
