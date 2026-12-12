import type { VelocePalette, VeloceVisualScene } from '../types';

interface Star {
  x: number;
  y: number;
  z: number;
  size: number;
  twinkle: number;
}

interface LavaBlob {
  ax: number;
  ay: number;
  fx: number;
  fy: number;
  phase: number;
  radius: number;
  useSecondary: boolean;
}

export class AmbientSceneRenderer {
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D | null;
  private rafId: number | null = null;
  private running = false;
  private scene: VeloceVisualScene = 'AURORA_MESH';
  private palette: VelocePalette;
  private isPlaying = false;
  private batterySaver = false;
  private time = 0;
  private lastFrameMs = 0;
  private stars: Star[] = [];
  private blobs: LavaBlob[] = [];
  private grainCanvas: HTMLCanvasElement | null = null;
  private visibilityHandler: () => void;

  constructor(canvas: HTMLCanvasElement, initialPalette: VelocePalette) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.palette = initialPalette;

    for (let i = 0; i < 85; i++) {
      this.stars.push({
        x: Math.random(),
        y: Math.random(),
        z: 0.25 + Math.random() * 0.75,
        size: 0.7 + Math.random() * 1.9,
        twinkle: Math.random() * Math.PI * 2,
      });
    }

    for (let i = 0; i < 6; i++) {
      this.blobs.push({
        ax: 0.2 + Math.random() * 0.6,
        ay: 0.2 + Math.random() * 0.6,
        fx: 0.25 + Math.random() * 0.35,
        fy: 0.22 + Math.random() * 0.38,
        phase: Math.random() * Math.PI * 2,
        radius: 0.28 + Math.random() * 0.18,
        useSecondary: i % 2 === 1,
      });
    }

    this.visibilityHandler = () => {
      if (document.hidden) {
        this.pauseLoop();
      } else if (this.running) {
        this.resumeLoop();
      }
    };
    document.addEventListener('visibilitychange', this.visibilityHandler);
  }

  setScene(scene: VeloceVisualScene): void {
    this.scene = scene;
  }

  setPalette(palette: VelocePalette): void {
    this.palette = palette;
  }

  setPlaying(isPlaying: boolean): void {
    this.isPlaying = isPlaying;
  }

  setBatterySaver(enabled: boolean): void {
    this.batterySaver = enabled;
  }

  start(): void {
    this.running = true;
    if (!document.hidden) {
      this.resumeLoop();
    }
  }

  stop(): void {
    this.running = false;
    this.pauseLoop();
  }

  destroy(): void {
    this.stop();
    document.removeEventListener('visibilitychange', this.visibilityHandler);
  }

  private resumeLoop(): void {
    if (this.rafId !== null) return;
    this.lastFrameMs = performance.now();
    const tick = (now: number) => {
      if (!this.running || document.hidden) {
        this.rafId = null;
        return;
      }
      // Cap at ~30fps normally, or ~10fps in Battery Saver mode
      const minInterval = this.batterySaver ? 100 : 32;
      if (now - this.lastFrameMs >= minInterval) {
        const dt = Math.min(0.1, (now - this.lastFrameMs) / 1000);
        this.lastFrameMs = now;
        const speed = this.isPlaying ? 1.0 : 0.32;
        this.time += dt * speed;
        this.renderFrame();
      }
      this.rafId = requestAnimationFrame(tick);
    };
    this.rafId = requestAnimationFrame(tick);
  }

  private pauseLoop(): void {
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
  }

  private ensureSize(): [number, number] {
    const rect = this.canvas.getBoundingClientRect();
    const dpr = Math.min(window.devicePixelRatio || 1, 1.25);
    const w = Math.max(120, Math.round(rect.width * dpr));
    const h = Math.max(120, Math.round(rect.height * dpr));
    if (this.canvas.width !== w || this.canvas.height !== h) {
      this.canvas.width = w;
      this.canvas.height = h;
    }
    return [w, h];
  }

  private rgba(rgb: [number, number, number], alpha: number): string {
    return `rgba(${rgb[0]}, ${rgb[1]}, ${rgb[2]}, ${alpha})`;
  }

  private ensureGrainPattern(): HTMLCanvasElement {
    if (this.grainCanvas) return this.grainCanvas;
    const c = document.createElement('canvas');
    c.width = 96;
    c.height = 96;
    const gctx = c.getContext('2d');
    if (gctx) {
      const img = gctx.createImageData(96, 96);
      for (let i = 0; i < img.data.length; i += 4) {
        const v = Math.floor(Math.random() * 255);
        img.data[i] = v;
        img.data[i + 1] = v;
        img.data[i + 2] = v;
        img.data[i + 3] = 20;
      }
      gctx.putImageData(img, 0, 0);
    }
    this.grainCanvas = c;
    return c;
  }

  private renderFrame(): void {
    const ctx = this.ctx;
    if (!ctx) return;
    const [w, h] = this.ensureSize();
    const p1 = this.palette.primaryRgb;
    const p2 = this.palette.secondaryRgb;
    const t = this.time;

    // Deep obsidian base
    ctx.fillStyle = '#07090D';
    ctx.fillRect(0, 0, w, h);

    switch (this.scene) {
      case 'CLASSIC':
      case 'VINYL_TURNTABLE':
      case 'RETRO_CASSETTE': {
        const g1 = ctx.createRadialGradient(
          w * (0.35 + Math.sin(t * 0.25) * 0.08),
          h * (0.28 + Math.cos(t * 0.2) * 0.06),
          0,
          w * 0.5,
          h * 0.45,
          Math.max(w, h) * 0.85,
        );
        const intensity = this.scene === 'RETRO_CASSETTE' ? 0.34 : 0.28;
        g1.addColorStop(0, this.rgba(p1, intensity));
        g1.addColorStop(0.55, this.rgba(p2, intensity * 0.42));
        g1.addColorStop(1, 'rgba(7, 9, 13, 0)');
        ctx.fillStyle = g1;
        ctx.fillRect(0, 0, w, h);
        break;
      }

      case 'AURORA_MESH': {
        for (let i = 0; i < 4; i++) {
          const cx = w * (0.25 + 0.5 * Math.sin(t * (0.22 + i * 0.07) + i * 1.6));
          const cy = h * (0.25 + 0.5 * Math.cos(t * (0.19 + i * 0.06) + i * 1.1));
          const r = Math.max(w, h) * (0.48 + 0.12 * Math.sin(t * 0.4 + i));
          const col = i % 2 === 0 ? p1 : p2;
          const grad = ctx.createRadialGradient(cx, cy, 0, cx, cy, r);
          grad.addColorStop(0, this.rgba(col, 0.36));
          grad.addColorStop(0.5, this.rgba(col, 0.12));
          grad.addColorStop(1, this.rgba(col, 0));
          ctx.fillStyle = grad;
          ctx.fillRect(0, 0, w, h);
        }
        break;
      }

      case 'COSMIC_STARFIELD': {
        const neb = ctx.createRadialGradient(w * 0.5, h * 0.35, 0, w * 0.5, h * 0.5, Math.max(w, h) * 0.8);
        neb.addColorStop(0, this.rgba(p1, 0.26));
        neb.addColorStop(0.6, this.rgba(p2, 0.12));
        neb.addColorStop(1, 'rgba(5, 7, 12, 0)');
        ctx.fillStyle = neb;
        ctx.fillRect(0, 0, w, h);

        for (const s of this.stars) {
          const sx = ((s.x + t * 0.012 * s.z) % 1) * w;
          const sy = ((s.y + t * 0.005 * s.z) % 1) * h;
          const alpha = 0.28 + 0.65 * (0.5 + 0.5 * Math.sin(t * 2.1 + s.twinkle));
          ctx.fillStyle = `rgba(255, 255, 255, ${alpha.toFixed(2)})`;
          ctx.beginPath();
          ctx.arc(sx, sy, s.size * s.z, 0, Math.PI * 2);
          ctx.fill();
        }
        break;
      }

      case 'CINEMATIC_GRAIN': {
        const grad = ctx.createLinearGradient(0, 0, w, h);
        grad.addColorStop(0, this.rgba(p1, 0.32));
        grad.addColorStop(0.5, 'rgba(12, 14, 18, 0.92)');
        grad.addColorStop(1, this.rgba(p2, 0.28));
        ctx.fillStyle = grad;
        ctx.fillRect(0, 0, w, h);

        // Anamorphic horizontal lens flare
        const flareY = h * (0.36 + 0.1 * Math.sin(t * 0.35));
        const flare = ctx.createLinearGradient(0, flareY - 22, 0, flareY + 22);
        flare.addColorStop(0, 'rgba(255,255,255,0)');
        flare.addColorStop(0.5, this.rgba(p1, 0.18));
        flare.addColorStop(1, 'rgba(255,255,255,0)');
        ctx.fillStyle = flare;
        ctx.fillRect(0, flareY - 22, w, 44);

        const pat = ctx.createPattern(this.ensureGrainPattern(), 'repeat');
        if (pat) {
          ctx.save();
          ctx.translate((t * 37) % 96, (t * 23) % 96);
          ctx.fillStyle = pat;
          ctx.fillRect(-96, -96, w + 192, h + 192);
          ctx.restore();
        }
        break;
      }

      case 'LIQUID_LAVA': {
        for (const b of this.blobs) {
          const cx = w * (0.5 + Math.sin(t * b.fx + b.phase) * 0.38);
          const cy = h * (0.5 + Math.cos(t * b.fy + b.phase * 1.3) * 0.36);
          const r = Math.min(w, h) * b.radius;
          const col = b.useSecondary ? p2 : p1;
          const grad = ctx.createRadialGradient(cx, cy, r * 0.12, cx, cy, r);
          grad.addColorStop(0, this.rgba(col, 0.56));
          grad.addColorStop(0.65, this.rgba(col, 0.18));
          grad.addColorStop(1, this.rgba(col, 0));
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(cx, cy, r, 0, Math.PI * 2);
          ctx.fill();
        }
        break;
      }

      case 'SOUNDWAVE_HORIZON': {
        // Atmospheric horizon glow + animated layered sine waves (matching Veloce 4.2 Soundwave Horizon)
        const sky = ctx.createLinearGradient(0, 0, 0, h);
        sky.addColorStop(0, this.rgba(p2, 0.24));
        sky.addColorStop(0.55, this.rgba(p1, 0.16));
        sky.addColorStop(1, 'rgba(6, 8, 12, 0.96)');
        ctx.fillStyle = sky;
        ctx.fillRect(0, 0, w, h);

        const baseY = h * 0.62;
        for (let layer = 0; layer < 4; layer++) {
          ctx.beginPath();
          ctx.moveTo(0, h);
          const amp = (14 + layer * 8) * (this.isPlaying ? 1.15 : 0.45);
          const freq = 0.008 + layer * 0.003;
          const speed = (0.9 + layer * 0.35) * (layer % 2 === 0 ? 1 : -1);
          for (let x = 0; x <= w; x += 12) {
            const y =
              baseY +
              layer * 18 +
              Math.sin(x * freq + t * speed + layer) * amp +
              Math.cos(x * freq * 1.7 - t * speed * 0.6) * (amp * 0.45);
            ctx.lineTo(x, y);
          }
          ctx.lineTo(w, h);
          ctx.closePath();
          const col = layer % 2 === 0 ? p1 : p2;
          ctx.fillStyle = this.rgba(col, 0.16 - layer * 0.025);
          ctx.fill();
          ctx.strokeStyle = this.rgba(col, 0.42 - layer * 0.07);
          ctx.lineWidth = 1.4;
          ctx.stroke();
        }
        break;
      }

      case 'PRISM_RAYS': {
        const originX = w * 0.5;
        const originY = h * 0.18;
        ctx.save();
        for (let i = 0; i < 7; i++) {
          const angle = -0.75 + i * 0.25 + Math.sin(t * 0.45 + i) * 0.08;
          const spread = 0.11;
          const len = Math.max(w, h) * 1.3;
          ctx.beginPath();
          ctx.moveTo(originX, originY);
          ctx.lineTo(originX + Math.sin(angle - spread) * len, originY + Math.cos(angle - spread) * len);
          ctx.lineTo(originX + Math.sin(angle + spread) * len, originY + Math.cos(angle + spread) * len);
          ctx.closePath();
          const col = i % 2 === 0 ? p1 : p2;
          const rayGrad = ctx.createLinearGradient(originX, originY, originX, h);
          rayGrad.addColorStop(0, this.rgba(col, 0.28));
          rayGrad.addColorStop(0.7, this.rgba(col, 0.07));
          rayGrad.addColorStop(1, 'rgba(0,0,0,0)');
          ctx.fillStyle = rayGrad;
          ctx.fill();
        }
        ctx.restore();
        break;
      }
    }

    // Gentle vignette so dark-stage white text is always razor-sharp and readable
    const vig = ctx.createRadialGradient(w * 0.5, h * 0.5, Math.min(w, h) * 0.22, w * 0.5, h * 0.5, Math.max(w, h) * 0.78);
    vig.addColorStop(0, 'rgba(0,0,0,0)');
    vig.addColorStop(1, 'rgba(4,6,10,0.58)');
    ctx.fillStyle = vig;
    ctx.fillRect(0, 0, w, h);
  }
}
