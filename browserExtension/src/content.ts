import { QualityGuard } from './bridge/qualityGuard';
import { YtmBridge } from './bridge/ytmBridge';
import { t } from './i18n';
import { LyricsService } from './lyrics/lyricsService';
import { loadSettings, patchSettings, saveSettings, subscribeSettings } from './storage';
import { ColorExtractor } from './theme/colorExtractor';
import { buildPaletteFromPreset } from './theme/presets';
import { DEFAULT_SETTINGS, type VelocePalette, type VeloceSettings } from './types';
import { VeloceShell } from './ui/veloceShell';

async function bootstrap(): Promise<void> {
  if (document.getElementById('veloce-root')) return;

  let settings: VeloceSettings = await loadSettings();
  let currentPalette: VelocePalette = buildPaletteFromPreset(
    settings.presetId,
    settings.vibrancy,
    settings.surfaceStyle,
  );

  const bridge = new YtmBridge();
  const colorExtractor = new ColorExtractor();
  const lyricsService = new LyricsService();
  const qualityGuard = new QualityGuard();

  let lastTrackId = '';
  let lastArtworkUrl = '';
  let lastVideoSampleAt = 0;
  let lastQueueScrapeAt = 0;

  const updateDynamicOrPresetPalette = async (artworkUrl: string): Promise<void> => {
    if (settings.colorSource === 'PRESET' || !artworkUrl) {
      currentPalette = buildPaletteFromPreset(
        settings.presetId,
        settings.vibrancy,
        settings.surfaceStyle,
      );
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
      currentPalette = buildPaletteFromPreset(
        settings.presetId,
        settings.vibrancy,
        settings.surfaceStyle,
      );
      shell.applyPalette(currentPalette);
    }
  };

  const applyNewSettings = async (next: VeloceSettings, persist = true): Promise<void> => {
    const needsPaletteRefresh =
      next.colorSource !== settings.colorSource ||
      next.presetId !== settings.presetId ||
      next.vibrancy !== settings.vibrancy ||
      next.surfaceStyle !== settings.surfaceStyle;

    settings = next;
    if (persist) {
      await saveSettings(next);
    }
    shell.applySettings(settings);
    if (needsPaletteRefresh) {
      await updateDynamicOrPresetPalette(lastArtworkUrl);
    }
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
        void applyNewSettings(structuredClone(DEFAULT_SETTINGS));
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
      onStageModeChange: (mode) => {
        bridge.requestSongVideoMode(mode);
        void applyNewSettings({ ...settings, stageMode: mode });
      },
    },
  );

  shell.mount();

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

  // Main low-overhead playback & ambience heartbeat
  const tick = () => {
    const track = bridge.getTrackState();

    // Quality Guard runs even if the tab is in the background so unwanted radio tracks skip automatically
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

      // Handle track change -> fetch synced lyrics + cover color palette + queue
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

      // Live real-time video frame color extraction when watching music video
      if (
        settings.stageMode === 'VIDEO' &&
        settings.colorSource === 'ALBUM_ART_AUTO' &&
        settings.liveVideoColorExtraction &&
        track.isPlaying &&
        now - lastVideoSampleAt >= 850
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

      // Periodically sync queue list
      if (now - lastQueueScrapeAt >= 2500) {
        lastQueueScrapeAt = now;
        shell.updateQueue(bridge.scrapeQueue());
      }
    }

    const nextDelay = document.hidden ? 900 : track.isPlaying ? 160 : 500;
    window.setTimeout(tick, nextDelay);
  };

  tick();
}

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', () => void bootstrap(), { once: true });
} else {
  void bootstrap();
}
