
import React, { useState, useEffect, useMemo } from 'react';
import { GameView, GameState, Difficulty } from './types';
import { LEVELS, DIFFICULTY_COLORS, DIFFICULTY_BG } from './constants';
import { WordGrid } from './components/WordGrid';
import { LetterWheel } from './components/LetterWheel';
import { Leaderboard } from './components/Leaderboard';
import { DailySpin } from './components/DailySpin';
import { VictoryScreen } from './components/VictoryScreen';
import { DailyStreak } from './components/DailyStreak';
import { DifficultySelector } from './components/DifficultySelector';
import { SettingsMenu } from './components/SettingsMenu';
import { getHintFromGemini } from './services/geminiService';
import { audioService } from './services/audioService';

const App: React.FC = () => {
  const [view, setView] = useState<GameView>(GameView.MAIN);
  const [activeWord, setActiveWord] = useState<string>("");
  const [state, setState] = useState<GameState>({
    currentLevel: 42,
    coins: 1250,
    xp: 1850,
    solvedWords: [],
    foundBonusWords: []
  });
  
  const [isError, setIsError] = useState(false);
  
  const currentLevelData = useMemo(() => 
    LEVELS.find(l => l.id === state.currentLevel) || LEVELS[0],
  [state.currentLevel]);

  const [timer, setTimer] = useState(currentLevelData.baseTime);
  const [hintText, setHintText] = useState<string | null>(null);
  
  // New features
  const [combo, setCombo] = useState(0);
  const [msgPopup, setMsgPopup] = useState<{text: string, color: string, id: number} | null>(null);

  useEffect(() => {
    setTimer(currentLevelData.baseTime);
  }, [currentLevelData]);

  useEffect(() => {
    if (view !== GameView.MAIN) return;
    if (timer <= 0) return;

    const interval = setInterval(() => {
      setTimer(t => Math.max(0, t - 1));
    }, 1000);

    return () => clearInterval(interval);
  }, [view, timer]);

  useEffect(() => {
    const hasSeenStreak = localStorage.getItem('seenStreakToday');
    if (!hasSeenStreak) {
      setView(GameView.DAILY_STREAK);
      localStorage.setItem('seenStreakToday', 'true');
    }
  }, []);

  const navigate = (newView: GameView) => {
    audioService.playClick();
    setView(newView);
  };

  const triggerPopup = (text: string, color: string) => {
    setMsgPopup({ text, color, id: Date.now() });
    setTimeout(() => setMsgPopup(null), 2500);
  };

  const handleWordComplete = (word: string) => {
    setActiveWord("");
    
    // Check main target words
    if (currentLevelData.words.includes(word) && !state.solvedWords.includes(word)) {
      const newSolved = [...state.solvedWords, word];
      
      const newCombo = combo + 1;
      setCombo(newCombo);
      const comboBonus = newCombo > 1 ? newCombo * 5 : 0;
      const baseCoin = 10;
      
      setState(prev => ({ 
        ...prev, 
        solvedWords: newSolved,
        coins: prev.coins + baseCoin + comboBonus
      }));
      
      audioService.playSuccess();
      
      if (newCombo > 1) {
        triggerPopup(`🔥 COMBO x${newCombo}! +${baseCoin + comboBonus} 🪙`, 'text-orange-400 drop-shadow-[0_0_15px_rgba(251,146,60,0.8)]');
      } else {
        triggerPopup(`AWESOME! +${baseCoin} 🪙`, 'text-primary drop-shadow-[0_0_15px_rgba(25,230,107,0.8)]');
      }
      
      if (newSolved.length === currentLevelData.words.length) {
        audioService.playVictory();
        setTimeout(() => setView(GameView.VICTORY), 800);
      }
    } 
    // Bonus word finding (if it's not target word, length >= 3, and not already found)
    else if (word.length >= 3 && !state.foundBonusWords.includes(word) && !currentLevelData.words.includes(word) && !state.solvedWords.includes(word)) {
      setState(prev => ({ 
        ...prev, 
        foundBonusWords: [...prev.foundBonusWords, word],
        coins: prev.coins + 25
      }));
      audioService.playSuccess();
      triggerPopup(`💎 BONUS WORD: ${word} (+25 🪙)`, 'text-cyan-400 drop-shadow-[0_0_15px_rgba(34,211,238,0.8)]');
      setCombo(0);
    }
    // Invalid/duplicate word
    else {
      setIsError(true);
      setCombo(0);
      audioService.playError();
      setTimeout(() => setIsError(false), 500);
    }
  };

  const nextLevel = () => {
    audioService.playClick();
    const currentIndex = LEVELS.findIndex(l => l.id === state.currentLevel);
    const nextLevelData = LEVELS[currentIndex + 1] || LEVELS[0];
    
    setState(prev => ({
      ...prev,
      currentLevel: nextLevelData.id,
      solvedWords: [],
      coins: prev.coins + (currentLevelData.difficulty === Difficulty.INSANE ? 100 : 25),
      xp: prev.xp + 150
    }));
    setView(GameView.MAIN);
  };

  const handleDifficultySelect = (diff: Difficulty) => {
    audioService.playClick();
    const firstLevelOfDiff = LEVELS.find(l => l.difficulty === diff) || LEVELS[0];
    setState(prev => ({
      ...prev,
      currentLevel: firstLevelOfDiff.id,
      solvedWords: [],
    }));
    setView(GameView.MAIN);
  };

  const handleHint = async () => {
    audioService.playClick();
    if (state.coins < 100) return;
    setState(prev => ({ ...prev, coins: prev.coins - 100 }));
    const hint = await getHintFromGemini(currentLevelData.letters, state.solvedWords, currentLevelData.words);
    setHintText(hint);
    setTimeout(() => setHintText(null), 5000);
  };

  const claimStreak = () => {
    audioService.playClick();
    setState(prev => ({ ...prev, coins: prev.coins + 50 }));
    setView(GameView.MAIN);
  };

  return (
    <div className={`bg-background-dark h-screen w-full text-white font-display flex flex-col relative overflow-hidden transition-all duration-300 ${isError ? 'bg-rose-950/60' : ''}`}>
      {/* Animated Ambient Background Orbs */}
      <div className="absolute top-[-20%] left-[-10%] w-[70vw] h-[70vw] bg-primary/10 rounded-full blur-[100px] animate-pulse pointer-events-none mix-blend-screen z-0"></div>
      <div className="absolute bottom-[-10%] right-[-10%] w-[60vw] h-[60vw] bg-cyan-500/10 rounded-full blur-[100px] animate-pulse pointer-events-none mix-blend-screen z-0" style={{ animationDelay: '1s' }}></div>
      <div className="absolute top-[40%] left-[30%] w-[40vw] h-[40vw] bg-purple-500/10 rounded-full blur-[80px] animate-pulse pointer-events-none mix-blend-screen z-0" style={{ animationDelay: '2s' }}></div>
      
      {/* HUD Bar */}
      <header className="relative z-20 w-full max-w-md mx-auto px-4 sm:px-6 pt-safe-top mt-1 sm:pt-4 flex flex-col gap-1.5 flex-shrink-0">
        <div className="flex items-center justify-between w-full">
          <div className="flex items-center gap-3">
            <button 
              onClick={() => navigate(GameView.SETTINGS)}
              className="bg-white/10 border border-white/20 rounded-xl p-2 flex items-center justify-center shadow-xl active:scale-90 transition-transform hover:bg-white/20"
            >
              <span className="material-icons-round text-white text-lg sm:text-xl">settings</span>
            </button>
            <img src="./logo.png" alt="Word Quest Logo" className="w-8 h-8 sm:w-10 sm:h-10 rounded-xl shadow-lg border border-white/10" />
          </div>

          <button 
            onClick={() => navigate(GameView.DIFFICULTY_SELECT)}
            className={`flex flex-col items-center px-4 py-1.5 rounded-xl border-2 ${DIFFICULTY_BG[currentLevelData.difficulty]} transition-all duration-500 shadow-[0_0_15px_rgba(255,255,255,0.1)] active:scale-95 hover:brightness-110`}
          >
            <span className="text-[8px] font-bold uppercase tracking-[0.2em] text-white/70">Level {state.currentLevel}</span>
            <span className={`text-[10px] font-black uppercase tracking-widest ${DIFFICULTY_COLORS[currentLevelData.difficulty]}`}>
              {currentLevelData.difficulty}
            </span>
          </button>

          <div className="bg-primary/20 border-2 border-primary/40 rounded-full py-2 px-3 flex items-center gap-2 shadow-[0_0_20px_rgba(25,230,107,0.15)] transition-all hover:bg-primary/30 cursor-pointer group"
               onClick={() => navigate(GameView.DAILY_SPIN)}>
            <span className="material-icons-round text-primary text-base group-hover:rotate-180 transition-transform duration-500">monetization_on</span>
            <span className="font-black text-sm tracking-tight text-white">{state.coins.toLocaleString()}</span>
          </div>
        </div>

        {/* Level Progression Bar */}
        <div className="w-full flex items-center gap-3">
          <span className="text-[10px] sm:text-xs font-bold text-white/50 uppercase tracking-widest">Progress</span>
          <div className="flex-1 h-2 sm:h-2.5 bg-black/40 rounded-full border border-white/10 overflow-hidden shadow-inner flex">
            <div 
              className="h-full bg-gradient-to-r from-primary/80 to-primary rounded-full transition-all duration-1000 ease-out shadow-[0_0_10px_rgba(25,230,107,0.5)]"
              style={{ width: `${(state.solvedWords.length / currentLevelData.words.length) * 100}%` }}
            ></div>
          </div>
          <span className="text-[10px] sm:text-xs font-bold text-primary">{state.solvedWords.length}/{currentLevelData.words.length}</span>
        </div>
      </header>

      {/* Timer Display */}
      <div className="relative w-full flex flex-col items-center mt-1 sm:mt-3 flex-shrink-0 z-20 px-6">
        <div className="flex items-center gap-1 sm:gap-3 bg-white/5 px-2 sm:px-6 py-0.5 sm:py-2 rounded-full border border-white/10 shadow-[0_5px_15px_rgba(0,0,0,0.3)] backdrop-blur-md relative overflow-hidden">
          {/* Subtle timer glow based on time left */}
          <div 
            className={`absolute inset-0 opacity-20 transition-all duration-1000 ${timer < 10 ? 'bg-rose-500 animate-pulse' : 'bg-primary'}`} 
            style={{ width: `${(timer / currentLevelData.baseTime) * 100}%` }}
          ></div>

          <span className={`relative z-10 material-icons-round text-base sm:text-lg ${timer < 10 ? 'text-rose-500 animate-pulse' : 'text-primary'}`}>timer</span>
          <span className={`relative z-10 text-lg sm:text-xl font-black tracking-tighter ${timer < 10 ? 'text-rose-400' : 'text-white'}`}>{timer}s</span>
        </div>
      </div>
      {/* Gameplay Area */}
      <main className={`relative z-10 flex-1 w-full max-w-md mx-auto flex flex-col items-center justify-center px-4 sm:px-6 overflow-hidden min-h-0 transition-transform ${isError ? 'animate-shake' : ''}`}>
        <WordGrid
          targetWords={currentLevelData.words}
          solvedWords={state.solvedWords}
          activeWord={activeWord}
          timeLeft={timer}
          baseTime={currentLevelData.baseTime}
        />

        {/* Dynamic Combo & Popups Display */}
        <div className="absolute top-[25%] sm:top-[20%] pointer-events-none flex flex-col items-center justify-center w-full z-40">
          {msgPopup && (
            <div 
              key={msgPopup.id}
              className={`text-2xl sm:text-3xl font-black italic tracking-wider animate-float-up ${msgPopup.color}`}
            >
              {msgPopup.text}
            </div>
          )}
          {combo > 1 && !msgPopup && (
            <div className="text-sm sm:text-base font-bold text-orange-400 opacity-80 animate-pulse mt-2 bg-black/40 px-4 py-1 rounded-full border border-orange-500/30">
              Combo streak x{combo} active! 🔥
            </div>
          )}
        </div>
        
        {hintText && (
          <div className="bg-white border border-primary p-5 rounded-2xl mb-4 animate-in slide-in-from-bottom duration-300 text-sm font-black text-background-dark text-center max-w-[280px] shadow-[0_20px_50px_rgba(0,0,0,0.5)]">
            {hintText}
          </div>
        )}
        
        {timer === 0 && (
          <div className="absolute inset-0 bg-background-dark/90 backdrop-blur-md z-50 flex flex-col items-center justify-center p-8 animate-in fade-in duration-300">
             <div className="bg-rose-500/10 border border-rose-500/30 p-8 rounded-[3rem] flex flex-col items-center shadow-2xl">
               <span className="material-icons-round text-rose-500 text-7xl mb-4 drop-shadow-[0_0_20px_rgba(244,63,94,0.4)]">timer_off</span>
               <h2 className="text-3xl font-black text-white mb-2 uppercase italic tracking-tighter">Time's Up!</h2>
               <p className="text-white/80 mb-8 text-center font-medium text-sm">That was a {currentLevelData.difficulty.toLowerCase()} level.<br/>Don't give up!</p>
               <button 
                onClick={() => { audioService.playClick(); setTimer(currentLevelData.baseTime); }}
                className="bg-primary text-background-dark px-12 py-4 rounded-full font-black text-lg shadow-2xl shadow-primary/40 active:scale-95 transition-all"
               >
                 TRY AGAIN
               </button>
             </div>
          </div>
        )}
      </main>

      {/* Interaction Area */}
      <section className="relative z-10 w-full max-w-md mx-auto pb-safe-bottom sm:pb-4 flex flex-col items-center flex-shrink-0">
        <div className="w-full px-8 sm:px-12 flex justify-between absolute -top-8 sm:-top-10 z-20 pointer-events-none">
          <button
            onClick={() => navigate(GameView.LEADERBOARD)}
            className="w-10 h-10 sm:w-14 sm:h-14 glass-panel rounded-full flex items-center justify-center shadow-xl active:scale-90 transition-transform border-white/20 hover:bg-white/10 pointer-events-auto"
          >
            <span className="material-icons-round text-white text-xl sm:text-2xl">leaderboard</span>
          </button>

          <button
            onClick={handleHint}
            className={`relative w-10 h-10 sm:w-14 sm:h-14 glass-panel rounded-full flex items-center justify-center shadow-xl active:scale-90 transition-transform group pointer-events-auto
              ${state.coins >= 100 ? 'border-primary/60 bg-primary/10' : 'opacity-40 border-white/10'}`}
          >
            <span className={`material-icons-round text-xl sm:text-2xl ${state.coins >= 100 ? 'text-primary' : 'text-white/40'}`}>lightbulb</span>
          </button>
        </div>

        <div className="transform scale-[0.65] sm:scale-[0.85] md:scale-95 origin-center relative z-10 -mt-10 sm:mt-0">
          <LetterWheel
            letters={currentLevelData.letters}
            onWordComplete={handleWordComplete}
            onWordUpdate={(w) => setActiveWord(w)}
          />
        </div>

        <nav className="mt-[-1.5rem] sm:mt-2 w-full px-4 sm:px-6 relative z-20 pb-1 sm:pb-2">
          <div className="glass-panel rounded-[1.2rem] sm:rounded-[2rem] p-1 sm:p-2.5 flex justify-around items-center border-white/20 shadow-2xl bg-white/[0.05] backdrop-blur-xl">
            <button onClick={() => navigate(GameView.MAIN)} className={`p-2.5 sm:p-4 transition-all ${view === GameView.MAIN ? 'text-primary scale-110 sm:scale-125' : 'text-white/40 hover:text-white/70'}`}>
              <span className="material-icons-round text-xl sm:text-3xl">home</span>
            </button>
            <button onClick={() => navigate(GameView.LEADERBOARD)} className={`p-2.5 sm:p-4 transition-all ${view === GameView.LEADERBOARD ? 'text-primary scale-110 sm:scale-125' : 'text-white/40 hover:text-white/70'}`}>
              <span className="material-icons-round text-xl sm:text-3xl">emoji_events</span>
            </button>
            <button 
              onClick={() => navigate(GameView.DAILY_SPIN)}
              className="p-3.5 sm:p-5 bg-primary text-background-dark rounded-full shadow-[0_10px_20px_rgba(25,230,107,0.3)] sm:shadow-[0_15px_30px_rgba(25,230,107,0.4)] -translate-y-4 sm:-translate-y-6 hover:scale-110 active:scale-95 transition-all"
            >
              <span className="material-icons-round text-xl sm:text-3xl font-black">casino</span>
            </button>
            <button onClick={() => navigate(GameView.DAILY_STREAK)} className={`p-2.5 sm:p-4 transition-all ${view === GameView.DAILY_STREAK ? 'text-primary scale-110 sm:scale-125' : 'text-white/40 hover:text-white/70'}`}>
              <span className="material-icons-round text-xl sm:text-3xl">redeem</span>
            </button>
            <button 
              onClick={() => navigate(GameView.DIFFICULTY_SELECT)}
              className={`p-2.5 sm:p-4 transition-all ${view === GameView.DIFFICULTY_SELECT ? 'text-primary scale-110 sm:scale-125' : 'text-white/40 hover:text-white/70'}`}
            >
              <span className="material-icons-round text-xl sm:text-3xl">tune</span>
            </button>
          </div>
        </nav>
      </section>

      {view === GameView.LEADERBOARD && <Leaderboard onClose={() => navigate(GameView.MAIN)} />}
      {view === GameView.DAILY_SPIN && (
        <DailySpin 
          onClose={() => navigate(GameView.MAIN)} 
          onWin={(amt) => {
            setState(prev => ({ ...prev, coins: prev.coins + amt }));
            setTimeout(() => navigate(GameView.MAIN), 1000);
          }} 
        />
      )}
      {view === GameView.VICTORY && (
        <VictoryScreen 
          level={state.currentLevel} 
          coinsEarned={currentLevelData.difficulty === Difficulty.INSANE ? 150 : (currentLevelData.difficulty === Difficulty.HARD ? 75 : 25)} 
          xpBonus={150} 
          foundWords={state.solvedWords} 
          onNext={nextLevel}
        />
      )}
      {view === GameView.DAILY_STREAK && <DailyStreak currentDay={3} onClaim={claimStreak} />}
      {view === GameView.DIFFICULTY_SELECT && (
        <DifficultySelector 
          currentDifficulty={currentLevelData.difficulty} 
          onSelect={handleDifficultySelect} 
          onClose={() => navigate(GameView.MAIN)} 
        />
      )}
      {view === GameView.SETTINGS && (
        <SettingsMenu 
          onClose={() => navigate(GameView.MAIN)} 
        />
      )}
    </div>
  );
};

export default App;
