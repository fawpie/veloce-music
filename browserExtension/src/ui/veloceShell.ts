import { t } from '../i18n';
import { applyPaletteToRoot } from '../theme/presets';
import type {
  LyricsResult,
  QualitySkipEntry,
  QueueItem,
  ShelfItem,
  ShelfSection,
  TrackState,
  VeloceCenterTab,
  VelocePalette,
  VeloceSettings,
} from '../types';
import type { GenreNode } from '../visuals/genreGlobe';
import { CenterWorkspace } from './centerViews';
import { FullscreenStageOverlay } from './fullscreenStage';
import { ICONS, VELOCE_LOGO_SVG } from './icons';
import { RightStagePane } from './rightStage';

export interface ShellCallbacks {
  onToggleVeloceMode: (enabled: boolean) => void;
  onNavigateTab: (tab: VeloceCenterTab) => void;
  onSearchSubmit: (query: string) => void;
  onRefreshFeed: () => void;
  onClickShelfItem: (item: ShelfItem) => void;
  onSelectGenre: (genre: GenreNode) => void;
  onUpdateSettings: (partial: Partial<VeloceSettings>) => void;
  onResetDefaults: () => void;
  onTogglePlay: () => void;
  onPrev: () => void;
  onNext: () => void;
  onSeekTo: (sec: number) => void;
  onScrubDelta: (deltaSec: number) => void;
  onHoldPause: (paused: boolean) => void;
  onSetVolume: (vol01: number) => void;
  onToggleMute: () => void;
  onToggleLike: () => void;
  onToggleDislike: () => void;
  onToggleShuffle: () => void;
  onToggleRepeat: () => void;
  onPlayQueueItem: (item: QueueItem) => void;
  onStageModeChange: (mode: 'SONG' | 'VIDEO') => void;
}

function formatTime(sec: number): string {
  if (!Number.isFinite(sec) || sec < 0) return '0:00';
  const m = Math.floor(sec / 60);
  const s = Math.floor(sec % 60);
  return `${m}:${s < 10 ? '0' : ''}${s}`;
}

export class VeloceShell {
  readonly root: HTMLElement;
  readonly classicPill: HTMLButtonElement;
  readonly center: CenterWorkspace;
  readonly rightStage: RightStagePane;
  readonly fullscreen: FullscreenStageOverlay;

  private sidebarEl: HTMLElement;
  private collapseBtn: HTMLButtonElement;
  private navButtons = new Map<VeloceCenterTab, HTMLButtonElement>();
  private searchInput: HTMLInputElement;
  private refreshBtn: HTMLButtonElement;
  private modeToggleVeloceBtn: HTMLButtonElement;
  private modeToggleClassicBtn: HTMLButtonElement;
  private toastEl: HTMLElement;
  private toastTimer: number | null = null;

  // Dock elements
  private dockArt: HTMLImageElement;
  private dockTitle: HTMLElement;
  private dockArtist: HTMLElement;
  private likeContainer: HTMLElement;
  private shuffleBtn: HTMLButtonElement;
  private prevBtn: HTMLButtonElement;
  private playBtn: HTMLButtonElement;
  private nextBtn: HTMLButtonElement;
  private repeatBtn: HTMLButtonElement;
  private timeCurEl: HTMLElement;
  private timeDurEl: HTMLElement;
  private seekInput: HTMLInputElement;
  private volBtn: HTMLButtonElement;
  private volInput: HTMLInputElement;
  private rightToggleBtn: HTMLButtonElement;
  private fsBtn: HTMLButtonElement;

  private settings: VeloceSettings;
  private callbacks: ShellCallbacks;
  private isSeeking = false;
  private lastDuration = 0;
  private lastLikeStatus: TrackState['likeStatus'] = 'NONE';
  private lastLikeStyle: VeloceSettings['likeStyle'];

  constructor(
    settings: VeloceSettings,
    palette: VelocePalette,
    getVideo: () => HTMLVideoElement | null,
    callbacks: ShellCallbacks,
  ) {
    this.settings = settings;
    this.callbacks = callbacks;
    this.lastLikeStyle = settings.likeStyle;

    // 1. Main Veloce root container
    this.root = document.createElement('div');
    this.root.id = 'veloce-root';
    applyPaletteToRoot(this.root, palette, settings.surfaceStyle);

    // 2. Classic YT Music floating restore pill
    this.classicPill = document.createElement('button');
    this.classicPill.id = 'veloce-classic-pill';
    this.classicPill.type = 'button';
    this.classicPill.innerHTML = `${VELOCE_LOGO_SVG}<span>Veloce</span>`;
    this.classicPill.addEventListener('click', () => this.callbacks.onToggleVeloceMode(true));

    // 3. Top Header
    const header = document.createElement('header');
    header.className = 'v-header v-surface';

    const brand = document.createElement('div');
    brand.className = 'v-brand';
    brand.innerHTML = `${VELOCE_LOGO_SVG}<span class="v-brand-name">Veloce</span>`;
    brand.addEventListener('click', () => this.callbacks.onNavigateTab('home'));

    const searchWrap = document.createElement('form');
    searchWrap.className = 'v-search-bar';
    searchWrap.innerHTML = `<span class="v-search-icon">${ICONS.search}</span>`;
    this.searchInput = document.createElement('input');
    this.searchInput.type = 'search';
    this.searchInput.className = 'v-search-input';
    searchWrap.appendChild(this.searchInput);
    searchWrap.addEventListener('submit', (e) => {
      e.preventDefault();
      const q = this.searchInput.value.trim();
      if (q) {
        this.callbacks.onSearchSubmit(q);
      }
    });

    const headerActions = document.createElement('div');
    headerActions.className = 'v-header-actions';

    this.refreshBtn = document.createElement('button');
    this.refreshBtn.type = 'button';
    this.refreshBtn.className = 'v-icon-btn';
    this.refreshBtn.innerHTML = ICONS.refresh;
    this.refreshBtn.addEventListener('click', () => this.callbacks.onRefreshFeed());

    // Prominent 1-click Veloce / Classic YT Music toggle pill
    const modeSwitch = document.createElement('div');
    modeSwitch.className = 'v-mode-switch';
    this.modeToggleVeloceBtn = document.createElement('button');
    this.modeToggleVeloceBtn.type = 'button';
    this.modeToggleVeloceBtn.className = 'v-switch-pill is-active';
    this.modeToggleVeloceBtn.addEventListener('click', () => this.callbacks.onToggleVeloceMode(true));

    this.modeToggleClassicBtn = document.createElement('button');
    this.modeToggleClassicBtn.type = 'button';
    this.modeToggleClassicBtn.className = 'v-switch-pill';
    this.modeToggleClassicBtn.addEventListener('click', () => this.callbacks.onToggleVeloceMode(false));

    modeSwitch.append(this.modeToggleVeloceBtn, this.modeToggleClassicBtn);
    headerActions.append(this.refreshBtn, modeSwitch);
    header.append(brand, searchWrap, headerActions);

    // 4. 3-Pane Body (Left Sidebar | Center Workspace | Right Stage Pane)
    const body = document.createElement('div');
    body.className = 'v-workspace';

    this.sidebarEl = document.createElement('nav');
    this.sidebarEl.className = 'v-sidebar v-surface';
    const navList = document.createElement('div');
    navList.className = 'v-nav-list';

    const navItems: { tab: VeloceCenterTab; icon: string; labelKey: string }[] = [
      { tab: 'home', icon: ICONS.home, labelKey: 'navHome' },
      { tab: 'explore', icon: ICONS.explore, labelKey: 'navExplore' },
      { tab: 'search', icon: ICONS.search, labelKey: 'navSearch' },
      { tab: 'library', icon: ICONS.library, labelKey: 'navLibrary' },
      { tab: 'globe', icon: ICONS.globe, labelKey: 'navGlobe' },
      { tab: 'theme', icon: ICONS.theme, labelKey: 'navTheme' },
      { tab: 'quality', icon: ICONS.shield, labelKey: 'navQuality' },
      { tab: 'settings', icon: ICONS.settings, labelKey: 'navSettings' },
    ];

    navItems.forEach((item, idx) => {
      if (idx === 4) {
        const sep = document.createElement('div');
        sep.className = 'v-nav-sep';
        navList.appendChild(sep);
      }
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'v-nav-item';
      btn.dataset.tab = item.tab;
      btn.innerHTML = `<span class="v-nav-icon">${item.icon}</span><span class="v-nav-label"></span>`;
      btn.addEventListener('click', () => this.callbacks.onNavigateTab(item.tab));
      this.navButtons.set(item.tab, btn);
      navList.appendChild(btn);
    });

    this.collapseBtn = document.createElement('button');
    this.collapseBtn.type = 'button';
    this.collapseBtn.className = 'v-sidebar-collapse';
    this.collapseBtn.addEventListener('click', () =>
      this.callbacks.onUpdateSettings({ sidebarCollapsed: !this.settings.sidebarCollapsed }),
    );
    this.sidebarEl.append(navList, this.collapseBtn);

    this.center = new CenterWorkspace(settings, palette, {
      onClickShelfItem: callbacks.onClickShelfItem,
      onRefreshFeed: callbacks.onRefreshFeed,
      onSelectGenre: callbacks.onSelectGenre,
      onUpdateSettings: callbacks.onUpdateSettings,
      onResetDefaults: callbacks.onResetDefaults,
    });

    this.rightStage = new RightStagePane(settings, palette, getVideo, {
      onStageModeChange: callbacks.onStageModeChange,
      onSeekTo: callbacks.onSeekTo,
      onScrubDelta: callbacks.onScrubDelta,
      onHoldPause: callbacks.onHoldPause,
      onPlayQueueItem: callbacks.onPlayQueueItem,
      onOpenFullscreen: () => this.fullscreen.open(),
    });

    body.append(this.sidebarEl, this.center.element, this.rightStage.element);

    // 5. Bottom Player Dock
    const dock = document.createElement('footer');
    dock.className = 'v-player-dock v-surface';

    // Dock Left: Artwork + Title/Artist + Like style
    const dockLeft = document.createElement('div');
    dockLeft.className = 'v-dock-left';
    this.dockArt = document.createElement('img');
    this.dockArt.className = 'v-dock-art';
    this.dockArt.alt = '';
    this.dockArt.addEventListener('click', () => this.fullscreen.open());

    const dockMeta = document.createElement('div');
    dockMeta.className = 'v-dock-meta';
    this.dockTitle = document.createElement('div');
    this.dockTitle.className = 'v-dock-title';
    this.dockArtist = document.createElement('div');
    this.dockArtist.className = 'v-dock-artist';
    dockMeta.append(this.dockTitle, this.dockArtist);

    this.likeContainer = document.createElement('div');
    this.likeContainer.className = 'v-dock-like-wrap';
    dockLeft.append(this.dockArt, dockMeta, this.likeContainer);

    // Dock Center: Transport + Elastic Seekbar
    const dockCenter = document.createElement('div');
    dockCenter.className = 'v-dock-center';
    const transport = document.createElement('div');
    transport.className = 'v-dock-transport';

    this.shuffleBtn = document.createElement('button');
    this.shuffleBtn.type = 'button';
    this.shuffleBtn.className = 'v-icon-btn v-sm';
    this.shuffleBtn.innerHTML = ICONS.shuffle;
    this.shuffleBtn.addEventListener('click', () => this.callbacks.onToggleShuffle());

    this.prevBtn = document.createElement('button');
    this.prevBtn.type = 'button';
    this.prevBtn.className = 'v-icon-btn';
    this.prevBtn.innerHTML = ICONS.prev;
    this.prevBtn.addEventListener('click', () => this.callbacks.onPrev());

    this.playBtn = document.createElement('button');
    this.playBtn.type = 'button';
    this.playBtn.className = 'v-play-fab';
    this.playBtn.innerHTML = ICONS.play;
    this.playBtn.addEventListener('click', () => this.callbacks.onTogglePlay());

    this.nextBtn = document.createElement('button');
    this.nextBtn.type = 'button';
    this.nextBtn.className = 'v-icon-btn';
    this.nextBtn.innerHTML = ICONS.next;
    this.nextBtn.addEventListener('click', () => this.callbacks.onNext());

    this.repeatBtn = document.createElement('button');
    this.repeatBtn.type = 'button';
    this.repeatBtn.className = 'v-icon-btn v-sm';
    this.repeatBtn.innerHTML = ICONS.repeat;
    this.repeatBtn.addEventListener('click', () => this.callbacks.onToggleRepeat());

    transport.append(this.shuffleBtn, this.prevBtn, this.playBtn, this.nextBtn, this.repeatBtn);

    const seekRow = document.createElement('div');
    seekRow.className = 'v-dock-seek';
    this.timeCurEl = document.createElement('span');
    this.timeCurEl.className = 'v-time';
    this.timeCurEl.textContent = '0:00';

    this.seekInput = document.createElement('input');
    this.seekInput.type = 'range';
    this.seekInput.min = '0';
    this.seekInput.max = '1000';
    this.seekInput.value = '0';
    this.seekInput.className = 'v-seek-slider v-elastic-seek';
    this.seekInput.addEventListener('pointerdown', () => {
      this.isSeeking = true;
      this.seekInput.classList.add('is-dragging');
    });
    this.seekInput.addEventListener('input', () => {
      const pct = Number(this.seekInput.value) / 1000;
      this.seekInput.style.setProperty('--v-seek-pct', `${(pct * 100).toFixed(2)}%`);
      this.timeCurEl.textContent = formatTime(pct * this.lastDuration);
    });
    this.seekInput.addEventListener('change', () => {
      this.isSeeking = false;
      this.seekInput.classList.remove('is-dragging');
      if (this.lastDuration > 0) {
        this.callbacks.onSeekTo((Number(this.seekInput.value) / 1000) * this.lastDuration);
      }
    });

    this.timeDurEl = document.createElement('span');
    this.timeDurEl.className = 'v-time';
    this.timeDurEl.textContent = '0:00';
    seekRow.append(this.timeCurEl, this.seekInput, this.timeDurEl);
    dockCenter.append(transport, seekRow);

    // Dock Right: Volume + Right Pane Toggle + Fullscreen Stage
    const dockRight = document.createElement('div');
    dockRight.className = 'v-dock-right';

    this.volBtn = document.createElement('button');
    this.volBtn.type = 'button';
    this.volBtn.className = 'v-icon-btn v-sm';
    this.volBtn.innerHTML = ICONS.volume;
    this.volBtn.addEventListener('click', () => this.callbacks.onToggleMute());

    this.volInput = document.createElement('input');
    this.volInput.type = 'range';
    this.volInput.min = '0';
    this.volInput.max = '100';
    this.volInput.value = '100';
    this.volInput.className = 'v-vol-slider';
    this.volInput.addEventListener('input', () => {
      const val = Number(this.volInput.value);
      this.volInput.style.setProperty('--v-vol-pct', `${val}%`);
      this.callbacks.onSetVolume(val / 100);
    });

    this.rightToggleBtn = document.createElement('button');
    this.rightToggleBtn.type = 'button';
    this.rightToggleBtn.className = 'v-icon-btn';
    this.rightToggleBtn.innerHTML = ICONS.panelRight;
    this.rightToggleBtn.addEventListener('click', () =>
      this.callbacks.onUpdateSettings({ rightPaneOpen: !this.settings.rightPaneOpen }),
    );

    this.fsBtn = document.createElement('button');
    this.fsBtn.type = 'button';
    this.fsBtn.className = 'v-icon-btn';
    this.fsBtn.innerHTML = ICONS.fullscreen;
    this.fsBtn.addEventListener('click', () => this.fullscreen.open());

    dockRight.append(this.volBtn, this.volInput, this.rightToggleBtn, this.fsBtn);
    dock.append(dockLeft, dockCenter, dockRight);

    // 6. Full-Screen Ambient Stage Overlay + Toast
    this.fullscreen = new FullscreenStageOverlay(settings, palette, getVideo, {
      onClose: () => {},
      onTogglePlay: callbacks.onTogglePlay,
      onPrev: callbacks.onPrev,
      onNext: callbacks.onNext,
      onSeekTo: callbacks.onSeekTo,
      onScrubDelta: callbacks.onScrubDelta,
      onHoldPause: callbacks.onHoldPause,
      onSelectScene: (scene) => callbacks.onUpdateSettings({ visualScene: scene }),
    });

    this.toastEl = document.createElement('div');
    this.toastEl.className = 'v-toast';

    this.root.append(header, body, dock, this.fullscreen.element, this.toastEl);

    this.renderLikeControls('NONE');
    this.applySettings(settings);
    this.setActiveTab('home');
  }

  mount(): void {
    if (!document.body.contains(this.root)) {
      document.body.appendChild(this.root);
    }
    if (!document.body.contains(this.classicPill)) {
      document.body.appendChild(this.classicPill);
    }
  }

  setActiveTab(tab: VeloceCenterTab): void {
    this.center.setTab(tab);
    for (const [k, btn] of this.navButtons) {
      btn.classList.toggle('is-active', k === tab);
    }
  }

  applySettings(settings: VeloceSettings): void {
    this.settings = settings;
    const loc = settings.locale;

    // Toggle full Veloce Web Experience vs Classic YT Music
    document.documentElement.classList.toggle('veloce-active', settings.enabled);
    this.root.style.display = settings.enabled ? 'grid' : 'none';
    this.classicPill.style.display = settings.enabled ? 'none' : 'inline-flex';
    this.modeToggleVeloceBtn.classList.toggle('is-active', settings.enabled);
    this.modeToggleClassicBtn.classList.toggle('is-active', !settings.enabled);

    // Sidebar style (Docked vs Floating Capsule) + collapsed state
    this.sidebarEl.dataset.style = settings.sidebarStyle;
    this.sidebarEl.classList.toggle('is-collapsed', settings.sidebarCollapsed);
    this.root.classList.toggle('is-sidebar-collapsed', settings.sidebarCollapsed);
    this.root.classList.toggle('is-sidebar-floating', settings.sidebarStyle === 'FLOATING');
    this.collapseBtn.innerHTML = settings.sidebarCollapsed ? ICONS.chevronRight : ICONS.chevronLeft;
    this.collapseBtn.title = t(loc, settings.sidebarCollapsed ? 'expandSidebar' : 'collapseSidebar');

    // Right pane toggle
    this.rightStage.setVisible(settings.enabled && settings.rightPaneOpen);
    this.rightToggleBtn.classList.toggle('is-active', settings.rightPaneOpen);

    // Labels
    this.searchInput.placeholder = t(loc, 'searchPlaceholder');
    this.refreshBtn.title = t(loc, 'refreshFeed');
    this.modeToggleVeloceBtn.textContent = t(loc, 'toggleVeloce');
    this.modeToggleClassicBtn.textContent = t(loc, 'toggleClassic');
    this.shuffleBtn.title = t(loc, 'shuffle');
    this.prevBtn.title = t(loc, 'prevTrack');
    this.playBtn.title = t(loc, 'playPause');
    this.nextBtn.title = t(loc, 'nextTrack');
    this.repeatBtn.title = t(loc, 'repeat');
    this.rightToggleBtn.title = t(loc, 'rightPaneToggle');
    this.fsBtn.title = t(loc, 'fullscreenStage');

    const labelMap: Record<VeloceCenterTab, string> = {
      home: 'navHome',
      explore: 'navExplore',
      search: 'navSearch',
      library: 'navLibrary',
      globe: 'navGlobe',
      theme: 'navTheme',
      quality: 'navQuality',
      settings: 'navSettings',
    };
    for (const [tab, btn] of this.navButtons) {
      const label = t(loc, labelMap[tab]);
      const span = btn.querySelector('.v-nav-label');
      if (span) span.textContent = label;
      btn.title = label;
    }

    if (this.lastLikeStyle !== settings.likeStyle) {
      this.lastLikeStyle = settings.likeStyle;
      this.renderLikeControls(this.lastLikeStatus);
    }

    this.center.updateSettings(settings);
    this.rightStage.updateSettings(settings);
    this.fullscreen.updateSettings(settings);
  }

  applyPalette(palette: VelocePalette): void {
    applyPaletteToRoot(this.root, palette, this.settings.surfaceStyle);
    this.center.updatePalette(palette);
    this.rightStage.updatePalette(palette);
    this.fullscreen.updatePalette(palette);
  }

  updateTrack(track: TrackState): void {
    const loc = this.settings.locale;
    this.lastDuration = track.duration;
    this.dockTitle.textContent = track.title || t(loc, 'nothingPlaying');
    this.dockArtist.textContent = track.artist || t(loc, 'pickTrackHint');

    if (track.artworkUrl && this.dockArt.src !== track.artworkUrl) {
      this.dockArt.src = track.artworkUrl;
    }
    this.dockArt.style.opacity = track.artworkUrl ? '1' : '0.2';

    this.playBtn.innerHTML = track.isPlaying ? ICONS.pause : ICONS.play;
    this.shuffleBtn.classList.toggle('is-active', track.shuffle);
    this.repeatBtn.classList.toggle('is-active', track.repeat !== 'OFF');
    this.repeatBtn.dataset.mode = track.repeat;

    if (track.likeStatus !== this.lastLikeStatus) {
      this.lastLikeStatus = track.likeStatus;
      this.renderLikeControls(track.likeStatus);
    }

    if (!this.isSeeking) {
      const pct = track.duration > 0 ? track.currentTime / track.duration : 0;
      this.seekInput.value = String(Math.round(pct * 1000));
      this.seekInput.style.setProperty('--v-seek-pct', `${(pct * 100).toFixed(2)}%`);
      this.timeCurEl.textContent = formatTime(track.currentTime);
    }
    this.timeDurEl.textContent = formatTime(track.duration);

    const volPct = track.isMuted ? 0 : Math.round(track.volume * 100);
    if (document.activeElement !== this.volInput) {
      this.volInput.value = String(volPct);
      this.volInput.style.setProperty('--v-vol-pct', `${volPct}%`);
    }
    this.volBtn.innerHTML = track.isMuted || volPct === 0 ? ICONS.volumeMute : ICONS.volume;

    this.rightStage.updateTrack(track);
    this.fullscreen.updateTrack(track);
  }

  private renderLikeControls(status: TrackState['likeStatus']): void {
    const loc = this.settings.locale;
    this.likeContainer.innerHTML = '';

    if (this.settings.likeStyle === 'SPOTIFY_HEART') {
      const heartBtn = document.createElement('button');
      heartBtn.type = 'button';
      heartBtn.className = `v-icon-btn v-like-btn${status === 'LIKED' ? ' is-liked' : ''}`;
      heartBtn.title = t(loc, 'likeSong');
      heartBtn.innerHTML = status === 'LIKED' ? ICONS.heartFilled : ICONS.heart;
      heartBtn.addEventListener('click', () => this.callbacks.onToggleLike());
      this.likeContainer.appendChild(heartBtn);
      return;
    }

    const upBtn = document.createElement('button');
    upBtn.type = 'button';
    upBtn.className = `v-icon-btn v-sm v-like-btn${status === 'LIKED' ? ' is-liked' : ''}`;
    upBtn.title = t(loc, 'likeSong');
    upBtn.innerHTML = ICONS.thumbUp;
    upBtn.addEventListener('click', () => this.callbacks.onToggleLike());

    const downBtn = document.createElement('button');
    downBtn.type = 'button';
    downBtn.className = `v-icon-btn v-sm v-dislike-btn${status === 'DISLIKED' ? ' is-disliked' : ''}`;
    downBtn.title = t(loc, 'dislikeSong');
    downBtn.innerHTML = ICONS.thumbDown;
    downBtn.addEventListener('click', () => this.callbacks.onToggleDislike());

    this.likeContainer.append(upBtn, downBtn);
  }

  updateShelves(shelves: ShelfSection[]): void {
    this.center.setShelves(shelves);
  }

  updateQueue(items: QueueItem[]): void {
    this.rightStage.updateQueue(items);
  }

  setLyricsLoading(): void {
    this.rightStage.setLyricsLoading();
  }

  setLyrics(result: LyricsResult): void {
    this.rightStage.setLyrics(result);
    this.fullscreen.setLyrics(result);
  }

  setSkipLog(log: QualitySkipEntry[]): void {
    this.center.setSkipLog(log);
  }

  showToast(message: string): void {
    this.toastEl.textContent = message;
    this.toastEl.classList.add('is-visible');
    if (this.toastTimer !== null) window.clearTimeout(this.toastTimer);
    this.toastTimer = window.setTimeout(() => {
      this.toastEl.classList.remove('is-visible');
      this.toastTimer = null;
    }, 3400);
  }

  destroy(): void {
    this.center.destroy();
    this.rightStage.destroy();
    this.fullscreen.destroy();
    this.root.remove();
    this.classicPill.remove();
  }
}
