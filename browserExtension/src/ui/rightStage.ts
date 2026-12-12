import { t } from '../i18n';
import type {
  LyricsResult,
  QueueItem,
  TrackState,
  VelocePalette,
  VeloceRightTab,
  VeloceSettings,
  VeloceStageMode,
} from '../types';
import { InteractiveDeckRenderer } from '../visuals/interactiveVinyl';
import { AmbientSceneRenderer } from '../visuals/scenes';
import { ICONS } from './icons';

export interface RightStageCallbacks {
  onStageModeChange: (mode: VeloceStageMode) => void;
  onSeekTo: (seconds: number) => void;
  onScrubDelta: (deltaSec: number) => void;
  onHoldPause: (paused: boolean) => void;
  onPlayQueueItem: (item: QueueItem) => void;
  onOpenFullscreen: () => void;
  onOpenLyricShare: (activeIdx: number) => void;
}

export class RightStagePane {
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
  private artworkImg: HTMLImageElement;
  private artworkWrap: HTMLElement;
  private deckWrap: HTMLElement;
  private deckHintEl: HTMLElement;
  private videoWrap: HTMLElement;
  private titleEl: HTMLElement;
  private artistEl: HTMLElement;
  private stageBody: HTMLElement;
  private lyricsBody: HTMLElement;
  private queueBody: HTMLElement;
  private tabButtons: Map<VeloceRightTab, HTMLButtonElement> = new Map();
  private songBtn!: HTMLButtonElement;
  private videoBtn!: HTMLButtonElement;
  private activeTab: VeloceRightTab = 'STAGE';
  private settings: VeloceSettings;
  private callbacks: RightStageCallbacks;
  private lyrics: LyricsResult = { source: 'none', synced: false, lines: [], plainText: '' };
  private lastActiveLyricIdx = -1;
  private lastKaraokeSetting: boolean;
  private videoRafId: number | null = null;
  private currentVideoGetter: () => HTMLVideoElement | null;
  private isVisible = true;

  constructor(
    settings: VeloceSettings,
    palette: VelocePalette,
    getVideo: () => HTMLVideoElement | null,
    callbacks: RightStageCallbacks,
  ) {
    this.settings = settings;
    this.lastKaraokeSetting = settings.karaokeHighlight;
    this.callbacks = callbacks;
    this.currentVideoGetter = getVideo;

    this.element = document.createElement('aside');
    this.element.className = 'v-right-pane v-surface';

    this.bgCanvas = document.createElement('canvas');
    this.bgCanvas.className = 'v-stage-bg-canvas';
    this.element.appendChild(this.bgCanvas);
    this.sceneRenderer = new AmbientSceneRenderer(this.bgCanvas, palette);
    this.sceneRenderer.setScene(settings.visualScene);
    this.sceneRenderer.setBatterySaver(settings.batterySaver);

    const content = document.createElement('div');
    content.className = 'v-right-content';
    this.element.appendChild(content);

    // Top bar: tabs + fullscreen button
    const topBar = document.createElement('div');
    topBar.className = 'v-right-topbar';
    const tabsWrap = document.createElement('div');
    tabsWrap.className = 'v-segmented';
    for (const tab of ['STAGE', 'LYRICS', 'QUEUE'] as VeloceRightTab[]) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'v-seg-btn';
      btn.dataset.tab = tab;
      btn.addEventListener('click', () => this.setActiveTab(tab));
      this.tabButtons.set(tab, btn);
      tabsWrap.appendChild(btn);
    }
    const fsBtn = document.createElement('button');
    fsBtn.type = 'button';
    fsBtn.className = 'v-icon-btn v-fs-trigger';
    fsBtn.innerHTML = ICONS.fullscreen;
    fsBtn.addEventListener('click', () => this.callbacks.onOpenFullscreen());
    topBar.append(tabsWrap, fsBtn);
    content.appendChild(topBar);

    // Song | Video Mode pill
    const modeRow = document.createElement('div');
    modeRow.className = 'v-mode-row';
    const modePill = document.createElement('div');
    modePill.className = 'v-mode-pill';
    this.songBtn = document.createElement('button');
    this.songBtn.type = 'button';
    this.songBtn.className = 'v-mode-btn';
    this.songBtn.addEventListener('click', () => this.callbacks.onStageModeChange('SONG'));

    this.videoBtn = document.createElement('button');
    this.videoBtn.type = 'button';
    this.videoBtn.className = 'v-mode-btn';
    this.videoBtn.addEventListener('click', () => this.callbacks.onStageModeChange('VIDEO'));

    modePill.append(this.songBtn, this.videoBtn);
    modeRow.appendChild(modePill);
    content.appendChild(modeRow);

    // Stage body
    this.stageBody = document.createElement('div');
    this.stageBody.className = 'v-right-body v-stage-body';

    this.artworkWrap = document.createElement('div');
    this.artworkWrap.className = 'v-stage-artwork-wrap';
    this.artworkImg = document.createElement('img');
    this.artworkImg.className = 'v-stage-artwork';
    this.artworkImg.alt = '';
    this.artworkWrap.appendChild(this.artworkImg);

    this.deckWrap = document.createElement('div');
    this.deckWrap.className = 'v-stage-deck-wrap';
    this.deckCanvas = document.createElement('canvas');
    this.deckCanvas.className = 'v-stage-deck-canvas';
    this.deckHintEl = document.createElement('div');
    this.deckHintEl.className = 'v-stage-hint';
    this.deckWrap.append(this.deckCanvas, this.deckHintEl);

    this.deckRenderer = new InteractiveDeckRenderer(this.deckCanvas, palette, {
      onScrubDeltaSec: (d) => this.callbacks.onScrubDelta(d),
      onHoldPause: (p) => this.callbacks.onHoldPause(p),
    });

    // Video container with smooth high-res artwork fallback when audio-only
    this.videoWrap = document.createElement('div');
    this.videoWrap.className = 'v-stage-video-wrap';
    this.videoCanvas = document.createElement('canvas');
    this.videoCanvas.className = 'v-stage-video-canvas';
    this.videoCtx = this.videoCanvas.getContext('2d');

    this.videoFallbackWrap = document.createElement('div');
    this.videoFallbackWrap.className = 'v-video-fallback';
    this.videoFallbackImg = document.createElement('img');
    this.videoFallbackImg.className = 'v-stage-artwork';
    this.videoFallbackImg.alt = '';
    this.videoFallbackBadge = document.createElement('span');
    this.videoFallbackBadge.className = 'v-video-fallback-badge';
    this.videoFallbackWrap.append(this.videoFallbackImg, this.videoFallbackBadge);

    this.videoWrap.append(this.videoCanvas, this.videoFallbackWrap);

    const meta = document.createElement('div');
    meta.className = 'v-stage-meta';
    this.titleEl = document.createElement('div');
    this.titleEl.className = 'v-stage-title';
    this.artistEl = document.createElement('div');
    this.artistEl.className = 'v-stage-artist';
    meta.append(this.titleEl, this.artistEl);

    this.stageBody.append(this.artworkWrap, this.deckWrap, this.videoWrap, meta);

    // Lyrics body
    this.lyricsBody = document.createElement('div');
    this.lyricsBody.className = 'v-right-body v-lyrics-body';

    // Queue body
    this.queueBody = document.createElement('div');
    this.queueBody.className = 'v-right-body v-queue-body';

    content.append(this.stageBody, this.lyricsBody, this.queueBody);

    this.applyLabels();
    this.setActiveTab('STAGE');
    this.sceneRenderer.start();
  }

  applyLabels(): void {
    const loc = this.settings.locale;
    this.tabButtons.get('STAGE')!.textContent = t(loc, 'stageTab');
    this.tabButtons.get('LYRICS')!.textContent = t(loc, 'lyricsTab');
    this.tabButtons.get('QUEUE')!.textContent = t(loc, 'queueTab');
    this.songBtn.innerHTML = `${ICONS.music}<span>${t(loc, 'songMode')}</span>`;
    this.videoBtn.innerHTML = `${ICONS.video}<span>${t(loc, 'videoMode')}</span>`;
    this.videoFallbackBadge.textContent = t(loc, 'videoUnavailableBadge');
    const fsBtn = this.element.querySelector<HTMLButtonElement>('.v-fs-trigger');
    if (fsBtn) fsBtn.title = t(loc, 'fullscreenStage');
    this.updateDeckHint();
  }

  private updateDeckHint(): void {
    const loc = this.settings.locale;
    this.deckHintEl.textContent =
      this.settings.visualScene === 'RETRO_CASSETTE'
        ? t(loc, 'cassetteHint')
        : t(loc, 'vinylHint');
  }

  setVisible(visible: boolean): void {
    this.isVisible = visible;
    this.element.classList.toggle('is-hidden', !visible);
    if (visible) {
      this.sceneRenderer.start();
      this.syncVisualModeLoops();
    } else {
      this.sceneRenderer.stop();
      this.deckRenderer.stop();
      this.stopVideoLoop();
    }
  }

  setActiveTab(tab: VeloceRightTab): void {
    this.activeTab = tab;
    for (const [k, btn] of this.tabButtons) {
      btn.classList.toggle('is-active', k === tab);
    }
    this.stageBody.style.display = tab === 'STAGE' ? 'flex' : 'none';
    this.lyricsBody.style.display = tab === 'LYRICS' ? 'flex' : 'none';
    this.queueBody.style.display = tab === 'QUEUE' ? 'flex' : 'none';
    this.syncVisualModeLoops();
  }

  updateSettings(settings: VeloceSettings): void {
    const karaokeChanged = settings.karaokeHighlight !== this.lastKaraokeSetting;
    this.lastKaraokeSetting = settings.karaokeHighlight;
    this.settings = settings;
    this.sceneRenderer.setScene(settings.visualScene);
    this.sceneRenderer.setBatterySaver(settings.batterySaver);
    this.songBtn.classList.toggle('is-active', settings.stageMode === 'SONG');
    this.videoBtn.classList.toggle('is-active', settings.stageMode === 'VIDEO');
    this.applyLabels();
    this.syncVisualModeLoops();
    if (karaokeChanged && this.lyrics.lines.length > 0) {
      this.setLyrics(this.lyrics);
    }
  }

  updatePalette(palette: VelocePalette): void {
    this.sceneRenderer.setPalette(palette);
    this.deckRenderer.setPalette(palette);
  }

  updateTrack(track: TrackState): void {
    const loc = this.settings.locale;
    this.sceneRenderer.setPlaying(track.isPlaying);
    this.titleEl.textContent = track.title || t(loc, 'nothingPlaying');
    this.artistEl.textContent = track.artist || t(loc, 'pickTrackHint');

    if (track.artworkUrl && this.artworkImg.src !== track.artworkUrl) {
      this.artworkImg.src = track.artworkUrl;
      this.videoFallbackImg.src = track.artworkUrl;
    }
    this.artworkImg.style.opacity = track.artworkUrl ? '1' : '0.18';
    this.videoFallbackImg.style.opacity = track.artworkUrl ? '1' : '0.2';

    const progress = track.duration > 0 ? track.currentTime / track.duration : 0;
    this.deckRenderer.setState(track.isPlaying, progress, track.artworkUrl);

    this.syncVisualModeLoops();
    this.updateLyricsProgress(track.currentTime);
  }

  private syncVisualModeLoops(): void {
    if (!this.isVisible || this.activeTab !== 'STAGE') {
      this.deckRenderer.stop();
      this.stopVideoLoop();
      return;
    }

    const isVideoMode = this.settings.stageMode === 'VIDEO';
    const isDeckScene =
      this.settings.visualScene === 'VINYL_TURNTABLE' ||
      this.settings.visualScene === 'RETRO_CASSETTE';

    this.videoWrap.style.display = isVideoMode ? 'flex' : 'none';
    this.deckWrap.style.display = !isVideoMode && isDeckScene ? 'flex' : 'none';
    this.artworkWrap.style.display = !isVideoMode && !isDeckScene ? 'flex' : 'none';

    if (isVideoMode) {
      this.deckRenderer.stop();
      this.startVideoLoop();
    } else {
      this.stopVideoLoop();
      if (isDeckScene) {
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
      if (!this.isVisible || this.activeTab !== 'STAGE' || this.settings.stageMode !== 'VIDEO') {
        this.videoRafId = null;
        return;
      }
      const interval = this.settings.batterySaver ? 66 : 32;
      if (!document.hidden && now - lastDraw >= interval) {
        lastDraw = now;
        const vid = this.currentVideoGetter();
        const ctx = this.videoCtx;
        const hasLiveStream = Boolean(vid && vid.readyState >= 2 && vid.videoWidth > 160 && vid.videoHeight > 90);
        if (hasLiveStream && ctx && vid) {
          this.videoCanvas.style.display = 'block';
          this.videoFallbackWrap.style.display = 'none';
          const targetW = 480;
          const targetH = Math.round((targetW * vid.videoHeight) / vid.videoWidth);
          if (this.videoCanvas.width !== targetW || this.videoCanvas.height !== targetH) {
            this.videoCanvas.width = targetW;
            this.videoCanvas.height = targetH;
          }
          try {
            ctx.drawImage(vid, 0, 0, targetW, targetH);
          } catch {
            // Ignore transient decode errors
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

  setLyricsLoading(): void {
    this.lyricsBody.innerHTML = `<div class="v-empty-note">${t(this.settings.locale, 'lyricsLoading')}</div>`;
  }

  setLyrics(result: LyricsResult): void {
    this.lyrics = result;
    this.lastActiveLyricIdx = -1;
    this.lyricsBody.innerHTML = '';
    const loc = this.settings.locale;

    if (result.lines.length === 0) {
      this.lyricsBody.innerHTML = `<div class="v-empty-note">${t(loc, 'lyricsNotFound')}</div>`;
      return;
    }

    const headRow = document.createElement('div');
    headRow.className = 'v-lyrics-head-row';

    const badge = document.createElement('div');
    badge.className = 'v-lyrics-badge';
    badge.textContent =
      result.source === 'lrclib' ? t(loc, 'lyricsSourceLrclib') : t(loc, 'lyricsSourceYtm');

    const shareBtn = document.createElement('button');
    shareBtn.type = 'button';
    shareBtn.className = 'v-lyrics-share-btn';
    shareBtn.innerHTML = `${ICONS.share}<span>${t(loc, 'shareLyricCard')}</span>`;
    shareBtn.addEventListener('click', () =>
      this.callbacks.onOpenLyricShare(Math.max(0, this.lastActiveLyricIdx)),
    );

    headRow.append(badge, shareBtn);
    this.lyricsBody.appendChild(headRow);

    const list = document.createElement('div');
    list.className = 'v-lyrics-list';

    result.lines.forEach((line, idx) => {
      const row = document.createElement('div');
      row.className = 'v-lyric-line';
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

      list.appendChild(row);
    });

    this.lyricsBody.appendChild(list);
  }

  updateLyricsProgress(currentTimeSec: number): void {
    if (!this.lyrics.synced || this.lyrics.lines.length === 0) return;

    let activeIdx = -1;
    for (let i = 0; i < this.lyrics.lines.length; i++) {
      if (currentTimeSec >= this.lyrics.lines[i].startSec - 0.12) {
        activeIdx = i;
      } else {
        break;
      }
    }

    const rows = this.lyricsBody.querySelectorAll<HTMLElement>('.v-lyric-line');
    if (activeIdx !== this.lastActiveLyricIdx) {
      this.lastActiveLyricIdx = activeIdx;
      rows.forEach((row, idx) => {
        const dist = activeIdx >= 0 ? Math.abs(idx - activeIdx) : 0;
        row.classList.toggle('is-active', idx === activeIdx);
        row.classList.toggle('is-past', idx < activeIdx);
        row.classList.toggle('is-near', activeIdx >= 0 && dist === 1);
        row.classList.toggle('is-far', activeIdx >= 0 && dist >= 2);
      });
      if (activeIdx >= 0 && rows[activeIdx] && this.activeTab === 'LYRICS') {
        rows[activeIdx].scrollIntoView({ behavior: 'smooth', block: 'center' });
      }
    }

    if (activeIdx >= 0 && this.settings.karaokeHighlight && rows[activeIdx]) {
      const words = rows[activeIdx].querySelectorAll<HTMLElement>('.v-lyric-word');
      words.forEach((wEl) => {
        const s = parseFloat(wEl.dataset.start ?? '0');
        const e = parseFloat(wEl.dataset.end ?? '0');
        const pct =
          currentTimeSec <= s
            ? 0
            : currentTimeSec >= e
              ? 100
              : ((currentTimeSec - s) / Math.max(0.05, e - s)) * 100;
        wEl.style.setProperty('--v-word-fill', `${pct.toFixed(1)}%`);
        wEl.classList.toggle('is-sung', pct > 2);
      });
    }
  }

  updateQueue(items: QueueItem[]): void {
    this.queueBody.innerHTML = '';
    if (items.length === 0) {
      this.queueBody.innerHTML = `<div class="v-empty-note">${t(this.settings.locale, 'queueEmpty')}</div>`;
      return;
    }

    const list = document.createElement('div');
    list.className = 'v-queue-list';
    items.forEach((item) => {
      const row = document.createElement('button');
      row.type = 'button';
      row.className = `v-queue-item${item.isActive ? ' is-active' : ''}`;
      row.addEventListener('click', () => this.callbacks.onPlayQueueItem(item));

      const img = document.createElement('img');
      img.className = 'v-queue-thumb';
      img.src = item.artworkUrl;
      img.alt = '';

      const info = document.createElement('div');
      info.className = 'v-queue-info';
      const title = document.createElement('div');
      title.className = 'v-queue-title';
      title.textContent = item.title;
      const artist = document.createElement('div');
      artist.className = 'v-queue-artist';
      artist.textContent = item.artist;
      info.append(title, artist);

      const dur = document.createElement('span');
      dur.className = 'v-queue-dur';
      dur.textContent = item.duration;

      row.append(img, info, dur);
      list.appendChild(row);
    });
    this.queueBody.appendChild(list);
  }

  destroy(): void {
    this.sceneRenderer.destroy();
    this.deckRenderer.stop();
    this.stopVideoLoop();
  }
}
