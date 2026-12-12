import type {
  VeloceCornerStyle,
  VeloceGlassLightMode,
  VeloceOutlineStyle,
  VelocePalette,
  VelocePresetId,
  VeloceSettings,
  VeloceSurfaceStyle,
  VeloceVibrancy,
  VeloceVisualScene,
} from '../types';

export interface PresetSpec {
  id: VelocePresetId;
  bg: string;
  card: string;
  accent: string;
  secondary: string;
}

export const VELOCE_PRESETS: PresetSpec[] = [
  { id: 'GOK_TURKUAZI', bg: '#090C10', card: '#141A22', accent: '#2DD4BF', secondary: '#38BDF8' },
  { id: 'OBSIDYEN_KEHRIBAR', bg: '#0B0B0D', card: '#17161A', accent: '#F59E0B', secondary: '#F97316' },
  { id: 'KLASIK_ZUMRUT', bg: '#0E0E10', card: '#18181B', accent: '#1ED760', secondary: '#10B981' },
  { id: 'YAKUT_GECE', bg: '#0A0A0C', card: '#16161A', accent: '#FF2E54', secondary: '#FB7185' },
  { id: 'SAF_AMOLED', bg: '#000000', card: '#121214', accent: '#F8FAFC', secondary: '#CBD5E1' },
  { id: 'GECE_LAVANTA', bg: '#0A0812', card: '#161324', accent: '#C084FC', secondary: '#818CF8' },
  { id: 'BAKIR_GUN_BATIMI', bg: '#100A08', card: '#1E1512', accent: '#FB923C', secondary: '#F43F5E' },
  { id: 'KUZEY_BUZU', bg: '#070C12', card: '#121C28', accent: '#38BDF8', secondary: '#60A5FA' },
  { id: 'SIBER_PEMBE', bg: '#0E0810', card: '#1B1220', accent: '#F472B6', secondary: '#A855F7' },
  { id: 'DERIN_OKYANUS', bg: '#060E12', card: '#0F1E26', accent: '#22D3EE', secondary: '#0EA5E9' },
];

export const VELOCE_SURFACES: VeloceSurfaceStyle[] = [
  'SOLID_SPOTIFY',
  'AMOLED',
  'VELVET_MATTE',
  'BRUSHED_TITANIUM',
  'SOFT_CLAY',
  'FROSTED_GLASS',
  'ACRYLIC',
  'LIQUID_GLASS',
  'REAL_LIQUID_GLASS',
  'PRISM_GLASS',
];

export const VELOCE_GLASS_LIGHT_SURFACES: ReadonlySet<VeloceSurfaceStyle> = new Set([
  'LIQUID_GLASS',
  'REAL_LIQUID_GLASS',
  'PRISM_GLASS',
]);

export const VELOCE_TRANSLUCENT_SURFACES: ReadonlySet<VeloceSurfaceStyle> = new Set([
  'FROSTED_GLASS',
  'ACRYLIC',
  'LIQUID_GLASS',
  'REAL_LIQUID_GLASS',
  'PRISM_GLASS',
]);

export const VELOCE_GLASS_LIGHT_MODES: VeloceGlassLightMode[] = [
  'BALANCED',
  'LEFT_SHINE',
  'TOP_GLOW',
  'CENTER_SPOT',
  'DUAL_RIM',
];

export const VELOCE_CORNER_STYLES: VeloceCornerStyle[] = ['SHARP', 'BALANCED', 'SOFT'];

export const VELOCE_OUTLINE_STYLES: VeloceOutlineStyle[] = ['ACCENT', 'GLASS_WHITE', 'GRADIENT'];

export const VELOCE_SCENES: VeloceVisualScene[] = [
  'CLASSIC',
  'AURORA_MESH',
  'COSMIC_STARFIELD',
  'CINEMATIC_GRAIN',
  'VINYL_TURNTABLE',
  'RETRO_CASSETTE',
  'LIQUID_LAVA',
  'SOUNDWAVE_HORIZON',
  'PRISM_RAYS',
];

export function hexToRgb(hex: string): [number, number, number] {
  const clean = hex.replace('#', '').trim();
  const valid = /^[0-9a-fA-F]{6}$/.test(clean) ? clean : '2DD4BF';
  const n = parseInt(valid, 16);
  return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
}

export function rgbToHex(r: number, g: number, b: number): string {
  const clamp = (v: number) => Math.max(0, Math.min(255, Math.round(v)));
  return (
    '#' +
    ((1 << 24) + (clamp(r) << 16) + (clamp(g) << 8) + clamp(b))
      .toString(16)
      .slice(1)
      .toUpperCase()
  );
}

export function rgbToHsl(r: number, g: number, b: number): [number, number, number] {
  const rn = r / 255;
  const gn = g / 255;
  const bn = b / 255;
  const max = Math.max(rn, gn, bn);
  const min = Math.min(rn, gn, bn);
  const l = (max + min) / 2;
  let h = 0;
  let s = 0;
  if (max !== min) {
    const d = max - min;
    s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
    if (max === rn) h = ((gn - bn) / d + (gn < bn ? 6 : 0)) / 6;
    else if (max === gn) h = ((bn - rn) / d + 2) / 6;
    else h = ((rn - gn) / d + 4) / 6;
  }
  return [h, s, l];
}

export function hslToRgb(h: number, s: number, l: number): [number, number, number] {
  if (s <= 0.001) {
    const v = Math.round(l * 255);
    return [v, v, v];
  }
  const q = l < 0.5 ? l * (1 + s) : l + s - l * s;
  const p = 2 * l - q;
  const hue2rgb = (t: number) => {
    let tt = t;
    if (tt < 0) tt += 1;
    if (tt > 1) tt -= 1;
    if (tt < 1 / 6) return p + (q - p) * 6 * tt;
    if (tt < 1 / 2) return q;
    if (tt < 2 / 3) return p + (q - p) * (2 / 3 - tt) * 6;
    return p;
  };
  return [
    Math.round(hue2rgb(h + 1 / 3) * 255),
    Math.round(hue2rgb(h) * 255),
    Math.round(hue2rgb(h - 1 / 3) * 255),
  ];
}

export function applyVibrancyRgb(
  rgb: [number, number, number],
  vibrancy: VeloceVibrancy,
  isMonochrome: boolean,
): [number, number, number] {
  if (isMonochrome) return rgb;
  const [h, s, l] = rgbToHsl(rgb[0], rgb[1], rgb[2]);
  if (vibrancy === 'PASTEL') {
    return hslToRgb(h, Math.max(0.15, s * 0.62), Math.min(0.78, Math.max(0.54, l * 1.12)));
  }
  if (vibrancy === 'VIVID') {
    return hslToRgb(h, Math.min(1, s * 1.32 + 0.08), Math.min(0.66, Math.max(0.46, l)));
  }
  return hslToRgb(h, Math.min(0.92, Math.max(0.32, s)), Math.min(0.68, Math.max(0.45, l)));
}

export function buildMonochromePalette(surface: VeloceSurfaceStyle): VelocePalette {
  const isAmoled = surface === 'AMOLED';
  const bg = isAmoled ? '#000000' : '#0B0C0F';
  const bgElevated = isAmoled ? '#0A0B0D' : '#13151A';
  const card = isAmoled ? '#111216' : '#1A1D24';
  const cardHover = isAmoled ? '#1A1C22' : '#232730';
  const accentRgb: [number, number, number] = [226, 232, 240];
  const primaryRgb: [number, number, number] = [148, 156, 168];
  const secondaryRgb: [number, number, number] = [94, 102, 114];

  return {
    bg,
    bgElevated,
    card,
    cardHover,
    accent: '#E2E8F0',
    accentSoft: 'rgba(226, 232, 240, 0.16)',
    accentGlow: 'rgba(226, 232, 240, 0.34)',
    secondary: '#94A3B8',
    textPrimary: '#FFFFFF',
    textSecondary: '#A8B0BC',
    border: 'rgba(255, 255, 255, 0.12)',
    isMonochrome: true,
    primaryRgb,
    secondaryRgb,
    accentRgb,
  };
}

export function buildPaletteFromPreset(
  presetId: VelocePresetId,
  vibrancy: VeloceVibrancy,
  surface: VeloceSurfaceStyle,
): VelocePalette {
  const spec = VELOCE_PRESETS.find((p) => p.id === presetId) ?? VELOCE_PRESETS[0];
  const isMonoPreset = spec.id === 'SAF_AMOLED';
  if (isMonoPreset) {
    return buildMonochromePalette(surface === 'SOLID_SPOTIFY' ? 'AMOLED' : surface);
  }

  const rawAccent = hexToRgb(spec.accent);
  const rawSecondary = hexToRgb(spec.secondary);
  const accentRgb = applyVibrancyRgb(rawAccent, vibrancy, false);
  const secondaryRgb = applyVibrancyRgb(rawSecondary, vibrancy, false);
  const [ah, as] = rgbToHsl(accentRgb[0], accentRgb[1], accentRgb[2]);

  const isAmoled = surface === 'AMOLED';
  const bgRgb = isAmoled ? ([0, 0, 0] as [number, number, number]) : hexToRgb(spec.bg);
  const cardRgb = isAmoled
    ? hslToRgb(ah, Math.min(0.18, as * 0.25), 0.065)
    : hexToRgb(spec.card);
  const elevRgb = isAmoled
    ? hslToRgb(ah, Math.min(0.16, as * 0.2), 0.04)
    : hslToRgb(ah, Math.min(0.24, as * 0.3), 0.085);
  const hoverRgb = hslToRgb(ah, Math.min(0.26, as * 0.32), isAmoled ? 0.12 : 0.155);

  return {
    bg: rgbToHex(bgRgb[0], bgRgb[1], bgRgb[2]),
    bgElevated: rgbToHex(elevRgb[0], elevRgb[1], elevRgb[2]),
    card: rgbToHex(cardRgb[0], cardRgb[1], cardRgb[2]),
    cardHover: rgbToHex(hoverRgb[0], hoverRgb[1], hoverRgb[2]),
    accent: rgbToHex(accentRgb[0], accentRgb[1], accentRgb[2]),
    accentSoft: `rgba(${accentRgb[0]}, ${accentRgb[1]}, ${accentRgb[2]}, 0.18)`,
    accentGlow: `rgba(${accentRgb[0]}, ${accentRgb[1]}, ${accentRgb[2]}, 0.38)`,
    secondary: rgbToHex(secondaryRgb[0], secondaryRgb[1], secondaryRgb[2]),
    textPrimary: '#FFFFFF',
    textSecondary: '#A8B3C4',
    border: `rgba(${accentRgb[0]}, ${accentRgb[1]}, ${accentRgb[2]}, 0.18)`,
    isMonochrome: false,
    primaryRgb: accentRgb,
    secondaryRgb,
    accentRgb,
  };
}

export function buildPaletteFromCustomHex(
  customHex: string,
  vibrancy: VeloceVibrancy,
  surface: VeloceSurfaceStyle,
): VelocePalette {
  const rgb = hexToRgb(customHex);
  const [h, s, l] = rgbToHsl(rgb[0], rgb[1], rgb[2]);
  if (s < 0.06) {
    return buildMonochromePalette(surface);
  }
  const secondaryHue = (h + 0.09) % 1;
  const secondaryRgb = hslToRgb(secondaryHue, Math.min(0.95, s * 0.95), Math.min(0.68, Math.max(0.45, l)));
  return buildPaletteFromRgb(rgb, secondaryRgb, false, vibrancy, surface);
}

export function buildPaletteFromRgb(
  dominantRgb: [number, number, number],
  secondaryRawRgb: [number, number, number],
  isMonochrome: boolean,
  vibrancy: VeloceVibrancy,
  surface: VeloceSurfaceStyle,
): VelocePalette {
  if (isMonochrome) {
    return buildMonochromePalette(surface);
  }

  const accentRgb = applyVibrancyRgb(dominantRgb, vibrancy, false);
  const secondaryRgb = applyVibrancyRgb(secondaryRawRgb, vibrancy, false);
  const [h, s] = rgbToHsl(accentRgb[0], accentRgb[1], accentRgb[2]);

  const isAmoled = surface === 'AMOLED';
  const bgRgb = isAmoled ? ([0, 0, 0] as [number, number, number]) : hslToRgb(h, Math.min(0.32, s * 0.42), 0.055);
  const elevRgb = isAmoled ? hslToRgb(h, Math.min(0.2, s * 0.25), 0.045) : hslToRgb(h, Math.min(0.30, s * 0.38), 0.09);
  const cardRgb = hslToRgb(h, Math.min(0.28, s * 0.36), isAmoled ? 0.075 : 0.12);
  const hoverRgb = hslToRgb(h, Math.min(0.30, s * 0.40), isAmoled ? 0.12 : 0.165);

  return {
    bg: rgbToHex(bgRgb[0], bgRgb[1], bgRgb[2]),
    bgElevated: rgbToHex(elevRgb[0], elevRgb[1], elevRgb[2]),
    card: rgbToHex(cardRgb[0], cardRgb[1], cardRgb[2]),
    cardHover: rgbToHex(hoverRgb[0], hoverRgb[1], hoverRgb[2]),
    accent: rgbToHex(accentRgb[0], accentRgb[1], accentRgb[2]),
    accentSoft: `rgba(${accentRgb[0]}, ${accentRgb[1]}, ${accentRgb[2]}, 0.19)`,
    accentGlow: `rgba(${accentRgb[0]}, ${accentRgb[1]}, ${accentRgb[2]}, 0.40)`,
    secondary: rgbToHex(secondaryRgb[0], secondaryRgb[1], secondaryRgb[2]),
    textPrimary: '#FFFFFF',
    textSecondary: '#AEB7C6',
    border: `rgba(${accentRgb[0]}, ${accentRgb[1]}, ${accentRgb[2]}, 0.20)`,
    isMonochrome: false,
    primaryRgb: accentRgb,
    secondaryRgb,
    accentRgb,
  };
}

export function applyPaletteToRoot(
  root: HTMLElement,
  palette: VelocePalette,
  surface: VeloceSurfaceStyle,
): void {
  const s = root.style;
  s.setProperty('--v-bg', palette.bg);
  s.setProperty('--v-bg-elevated', palette.bgElevated);
  s.setProperty('--v-card', palette.card);
  s.setProperty('--v-card-hover', palette.cardHover);
  s.setProperty('--v-accent', palette.accent);
  s.setProperty('--v-accent-soft', palette.accentSoft);
  s.setProperty('--v-accent-glow', palette.accentGlow);
  s.setProperty('--v-secondary', palette.secondary);
  s.setProperty('--v-text', palette.textPrimary);
  s.setProperty('--v-text-muted', palette.textSecondary);
  s.setProperty('--v-border', palette.border);
  s.setProperty('--v-accent-rgb', palette.accentRgb.join(', '));
  s.setProperty('--v-secondary-rgb', palette.secondaryRgb.join(', '));
  root.dataset.surface = surface;
  root.dataset.mono = palette.isMonochrome ? '1' : '0';
}

export function applyVisualSettingsToRoot(root: HTMLElement, settings: VeloceSettings): void {
  const s = root.style;
  root.dataset.surface = settings.surfaceStyle;
  root.dataset.glassLight = settings.glassLightMode;
  root.dataset.corner = settings.cornerStyle;
  root.dataset.outline = settings.outlineEnabled ? settings.outlineStyle : 'OFF';
  root.dataset.seekbar = settings.seekBarStyle;
  root.dataset.shimmer = settings.seekBarShimmer ? '1' : '0';
  root.dataset.lyricsFont = settings.lyricsFontStyle;
  root.dataset.lyricsAlign = settings.lyricsAlign;
  root.dataset.lyricsBlur = settings.lyricsDepthBlur ? '1' : '0';
  root.dataset.batterySaver = settings.batterySaver ? '1' : '0';

  const glassAlpha = Math.max(0.2, Math.min(0.85, settings.glassOpacity));
  s.setProperty('--v-glass-alpha', glassAlpha.toFixed(2));
  s.setProperty('--v-lyrics-scale', settings.lyricsFontScale.toFixed(2));

  const radiusMap: Record<VeloceCornerStyle, [string, string, string]> = {
    SHARP: ['8px', '6px', '12px'],
    BALANCED: ['16px', '12px', '22px'],
    SOFT: ['24px', '18px', '30px'],
  };
  const [rMed, rSm, rLg] = radiusMap[settings.cornerStyle] ?? radiusMap.BALANCED;
  s.setProperty('--v-radius', rMed);
  s.setProperty('--v-radius-sm', rSm);
  s.setProperty('--v-radius-lg', rLg);
}
