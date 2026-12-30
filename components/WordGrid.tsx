
import React from 'react';

interface WordGridProps {
  targetWords: string[];
  solvedWords: string[];
  activeWord: string;
  timeLeft: number;
  baseTime: number;
}

export const WordGrid: React.FC<WordGridProps> = ({ targetWords, solvedWords, activeWord, timeLeft, baseTime }) => {
  const isLowTime = timeLeft < 10;

  return (
    <div className="flex flex-col items-stretch gap-1 sm:gap-3 w-full max-w-sm mx-auto py-0 sm:py-6 h-full justify-center min-h-0 overflow-hidden relative z-10">
      {targetWords.sort((a, b) => a.length - b.length).map((word, wIdx) => {
        const isSolved = solvedWords.includes(word);
        const isPreviewed = !isSolved && activeWord && word.startsWith(activeWord);

        return (
          <div 
            key={wIdx} 
            className="flex items-center justify-center gap-1 sm:gap-4 group flex-shrink min-h-0 transition-all duration-300 transform"
            style={{ opacity: isSolved ? 1 : 0.9, transform: isSolved ? 'scale(1.02)' : 'scale(1)' }}
          >
            {/* Word Slots */}
            <div className="flex gap-1 sm:gap-1.5 flex-shrink min-w-0">
              {word.split('').map((char, cIdx) => {
                const isCurrentActiveChar = isPreviewed && cIdx === activeWord.length - 1;
                const isPartOfActiveTrail = isPreviewed && cIdx < activeWord.length;

                return (
                  <div
                    key={cIdx}
                    style={{ 
                      animationDelay: isSolved ? `${cIdx * 70}ms` : '0ms',
                      transitionDelay: isPartOfActiveTrail ? `${cIdx * 30}ms` : '0ms'
                    }}
                    className={`w-[8vw] h-[8vw] max-w-[2rem] max-h-[2rem] sm:max-w-none sm:max-h-none sm:w-11 sm:h-11 md:w-12 md:h-12 rounded-lg flex items-center justify-center text-base sm:text-2xl font-black border-2 transition-all duration-500 flex-shrink-0
                      ${isSolved 
                        ? 'bg-primary text-background-dark border-primary animate-word-solve after:content-[""] after:animate-solved-idle after:absolute after:inset-0 after:rounded-lg' 
                        : isCurrentActiveChar
                          ? 'bg-primary text-background-dark border-white scale-115 shadow-[0_0_25px_rgba(25,230,107,0.8)] z-10 animate-active-pulse'
                          : isPartOfActiveTrail
                            ? 'bg-primary/40 text-white border-primary scale-110 shadow-[0_0_15px_rgba(25,230,107,0.4)]'
                            : 'bg-white/[0.07] border-white/20 text-white/10 scale-95 shadow-inner'}`}
                  >
                    {(isSolved || isPartOfActiveTrail) ? char : ''}
                  </div>
                );
              })}
            </div>

            {/* Per-Word Status Badge */}
            <div className={`flex-shrink-0 min-w-[40px] sm:min-w-[60px] h-6 sm:h-11 flex items-center justify-center rounded-xl border-[1.5px] sm:border-2 transition-all duration-500
              ${isSolved 
                ? 'bg-primary/20 border-primary text-primary shadow-lg shadow-primary/10' 
                : isLowTime 
                  ? 'bg-rose-500/20 border-rose-500 text-rose-500 animate-pulse' 
                  : 'bg-white/5 border-white/10 text-white/40'}`}>
              {isSolved ? (
                <span className="material-icons-round text-base sm:text-xl font-black">check_circle</span>
              ) : (
                <span className={`text-[10px] sm:text-xs font-black tracking-tighter ${isLowTime ? 'animate-bounce' : ''}`}>
                  {timeLeft}s
                </span>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
};