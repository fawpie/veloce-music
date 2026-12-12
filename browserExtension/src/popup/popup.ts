import { SUPPORTED_LOCALES, t } from '../i18n';
import { loadSettings, patchSettings } from '../storage';
import { VELOCE_PRESETS, VELOCE_SCENES, VELOCE_SURFACES } from '../theme/presets';
import type {
  VeloceLocale,
  VelocePresetId,
  VeloceSettings,
  VeloceSurfaceStyle,
  VeloceVisualScene,
} from '../types';

function byId<T extends HTMLElement>(id: string): T {
  const el = document.getElementById(id);
  if (!el) throw new Error(`Missing popup element #${id}`);
  return el as T;
}

async function initPopup(): Promise<void> {
  let settings: VeloceSettings = await loadSettings();

  const chkEnabled = byId<HTMLInputElement>('chk-enabled');
  const chkGuard = byId<HTMLInputElement>('chk-guard');
  const selPreset = byId<HTMLSelectElement>('sel-preset');
  const selSurface = byId<HTMLSelectElement>('sel-surface');
  const selScene = byId<HTMLSelectElement>('sel-scene');
  const selLang = byId<HTMLSelectElement>('sel-lang');
  const btnOpen = byId<HTMLButtonElement>('btn-open-ytm');

  const renderUi = () => {
    const loc = settings.locale;
    byId('lbl-mode-title').textContent = t(loc, 'popupActiveMode');
    byId('lbl-mode-desc').textContent = t(loc, 'popupActiveDesc');
    byId('lbl-preset').textContent = t(loc, 'popupQuickPreset');
    byId('lbl-surface').textContent = t(loc, 'popupQuickSurface');
    byId('lbl-scene').textContent = t(loc, 'popupQuickScene');
    byId('lbl-lang').textContent = t(loc, 'languageLabel');
    byId('lbl-guard').textContent = t(loc, 'popupQuickGuard');
    byId('lbl-guard-desc').textContent = t(loc, 'qualityEnableDesc');
    byId('lbl-cws').textContent = t(loc, 'cwsBadge');
    btnOpen.textContent = t(loc, 'popupOpenYtm');

    chkEnabled.checked = settings.enabled;
    chkGuard.checked = settings.qualityGuard.enabled;

    selPreset.innerHTML = '';
    const autoOpt = document.createElement('option');
    autoOpt.value = '__AUTO__';
    autoOpt.textContent = t(loc, 'colorSourceAuto');
    selPreset.appendChild(autoOpt);
    const customOpt = document.createElement('option');
    customOpt.value = '__CUSTOM__';
    customOpt.textContent = t(loc, 'colorSourceCustom');
    selPreset.appendChild(customOpt);
    for (const p of VELOCE_PRESETS) {
      const opt = document.createElement('option');
      opt.value = p.id;
      opt.textContent = t(loc, `preset_${p.id}`);
      selPreset.appendChild(opt);
    }
    selPreset.value =
      settings.colorSource === 'ALBUM_ART_AUTO'
        ? '__AUTO__'
        : settings.colorSource === 'CUSTOM'
          ? '__CUSTOM__'
          : settings.presetId;

    selSurface.innerHTML = '';
    for (const s of VELOCE_SURFACES) {
      const opt = document.createElement('option');
      opt.value = s;
      opt.textContent = t(loc, `surface_${s}`);
      selSurface.appendChild(opt);
    }
    selSurface.value = settings.surfaceStyle;

    selScene.innerHTML = '';
    for (const sc of VELOCE_SCENES) {
      const opt = document.createElement('option');
      opt.value = sc;
      opt.textContent = t(loc, `scene_${sc}`);
      selScene.appendChild(opt);
    }
    selScene.value = settings.visualScene;

    selLang.innerHTML = '';
    for (const item of SUPPORTED_LOCALES) {
      const opt = document.createElement('option');
      opt.value = item.code;
      opt.textContent = item.code === 'auto' ? t(loc, 'languageAuto') : item.label;
      selLang.appendChild(opt);
    }
    selLang.value = settings.locale;
  };

  chkEnabled.addEventListener('change', async () => {
    settings = await patchSettings({ enabled: chkEnabled.checked });
  });

  chkGuard.addEventListener('change', async () => {
    settings = await patchSettings({
      qualityGuard: { ...settings.qualityGuard, enabled: chkGuard.checked },
    });
  });

  selPreset.addEventListener('change', async () => {
    if (selPreset.value === '__AUTO__') {
      settings = await patchSettings({ colorSource: 'ALBUM_ART_AUTO' });
    } else if (selPreset.value === '__CUSTOM__') {
      settings = await patchSettings({ colorSource: 'CUSTOM' });
    } else {
      settings = await patchSettings({
        colorSource: 'PRESET',
        presetId: selPreset.value as VelocePresetId,
      });
    }
  });

  selSurface.addEventListener('change', async () => {
    settings = await patchSettings({
      surfaceStyle: selSurface.value as VeloceSurfaceStyle,
    });
  });

  selScene.addEventListener('change', async () => {
    settings = await patchSettings({
      visualScene: selScene.value as VeloceVisualScene,
    });
  });

  selLang.addEventListener('change', async () => {
    settings = await patchSettings({
      locale: selLang.value as VeloceLocale,
    });
    renderUi();
  });

  btnOpen.addEventListener('click', () => {
    void chrome.tabs.create({ url: 'https://music.youtube.com/' });
  });

  renderUi();
}

void initPopup();
