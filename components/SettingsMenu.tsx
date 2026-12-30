
import React, { useState } from 'react';
import { audioService } from '../services/audioService';

interface SettingsMenuProps {
  onClose: () => void;
}

export const SettingsMenu: React.FC<SettingsMenuProps> = ({ onClose }) => {
  const [volume, setVolume] = useState(audioService.getMusicVolume() * 100);
  const [musicEnabled, setMusicEnabled] = useState(localStorage.getItem('musicEnabled') !== 'false');
  const [hapticsEnabled, setHapticsEnabled] = useState(localStorage.getItem('hapticsEnabled') !== 'false');

  const handleVolumeChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = parseInt(e.target.value);
    setVolume(val);
    audioService.setMusicVolume(val / 100);
  };

  const toggleMusic = () => {
    const newState = !musicEnabled;
    setMusicEnabled(newState);
    localStorage.setItem('musicEnabled', String(newState));
    if (newState) {
      audioService.startMusic();
    } else {
      audioService.stopMusic();
    }
  };

  const toggleHaptics = () => {
    const newState = !hapticsEnabled;
    setHapticsEnabled(newState);
    localStorage.setItem('hapticsEnabled', String(newState));
  };

  return (
    <div className="fixed inset-0 bg-background-dark/95 backdrop-blur-2xl z-[130] flex flex-col items-center p-6 sm:p-8 animate-in fade-in zoom-in duration-300">
      <header className="w-full max-w-sm flex justify-between items-center mb-12 mt-8">
        <h1 className="text-3xl font-black text-white italic tracking-tighter">SETTINGS</h1>
        <button onClick={onClose} className="w-12 h-12 glass-panel rounded-full flex items-center justify-center border-white/20 active:scale-90 transition-transform">
          <span className="material-icons-round text-white">close</span>
        </button>
      </header>

      <div className="w-full max-w-sm space-y-8">
        {/* Music Control */}
        <div className="glass-panel p-6 rounded-[2rem] border-white/10">
          <div className="flex justify-between items-center mb-6">
            <div className="flex items-center gap-4">
              <div className={`w-12 h-12 rounded-2xl flex items-center justify-center border-2 transition-colors ${musicEnabled ? 'bg-primary/20 border-primary shadow-[0_0_15px_rgba(25,230,107,0.3)]' : 'bg-white/5 border-white/10'}`}>
                <span className={`material-icons-round text-2xl ${musicEnabled ? 'text-primary' : 'text-white/20'}`}>
                  {musicEnabled ? 'music_note' : 'music_off'}
                </span>
              </div>
              <div>
                <p className="font-black text-white uppercase tracking-widest text-sm">Background Music</p>
                <p className="text-white/40 text-[10px] font-bold uppercase tracking-widest">Ambient Soundscape</p>
              </div>
            </div>
            <button 
              onClick={toggleMusic}
              className={`w-14 h-8 rounded-full p-1 transition-colors duration-300 ${musicEnabled ? 'bg-primary' : 'bg-white/10'}`}
            >
              <div className={`w-6 h-6 bg-white rounded-full transition-transform duration-300 ${musicEnabled ? 'translate-x-6' : 'translate-x-0'} shadow-lg`}></div>
            </button>
          </div>

          <div className={`space-y-4 transition-all duration-300 ${musicEnabled ? 'opacity-100' : 'opacity-30 pointer-events-none'}`}>
            <div className="flex justify-between items-center px-1">
              <span className="text-[10px] font-black text-white/40 uppercase tracking-[0.2em]">Volume</span>
              <span className="text-xs font-black text-primary drop-shadow-[0_0_8px_rgba(25,230,107,0.4)]">{Math.round(volume)}%</span>
            </div>
            <div className="relative flex items-center">
              <input 
                type="range" 
                min="0" 
                max="100" 
                value={volume} 
                onChange={handleVolumeChange}
                className="w-full h-1.5 bg-white/10 rounded-full appearance-none cursor-pointer accent-primary"
                style={{
                  background: `linear-gradient(to right, #19e66b ${volume}%, rgba(255,255,255,0.1) ${volume}%)`
                }}
              />
            </div>
          </div>
        </div>

        {/* Haptics & Visuals */}
        <div className="glass-panel p-6 rounded-[2rem] border-white/10">
          <div className="flex justify-between items-center">
            <div className="flex items-center gap-4">
              <div className={`w-12 h-12 rounded-2xl flex items-center justify-center border-2 transition-colors ${hapticsEnabled ? 'bg-primary/20 border-primary' : 'bg-white/5 border-white/10'}`}>
                <span className={`material-icons-round text-2xl ${hapticsEnabled ? 'text-primary' : 'text-white/20'}`}>vibration</span>
              </div>
              <div>
                <p className="font-black text-white uppercase tracking-widest text-sm">Haptic Feedback</p>
                <p className="text-white/40 text-[10px] font-bold uppercase tracking-widest">Tactile Letter Hits</p>
              </div>
            </div>
            <button 
              onClick={toggleHaptics}
              className={`w-14 h-8 rounded-full p-1 transition-colors duration-300 ${hapticsEnabled ? 'bg-primary' : 'bg-white/10'}`}
            >
              <div className={`w-6 h-6 bg-white rounded-full transition-transform duration-300 ${hapticsEnabled ? 'translate-x-6' : 'translate-x-0'} shadow-lg`}></div>
            </button>
          </div>
        </div>

        <div className="text-center space-y-4 pt-4">
          <p className="text-white/20 text-[10px] font-bold uppercase tracking-[0.3em]">WordQuest Premium v2.4.0</p>
          <button className="text-primary/60 text-xs font-black uppercase tracking-widest hover:text-primary transition-colors">Restore Purchases</button>
        </div>
      </div>

      <button 
        onClick={onClose}
        className="mt-auto mb-8 w-full max-w-sm bg-white text-background-dark font-black text-lg py-5 rounded-full shadow-2xl active:scale-95 transition-all hover:bg-white/90"
      >
        DONE
      </button>
    </div>
  );
};
