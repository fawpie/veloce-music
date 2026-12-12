import type { VelocePalette } from '../types';

export interface VinylCallbacks {
  onScrubDeltaSec: (deltaSec: number) => void;
  onHoldPause: (paused: boolean) => void;
}

/**
 * Interactive Vinyl Turntable (drag-to-scrub & hold-to-pause) + Brightened Retro Cassette Canvas Deck.
 */
export class InteractiveDeckRenderer {
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D | null;
  private mode: 'VINYL' | 'CASSETTE' = 'VINYL';
  private callbacks: VinylCallbacks;
  private palette: VelocePalette;
  private coverImg: HTMLImageElement | null = null;
  private coverUrl = '';
  private isPlaying = false;
  private progress = 0;
  private angle = 0;
  private rafId: number | null = null;
  private active = false;
  private lastMs = 0;

  // Vinyl drag-to-scrub & hold-to-pause interaction state
  private pointerDown = false;
  private dragging = false;
  private holdPaused = false;
  private holdTimer: number | null = null;
  private lastPointerAngle = 0;
  private accumulatedDragAngle = 0;

  constructor(
    canvas: HTMLCanvasElement,
    palette: VelocePalette,
    callbacks: VinylCallbacks,
  ) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.palette = palette;
    this.callbacks = callbacks;
    this.bindPointerEvents();
  }

  setMode(mode: 'VINYL' | 'CASSETTE'): void {
    this.mode = mode;
    this.canvas.style.cursor = mode === 'VINYL' ? 'grab' : 'default';
  }

  setPalette(palette: VelocePalette): void {
    this.palette = palette;
  }

  setState(isPlaying: boolean, progress01: number, coverUrl: string): void {
    this.isPlaying = isPlaying;
    this.progress = Math.max(0, Math.min(1, progress01));
    if (coverUrl && coverUrl !== this.coverUrl) {
      this.coverUrl = coverUrl;
      const img = new Image();
      img.crossOrigin = 'anonymous';
      img.onload = () => {
        if (this.coverUrl === coverUrl) {
          this.coverImg = img;
        }
      };
      img.src = coverUrl;
    }
  }

  start(): void {
    this.active = true;
    if (this.rafId !== null) return;
    this.lastMs = performance.now();
    const loop = (now: number) => {
      if (!this.active || document.hidden) {
        this.rafId = null;
        return;
      }
      const dt = Math.min(0.08, (now - this.lastMs) / 1000);
      this.lastMs = now;
      if (this.isPlaying && !this.pointerDown) {
        this.angle = (this.angle + dt * (this.mode === 'VINYL' ? 1.55 : 2.3)) % (Math.PI * 2);
      }
      this.render();
      this.rafId = requestAnimationFrame(loop);
    };
    this.rafId = requestAnimationFrame(loop);
  }

  stop(): void {
    this.active = false;
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
  }

  private getPointerAngle(e: PointerEvent): number {
    const rect = this.canvas.getBoundingClientRect();
    const cx = rect.left + rect.width / 2;
    const cy = rect.top + rect.height / 2;
    return Math.atan2(e.clientY - cy, e.clientX - cx);
  }

  private bindPointerEvents(): void {
    this.canvas.addEventListener('pointerdown', (e) => {
      if (this.mode !== 'VINYL') return;
      this.pointerDown = true;
      this.dragging = false;
      this.holdPaused = false;
      this.accumulatedDragAngle = 0;
      this.lastPointerAngle = this.getPointerAngle(e);
      this.canvas.setPointerCapture(e.pointerId);
      this.canvas.style.cursor = 'grabbing';

      if (this.holdTimer !== null) window.clearTimeout(this.holdTimer);
      this.holdTimer = window.setTimeout(() => {
        if (this.pointerDown && !this.dragging && this.isPlaying) {
          this.holdPaused = true;
          this.callbacks.onHoldPause(true);
        }
      }, 240);
    });

    this.canvas.addEventListener('pointermove', (e) => {
      if (!this.pointerDown || this.mode !== 'VINYL') return;
      const cur = this.getPointerAngle(e);
      let delta = cur - this.lastPointerAngle;
      if (delta > Math.PI) delta -= Math.PI * 2;
      if (delta < -Math.PI) delta += Math.PI * 2;
      this.lastPointerAngle = cur;
      this.angle += delta;
      this.accumulatedDragAngle += Math.abs(delta);

      if (this.accumulatedDragAngle > 0.08) {
        this.dragging = true;
        if (this.holdTimer !== null) {
          window.clearTimeout(this.holdTimer);
          this.holdTimer = null;
        }
        // 1 full revolution = ~18 seconds scrub
        this.callbacks.onScrubDeltaSec((delta / (Math.PI * 2)) * 18);
      }
    });

    const endGesture = (e: PointerEvent) => {
      if (!this.pointerDown) return;
      this.pointerDown = false;
      this.canvas.style.cursor = this.mode === 'VINYL' ? 'grab' : 'default';
      if (this.canvas.hasPointerCapture(e.pointerId)) {
        this.canvas.releasePointerCapture(e.pointerId);
      }
      if (this.holdTimer !== null) {
        window.clearTimeout(this.holdTimer);
        this.holdTimer = null;
      }
      if (this.holdPaused) {
        this.holdPaused = false;
        this.callbacks.onHoldPause(false);
      }
    };

    this.canvas.addEventListener('pointerup', endGesture);
    this.canvas.addEventListener('pointercancel', endGesture);
  }

  private render(): void {
    const ctx = this.ctx;
    if (!ctx) return;
    const rect = this.canvas.getBoundingClientRect();
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = Math.max(160, Math.round(rect.width * dpr));
    const h = Math.max(160, Math.round(rect.height * dpr));
    if (this.canvas.width !== w || this.canvas.height !== h) {
      this.canvas.width = w;
      this.canvas.height = h;
    }
    ctx.clearRect(0, 0, w, h);

    if (this.mode === 'VINYL') {
      this.renderVinyl(ctx, w, h);
    } else {
      this.renderCassette(ctx, w, h);
    }
  }

  private renderVinyl(ctx: CanvasRenderingContext2D, w: number, h: number): void {
    const cx = w * 0.47;
    const cy = h * 0.52;
    const r = Math.min(w, h) * 0.42;
    const [ar, ag, ab] = this.palette.accentRgb;

    // Soft ambient platter shadow + rim glow
    const glow = ctx.createRadialGradient(cx, cy, r * 0.78, cx, cy, r * 1.18);
    glow.addColorStop(0, `rgba(${ar}, ${ag}, ${ab}, 0.28)`);
    glow.addColorStop(1, 'rgba(0, 0, 0, 0)');
    ctx.fillStyle = glow;
    ctx.beginPath();
    ctx.arc(cx, cy, r * 1.18, 0, Math.PI * 2);
    ctx.fill();

    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(this.angle);

    // Outer vinyl disc
    const discGrad = ctx.createRadialGradient(0, 0, r * 0.2, 0, 0, r);
    discGrad.addColorStop(0, '#181A20');
    discGrad.addColorStop(0.55, '#0C0D11');
    discGrad.addColorStop(0.85, '#14161D');
    discGrad.addColorStop(1, '#08090C');
    ctx.fillStyle = discGrad;
    ctx.beginPath();
    ctx.arc(0, 0, r, 0, Math.PI * 2);
    ctx.fill();

    // Micro grooves
    ctx.strokeStyle = 'rgba(255, 255, 255, 0.055)';
    ctx.lineWidth = 1;
    for (let gr = r * 0.44; gr < r * 0.94; gr += r * 0.048) {
      ctx.beginPath();
      ctx.arc(0, 0, gr, 0, Math.PI * 2);
      ctx.stroke();
    }

    // Specular light sheen across vinyl
    const sheen = ctx.createConicGradient(0, 0, 0);
    sheen.addColorStop(0, 'rgba(255,255,255,0)');
    sheen.addColorStop(0.12, 'rgba(255,255,255,0.12)');
    sheen.addColorStop(0.24, 'rgba(255,255,255,0)');
    sheen.addColorStop(0.5, 'rgba(255,255,255,0)');
    sheen.addColorStop(0.62, 'rgba(255,255,255,0.10)');
    sheen.addColorStop(0.74, 'rgba(255,255,255,0)');
    sheen.addColorStop(1, 'rgba(255,255,255,0)');
    ctx.fillStyle = sheen;
    ctx.beginPath();
    ctx.arc(0, 0, r, 0, Math.PI * 2);
    ctx.fill();

    // Center album art label
    const labelR = r * 0.37;
    ctx.save();
    ctx.beginPath();
    ctx.arc(0, 0, labelR, 0, Math.PI * 2);
    ctx.clip();
    if (this.coverImg) {
      ctx.drawImage(this.coverImg, -labelR, -labelR, labelR * 2, labelR * 2);
    } else {
      ctx.fillStyle = `rgb(${ar}, ${ag}, ${ab})`;
      ctx.fillRect(-labelR, -labelR, labelR * 2, labelR * 2);
    }
    ctx.restore();

    // Crisp label rim + spindle hole
    ctx.strokeStyle = `rgba(${ar}, ${ag}, ${ab}, 0.65)`;
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.arc(0, 0, labelR, 0, Math.PI * 2);
    ctx.stroke();

    ctx.fillStyle = '#090B0F';
    ctx.beginPath();
    ctx.arc(0, 0, r * 0.055, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.35)';
    ctx.lineWidth = 1.5;
    ctx.stroke();

    ctx.restore();

    // Pivoting Tonearm on top-right
    const pivotX = cx + r * 0.96;
    const pivotY = cy - r * 0.72;
    const armLen = r * 1.12;
    const armAngle = this.isPlaying && !this.holdPaused
      ? 2.08 + this.progress * 0.24
      : 1.72;

    ctx.save();
    ctx.translate(pivotX, pivotY);
    // Pivot base
    ctx.fillStyle = '#252A34';
    ctx.beginPath();
    ctx.arc(0, 0, r * 0.13, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.22)';
    ctx.lineWidth = 1.5;
    ctx.stroke();

    ctx.rotate(armAngle);
    ctx.strokeStyle = '#DCE3EE';
    ctx.lineWidth = Math.max(3, r * 0.036);
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.lineTo(armLen * 0.84, 0);
    ctx.lineTo(armLen, r * 0.12);
    ctx.stroke();

    // Headshell cartridge
    ctx.fillStyle = `rgb(${ar}, ${ag}, ${ab})`;
    ctx.fillRect(armLen - r * 0.04, r * 0.07, r * 0.15, r * 0.09);
    ctx.restore();
  }

  private renderCassette(ctx: CanvasRenderingContext2D, w: number, h: number): void {
    const cw = Math.min(w * 0.88, h * 1.48);
    const ch = cw * 0.63;
    const x = (w - cw) / 2;
    const y = (h - ch) / 2;
    const [ar, ag, ab] = this.palette.accentRgb;

    // Brightened translucent acrylic shell
    ctx.save();
    ctx.beginPath();
    ctx.roundRect(x, y, cw, ch, 16);
    const bodyGrad = ctx.createLinearGradient(x, y, x, y + ch);
    bodyGrad.addColorStop(0, 'rgba(38, 44, 58, 0.94)');
    bodyGrad.addColorStop(1, 'rgba(18, 22, 30, 0.96)');
    ctx.fillStyle = bodyGrad;
    ctx.fill();
    ctx.strokeStyle = `rgba(${ar}, ${ag}, ${ab}, 0.55)`;
    ctx.lineWidth = 2;
    ctx.stroke();

    // Brightened illuminated artwork label sticker (Veloce 4.2 brightened cassette cover!)
    const lx = x + cw * 0.075;
    const ly = y + ch * 0.11;
    const lw = cw * 0.85;
    const lh = ch * 0.56;
    ctx.save();
    ctx.beginPath();
    ctx.roundRect(lx, ly, lw, lh, 10);
    ctx.clip();
    if (this.coverImg) {
      ctx.filter = 'brightness(1.16) saturate(1.12)';
      ctx.drawImage(this.coverImg, lx, ly - (lw - lh) * 0.25, lw, lw);
      ctx.filter = 'none';
      const veil = ctx.createLinearGradient(lx, ly, lx, ly + lh);
      veil.addColorStop(0, 'rgba(255,255,255,0.14)');
      veil.addColorStop(1, 'rgba(10,12,18,0.48)');
      ctx.fillStyle = veil;
      ctx.fillRect(lx, ly, lw, lh);
    } else {
      const lg = ctx.createLinearGradient(lx, ly, lx + lw, ly + lh);
      lg.addColorStop(0, `rgba(${ar}, ${ag}, ${ab}, 0.65)`);
      lg.addColorStop(1, 'rgba(20, 24, 34, 0.9)');
      ctx.fillStyle = lg;
      ctx.fillRect(lx, ly, lw, lh);
    }
    ctx.restore();

    // Tape window cutout
    const wx = x + cw * 0.19;
    const wy = y + ch * 0.27;
    const ww = cw * 0.62;
    const wh = ch * 0.28;
    ctx.beginPath();
    ctx.roundRect(wx, wy, ww, wh, wh * 0.48);
    ctx.fillStyle = 'rgba(10, 12, 16, 0.86)';
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.28)';
    ctx.lineWidth = 1.5;
    ctx.stroke();

    // Left & Right spinning reels with realistic tape pack thickness
    const leftCx = wx + ww * 0.24;
    const rightCx = wx + ww * 0.76;
    const reelCy = wy + wh * 0.5;
    const hubR = wh * 0.28;

    const leftTapeR = hubR + wh * 0.22 * (1 - this.progress * 0.72);
    const rightTapeR = hubR + wh * 0.22 * (0.28 + this.progress * 0.72);

    const drawReel = (rcx: number, tapeR: number) => {
      ctx.fillStyle = '#261D19';
      ctx.beginPath();
      ctx.arc(rcx, reelCy, tapeR, 0, Math.PI * 2);
      ctx.fill();

      ctx.save();
      ctx.translate(rcx, reelCy);
      ctx.rotate(this.angle);
      ctx.fillStyle = '#E5E9F0';
      ctx.beginPath();
      ctx.arc(0, 0, hubR, 0, Math.PI * 2);
      ctx.fill();
      ctx.fillStyle = '#12151C';
      ctx.beginPath();
      ctx.arc(0, 0, hubR * 0.56, 0, Math.PI * 2);
      ctx.fill();
      // 6 spool teeth
      ctx.fillStyle = '#E5E9F0';
      for (let i = 0; i < 6; i++) {
        const a = (i * Math.PI) / 3;
        ctx.fillRect(Math.cos(a) * hubR * 0.42 - 1.5, Math.sin(a) * hubR * 0.42 - 1.5, 3, 3);
      }
      ctx.restore();
    };

    drawReel(leftCx, leftTapeR);
    drawReel(rightCx, rightTapeR);

    // Bottom trapezoid tape head housing
    ctx.beginPath();
    ctx.moveTo(x + cw * 0.22, y + ch);
    ctx.lineTo(x + cw * 0.28, y + ch * 0.74);
    ctx.lineTo(x + cw * 0.72, y + ch * 0.74);
    ctx.lineTo(x + cw * 0.78, y + ch);
    ctx.closePath();
    ctx.fillStyle = 'rgba(14, 17, 24, 0.92)';
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.16)';
    ctx.lineWidth = 1.2;
    ctx.stroke();

    // Accent strip along bottom
    ctx.fillStyle = `rgba(${ar}, ${ag}, ${ab}, 0.85)`;
    ctx.fillRect(lx, ly + lh - 4, lw, 4);
    ctx.restore();
  }
}
