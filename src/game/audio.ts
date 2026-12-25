class ArcadeAudioEngine {
  private ctx: AudioContext | null = null;
  private muted = false;

  public setMuted(muted: boolean) {
    this.muted = muted;
  }

  public isMuted() {
    return this.muted;
  }

  public unlock() {
    if (this.muted) return;
    if (!this.ctx) {
      const AudioCtx = window.AudioContext || (window as unknown as {webkitAudioContext: typeof AudioContext}).webkitAudioContext;
      if (AudioCtx) {
        this.ctx = new AudioCtx();
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {
        // Ignore autoplay rejection until next user gesture
      });
    }
  }

  private playTone(
    freq: number,
    endFreq: number,
    durationSec: number,
    type: OscillatorType,
    volume: number,
    delaySec = 0,
  ) {
    if (this.muted || !this.ctx || this.ctx.state !== 'running') return;
    const now = this.ctx.currentTime + delaySec;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);
    if (endFreq !== freq) {
      osc.frequency.exponentialRampToValueAtTime(Math.max(40, endFreq), now + durationSec);
    }
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(volume, now + 0.01);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + durationSec);

    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start(now);
    osc.stop(now + durationSec + 0.02);
  }

  public playStart() {
    this.unlock();
    this.playTone(392, 392, 0.09, 'triangle', 0.14, 0);
    this.playTone(523.25, 523.25, 0.09, 'triangle', 0.14, 0.07);
    this.playTone(659.25, 783.99, 0.16, 'triangle', 0.16, 0.14);
  }

  public playHit(streak: number, isBonus: boolean) {
    this.unlock();
    const semitoneBoost = Math.min(streak, 10);
    const pitchMult = Math.pow(2, semitoneBoost / 12);
    if (isBonus) {
      this.playTone(659.25, 987.77, 0.11, 'sine', 0.18, 0);
      this.playTone(987.77, 1318.5, 0.16, 'triangle', 0.14, 0.05);
    } else {
      const base = 420 * pitchMult;
      this.playTone(base, base * 1.28, 0.09, 'triangle', 0.16, 0);
    }
  }

  public playMiss() {
    this.unlock();
    this.playTone(170, 110, 0.11, 'sine', 0.11, 0);
  }

  public playTick(urgent: boolean) {
    this.unlock();
    if (urgent) {
      this.playTone(880, 660, 0.055, 'sine', 0.09, 0);
    }
  }

  public playGameOver(isNewBest: boolean) {
    this.unlock();
    if (isNewBest) {
      this.playTone(523.25, 523.25, 0.12, 'triangle', 0.15, 0);
      this.playTone(659.25, 659.25, 0.12, 'triangle', 0.15, 0.09);
      this.playTone(783.99, 783.99, 0.14, 'triangle', 0.16, 0.18);
      this.playTone(1046.5, 1046.5, 0.28, 'triangle', 0.18, 0.28);
    } else {
      this.playTone(523.25, 440, 0.15, 'triangle', 0.14, 0);
      this.playTone(392, 329.63, 0.26, 'triangle', 0.14, 0.12);
    }
  }
}

export const arcadeAudio = new ArcadeAudioEngine();
