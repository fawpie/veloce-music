import type { QueueItem, ShelfItem, ShelfSection, TrackState } from '../types';

function upgradeArtworkUrl(url: string): string {
  if (!url) return '';
  if (url.includes('lh3.googleusercontent.com') || url.includes('yt3.ggpht.com')) {
    return url.replace(/=w\d+-h\d+[^&]*/i, '=w544-h544-l90-rj');
  }
  if (url.includes('i.ytimg.com') && url.includes('/hqdefault.jpg')) {
    return url.replace('/hqdefault.jpg', '/sddefault.jpg');
  }
  return url;
}

function cleanText(el: Element | null | undefined): string {
  return (el?.textContent ?? '').replace(/\s+/g, ' ').trim();
}

export interface VideoSwitchResult {
  switched: boolean;
  unavailable: boolean;
}

export class YtmBridge {
  private lastTrackSignature = '';
  private shelfCache: ShelfSection[] = [];
  private shelfDirty = true;
  private observer: MutationObserver | null = null;
  private shelfDebounceTimer: number | null = null;
  private onShelvesChanged: ((sections: ShelfSection[]) => void) | null = null;

  // Guarded auto-resume watcher state for Song <-> Video switches
  private resumeTimers: number[] = [];
  private resumeCleanupFns: Array<() => void> = [];
  private userCancelledResume = false;

  start(onShelvesChanged: (sections: ShelfSection[]) => void): void {
    this.onShelvesChanged = onShelvesChanged;
    const browseRoot =
      document.querySelector('ytmusic-browse-response') ??
      document.querySelector('#browse-page') ??
      document.querySelector('ytmusic-app-layout') ??
      document.body;

    this.observer = new MutationObserver(() => {
      this.shelfDirty = true;
      if (this.shelfDebounceTimer !== null) {
        window.clearTimeout(this.shelfDebounceTimer);
      }
      this.shelfDebounceTimer = window.setTimeout(() => {
        this.shelfDebounceTimer = null;
        if (this.onShelvesChanged) {
          this.onShelvesChanged(this.scrapeShelves());
        }
      }, 280);
    });

    this.observer.observe(browseRoot, {
      childList: true,
      subtree: true,
    });
  }

  stop(): void {
    this.cancelResumeWatcher();
    if (this.observer) {
      this.observer.disconnect();
      this.observer = null;
    }
    if (this.shelfDebounceTimer !== null) {
      window.clearTimeout(this.shelfDebounceTimer);
      this.shelfDebounceTimer = null;
    }
  }

  private cancelResumeWatcher(): void {
    for (const id of this.resumeTimers) {
      window.clearTimeout(id);
    }
    this.resumeTimers = [];
    for (const fn of this.resumeCleanupFns) {
      try {
        fn();
      } catch {
        // Ignore
      }
    }
    this.resumeCleanupFns = [];
  }

  private installAutoResumeWatcher(initialVideo: HTMLVideoElement | null): void {
    this.cancelResumeWatcher();
    this.userCancelledResume = false;

    const tryResume = () => {
      if (this.userCancelledResume) return;
      const vid = this.getVideoElement() ?? initialVideo;
      if (!vid) return;
      if (vid.paused && !vid.ended) {
        void vid.play().catch(() => {});
      }
    };

    const targetVideo = initialVideo ?? this.getVideoElement();
    if (targetVideo) {
      const onReady = () => tryResume();
      targetVideo.addEventListener('canplay', onReady);
      targetVideo.addEventListener('loadeddata', onReady);
      this.resumeCleanupFns.push(() => {
        targetVideo.removeEventListener('canplay', onReady);
        targetVideo.removeEventListener('loadeddata', onReady);
      });
    }

    for (const delay of [250, 650, 1300]) {
      const timerId = window.setTimeout(() => {
        tryResume();
      }, delay);
      this.resumeTimers.push(timerId);
    }

    const finalCleanup = window.setTimeout(() => {
      this.cancelResumeWatcher();
    }, 2200);
    this.resumeTimers.push(finalCleanup);
  }

  getVideoElement(): HTMLVideoElement | null {
    return (
      document.querySelector<HTMLVideoElement>('video.video-stream.html5-main-video') ??
      document.querySelector<HTMLVideoElement>('#movie_player video') ??
      document.querySelector<HTMLVideoElement>('video')
    );
  }

  applyPlaybackRate(rate: number, preservesPitch: boolean): void {
    const video = this.getVideoElement() as
      | (HTMLVideoElement & {
          preservesPitch?: boolean;
          mozPreservesPitch?: boolean;
          webkitPreservesPitch?: boolean;
        })
      | null;
    if (!video) return;
    const clamped = Math.max(0.5, Math.min(2.0, rate));
    if (Math.abs(video.playbackRate - clamped) > 0.005) {
      video.playbackRate = clamped;
    }
    if ('preservesPitch' in video) video.preservesPitch = preservesPitch;
    if ('mozPreservesPitch' in video) video.mozPreservesPitch = preservesPitch;
    if ('webkitPreservesPitch' in video) video.webkitPreservesPitch = preservesPitch;
  }

  getTrackState(): TrackState {
    const video = this.getVideoElement();
    const playerBar = document.querySelector('ytmusic-player-bar');
    const ms = navigator.mediaSession?.metadata;

    const domTitle = cleanText(
      playerBar?.querySelector('.title.ytmusic-player-bar') ??
        playerBar?.querySelector('yt-formatted-string.title'),
    );
    const title = domTitle || ms?.title || '';

    const bylineEl = playerBar?.querySelector('.byline.ytmusic-player-bar');
    let artist = '';
    let album = '';
    if (bylineEl) {
      const links = Array.from(bylineEl.querySelectorAll('a'))
        .map((a) => cleanText(a))
        .filter(Boolean);
      if (links.length > 0) {
        artist = links[0];
        if (links.length > 1) album = links[1];
      } else {
        const raw = cleanText(bylineEl);
        const parts = raw.split('•').map((p) => p.trim()).filter(Boolean);
        artist = parts[0] ?? '';
        album = parts[1] ?? '';
      }
    }
    if (!artist && ms?.artist) artist = ms.artist;
    if (!album && ms?.album) album = ms.album;

    let artworkUrl = '';
    const barImg = playerBar?.querySelector<HTMLImageElement>('img.image.ytmusic-player-bar, .thumbnail-image-wrapper img');
    if (barImg?.src && !barImg.src.startsWith('data:')) {
      artworkUrl = upgradeArtworkUrl(barImg.src);
    } else if (ms?.artwork && ms.artwork.length > 0) {
      const best = ms.artwork[ms.artwork.length - 1];
      artworkUrl = upgradeArtworkUrl(best.src);
    }

    const currentTime = video && Number.isFinite(video.currentTime) ? video.currentTime : 0;
    const duration = video && Number.isFinite(video.duration) && video.duration > 0 ? video.duration : 0;
    const isPlaying = Boolean(video && !video.paused && !video.ended && video.readyState >= 2);
    const hasVideo = Boolean(video && video.videoWidth > 160 && video.videoHeight > 90);
    const volume = video ? video.volume : 1;
    const isMuted = video ? video.muted : false;

    let likeStatus: TrackState['likeStatus'] = 'NONE';
    const likeRenderer = playerBar?.querySelector('ytmusic-like-button-renderer');
    const likeAttr = likeRenderer?.getAttribute('like-status');
    if (likeAttr === 'LIKE') likeStatus = 'LIKED';
    else if (likeAttr === 'DISLIKE') likeStatus = 'DISLIKED';
    else {
      const likePressed = playerBar
        ?.querySelector('.like button, #button-shape-like button')
        ?.getAttribute('aria-pressed');
      const dislikePressed = playerBar
        ?.querySelector('.dislike button, #button-shape-dislike button')
        ?.getAttribute('aria-pressed');
      if (likePressed === 'true') likeStatus = 'LIKED';
      else if (dislikePressed === 'true') likeStatus = 'DISLIKED';
    }

    const shuffleBtn = playerBar?.querySelector<HTMLElement>('.shuffle button, tp-yt-paper-icon-button.shuffle');
    const shuffle =
      shuffleBtn?.getAttribute('aria-pressed') === 'true' ||
      playerBar?.hasAttribute('shuffle-on') === true;

    let repeat: TrackState['repeat'] = 'OFF';
    const repeatModeAttr = playerBar?.getAttribute('repeat-mode');
    if (repeatModeAttr === 'ALL') repeat = 'ALL';
    else if (repeatModeAttr === 'ONE') repeat = 'ONE';

    const id = `${title}::${artist}`.toLowerCase();
    this.lastTrackSignature = id;

    return {
      id,
      title,
      artist,
      album,
      artworkUrl,
      currentTime,
      duration,
      isPlaying,
      hasVideo,
      volume,
      isMuted,
      likeStatus,
      shuffle,
      repeat,
    };
  }

  getLastSignature(): string {
    return this.lastTrackSignature;
  }

  togglePlayPause(): void {
    const video = this.getVideoElement();
    if (video && !video.paused) {
      // User is manually pausing: cancel any pending auto-resume immediately
      this.userCancelledResume = true;
      this.cancelResumeWatcher();
    }
    const playBtn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar #play-pause-button, ytmusic-player-bar .play-pause-button',
    );
    if (playBtn) {
      playBtn.click();
      return;
    }
    if (!video) return;
    if (video.paused) void video.play();
    else video.pause();
  }

  setPaused(paused: boolean): void {
    if (paused) {
      this.userCancelledResume = true;
      this.cancelResumeWatcher();
    }
    const video = this.getVideoElement();
    if (!video) return;
    if (paused && !video.paused) video.pause();
    else if (!paused && video.paused) void video.play();
  }

  next(): void {
    const btn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar .next-button, ytmusic-player-bar tp-yt-paper-icon-button.next-button',
    );
    btn?.click();
  }

  previous(): void {
    const btn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar .previous-button, ytmusic-player-bar tp-yt-paper-icon-button.previous-button',
    );
    btn?.click();
  }

  seekTo(seconds: number): void {
    const video = this.getVideoElement();
    if (!video || !Number.isFinite(video.duration) || video.duration <= 0) return;
    const clamped = Math.max(0, Math.min(video.duration - 0.15, seconds));
    video.currentTime = clamped;
  }

  setVolume(vol01: number): void {
    const clamped = Math.max(0, Math.min(1, vol01));
    const video = this.getVideoElement();
    if (video) {
      video.volume = clamped;
      video.muted = clamped === 0;
    }
    const slider = document.querySelector<HTMLElement & { value?: number }>('#volume-slider');
    if (slider) {
      slider.value = Math.round(clamped * 100);
      slider.dispatchEvent(new Event('change', { bubbles: true }));
    }
  }

  toggleMute(): void {
    const video = this.getVideoElement();
    if (!video) return;
    video.muted = !video.muted;
  }

  toggleLike(): void {
    const btn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar #button-shape-like button, ytmusic-player-bar ytmusic-like-button-renderer .like button, ytmusic-player-bar tp-yt-paper-icon-button.like',
    );
    btn?.click();
  }

  toggleDislike(): void {
    const btn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar #button-shape-dislike button, ytmusic-player-bar ytmusic-like-button-renderer .dislike button, ytmusic-player-bar tp-yt-paper-icon-button.dislike',
    );
    btn?.click();
  }

  toggleShuffle(): void {
    const btn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar .shuffle button, ytmusic-player-bar tp-yt-paper-icon-button.shuffle',
    );
    btn?.click();
  }

  toggleRepeat(): void {
    const btn = document.querySelector<HTMLElement>(
      'ytmusic-player-bar .repeat button, ytmusic-player-bar tp-yt-paper-icon-button.repeat',
    );
    btn?.click();
  }

  /**
   * Switches YT Music's Song <-> Video toggle safely without pausing playback.
   * Explicitly targets .song-button / .video-button inside ytmusic-av-toggle,
   * respects disabled state & current playback-mode, and guards against YTM's
   * ATV<->OMV swap pausing the <video> element.
   */
  requestSongVideoMode(mode: 'SONG' | 'VIDEO'): VideoSwitchResult {
    const toggle = document.querySelector<HTMLElement>('ytmusic-av-toggle');
    if (!toggle) {
      return { switched: false, unavailable: mode === 'VIDEO' };
    }

    if (
      toggle.hasAttribute('disabled') ||
      toggle.getAttribute('aria-disabled') === 'true' ||
      toggle.hasAttribute('hidden')
    ) {
      return { switched: false, unavailable: true };
    }

    const currentModeAttr = (toggle.getAttribute('playback-mode') ?? '').toUpperCase();
    if (
      (mode === 'VIDEO' && currentModeAttr === 'OMV_PREFERRED') ||
      (mode === 'SONG' && currentModeAttr === 'ATV_PREFERRED')
    ) {
      return { switched: false, unavailable: false };
    }

    // Explicitly pick .song-button or .video-button first
    let target: HTMLElement | null = toggle.querySelector<HTMLElement>(
      mode === 'SONG' ? '.song-button' : '.video-button',
    );

    // Fallback 1: aria-label match inside ytmusic-av-toggle
    if (!target) {
      const labeled = Array.from(toggle.querySelectorAll<HTMLElement>('[aria-label]'));
      const re = mode === 'SONG' ? /song|audio|şarkı|titel|canción|трек/i : /video|klip|vidéo|видео/i;
      target = labeled.find((el) => re.test(el.getAttribute('aria-label') ?? '')) ?? null;
    }

    // Fallback 2: first two direct toggle children
    if (!target) {
      const container = toggle.querySelector<HTMLElement>('.av-toggle, .toggle-container') ?? toggle;
      const directButtons = Array.from(container.children).filter(
        (el): el is HTMLElement =>
          el instanceof HTMLElement &&
          !el.classList.contains('toggle-background') &&
          (el.tagName === 'BUTTON' ||
            el.getAttribute('role') === 'button' ||
            el.classList.contains('song-button') ||
            el.classList.contains('video-button')),
      );
      if (directButtons.length >= 2) {
        target = mode === 'SONG' ? directButtons[0] : directButtons[1];
      }
    }

    if (!target) {
      return { switched: false, unavailable: true };
    }

    if (
      target.hasAttribute('disabled') ||
      target.getAttribute('aria-disabled') === 'true' ||
      target.getAttribute('aria-pressed') === 'true'
    ) {
      const isAlreadyPressed = target.getAttribute('aria-pressed') === 'true';
      return { switched: false, unavailable: !isAlreadyPressed };
    }

    const video = this.getVideoElement();
    const wasPlaying = Boolean(video && !video.paused && !video.ended);

    const clickEl = target.querySelector<HTMLElement>('button') ?? target;
    clickEl.click();

    if (wasPlaying) {
      this.installAutoResumeWatcher(video);
    }

    return { switched: true, unavailable: false };
  }

  navigateYtmRoute(route: 'home' | 'explore' | 'library'): void {
    const pathMap: Record<typeof route, string[]> = {
      home: ['/', '/home'],
      explore: ['/explore'],
      library: ['/library', '/library/playlists'],
    };

    const guideEntries = Array.from(
      document.querySelectorAll<HTMLElement>(
        'ytmusic-guide-entry-renderer, ytmusic-pivot-bar-item-renderer',
      ),
    );
    const indexMap = { home: 0, explore: 1, library: 2 };
    const candidate = guideEntries[indexMap[route]];
    if (candidate) {
      candidate.click();
      this.shelfDirty = true;
      return;
    }

    const targetHref = pathMap[route][0];
    const anchor = document.querySelector<HTMLAnchorElement>(`a[href="${targetHref}"]`);
    if (anchor) {
      anchor.click();
      this.shelfDirty = true;
      return;
    }

    window.history.pushState({}, '', targetHref);
    window.dispatchEvent(new PopStateEvent('popstate'));
    this.shelfDirty = true;
  }

  submitSearch(query: string): void {
    const trimmed = query.trim();
    if (!trimmed) return;

    const searchBox = document.querySelector<HTMLElement>('ytmusic-search-box');
    const input = searchBox?.querySelector<HTMLInputElement>('input#input, input');
    if (input) {
      searchBox?.click();
      input.focus();
      input.value = trimmed;
      input.dispatchEvent(new Event('input', { bubbles: true }));
      input.dispatchEvent(
        new KeyboardEvent('keydown', { key: 'Enter', code: 'Enter', keyCode: 13, bubbles: true }),
      );
      input.dispatchEvent(
        new KeyboardEvent('keyup', { key: 'Enter', code: 'Enter', keyCode: 13, bubbles: true }),
      );
      this.shelfDirty = true;
      return;
    }

    const encoded = encodeURIComponent(trimmed);
    window.location.href = `https://music.youtube.com/search?q=${encoded}`;
  }

  triggerItemAction(item: ShelfItem): void {
    if (item.playButtonRef && document.contains(item.playButtonRef)) {
      item.playButtonRef.click();
      return;
    }
    if (item.elementRef && document.contains(item.elementRef)) {
      const clickable =
        item.elementRef.querySelector<HTMLElement>('a.yt-simple-endpoint, .image-wrapper, .title a') ??
        item.elementRef;
      clickable.click();
      return;
    }
    if (item.href) {
      const a = document.createElement('a');
      a.href = item.href;
      a.click();
    }
  }

  scrapeShelves(force = false): ShelfSection[] {
    if (!force && !this.shelfDirty && this.shelfCache.length > 0) {
      return this.shelfCache;
    }

    const sections: ShelfSection[] = [];
    const containerSelectors = [
      'ytmusic-carousel-shelf-renderer',
      'ytmusic-shelf-renderer',
      'ytmusic-grid-renderer',
    ];
    const containers = Array.from(document.querySelectorAll<HTMLElement>(containerSelectors.join(',')));

    containers.forEach((secEl, secIdx) => {
      if (secEl.closest('ytmusic-player-page')) return;

      const headerTitle = cleanText(
        secEl.querySelector(
          'ytmusic-carousel-shelf-basic-header-renderer .title, h2.title, .header .title, yt-formatted-string.title',
        ),
      );
      const headerSubtitle = cleanText(
        secEl.querySelector(
          'ytmusic-carousel-shelf-basic-header-renderer .strapline, .header .strapline',
        ),
      );

      const cardEls = Array.from(
        secEl.querySelectorAll<HTMLElement>(
          'ytmusic-two-row-item-renderer, ytmusic-responsive-list-item-renderer',
        ),
      );
      if (cardEls.length === 0) return;

      const isList = cardEls[0].tagName.toLowerCase() === 'ytmusic-responsive-list-item-renderer';
      const items: ShelfItem[] = [];

      cardEls.slice(0, 24).forEach((cardEl, idx) => {
        const titleEl = cardEl.querySelector<HTMLElement>(
          '.title a, .title yt-formatted-string, .title-column yt-formatted-string, .title',
        );
        const title = cleanText(titleEl);
        if (!title) return;

        const subtitleEl = cardEl.querySelector<HTMLElement>(
          '.subtitle, .secondary-flex-columns, .flex-column:nth-child(2)',
        );
        const subtitle = cleanText(subtitleEl);

        const img = cardEl.querySelector<HTMLImageElement>('img#img, yt-img-shadow img, img');
        const rawSrc = img?.src && !img.src.startsWith('data:image/gif') ? img.src : '';
        const artworkUrl = upgradeArtworkUrl(rawSrc);

        const anchor = cardEl.querySelector<HTMLAnchorElement>('a.yt-simple-endpoint[href]');
        const href = anchor?.getAttribute('href') ?? '';

        const playBtn = cardEl.querySelector<HTMLElement>(
          'ytmusic-play-button-renderer, .play-button, .thumbnail-overlay',
        );

        let aspect: ShelfItem['aspect'] = 'square';
        const aspectAttr = cardEl.getAttribute('aspect-ratio') ?? '';
        if (aspectAttr.includes('16_9') || aspectAttr.includes('RECTANGLE')) aspect = 'wide';
        else if (cardEl.querySelector('.thumbnail-overlay-circle, [is-artist]')) aspect = 'circle';

        items.push({
          id: `${secIdx}-${idx}-${title.slice(0, 18)}`,
          title,
          subtitle,
          artworkUrl,
          aspect,
          href,
          elementRef: cardEl,
          playButtonRef: playBtn,
        });
      });

      if (items.length > 0) {
        sections.push({
          id: `shelf-${secIdx}`,
          title: headerTitle || (isList ? 'Tracks' : 'Featured'),
          subtitle: headerSubtitle,
          layout: isList ? 'list' : secEl.tagName.toLowerCase() === 'ytmusic-grid-renderer' ? 'grid' : 'row',
          items,
        });
      }
    });

    this.shelfCache = sections;
    this.shelfDirty = false;
    return sections;
  }

  scrapeQueue(): QueueItem[] {
    const queueEls = Array.from(
      document.querySelectorAll<HTMLElement>('ytmusic-player-queue-item'),
    );
    return queueEls.slice(0, 60).map((el, index) => {
      const title = cleanText(el.querySelector('.song-title, yt-formatted-string.song-title'));
      const artist = cleanText(el.querySelector('.byline, yt-formatted-string.byline'));
      const duration = cleanText(el.querySelector('.duration, yt-formatted-string.duration'));
      const img = el.querySelector<HTMLImageElement>('img#img, img');
      const artworkUrl = img?.src ? upgradeArtworkUrl(img.src) : '';
      const isActive = el.hasAttribute('selected') || el.getAttribute('play-button-state') === 'playing';
      return {
        index,
        title: title || `Track ${index + 1}`,
        artist,
        duration,
        artworkUrl,
        isActive,
        elementRef: el,
      };
    });
  }

  playQueueItem(item: QueueItem): void {
    if (!item.elementRef || !document.contains(item.elementRef)) return;
    const playBtn = item.elementRef.querySelector<HTMLElement>('ytmusic-play-button-renderer, .left-items');
    (playBtn ?? item.elementRef).click();
  }

  scrapeBuiltInLyrics(): string {
    const desc = document.querySelector<HTMLElement>(
      'ytmusic-player-page ytmusic-description-shelf-renderer yt-formatted-string.description',
    );
    return cleanText(desc);
  }
}
