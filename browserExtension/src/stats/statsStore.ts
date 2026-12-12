import type { TrackState } from '../types';

const STATS_STORAGE_KEY = 'veloce_stats_v1';

export interface TrackStatEntry {
  id: string;
  title: string;
  artist: string;
  artworkUrl: string;
  playCount: number;
  listenSec: number;
  lastPlayedAt: number;
}

export interface ArtistStatEntry {
  name: string;
  playCount: number;
  listenSec: number;
  lastPlayedAt: number;
}

export interface RecentPlayEntry {
  id: string;
  title: string;
  artist: string;
  artworkUrl: string;
  playedAt: number;
}

export interface ListeningStatsSnapshot {
  totalListenSec: number;
  totalPlays: number;
  tracks: Record<string, TrackStatEntry>;
  artists: Record<string, ArtistStatEntry>;
  recent: RecentPlayEntry[];
}

function emptyStats(): ListeningStatsSnapshot {
  return {
    totalListenSec: 0,
    totalPlays: 0,
    tracks: {},
    artists: {},
    recent: [],
  };
}

export class ListeningStatsStore {
  private data: ListeningStatsSnapshot = emptyStats();
  private activeTrackId = '';
  private activeTrackCounted = false;
  private activeTrackElapsedSec = 0;
  private lastTickMs = 0;
  private dirtySec = 0;
  private onChange: ((snapshot: ListeningStatsSnapshot) => void) | null = null;

  async init(onChange?: (snapshot: ListeningStatsSnapshot) => void): Promise<ListeningStatsSnapshot> {
    this.onChange = onChange ?? null;
    try {
      const res = await chrome.storage.local.get(STATS_STORAGE_KEY);
      const raw = res[STATS_STORAGE_KEY] as Partial<ListeningStatsSnapshot> | undefined;
      if (raw && typeof raw === 'object') {
        this.data = {
          totalListenSec: typeof raw.totalListenSec === 'number' ? raw.totalListenSec : 0,
          totalPlays: typeof raw.totalPlays === 'number' ? raw.totalPlays : 0,
          tracks: raw.tracks && typeof raw.tracks === 'object' ? raw.tracks : {},
          artists: raw.artists && typeof raw.artists === 'object' ? raw.artists : {},
          recent: Array.isArray(raw.recent) ? raw.recent : [],
        };
      }
    } catch {
      this.data = emptyStats();
    }
    return this.getSnapshot();
  }

  getSnapshot(): ListeningStatsSnapshot {
    return this.data;
  }

  getTopTracks(limit = 12): TrackStatEntry[] {
    return Object.values(this.data.tracks)
      .sort((a, b) => b.listenSec - a.listenSec || b.playCount - a.playCount)
      .slice(0, limit);
  }

  getTopArtists(limit = 10): ArtistStatEntry[] {
    return Object.values(this.data.artists)
      .sort((a, b) => b.listenSec - a.listenSec || b.playCount - a.playCount)
      .slice(0, limit);
  }

  recordTick(track: TrackState): void {
    const now = performance.now();
    if (!track.title || !track.isPlaying) {
      this.lastTickMs = now;
      return;
    }

    const dtSec =
      this.lastTickMs > 0 ? Math.max(0, Math.min(2.5, (now - this.lastTickMs) / 1000)) : 0;
    this.lastTickMs = now;

    if (track.id !== this.activeTrackId) {
      this.activeTrackId = track.id;
      this.activeTrackCounted = false;
      this.activeTrackElapsedSec = 0;
    }

    if (dtSec <= 0) return;

    this.activeTrackElapsedSec += dtSec;
    this.data.totalListenSec += dtSec;
    this.dirtySec += dtSec;

    const nowTs = Date.now();
    const primaryArtist = (track.artist.split(',')[0] || track.artist || 'Unknown Artist').trim();
    const artistKey = primaryArtist.toLowerCase();

    let trackEntry = this.data.tracks[track.id];
    if (!trackEntry) {
      trackEntry = {
        id: track.id,
        title: track.title,
        artist: track.artist || primaryArtist,
        artworkUrl: track.artworkUrl,
        playCount: 0,
        listenSec: 0,
        lastPlayedAt: nowTs,
      };
      this.data.tracks[track.id] = trackEntry;
    }
    trackEntry.listenSec += dtSec;
    trackEntry.lastPlayedAt = nowTs;
    if (track.artworkUrl) trackEntry.artworkUrl = track.artworkUrl;

    let artistEntry = this.data.artists[artistKey];
    if (!artistEntry) {
      artistEntry = {
        name: primaryArtist,
        playCount: 0,
        listenSec: 0,
        lastPlayedAt: nowTs,
      };
      this.data.artists[artistKey] = artistEntry;
    }
    artistEntry.listenSec += dtSec;
    artistEntry.lastPlayedAt = nowTs;

    // Count as a play once user listens for at least 8 seconds of the track
    if (!this.activeTrackCounted && this.activeTrackElapsedSec >= 8) {
      this.activeTrackCounted = true;
      this.data.totalPlays += 1;
      trackEntry.playCount += 1;
      artistEntry.playCount += 1;

      this.data.recent.unshift({
        id: track.id,
        title: track.title,
        artist: track.artist || primaryArtist,
        artworkUrl: track.artworkUrl,
        playedAt: nowTs,
      });
      if (this.data.recent.length > 30) {
        this.data.recent.length = 30;
      }
      this.pruneIfNeeded();
      void this.persist();
      this.onChange?.(this.data);
      this.dirtySec = 0;
      return;
    }

    if (this.dirtySec >= 10) {
      this.dirtySec = 0;
      void this.persist();
      this.onChange?.(this.data);
    }
  }

  private pruneIfNeeded(): void {
    const trackKeys = Object.keys(this.data.tracks);
    if (trackKeys.length > 250) {
      const sorted = Object.values(this.data.tracks).sort(
        (a, b) => b.listenSec - a.listenSec || b.lastPlayedAt - a.lastPlayedAt,
      );
      this.data.tracks = {};
      for (const item of sorted.slice(0, 200)) {
        this.data.tracks[item.id] = item;
      }
    }
    const artistKeys = Object.keys(this.data.artists);
    if (artistKeys.length > 150) {
      const sorted = Object.values(this.data.artists).sort(
        (a, b) => b.listenSec - a.listenSec || b.lastPlayedAt - a.lastPlayedAt,
      );
      this.data.artists = {};
      for (const item of sorted.slice(0, 120)) {
        this.data.artists[item.name.toLowerCase()] = item;
      }
    }
  }

  async clear(): Promise<void> {
    this.data = emptyStats();
    this.activeTrackCounted = false;
    this.activeTrackElapsedSec = 0;
    this.dirtySec = 0;
    await this.persist();
    this.onChange?.(this.data);
  }

  private async persist(): Promise<void> {
    try {
      await chrome.storage.local.set({ [STATS_STORAGE_KEY]: this.data });
    } catch {
      // Ignore outside extension context
    }
  }
}
