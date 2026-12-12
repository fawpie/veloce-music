import { SUPPORTED_LOCALES, t } from '../i18n';
import type { ListeningStatsSnapshot } from '../stats/statsStore';
import {
  VELOCE_CORNER_STYLES,
  VELOCE_GLASS_LIGHT_MODES,
  VELOCE_GLASS_LIGHT_SURFACES,
  VELOCE_OUTLINE_STYLES,
  VELOCE_PRESETS,
  VELOCE_SCENES,
  VELOCE_SURFACES,
  VELOCE_TRANSLUCENT_SURFACES,
} from '../theme/presets';
import type {
  QualitySkipEntry,
  ShelfItem,
  ShelfSection,
  VeloceCenterTab,
  VeloceLyricsFontStyle,
  VelocePalette,
  VeloceSettings,
  VeloceSettingsCategory,
  VeloceVibrancy,
} from '../types';
import { GenreGlobeRenderer, type GenreNode, type GlobeViewMode } from '../visuals/genreGlobe';
import { ICONS } from './icons';

export interface CenterViewCallbacks {
  onClickShelfItem: (item: ShelfItem) => void;
  onRefreshFeed: () => void;
  onSelectGenre: (genre: GenreNode) => void;
  onLaunchGenreBlend: (genres: GenreNode[]) => void;
  onUpdateSettings: (partial: Partial<VeloceSettings>) => void;
  onResetDefaults: () => void;
  onReplayOnboarding: () => void;
  onClearStats: () => void;
}

function formatDurationHuman(totalSec: number): string {
  const sec = Math.max(0, Math.round(totalSec));
  const hrs = Math.floor(sec / 3600);
  const mins = Math.floor((sec % 3600) / 60);
  if (hrs > 0) return `${hrs}h ${mins}m`;
  if (mins > 0) return `${mins}m ${sec % 60}s`;
  return `${sec}s`;
}

export class CenterWorkspace {
  readonly element: HTMLElement;
  private activeTab: VeloceCenterTab = 'home';
  private activeSettingsCategory: VeloceSettingsCategory = 'appearance';
  private settingsPreviewCollapsed = false;
  private settings: VeloceSettings;
  private palette: VelocePalette;
  private shelves: ShelfSection[] = [];
  private skipLog: QualitySkipEntry[] = [];
  private statsSnapshot: ListeningStatsSnapshot = {
    totalListenSec: 0,
    totalPlays: 0,
    tracks: {},
    artists: {},
    recent: [],
  };
  private callbacks: CenterViewCallbacks;
  private globeRenderer: GenreGlobeRenderer | null = null;
  private globeStatusEl: HTMLElement | null = null;
  private globeMode: GlobeViewMode = 'WORLD_MAP';
  private globeBlendActive = false;
  private globeSearchQuery = '';
  private blendedGenres: GenreNode[] = [];

  constructor(
    settings: VeloceSettings,
    palette: VelocePalette,
    callbacks: CenterViewCallbacks,
  ) {
    this.settings = settings;
    this.palette = palette;
    this.callbacks = callbacks;

    this.element = document.createElement('main');
    this.element.className = 'v-center-pane';
    this.render();
  }

  setTab(tab: VeloceCenterTab): void {
    const changed = this.activeTab !== tab;
    this.activeTab = tab;
    if (changed) {
      this.stopGlobe();
      this.render();
    }
  }

  getTab(): VeloceCenterTab {
    return this.activeTab;
  }

  setShelves(shelves: ShelfSection[]): void {
    this.shelves = shelves;
    if (
      this.activeTab === 'home' ||
      this.activeTab === 'explore' ||
      this.activeTab === 'search' ||
      this.activeTab === 'library'
    ) {
      this.renderFeed();
    }
  }

  setSkipLog(log: QualitySkipEntry[]): void {
    this.skipLog = log;
    if (this.activeTab === 'settings' && this.activeSettingsCategory === 'quality') {
      this.render();
    }
  }

  setStats(snapshot: ListeningStatsSnapshot): void {
    this.statsSnapshot = snapshot;
    if (this.activeTab === 'stats') {
      this.renderStats();
    }
  }

  updateSettings(settings: VeloceSettings): void {
    const localeChanged = settings.locale !== this.settings.locale;
    this.settings = settings;
    if (
      localeChanged ||
      this.activeTab === 'settings' ||
      this.activeTab === 'stats' ||
      (this.activeTab === 'globe' && localeChanged)
    ) {
      this.render();
    }
  }

  updatePalette(palette: VelocePalette): void {
    this.palette = palette;
    this.globeRenderer?.setPalette(palette);
  }

  private stopGlobe(): void {
    if (this.globeRenderer) {
      this.globeRenderer.stop();
      this.globeRenderer = null;
    }
    this.globeStatusEl = null;
  }

  render(): void {
    this.stopGlobe();
    switch (this.activeTab) {
      case 'home':
      case 'explore':
      case 'search':
      case 'library':
        this.renderFeed();
        break;
      case 'globe':
        this.renderGlobe();
        break;
      case 'stats':
        this.renderStats();
        break;
      case 'settings':
        this.renderSettingsStudio();
        break;
    }
  }

  private renderFeed(): void {
    const loc = this.settings.locale;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-feed-wrap';

    if (this.shelves.length === 0) {
      const empty = document.createElement('div');
      empty.className = 'v-empty-card v-surface';
      empty.innerHTML = `
        <div class="v-empty-title">${t(loc, 'loadingFeed')}</div>
        <div class="v-empty-sub">${t(loc, 'emptyFeed')}</div>
      `;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'v-primary-btn';
      btn.innerHTML = `${ICONS.refresh}<span>${t(loc, 'refreshFeed')}</span>`;
      btn.addEventListener('click', () => this.callbacks.onRefreshFeed());
      empty.appendChild(btn);
      wrap.appendChild(empty);
      this.element.appendChild(wrap);
      return;
    }

    for (const sec of this.shelves) {
      const sectionEl = document.createElement('section');
      sectionEl.className = 'v-shelf-section';

      const head = document.createElement('div');
      head.className = 'v-shelf-header';
      if (sec.subtitle) {
        const sub = document.createElement('div');
        sub.className = 'v-shelf-strapline';
        sub.textContent = sec.subtitle;
        head.appendChild(sub);
      }
      const h2 = document.createElement('h2');
      h2.className = 'v-shelf-title';
      h2.textContent = sec.title;
      head.appendChild(h2);
      sectionEl.appendChild(head);

      if (sec.layout === 'list') {
        const list = document.createElement('div');
        list.className = 'v-track-list';
        for (const item of sec.items) {
          const row = document.createElement('button');
          row.type = 'button';
          row.className = 'v-track-row v-surface-subtle';
          row.addEventListener('click', () => this.callbacks.onClickShelfItem(item));

          const thumb = document.createElement('div');
          thumb.className = 'v-track-thumb';
          if (item.artworkUrl) {
            const img = document.createElement('img');
            img.src = item.artworkUrl;
            img.loading = 'lazy';
            img.alt = '';
            thumb.appendChild(img);
          }
          const playBadge = document.createElement('span');
          playBadge.className = 'v-thumb-play';
          playBadge.innerHTML = ICONS.play;
          thumb.appendChild(playBadge);

          const meta = document.createElement('div');
          meta.className = 'v-track-meta';
          const title = document.createElement('div');
          title.className = 'v-track-title';
          title.textContent = item.title;
          const subtitle = document.createElement('div');
          subtitle.className = 'v-track-subtitle';
          subtitle.textContent = item.subtitle;
          meta.append(title, subtitle);

          row.append(thumb, meta);
          list.appendChild(row);
        }
        sectionEl.appendChild(list);
      } else {
        const grid = document.createElement('div');
        grid.className = sec.layout === 'grid' ? 'v-card-grid' : 'v-card-row';
        for (const item of sec.items) {
          const card = document.createElement('button');
          card.type = 'button';
          card.className = `v-media-card v-surface-subtle is-${item.aspect}`;
          card.addEventListener('click', () => this.callbacks.onClickShelfItem(item));

          const artBox = document.createElement('div');
          artBox.className = `v-card-art is-${item.aspect}`;
          if (item.artworkUrl) {
            const img = document.createElement('img');
            img.src = item.artworkUrl;
            img.loading = 'lazy';
            img.alt = '';
            artBox.appendChild(img);
          }
          const fab = document.createElement('span');
          fab.className = 'v-card-play-fab';
          fab.innerHTML = ICONS.play;
          artBox.appendChild(fab);

          const title = document.createElement('div');
          title.className = 'v-card-title';
          title.textContent = item.title;
          const subtitle = document.createElement('div');
          subtitle.className = 'v-card-sub';
          subtitle.textContent = item.subtitle;

          card.append(artBox, title, subtitle);
          grid.appendChild(card);
        }
        sectionEl.appendChild(grid);
      }

      wrap.appendChild(sectionEl);
    }

    this.element.appendChild(wrap);
  }

  private renderGlobe(): void {
    const loc = this.settings.locale;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-panel-page v-globe-page';

    const header = document.createElement('div');
    header.className = 'v-page-header';
    const left = document.createElement('div');
    left.innerHTML = `
      <h1 class="v-page-title">${t(loc, 'globeTitle')}</h1>
      <p class="v-page-sub">${t(loc, 'globeSubtitle')}</p>
    `;

    const actions = document.createElement('div');
    actions.className = 'v-globe-actions';

    // World Map / Galaxy mode switch
    const modeSwitch = document.createElement('div');
    modeSwitch.className = 'v-mode-switch';
    const worldBtn = document.createElement('button');
    worldBtn.type = 'button';
    worldBtn.className = `v-switch-pill${this.globeMode === 'WORLD_MAP' ? ' is-active' : ''}`;
    worldBtn.textContent = t(loc, 'globeWorldMap');

    const galaxyBtn = document.createElement('button');
    galaxyBtn.type = 'button';
    galaxyBtn.className = `v-switch-pill${this.globeMode === 'GALAXY' ? ' is-active' : ''}`;
    galaxyBtn.textContent = t(loc, 'globeGalaxy');

    worldBtn.addEventListener('click', () => {
      this.globeMode = 'WORLD_MAP';
      worldBtn.classList.add('is-active');
      galaxyBtn.classList.remove('is-active');
      this.globeRenderer?.setMode('WORLD_MAP');
    });
    galaxyBtn.addEventListener('click', () => {
      this.globeMode = 'GALAXY';
      galaxyBtn.classList.add('is-active');
      worldBtn.classList.remove('is-active');
      this.globeRenderer?.setMode('GALAXY');
    });
    modeSwitch.append(worldBtn, galaxyBtn);

    const randomBtn = document.createElement('button');
    randomBtn.type = 'button';
    randomBtn.className = 'v-primary-btn';
    randomBtn.innerHTML = `${ICONS.dice}<span>${t(loc, 'globeRandom')}</span>`;
    randomBtn.addEventListener('click', () => {
      const picked = this.globeRenderer?.pickRandomGenre();
      if (picked && this.globeStatusEl) {
        this.globeStatusEl.textContent = `${t(loc, 'globeSelected')} ${picked.name} (${picked.region})`;
      }
    });

    actions.append(modeSwitch, randomBtn);
    header.append(left, actions);

    // Search + Blend toolbar
    const toolbar = document.createElement('div');
    toolbar.className = 'v-globe-toolbar';

    const searchInput = document.createElement('input');
    searchInput.type = 'search';
    searchInput.className = 'v-input v-globe-search';
    searchInput.placeholder = t(loc, 'globeSearchPlaceholder');
    searchInput.value = this.globeSearchQuery;
    searchInput.addEventListener('input', () => {
      this.globeSearchQuery = searchInput.value;
      this.globeRenderer?.setSearchFilter(this.globeSearchQuery);
    });

    const blendBtn = document.createElement('button');
    blendBtn.type = 'button';
    blendBtn.className = `v-choice-chip${this.globeBlendActive ? ' is-active' : ''}`;
    blendBtn.innerHTML = `${ICONS.blend} <span>${t(loc, 'globeBlendMode')}</span>`;

    const status = document.createElement('div');
    status.className = 'v-globe-status';
    this.globeStatusEl = status;

    toolbar.append(searchInput, blendBtn, status);

    // Active Genre Blend bar
    const blendBar = document.createElement('div');
    blendBar.className = 'v-globe-blend-bar v-surface';
    const renderBlendBar = () => {
      blendBar.style.display = this.globeBlendActive ? 'flex' : 'none';
      blendBar.innerHTML = '';
      if (!this.globeBlendActive) return;

      const label = document.createElement('span');
      label.className = 'v-blend-label';
      label.textContent = `${t(loc, 'globeBlendPick')} (${this.blendedGenres.length}/3):`;
      blendBar.appendChild(label);

      const chips = document.createElement('div');
      chips.className = 'v-blend-chips';
      for (const g of this.blendedGenres) {
        const chip = document.createElement('button');
        chip.type = 'button';
        chip.className = 'v-blend-chip';
        chip.style.borderColor = g.color;
        chip.innerHTML = `<span class="v-blend-dot" style="background:${g.color}"></span>${this.escapeHtml(g.name)} ×`;
        chip.addEventListener('click', () => this.globeRenderer?.removeBlendGenre(g.name));
        chips.appendChild(chip);
      }
      blendBar.appendChild(chips);

      const launchBtn = document.createElement('button');
      launchBtn.type = 'button';
      launchBtn.className = 'v-primary-btn v-sm-pill';
      launchBtn.disabled = this.blendedGenres.length < 2;
      launchBtn.textContent = t(loc, 'globeBlendLaunch');
      launchBtn.addEventListener('click', () => {
        if (this.blendedGenres.length >= 2) {
          this.callbacks.onLaunchGenreBlend([...this.blendedGenres]);
        }
      });
      blendBar.appendChild(launchBtn);
    };

    blendBtn.addEventListener('click', () => {
      this.globeBlendActive = !this.globeBlendActive;
      blendBtn.classList.toggle('is-active', this.globeBlendActive);
      this.globeRenderer?.setBlendMode(this.globeBlendActive);
      if (!this.globeBlendActive) this.blendedGenres = [];
      renderBlendBar();
    });

    const stage = document.createElement('div');
    stage.className = 'v-globe-stage v-surface';
    const canvas = document.createElement('canvas');
    canvas.className = 'v-globe-canvas';
    stage.appendChild(canvas);

    wrap.append(header, toolbar, blendBar, stage);
    this.element.appendChild(wrap);

    this.globeRenderer = new GenreGlobeRenderer(
      canvas,
      this.palette,
      (genre) => {
        if (this.globeStatusEl) {
          this.globeStatusEl.textContent = `${t(loc, 'globeSelected')} ${genre.name} (${genre.region})`;
        }
        this.callbacks.onSelectGenre(genre);
      },
      (blended) => {
        this.blendedGenres = blended;
        renderBlendBar();
      },
    );
    this.globeRenderer.setMode(this.globeMode);
    this.globeRenderer.setBlendMode(this.globeBlendActive);
    if (this.globeSearchQuery) this.globeRenderer.setSearchFilter(this.globeSearchQuery);
    renderBlendBar();
    this.globeRenderer.start();
  }

  private renderStats(): void {
    const loc = this.settings.locale;
    const snap = this.statsSnapshot;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-panel-page';

    const header = document.createElement('div');
    header.className = 'v-page-header';
    header.innerHTML = `
      <div>
        <h1 class="v-page-title">${t(loc, 'statsTitle')}</h1>
        <p class="v-page-sub">${t(loc, 'statsSubtitle')}</p>
      </div>
    `;

    const clearBtn = document.createElement('button');
    clearBtn.type = 'button';
    clearBtn.className = 'v-pill-btn';
    clearBtn.innerHTML = `${ICONS.trash}<span>${t(loc, 'statsClear')}</span>`;
    clearBtn.addEventListener('click', () => this.callbacks.onClearStats());
    header.appendChild(clearBtn);
    wrap.appendChild(header);

    const uniqueTracks = Object.keys(snap.tracks).length;
    const uniqueArtists = Object.keys(snap.artists).length;

    const kpiGrid = document.createElement('div');
    kpiGrid.className = 'v-kpi-grid';
    const kpis: Array<[string, string]> = [
      [formatDurationHuman(snap.totalListenSec), t(loc, 'statsTotalTime')],
      [String(snap.totalPlays), t(loc, 'statsTotalPlays')],
      [String(uniqueTracks), t(loc, 'statsUniqueTracks')],
      [String(uniqueArtists), t(loc, 'statsUniqueArtists')],
    ];
    for (const [val, label] of kpis) {
      const box = document.createElement('div');
      box.className = 'v-kpi-card v-surface';
      box.innerHTML = `<div class="v-kpi-value">${this.escapeHtml(val)}</div><div class="v-kpi-label">${this.escapeHtml(label)}</div>`;
      kpiGrid.appendChild(box);
    }
    wrap.appendChild(kpiGrid);

    const topTracks = Object.values(snap.tracks)
      .sort((a, b) => b.listenSec - a.listenSec || b.playCount - a.playCount)
      .slice(0, 10);
    const topArtists = Object.values(snap.artists)
      .sort((a, b) => b.listenSec - a.listenSec || b.playCount - a.playCount)
      .slice(0, 8);

    const cols = document.createElement('div');
    cols.className = 'v-stats-columns';

    // Top Tracks card
    const tracksCard = this.createCard(t(loc, 'statsTopTracks'));
    if (topTracks.length === 0) {
      tracksCard.innerHTML += `<div class="v-field-hint">${t(loc, 'statsEmpty')}</div>`;
    } else {
      const maxSec = Math.max(1, topTracks[0].listenSec);
      const list = document.createElement('div');
      list.className = 'v-rank-list';
      topTracks.forEach((tr, idx) => {
        const pct = Math.max(8, Math.round((tr.listenSec / maxSec) * 100));
        const row = document.createElement('div');
        row.className = 'v-rank-row';
        row.innerHTML = `
          <span class="v-rank-num">${idx + 1}</span>
          ${tr.artworkUrl ? `<img class="v-rank-thumb" src="${this.escapeHtml(tr.artworkUrl)}" alt="" />` : `<div class="v-rank-thumb"></div>`}
          <div class="v-rank-info">
            <div class="v-rank-title">${this.escapeHtml(tr.title)}</div>
            <div class="v-rank-sub">${this.escapeHtml(tr.artist)}</div>
            <div class="v-rank-bar"><span style="width:${pct}%"></span></div>
          </div>
          <div class="v-rank-metric">
            <strong>${tr.playCount}×</strong>
            <span>${formatDurationHuman(tr.listenSec)}</span>
          </div>
        `;
        list.appendChild(row);
      });
      tracksCard.appendChild(list);
    }

    // Top Artists card
    const artistsCard = this.createCard(t(loc, 'statsTopArtists'));
    if (topArtists.length === 0) {
      artistsCard.innerHTML += `<div class="v-field-hint">${t(loc, 'statsEmpty')}</div>`;
    } else {
      const maxSec = Math.max(1, topArtists[0].listenSec);
      const list = document.createElement('div');
      list.className = 'v-rank-list';
      topArtists.forEach((ar, idx) => {
        const pct = Math.max(10, Math.round((ar.listenSec / maxSec) * 100));
        const row = document.createElement('div');
        row.className = 'v-rank-row';
        row.innerHTML = `
          <span class="v-rank-num">${idx + 1}</span>
          <div class="v-rank-info">
            <div class="v-rank-title">${this.escapeHtml(ar.name)}</div>
            <div class="v-rank-bar"><span style="width:${pct}%"></span></div>
          </div>
          <div class="v-rank-metric">
            <strong>${ar.playCount}×</strong>
            <span>${formatDurationHuman(ar.listenSec)}</span>
          </div>
        `;
        list.appendChild(row);
      });
      artistsCard.appendChild(list);
    }

    cols.append(tracksCard, artistsCard);
    wrap.appendChild(cols);

    // Recent Plays
    if (snap.recent.length > 0) {
      const recentCard = this.createCard(t(loc, 'statsRecent'));
      const list = document.createElement('div');
      list.className = 'v-recent-list';
      for (const item of snap.recent.slice(0, 12)) {
        const row = document.createElement('div');
        row.className = 'v-skip-row';
        row.innerHTML = `
          <div>
            <div class="v-skip-title">${this.escapeHtml(item.title)}</div>
            <div class="v-skip-artist">${this.escapeHtml(item.artist)}</div>
          </div>
          <span class="v-field-hint">${new Date(item.playedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
        `;
        list.appendChild(row);
      }
      recentCard.appendChild(list);
      wrap.appendChild(recentCard);
    }

    this.element.appendChild(wrap);
  }

  private renderSettingsStudio(): void {
    const loc = this.settings.locale;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-panel-page v-settings-studio';

    const header = document.createElement('div');
    header.className = 'v-page-header';
    header.innerHTML = `
      <div>
        <h1 class="v-page-title">${t(loc, 'settingsStudioTitle')}</h1>
        <p class="v-page-sub">${t(loc, 'settingsStudioSubtitle')}</p>
      </div>
    `;
    wrap.appendChild(header);

    // Collapsible Live Preview Card at Top
    wrap.appendChild(this.buildLivePreviewCard());

    // 6-Category Navigation Strip
    const catBar = document.createElement('div');
    catBar.className = 'v-cat-strip';
    const categories: { id: VeloceSettingsCategory; icon: string; key: string }[] = [
      { id: 'appearance', icon: ICONS.theme, key: 'catAppearance' },
      { id: 'lyrics', icon: ICONS.sparkles, key: 'catLyricsStage' },
      { id: 'playback', icon: ICONS.gauge, key: 'catPlaybackSaver' },
      { id: 'quality', icon: ICONS.shield, key: 'catQualityGuard' },
      { id: 'shortcuts', icon: ICONS.keyboard, key: 'catShortcuts' },
      { id: 'language', icon: ICONS.settings, key: 'catLanguageAbout' },
    ];
    for (const cat of categories) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `v-cat-btn${this.activeSettingsCategory === cat.id ? ' is-active' : ''}`;
      btn.innerHTML = `<span class="v-cat-icon">${cat.icon}</span><span>${t(loc, cat.key)}</span>`;
      btn.addEventListener('click', () => {
        this.activeSettingsCategory = cat.id;
        this.renderSettingsStudio();
      });
      catBar.appendChild(btn);
    }
    wrap.appendChild(catBar);

    const body = document.createElement('div');
    body.className = 'v-settings-cat-body';
    switch (this.activeSettingsCategory) {
      case 'appearance':
        this.buildAppearanceSettings(body);
        break;
      case 'lyrics':
        this.buildLyricsStageSettings(body);
        break;
      case 'playback':
        this.buildPlaybackSaverSettings(body);
        break;
      case 'quality':
        this.buildQualityGuardSettings(body);
        break;
      case 'shortcuts':
        this.buildShortcutsSettings(body);
        break;
      case 'language':
        this.buildLanguageAboutSettings(body);
        break;
    }
    wrap.appendChild(body);
    this.element.appendChild(wrap);
  }

  private buildLivePreviewCard(): HTMLElement {
    const loc = this.settings.locale;
    const s = this.settings;
    const card = document.createElement('section');
    card.className = `v-live-preview-shell v-surface${this.settingsPreviewCollapsed ? ' is-collapsed' : ''}`;

    const top = document.createElement('div');
    top.className = 'v-live-preview-head';
    const lbl = document.createElement('div');
    lbl.className = 'v-live-preview-label';
    lbl.innerHTML = `${ICONS.sparkles}<span>${t(loc, 'livePreview')} · ${t(loc, `surface_${s.surfaceStyle}`)} · ${t(loc, `scene_${s.visualScene}`)}</span>`;

    const toggleBtn = document.createElement('button');
    toggleBtn.type = 'button';
    toggleBtn.className = 'v-icon-btn v-sm';
    toggleBtn.innerHTML = this.settingsPreviewCollapsed ? ICONS.chevronDown : ICONS.chevronUp;
    toggleBtn.title = t(loc, this.settingsPreviewCollapsed ? 'expandPreview' : 'collapsePreview');
    toggleBtn.addEventListener('click', () => {
      this.settingsPreviewCollapsed = !this.settingsPreviewCollapsed;
      this.renderSettingsStudio();
    });
    top.append(lbl, toggleBtn);
    card.appendChild(top);

    if (!this.settingsPreviewCollapsed) {
      const likeIcon = s.likeStyle === 'SPOTIFY_HEART' ? ICONS.heartFilled : ICONS.thumbUp;
      const body = document.createElement('div');
      body.className = 'v-live-preview-grid';
      body.innerHTML = `
        <div class="v-lp-player">
          <div class="v-prev-card-body">
            <div class="v-prev-art">
              <div class="v-prev-art-glow"></div>
              <span>${ICONS.music}</span>
            </div>
            <div class="v-prev-meta">
              <div class="v-prev-title">Neon Horizon (Studio Mix)</div>
              <div class="v-prev-artist">Veloce Audio · ${s.playbackRate.toFixed(2)}×</div>
            </div>
            <span class="v-prev-like">${likeIcon}</span>
          </div>
          <div class="v-prev-seek"><div class="v-prev-seek-fill"></div></div>
        </div>
        <div class="v-lp-lyrics">
          <div class="v-prev-lyric-past">Drifting over city lights tonight</div>
          <div class="v-prev-lyric-active">Soundwaves turning glass into glow</div>
          <div class="v-prev-lyric-next">Echoes rising slow in stereo</div>
        </div>
      `;
      card.appendChild(body);
    }

    return card;
  }

  private buildAppearanceSettings(container: HTMLElement): void {
    const loc = this.settings.locale;
    const s = this.settings;

    // 1. Color Engine + Custom Picker + Vibrancy
    const colorCard = this.createCard(t(loc, 'colorSource'));
    const srcRow = document.createElement('div');
    srcRow.className = 'v-chip-grid';
    srcRow.append(
      this.createChoiceChip(t(loc, 'colorSourceAuto'), s.colorSource === 'ALBUM_ART_AUTO', () =>
        this.callbacks.onUpdateSettings({ colorSource: 'ALBUM_ART_AUTO' }),
      ),
      this.createChoiceChip(t(loc, 'colorSourcePreset'), s.colorSource === 'PRESET', () =>
        this.callbacks.onUpdateSettings({ colorSource: 'PRESET' }),
      ),
      this.createChoiceChip(t(loc, 'colorSourceCustom'), s.colorSource === 'CUSTOM', () =>
        this.callbacks.onUpdateSettings({ colorSource: 'CUSTOM' }),
      ),
    );
    colorCard.appendChild(srcRow);

    if (s.colorSource === 'CUSTOM') {
      const pickRow = document.createElement('div');
      pickRow.className = 'v-color-picker-row';
      const lbl = document.createElement('span');
      lbl.className = 'v-field-label';
      lbl.textContent = t(loc, 'customAccentLabel');
      const input = document.createElement('input');
      input.type = 'color';
      input.className = 'v-color-input';
      input.value = s.customAccentHex;
      input.addEventListener('input', () =>
        this.callbacks.onUpdateSettings({ colorSource: 'CUSTOM', customAccentHex: input.value }),
      );
      const hexBadge = document.createElement('span');
      hexBadge.className = 'v-stat-pill';
      hexBadge.textContent = s.customAccentHex.toUpperCase();
      pickRow.append(lbl, input, hexBadge);
      colorCard.appendChild(pickRow);
    }

    const vibLabel = document.createElement('div');
    vibLabel.className = 'v-field-label';
    vibLabel.textContent = t(loc, 'vibrancy');
    const vibRow = document.createElement('div');
    vibRow.className = 'v-chip-grid';
    const vibs: { id: VeloceVibrancy; key: string }[] = [
      { id: 'PASTEL', key: 'vibrancyPastel' },
      { id: 'BALANCED', key: 'vibrancyBalanced' },
      { id: 'VIVID', key: 'vibrancyVivid' },
    ];
    for (const v of vibs) {
      vibRow.appendChild(
        this.createChoiceChip(t(loc, v.key), s.vibrancy === v.id, () =>
          this.callbacks.onUpdateSettings({ vibrancy: v.id }),
        ),
      );
    }
    colorCard.append(vibLabel, vibRow);
    container.appendChild(colorCard);

    // 2. 10 Veloce Color Presets
    const presetCard = this.createCard(t(loc, 'colorPresets'));
    const presetGrid = document.createElement('div');
    presetGrid.className = 'v-preset-grid';
    for (const preset of VELOCE_PRESETS) {
      const btn = document.createElement('button');
      btn.type = 'button';
      const isSelected = s.presetId === preset.id && s.colorSource === 'PRESET';
      btn.className = `v-preset-tile${isSelected ? ' is-active' : ''}`;
      btn.innerHTML = `
        <span class="v-preset-swatch" style="background: linear-gradient(135deg, ${preset.accent}, ${preset.secondary});"></span>
        <span class="v-preset-name">${t(loc, `preset_${preset.id}`)}</span>
      `;
      btn.addEventListener('click', () =>
        this.callbacks.onUpdateSettings({ colorSource: 'PRESET', presetId: preset.id }),
      );
      presetGrid.appendChild(btn);
    }
    presetCard.appendChild(presetGrid);
    container.appendChild(presetCard);

    // 3. All 10 Surface Materials + Glass Light Mode + Glass Opacity
    const surfCard = this.createCard(t(loc, 'surfaceStyle'));
    const surfGrid = document.createElement('div');
    surfGrid.className = 'v-chip-grid';
    for (const surf of VELOCE_SURFACES) {
      surfGrid.appendChild(
        this.createChoiceChip(t(loc, `surface_${surf}`), s.surfaceStyle === surf, () =>
          this.callbacks.onUpdateSettings({ surfaceStyle: surf }),
        ),
      );
    }
    surfCard.appendChild(surfGrid);

    if (VELOCE_GLASS_LIGHT_SURFACES.has(s.surfaceStyle)) {
      const glLbl = document.createElement('div');
      glLbl.className = 'v-field-label';
      glLbl.textContent = t(loc, 'glassLightMode');
      const glGrid = document.createElement('div');
      glGrid.className = 'v-chip-grid';
      for (const lm of VELOCE_GLASS_LIGHT_MODES) {
        glGrid.appendChild(
          this.createChoiceChip(t(loc, `glassLight_${lm}`), s.glassLightMode === lm, () =>
            this.callbacks.onUpdateSettings({ glassLightMode: lm }),
          ),
        );
      }
      surfCard.append(glLbl, glGrid);
    }

    if (VELOCE_TRANSLUCENT_SURFACES.has(s.surfaceStyle)) {
      surfCard.appendChild(
        this.createRangeRow(
          t(loc, 'glassOpacity'),
          `${Math.round(s.glassOpacity * 100)}%`,
          0.2,
          0.85,
          0.02,
          s.glassOpacity,
          (val) => this.callbacks.onUpdateSettings({ glassOpacity: val }),
        ),
      );
    }
    container.appendChild(surfCard);

    // 4. Geometry, Outline, Layout & Controls
    const geomCard = this.createCard(t(loc, 'layoutAndShape'));

    const cornerLbl = document.createElement('div');
    cornerLbl.className = 'v-field-label';
    cornerLbl.textContent = t(loc, 'cornerStyle');
    const cornerRow = document.createElement('div');
    cornerRow.className = 'v-chip-grid';
    for (const c of VELOCE_CORNER_STYLES) {
      cornerRow.appendChild(
        this.createChoiceChip(t(loc, `corner_${c}`), s.cornerStyle === c, () =>
          this.callbacks.onUpdateSettings({ cornerStyle: c }),
        ),
      );
    }
    geomCard.append(cornerLbl, cornerRow);

    geomCard.appendChild(
      this.createToggleRow(
        t(loc, 'outlineEnabled'),
        t(loc, 'outlineEnabledDesc'),
        s.outlineEnabled,
        (checked) => this.callbacks.onUpdateSettings({ outlineEnabled: checked }),
      ),
    );

    if (s.outlineEnabled) {
      const outRow = document.createElement('div');
      outRow.className = 'v-chip-grid';
      for (const os of VELOCE_OUTLINE_STYLES) {
        outRow.appendChild(
          this.createChoiceChip(t(loc, `outline_${os}`), s.outlineStyle === os, () =>
            this.callbacks.onUpdateSettings({ outlineStyle: os }),
          ),
        );
      }
      geomCard.appendChild(outRow);
    }

    const sbLbl = document.createElement('div');
    sbLbl.className = 'v-field-label';
    sbLbl.textContent = t(loc, 'sidebarStyleLabel');
    const sbRow = document.createElement('div');
    sbRow.className = 'v-chip-grid';
    sbRow.append(
      this.createChoiceChip(t(loc, 'sidebarDocked'), s.sidebarStyle === 'DOCKED', () =>
        this.callbacks.onUpdateSettings({ sidebarStyle: 'DOCKED' }),
      ),
      this.createChoiceChip(t(loc, 'sidebarFloating'), s.sidebarStyle === 'FLOATING', () =>
        this.callbacks.onUpdateSettings({ sidebarStyle: 'FLOATING' }),
      ),
    );
    geomCard.append(sbLbl, sbRow);

    const likeLbl = document.createElement('div');
    likeLbl.className = 'v-field-label';
    likeLbl.textContent = t(loc, 'likeStyleLabel');
    const likeRow = document.createElement('div');
    likeRow.className = 'v-chip-grid';
    likeRow.append(
      this.createChoiceChip(t(loc, 'likeSpotify'), s.likeStyle === 'SPOTIFY_HEART', () =>
        this.callbacks.onUpdateSettings({ likeStyle: 'SPOTIFY_HEART' }),
      ),
      this.createChoiceChip(t(loc, 'likeYtMusic'), s.likeStyle === 'YTMUSIC_THUMBS', () =>
        this.callbacks.onUpdateSettings({ likeStyle: 'YTMUSIC_THUMBS' }),
      ),
    );
    geomCard.append(likeLbl, likeRow);

    const seekLbl = document.createElement('div');
    seekLbl.className = 'v-field-label';
    seekLbl.textContent = t(loc, 'seekBarStyle');
    const seekRow = document.createElement('div');
    seekRow.className = 'v-chip-grid';
    seekRow.append(
      this.createChoiceChip(t(loc, 'seekBarWithThumb'), s.seekBarStyle === 'WITH_THUMB', () =>
        this.callbacks.onUpdateSettings({ seekBarStyle: 'WITH_THUMB' }),
      ),
      this.createChoiceChip(t(loc, 'seekBarThumbless'), s.seekBarStyle === 'THUMBLESS', () =>
        this.callbacks.onUpdateSettings({ seekBarStyle: 'THUMBLESS' }),
      ),
    );
    geomCard.append(seekLbl, seekRow);

    geomCard.appendChild(
      this.createToggleRow(
        t(loc, 'seekBarShimmer'),
        t(loc, 'seekBarShimmerDesc'),
        s.seekBarShimmer,
        (checked) => this.callbacks.onUpdateSettings({ seekBarShimmer: checked }),
      ),
    );

    container.appendChild(geomCard);
  }

  private buildLyricsStageSettings(container: HTMLElement): void {
    const loc = this.settings.locale;
    const s = this.settings;

    const sceneCard = this.createCard(t(loc, 'visualScene'));
    const sceneGrid = document.createElement('div');
    sceneGrid.className = 'v-chip-grid';
    for (const scene of VELOCE_SCENES) {
      sceneGrid.appendChild(
        this.createChoiceChip(t(loc, `scene_${scene}`), s.visualScene === scene, () =>
          this.callbacks.onUpdateSettings({ visualScene: scene }),
        ),
      );
    }
    sceneCard.appendChild(sceneGrid);
    sceneCard.appendChild(
      this.createToggleRow(
        t(loc, 'liveVideoColor'),
        t(loc, 'liveVideoColorDesc'),
        s.liveVideoColorExtraction,
        (checked) => this.callbacks.onUpdateSettings({ liveVideoColorExtraction: checked }),
      ),
    );
    container.appendChild(sceneCard);

    const lyrCard = this.createCard(t(loc, 'lyricsTypography'));
    lyrCard.appendChild(
      this.createToggleRow(
        t(loc, 'karaokeMode'),
        t(loc, 'karaokeModeDesc'),
        s.karaokeHighlight,
        (checked) => this.callbacks.onUpdateSettings({ karaokeHighlight: checked }),
      ),
    );
    lyrCard.appendChild(
      this.createToggleRow(
        t(loc, 'lyricsDepthBlur'),
        t(loc, 'lyricsDepthBlurDesc'),
        s.lyricsDepthBlur,
        (checked) => this.callbacks.onUpdateSettings({ lyricsDepthBlur: checked }),
      ),
    );

    const fontLbl = document.createElement('div');
    fontLbl.className = 'v-field-label';
    fontLbl.textContent = t(loc, 'lyricsFontStyle');
    const fontRow = document.createElement('div');
    fontRow.className = 'v-chip-grid';
    const fonts: VeloceLyricsFontStyle[] = ['MODERN', 'EDITORIAL_SERIF', 'BOLD_DISPLAY'];
    for (const f of fonts) {
      fontRow.appendChild(
        this.createChoiceChip(t(loc, `lyricsFont_${f}`), s.lyricsFontStyle === f, () =>
          this.callbacks.onUpdateSettings({ lyricsFontStyle: f }),
        ),
      );
    }

    const alignLbl = document.createElement('div');
    alignLbl.className = 'v-field-label';
    alignLbl.textContent = t(loc, 'lyricsAlign');
    const alignRow = document.createElement('div');
    alignRow.className = 'v-chip-grid';
    alignRow.append(
      this.createChoiceChip(t(loc, 'lyricsAlignStart'), s.lyricsAlign === 'START', () =>
        this.callbacks.onUpdateSettings({ lyricsAlign: 'START' }),
      ),
      this.createChoiceChip(t(loc, 'lyricsAlignCenter'), s.lyricsAlign === 'CENTER', () =>
        this.callbacks.onUpdateSettings({ lyricsAlign: 'CENTER' }),
      ),
    );

    lyrCard.append(
      fontLbl,
      fontRow,
      alignLbl,
      alignRow,
      this.createRangeRow(
        t(loc, 'lyricsFontScale'),
        `${Math.round(s.lyricsFontScale * 100)}%`,
        0.8,
        1.4,
        0.05,
        s.lyricsFontScale,
        (val) => this.callbacks.onUpdateSettings({ lyricsFontScale: val }),
      ),
    );
    container.appendChild(lyrCard);
  }

  private buildPlaybackSaverSettings(container: HTMLElement): void {
    const loc = this.settings.locale;
    const s = this.settings;

    const speedCard = this.createCard(t(loc, 'playbackSpeedTitle'));
    const quickRow = document.createElement('div');
    quickRow.className = 'v-chip-grid';
    for (const r of [0.75, 1.0, 1.25, 1.5, 1.75, 2.0]) {
      quickRow.appendChild(
        this.createChoiceChip(`${r}×`, Math.abs(s.playbackRate - r) < 0.01, () =>
          this.callbacks.onUpdateSettings({ playbackRate: r }),
        ),
      );
    }
    speedCard.append(
      quickRow,
      this.createRangeRow(
        t(loc, 'playbackSpeedLabel'),
        `${s.playbackRate.toFixed(2)}×`,
        0.5,
        2.0,
        0.05,
        s.playbackRate,
        (val) => this.callbacks.onUpdateSettings({ playbackRate: val }),
      ),
      this.createToggleRow(
        t(loc, 'preservesPitch'),
        t(loc, 'preservesPitchDesc'),
        s.preservesPitch,
        (checked) => this.callbacks.onUpdateSettings({ preservesPitch: checked }),
      ),
    );
    container.appendChild(speedCard);

    const perfCard = this.createCard(t(loc, 'batterySaver'));
    perfCard.appendChild(
      this.createToggleRow(
        t(loc, 'batterySaver'),
        t(loc, 'batterySaverDesc'),
        s.batterySaver,
        (checked) => this.callbacks.onUpdateSettings({ batterySaver: checked }),
      ),
    );
    container.appendChild(perfCard);
  }

  private buildQualityGuardSettings(container: HTMLElement): void {
    const loc = this.settings.locale;
    const qg = this.settings.qualityGuard;

    const mainCard = this.createCard(t(loc, 'qualityTitle'));

    const statBar = document.createElement('div');
    statBar.className = 'v-stat-pill';
    statBar.innerHTML = `<span>${t(loc, 'qualitySkippedTotal')}:</span><strong>${this.skipLog.length}</strong>`;
    mainCard.appendChild(statBar);

    mainCard.appendChild(
      this.createToggleRow(
        t(loc, 'qualityEnable'),
        t(loc, 'qualityEnableDesc'),
        qg.enabled,
        (checked) =>
          this.callbacks.onUpdateSettings({
            qualityGuard: { ...qg, enabled: checked },
          }),
      ),
    );

    const kwLabel = document.createElement('label');
    kwLabel.className = 'v-field-label';
    kwLabel.textContent = t(loc, 'qualityBlacklist');

    const kwInput = document.createElement('textarea');
    kwInput.className = 'v-textarea';
    kwInput.rows = 3;
    kwInput.value = qg.blacklistKeywords.join(', ');
    kwInput.placeholder = t(loc, 'qualityBlacklistHint');
    kwInput.addEventListener('change', () => {
      const list = kwInput.value
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean);
      this.callbacks.onUpdateSettings({
        qualityGuard: { ...qg, blacklistKeywords: list },
      });
    });

    const kwHint = document.createElement('div');
    kwHint.className = 'v-field-hint';
    kwHint.textContent = t(loc, 'qualityBlacklistHint');

    const durRow = document.createElement('div');
    durRow.className = 'v-two-col';

    const minBox = document.createElement('div');
    const minLbl = document.createElement('label');
    minLbl.className = 'v-field-label';
    minLbl.textContent = t(loc, 'qualityMinDur');
    const minInput = document.createElement('input');
    minInput.type = 'number';
    minInput.min = '0';
    minInput.max = '600';
    minInput.className = 'v-input';
    minInput.value = String(qg.minDurationSec);
    minInput.addEventListener('change', () => {
      this.callbacks.onUpdateSettings({
        qualityGuard: { ...qg, minDurationSec: Math.max(0, Number(minInput.value) || 0) },
      });
    });
    minBox.append(minLbl, minInput);

    const maxBox = document.createElement('div');
    const maxLbl = document.createElement('label');
    maxLbl.className = 'v-field-label';
    maxLbl.textContent = t(loc, 'qualityMaxDur');
    const maxInput = document.createElement('input');
    maxInput.type = 'number';
    maxInput.min = '0';
    maxInput.max = '7200';
    maxInput.className = 'v-input';
    maxInput.value = String(qg.maxDurationSec);
    maxInput.addEventListener('change', () => {
      this.callbacks.onUpdateSettings({
        qualityGuard: { ...qg, maxDurationSec: Math.max(0, Number(maxInput.value) || 0) },
      });
    });
    maxBox.append(maxLbl, maxInput);

    durRow.append(minBox, maxBox);
    mainCard.append(kwLabel, kwInput, kwHint, durRow);
    container.appendChild(mainCard);

    const logCard = this.createCard(t(loc, 'qualityRecentLog'));
    if (this.skipLog.length === 0) {
      const note = document.createElement('div');
      note.className = 'v-field-hint';
      note.textContent = t(loc, 'qualityNoSkips');
      logCard.appendChild(note);
    } else {
      const list = document.createElement('div');
      list.className = 'v-skip-log';
      for (const entry of this.skipLog) {
        const row = document.createElement('div');
        row.className = 'v-skip-row';
        row.innerHTML = `
          <div>
            <div class="v-skip-title">${this.escapeHtml(entry.title)}</div>
            <div class="v-skip-artist">${this.escapeHtml(entry.artist)}</div>
          </div>
          <span class="v-skip-reason">${this.escapeHtml(entry.reason)}</span>
        `;
        list.appendChild(row);
      }
      logCard.appendChild(list);
    }
    container.appendChild(logCard);
  }

  private buildShortcutsSettings(container: HTMLElement): void {
    const loc = this.settings.locale;
    const card = this.createCard(t(loc, 'catShortcuts'));
    const hint = document.createElement('div');
    hint.className = 'v-field-hint';
    hint.textContent = t(loc, 'shortcutsHint');
    card.appendChild(hint);

    const list = document.createElement('div');
    list.className = 'v-shortcut-grid';
    const items: Array<[string, string]> = [
      ['Space', t(loc, 'shortcutPlayPause')],
      ['Shift + ←', t(loc, 'prevTrack')],
      ['Shift + →', t(loc, 'nextTrack')],
      ['F', t(loc, 'shortcutFullscreen')],
      ['M', t(loc, 'shortcutMute')],
      ['V', t(loc, 'shortcutSongVideo')],
      ['/', t(loc, 'shortcutSearch')],
      ['Esc', t(loc, 'exitFullscreen')],
    ];
    for (const [key, desc] of items) {
      const row = document.createElement('div');
      row.className = 'v-shortcut-item';
      row.innerHTML = `<kbd class="v-kbd">${this.escapeHtml(key)}</kbd><span>${this.escapeHtml(desc)}</span>`;
      list.appendChild(row);
    }
    card.appendChild(list);
    container.appendChild(card);
  }

  private buildLanguageAboutSettings(container: HTMLElement): void {
    const loc = this.settings.locale;

    const langCard = this.createCard(t(loc, 'languageLabel'));
    const langGrid = document.createElement('div');
    langGrid.className = 'v-chip-grid';
    for (const item of SUPPORTED_LOCALES) {
      const label = item.code === 'auto' ? t(loc, 'languageAuto') : item.label;
      langGrid.appendChild(
        this.createChoiceChip(label, this.settings.locale === item.code, () =>
          this.callbacks.onUpdateSettings({ locale: item.code }),
        ),
      );
    }
    langCard.appendChild(langGrid);
    container.appendChild(langCard);

    const aboutCard = this.createCard(t(loc, 'aboutVeloce'));
    const actions = document.createElement('div');
    actions.className = 'v-settings-footer';

    const leftBtns = document.createElement('div');
    leftBtns.className = 'v-chip-grid';

    const replayBtn = document.createElement('button');
    replayBtn.type = 'button';
    replayBtn.className = 'v-primary-btn';
    replayBtn.innerHTML = `${ICONS.sparkles}<span>${t(loc, 'replayOnboarding')}</span>`;
    replayBtn.addEventListener('click', () => this.callbacks.onReplayOnboarding());

    const resetBtn = document.createElement('button');
    resetBtn.type = 'button';
    resetBtn.className = 'v-pill-btn';
    resetBtn.textContent = t(loc, 'resetDefaults');
    resetBtn.addEventListener('click', () => this.callbacks.onResetDefaults());

    leftBtns.append(replayBtn, resetBtn);

    const badge = document.createElement('div');
    badge.className = 'v-cws-badge';
    badge.innerHTML = `${ICONS.shield}<span>${t(loc, 'cwsBadge')}</span>`;

    actions.append(leftBtns, badge);
    aboutCard.appendChild(actions);
    container.appendChild(aboutCard);
  }

  private createCard(title: string): HTMLElement {
    const card = document.createElement('section');
    card.className = 'v-settings-card v-surface';
    const h = document.createElement('h3');
    h.className = 'v-card-heading';
    h.textContent = title;
    card.appendChild(h);
    return card;
  }

  private createChoiceChip(
    label: string,
    active: boolean,
    onClick: () => void,
  ): HTMLButtonElement {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `v-choice-chip${active ? ' is-active' : ''}`;
    btn.textContent = label;
    btn.addEventListener('click', onClick);
    return btn;
  }

  private createToggleRow(
    title: string,
    desc: string,
    checked: boolean,
    onChange: (checked: boolean) => void,
  ): HTMLElement {
    const row = document.createElement('label');
    row.className = 'v-toggle-row';
    const text = document.createElement('div');
    text.innerHTML = `<div class="v-toggle-title">${this.escapeHtml(title)}</div><div class="v-toggle-desc">${this.escapeHtml(desc)}</div>`;

    const input = document.createElement('input');
    input.type = 'checkbox';
    input.className = 'v-switch-input';
    input.checked = checked;
    input.addEventListener('change', () => onChange(input.checked));

    const track = document.createElement('span');
    track.className = 'v-switch-track';

    const control = document.createElement('span');
    control.className = 'v-switch';
    control.append(input, track);

    row.append(text, control);
    return row;
  }

  private createRangeRow(
    label: string,
    valueText: string,
    min: number,
    max: number,
    step: number,
    value: number,
    onChange: (val: number) => void,
  ): HTMLElement {
    const wrap = document.createElement('div');
    wrap.className = 'v-range-row';
    const head = document.createElement('div');
    head.className = 'v-range-head';
    const lbl = document.createElement('span');
    lbl.className = 'v-field-label';
    lbl.textContent = label;
    const valSpan = document.createElement('span');
    valSpan.className = 'v-range-val';
    valSpan.textContent = valueText;
    head.append(lbl, valSpan);

    const slider = document.createElement('input');
    slider.type = 'range';
    slider.className = 'v-seek-slider v-setting-range';
    slider.min = String(min);
    slider.max = String(max);
    slider.step = String(step);
    slider.value = String(value);
    const pct = ((value - min) / Math.max(0.001, max - min)) * 100;
    slider.style.setProperty('--v-seek-pct', `${pct.toFixed(1)}%`);
    slider.addEventListener('input', () => {
      const next = Number(slider.value);
      const nextPct = ((next - min) / Math.max(0.001, max - min)) * 100;
      slider.style.setProperty('--v-seek-pct', `${nextPct.toFixed(1)}%`);
      onChange(next);
    });

    wrap.append(head, slider);
    return wrap;
  }

  private escapeHtml(str: string): string {
    return str
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  destroy(): void {
    this.stopGlobe();
  }
}
