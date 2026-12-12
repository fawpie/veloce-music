import { t } from '../i18n';
import type { ListeningStatsSnapshot } from '../stats/statsStore';
import { applyPaletteToRoot, applyVisualSettingsToRoot } from '../theme/presets';
import type {
  LyricsResult,
  QualitySkipEntry,
  QueueItem,
  ShelfItem,
  ShelfSection,
  SleepTimerState,
  TrackState,
  VeloceCenterTab,
  VelocePalette,
  VeloceSettings,
} from '../types';
import type { GenreNode } from '../visuals/genreGlobe';
import { CenterWorkspace } from './centerViews';
import { FullscreenStageOverlay } from './fullscreenStage';
import { ICONS, VELOCE_LOGO_SVG } from './icons';
import { LyricShareModal } from './lyricShareModal';
import { OnboardingModal } from './onboardingModal';
import { RightStagePane } from './rightStage';

export interface ShellCallbacks {
  onToggleVeloceMode: (enabled: boolean) => void;
  onNavigateTab: (tab: VeloceCenterTab) => void;
  onSearchSubmit: (query: string) => void;
  onRefreshFeed: () => void;
  onClickShelfItem: (item: ShelfItem) => void;
  onSelectGenre: (genre: GenreNode) => void;
  onLaunchGenreBlend: (genres: GenreNode[]) => void;
  onUpdateSettings: (partial: Partial<VeloceSettings>) => void;
  onResetDefaults: () => void;
  onClearStats: () => void;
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
  onSetSleepTimer: (mode: SleepTimerState['mode'], minutes?: number) => void;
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
  readonly shareModal: LyricShareModal;
  readonly onboardingModal: OnboardingModal;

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
  private sleepBtn: HTMLButtonElement;
  private sleepBadge: HTMLElement;
  private sleepPopover: HTMLElement;
  private speedBtn: HTMLButtonElement;
  private speedPopover: HTMLElement;
  private volBtn: HTMLButtonElement;
  private volInput: HTMLInputElement;
  private rightToggleBtn: HTMLButtonElement;
  private fsBtn: HTMLButtonElement;

  private settings: VeloceSettings;
  private callbacks: ShellCallbacks;
  private isSeeking = false;
  private lastDuration = 0;
  private lastTrack: TrackState | null = null;
  private lastLyrics: LyricsResult = { source: 'none', synced: false, lines: [], plainText: '' };
  private lastLikeStatus: TrackState['likeStatus'] = 'NONE';
  private lastLikeStyle: VeloceSettings['likeStyle'];
  private sleepState: SleepTimerState = { mode: 'OFF', endTimestamp: 0 };
  private docClickHandler: (e: MouseEvent) => void;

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
    applyVisualSettingsToRoot(this.root, settings);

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
      { tab: 'stats', icon: ICONS.stats, labelKey: 'navStats' },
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

    // Modals
    this.shareModal = new LyricShareModal(settings.locale, palette, (msg) => this.showToast(msg));
    this.onboardingModal = new OnboardingModal(settings, {
      onUpdateSettings: callbacks.onUpdateSettings,
      onComplete: () => this.showToast(t(this.settings.locale, 'onbCompletedToast')),
    });

    const openShareCard = (activeIdx: number) => {
      if (!this.lastTrack || this.lastLyrics.lines.length === 0) {
        this.showToast(t(this.settings.locale, 'lyricsNotFound'));
        return;
      }
      this.shareModal.open(this.lastTrack, this.lastLyrics, activeIdx);
    };

    this.center = new CenterWorkspace(settings, palette, {
      onClickShelfItem: callbacks.onClickShelfItem,
      onRefreshFeed: callbacks.onRefreshFeed,
      onSelectGenre: callbacks.onSelectGenre,
      onLaunchGenreBlend: callbacks.onLaunchGenreBlend,
      onUpdateSettings: callbacks.onUpdateSettings,
      onResetDefaults: callbacks.onResetDefaults,
      onReplayOnboarding: () => this.onboardingModal.open(0),
      onClearStats: callbacks.onClearStats,
    });

    this.rightStage = new RightStagePane(settings, palette, getVideo, {
      onStageModeChange: callbacks.onStageModeChange,
      onSeekTo: callbacks.onSeekTo,
      onScrubDelta: callbacks.onScrubDelta,
      onHoldPause: callbacks.onHoldPause,
      onPlayQueueItem: callbacks.onPlayQueueItem,
      onOpenFullscreen: () => this.fullscreen.open(),
      onOpenLyricShare: openShareCard,
    });

    body.append(this.sidebarEl, this.center.element, this.rightStage.element);

    // 5. Bottom Player Dock
    const dock = document.createElement('footer');
    dock.className = 'v-player-dock v-surface';

    // Dock Left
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

    // Dock Center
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

    // Dock Right: Speed Pill + Sleep Timer + Volume + Right Pane Toggle + Fullscreen
    const dockRight = document.createElement('div');
    dockRight.className = 'v-dock-right';

    // Speed / Pitch quick pill + popover
    const speedWrap = document.createElement('div');
    speedWrap.className = 'v-popover-anchor';
    this.speedBtn = document.createElement('button');
    this.speedBtn.type = 'button';
    this.speedBtn.className = 'v-dock-pill-btn';
    this.speedBtn.textContent = `${settings.playbackRate.toFixed(2).replace(/\.00$/, '.0')}×`;
    this.speedBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      this.sleepPopover.classList.remove('is-open');
      this.speedPopover.classList.toggle('is-open');
    });
    this.speedPopover = document.createElement('div');
    this.speedPopover.className = 'v-dock-popover v-surface';
    this.speedPopover.addEventListener('click', (e) => e.stopPropagation());
    speedWrap.append(this.speedBtn, this.speedPopover);

    // Sleep timer button + popover
    const sleepWrap = document.createElement('div');
    sleepWrap.className = 'v-popover-anchor';
    this.sleepBtn = document.createElement('button');
    this.sleepBtn.type = 'button';
    this.sleepBtn.className = 'v-dock-pill-btn v-sleep-trigger';
    this.sleepBadge = document.createElement('span');
    this.sleepBadge.className = 'v-sleep-countdown';
    this.sleepBtn.innerHTML = ICONS.moon;
    this.sleepBtn.appendChild(this.sleepBadge);
    this.sleepBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      this.speedPopover.classList.remove('is-open');
      this.sleepPopover.classList.toggle('is-open');
    });
    this.sleepPopover = document.createElement('div');
    this.sleepPopover.className = 'v-dock-popover v-surface';
    this.sleepPopover.addEventListener('click', (e) => e.stopPropagation());
    sleepWrap.append(this.sleepBtn, this.sleepPopover);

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
    this.rightToggleBtn.className = 'v-icon-btn v-sm';
    this.rightToggleBtn.innerHTML = ICONS.panelRight;
    this.rightToggleBtn.addEventListener('click', () =>
      this.callbacks.onUpdateSettings({ rightPaneOpen: !this.settings.rightPaneOpen }),
    );

    this.fsBtn = document.createElement('button');
    this.fsBtn.type = 'button';
    this.fsBtn.className = 'v-icon-btn v-sm';
    this.fsBtn.innerHTML = ICONS.fullscreen;
    this.fsBtn.addEventListener('click', () => this.fullscreen.open());

    dockRight.append(
      speedWrap,
      sleepWrap,
      this.volBtn,
      this.volInput,
      this.rightToggleBtn,
      this.fsBtn,
    );
    dock.append(dockLeft, dockCenter, dockRight);

    // 6. Full-Screen Ambient Stage Overlay + Modals + Toast
    this.fullscreen = new FullscreenStageOverlay(settings, palette, getVideo, {
      onClose: () => {},
      onTogglePlay: callbacks.onTogglePlay,
      onPrev: callbacks.onPrev,
      onNext: callbacks.onNext,
      onSeekTo: callbacks.onSeekTo,
      onScrubDelta: callbacks.onScrubDelta,
      onHoldPause: callbacks.onHoldPause,
      onSelectScene: (scene) => callbacks.onUpdateSettings({ visualScene: scene }),
      onOpenLyricShare: openShareCard,
    });

    this.toastEl = document.createElement('div');
    this.toastEl.className = 'v-toast';

    this.root.append(
      header,
      body,
      dock,
      this.fullscreen.element,
      this.shareModal.element,
      this.onboardingModal.element,
      this.toastEl,
    );

    this.docClickHandler = () => {
      this.sleepPopover.classList.remove('is-open');
      this.speedPopover.classList.remove('is-open');
    };
    document.addEventListener('click', this.docClickHandler);

    this.renderLikeControls('NONE');
    this.renderSleepPopover();
    this.renderSpeedPopover();
    this.applySettings(settings);
    this.setActiveTab('home');
  }

  private renderSleepPopover(): void {
    const loc = this.settings.locale;
    this.sleepPopover.innerHTML = '';
    const title = document.createElement('div');
    title.className = 'v-pop-title';
    title.textContent = t(loc, 'sleepTimerTitle');
    this.sleepPopover.appendChild(title);

    const opts: Array<{ label: string; mode: SleepTimerState['mode']; mins?: number; active: boolean }> = [
      { label: t(loc, 'sleepOff'), mode: 'OFF', active: this.sleepState.mode === 'OFF' },
      { label: '15m', mode: 'MINUTES', mins: 15, active: false },
      { label: '30m', mode: 'MINUTES', mins: 30, active: false },
      { label: '45m', mode: 'MINUTES', mins: 45, active: false },
      { label: '60m', mode: 'MINUTES', mins: 60, active: false },
      {
        label: t(loc, 'sleepEndOfTrack'),
        mode: 'END_OF_TRACK',
        active: this.sleepState.mode === 'END_OF_TRACK',
      },
    ];

    const grid = document.createElement('div');
    grid.className = 'v-pop-grid';
    for (const o of opts) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `v-choice-chip${o.active ? ' is-active' : ''}`;
      btn.textContent = o.label;
      btn.addEventListener('click', () => {
        this.callbacks.onSetSleepTimer(o.mode, o.mins);
        this.sleepPopover.classList.remove('is-open');
      });
      grid.appendChild(btn);
    }
    this.sleepPopover.appendChild(grid);
  }

  private renderSpeedPopover(): void {
    const loc = this.settings.locale;
    const rate = this.settings.playbackRate;
    this.speedPopover.innerHTML = '';

    const title = document.createElement('div');
    title.className = 'v-pop-title';
    title.textContent = `${t(loc, 'playbackSpeedTitle')} · ${rate.toFixed(2)}×`;
    this.speedPopover.appendChild(title);

    const grid = document.createElement('div');
    grid.className = 'v-pop-grid';
    for (const preset of [0.75, 1.0, 1.25, 1.5]) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `v-choice-chip${Math.abs(rate - preset) < 0.01 ? ' is-active' : ''}`;
      btn.textContent = `${preset}×`;
      btn.addEventListener('click', () =>
        this.callbacks.onUpdateSettings({ playbackRate: preset }),
      );
      grid.appendChild(btn);
    }
    this.speedPopover.appendChild(grid);

    const slider = document.createElement('input');
    slider.type = 'range';
    slider.className = 'v-seek-slider v-pop-slider';
    slider.min = '0.5';
    slider.max = '2.0';
    slider.step = '0.05';
    slider.value = String(rate);
    const pct = ((rate - 0.5) / 1.5) * 100;
    slider.style.setProperty('--v-seek-pct', `${pct.toFixed(1)}%`);
    slider.addEventListener('input', () => {
      const next = Number(slider.value);
      this.callbacks.onUpdateSettings({ playbackRate: next });
    });
    this.speedPopover.appendChild(slider);

    const pitchRow = document.createElement('label');
    pitchRow.className = 'v-pop-check';
    const chk = document.createElement('input');
    chk.type = 'checkbox';
    chk.checked = this.settings.preservesPitch;
    chk.addEventListener('change', () =>
      this.callbacks.onUpdateSettings({ preservesPitch: chk.checked }),
    );
    const span = document.createElement('span');
    span.textContent = t(loc, 'preservesPitch');
    pitchRow.append(chk, span);
    this.speedPopover.appendChild(pitchRow);
  }

  updateSleepTimer(state: SleepTimerState): void {
    this.sleepState = state;
    const isActive = state.mode !== 'OFF';
    this.sleepBtn.classList.toggle('is-active', isActive);
    if (state.mode === 'OFF') {
      this.sleepBadge.textContent = '';
    } else if (state.mode === 'END_OF_TRACK') {
      this.sleepBadge.textContent = 'EoT';
    } else {
      const remSec = Math.max(0, Math.ceil((state.endTimestamp - Date.now()) / 1000));
      this.sleepBadge.textContent = formatTime(remSec);
    }
    this.renderSleepPopover();
  }

  mount(): void {
    if (!document.body.contains(this.root)) {
      document.body.appendChild(this.root);
    }
    if (!document.body.contains(this.classicPill)) {
      document.body.appendChild(this.classicPill);
    }
    if (this.settings.enabled && !this.settings.onboardingCompleted) {
      this.onboardingModal.open(0);
    }
  }

  focusSearch(): void {
    this.searchInput.focus();
    this.searchInput.select();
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

    applyVisualSettingsToRoot(this.root, settings);

    document.documentElement.classList.toggle('veloce-active', settings.enabled);
    this.root.style.display = settings.enabled ? 'grid' : 'none';
    this.classicPill.style.display = settings.enabled ? 'none' : 'inline-flex';
    this.modeToggleVeloceBtn.classList.toggle('is-active', settings.enabled);
    this.modeToggleClassicBtn.classList.toggle('is-active', !settings.enabled);

    this.sidebarEl.dataset.style = settings.sidebarStyle;
    this.sidebarEl.classList.toggle('is-collapsed', settings.sidebarCollapsed);
    this.root.classList.toggle('is-sidebar-collapsed', settings.sidebarCollapsed);
    this.root.classList.toggle('is-sidebar-floating', settings.sidebarStyle === 'FLOATING');
    this.collapseBtn.innerHTML = settings.sidebarCollapsed ? ICONS.chevronRight : ICONS.chevronLeft;
    this.collapseBtn.title = t(loc, settings.sidebarCollapsed ? 'expandSidebar' : 'collapseSidebar');

    this.rightStage.setVisible(settings.enabled && settings.rightPaneOpen);
    this.rightToggleBtn.classList.toggle('is-active', settings.rightPaneOpen);

    // Speed button display
    const rateLabel = `${Number(settings.playbackRate.toFixed(2))}×`;
    this.speedBtn.textContent = rateLabel;
    this.speedBtn.classList.toggle('is-active', Math.abs(settings.playbackRate - 1.0) > 0.01);
    this.speedBtn.title = t(loc, 'playbackSpeedTitle');
    this.sleepBtn.title = t(loc, 'sleepTimerTitle');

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
      stats: 'navStats',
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

    this.renderSpeedPopover();
    this.renderSleepPopover();
    this.shareModal.updateLocale(loc);
    this.onboardingModal.updateSettings(settings);
    this.center.updateSettings(settings);
    this.rightStage.updateSettings(settings);
    this.fullscreen.updateSettings(settings);
  }

  applyPalette(palette: VelocePalette): void {
    applyPaletteToRoot(this.root, palette, this.settings.surfaceStyle);
    this.center.updatePalette(palette);
    this.rightStage.updatePalette(palette);
    this.fullscreen.updatePalette(palette);
    this.shareModal.updatePalette(palette);
  }

  updateTrack(track: TrackState): void {
    this.lastTrack = track;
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

    // Live refresh sleep countdown badge
    if (this.sleepState.mode === 'MINUTES') {
      const remSec = Math.max(0, Math.ceil((this.sleepState.endTimestamp - Date.now()) / 1000));
      this.sleepBadge.textContent = formatTime(remSec);
    }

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

  updateStats(snapshot: ListeningStatsSnapshot): void {
    this.center.setStats(snapshot);
  }

  setLyricsLoading(): void {
    this.lastLyrics = { source: 'none', synced: false, lines: [], plainText: '' };
    this.rightStage.setLyricsLoading();
  }

  setLyrics(result: LyricsResult): void {
    this.lastLyrics = result;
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
    document.removeEventListener('click', this.docClickHandler);
    this.center.destroy();
    this.rightStage.destroy();
    this.fullscreen.destroy();
    this.shareModal.destroy();
    this.root.remove();
    this.classicPill.remove();
  }
}
