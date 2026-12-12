export type VeloceLocale = 'auto' | 'tr' | 'en' | 'de' | 'es' | 'fr' | 'ru';
export type ResolvedLocale = 'tr' | 'en' | 'de' | 'es' | 'fr' | 'ru';

export type VelocePresetId =
  | 'GOK_TURKUAZI'
  | 'OBSIDYEN_KEHRIBAR'
  | 'KLASIK_ZUMRUT'
  | 'YAKUT_GECE'
  | 'SAF_AMOLED'
  | 'GECE_LAVANTA'
  | 'BAKIR_GUN_BATIMI'
  | 'KUZEY_BUZU'
  | 'SIBER_PEMBE'
  | 'DERIN_OKYANUS';

export type VeloceSurfaceStyle =
  | 'SOLID_SPOTIFY'
  | 'AMOLED'
  | 'VELVET_MATTE'
  | 'BRUSHED_TITANIUM'
  | 'SOFT_CLAY'
  | 'FROSTED_GLASS'
  | 'ACRYLIC'
  | 'LIQUID_GLASS'
  | 'REAL_LIQUID_GLASS'
  | 'PRISM_GLASS';

export type VeloceGlassLightMode =
  | 'BALANCED'
  | 'LEFT_SHINE'
  | 'TOP_GLOW'
  | 'CENTER_SPOT'
  | 'DUAL_RIM';

export type VeloceCornerStyle = 'SHARP' | 'BALANCED' | 'SOFT';

export type VeloceOutlineStyle = 'ACCENT' | 'GLASS_WHITE' | 'GRADIENT';

export type VeloceSeekBarStyle = 'WITH_THUMB' | 'THUMBLESS';

export type VeloceLyricsFontStyle = 'MODERN' | 'EDITORIAL_SERIF' | 'BOLD_DISPLAY';

export type VeloceLyricsAlign = 'CENTER' | 'START';

export type VeloceVibrancy = 'PASTEL' | 'BALANCED' | 'VIVID';

export type VeloceColorSource = 'ALBUM_ART_AUTO' | 'PRESET' | 'CUSTOM';

export type VeloceSidebarStyle = 'DOCKED' | 'FLOATING';

export type VeloceLikeStyle = 'SPOTIFY_HEART' | 'YTMUSIC_THUMBS';

export type VeloceVisualScene =
  | 'CLASSIC'
  | 'AURORA_MESH'
  | 'COSMIC_STARFIELD'
  | 'CINEMATIC_GRAIN'
  | 'VINYL_TURNTABLE'
  | 'RETRO_CASSETTE'
  | 'LIQUID_LAVA'
  | 'SOUNDWAVE_HORIZON'
  | 'PRISM_RAYS';

export type VeloceCenterTab =
  | 'home'
  | 'explore'
  | 'search'
  | 'library'
  | 'globe'
  | 'stats'
  | 'settings';

export type VeloceSettingsCategory =
  | 'appearance'
  | 'lyrics'
  | 'playback'
  | 'quality'
  | 'shortcuts'
  | 'language';

export type VeloceStageMode = 'SONG' | 'VIDEO';
export type VeloceRightTab = 'STAGE' | 'LYRICS' | 'QUEUE';

export interface QualityGuardConfig {
  enabled: boolean;
  blacklistKeywords: string[];
  minDurationSec: number;
  maxDurationSec: number;
  skipCount: number;
}

export interface VeloceSettings {
  enabled: boolean;
  locale: VeloceLocale;
  colorSource: VeloceColorSource;
  presetId: VelocePresetId;
  customAccentHex: string;
  vibrancy: VeloceVibrancy;
  surfaceStyle: VeloceSurfaceStyle;
  glassLightMode: VeloceGlassLightMode;
  glassOpacity: number;
  cornerStyle: VeloceCornerStyle;
  outlineEnabled: boolean;
  outlineStyle: VeloceOutlineStyle;
  seekBarStyle: VeloceSeekBarStyle;
  seekBarShimmer: boolean;
  sidebarStyle: VeloceSidebarStyle;
  sidebarCollapsed: boolean;
  rightPaneOpen: boolean;
  likeStyle: VeloceLikeStyle;
  visualScene: VeloceVisualScene;
  stageMode: VeloceStageMode;
  liveVideoColorExtraction: boolean;
  karaokeHighlight: boolean;
  lyricsFontStyle: VeloceLyricsFontStyle;
  lyricsAlign: VeloceLyricsAlign;
  lyricsFontScale: number;
  lyricsDepthBlur: boolean;
  playbackRate: number;
  preservesPitch: boolean;
  batterySaver: boolean;
  onboardingCompleted: boolean;
  qualityGuard: QualityGuardConfig;
}

export interface VelocePalette {
  bg: string;
  bgElevated: string;
  card: string;
  cardHover: string;
  accent: string;
  accentSoft: string;
  accentGlow: string;
  secondary: string;
  textPrimary: string;
  textSecondary: string;
  border: string;
  isMonochrome: boolean;
  /** Raw RGB triplets for Canvas shaders & gradients */
  primaryRgb: [number, number, number];
  secondaryRgb: [number, number, number];
  accentRgb: [number, number, number];
}

export interface TrackState {
  id: string;
  title: string;
  artist: string;
  album: string;
  artworkUrl: string;
  currentTime: number;
  duration: number;
  isPlaying: boolean;
  hasVideo: boolean;
  volume: number;
  isMuted: boolean;
  likeStatus: 'NONE' | 'LIKED' | 'DISLIKED';
  shuffle: boolean;
  repeat: 'OFF' | 'ALL' | 'ONE';
}

export interface ShelfItem {
  id: string;
  title: string;
  subtitle: string;
  artworkUrl: string;
  aspect: 'square' | 'wide' | 'circle';
  href: string;
  elementRef: HTMLElement | null;
  playButtonRef: HTMLElement | null;
}

export interface ShelfSection {
  id: string;
  title: string;
  subtitle: string;
  layout: 'grid' | 'row' | 'list';
  items: ShelfItem[];
}

export interface QueueItem {
  index: number;
  title: string;
  artist: string;
  duration: string;
  artworkUrl: string;
  isActive: boolean;
  elementRef: HTMLElement | null;
}

export interface LyricWord {
  text: string;
  startSec: number;
  endSec: number;
}

export interface LyricLine {
  startSec: number;
  endSec: number;
  text: string;
  words: LyricWord[];
}

export interface LyricsResult {
  source: 'lrclib' | 'ytmusic' | 'none';
  synced: boolean;
  lines: LyricLine[];
  plainText: string;
}

export interface QualitySkipEntry {
  timestamp: number;
  title: string;
  artist: string;
  reason: string;
}

export interface SleepTimerState {
  mode: 'OFF' | 'MINUTES' | 'END_OF_TRACK';
  endTimestamp: number;
}

export const DEFAULT_SETTINGS: VeloceSettings = {
  enabled: true,
  locale: 'auto',
  colorSource: 'ALBUM_ART_AUTO',
  presetId: 'GOK_TURKUAZI',
  customAccentHex: '#2DD4BF',
  vibrancy: 'BALANCED',
  surfaceStyle: 'LIQUID_GLASS',
  glassLightMode: 'BALANCED',
  glassOpacity: 0.56,
  cornerStyle: 'BALANCED',
  outlineEnabled: true,
  outlineStyle: 'GLASS_WHITE',
  seekBarStyle: 'WITH_THUMB',
  seekBarShimmer: true,
  sidebarStyle: 'FLOATING',
  sidebarCollapsed: false,
  rightPaneOpen: true,
  likeStyle: 'SPOTIFY_HEART',
  visualScene: 'AURORA_MESH',
  stageMode: 'SONG',
  liveVideoColorExtraction: true,
  karaokeHighlight: true,
  lyricsFontStyle: 'MODERN',
  lyricsAlign: 'START',
  lyricsFontScale: 1.0,
  lyricsDepthBlur: true,
  playbackRate: 1.0,
  preservesPitch: true,
  batterySaver: false,
  onboardingCompleted: false,
  qualityGuard: {
    enabled: false,
    blacklistKeywords: [
      'sped up',
      'nightcore',
      '8d audio',
      'slowed',
      'reverb',
      'bass boosted',
      'tiktok version',
      'chipmunk',
    ],
    minDurationSec: 45,
    maxDurationSec: 600,
    skipCount: 0,
  },
};
