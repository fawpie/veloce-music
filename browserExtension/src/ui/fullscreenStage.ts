import { t } from '../i18n';
import { VELOCE_SCENES } from '../theme/presets';
import type {
  LyricsResult,
  TrackState,
  VelocePalette,
  VeloceSettings,
  VeloceVisualScene,
} from '../types';
import { InteractiveDeckRenderer } from '../visuals/interactiveVinyl';
import { AmbientSceneRenderer } from '../visuals/scenes';
import { ICONS } from './icons';

export interface FullscreenCallbacks {
  onClose: () => void;
  onTogglePlay: () => void;
  onPrev: () => void;
  onNext: () => void;
  onSeekTo: (sec: number) => void;
  onScrubDelta: (deltaSec: number) => void;
  onHoldPause: (paused: boolean) => void;
  onSelectScene: (scene: VeloceVisualScene) => void;
  onOpenLyricShare: (activeIdx: number) => void;
}

function formatTime(sec: number): string {
  if (!Number.isFinite(sec) || sec < 0) return '0:00';
  const m = Math.floor(sec / 60);
  const s = Math.floor(sec % 60);
  return `${m}:${s < 10 ? '0' : ''}${s}`;
}

export class FullscreenStageOverlay {
  readonly element: HTMLElement;
  private bgCanvas: HTMLCanvasElement;
  private sceneRenderer: AmbientSceneRenderer;
  private deckCanvas: HTMLCanvasElement;
  private deckRenderer: InteractiveDeckRenderer;
  private videoCanvas: HTMLCanvasElement;
  private videoCtx: CanvasRenderingContext2D | null;
  private videoFallbackWrap: HTMLElement;
  private videoFallbackImg: HTMLImageElement;
  private videoFallbackBadge: HTMLElement;
  private coverImg: HTMLImageElement;
  private coverWrap: HTMLElement;
  private deckWrap: HTMLElement;
  private videoWrap: HTMLElement;
  private titleEl: HTMLElement;
  private artistEl: HTMLElement;
  private playBtn: HTMLButtonElement;
  private timeCurEl: HTMLElement;
  private timeDurEl: HTMLElement;
  private seekInput: HTMLInputElement;
  private lyricsContainer: HTMLElement;
  private sceneBar: HTMLElement;
  private shareBtn: HTMLButtonElement;
  private closeBtn: HTMLButtonElement;

  private settings: VeloceSettings;
  private callbacks: FullscreenCallbacks;
  private getVideo: () => HTMLVideoElement | null;
  private isOpen = false;
  private lyrics: LyricsResult = { source: 'none', synced: false, lines: [], plainText: '' };
  private lastActiveIdx = -1;
  private lastKaraokeSetting: boolean;
  private videoRafId: number | null = null;
  private lastDuration = 0;
  private isSeeking = false;
  private keyHandler: (e: KeyboardEvent) => void;

  constructor(
    settings: VeloceSettings,
    palette: VelocePalette,
    getVideo: () => HTMLVideoElement | null,
    callbacks: FullscreenCallbacks,
  ) {
    this.settings = settings;
    this.lastKaraokeSetting = settings.karaokeHighlight;
    this.callbacks = callbacks;
    this.getVideo = getVideo;

    this.element = document.createElement('div');
    this.element.className = 'v-fullscreen-overlay';

    this.bgCanvas = document.createElement('canvas');
    this.bgCanvas.className = 'v-fs-bg';
    this.element.appendChild(this.bgCanvas);
    this.sceneRenderer = new AmbientSceneRenderer(this.bgCanvas, palette);
    this.sceneRenderer.setScene(settings.visualScene);
    this.sceneRenderer.setBatterySaver(settings.batterySaver);

    const inner = document.createElement('div');
    inner.className = 'v-fs-inner';
    this.element.appendChild(inner);

    // Top bar
    const topBar = document.createElement('div');
    topBar.className = 'v-fs-topbar';
    this.sceneBar = document.createElement('div');
    this.sceneBar.className = 'v-fs-scene-strip';

    const topRight = document.createElement('div');
    topRight.className = 'v-fs-top-actions';

    this.shareBtn = document.createElement('button');
    this.shareBtn.type = 'button';
    this.shareBtn.className = 'v-pill-btn';
    this.shareBtn.addEventListener('click', () =>
      this.callbacks.onOpenLyricShare(Math.max(0, this.lastActiveIdx)),
    );

    this.closeBtn = document.createElement('button');
    this.closeBtn.type = 'button';
    this.closeBtn.className = 'v-pill-btn v-fs-close';
    this.closeBtn.addEventListener('click', () => this.close());

    topRight.append(this.shareBtn, this.closeBtn);
    topBar.append(this.sceneBar, topRight);
    inner.appendChild(topBar);

    // Main 2-column stage
    const main = document.createElement('div');
    main.className = 'v-fs-main';

    const leftCol = document.createElement('div');
    leftCol.className = 'v-fs-left';

    this.coverWrap = document.createElement('div');
    this.coverWrap.className = 'v-fs-cover-wrap';
    this.coverImg = document.createElement('img');
    this.coverImg.className = 'v-fs-cover';
    this.coverImg.alt = '';
    this.coverWrap.appendChild(this.coverImg);

    this.deckWrap = document.createElement('div');
    this.deckWrap.className = 'v-fs-deck-wrap';
    this.deckCanvas = document.createElement('canvas');
    this.deckCanvas.className = 'v-fs-deck-canvas';
    this.deckWrap.appendChild(this.deckCanvas);
    this.deckRenderer = new InteractiveDeckRenderer(this.deckCanvas, palette, {
      onScrubDeltaSec: (d) => this.callbacks.onScrubDelta(d),
      onHoldPause: (p) => this.callbacks.onHoldPause(p),
    });

    this.videoWrap = document.createElement('div');
    this.videoWrap.className = 'v-fs-video-wrap';
    this.videoCanvas = document.createElement('canvas');
    this.videoCanvas.className = 'v-fs-video-canvas';
    this.videoCtx = this.videoCanvas.getContext('2d');

    this.videoFallbackWrap = document.createElement('div');
    this.videoFallbackWrap.className = 'v-fs-cover-wrap v-video-fallback';
    this.videoFallbackImg = document.createElement('img');
    this.videoFallbackImg.className = 'v-fs-cover';
    this.videoFallbackImg.alt = '';
    this.videoFallbackBadge = document.createElement('span');
    this.videoFallbackBadge.className = 'v-video-fallback-badge';
    this.videoFallbackWrap.append(this.videoFallbackImg, this.videoFallbackBadge);

    this.videoWrap.append(this.videoCanvas, this.videoFallbackWrap);

    this.titleEl = document.createElement('h1');
    this.titleEl.className = 'v-fs-title';
    this.artistEl = document.createElement('div');
    this.artistEl.className = 'v-fs-artist';

    // Seekbar
    const seekRow = document.createElement('div');
    seekRow.className = 'v-fs-seek-row';
    this.timeCurEl = document.createElement('span');
    this.timeCurEl.textContent = '0:00';
    this.seekInput = document.createElement('input');
    this.seekInput.type = 'range';
    this.seekInput.min = '0';
    this.seekInput.max = '1000';
    this.seekInput.value = '0';
    this.seekInput.className = 'v-seek-slider';
    this.seekInput.addEventListener('pointerdown', () => {
      this.isSeeking = true;
    });
    this.seekInput.addEventListener('input', () => {
      const pct = Number(this.seekInput.value) / 1000;
      this.seekInput.style.setProperty('--v-seek-pct', `${(pct * 100).toFixed(2)}%`);
      this.timeCurEl.textContent = formatTime(pct * this.lastDuration);
    });
    this.seekInput.addEventListener('change', () => {
      this.isSeeking = false;
      if (this.lastDuration > 0) {
        this.callbacks.onSeekTo((Number(this.seekInput.value) / 1000) * this.lastDuration);
      }
    });
    this.timeDurEl = document.createElement('span');
    this.timeDurEl.textContent = '0:00';
    seekRow.append(this.timeCurEl, this.seekInput, this.timeDurEl);

    // Transport buttons
    const controls = document.createElement('div');
    controls.className = 'v-fs-controls';
    const prevBtn = document.createElement('button');
    prevBtn.type = 'button';
    prevBtn.className = 'v-icon-btn v-lg';
    prevBtn.innerHTML = ICONS.prev;
    prevBtn.addEventListener('click', () => this.callbacks.onPrev());

    this.playBtn = document.createElement('button');
    this.playBtn.type = 'button';
    this.playBtn.className = 'v-play-fab v-lg';
    this.playBtn.innerHTML = ICONS.play;
    this.playBtn.addEventListener('click', () => this.callbacks.onTogglePlay());

    const nextBtn = document.createElement('button');
    nextBtn.type = 'button';
    nextBtn.className = 'v-icon-btn v-lg';
    nextBtn.innerHTML = ICONS.next;
    nextBtn.addEventListener('click', () => this.callbacks.onNext());

    controls.append(prevBtn, this.playBtn, nextBtn);

    leftCol.append(
      this.coverWrap,
      this.deckWrap,
      this.videoWrap,
      this.titleEl,
      this.artistEl,
      seekRow,
      controls,
    );

    // Right column: Karaoke lyrics
    const rightCol = document.createElement('div');
    rightCol.className = 'v-fs-right';
    this.lyricsContainer = document.createElement('div');
    this.lyricsContainer.className = 'v-fs-lyrics';
    rightCol.appendChild(this.lyricsContainer);

    main.append(leftCol, rightCol);
    inner.appendChild(main);

    this.keyHandler = (e: KeyboardEvent) => {
      if (!this.isOpen) return;
      const tag = (e.target as HTMLElement)?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA') return;
      if (e.key === 'Escape') {
        e.preventDefault();
        this.close();
      } else if (e.key === 'ArrowRight' && !e.shiftKey) {
        e.preventDefault();
        this.callbacks.onScrubDelta(5);
      } else if (e.key === 'ArrowLeft' && !e.shiftKey) {
        e.preventDefault();
        this.callbacks.onScrubDelta(-5);
      }
    };
    window.addEventListener('keydown', this.keyHandler);

    this.renderSceneStrip();
    this.applyLabels();
  }

  private renderSceneStrip(): void {
    this.sceneBar.innerHTML = '';
    for (const sc of VELOCE_SCENES) {
      const chip = document.createElement('button');
      chip.type = 'button';
      chip.className = `v-scene-chip${this.settings.visualScene === sc ? ' is-active' : ''}`;
      chip.textContent = t(this.settings.locale, `scene_${sc}`);
      chip.addEventListener('click', () => this.callbacks.onSelectScene(sc));
      this.sceneBar.appendChild(chip);
    }
  }

  applyLabels(): void {
    const loc = this.settings.locale;
    this.shareBtn.innerHTML = `${ICONS.share}<span>${t(loc, 'shareLyricCard')}</span>`;
    this.closeBtn.innerHTML = `${ICONS.exitFullscreen}<span>${t(loc, 'exitFullscreen')}</span>`;
    this.videoFallbackBadge.textContent = t(loc, 'videoUnavailableBadge');
    this.renderSceneStrip();
  }

  open(): void {
    if (this.isOpen) return;
    this.isOpen = true;
    this.element.classList.add('is-open');
    this.sceneRenderer.start();
    this.syncVisualMode();
  }

  close(): void {
    if (!this.isOpen) return;
    this.isOpen = false;
    this.element.classList.remove('is-open');
    this.sceneRenderer.stop();
    this.deckRenderer.stop();
    this.stopVideoLoop();
    this.callbacks.onClose();
  }

  toggle(): void {
    if (this.isOpen) this.close();
    else this.open();
  }

  getIsOpen(): boolean {
    return this.isOpen;
  }

  updateSettings(settings: VeloceSettings): void {
    const karaokeChanged = settings.karaokeHighlight !== this.lastKaraokeSetting;
    this.lastKaraokeSetting = settings.karaokeHighlight;
    this.settings = settings;
    this.sceneRenderer.setScene(settings.visualScene);
    this.sceneRenderer.setBatterySaver(settings.batterySaver);
    this.applyLabels();
    if (this.isOpen) this.syncVisualMode();
    if (karaokeChanged && this.lyrics.lines.length > 0) {
      this.setLyrics(this.lyrics);
    }
  }

  updatePalette(palette: VelocePalette): void {
    this.sceneRenderer.setPalette(palette);
    this.deckRenderer.setPalette(palette);
  }

  updateTrack(track: TrackState): void {
    this.lastDuration = track.duration;
    this.sceneRenderer.setPlaying(track.isPlaying);
    this.titleEl.textContent = track.title || t(this.settings.locale, 'nothingPlaying');
    this.artistEl.textContent = track.artist || '';
    this.playBtn.innerHTML = track.isPlaying ? ICONS.pause : ICONS.play;

    if (track.artworkUrl && this.coverImg.src !== track.artworkUrl) {
      this.coverImg.src = track.artworkUrl;
      this.videoFallbackImg.src = track.artworkUrl;
    }

    const pct = track.duration > 0 ? track.currentTime / track.duration : 0;
    this.deckRenderer.setState(track.isPlaying, pct, track.artworkUrl);

    if (!this.isSeeking) {
      this.seekInput.value = String(Math.round(pct * 1000));
      this.seekInput.style.setProperty('--v-seek-pct', `${(pct * 100).toFixed(2)}%`);
      this.timeCurEl.textContent = formatTime(track.currentTime);
    }
    this.timeDurEl.textContent = formatTime(track.duration);

    if (this.isOpen) {
      this.updateLyricsProgress(track.currentTime);
    }
  }

  private syncVisualMode(): void {
    if (!this.isOpen) return;
    const isVideo = this.settings.stageMode === 'VIDEO';
    const isDeck =
      this.settings.visualScene === 'VINYL_TURNTABLE' ||
      this.settings.visualScene === 'RETRO_CASSETTE';

    this.videoWrap.style.display = isVideo ? 'flex' : 'none';
    this.deckWrap.style.display = !isVideo && isDeck ? 'flex' : 'none';
    this.coverWrap.style.display = !isVideo && !isDeck ? 'flex' : 'none';

    if (isVideo) {
      this.deckRenderer.stop();
      this.startVideoLoop();
    } else {
      this.stopVideoLoop();
      if (isDeck) {
        this.deckRenderer.setMode(
          this.settings.visualScene === 'RETRO_CASSETTE' ? 'CASSETTE' : 'VINYL',
        );
        this.deckRenderer.start();
      } else {
        this.deckRenderer.stop();
      }
    }
  }

  private startVideoLoop(): void {
    if (this.videoRafId !== null) return;
    let lastDraw = 0;
    const draw = (now: number) => {
      if (!this.isOpen || this.settings.stageMode !== 'VIDEO') {
        this.videoRafId = null;
        return;
      }
      const interval = this.settings.batterySaver ? 66 : 32;
      if (!document.hidden && now - lastDraw >= interval) {
        lastDraw = now;
        const vid = this.getVideo();
        const ctx = this.videoCtx;
        const hasLiveStream = Boolean(vid && vid.readyState >= 2 && vid.videoWidth > 160 && vid.videoHeight > 90);
        if (hasLiveStream && ctx && vid) {
          this.videoCanvas.style.display = 'block';
          this.videoFallbackWrap.style.display = 'none';
          const w = 640;
          const h = Math.round((w * vid.videoHeight) / vid.videoWidth);
          if (this.videoCanvas.width !== w || this.videoCanvas.height !== h) {
            this.videoCanvas.width = w;
            this.videoCanvas.height = h;
          }
          try {
            ctx.drawImage(vid, 0, 0, w, h);
          } catch {
            // Ignore
          }
        } else {
          this.videoCanvas.style.display = 'none';
          this.videoFallbackWrap.style.display = 'flex';
        }
      }
      this.videoRafId = requestAnimationFrame(draw);
    };
    this.videoRafId = requestAnimationFrame(draw);
  }

  private stopVideoLoop(): void {
    if (this.videoRafId !== null) {
      cancelAnimationFrame(this.videoRafId);
      this.videoRafId = null;
    }
  }

  setLyrics(result: LyricsResult): void {
    this.lyrics = result;
    this.lastActiveIdx = -1;
    this.lyricsContainer.innerHTML = '';
    this.shareBtn.style.display = result.lines.length > 0 ? 'inline-flex' : 'none';

    if (result.lines.length === 0) {
      this.lyricsContainer.innerHTML = `<div class="v-empty-note v-fs-empty">${t(this.settings.locale, 'lyricsNotFound')}</div>`;
      return;
    }

    result.lines.forEach((line, idx) => {
      const row = document.createElement('div');
      row.className = 'v-fs-lyric-line';
      row.dataset.index = String(idx);
      if (result.synced) {
        row.addEventListener('click', () => this.callbacks.onSeekTo(line.startSec));
      }

      if (result.synced && line.words.length > 0 && this.settings.karaokeHighlight) {
        line.words.forEach((w, wIdx) => {
          const span = document.createElement('span');
          span.className = 'v-lyric-word';
          span.textContent = wIdx < line.words.length - 1 ? `${w.text} ` : w.text;
          span.dataset.start = String(w.startSec);
          span.dataset.end = String(w.endSec);
          row.appendChild(span);
        });
      } else {
        row.textContent = line.text;
      }
      this.lyricsContainer.appendChild(row);
    });
  }

  private updateLyricsProgress(timeSec: number): void {
    if (!this.lyrics.synced || this.lyrics.lines.length === 0) return;

    let activeIdx = -1;
    for (let i = 0; i < this.lyrics.lines.length; i++) {
      if (timeSec >= this.lyrics.lines[i].startSec - 0.12) activeIdx = i;
      else break;
    }

    const rows = this.lyricsContainer.querySelectorAll<HTMLElement>('.v-fs-lyric-line');
    if (activeIdx !== this.lastActiveIdx) {
      this.lastActiveIdx = activeIdx;
      rows.forEach((row, idx) => {
        const dist = activeIdx >= 0 ? Math.abs(idx - activeIdx) : 0;
        row.classList.toggle('is-active', idx === activeIdx);
        row.classList.toggle('is-past', idx < activeIdx);
        row.classList.toggle('is-near', activeIdx >= 0 && dist === 1);
        row.classList.toggle('is-far', activeIdx >= 0 && dist >= 2);
      });
      if (activeIdx >= 0 && rows[activeIdx]) {
        rows[activeIdx].scrollIntoView({ behavior: 'smooth', block: 'center' });
      }
    }

    if (activeIdx >= 0 && this.settings.karaokeHighlight && rows[activeIdx]) {
      const words = rows[activeIdx].querySelectorAll<HTMLElement>('.v-lyric-word');
      words.forEach((wEl) => {
        const s = parseFloat(wEl.dataset.start ?? '0');
        const e = parseFloat(wEl.dataset.end ?? '0');
        const pct =
          timeSec <= s
            ? 0
            : timeSec >= e
              ? 100
              : ((timeSec - s) / Math.max(0.05, e - s)) * 100;
        wEl.style.setProperty('--v-word-fill', `${pct.toFixed(1)}%`);
        wEl.classList.toggle('is-sung', pct > 2);
      });
    }
  }

  destroy(): void {
    window.removeEventListener('keydown', this.keyHandler);
    this.sceneRenderer.destroy();
    this.deckRenderer.stop();
    this.stopVideoLoop();
  }
}
