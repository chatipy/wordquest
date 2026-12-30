
import React, { useState, useRef, useEffect, useCallback } from 'react';
import { audioService } from '../services/audioService';

interface LetterWheelProps {
  letters: string[];
  onWordComplete: (word: string) => void;
  onWordUpdate?: (word: string) => void;
}

export const LetterWheel: React.FC<LetterWheelProps> = ({ letters: initialLetters, onWordComplete, onWordUpdate }) => {
  const [selectedIndices, setSelectedIndices] = useState<number[]>([]);
  const [currentMousePos, setCurrentMousePos] = useState<{ x: number, y: number } | null>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [letters, setLetters] = useState<string[]>([]);
  const wheelRef = useRef<HTMLDivElement>(null);

  // Re-initialize shuffled letters when the letters prop changes
  useEffect(() => {
    setLetters([...initialLetters]);
    setSelectedIndices([]);
    setIsDragging(false);
  }, [initialLetters]);

  const handleShuffle = () => {
    if (selectedIndices.length > 0) return;
    audioService.playClick();
    setLetters(prev => {
      const newArr = [...prev];
      for (let i = newArr.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [newArr[i], newArr[j]] = [newArr[j], newArr[i]];
      }
      return newArr;
    });
  };
  
  // Internal logic dimensions
  const WHEEL_SIZE = 256;
  const CENTER = WHEEL_SIZE / 2;
  const RADIUS = 85;
  const NODE_SIZE = 64;
  const NODE_HALF = NODE_SIZE / 2;

  const getLetterPos = useCallback((index: number, total: number) => {
    const angle = (index / total) * 2 * Math.PI - Math.PI / 2;
    return {
      x: RADIUS * Math.cos(angle) + CENTER - NODE_HALF,
      y: RADIUS * Math.sin(angle) + CENTER - NODE_HALF,
      centerX: RADIUS * Math.cos(angle) + CENTER,
      centerY: RADIUS * Math.sin(angle) + CENTER,
    };
  }, [CENTER, RADIUS, NODE_HALF]);

  const getNormalizedCoords = (clientX: number, clientY: number) => {
    const rect = wheelRef.current?.getBoundingClientRect();
    if (!rect) return { x: 0, y: 0 };
    const x = ((clientX - rect.left) / rect.width) * WHEEL_SIZE;
    const y = ((clientY - rect.top) / rect.height) * WHEEL_SIZE;
    return { x, y };
  };

  const checkHit = (x: number, y: number) => {
    for (let i = 0; i < letters.length; i++) {
      const pos = getLetterPos(i, letters.length);
      const dx = x - pos.centerX;
      const dy = y - pos.centerY;
      const distance = Math.sqrt(dx * dx + dy * dy);
      if (distance < NODE_HALF + 18) { // Generous hit area for smooth dragging
        return i;
      }
    }
    return -1;
  };

  const handlePointerDown = (e: React.PointerEvent) => {
    e.preventDefault();
    const { x, y } = getNormalizedCoords(e.clientX, e.clientY);
    const hitIdx = checkHit(x, y);
    
    if (hitIdx !== -1) {
      audioService.playClick();
      setIsDragging(false); // Reset drag mode
      let newIndices = selectedIndices;
      
      // If tapping an already selected node (the last one), we could remove it.
      // Or just clear the selection if it's the first one. Let's just add if not selected.
      if (!selectedIndices.includes(hitIdx)) {
        newIndices = [...selectedIndices, hitIdx];
      } else if (selectedIndices[selectedIndices.length - 1] === hitIdx) {
        // Tapping the last selected letter removes it
        newIndices = selectedIndices.slice(0, -1);
      } else {
        // Tapping another previous letter? Clear all and start over, or ignore. Start over.
        newIndices = [hitIdx];
      }
      
      setSelectedIndices(newIndices);
      setCurrentMousePos({ x, y });
      onWordUpdate?.(newIndices.map(i => letters[i]).join(''));
      (e.currentTarget as HTMLElement).setPointerCapture(e.pointerId);
    }
  };

  const handlePointerMove = (e: React.PointerEvent) => {
    if (selectedIndices.length === 0) return;
    setIsDragging(true); // Flag that user is dragging
    
    const { x, y } = getNormalizedCoords(e.clientX, e.clientY);
    setCurrentMousePos({ x, y });

    const hitIdx = checkHit(x, y);
    if (hitIdx !== -1 && !selectedIndices.includes(hitIdx)) {
      audioService.playClick();
      const newIndices = [...selectedIndices, hitIdx];
      setSelectedIndices(newIndices);
      onWordUpdate?.(newIndices.map(i => letters[i]).join(''));
    } else if (hitIdx !== -1 && selectedIndices.length >= 2 && hitIdx === selectedIndices[selectedIndices.length - 2]) {
      // Allow backtracking over the previous letter!
      audioService.playClick();
      const newIndices = selectedIndices.slice(0, -1);
      setSelectedIndices(newIndices);
      onWordUpdate?.(newIndices.map(i => letters[i]).join(''));
    }
  };

  const handlePointerUp = useCallback(() => {
    // Auto-submit only if they were dragging across multiple letters
    if (isDragging && selectedIndices.length > 1) {
      const word = selectedIndices.map(i => letters[i]).join('');
      onWordComplete(word);
      setSelectedIndices([]);
      onWordUpdate?.('');
    }
    // If just tapping or barely moving on one letter, keep it selected for tap mode
    setCurrentMousePos(null);
    setIsDragging(false);
  }, [selectedIndices, letters, onWordComplete, isDragging]);

  const handleSubmit = () => {
    if (selectedIndices.length > 0) {
      audioService.playClick();
      const word = selectedIndices.map(i => letters[i]).join('');
      onWordComplete(word);
      setSelectedIndices([]);
      onWordUpdate?.('');
    }
  };

  const handleClear = () => {
    if (selectedIndices.length > 0) {
      audioService.playClick();
      setSelectedIndices([]);
      onWordUpdate?.('');
    }
  };

  const currentWord = selectedIndices.map(i => letters[i]).join('');

  return (
    <div className="relative flex flex-col items-center">
      {/* Selection Preview Badge - Enhanced Animation */}
      <div className={`absolute -top-6 sm:-top-20 transition-all duration-300 pointer-events-none z-50 ${currentWord ? 'opacity-100 translate-y-0 scale-100 animate-badge-float' : 'opacity-0 translate-y-8 scale-90'}`}>
        <div className="bg-background-dark/80 backdrop-blur-md border-2 border-primary px-4 sm:px-8 py-1 sm:py-3 rounded-xl sm:rounded-2xl shadow-[0_20px_60px_rgba(25,230,107,0.5)] flex items-center gap-1 sm:gap-2">
          {selectedIndices.map((idx, i) => (
            <span key={`${i}-${idx}`} className="text-2xl sm:text-3xl font-black text-primary uppercase animate-in zoom-in slide-in-from-bottom-2 duration-300">
              {letters[idx]}
            </span>
          ))}
          {/* Subtle cursor at the end of word */}
          <div className="w-1 h-6 sm:h-8 bg-primary animate-pulse ml-1 rounded-full opacity-50"></div>
        </div>
      </div>

      <div 
        ref={wheelRef} 
        className="relative w-64 h-64 select-none touch-none cursor-crosshair"
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerCancel={handlePointerUp}
      >
        <div className="absolute inset-0 glass-panel rounded-full border-white/10 shadow-[inner_0_0_40px_rgba(255,255,255,0.05)] bg-white/5"></div>
        
        <svg className="absolute inset-0 w-full h-full pointer-events-none z-10 overflow-visible">
          <defs>
            <filter id="neon-glow" x="-50%" y="-50%" width="200%" height="200%">
              <feGaussianBlur stdDeviation="3.5" result="blur"/>
              <feComposite in="SourceGraphic" in2="blur" operator="over"/>
            </filter>
          </defs>
          
          {selectedIndices.map((idx, i) => {
            if (i === 0) return null;
            const start = getLetterPos(selectedIndices[i - 1], letters.length);
            const end = getLetterPos(idx, letters.length);
            return (
              <React.Fragment key={`line-group-${i}`}>
                {/* Glow Outer */}
                <line
                  x1={start.centerX} y1={start.centerY}
                  x2={end.centerX} y2={end.centerY}
                  stroke="#19e66b"
                  strokeWidth="14"
                  strokeOpacity="0.3"
                  strokeLinecap="round"
                  filter="url(#neon-glow)"
                />
                {/* Electric Core */}
                <line
                  x1={start.centerX} y1={start.centerY}
                  x2={end.centerX} y2={end.centerY}
                  stroke="#fff"
                  strokeWidth="4"
                  strokeLinecap="round"
                  strokeOpacity="0.8"
                />
              </React.Fragment>
            );
          })}
          
          {selectedIndices.length > 0 && currentMousePos && (
            <React.Fragment>
              <line
                x1={getLetterPos(selectedIndices[selectedIndices.length - 1], letters.length).centerX}
                y1={getLetterPos(selectedIndices[selectedIndices.length - 1], letters.length).centerY}
                x2={currentMousePos.x} y2={currentMousePos.y}
                stroke="#19e66b"
                strokeWidth="10"
                strokeLinecap="round"
                strokeOpacity="0.2"
                filter="url(#neon-glow)"
              />
              <line
                x1={getLetterPos(selectedIndices[selectedIndices.length - 1], letters.length).centerX}
                y1={getLetterPos(selectedIndices[selectedIndices.length - 1], letters.length).centerY}
                x2={currentMousePos.x} y2={currentMousePos.y}
                stroke="#fff"
                strokeWidth="2"
                strokeLinecap="round"
                strokeOpacity="0.5"
              />
            </React.Fragment>
          )}
        </svg>

        {letters.map((letter, i) => {
          const { x, y } = getLetterPos(i, letters.length);
          const isSelected = selectedIndices.includes(i);
          return (
            <div
              key={i}
              style={{ left: x, top: y }}
              className={`letter-node absolute w-16 h-16 rounded-full flex items-center justify-center text-3xl font-black pointer-events-none select-none border-2 transition-all duration-300 z-20
                ${isSelected 
                  ? 'bg-primary text-background-dark border-primary scale-115 shadow-[0_0_35px_rgba(25,230,107,0.7)]' 
                  : 'bg-slate-900 border-white/20 text-white shadow-lg'}`}
            >
              <span className={isSelected ? 'animate-pulse' : ''}>{letter}</span>
            </div>
          );
        })}
      </div>

      {/* Tap Mode Action Buttons */}
      <div className="mt-0 sm:mt-8 h-12 sm:h-16 relative flex items-center justify-center w-full">
        {/* Shuffle Button */}
        <div className={`absolute transition-all duration-300 ${selectedIndices.length === 0 ? 'opacity-100 scale-100' : 'opacity-0 scale-90 pointer-events-none'}`}>
          <button
            onClick={handleShuffle}
            className="bg-white/5 hover:bg-white/10 border border-white/10 rounded-full h-12 sm:h-14 px-5 sm:px-6 flex items-center justify-center shadow-lg active:scale-95 transition-all text-white/70"
          >
            <span className="material-icons-round text-xl sm:text-2xl mr-2">shuffle</span>
            <span className="font-bold tracking-wider text-xs sm:text-sm">SHUFFLE</span>
          </button>
        </div>

        {/* Submit/Clear Buttons */}
        <div className={`absolute flex gap-3 sm:gap-4 transition-all duration-300 ${selectedIndices.length > 0 ? 'opacity-100 scale-100' : 'opacity-0 scale-90 pointer-events-none'}`}>
          <button
            onClick={handleClear}
            className="bg-white/10 hover:bg-white/20 border border-white/20 rounded-full w-12 h-12 sm:w-14 sm:h-14 flex items-center justify-center shadow-lg active:scale-95 transition-transform"
          >
            <span className="material-icons-round text-white/70 text-xl sm:text-2xl">close</span>
          </button>
          <button
            onClick={handleSubmit}
            className="bg-primary/20 hover:bg-primary/30 border-2 border-primary rounded-full w-14 h-14 sm:w-16 sm:h-16 flex items-center justify-center shadow-[0_0_20px_rgba(25,230,107,0.3)] active:scale-95 transition-transform"
          >
            <span className="material-icons-round text-primary text-2xl sm:text-3xl font-black">done</span>
          </button>
        </div>
      </div>
    </div>
  );
};
