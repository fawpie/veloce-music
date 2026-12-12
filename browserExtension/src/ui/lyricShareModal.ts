import { t } from '../i18n';
import type { LyricsResult, TrackState, VeloceLocale, VelocePalette } from '../types';
import { ICONS } from './icons';

export type ShareCardTheme = 'ALBUM_GLOW' | 'MIDNIGHT' | 'MINIMAL' | 'ACCENT';

const THEMES: ShareCardTheme[] = ['ALBUM_GLOW', 'MIDNIGHT', 'MINIMAL', 'ACCENT'];
const MAX_SELECTED_LINES = 6;

export class LyricShareModal {
  readonly element: HTMLElement;
  private locale: VeloceLocale;
  private palette: VelocePalette;
  private track: TrackState | null = null;
  private lyrics: LyricsResult = { source: 'none', synced: false, lines: [], plainText: '' };
  private selectedIndices = new Set<number>();
  private theme: ShareCardTheme = 'ALBUM_GLOW';
  private loadedArtImg: HTMLImageElement | null = null;
  private loadedArtUrl = '';
  private isOpen = false;

  private titleEl: HTMLElement;
  private linesListEl: HTMLElement;
  private themeRowEl: HTMLElement;
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D | null;
  private downloadBtn: HTMLButtonElement;
  private hintEl: HTMLElement;
  private keyHandler: (e: KeyboardEvent) => void;
  private onToast?: (msg: string) => void;

  constructor(locale: VeloceLocale, palette: VelocePalette, onToast?: (msg: string) => void) {
    this.locale = locale;
    this.palette = palette;
    this.onToast = onToast;

    this.element = document.createElement('div');
    this.element.className = 'v-modal-backdrop v-share-modal';
    this.element.addEventListener('click', (e) => {
      if (e.target === this.element) this.close();
    });

    const card = document.createElement('div');
    card.className = 'v-modal-dialog v-surface v-share-dialog';

    const header = document.createElement('div');
    header.className = 'v-modal-header';
    this.titleEl = document.createElement('h2');
    this.titleEl.className = 'v-modal-title';
    const closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'v-icon-btn';
    closeBtn.innerHTML = ICONS.close;
    closeBtn.addEventListener('click', () => this.close());
    header.append(this.titleEl, closeBtn);

    const body = document.createElement('div');
    body.className = 'v-share-body';

    // Left column: line selector + theme picker
    const left = document.createElement('div');
    left.className = 'v-share-left';

    this.hintEl = document.createElement('div');
    this.hintEl.className = 'v-field-hint';

    this.linesListEl = document.createElement('div');
    this.linesListEl.className = 'v-share-lines';

    this.themeRowEl = document.createElement('div');
    this.themeRowEl.className = 'v-chip-grid v-share-themes';

    left.append(this.hintEl, this.linesListEl, this.themeRowEl);

    // Right column: live canvas preview + download button
    const right = document.createElement('div');
    right.className = 'v-share-right';

    this.canvas = document.createElement('canvas');
    this.canvas.className = 'v-share-canvas';
    this.canvas.width = 900;
    this.canvas.height = 1125;
    this.ctx = this.canvas.getContext('2d');

    const actions = document.createElement('div');
    actions.className = 'v-share-actions';
    this.downloadBtn = document.createElement('button');
    this.downloadBtn.type = 'button';
    this.downloadBtn.className = 'v-primary-btn';
    this.downloadBtn.addEventListener('click', () => this.downloadPng());
    actions.appendChild(this.downloadBtn);

    right.append(this.canvas, actions);
    body.append(left, right);
    card.append(header, body);
    this.element.appendChild(card);

    this.keyHandler = (e: KeyboardEvent) => {
      if (this.isOpen && e.key === 'Escape') {
        e.preventDefault();
        e.stopPropagation();
        this.close();
      }
    };
    window.addEventListener('keydown', this.keyHandler, true);
  }

  updateLocale(locale: VeloceLocale): void {
    this.locale = locale;
    if (this.isOpen) this.refreshChrome();
  }

  updatePalette(palette: VelocePalette): void {
    this.palette = palette;
    if (this.isOpen) this.renderCanvas();
  }

  open(track: TrackState, lyrics: LyricsResult, activeLineIdx: number): void {
    this.track = track;
    this.lyrics = lyrics;
    this.selectedIndices.clear();

    const total = lyrics.lines.length;
    if (total > 0) {
      const start = activeLineIdx >= 0 ? Math.max(0, Math.min(total - 1, activeLineIdx)) : 0;
      const count = Math.min(3, total - start);
      for (let i = 0; i < count; i++) {
        this.selectedIndices.add(start + i);
      }
    }

    this.isOpen = true;
    this.element.classList.add('is-open');
    this.refreshChrome();
    this.renderLinesList();
    this.renderThemeChips();
    void this.loadArtworkForCanvas(track.artworkUrl).then(() => this.renderCanvas());
    this.renderCanvas();
  }

  close(): void {
    this.isOpen = false;
    this.element.classList.remove('is-open');
  }

  getIsOpen(): boolean {
    return this.isOpen;
  }

  private refreshChrome(): void {
    this.titleEl.textContent = t(this.locale, 'shareCardTitle');
    this.hintEl.textContent = t(this.locale, 'shareCardHint');
    this.downloadBtn.innerHTML = `${ICONS.download}<span>${t(this.locale, 'shareDownloadPng')}</span>`;
    this.renderThemeChips();
  }

  private renderThemeChips(): void {
    this.themeRowEl.innerHTML = '';
    for (const theme of THEMES) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `v-choice-chip${this.theme === theme ? ' is-active' : ''}`;
      btn.textContent = t(this.locale, `shareTheme_${theme}`);
      btn.addEventListener('click', () => {
        this.theme = theme;
        this.renderThemeChips();
        this.renderCanvas();
      });
      this.themeRowEl.appendChild(btn);
    }
  }

  private renderLinesList(): void {
    this.linesListEl.innerHTML = '';
    if (this.lyrics.lines.length === 0) {
      this.linesListEl.innerHTML = `<div class="v-empty-note">${t(this.locale, 'lyricsNotFound')}</div>`;
      return;
    }

    this.lyrics.lines.forEach((line, idx) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `v-share-line-btn${this.selectedIndices.has(idx) ? ' is-selected' : ''}`;
      btn.textContent = line.text;
      btn.addEventListener('click', () => {
        if (this.selectedIndices.has(idx)) {
          if (this.selectedIndices.size > 1) {
            this.selectedIndices.delete(idx);
          }
        } else if (this.selectedIndices.size < MAX_SELECTED_LINES) {
          this.selectedIndices.add(idx);
        }
        this.renderLinesList();
        this.renderCanvas();
      });
      this.linesListEl.appendChild(btn);
    });
  }

  private async loadArtworkForCanvas(url: string): Promise<void> {
    if (!url) {
      this.loadedArtImg = null;
      this.loadedArtUrl = '';
      return;
    }
    if (url === this.loadedArtUrl && this.loadedArtImg) return;

    const loadImg = (src: string): Promise<HTMLImageElement | null> =>
      new Promise((resolve) => {
        const img = new Image();
        img.crossOrigin = 'anonymous';
        img.onload = () => resolve(img);
        img.onerror = () => resolve(null);
        img.src = src;
      });

    // Prefer background dataUrl fetch so canvas never gets CORS-tainted on export
    try {
      const bgRes = await chrome.runtime.sendMessage({ type: 'FETCH_IMAGE_DATA_URL', url });
      if (bgRes && typeof bgRes.dataUrl === 'string') {
        const img = await loadImg(bgRes.dataUrl);
        if (img) {
          this.loadedArtImg = img;
          this.loadedArtUrl = url;
          return;
        }
      }
    } catch {
      // Fallback below
    }

    const direct = await loadImg(url);
    if (direct) {
      this.loadedArtImg = direct;
      this.loadedArtUrl = url;
    }
  }

  private wrapText(ctx: CanvasRenderingContext2D, text: string, maxWidth: number): string[] {
    const words = text.split(/\s+/);
    const lines: string[] = [];
    let current = '';
    for (const w of words) {
      const next = current ? `${current} ${w}` : w;
      if (ctx.measureText(next).width > maxWidth && current) {
        lines.push(current);
        current = w;
      } else {
        current = next;
      }
    }
    if (current) lines.push(current);
    return lines;
  }

  private renderCanvas(): void {
    const ctx = this.ctx;
    if (!ctx) return;
    const W = this.canvas.width;
    const H = this.canvas.height;
    const [ar, ag, ab] = this.palette.accentRgb;
    const [sr, sg, sb] = this.palette.secondaryRgb;

    ctx.clearRect(0, 0, W, H);

    // 1. Background by theme
    if (this.theme === 'ALBUM_GLOW') {
      ctx.fillStyle = '#080B12';
      ctx.fillRect(0, 0, W, H);

      const g1 = ctx.createRadialGradient(W * 0.2, H * 0.18, 20, W * 0.3, H * 0.3, W * 0.95);
      g1.addColorStop(0, `rgba(${ar}, ${ag}, ${ab}, 0.62)`);
      g1.addColorStop(0.55, `rgba(${sr}, ${sg}, ${sb}, 0.24)`);
      g1.addColorStop(1, 'rgba(8, 11, 18, 0.95)');
      ctx.fillStyle = g1;
      ctx.fillRect(0, 0, W, H);

      const g2 = ctx.createRadialGradient(W * 0.85, H * 0.88, 10, W * 0.8, H * 0.8, W * 0.72);
      g2.addColorStop(0, `rgba(${sr}, ${sg}, ${sb}, 0.45)`);
      g2.addColorStop(1, 'rgba(8, 11, 18, 0)');
      ctx.fillStyle = g2;
      ctx.fillRect(0, 0, W, H);
    } else if (this.theme === 'MIDNIGHT') {
      const g = ctx.createLinearGradient(0, 0, W, H);
      g.addColorStop(0, '#090D18');
      g.addColorStop(0.5, '#0F172A');
      g.addColorStop(1, '#05070D');
      ctx.fillStyle = g;
      ctx.fillRect(0, 0, W, H);
    } else if (this.theme === 'MINIMAL') {
      ctx.fillStyle = '#111215';
      ctx.fillRect(0, 0, W, H);
    } else {
      // ACCENT
      const g = ctx.createLinearGradient(0, 0, W, H);
      g.addColorStop(0, `rgb(${ar}, ${ag}, ${ab})`);
      g.addColorStop(1, `rgb(${Math.round(sr * 0.75)}, ${Math.round(sg * 0.75)}, ${Math.round(sb * 0.75)})`);
      ctx.fillStyle = g;
      ctx.fillRect(0, 0, W, H);
    }

    const isAccentBg = this.theme === 'ACCENT';
    const textColor = isAccentBg ? '#070A0F' : '#FFFFFF';
    const mutedColor = isAccentBg ? 'rgba(7, 10, 15, 0.72)' : 'rgba(255, 255, 255, 0.68)';

    // Inner glass card frame
    ctx.save();
    ctx.beginPath();
    ctx.roundRect(56, 56, W - 112, H - 112, 42);
    ctx.fillStyle = isAccentBg
      ? 'rgba(255, 255, 255, 0.16)'
      : this.theme === 'MINIMAL'
        ? 'rgba(255, 255, 255, 0.04)'
        : 'rgba(10, 14, 22, 0.48)';
    ctx.fill();
    ctx.strokeStyle = isAccentBg ? 'rgba(7, 10, 15, 0.16)' : 'rgba(255, 255, 255, 0.16)';
    ctx.lineWidth = 2;
    ctx.stroke();
    ctx.restore();

    // Header: Album art + Title + Artist
    const artSize = 112;
    const artX = 104;
    const artY = 108;
    ctx.save();
    ctx.beginPath();
    ctx.roundRect(artX, artY, artSize, artSize, 22);
    ctx.clip();
    if (this.loadedArtImg) {
      ctx.drawImage(this.loadedArtImg, artX, artY, artSize, artSize);
    } else {
      ctx.fillStyle = `rgba(${ar}, ${ag}, ${ab}, 0.35)`;
      ctx.fillRect(artX, artY, artSize, artSize);
    }
    ctx.restore();

    const trackTitle = this.track?.title || 'Veloce Music';
    const trackArtist = this.track?.artist || 'YouTube Music';

    ctx.fillStyle = textColor;
    ctx.font = '800 32px Inter, system-ui, -apple-system, Segoe UI, sans-serif';
    ctx.textBaseline = 'top';
    const titleLines = this.wrapText(ctx, trackTitle, W - 360).slice(0, 2);
    titleLines.forEach((l, i) => {
      ctx.fillText(l, artX + artSize + 28, artY + 14 + i * 38);
    });

    ctx.fillStyle = mutedColor;
    ctx.font = '600 24px Inter, system-ui, -apple-system, Segoe UI, sans-serif';
    ctx.fillText(trackArtist.slice(0, 42), artX + artSize + 28, artY + 18 + titleLines.length * 38);

    // Selected lyric lines
    const sorted = [...this.selectedIndices]
      .sort((a, b) => a - b)
      .map((idx) => this.lyrics.lines[idx]?.text)
      .filter((s): s is string => Boolean(s));

    const fontSize = sorted.length >= 5 ? 36 : sorted.length >= 3 ? 42 : 48;
    ctx.font = `800 ${fontSize}px Inter, system-ui, -apple-system, Segoe UI, sans-serif`;
    ctx.fillStyle = textColor;

    const maxTextW = W - 208;
    const wrappedBlocks: string[] = [];
    for (const rawLine of sorted) {
      wrappedBlocks.push(...this.wrapText(ctx, rawLine, maxTextW));
    }

    const lineH = Math.round(fontSize * 1.38);
    const totalH = wrappedBlocks.length * lineH;
    const bodyTop = 270;
    const bodyBottom = H - 170;
    let curY = Math.max(bodyTop, bodyTop + (bodyBottom - bodyTop - totalH) / 2);

    // Subtle quote accent bar
    ctx.fillStyle = isAccentBg ? 'rgba(7, 10, 15, 0.35)' : `rgb(${ar}, ${ag}, ${ab})`;
    ctx.beginPath();
    ctx.roundRect(104, curY - 22, 68, 7, 4);
    ctx.fill();

    ctx.fillStyle = textColor;
    for (const line of wrappedBlocks) {
      if (curY + lineH > bodyBottom + 20) break;
      ctx.fillText(line, 104, curY);
      curY += lineH;
    }

    // Footer watermark
    ctx.fillStyle = mutedColor;
    ctx.font = '700 22px Inter, system-ui, -apple-system, Segoe UI, sans-serif';
    ctx.fillText('VELOCE · YOUTUBE MUSIC', 104, H - 118);
  }

  private downloadPng(): void {
    try {
      const url = this.canvas.toDataURL('image/png');
      const a = document.createElement('a');
      a.href = url;
      a.download = 'veloce-lyrics.png';
      document.body.appendChild(a);
      a.click();
      a.remove();
      this.onToast?.(t(this.locale, 'shareDownloadedToast'));
    } catch {
      this.onToast?.(t(this.locale, 'shareErrorToast'));
    }
  }

  destroy(): void {
    window.removeEventListener('keydown', this.keyHandler, true);
  }
}
