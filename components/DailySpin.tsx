
import React, { useState } from 'react';

export const DailySpin: React.FC<{ onClose: () => void, onWin: (coins: number) => void }> = ({ onClose, onWin }) => {
  const [spinning, setSpinning] = useState(false);
  const [rotation, setRotation] = useState(0);
  const [showPrize, setShowPrize] = useState(false);

  const startSpin = () => {
    if (spinning) return;
    setSpinning(true);
    setShowPrize(false);
    
    // Add multiple full rotations plus a random offset
    const extraRot = 1800 + Math.floor(Math.random() * 360);
    setRotation(prev => prev + extraRot);
    
    // Transition matches the 3000ms duration
    setTimeout(() => {
      setSpinning(false);
      setShowPrize(true);
      setTimeout(() => onWin(250), 1200);
    }, 3000);
  };

  return (
    <div className="fixed inset-0 bg-slate-950 z-[100] flex flex-col items-center p-6 animate-in fade-in duration-300 overflow-y-auto">
      <div className="w-full max-w-md flex justify-between items-center mb-8 flex-shrink-0">
        <div className="flex items-center gap-2 bg-slate-800 px-4 py-2 rounded-full border border-white/20">
          <span className="material-icons-round text-yellow-400 text-lg">monetization_on</span>
          <span className="font-black text-white text-base">1,250</span>
        </div>
        <button onClick={onClose} className="w-12 h-12 rounded-full bg-slate-800 flex items-center justify-center border border-white/10 hover:bg-slate-700 transition-colors">
          <span className="material-icons-round text-white">close</span>
        </button>
      </div>

      <h1 className="text-3xl sm:text-4xl font-black tracking-tight mb-2 text-white flex-shrink-0 text-center">DAILY SPIN</h1>
      <div className="inline-flex items-center gap-2 bg-yellow-400/20 border border-yellow-400/50 px-5 py-2 rounded-full mb-8 sm:mb-12 flex-shrink-0">
        <span className="material-icons-round text-yellow-400 text-sm">timer</span>
        <span className="text-[10px] sm:text-xs font-bold text-yellow-300 uppercase tracking-widest">Next Free Spin in: 14:22:10</span>
      </div>

      <div className="relative mt-4 mb-8 sm:mb-16 flex-shrink-0 scale-75 sm:scale-100">
        {/* Pointer */}
        <div className={`absolute -top-6 left-1/2 -translate-x-1/2 z-30 w-10 h-12 bg-white rounded-t-lg transition-transform ${spinning ? 'animate-bounce' : ''}`} 
             style={{ clipPath: 'polygon(100% 0, 0 0, 50% 100%)' }}></div>
        
        {/* Outer Ring */}
        <div className="absolute inset-[-15px] rounded-full border-[10px] border-slate-900 shadow-[0_0_60px_rgba(25,230,107,0.2)]"></div>

        {/* The Wheel - reduced fixed size for better mobile fit */}
        <div 
          className="w-64 h-64 sm:w-80 sm:h-80 rounded-full border-[10px] sm:border-[12px] border-slate-800 shadow-[0_0_80px_rgba(242,204,13,0.2)] flex items-center justify-center overflow-hidden transition-transform duration-[3s] cubic-bezier(0.15, 0, 0.15, 1)"
          style={{ 
            transform: `rotate(${rotation}deg)`,
            background: 'conic-gradient(#ef4444 0deg 45deg, #3b82f6 45deg 90deg, #10b981 90deg 135deg, #f59e0b 135deg 180deg, #8b5cf6 180deg 225deg, #ec4899 225deg 270deg, #f2cc0d 270deg 315deg, #6366f1 315deg 360deg)'
          }}
        >
          {[0, 45, 90, 135, 180, 225, 270, 315].map((deg) => (
            <div 
              key={deg} 
              className="absolute h-full w-0.5 sm:w-1 bg-white/10" 
              style={{ transform: `rotate(${deg}deg)`, left: 'calc(50% - 0.5px)' }}
            ></div>
          ))}
          
          <div className="absolute z-10 w-16 h-16 sm:w-20 sm:h-20 bg-slate-900 rounded-full border-4 border-yellow-500 flex items-center justify-center shadow-2xl">
             <span className={`material-icons-round text-yellow-400 text-2xl sm:text-3xl ${spinning ? 'animate-spin' : 'animate-pulse'}`}>star</span>
          </div>
        </div>

        {/* Prize Notification Overlay */}
        {showPrize && (
          <div className="absolute inset-0 z-40 flex items-center justify-center animate-in zoom-in fade-in duration-500">
            <div className="bg-white text-slate-950 px-6 sm:px-8 py-3 sm:py-4 rounded-3xl font-black text-2xl sm:text-3xl shadow-[0_0_50px_rgba(255,255,255,0.8)] scale-110">
              +250 🪙
            </div>
          </div>
        )}
      </div>

      <div className="mt-auto w-full max-w-md flex flex-col items-center">
        <button 
          onClick={startSpin}
          disabled={spinning}
          className="w-full bg-yellow-400 hover:bg-yellow-300 disabled:bg-slate-700 text-slate-950 font-black text-xl sm:text-2xl py-5 sm:py-6 rounded-full shadow-[0_6px_0_#b89b0a] sm:shadow-[0_8px_0_#b89b0a] active:shadow-none active:translate-y-2 transition-all flex items-center justify-center gap-3 mb-6 disabled:opacity-50"
        >
          <span>{spinning ? 'SPINNING...' : 'SPIN NOW'}</span>
          <span className={`material-icons-round font-black text-2xl ${spinning ? 'animate-spin' : ''}`}>rotate_right</span>
        </button>

        <p className="text-white/60 text-[9px] sm:text-[10px] font-bold uppercase tracking-widest mb-6 text-center">
          Guaranteed win on every spin!
        </p>
      </div>
    </div>
  );
};
