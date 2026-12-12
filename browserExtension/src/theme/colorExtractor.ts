import type { VelocePalette, VeloceSurfaceStyle, VeloceVibrancy } from '../types';
import { buildPaletteFromRgb, rgbToHsl } from './presets';

export interface ExtractedColorSample {
  dominant: [number, number, number];
  secondary: [number, number, number];
  isMonochrome: boolean;
}

const SAMPLE_SIZE = 32;
const CACHE_LIMIT = 50;

export class ColorExtractor {
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D | null;
  private cache = new Map<string, ExtractedColorSample>();
  private smoothedPrimary: [number, number, number] | null = null;
  private smoothedSecondary: [number, number, number] | null = null;

  constructor() {
    this.canvas = document.createElement('canvas');
    this.canvas.width = SAMPLE_SIZE;
    this.canvas.height = SAMPLE_SIZE;
    this.ctx = this.canvas.getContext('2d', { willReadFrequently: true });
  }

  private analyzeImageData(data: Uint8ClampedArray): ExtractedColorSample {
    const bins = new Map<number, { r: number; g: number; b: number; w: number; sat: number }>();
    let satSum = 0;
    let maxSat = 0;
    let validPixels = 0;
    let chromaticPixels = 0;

    for (let i = 0; i < data.length; i += 4) {
      const a = data[i + 3];
      if (a < 180) continue;
      const r = data[i];
      const g = data[i + 1];
      const b = data[i + 2];

      const [h, s, l] = rgbToHsl(r, g, b);
      validPixels++;
      satSum += s;
      if (s > maxSat) maxSat = s;

      // Ignore near-black and blown-out white pixels for chromatic histogram
      if (l < 0.09 || l > 0.92) continue;
      if (s > 0.14) chromaticPixels++;

      const hueBucket = Math.floor(h * 18) % 18;
      const weight = 0.25 + s * 2.4 + (1 - Math.abs(l - 0.52) * 1.4);
      const cur = bins.get(hueBucket) ?? { r: 0, g: 0, b: 0, w: 0, sat: 0 };
      cur.r += r * weight;
      cur.g += g * weight;
      cur.b += b * weight;
      cur.w += weight;
      cur.sat += s * weight;
      bins.set(hueBucket, cur);
    }

    const avgSat = validPixels > 0 ? satSum / validPixels : 0;
    const chromaticRatio = validPixels > 0 ? chromaticPixels / validPixels : 0;

    // Strict Monochrome (B&W) cover detection — prevents false blue fallback on grayscale art
    if (validPixels === 0 || (avgSat < 0.085 && maxSat < 0.18) || chromaticRatio < 0.035) {
      return {
        dominant: [226, 232, 240],
        secondary: [130, 138, 152],
        isMonochrome: true,
      };
    }

    const sorted = [...bins.entries()]
      .map(([bucket, val]) => ({
        bucket,
        r: val.r / val.w,
        g: val.g / val.w,
        b: val.b / val.w,
        w: val.w,
        avgSat: val.sat / val.w,
      }))
      .filter((x) => x.avgSat > 0.12)
      .sort((a, b) => b.w - a.w);

    if (sorted.length === 0) {
      return {
        dominant: [226, 232, 240],
        secondary: [130, 138, 152],
        isMonochrome: true,
      };
    }

    const primary = sorted[0];
    // Pick a secondary bucket at least 2 hue steps away for rich aurora/gradient depth
    const secondary =
      sorted.find((b) => {
        const dist = Math.min(Math.abs(b.bucket - primary.bucket), 18 - Math.abs(b.bucket - primary.bucket));
        return dist >= 2;
      }) ?? sorted[Math.min(1, sorted.length - 1)];

    return {
      dominant: [Math.round(primary.r), Math.round(primary.g), Math.round(primary.b)],
      secondary: [Math.round(secondary.r), Math.round(secondary.g), Math.round(secondary.b)],
      isMonochrome: false,
    };
  }

  private putCache(key: string, sample: ExtractedColorSample): void {
    if (this.cache.size >= CACHE_LIMIT) {
      const oldest = this.cache.keys().next().value;
      if (oldest) this.cache.delete(oldest);
    }
    this.cache.set(key, sample);
  }

  private loadImage(url: string): Promise<HTMLImageElement | null> {
    return new Promise((resolve) => {
      const img = new Image();
      img.crossOrigin = 'anonymous';
      img.decoding = 'async';
      img.onload = () => resolve(img);
      img.onerror = () => resolve(null);
      img.src = url;
    });
  }

  private async fetchAsDataUrlViaBg(url: string): Promise<string | null> {
    try {
      const res = await chrome.runtime.sendMessage({ type: 'FETCH_IMAGE_DATA_URL', url });
      if (res && typeof res.dataUrl === 'string') {
        return res.dataUrl;
      }
    } catch {
      // Background proxy optional
    }
    return null;
  }

  async extractFromImageUrl(
    url: string,
    vibrancy: VeloceVibrancy,
    surface: VeloceSurfaceStyle,
  ): Promise<VelocePalette | null> {
    if (!url || !this.ctx) return null;
    const cached = this.cache.get(url);
    if (cached) {
      this.smoothedPrimary = cached.dominant;
      this.smoothedSecondary = cached.secondary;
      return buildPaletteFromRgb(cached.dominant, cached.secondary, cached.isMonochrome, vibrancy, surface);
    }

    let img = await this.loadImage(url);
    let sample: ExtractedColorSample | null = null;

    if (img) {
      try {
        this.ctx.clearRect(0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
        this.ctx.drawImage(img, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
        const data = this.ctx.getImageData(0, 0, SAMPLE_SIZE, SAMPLE_SIZE).data;
        sample = this.analyzeImageData(data);
      } catch {
        sample = null;
      }
    }

    if (!sample) {
      const dataUrl = await this.fetchAsDataUrlViaBg(url);
      if (dataUrl) {
        img = await this.loadImage(dataUrl);
        if (img) {
          try {
            this.ctx.clearRect(0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
            this.ctx.drawImage(img, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
            const data = this.ctx.getImageData(0, 0, SAMPLE_SIZE, SAMPLE_SIZE).data;
            sample = this.analyzeImageData(data);
          } catch {
            sample = null;
          }
        }
      }
    }

    if (!sample) return null;
    this.putCache(url, sample);
    this.smoothedPrimary = sample.dominant;
    this.smoothedSecondary = sample.secondary;
    return buildPaletteFromRgb(sample.dominant, sample.secondary, sample.isMonochrome, vibrancy, surface);
  }

  /**
   * Samples live <video> frame on-demand with exponential smoothing so ambience glides organically.
   */
  extractFromVideo(
    video: HTMLVideoElement,
    vibrancy: VeloceVibrancy,
    surface: VeloceSurfaceStyle,
  ): VelocePalette | null {
    if (!this.ctx || video.readyState < 2 || video.videoWidth === 0 || video.videoHeight === 0) {
      return null;
    }
    try {
      this.ctx.drawImage(video, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
      const data = this.ctx.getImageData(0, 0, SAMPLE_SIZE, SAMPLE_SIZE).data;
      const raw = this.analyzeImageData(data);

      if (raw.isMonochrome) {
        this.smoothedPrimary = raw.dominant;
        this.smoothedSecondary = raw.secondary;
        return buildPaletteFromRgb(raw.dominant, raw.secondary, true, vibrancy, surface);
      }

      const alpha = 0.28;
      if (!this.smoothedPrimary || !this.smoothedSecondary) {
        this.smoothedPrimary = raw.dominant;
        this.smoothedSecondary = raw.secondary;
      } else {
        this.smoothedPrimary = [
          Math.round(this.smoothedPrimary[0] + (raw.dominant[0] - this.smoothedPrimary[0]) * alpha),
          Math.round(this.smoothedPrimary[1] + (raw.dominant[1] - this.smoothedPrimary[1]) * alpha),
          Math.round(this.smoothedPrimary[2] + (raw.dominant[2] - this.smoothedPrimary[2]) * alpha),
        ];
        this.smoothedSecondary = [
          Math.round(this.smoothedSecondary[0] + (raw.secondary[0] - this.smoothedSecondary[0]) * alpha),
          Math.round(this.smoothedSecondary[1] + (raw.secondary[1] - this.smoothedSecondary[1]) * alpha),
          Math.round(this.smoothedSecondary[2] + (raw.secondary[2] - this.smoothedSecondary[2]) * alpha),
        ];
      }

      return buildPaletteFromRgb(
        this.smoothedPrimary,
        this.smoothedSecondary,
        false,
        vibrancy,
        surface,
      );
    } catch {
      return null;
    }
  }
}
