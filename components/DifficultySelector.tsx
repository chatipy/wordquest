
import React from 'react';
import { Difficulty } from '../types';
import { DIFFICULTY_COLORS, DIFFICULTY_BG } from '../constants';

interface DifficultySelectorProps {
  onSelect: (difficulty: Difficulty) => void;
  onClose: () => void;
  currentDifficulty: Difficulty;
}

export const DifficultySelector: React.FC<DifficultySelectorProps> = ({ onSelect, onClose, currentDifficulty }) => {
  const options = [
    { key: Difficulty.EASY, label: 'Easy', desc: '3 Letters • 60s Timer', icon: 'sentiment_satisfied' },
    { key: Difficulty.MEDIUM, label: 'Medium', desc: '5 Letters • 45s Timer', icon: 'sentiment_neutral' },
    { key: Difficulty.HARD, label: 'Hard', desc: '6 Letters • 30s Timer', icon: 'sentiment_dissatisfied' },
    { key: Difficulty.INSANE, label: 'Insane', desc: '7 Letters • 20s Timer', icon: 'whatshot' },
  ];

  return (
    <div className="fixed inset-0 bg-background-dark/95 backdrop-blur-2xl z-[120] flex flex-col items-center p-6 sm:p-8 animate-in fade-in zoom-in duration-300 overflow-y-auto">
      <header className="w-full max-w-sm flex justify-between items-center mb-8 sm:mb-12 mt-4 sm:mt-8 flex-shrink-0">
        <h1 className="text-2xl sm:text-3xl font-black text-white italic tracking-tighter">SELECT CHALLENGE</h1>
        <button onClick={onClose} className="w-10 h-10 sm:w-12 sm:h-12 glass-panel rounded-full flex items-center justify-center border-white/20">
          <span className="material-icons-round text-white">close</span>
        </button>
      </header>

      <div className="w-full max-w-sm space-y-3 sm:space-y-4 mb-8">
        {options.map((opt) => (
          <button
            key={opt.key}
            onClick={() => onSelect(opt.key)}
            className={`w-full p-4 sm:p-6 rounded-2xl sm:rounded-[2rem] border-2 transition-all duration-300 flex items-center gap-4 sm:gap-6 text-left group active:scale-[0.98]
              ${currentDifficulty === opt.key 
                ? `${DIFFICULTY_BG[opt.key]} border-primary shadow-[0_0_40px_rgba(25,230,107,0.2)]` 
                : 'bg-white/5 border-white/10 hover:border-white/30'}`}
          >
            <div className={`w-12 h-12 sm:w-16 sm:h-16 rounded-xl sm:rounded-2xl flex items-center justify-center border-2 transition-colors flex-shrink-0
              ${currentDifficulty === opt.key ? 'bg-primary/20 border-primary' : 'bg-white/5 border-white/10'}`}>
              <span className={`material-icons-round text-2xl sm:text-4xl ${DIFFICULTY_COLORS[opt.key]}`}>
                {opt.icon}
              </span>
            </div>
            <div className="flex-1 min-w-0">
              <p className={`text-base sm:text-xl font-black uppercase tracking-widest ${DIFFICULTY_COLORS[opt.key]}`}>
                {opt.label}
              </p>
              <p className="text-white/40 text-[9px] sm:text-[11px] font-bold uppercase tracking-widest mt-1">
                {opt.desc}
              </p>
            </div>
            {currentDifficulty === opt.key && (
              <span className="material-icons-round text-primary text-2xl sm:text-3xl flex-shrink-0">check_circle</span>
            )}
          </button>
        ))}
      </div>

      <p className="mt-auto py-6 text-white/30 text-[9px] sm:text-[10px] font-bold uppercase tracking-[0.3em] text-center max-w-[240px] flex-shrink-0">
        HIGHER DIFFICULTIES GRANT UP TO 4X COIN BONUSES
      </p>
    </div>
  );
};
