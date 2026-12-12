import { SUPPORTED_LOCALES, t } from '../i18n';
import { VELOCE_PRESETS, VELOCE_SCENES, VELOCE_SURFACES } from '../theme/presets';
import type {
  QualitySkipEntry,
  ShelfItem,
  ShelfSection,
  VeloceCenterTab,
  VelocePalette,
  VeloceSettings,
  VeloceVibrancy,
} from '../types';
import { GenreGlobeRenderer, type GenreNode } from '../visuals/genreGlobe';
import { ICONS } from './icons';

export interface CenterViewCallbacks {
  onClickShelfItem: (item: ShelfItem) => void;
  onRefreshFeed: () => void;
  onSelectGenre: (genre: GenreNode) => void;
  onUpdateSettings: (partial: Partial<VeloceSettings>) => void;
  onResetDefaults: () => void;
}

export class CenterWorkspace {
  readonly element: HTMLElement;
  private activeTab: VeloceCenterTab = 'home';
  private settings: VeloceSettings;
  private palette: VelocePalette;
  private shelves: ShelfSection[] = [];
  private skipLog: QualitySkipEntry[] = [];
  private callbacks: CenterViewCallbacks;
  private globeRenderer: GenreGlobeRenderer | null = null;
  private globeStatusEl: HTMLElement | null = null;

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
    if (this.activeTab === 'quality') {
      this.render();
    }
  }

  updateSettings(settings: VeloceSettings): void {
    const localeChanged = settings.locale !== this.settings.locale;
    this.settings = settings;
    if (
      localeChanged ||
      this.activeTab === 'theme' ||
      this.activeTab === 'quality' ||
      this.activeTab === 'settings' ||
      this.activeTab === 'globe'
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
      case 'theme':
        this.renderThemeStudio();
        break;
      case 'quality':
        this.renderQualityGuard();
        break;
      case 'settings':
        this.renderSettings();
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

    const status = document.createElement('div');
    status.className = 'v-globe-status';
    this.globeStatusEl = status;

    const randomBtn = document.createElement('button');
    randomBtn.type = 'button';
    randomBtn.className = 'v-primary-btn';
    randomBtn.innerHTML = `${ICONS.dice}<span>${t(loc, 'globeRandom')}</span>`;
    randomBtn.addEventListener('click', () => {
      const picked = this.globeRenderer?.pickRandomGenre();
      if (picked && this.globeStatusEl) {
        this.globeStatusEl.textContent = `${t(loc, 'globeSelected')} ${picked.name}`;
      }
    });

    actions.append(status, randomBtn);
    header.append(left, actions);

    const stage = document.createElement('div');
    stage.className = 'v-globe-stage v-surface';
    const canvas = document.createElement('canvas');
    canvas.className = 'v-globe-canvas';
    stage.appendChild(canvas);

    wrap.append(header, stage);
    this.element.appendChild(wrap);

    this.globeRenderer = new GenreGlobeRenderer(canvas, this.palette, (genre) => {
      if (this.globeStatusEl) {
        this.globeStatusEl.textContent = `${t(loc, 'globeSelected')} ${genre.name}`;
      }
      this.callbacks.onSelectGenre(genre);
    });
    this.globeRenderer.start();
  }

  private renderThemeStudio(): void {
    const loc = this.settings.locale;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-panel-page';

    wrap.innerHTML = `
      <div class="v-page-header">
        <div>
          <h1 class="v-page-title">${t(loc, 'themeTitle')}</h1>
          <p class="v-page-sub">${t(loc, 'themeSubtitle')}</p>
        </div>
      </div>
    `;

    // 1. Color Source + Vibrancy
    const sourceCard = this.createCard(t(loc, 'colorSource'));
    const sourceRow = document.createElement('div');
    sourceRow.className = 'v-chip-grid';
    sourceRow.append(
      this.createChoiceChip(
        t(loc, 'colorSourceAuto'),
        this.settings.colorSource === 'ALBUM_ART_AUTO',
        () => this.callbacks.onUpdateSettings({ colorSource: 'ALBUM_ART_AUTO' }),
      ),
      this.createChoiceChip(
        t(loc, 'colorSourcePreset'),
        this.settings.colorSource === 'PRESET',
        () => this.callbacks.onUpdateSettings({ colorSource: 'PRESET' }),
      ),
    );
    sourceCard.appendChild(sourceRow);

    const vibLabel = document.createElement('div');
    vibLabel.className = 'v-field-label';
    vibLabel.textContent = t(loc, 'vibrancy');
    sourceCard.appendChild(vibLabel);

    const vibRow = document.createElement('div');
    vibRow.className = 'v-chip-grid';
    const vibOptions: { id: VeloceVibrancy; key: string }[] = [
      { id: 'PASTEL', key: 'vibrancyPastel' },
      { id: 'BALANCED', key: 'vibrancyBalanced' },
      { id: 'VIVID', key: 'vibrancyVivid' },
    ];
    for (const v of vibOptions) {
      vibRow.appendChild(
        this.createChoiceChip(t(loc, v.key), this.settings.vibrancy === v.id, () =>
          this.callbacks.onUpdateSettings({ vibrancy: v.id }),
        ),
      );
    }
    sourceCard.appendChild(vibRow);
    wrap.appendChild(sourceCard);

    // 2. 10 Veloce Color Presets
    const presetCard = this.createCard(t(loc, 'colorPresets'));
    const presetGrid = document.createElement('div');
    presetGrid.className = 'v-preset-grid';
    for (const preset of VELOCE_PRESETS) {
      const btn = document.createElement('button');
      btn.type = 'button';
      const isSelected =
        this.settings.presetId === preset.id && this.settings.colorSource === 'PRESET';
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
    wrap.appendChild(presetCard);

    // 3. 8 Surface Materials
    const surfaceCard = this.createCard(t(loc, 'surfaceStyle'));
    const surfaceGrid = document.createElement('div');
    surfaceGrid.className = 'v-chip-grid';
    for (const surf of VELOCE_SURFACES) {
      surfaceGrid.appendChild(
        this.createChoiceChip(
          t(loc, `surface_${surf}`),
          this.settings.surfaceStyle === surf,
          () => this.callbacks.onUpdateSettings({ surfaceStyle: surf }),
        ),
      );
    }
    surfaceCard.appendChild(surfaceGrid);
    wrap.appendChild(surfaceCard);

    // 4. 9 Ambient Visual Scenes
    const sceneCard = this.createCard(t(loc, 'visualScene'));
    const sceneGrid = document.createElement('div');
    sceneGrid.className = 'v-chip-grid';
    for (const scene of VELOCE_SCENES) {
      sceneGrid.appendChild(
        this.createChoiceChip(
          t(loc, `scene_${scene}`),
          this.settings.visualScene === scene,
          () => this.callbacks.onUpdateSettings({ visualScene: scene }),
        ),
      );
    }
    sceneCard.appendChild(sceneGrid);
    wrap.appendChild(sceneCard);

    // 5. Live Video Extraction & Karaoke Toggles
    const togglesCard = this.createCard(t(loc, 'stageTab'));
    togglesCard.append(
      this.createToggleRow(
        t(loc, 'liveVideoColor'),
        t(loc, 'liveVideoColorDesc'),
        this.settings.liveVideoColorExtraction,
        (checked) => this.callbacks.onUpdateSettings({ liveVideoColorExtraction: checked }),
      ),
      this.createToggleRow(
        t(loc, 'karaokeMode'),
        t(loc, 'karaokeModeDesc'),
        this.settings.karaokeHighlight,
        (checked) => this.callbacks.onUpdateSettings({ karaokeHighlight: checked }),
      ),
    );
    wrap.appendChild(togglesCard);

    this.element.appendChild(wrap);
  }

  private renderQualityGuard(): void {
    const loc = this.settings.locale;
    const qg = this.settings.qualityGuard;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-panel-page';

    wrap.innerHTML = `
      <div class="v-page-header">
        <div>
          <h1 class="v-page-title">${t(loc, 'qualityTitle')}</h1>
          <p class="v-page-sub">${t(loc, 'qualitySubtitle')}</p>
        </div>
        <div class="v-stat-pill">
          <span>${t(loc, 'qualitySkippedTotal')}:</span>
          <strong>${this.skipLog.length}</strong>
        </div>
      </div>
    `;

    const mainCard = this.createCard(t(loc, 'qualityTitle'));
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

    // Blacklist keywords editor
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

    // Duration limits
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
    wrap.appendChild(mainCard);

    // Recent skips log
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
    wrap.appendChild(logCard);

    this.element.appendChild(wrap);
  }

  private renderSettings(): void {
    const loc = this.settings.locale;
    this.element.innerHTML = '';

    const wrap = document.createElement('div');
    wrap.className = 'v-panel-page';

    wrap.innerHTML = `
      <div class="v-page-header">
        <div>
          <h1 class="v-page-title">${t(loc, 'settingsTitle')}</h1>
          <p class="v-page-sub">${t(loc, 'settingsSubtitle')}</p>
        </div>
      </div>
    `;

    // Language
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
    wrap.appendChild(langCard);

    // Sidebar style
    const sidebarCard = this.createCard(t(loc, 'sidebarStyleLabel'));
    const sbRow = document.createElement('div');
    sbRow.className = 'v-chip-grid';
    sbRow.append(
      this.createChoiceChip(
        t(loc, 'sidebarDocked'),
        this.settings.sidebarStyle === 'DOCKED',
        () => this.callbacks.onUpdateSettings({ sidebarStyle: 'DOCKED' }),
      ),
      this.createChoiceChip(
        t(loc, 'sidebarFloating'),
        this.settings.sidebarStyle === 'FLOATING',
        () => this.callbacks.onUpdateSettings({ sidebarStyle: 'FLOATING' }),
      ),
    );
    sidebarCard.appendChild(sbRow);
    wrap.appendChild(sidebarCard);

    // Like button style
    const likeCard = this.createCard(t(loc, 'likeStyleLabel'));
    const likeRow = document.createElement('div');
    likeRow.className = 'v-chip-grid';
    likeRow.append(
      this.createChoiceChip(
        t(loc, 'likeSpotify'),
        this.settings.likeStyle === 'SPOTIFY_HEART',
        () => this.callbacks.onUpdateSettings({ likeStyle: 'SPOTIFY_HEART' }),
      ),
      this.createChoiceChip(
        t(loc, 'likeYtMusic'),
        this.settings.likeStyle === 'YTMUSIC_THUMBS',
        () => this.callbacks.onUpdateSettings({ likeStyle: 'YTMUSIC_THUMBS' }),
      ),
    );
    likeCard.appendChild(likeRow);
    wrap.appendChild(likeCard);

    // Footer actions + compliance badge
    const footer = document.createElement('div');
    footer.className = 'v-settings-footer';

    const resetBtn = document.createElement('button');
    resetBtn.type = 'button';
    resetBtn.className = 'v-pill-btn';
    resetBtn.textContent = t(loc, 'resetDefaults');
    resetBtn.addEventListener('click', () => this.callbacks.onResetDefaults());

    const badge = document.createElement('div');
    badge.className = 'v-cws-badge';
    badge.innerHTML = `${ICONS.shield}<span>${t(loc, 'cwsBadge')}</span>`;

    footer.append(resetBtn, badge);
    wrap.appendChild(footer);

    this.element.appendChild(wrap);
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
