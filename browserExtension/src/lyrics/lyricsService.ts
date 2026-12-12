import type { LyricLine, LyricWord, LyricsResult } from '../types';

const CACHE_LIMIT = 50;

const LRC_LINE_RE = /\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?\]/g;
const WORD_TAG_RE = /<(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?>\s*([^<]+)/g;

function toSeconds(minStr: string, secStr: string, fracStr?: string): number {
  const min = parseInt(minStr, 10);
  const sec = parseInt(secStr, 10);
  if (!fracStr) return min * 60 + sec;
  const padded = fracStr.length === 2 ? `${fracStr}0` : fracStr.length === 1 ? `${fracStr}00` : fracStr.slice(0, 3);
  return min * 60 + sec + parseInt(padded, 10) / 1000;
}

function buildWordsForLine(rawBody: string, startSec: number, endSec: number): LyricWord[] {
  const wordMatches = [...rawBody.matchAll(WORD_TAG_RE)];
  if (wordMatches.length > 0) {
    const words: LyricWord[] = [];
    for (let i = 0; i < wordMatches.length; i++) {
      const m = wordMatches[i];
      const wStart = toSeconds(m[1], m[2], m[3]);
      const nextStart =
        i + 1 < wordMatches.length
          ? toSeconds(wordMatches[i + 1][1], wordMatches[i + 1][2], wordMatches[i + 1][3])
          : endSec;
      const text = m[4].trim();
      if (!text) continue;
      words.push({
        text,
        startSec: wStart,
        endSec: Math.max(wStart + 0.12, nextStart),
      });
    }
    if (words.length > 0) return words;
  }

  // Smooth proportional word-by-word interpolation weighted by syllable/character length
  const tokens = rawBody.trim().split(/\s+/).filter(Boolean);
  if (tokens.length === 0) return [];
  const span = Math.max(0.4, endSec - startSec);
  const weights = tokens.map((w) => Math.max(2, w.length + 0.8));
  const totalW = weights.reduce((a, b) => a + b, 0);
  let cursor = startSec;
  return tokens.map((text, idx) => {
    const dur = (weights[idx] / totalW) * span;
    const wStart = cursor;
    cursor += dur;
    return {
      text,
      startSec: wStart,
      endSec: cursor,
    };
  });
}

export function parseLrc(lrc: string, fallbackDuration = 240): LyricLine[] {
  const rawEntries: { startSec: number; rawBody: string }[] = [];
  for (const rawLine of lrc.split(/\r?\n/)) {
    const matches = [...rawLine.matchAll(LRC_LINE_RE)];
    if (matches.length === 0) continue;
    const body = rawLine.replace(LRC_LINE_RE, '').trim();
    if (!body) continue;
    // Strip common metadata headers
    if (/^(ti|ar|al|by|offset|length|re|ve):/i.test(body)) continue;
    for (const m of matches) {
      rawEntries.push({
        startSec: toSeconds(m[1], m[2], m[3]),
        rawBody: body,
      });
    }
  }

  rawEntries.sort((a, b) => a.startSec - b.startSec);

  return rawEntries.map((entry, idx) => {
    const nextStart = idx + 1 < rawEntries.length ? rawEntries[idx + 1].startSec : Math.min(entry.startSec + 5.5, fallbackDuration);
    const endSec = Math.max(entry.startSec + 0.6, Math.min(nextStart, entry.startSec + 10));
    const cleanText = entry.rawBody.replace(/<\d{1,2}:\d{2}(?:[.:]\d{1,3})?>/g, '').replace(/\s+/g, ' ').trim();
    return {
      startSec: entry.startSec,
      endSec,
      text: cleanText,
      words: buildWordsForLine(entry.rawBody, entry.startSec, endSec),
    };
  });
}

function cleanTrackQuery(title: string): string {
  return title
    .replace(/\s*\((Official\s*(Music\s*)?Video|Official\s*Audio|Lyric\s*Video|Audio|HD|4K|Visualizer)\)/gi, '')
    .replace(/\s*\[(Official\s*(Music\s*)?Video|Official\s*Audio|Lyrics?|HD|4K)\]/gi, '')
    .replace(/\s+feat\.?\s+.*/i, '')
    .trim();
}

export class LyricsService {
  private cache = new Map<string, LyricsResult>();

  private putCache(key: string, val: LyricsResult): void {
    if (this.cache.size >= CACHE_LIMIT) {
      const oldest = this.cache.keys().next().value;
      if (oldest) this.cache.delete(oldest);
    }
    this.cache.set(key, val);
  }

  async fetchLyrics(
    title: string,
    artist: string,
    durationSec: number,
    ytmFallbackText: string,
  ): Promise<LyricsResult> {
    const cleanTitle = cleanTrackQuery(title);
    const cleanArtist = artist.split(',')[0]?.trim() ?? '';
    const cacheKey = `${cleanTitle.toLowerCase()}::${cleanArtist.toLowerCase()}`;

    const cached = this.cache.get(cacheKey);
    if (cached && (cached.source !== 'none' || !ytmFallbackText)) {
      return cached;
    }

    if (cleanTitle) {
      const lrclib = await this.queryLrclib(cleanTitle, cleanArtist, durationSec);
      if (lrclib) {
        this.putCache(cacheKey, lrclib);
        return lrclib;
      }
    }

    if (ytmFallbackText.trim().length > 20) {
      const plainLines = ytmFallbackText
        .split(/\r?\n/)
        .map((l) => l.trim())
        .filter(Boolean);
      const result: LyricsResult = {
        source: 'ytmusic',
        synced: false,
        lines: plainLines.map((text, idx) => ({
          startSec: idx * 3,
          endSec: (idx + 1) * 3,
          text,
          words: [],
        })),
        plainText: ytmFallbackText,
      };
      this.putCache(cacheKey, result);
      return result;
    }

    const empty: LyricsResult = {
      source: 'none',
      synced: false,
      lines: [],
      plainText: '',
    };
    this.putCache(cacheKey, empty);
    return empty;
  }

  private async queryLrclib(
    trackName: string,
    artistName: string,
    durationSec: number,
  ): Promise<LyricsResult | null> {
    const params = new URLSearchParams({ track_name: trackName });
    if (artistName) params.set('artist_name', artistName);
    if (durationSec > 10) params.set('duration', String(Math.round(durationSec)));
    const url = `https://lrclib.net/api/get?${params.toString()}`;

    let data: { syncedLyrics?: string; plainLyrics?: string } | null = null;

    // Prefer background proxy so page CSP never blocks lrclib.net
    try {
      const bgRes = await chrome.runtime.sendMessage({ type: 'FETCH_JSON', url });
      if (bgRes && bgRes.ok && bgRes.data) {
        data = bgRes.data as { syncedLyrics?: string; plainLyrics?: string };
      }
    } catch {
      // Fallback to direct fetch
    }

    if (!data) {
      try {
        const res = await fetch(url, {
          headers: { Accept: 'application/json' },
        });
        if (res.ok) {
          data = (await res.json()) as { syncedLyrics?: string; plainLyrics?: string };
        }
      } catch {
        data = null;
      }
    }

    if (!data) return null;

    if (data.syncedLyrics && data.syncedLyrics.trim().length > 0) {
      const lines = parseLrc(data.syncedLyrics, durationSec > 0 ? durationSec : 240);
      if (lines.length > 0) {
        return {
          source: 'lrclib',
          synced: true,
          lines,
          plainText: data.plainLyrics ?? lines.map((l) => l.text).join('\n'),
        };
      }
    }

    if (data.plainLyrics && data.plainLyrics.trim().length > 0) {
      const plainLines = data.plainLyrics
        .split(/\r?\n/)
        .map((l) => l.trim())
        .filter(Boolean);
      return {
        source: 'lrclib',
        synced: false,
        lines: plainLines.map((text, idx) => ({
          startSec: idx * 3,
          endSec: (idx + 1) * 3,
          text,
          words: [],
        })),
        plainText: data.plainLyrics,
      };
    }

    return null;
  }
}
