import { SUPPORTED_LOCALES, t } from '../i18n';
import {
  VELOCE_CORNER_STYLES,
  VELOCE_GLASS_LIGHT_MODES,
  VELOCE_GLASS_LIGHT_SURFACES,
  VELOCE_PRESETS,
  VELOCE_SCENES,
  VELOCE_SURFACES,
} from '../theme/presets';
import type { VeloceSettings, VeloceVibrancy } from '../types';
import { ICONS, VELOCE_LOGO_SVG } from './icons';

export interface OnboardingCallbacks {
  onUpdateSettings: (partial: Partial<VeloceSettings>) => void;
  onComplete: () => void;
}

const TOTAL_STEPS = 7;

export class OnboardingModal {
  readonly element: HTMLElement;
  private settings: VeloceSettings;
  private callbacks: OnboardingCallbacks;
  private step = 0;
  private isOpen = false;

  private stepDotsEl: HTMLElement;
  private stepTitleEl: HTMLElement;
  private stepDescEl: HTMLElement;
  private stepBodyEl: HTMLElement;
  private previewCardEl: HTMLElement;
  private skipBtn: HTMLButtonElement;
  private backBtn: HTMLButtonElement;
  private nextBtn: HTMLButtonElement;
  private stepBadgeEl: HTMLElement;

  constructor(settings: VeloceSettings, callbacks: OnboardingCallbacks) {
    this.settings = settings;
    this.callbacks = callbacks;

    this.element = document.createElement('div');
    this.element.className = 'v-modal-backdrop v-onboarding-modal';

    const dialog = document.createElement('div');
    dialog.className = 'v-modal-dialog v-surface v-onb-dialog';

    // Top bar
    const topBar = document.createElement('div');
    topBar.className = 'v-onb-topbar';

    const brand = document.createElement('div');
    brand.className = 'v-onb-brand';
    brand.innerHTML = `${VELOCE_LOGO_SVG}<span>Veloce</span>`;

    this.stepDotsEl = document.createElement('div');
    this.stepDotsEl.className = 'v-onb-dots';

    this.skipBtn = document.createElement('button');
    this.skipBtn.type = 'button';
    this.skipBtn.className = 'v-pill-btn v-sm-pill';
    this.skipBtn.addEventListener('click', () => this.finish());

    topBar.append(brand, this.stepDotsEl, this.skipBtn);

    // Content grid: Left controls + Right live preview
    const grid = document.createElement('div');
    grid.className = 'v-onb-grid';

    const left = document.createElement('div');
    left.className = 'v-onb-left';
    this.stepBadgeEl = document.createElement('div');
    this.stepBadgeEl.className = 'v-onb-step-badge';
    this.stepTitleEl = document.createElement('h2');
    this.stepTitleEl.className = 'v-onb-title';
    this.stepDescEl = document.createElement('p');
    this.stepDescEl.className = 'v-onb-desc';
    this.stepBodyEl = document.createElement('div');
    this.stepBodyEl.className = 'v-onb-body';
    left.append(this.stepBadgeEl, this.stepTitleEl, this.stepDescEl, this.stepBodyEl);

    const right = document.createElement('div');
    right.className = 'v-onb-right';
    this.previewCardEl = document.createElement('div');
    this.previewCardEl.className = 'v-onb-preview v-surface';
    right.appendChild(this.previewCardEl);

    grid.append(left, right);

    // Footer buttons
    const footer = document.createElement('div');
    footer.className = 'v-onb-footer';

    this.backBtn = document.createElement('button');
    this.backBtn.type = 'button';
    this.backBtn.className = 'v-pill-btn';
    this.backBtn.addEventListener('click', () => {
      if (this.step > 0) {
        this.step -= 1;
        this.render();
      }
    });

    this.nextBtn = document.createElement('button');
    this.nextBtn.type = 'button';
    this.nextBtn.className = 'v-primary-btn';
    this.nextBtn.addEventListener('click', () => {
      if (this.step < TOTAL_STEPS - 1) {
        this.step += 1;
        this.render();
      } else {
        this.finish();
      }
    });

    footer.append(this.backBtn, this.nextBtn);
    dialog.append(topBar, grid, footer);
    this.element.appendChild(dialog);
  }

  open(startStep = 0): void {
    this.step = Math.max(0, Math.min(TOTAL_STEPS - 1, startStep));
    this.isOpen = true;
    this.element.classList.add('is-open');
    this.render();
  }

  close(): void {
    this.isOpen = false;
    this.element.classList.remove('is-open');
  }

  getIsOpen(): boolean {
    return this.isOpen;
  }

  updateSettings(settings: VeloceSettings): void {
    this.settings = settings;
    if (this.isOpen) {
      this.render();
    }
  }

  private finish(): void {
    this.close();
    this.callbacks.onUpdateSettings({ onboardingCompleted: true });
    this.callbacks.onComplete();
  }

  private render(): void {
    const loc = this.settings.locale;

    // Step dots
    this.stepDotsEl.innerHTML = '';
    for (let i = 0; i < TOTAL_STEPS; i++) {
      const dot = document.createElement('button');
      dot.type = 'button';
      dot.className = `v-onb-dot${i === this.step ? ' is-active' : i < this.step ? ' is-done' : ''}`;
      dot.title = `${i + 1} / ${TOTAL_STEPS}`;
      dot.addEventListener('click', () => {
        this.step = i;
        this.render();
      });
      this.stepDotsEl.appendChild(dot);
    }

    this.skipBtn.textContent = t(loc, 'onbSkip');
    this.backBtn.textContent = t(loc, 'onbBack');
    this.backBtn.style.visibility = this.step === 0 ? 'hidden' : 'visible';
    this.nextBtn.textContent =
      this.step === TOTAL_STEPS - 1 ? t(loc, 'onbFinish') : t(loc, 'onbNext');

    this.stepBadgeEl.textContent = `${t(loc, 'onbStepLabel')} ${this.step + 1} / ${TOTAL_STEPS}`;
    this.stepTitleEl.textContent = t(loc, `onbStep${this.step + 1}Title`);
    this.stepDescEl.textContent = t(loc, `onbStep${this.step + 1}Desc`);

    this.stepBodyEl.innerHTML = '';
    this.renderStepContent();
    this.renderLivePreview();
  }

  private chip(label: string, active: boolean, onClick: () => void): HTMLButtonElement {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `v-choice-chip${active ? ' is-active' : ''}`;
    btn.textContent = label;
    btn.addEventListener('click', onClick);
    return btn;
  }

  private toggle(
    title: string,
    desc: string,
    checked: boolean,
    onChange: (val: boolean) => void,
  ): HTMLElement {
    const row = document.createElement('label');
    row.className = 'v-toggle-row';
    const text = document.createElement('div');
    const tEl = document.createElement('div');
    tEl.className = 'v-toggle-title';
    tEl.textContent = title;
    const dEl = document.createElement('div');
    dEl.className = 'v-toggle-desc';
    dEl.textContent = desc;
    text.append(tEl, dEl);

    const input = document.createElement('input');
    input.type = 'checkbox';
    input.className = 'v-switch-input';
    input.checked = checked;
    input.addEventListener('change', () => onChange(input.checked));

    const track = document.createElement('span');
    track.className = 'v-switch-track';
    const sw = document.createElement('span');
    sw.className = 'v-switch';
    sw.append(input, track);

    row.append(text, sw);
    return row;
  }

  private renderStepContent(): void {
    const loc = this.settings.locale;
    const s = this.settings;

    if (this.step === 0) {
      // Step 1: Language
      const grid = document.createElement('div');
      grid.className = 'v-chip-grid';
      for (const item of SUPPORTED_LOCALES) {
        const label = item.code === 'auto' ? t(loc, 'languageAuto') : item.label;
        grid.appendChild(
          this.chip(label, s.locale === item.code, () =>
            this.callbacks.onUpdateSettings({ locale: item.code }),
          ),
        );
      }
      this.stepBodyEl.appendChild(grid);
    } else if (this.step === 1) {
      // Step 2: Colors
      const srcRow = document.createElement('div');
      srcRow.className = 'v-chip-grid';
      srcRow.append(
        this.chip(t(loc, 'colorSourceAuto'), s.colorSource === 'ALBUM_ART_AUTO', () =>
          this.callbacks.onUpdateSettings({ colorSource: 'ALBUM_ART_AUTO' }),
        ),
        this.chip(t(loc, 'colorSourcePreset'), s.colorSource === 'PRESET', () =>
          this.callbacks.onUpdateSettings({ colorSource: 'PRESET' }),
        ),
        this.chip(t(loc, 'colorSourceCustom'), s.colorSource === 'CUSTOM', () =>
          this.callbacks.onUpdateSettings({ colorSource: 'CUSTOM' }),
        ),
      );
      this.stepBodyEl.appendChild(srcRow);

      if (s.colorSource === 'CUSTOM') {
        const pickerRow = document.createElement('div');
        pickerRow.className = 'v-color-picker-row';
        const picker = document.createElement('input');
        picker.type = 'color';
        picker.className = 'v-color-input';
        picker.value = s.customAccentHex;
        picker.addEventListener('input', () =>
          this.callbacks.onUpdateSettings({ colorSource: 'CUSTOM', customAccentHex: picker.value }),
        );
        const hexLbl = document.createElement('span');
        hexLbl.className = 'v-field-label';
        hexLbl.textContent = s.customAccentHex.toUpperCase();
        pickerRow.append(picker, hexLbl);
        this.stepBodyEl.appendChild(pickerRow);
      } else {
        const presetGrid = document.createElement('div');
        presetGrid.className = 'v-preset-grid v-compact-presets';
        for (const preset of VELOCE_PRESETS) {
          const btn = document.createElement('button');
          btn.type = 'button';
          const isSelected = s.presetId === preset.id && s.colorSource === 'PRESET';
          btn.className = `v-preset-tile${isSelected ? ' is-active' : ''}`;
          btn.innerHTML = `<span class="v-preset-swatch" style="background: linear-gradient(135deg, ${preset.accent}, ${preset.secondary});"></span><span class="v-preset-name">${t(loc, `preset_${preset.id}`)}</span>`;
          btn.addEventListener('click', () =>
            this.callbacks.onUpdateSettings({ colorSource: 'PRESET', presetId: preset.id }),
          );
          presetGrid.appendChild(btn);
        }
        this.stepBodyEl.appendChild(presetGrid);
      }

      const vibRow = document.createElement('div');
      vibRow.className = 'v-chip-grid';
      const vibs: { id: VeloceVibrancy; key: string }[] = [
        { id: 'PASTEL', key: 'vibrancyPastel' },
        { id: 'BALANCED', key: 'vibrancyBalanced' },
        { id: 'VIVID', key: 'vibrancyVivid' },
      ];
      for (const v of vibs) {
        vibRow.appendChild(
          this.chip(t(loc, v.key), s.vibrancy === v.id, () =>
            this.callbacks.onUpdateSettings({ vibrancy: v.id }),
          ),
        );
      }
      this.stepBodyEl.appendChild(vibRow);
    } else if (this.step === 2) {
      // Step 3: Glass & Surface
      const surfGrid = document.createElement('div');
      surfGrid.className = 'v-chip-grid';
      for (const surf of VELOCE_SURFACES) {
        surfGrid.appendChild(
          this.chip(t(loc, `surface_${surf}`), s.surfaceStyle === surf, () =>
            this.callbacks.onUpdateSettings({ surfaceStyle: surf }),
          ),
        );
      }
      this.stepBodyEl.appendChild(surfGrid);

      if (VELOCE_GLASS_LIGHT_SURFACES.has(s.surfaceStyle)) {
        const glLbl = document.createElement('div');
        glLbl.className = 'v-field-label';
        glLbl.textContent = t(loc, 'glassLightMode');
        const glRow = document.createElement('div');
        glRow.className = 'v-chip-grid';
        for (const lm of VELOCE_GLASS_LIGHT_MODES) {
          glRow.appendChild(
            this.chip(t(loc, `glassLight_${lm}`), s.glassLightMode === lm, () =>
              this.callbacks.onUpdateSettings({ glassLightMode: lm }),
            ),
          );
        }
        this.stepBodyEl.append(glLbl, glRow);
      }

      const cornerLbl = document.createElement('div');
      cornerLbl.className = 'v-field-label';
      cornerLbl.textContent = t(loc, 'cornerStyle');
      const cornerRow = document.createElement('div');
      cornerRow.className = 'v-chip-grid';
      for (const c of VELOCE_CORNER_STYLES) {
        cornerRow.appendChild(
          this.chip(t(loc, `corner_${c}`), s.cornerStyle === c, () =>
            this.callbacks.onUpdateSettings({ cornerStyle: c }),
          ),
        );
      }
      this.stepBodyEl.append(cornerLbl, cornerRow);
    } else if (this.step === 3) {
      // Step 4: Layout & Like Style
      const sbLbl = document.createElement('div');
      sbLbl.className = 'v-field-label';
      sbLbl.textContent = t(loc, 'sidebarStyleLabel');
      const sbRow = document.createElement('div');
      sbRow.className = 'v-chip-grid';
      sbRow.append(
        this.chip(t(loc, 'sidebarDocked'), s.sidebarStyle === 'DOCKED', () =>
          this.callbacks.onUpdateSettings({ sidebarStyle: 'DOCKED' }),
        ),
        this.chip(t(loc, 'sidebarFloating'), s.sidebarStyle === 'FLOATING', () =>
          this.callbacks.onUpdateSettings({ sidebarStyle: 'FLOATING' }),
        ),
      );

      const likeLbl = document.createElement('div');
      likeLbl.className = 'v-field-label';
      likeLbl.textContent = t(loc, 'likeStyleLabel');
      const likeRow = document.createElement('div');
      likeRow.className = 'v-chip-grid';
      likeRow.append(
        this.chip(t(loc, 'likeSpotify'), s.likeStyle === 'SPOTIFY_HEART', () =>
          this.callbacks.onUpdateSettings({ likeStyle: 'SPOTIFY_HEART' }),
        ),
        this.chip(t(loc, 'likeYtMusic'), s.likeStyle === 'YTMUSIC_THUMBS', () =>
          this.callbacks.onUpdateSettings({ likeStyle: 'YTMUSIC_THUMBS' }),
        ),
      );

      const seekLbl = document.createElement('div');
      seekLbl.className = 'v-field-label';
      seekLbl.textContent = t(loc, 'seekBarStyle');
      const seekRow = document.createElement('div');
      seekRow.className = 'v-chip-grid';
      seekRow.append(
        this.chip(t(loc, 'seekBarWithThumb'), s.seekBarStyle === 'WITH_THUMB', () =>
          this.callbacks.onUpdateSettings({ seekBarStyle: 'WITH_THUMB' }),
        ),
        this.chip(t(loc, 'seekBarThumbless'), s.seekBarStyle === 'THUMBLESS', () =>
          this.callbacks.onUpdateSettings({ seekBarStyle: 'THUMBLESS' }),
        ),
      );

      this.stepBodyEl.append(sbLbl, sbRow, likeLbl, likeRow, seekLbl, seekRow);
    } else if (this.step === 4) {
      // Step 5: Visual Scene & Karaoke
      const scRow = document.createElement('div');
      scRow.className = 'v-chip-grid';
      for (const sc of VELOCE_SCENES) {
        scRow.appendChild(
          this.chip(t(loc, `scene_${sc}`), s.visualScene === sc, () =>
            this.callbacks.onUpdateSettings({ visualScene: sc }),
          ),
        );
      }
      this.stepBodyEl.append(
        scRow,
        this.toggle(
          t(loc, 'karaokeMode'),
          t(loc, 'karaokeModeDesc'),
          s.karaokeHighlight,
          (v) => this.callbacks.onUpdateSettings({ karaokeHighlight: v }),
        ),
        this.toggle(
          t(loc, 'lyricsDepthBlur'),
          t(loc, 'lyricsDepthBlurDesc'),
          s.lyricsDepthBlur,
          (v) => this.callbacks.onUpdateSettings({ lyricsDepthBlur: v }),
        ),
      );
    } else if (this.step === 5) {
      // Step 6: Quality Guard & Battery Saver
      this.stepBodyEl.append(
        this.toggle(
          t(loc, 'qualityEnable'),
          t(loc, 'qualityEnableDesc'),
          s.qualityGuard.enabled,
          (v) =>
            this.callbacks.onUpdateSettings({
              qualityGuard: { ...s.qualityGuard, enabled: v },
            }),
        ),
        this.toggle(
          t(loc, 'batterySaver'),
          t(loc, 'batterySaverDesc'),
          s.batterySaver,
          (v) => this.callbacks.onUpdateSettings({ batterySaver: v }),
        ),
      );
    } else {
      // Step 7: Keyboard Shortcuts & Ready
      const list = document.createElement('div');
      list.className = 'v-shortcut-grid';
      const shortcuts: Array<[string, string]> = [
        ['Space', t(loc, 'shortcutPlayPause')],
        ['Shift + ← / →', t(loc, 'shortcutPrevNext')],
        ['F', t(loc, 'shortcutFullscreen')],
        ['M', t(loc, 'shortcutMute')],
        ['V', t(loc, 'shortcutSongVideo')],
        ['/', t(loc, 'shortcutSearch')],
      ];
      for (const [key, label] of shortcuts) {
        const item = document.createElement('div');
        item.className = 'v-shortcut-item';
        item.innerHTML = `<kbd class="v-kbd">${key}</kbd><span>${label}</span>`;
        list.appendChild(item);
      }
      this.stepBodyEl.appendChild(list);
    }
  }

  private renderLivePreview(): void {
    const loc = this.settings.locale;
    const s = this.settings;
    const likeIcon = s.likeStyle === 'SPOTIFY_HEART' ? ICONS.heartFilled : ICONS.thumbUp;
    const sceneName = t(loc, `scene_${s.visualScene}`);
    const surfName = t(loc, `surface_${s.surfaceStyle}`);

    this.previewCardEl.innerHTML = `
      <div class="v-prev-badge">${t(loc, 'livePreview')}</div>
      <div class="v-prev-card-body">
        <div class="v-prev-art">
          <div class="v-prev-art-glow"></div>
          <span>${ICONS.music}</span>
        </div>
        <div class="v-prev-meta">
          <div class="v-prev-title">Midnight Horizon</div>
          <div class="v-prev-artist">Veloce Studio · ${sceneName}</div>
        </div>
        <span class="v-prev-like">${likeIcon}</span>
      </div>
      <div class="v-prev-seek">
        <div class="v-prev-seek-fill"></div>
      </div>
      <div class="v-prev-lyric-box">
        <div class="v-prev-lyric-past">Floating through the velvet sky</div>
        <div class="v-prev-lyric-active">Every wave turns into light</div>
        <div class="v-prev-lyric-next">Stay right here until the dawn</div>
      </div>
      <div class="v-prev-tags">
        <span class="v-prev-tag">${surfName}</span>
        <span class="v-prev-tag">${t(loc, `corner_${s.cornerStyle}`)}</span>
        ${s.batterySaver ? `<span class="v-prev-tag">${t(loc, 'batterySaver')}</span>` : ''}
      </div>
    `;
  }
}
