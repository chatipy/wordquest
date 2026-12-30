
import React from 'react';
import { MOCK_LEADERBOARD } from '../constants';

export const Leaderboard: React.FC<{ onClose: () => void }> = ({ onClose }) => {
  return (
    <div className="fixed inset-0 bg-background-dark z-50 flex flex-col p-6 animate-in slide-in-from-bottom duration-500">
      <header className="flex justify-between items-center mt-6 mb-8">
        <button onClick={onClose} className="w-12 h-12 flex items-center justify-center bg-white/10 rounded-full border border-white/10">
          <span className="material-icons-round text-white text-3xl">chevron_left</span>
        </button>
        <h1 className="text-2xl font-black tracking-tight text-white italic">LEADERBOARD</h1>
        <div className="w-12 h-12 flex items-center justify-center bg-primary/20 rounded-full border-2 border-primary/40 shadow-lg shadow-primary/20">
          <span className="material-icons-round text-primary text-2xl">public</span>
        </div>
      </header>

      <div className="bg-white/5 p-1.5 rounded-full flex gap-1 border border-white/10 mb-8 shadow-inner">
        <button className="flex-1 py-3 rounded-full text-sm font-black bg-primary text-background-dark shadow-lg">GLOBAL</button>
        <button className="flex-1 py-3 rounded-full text-sm font-black text-white/60 hover:text-white transition-colors">COUNTRY</button>
      </div>

      <main className="flex-1 overflow-y-auto space-y-4 pb-32">
        {MOCK_LEADERBOARD.map((player) => (
          <div key={player.id} className="bg-white/[0.05] rounded-3xl p-5 flex items-center gap-5 border border-white/10 shadow-lg hover:border-primary/20 transition-all">
            <div className="w-8 flex justify-center">
              <span className={`text-xl font-black ${player.rank === 1 ? 'text-yellow-400 drop-shadow-[0_0_8px_rgba(250,204,21,0.5)]' : 'text-white/60'}`}>{player.rank}</span>
            </div>
            <img src={player.avatar} alt={player.name} className="w-14 h-14 rounded-2xl object-cover border-2 border-white/20" />
            <div className="flex-1">
              <p className="font-black text-base text-white">{player.name} {player.country}</p>
              <p className="text-white/60 text-[11px] uppercase font-black tracking-widest mt-0.5">LEVEL {player.level}</p>
            </div>
            <div className="text-right">
              <p className="text-primary font-black text-lg">{player.points.toLocaleString()}</p>
              <p className="text-[10px] text-white/50 uppercase tracking-[0.2em] font-bold">PTS</p>
            </div>
          </div>
        ))}
      </main>

      <div className="fixed bottom-0 left-0 right-0 bg-background-dark/95 backdrop-blur-2xl border-t border-primary/30 px-6 py-6 shadow-[0_-20px_50px_rgba(0,0,0,0.5)]">
        <div className="bg-primary/10 rounded-3xl border border-primary/40 p-3 pr-8 flex items-center gap-5">
          <img src="https://picsum.photos/seed/me/100/100" className="w-14 h-14 rounded-2xl border-2 border-primary shadow-lg shadow-primary/20" alt="Me" />
          <div className="flex-1">
            <p className="font-black text-base text-white">YOU: RANK #1,250</p>
            <div className="w-full bg-white/10 h-2.5 rounded-full mt-2 overflow-hidden border border-white/5">
              <div className="bg-primary h-full w-[65%] rounded-full shadow-[0_0_12px_rgba(25,230,107,0.6)]"></div>
            </div>
          </div>
          <div className="flex flex-col items-end">
            <p className="text-primary font-black text-2xl tracking-tighter">12,400</p>
            <p className="text-[10px] text-white/40 font-bold uppercase">SCORE</p>
          </div>
        </div>
      </div>
    </div>
  );
};
