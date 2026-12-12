import { DEFAULT_SETTINGS, type VeloceSettings } from './types';

const STORAGE_KEY = 'veloce_settings_v1';

function mergeSettings(raw: Partial<VeloceSettings> | undefined): VeloceSettings {
  if (!raw || typeof raw !== 'object') {
    return structuredClone(DEFAULT_SETTINGS);
  }
  return {
    ...DEFAULT_SETTINGS,
    ...raw,
    qualityGuard: {
      ...DEFAULT_SETTINGS.qualityGuard,
      ...(raw.qualityGuard ?? {}),
      blacklistKeywords: Array.isArray(raw.qualityGuard?.blacklistKeywords)
        ? raw.qualityGuard.blacklistKeywords
        : [...DEFAULT_SETTINGS.qualityGuard.blacklistKeywords],
    },
  };
}

export async function loadSettings(): Promise<VeloceSettings> {
  try {
    const res = await chrome.storage.local.get(STORAGE_KEY);
    return mergeSettings(res[STORAGE_KEY] as Partial<VeloceSettings> | undefined);
  } catch {
    return structuredClone(DEFAULT_SETTINGS);
  }
}

export async function saveSettings(next: VeloceSettings): Promise<void> {
  try {
    await chrome.storage.local.set({ [STORAGE_KEY]: next });
  } catch {
    // Storage unavailable in detached preview contexts
  }
}

export async function patchSettings(partial: Partial<VeloceSettings>): Promise<VeloceSettings> {
  const cur = await loadSettings();
  const merged = mergeSettings({
    ...cur,
    ...partial,
    qualityGuard: partial.qualityGuard
      ? { ...cur.qualityGuard, ...partial.qualityGuard }
      : cur.qualityGuard,
  });
  await saveSettings(merged);
  return merged;
}

export function subscribeSettings(onChange: (settings: VeloceSettings) => void): () => void {
  const listener = (
    changes: { [key: string]: chrome.storage.StorageChange },
    areaName: string,
  ) => {
    if (areaName === 'local' && changes[STORAGE_KEY]) {
      onChange(mergeSettings(changes[STORAGE_KEY].newValue as Partial<VeloceSettings> | undefined));
    }
  };
  try {
    chrome.storage.onChanged.addListener(listener);
  } catch {
    // Ignore outside extension context
  }
  return () => {
    try {
      chrome.storage.onChanged.removeListener(listener);
    } catch {
      // Ignore
    }
  };
}
