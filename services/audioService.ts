
class AudioService {
  private ctx: AudioContext | null = null;
  private musicGain: GainNode | null = null;
  private isMusicPlaying = false;
  private musicNodes: AudioNode[] = [];
  private currentVolume = parseFloat(localStorage.getItem('musicVolume') || '0.3');

  private init() {
    if (!this.ctx) {
      this.ctx = new (window.AudioContext || (window as any).webkitAudioContext)();
      this.musicGain = this.ctx.createGain();
      this.musicGain.connect(this.ctx.destination);
      this.musicGain.gain.setValueAtTime(this.currentVolume, this.ctx.currentTime);
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume();
    }
  }

  private createOscillator(freq: number, type: OscillatorType = 'sine', duration: number = 0.1, volume: number = 0.2) {
    this.init();
    if (!this.ctx) return;

    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();

    osc.type = type;
    osc.frequency.setValueAtTime(freq, this.ctx.currentTime);

    gain.gain.setValueAtTime(volume, this.ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.01, this.ctx.currentTime + duration);

    osc.connect(gain);
    gain.connect(this.ctx.destination);

    osc.start();
    osc.stop(this.ctx.currentTime + duration);
  }

  playClick() {
    this.createOscillator(800, 'sine', 0.1, 0.15);
    // Auto-start music on first interaction if enabled
    if (!this.isMusicPlaying && localStorage.getItem('musicEnabled') !== 'false') {
      this.startMusic();
    }
  }

  playSuccess() {
    this.init();
    if (!this.ctx) return;
    
    const now = this.ctx.currentTime;
    [523.25, 659.25, 783.99].forEach((freq, i) => {
      const osc = this.ctx!.createOscillator();
      const gain = this.ctx!.createGain();
      osc.frequency.setValueAtTime(freq, now + i * 0.08);
      gain.gain.setValueAtTime(0.15, now + i * 0.08);
      gain.gain.exponentialRampToValueAtTime(0.01, now + i * 0.08 + 0.3);
      osc.connect(gain);
      gain.connect(this.ctx!.destination);
      osc.start(now + i * 0.08);
      osc.stop(now + i * 0.08 + 0.3);
    });
  }

  playError() {
    this.createOscillator(120, 'square', 0.2, 0.1);
    this.createOscillator(90, 'sawtooth', 0.2, 0.05);
  }

  playVictory() {
    this.init();
    if (!this.ctx) return;

    const now = this.ctx.currentTime;
    const notes = [261.63, 329.63, 392.00, 523.25, 659.25, 783.99, 1046.50];
    notes.forEach((freq, i) => {
      const osc = this.ctx!.createOscillator();
      const gain = this.ctx!.createGain();
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(freq, now + i * 0.1);
      gain.gain.setValueAtTime(0.2, now + i * 0.1);
      gain.gain.exponentialRampToValueAtTime(0.01, now + i * 0.1 + 0.8);
      osc.connect(gain);
      gain.connect(this.ctx!.destination);
      osc.start(now + i * 0.1);
      osc.stop(now + i * 0.1 + 0.8);
    });
  }

  startMusic() {
    this.init();
    if (!this.ctx || !this.musicGain || this.isMusicPlaying) return;

    const freqs = [110, 164.81, 220, 329.63]; // A2, E3, A3, E4
    const now = this.ctx.currentTime;

    freqs.forEach((freq, i) => {
      const osc = this.ctx!.createOscillator();
      const lfo = this.ctx!.createOscillator();
      const lfoGain = this.ctx!.createGain();
      const layerGain = this.ctx!.createGain();

      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq, now);
      
      // Subtle detune for chorus effect
      osc.detune.setValueAtTime(Math.random() * 10 - 5, now);

      // Volume breathing LFO
      lfo.type = 'sine';
      lfo.frequency.setValueAtTime(0.1 + (i * 0.05), now);
      
      lfoGain.gain.setValueAtTime(0.15, now);
      lfo.connect(lfoGain.gain);
      
      layerGain.gain.setValueAtTime(0.05, now);

      osc.connect(layerGain);
      layerGain.connect(this.musicGain!);
      
      osc.start();
      lfo.start();
      
      this.musicNodes.push(osc, lfo, lfoGain, layerGain);
    });

    this.isMusicPlaying = true;
  }

  stopMusic() {
    this.musicNodes.forEach(node => {
      if ('stop' in node) (node as OscillatorNode).stop();
      node.disconnect();
    });
    this.musicNodes = [];
    this.isMusicPlaying = false;
  }

  setMusicVolume(vol: number) {
    this.currentVolume = vol;
    localStorage.setItem('musicVolume', String(vol));
    if (this.musicGain && this.ctx) {
      this.musicGain.gain.setTargetAtTime(vol, this.ctx.currentTime, 0.1);
    }
  }

  getMusicVolume() {
    return this.currentVolume;
  }
}

export const audioService = new AudioService();
