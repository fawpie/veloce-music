import { QualityGuard } from './bridge/qualityGuard';
import { YtmBridge } from './bridge/ytmBridge';
import { t } from './i18n';
import { LyricsService } from './lyrics/lyricsService';
import { ListeningStatsStore } from './stats/statsStore';
import { loadSettings, patchSettings, saveSettings, subscribeSettings } from './storage';
import { ColorExtractor } from './theme/colorExtractor';
import { buildPaletteFromCustomHex, buildPaletteFromPreset } from './theme/presets';
import {
  DEFAULT_SETTINGS,
  type SleepTimerState,
  type VelocePalette,
  type VeloceSettings,
} from './types';
import { VeloceShell } from './ui/veloceShell';

function isTypingTarget(el: EventTarget | null): boolean {
  if (!(el instanceof HTMLElement)) return false;
  const tag = el.tagName;
  if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return true;
  if (el.isContentEditable) return true;
  return false;
}

async function bootstrap(): Promise<void> {
  if (document.getElementById('veloce-root')) return;

  let settings: VeloceSettings = await loadSettings();

  const resolveStaticPalette = (s: VeloceSettings): VelocePalette => {
    if (s.colorSource === 'CUSTOM') {
      return buildPaletteFromCustomHex(s.customAccentHex, s.vibrancy, s.surfaceStyle);
    }
    return buildPaletteFromPreset(s.presetId, s.vibrancy, s.surfaceStyle);
  };

  let currentPalette: VelocePalette = resolveStaticPalette(settings);

  const bridge = new YtmBridge();
  const colorExtractor = new ColorExtractor();
  const lyricsService = new LyricsService();
  const qualityGuard = new QualityGuard();
  const statsStore = new ListeningStatsStore();

  let lastTrackId = '';
  let lastArtworkUrl = '';
  let lastVideoSampleAt = 0;
  let lastQueueScrapeAt = 0;
  let sleepState: SleepTimerState = { mode: 'OFF', endTimestamp: 0 };
  let sleepEndTrackId = '';

  const updateDynamicOrPresetPalette = async (artworkUrl: string): Promise<void> => {
    if (settings.colorSource === 'CUSTOM' || settings.colorSource === 'PRESET' || !artworkUrl) {
      currentPalette = resolveStaticPalette(settings);
      shell.applyPalette(currentPalette);
      return;
    }

    const extracted = await colorExtractor.extractFromImageUrl(
      artworkUrl,
      settings.vibrancy,
      settings.surfaceStyle,
    );
    if (extracted) {
      currentPalette = extracted;
      shell.applyPalette(currentPalette);
    } else {
      currentPalette = resolveStaticPalette(settings);
      shell.applyPalette(currentPalette);
    }
  };

  const applyNewSettings = async (next: VeloceSettings, persist = true): Promise<void> => {
    const needsPaletteRefresh =
      next.colorSource !== settings.colorSource ||
      next.presetId !== settings.presetId ||
      next.customAccentHex !== settings.customAccentHex ||
      next.vibrancy !== settings.vibrancy ||
      next.surfaceStyle !== settings.surfaceStyle;

    settings = next;
    if (persist) {
      await saveSettings(next);
    }
    bridge.applyPlaybackRate(settings.playbackRate, settings.preservesPitch);
    shell.applySettings(settings);
    if (needsPaletteRefresh) {
      await updateDynamicOrPresetPalette(lastArtworkUrl);
    }
  };

  const handleStageModeSwitch = (mode: 'SONG' | 'VIDEO') => {
    bridge.requestSongVideoMode(mode);
    void applyNewSettings({ ...settings, stageMode: mode });
  };

  const shell = new VeloceShell(
    settings,
    currentPalette,
    () => bridge.getVideoElement(),
    {
      onToggleVeloceMode: (enabled) => {
        void applyNewSettings({ ...settings, enabled });
      },
      onNavigateTab: (tab) => {
        shell.setActiveTab(tab);
        if (tab === 'home' || tab === 'explore' || tab === 'library') {
          bridge.navigateYtmRoute(tab);
          window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 450);
          window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 1200);
        } else if (tab === 'stats') {
          shell.updateStats(statsStore.getSnapshot());
        }
      },
      onSearchSubmit: (query) => {
        shell.setActiveTab('search');
        bridge.submitSearch(query);
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 650);
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 1500);
      },
      onRefreshFeed: () => {
        shell.updateShelves(bridge.scrapeShelves(true));
      },
      onClickShelfItem: (item) => {
        bridge.triggerItemAction(item);
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 700);
      },
      onSelectGenre: (genre) => {
        shell.showToast(`${t(settings.locale, 'globeSelected')} ${genre.name}`);
        bridge.submitSearch(genre.query);
        shell.setActiveTab('search');
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 750);
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 1650);
      },
      onLaunchGenreBlend: (genres) => {
        const names = genres.map((g) => g.name).join(' + ');
        const query = `${genres.map((g) => g.name).join(' ')} mix`;
        shell.showToast(`${t(settings.locale, 'globeBlendToast')} ${names}`);
        bridge.submitSearch(query);
        shell.setActiveTab('search');
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 750);
        window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 1650);
      },
      onUpdateSettings: (partial) => {
        const merged: VeloceSettings = {
          ...settings,
          ...partial,
          qualityGuard: partial.qualityGuard
            ? { ...settings.qualityGuard, ...partial.qualityGuard }
            : settings.qualityGuard,
        };
        void applyNewSettings(merged);
      },
      onResetDefaults: () => {
        void applyNewSettings({
          ...structuredClone(DEFAULT_SETTINGS),
          onboardingCompleted: true,
        });
      },
      onClearStats: () => {
        void statsStore.clear().then(() => {
          shell.updateStats(statsStore.getSnapshot());
          shell.showToast(t(settings.locale, 'statsClearedToast'));
        });
      },
      onTogglePlay: () => bridge.togglePlayPause(),
      onPrev: () => bridge.previous(),
      onNext: () => bridge.next(),
      onSeekTo: (sec) => bridge.seekTo(sec),
      onScrubDelta: (delta) => {
        const vid = bridge.getVideoElement();
        if (vid && Number.isFinite(vid.currentTime)) {
          bridge.seekTo(vid.currentTime + delta);
        }
      },
      onHoldPause: (paused) => bridge.setPaused(paused),
      onSetVolume: (vol) => bridge.setVolume(vol),
      onToggleMute: () => bridge.toggleMute(),
      onToggleLike: () => bridge.toggleLike(),
      onToggleDislike: () => bridge.toggleDislike(),
      onToggleShuffle: () => bridge.toggleShuffle(),
      onToggleRepeat: () => bridge.toggleRepeat(),
      onPlayQueueItem: (item) => bridge.playQueueItem(item),
      onStageModeChange: (mode) => handleStageModeSwitch(mode),
      onSetSleepTimer: (mode, minutes) => {
        if (mode === 'OFF') {
          sleepState = { mode: 'OFF', endTimestamp: 0 };
          sleepEndTrackId = '';
          shell.updateSleepTimer(sleepState);
          shell.showToast(t(settings.locale, 'sleepClearedToast'));
        } else if (mode === 'END_OF_TRACK') {
          sleepState = { mode: 'END_OF_TRACK', endTimestamp: 0 };
          sleepEndTrackId = lastTrackId;
          shell.updateSleepTimer(sleepState);
          shell.showToast(`${t(settings.locale, 'sleepSetToast')} ${t(settings.locale, 'sleepEndOfTrack')}`);
        } else if (mode === 'MINUTES' && minutes && minutes > 0) {
          sleepState = { mode: 'MINUTES', endTimestamp: Date.now() + minutes * 60_000 };
          sleepEndTrackId = '';
          shell.updateSleepTimer(sleepState);
          shell.showToast(`${t(settings.locale, 'sleepSetToast')} ${minutes}m`);
        }
      },
    },
  );

  shell.mount();

  // Initialize local listening stats
  const initialStats = await statsStore.init((snap) => shell.updateStats(snap));
  shell.updateStats(initialStats);

  // Global keyboard shortcuts when Veloce is active and user is not typing
  window.addEventListener('keydown', (e: KeyboardEvent) => {
    if (!settings.enabled) return;
    if (e.ctrlKey || e.metaKey || e.altKey) return;
    if (isTypingTarget(e.target)) return;
    if (shell.shareModal.getIsOpen() || shell.onboardingModal.getIsOpen()) return;

    if (e.key === ' ') {
      e.preventDefault();
      bridge.togglePlayPause();
    } else if (e.shiftKey && e.key === 'ArrowRight') {
      e.preventDefault();
      bridge.next();
    } else if (e.shiftKey && e.key === 'ArrowLeft') {
      e.preventDefault();
      bridge.previous();
    } else if (e.key === 'f' || e.key === 'F') {
      e.preventDefault();
      shell.fullscreen.toggle();
    } else if (e.key === 'm' || e.key === 'M') {
      e.preventDefault();
      bridge.toggleMute();
    } else if (e.key === 'v' || e.key === 'V') {
      e.preventDefault();
      handleStageModeSwitch(settings.stageMode === 'VIDEO' ? 'SONG' : 'VIDEO');
    } else if (e.key === '/') {
      e.preventDefault();
      if (shell.fullscreen.getIsOpen()) shell.fullscreen.close();
      shell.focusSearch();
    }
  });

  // Sync live updates triggered from the toolbar popup or another tab
  subscribeSettings((external) => {
    void applyNewSettings(external, false);
  });

  // Start observing YouTube Music shelves
  bridge.start((shelves) => {
    shell.updateShelves(shelves);
  });
  shell.updateShelves(bridge.scrapeShelves(true));
  window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 1200);
  window.setTimeout(() => shell.updateShelves(bridge.scrapeShelves(true)), 2800);

  // Main low-overhead playback, stats, sleep timer & ambience heartbeat
  const tick = () => {
    const track = bridge.getTrackState();

    // Maintain playback speed / pitch across track switches
    if (track.title && (Math.abs(settings.playbackRate - 1.0) > 0.01 || !settings.preservesPitch)) {
      bridge.applyPlaybackRate(settings.playbackRate, settings.preservesPitch);
    }

    // Local listening stats tracking (runs in background too)
    statsStore.recordTick(track);

    // Sleep timer evaluation (runs even in background tabs)
    if (sleepState.mode === 'MINUTES' && Date.now() >= sleepState.endTimestamp) {
      sleepState = { mode: 'OFF', endTimestamp: 0 };
      bridge.setPaused(true);
      shell.updateSleepTimer(sleepState);
      shell.showToast(t(settings.locale, 'sleepExpiredToast'));
    } else if (sleepState.mode === 'END_OF_TRACK') {
      if (sleepEndTrackId && track.id && track.id !== sleepEndTrackId) {
        sleepState = { mode: 'OFF', endTimestamp: 0 };
        sleepEndTrackId = '';
        bridge.setPaused(true);
        shell.updateSleepTimer(sleepState);
        shell.showToast(t(settings.locale, 'sleepExpiredToast'));
      } else if (!sleepEndTrackId && track.id) {
        sleepEndTrackId = track.id;
      }
    }

    // Quality Guard runs even if the tab is in the background
    const skipReason = qualityGuard.evaluate(track, settings.qualityGuard);
    if (skipReason) {
      bridge.next();
      shell.setSkipLog(qualityGuard.getLog());
      shell.showToast(`${t(settings.locale, 'qualitySkippedToast')} ${track.title} (${skipReason})`);
      void patchSettings({
        qualityGuard: {
          ...settings.qualityGuard,
          skipCount: settings.qualityGuard.skipCount + 1,
        },
      });
    }

    if (!document.hidden && settings.enabled) {
      shell.updateTrack(track);

      if (track.title && track.id !== lastTrackId) {
        lastTrackId = track.id;
        lastArtworkUrl = track.artworkUrl;
        void updateDynamicOrPresetPalette(track.artworkUrl);

        shell.setLyricsLoading();
        const fallbackYtmLyrics = bridge.scrapeBuiltInLyrics();
        void lyricsService
          .fetchLyrics(track.title, track.artist, track.duration, fallbackYtmLyrics)
          .then((res) => {
            if (lastTrackId === track.id) {
              shell.setLyrics(res);
            }
          });
      } else if (track.artworkUrl && track.artworkUrl !== lastArtworkUrl) {
        lastArtworkUrl = track.artworkUrl;
        void updateDynamicOrPresetPalette(track.artworkUrl);
      }

      const now = performance.now();
      const videoSampleInterval = settings.batterySaver ? 1900 : 850;

      if (
        settings.stageMode === 'VIDEO' &&
        settings.colorSource === 'ALBUM_ART_AUTO' &&
        settings.liveVideoColorExtraction &&
        track.isPlaying &&
        now - lastVideoSampleAt >= videoSampleInterval
      ) {
        lastVideoSampleAt = now;
        const videoEl = bridge.getVideoElement();
        if (videoEl) {
          const vidPalette = colorExtractor.extractFromVideo(
            videoEl,
            settings.vibrancy,
            settings.surfaceStyle,
          );
          if (vidPalette) {
            currentPalette = vidPalette;
            shell.applyPalette(vidPalette);
          }
        }
      }

      if (now - lastQueueScrapeAt >= 2500) {
        lastQueueScrapeAt = now;
        shell.updateQueue(bridge.scrapeQueue());
      }
    }

    const nextDelay = document.hidden ? 900 : track.isPlaying ? (settings.batterySaver ? 260 : 160) : 500;
    window.setTimeout(tick, nextDelay);
  };

  tick();
}

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', () => void bootstrap(), { once: true });
} else {
  void bootstrap();
}
