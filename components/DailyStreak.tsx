
import React, { useState } from 'react';

interface DailyStreakProps {
  onClaim: () => void;
  currentDay: number;
}

export const DailyStreak: React.FC<DailyStreakProps> = ({ onClaim, currentDay }) => {
  const [isPressed, setIsPressed] = useState(false);

  const days = [
    { day: 1, reward: '50', icon: 'monetization_on', color: 'text-yellow-400' },
    { day: 2, reward: '100', icon: 'monetization_on', color: 'text-yellow-400' },
    { day: 3, reward: '150', icon: 'monetization_on', color: 'text-yellow-400' },
    { day: 4, reward: '200', icon: 'monetization_on', color: 'text-yellow-400' },
    { day: 5, reward: '300', icon: 'monetization_on', color: 'text-yellow-400' },
    { day: 6, reward: '500', icon: 'monetization_on', color: 'text-yellow-400' },
    { day: 7, reward: 'Mystery', icon: 'card_giftcard', color: 'text-primary' },
  ];

  const handleClaim = () => {
    if (isPressed) return;
    setIsPressed(true);
    setTimeout(() => {
      onClaim();
    }, 550);
  };

  return (
    <div className="fixed inset-0 bg-background-dark/98 backdrop-blur-xl z-[110] flex flex-col items-center p-8 animate-in fade-in zoom-in duration-300">
      <div className="mt-14 text-center mb-12">
        <h2 className="text-white/60 text-xs font-black uppercase tracking-[0.4em] mb-3">DAILY BONUS</h2>
        <h1 className="text-5xl font-black text-white italic tracking-tighter">7 DAY STREAK</h1>
        <p className="text-primary font-bold mt-2 text-lg">Keep it going for bigger rewards!</p>
      </div>

      <div className="grid grid-cols-3 gap-4 w-full mb-10">
        {days.slice(0, 6).map((item) => (
          <div 
            key={item.day}
            className={`relative p-5 rounded-3xl flex flex-col items-center justify-center border-2 transition-all duration-500
              ${item.day <= currentDay 
                ? 'bg-primary/10 border-primary/50 shadow-[0_15px_30px_rgba(25,230,107,0.1)]' 
                : 'bg-white/[0.03] border-white/5 opacity-50'}`}
          >
            <span className="text-[11px] font-black text-white/70 uppercase mb-3 tracking-widest">Day {item.day}</span>
            <span className={`material-icons-round text-3xl mb-1 ${item.day <= currentDay ? item.color : 'text-white/20'}`}>
              {item.icon}
            </span>
            <span className={`text-lg font-black ${item.day <= currentDay ? 'text-white' : 'text-white/20'}`}>
              {item.reward}
            </span>
            {item.day < currentDay && (
              <div className="absolute top-2 right-2">
                <span className="material-icons-round text-primary text-lg">check_circle</span>
              </div>
            )}
          </div>
        ))}
        {/* Day 7 Large Card */}
        <div className={`col-span-3 p-8 rounded-[2.5rem] flex items-center justify-between border-2 transition-all duration-500 mt-2 shadow-2xl
          ${currentDay >= 7 
            ? 'bg-primary/20 border-primary shadow-[0_0_40px_rgba(25,230,107,0.3)]' 
            : 'bg-white/[0.05] border-white/10'}`}>
          <div className="flex flex-col">
            <span className="text-xs font-black text-primary uppercase tracking-[0.3em] mb-1">ULTIMATE PRIZE</span>
            <span className="text-3xl font-black text-white italic">MYSTERY BOX</span>
          </div>
          <div className="flex items-center gap-4">
            <div className="w-20 h-20 bg-primary/20 rounded-3xl flex items-center justify-center border-2 border-primary/40 animate-pulse shadow-lg">
              <span className="material-icons-round text-primary text-5xl">card_giftcard</span>
            </div>
          </div>
        </div>
      </div>

      <button 
        onClick={handleClaim}
        className={`mt-auto w-full font-black text-2xl py-6 rounded-full flex items-center justify-center gap-3 mb-10 select-none transition-all duration-300 border-b-8
          ${isPressed 
            ? 'animate-claim-pop bg-white text-background-dark border-slate-300 shadow-[0_0_60px_rgba(25,230,107,0.6)]' 
            : 'bg-primary border-emerald-700 hover:bg-primary/90 text-background-dark shadow-xl shadow-primary/30 active:scale-95 active:border-b-0'}`}
      >
        <span>{isPressed ? 'REWARD CLAIMED!' : 'CLAIM REWARD'}</span>
        <span className={`material-icons-round text-2xl ${isPressed ? 'animate-star-burst' : ''}`}>
          {isPressed ? 'auto_awesome' : 'auto_awesome'}
        </span>
      </button>

      <p className="text-white/40 text-[11px] font-black uppercase tracking-[0.3em] mb-6">
        STREAK RESETS IN 08:42:15
      </p>
    </div>
  );
};
