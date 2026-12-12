import type { QualityGuardConfig, QualitySkipEntry, TrackState } from '../types';

export class QualityGuard {
  private lastEvaluatedId = '';
  private recentSkipTimestamps: number[] = [];
  private skipLog: QualitySkipEntry[] = [];

  getLog(): QualitySkipEntry[] {
    return this.skipLog;
  }

  /**
   * Returns a reason string if the track violates Quality Guard rules and should be skipped; otherwise null.
   */
  evaluate(track: TrackState, config: QualityGuardConfig): string | null {
    if (!config.enabled) return null;
    if (!track.title || !track.isPlaying) return null;
    if (track.id === this.lastEvaluatedId) return null;

    // Wait briefly until duration is known if we have duration rules
    const hasDurationRule = config.minDurationSec > 0 || config.maxDurationSec > 0;
    if (hasDurationRule && track.duration <= 0) return null;

    // Only auto-skip near the beginning of a track (first 12s) so user-scrubbed tracks aren't interrupted
    if (track.currentTime > 12) {
      this.lastEvaluatedId = track.id;
      return null;
    }

    this.lastEvaluatedId = track.id;

    // Safety guard: never infinite-skip more than 4 tracks within 15 seconds
    const now = Date.now();
    this.recentSkipTimestamps = this.recentSkipTimestamps.filter((ts) => now - ts < 15_000);
    if (this.recentSkipTimestamps.length >= 4) {
      return null;
    }

    const haystack = `${track.title} ${track.album}`.toLowerCase();
    for (const rawKw of config.blacklistKeywords) {
      const kw = rawKw.trim().toLowerCase();
      if (kw.length >= 2 && haystack.includes(kw)) {
        const reason = `Keyword: "${kw}"`;
        this.recordSkip(track, reason, now);
        return reason;
      }
    }

    if (config.minDurationSec > 0 && track.duration > 0 && track.duration < config.minDurationSec) {
      const reason = `Too short (${Math.round(track.duration)}s < ${config.minDurationSec}s)`;
      this.recordSkip(track, reason, now);
      return reason;
    }

    if (config.maxDurationSec > 0 && track.duration > config.maxDurationSec) {
      const reason = `Too long (${Math.round(track.duration)}s > ${config.maxDurationSec}s)`;
      this.recordSkip(track, reason, now);
      return reason;
    }

    return null;
  }

  private recordSkip(track: TrackState, reason: string, timestamp: number): void {
    this.recentSkipTimestamps.push(timestamp);
    this.skipLog.unshift({
      timestamp,
      title: track.title,
      artist: track.artist,
      reason,
    });
    if (this.skipLog.length > 25) {
      this.skipLog.length = 25;
    }
  }
}
