
import React, { useEffect, useState } from 'react';

interface VictoryProps {
  level: number;
  coinsEarned: number;
  xpBonus: number;
  foundWords: string[];
  onNext: () => void;
}

const useCountUp = (end: number, duration: number = 1500, delay: number = 0) => {
  const [count, setCount] = useState(0);
  useEffect(() => {
    let startTimestamp: number | null = null;
    let timeoutId: NodeJS.Timeout;
    
    const step = (timestamp: number) => {
      if (!startTimestamp) startTimestamp = timestamp;
      // Easing out function for smoother deceleration
      const rawProgress = Math.min((timestamp - startTimestamp) / duration, 1);
      const progress = 1 - Math.pow(1 - rawProgress, 3); 
      
      setCount(Math.floor(progress * end));
      if (rawProgress < 1) {
        window.requestAnimationFrame(step);
      }
    };

    timeoutId = setTimeout(() => {
      window.requestAnimationFrame(step);
    }, delay);

    return () => clearTimeout(timeoutId);
  }, [end, duration, delay]);
  return count;
};

export const VictoryScreen: React.FC<VictoryProps> = ({ level, coinsEarned, xpBonus, foundWords, onNext }) => {
  const [showStars, setShowStars] = useState(0);
  const displayCoins = useCountUp(coinsEarned, 1500, 500);
  const displayXp = useCountUp(xpBonus, 1500, 1000);
  
  // Stagger stars appearance
  useEffect(() => {
    const t1 = setTimeout(() => setShowStars(1), 300);
    const t2 = setTimeout(() => setShowStars(2), 600);
    const t3 = setTimeout(() => setShowStars(3), 900);
    return () => { clearTimeout(t1); clearTimeout(t2); clearTimeout(t3); };
  }, []);

  return (
    <div className="fixed inset-0 z-[100] flex flex-col items-center justify-center overflow-hidden">
      {/* Dynamic Backgrounds */}
      <div className="absolute inset-0 bg-background-dark/95 backdrop-blur-xl -z-20"></div>
      
      {/* Rotating Sunburst / Light rays */}
      <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[150vw] h-[150vw] max-w-[800px] max-h-[800px] opacity-20 pointer-events-none -z-10 animate-spin-slow" style={{ animationDuration: '20s', backgroundImage: 'conic-gradient(from 0deg, transparent 0deg 15deg, #19e66b 15deg 30deg, transparent 30deg 45deg, #19e66b 45deg 60deg, transparent 60deg 75deg, #19e66b 75deg 90deg, transparent 90deg 105deg, #19e66b 105deg 120deg, transparent 120deg 135deg, #19e66b 135deg 150deg, transparent 150deg 165deg, #19e66b 165deg 180deg, transparent 180deg 195deg, #19e66b 195deg 210deg, transparent 210deg 225deg, #19e66b 225deg 240deg, transparent 240deg 255deg, #19e66b 255deg 270deg, transparent 270deg 285deg, #19e66b 285deg 300deg, transparent 300deg 315deg, #19e66b 315deg 330deg, transparent 330deg 345deg, #19e66b 345deg 360deg)' }}></div>
      <div className="absolute top-1/4 w-[60vw] h-[60vw] bg-primary/30 rounded-full blur-[80px] pointer-events-none z-0"></div>

      <div className="mt-4 sm:mt-12 flex flex-col items-center flex-shrink-0 relative z-10 animate-in zoom-in-75 duration-500">
        {/* Animated Stars */}
        <div className="flex items-end justify-center gap-1.5 sm:gap-2 mb-2 sm:mb-4 h-16 sm:h-20">
          <span className={`material-icons-round text-4xl sm:text-6xl -rotate-12 transition-all duration-500 transform ${showStars >= 1 ? 'text-yellow-400 drop-shadow-[0_0_15px_rgba(250,204,21,0.8)] scale-100 opacity-100 translate-y-0' : 'text-gray-600 scale-50 opacity-0 translate-y-10'}`}>star</span>
          <span className={`material-icons-round text-6xl sm:text-8xl transition-all duration-500 transform delay-100 ${showStars >= 2 ? 'text-yellow-400 drop-shadow-[0_0_30px_rgba(250,204,21,1)] scale-110 opacity-100 -translate-y-2 sm:-translate-y-4' : 'text-gray-600 scale-50 opacity-0 translate-y-10'}`}>star</span>
          <span className={`material-icons-round text-4xl sm:text-6xl rotate-12 transition-all duration-500 transform delay-200 ${showStars >= 3 ? 'text-yellow-400 drop-shadow-[0_0_15px_rgba(250,204,21,0.8)] scale-100 opacity-100 translate-y-0' : 'text-gray-600 scale-50 opacity-0 translate-y-10'}`}>star</span>
        </div>
        
        <h1 className="text-3xl sm:text-5xl font-extrabold text-white tracking-tight text-center drop-shadow-md leading-tight">
          Level {level} <br/>
          <span className="text-transparent bg-clip-text bg-gradient-to-b from-primary to-[#10b957] text-4xl sm:text-6xl drop-shadow-[0_5px_5px_rgba(0,0,0,0.5)]">CLEAR!</span>
        </h1>
        <div className="mt-2 sm:mt-4 bg-primary/20 text-primary px-4 sm:px-6 py-1 sm:py-1.5 rounded-full border border-primary/50 font-black uppercase tracking-widest text-[10px] sm:text-sm shadow-[0_0_20px_rgba(25,230,107,0.3)] animate-pulse">
          Awesome Job!
        </div>
      </div>

      <div className="flex-1 w-full flex flex-col items-center justify-center p-4 sm:p-6 z-10 w-full max-w-md min-h-0">
        {/* Rewards Panel */}
        <div className="w-full glass-panel rounded-2xl sm:rounded-[2rem] p-4 sm:p-6 border border-white/20 shadow-2xl flex-shrink-0 animate-in slide-in-from-bottom-8 fade-in duration-700 delay-300 fill-mode-both bg-white/[0.02]">
          <div className="flex justify-between items-center mb-4 sm:mb-8 gap-3 sm:gap-4">
            <div className="flex flex-col items-center flex-1 bg-black/20 p-3 sm:p-4 rounded-xl border border-white/5">
              <div className="flex items-center gap-1.5 sm:gap-2 mb-1 sm:mb-2">
                <div className="relative">
                  <span className="material-icons-round text-yellow-400 text-2xl sm:text-4xl drop-shadow-[0_0_15px_rgba(250,204,21,0.6)]">monetization_on</span>
                  {displayCoins === coinsEarned && (
                     <div className="absolute inset-0 bg-yellow-400 rounded-full animate-ping opacity-30"></div>
                  )}
                </div>
                <span className="text-xl sm:text-3xl font-black text-white w-[50px] sm:w-[60px] text-left">+{displayCoins}</span>
              </div>
              <span className="text-white/60 text-[9px] sm:text-xs font-bold uppercase tracking-widest text-center truncate">Coins Earned</span>
            </div>
            
            <div className="flex flex-col items-center flex-1 bg-black/20 p-3 sm:p-4 rounded-xl border border-white/5">
              <div className="flex items-center gap-1.5 sm:gap-2 mb-1 sm:mb-2">
                <div className="relative">
                  <span className="material-icons-round text-blue-400 text-2xl sm:text-4xl drop-shadow-[0_0_15px_rgba(96,165,250,0.6)]">bolt</span>
                  {displayXp === xpBonus && (
                     <div className="absolute inset-0 bg-blue-400 rounded-full animate-ping opacity-30"></div>
                  )}
                </div>
                <span className="text-xl sm:text-3xl font-black text-white w-[50px] sm:w-[60px] text-left">+{displayXp}</span>
              </div>
              <span className="text-white/60 text-[9px] sm:text-xs font-bold uppercase tracking-widest">XP Bonus</span>
            </div>
          </div>

          <div className="w-full mt-1 sm:mt-2">
            <div className="flex justify-between items-center mb-2 sm:mb-3">
              <span className="text-white/80 text-[10px] sm:text-sm font-black uppercase tracking-wider">Level {level}</span>
              <span className="text-primary text-[10px] sm:text-sm font-black uppercase tracking-wider drop-shadow-[0_0_8px_rgba(25,230,107,0.5)]">Level {level + 1}</span>
            </div>
            <div className="h-3 sm:h-5 w-full bg-black/40 rounded-full border border-white/10 overflow-hidden shadow-inner p-0.5">
              <div 
                className="h-full bg-gradient-to-r from-primary/60 to-primary rounded-full transition-all ease-out duration-1000 shadow-[0_0_15px_rgba(25,230,107,0.6)] relative"
                style={{ 
                   width: displayXp > 0 ? `${Math.min(100, 30 + (displayXp / xpBonus) * 55)}%` : '30%',
                   transitionDuration: '0.1s'
                }}
              >
                 <div className="absolute inset-0 bg-[linear-gradient(90deg,transparent,rgba(255,255,255,0.4),transparent)] -translate-x-full animate-[shimmer_1.5s_infinite]"></div>
              </div>
            </div>
            <p className="text-center text-white/40 text-[8px] sm:text-[9px] mt-1.5 sm:mt-2 font-bold uppercase tracking-widest">
              {displayXp === xpBonus ? 'Ready for next rank!' : 'Filling up...'}
            </p>
          </div>
        </div>

        {/* Found Words Grid */}
        <div className="w-full mt-4 sm:mt-6 flex-shrink-1 min-h-0 overflow-hidden flex flex-col animate-in slide-in-from-bottom-4 fade-in duration-700 delay-700 fill-mode-both">
          <p className="text-white/40 text-[9px] sm:text-xs font-black uppercase tracking-[0.2em] mb-2 sm:mb-3 text-center flex items-center justify-center gap-2 flex-shrink-0">
            <span className="h-[1px] w-8 bg-white/20"></span>
            Words Mastered
            <span className="h-[1px] w-8 bg-white/20"></span>
          </p>
          <div className="flex flex-wrap justify-center gap-1.5 sm:gap-2 overflow-y-auto no-scrollbar pb-2 min-h-0">
            {foundWords.map((word, i) => (
              <span 
                key={i} 
                className="bg-white/5 border border-white/10 px-2.5 sm:px-4 py-1 sm:py-2 rounded-lg sm:rounded-xl text-white font-bold text-[10px] sm:text-xs tracking-widest uppercase shadow-sm transition-all hover:bg-white/10 hover:border-white/30 cursor-default"
              >
                {word}
              </span>
            ))}
          </div>
        </div>
      </div>

      {/* Action Buttons */}
      <div className="w-full max-w-md px-4 sm:px-6 pb-6 sm:pb-8 z-10 space-y-2.5 sm:space-y-3 animate-in slide-in-from-bottom-8 fade-in duration-700 delay-1000 fill-mode-both mt-auto">
        <button 
          onClick={onNext}
          className="w-full bg-gradient-to-b from-[#21f77d] to-[#14bd54] hover:brightness-110 text-background-dark font-black text-base sm:text-xl py-3.5 sm:py-5 rounded-2xl shadow-[0_10px_20px_rgba(25,230,107,0.3)] sm:shadow-[0_15px_30px_rgba(25,230,107,0.3)] transition active:scale-95 active:shadow-[0_5px_15px_rgba(25,230,107,0.3)] flex items-center justify-center gap-2 border-[2px] sm:border-[3px] border-white/20"
        >
          <span className="tracking-wider">CONTINUE</span>
          <span className="material-icons-round text-xl sm:text-2xl">arrow_forward_ios</span>
        </button>
        <button className="w-full bg-white/[0.05] hover:bg-white/[0.1] text-white font-bold text-xs sm:text-base py-3 sm:py-3.5 rounded-2xl border border-white/10 flex items-center justify-center gap-2 sm:gap-3 transition active:scale-95 backdrop-blur-md">
          <span className="material-icons-round text-blue-400 text-base sm:text-lg">share</span>
          <span className="tracking-wide">BRAG TO FRIENDS</span>
          <span className="flex items-center gap-1 bg-yellow-400/20 border border-yellow-400/30 text-yellow-400 px-1.5 sm:px-2 py-0.5 rounded-full text-[10px] sm:text-xs font-black shadow-[0_0_10px_rgba(250,204,21,0.2)]">
            +50 <span className="material-icons-round text-[9px] sm:text-[10px]">monetization_on</span>
          </span>
        </button>
      </div>
    </div>
  );
};
