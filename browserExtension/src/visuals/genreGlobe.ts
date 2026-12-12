import type { VelocePalette } from '../types';

export type GlobeViewMode = 'WORLD_MAP' | 'GALAXY';

export interface GenreNode {
  name: string;
  region: string;
  query: string;
  color: string;
  lat: number;
  lon: number;
  // World Map unit sphere coords
  wx: number;
  wy: number;
  wz: number;
  // Galaxy Fibonacci unit sphere coords
  gx: number;
  gy: number;
  gz: number;
}

interface RawGenreSpec {
  name: string;
  region: string;
  query: string;
  color: string;
  lat: number;
  lon: number;
}

const RAW_GENRES: RawGenreSpec[] = [
  // Turkey & Anatolia
  { name: 'Anatolian Rock', region: 'Turkey', query: 'anadolu rock klasikleri', color: '#F59E0B', lat: 39.9, lon: 32.8 },
  { name: 'Turkish Pop', region: 'Turkey', query: 'türkçe pop hit şarkılar', color: '#FF2E54', lat: 41.0, lon: 29.0 },
  { name: 'Turkish Rap', region: 'Turkey', query: 'türkçe rap trap hit', color: '#EF4444', lat: 38.4, lon: 27.1 },
  { name: 'Arabesk', region: 'Turkey', query: 'klasik arabesk şarkılar', color: '#D97706', lat: 37.0, lon: 35.3 },
  { name: 'Turkish Indie', region: 'Turkey', query: 'türkçe indie alternatif', color: '#FB7185', lat: 40.6, lon: 30.4 },
  // Europe
  { name: 'French House', region: 'France', query: 'french house nu disco', color: '#38BDF8', lat: 48.8, lon: 2.3 },
  { name: 'Chanson', region: 'France', query: 'modern french chanson pop', color: '#818CF8', lat: 45.7, lon: 4.8 },
  { name: 'Berlin Techno', region: 'Germany', query: 'berlin melodic techno club mix', color: '#22D3EE', lat: 52.5, lon: 13.4 },
  { name: 'Krautrock', region: 'Germany', query: 'krautrock electronic rock', color: '#06B6D4', lat: 51.2, lon: 6.8 },
  { name: 'UK Garage', region: 'UK', query: 'uk garage 2-step essentials', color: '#A855F7', lat: 51.5, lon: -0.1 },
  { name: 'Drum & Bass', region: 'UK', query: 'liquid drum and bass mix', color: '#10B981', lat: 51.4, lon: -2.6 },
  { name: 'Britpop / Indie', region: 'UK', query: 'britpop uk indie rock classics', color: '#FB923C', lat: 53.5, lon: -2.2 },
  { name: 'Shoegaze', region: 'UK', query: 'dream pop shoegaze essentials', color: '#C084FC', lat: 52.4, lon: -1.9 },
  { name: 'Italo Disco', region: 'Italy', query: 'italo disco 80s synth', color: '#F472B6', lat: 45.4, lon: 9.2 },
  { name: 'Classical Opera', region: 'Italy', query: 'classical piano symphony masterpieces', color: '#E2E8F0', lat: 41.9, lon: 12.5 },
  { name: 'Flamenco Fusion', region: 'Spain', query: 'flamenco fusion spanish guitar', color: '#F97316', lat: 37.4, lon: -6.0 },
  { name: 'Fado', region: 'Portugal', query: 'portuguese fado acoustic', color: '#FBBF24', lat: 38.7, lon: -9.1 },
  { name: 'Nordic Ambient', region: 'Iceland', query: 'icelandic ambient post rock', color: '#60A5FA', lat: 64.1, lon: -21.9 },
  { name: 'Scandi Pop', region: 'Sweden', query: 'swedish synth pop hits', color: '#38BDF8', lat: 59.3, lon: 18.0 },
  { name: 'Nordic Metal', region: 'Finland', query: 'melodic metal progressive rock', color: '#EF4444', lat: 60.2, lon: 24.9 },
  { name: 'Dutch Trance', region: 'Netherlands', query: 'uplifting trance progressive mix', color: '#2DD4BF', lat: 52.3, lon: 4.9 },
  { name: 'Balkan Brass', region: 'Balkans', query: 'balkan brass gypsy jazz', color: '#F59E0B', lat: 44.8, lon: 20.4 },
  { name: 'Greek Rebetiko', region: 'Greece', query: 'greek rebetiko acoustic bouzouki', color: '#3B82F6', lat: 37.9, lon: 23.7 },
  { name: 'Russian Post-Punk', region: 'Russia', query: 'russian post punk coldwave', color: '#94A3B8', lat: 55.7, lon: 37.6 },
  { name: 'Phonk', region: 'Eastern Europe', query: 'drift phonk bass essentials', color: '#E11D48', lat: 50.4, lon: 30.5 },
  { name: 'Celtic Folk', region: 'Ireland', query: 'celtic acoustic folk sessions', color: '#22C55E', lat: 53.3, lon: -6.2 },
  // North America
  { name: 'Hip-Hop', region: 'USA', query: 'hip hop rap essentials', color: '#A855F7', lat: 40.7, lon: -74.0 },
  { name: 'Jazz', region: 'USA', query: 'modern jazz saxophone lounge', color: '#FBBF24', lat: 29.9, lon: -90.1 },
  { name: 'Detroit House', region: 'USA', query: 'deep house melodic mix', color: '#2DD4BF', lat: 42.3, lon: -83.0 },
  { name: 'Blues', region: 'USA', query: 'electric blues guitar classics', color: '#3B82F6', lat: 35.1, lon: -90.0 },
  { name: 'Country', region: 'USA', query: 'modern country acoustic hits', color: '#D97706', lat: 36.1, lon: -86.7 },
  { name: 'R&B / Soul', region: 'USA', query: 'r&b soul smooth hits', color: '#C084FC', lat: 33.7, lon: -84.4 },
  { name: 'Funk / Disco', region: 'USA', query: 'funk disco groove classics', color: '#EC4899', lat: 34.0, lon: -118.2 },
  { name: 'Synthwave', region: 'USA', query: 'synthwave retrowave essentials', color: '#F472B6', lat: 25.8, lon: -80.2 },
  { name: 'Grunge / Alt Rock', region: 'USA', query: 'alternative rock grunge classics', color: '#FB923C', lat: 47.6, lon: -122.3 },
  { name: 'Lo-Fi Beats', region: 'North America', query: 'lofi hip hop chill beats', color: '#38BDF8', lat: 37.7, lon: -122.4 },
  { name: 'Soundtracks', region: 'USA', query: 'cinematic epic film scores', color: '#94A3B8', lat: 34.1, lon: -118.4 },
  { name: 'Canadian Indie', region: 'Canada', query: 'canadian indie dream pop', color: '#FB7185', lat: 45.5, lon: -73.6 },
  { name: 'Corridos / Mariachi', region: 'Mexico', query: 'mexican regional acoustic corridos', color: '#22C55E', lat: 19.4, lon: -99.1 },
  // Latin America & Caribbean
  { name: 'Reggaeton', region: 'Puerto Rico', query: 'latin reggaeton hits', color: '#F97316', lat: 18.4, lon: -66.1 },
  { name: 'Reggae / Dub', region: 'Jamaica', query: 'roots reggae dub classics', color: '#22C55E', lat: 18.0, lon: -76.8 },
  { name: 'Salsa', region: 'Cuba', query: 'cuban salsa latin jazz', color: '#EF4444', lat: 23.1, lon: -82.3 },
  { name: 'Cumbia', region: 'Colombia', query: 'cumbia tropical fusion', color: '#FBBF24', lat: 4.7, lon: -74.1 },
  { name: 'Bossa Nova', region: 'Brazil', query: 'bossa nova brazilian jazz', color: '#14B8A6', lat: -22.9, lon: -43.2 },
  { name: 'MPB / Samba', region: 'Brazil', query: 'brazilian samba mpb classics', color: '#10B981', lat: -23.5, lon: -46.6 },
  { name: 'Tango Nuevo', region: 'Argentina', query: 'argentine tango nuevo bandoneon', color: '#F43F5E', lat: -34.6, lon: -58.4 },
  { name: 'Andean Folk', region: 'Peru', query: 'andean folk fusion acoustic', color: '#D97706', lat: -12.0, lon: -77.0 },
  // Africa & Middle East
  { name: 'Afrobeats', region: 'Nigeria', query: 'afrobeats dance essentials', color: '#34D399', lat: 6.5, lon: 3.4 },
  { name: 'Amapiano', region: 'South Africa', query: 'amapiano deep log drum mix', color: '#F59E0B', lat: -26.2, lon: 28.0 },
  { name: 'Ethiopian Jazz', region: 'Ethiopia', query: 'ethio jazz mulatu groove', color: '#FBBF24', lat: 9.0, lon: 38.7 },
  { name: 'Gnawa / Desert Blues', region: 'Morocco', query: 'tuareg desert blues gnawa', color: '#EA580C', lat: 31.6, lon: -8.0 },
  { name: 'Highlife', region: 'Ghana', query: 'ghana highlife afro funk', color: '#10B981', lat: 5.6, lon: -0.2 },
  { name: 'Arabic Fusion', region: 'Egypt', query: 'modern arabic oud electronic', color: '#F59E0B', lat: 30.0, lon: 31.2 },
  { name: 'Levantine Indie', region: 'Lebanon', query: 'arabic indie alternative rock', color: '#FB923C', lat: 33.9, lon: 35.5 },
  { name: 'Persian Acoustic', region: 'Iran', query: 'persian tar ambient fusion', color: '#C084FC', lat: 35.7, lon: 51.4 },
  // Asia
  { name: 'Bollywood / Desi', region: 'India', query: 'bollywood indie chill hits', color: '#F97316', lat: 19.1, lon: 72.8 },
  { name: 'Indian Classical', region: 'India', query: 'sitar tabla meditative raga', color: '#F59E0B', lat: 28.6, lon: 77.2 },
  { name: 'Qawwali / Sufi', region: 'Pakistan', query: 'sufi qawwali coke studio', color: '#14B8A6', lat: 31.5, lon: 74.3 },
  { name: 'K-Pop', region: 'South Korea', query: 'k-pop top hits', color: '#FB7185', lat: 37.5, lon: 127.0 },
  { name: 'K-Indie / R&B', region: 'South Korea', query: 'korean r&b indie chill', color: '#C084FC', lat: 35.1, lon: 129.0 },
  { name: 'City Pop', region: 'Japan', query: 'japanese city pop 80s', color: '#F43F5E', lat: 35.7, lon: 139.7 },
  { name: 'J-Rock / Anime', region: 'Japan', query: 'j-rock anime openings essentials', color: '#38BDF8', lat: 34.7, lon: 135.5 },
  { name: 'Ambient Japan', region: 'Japan', query: 'japanese ambient kankyō ongaku', color: '#60A5FA', lat: 35.0, lon: 135.7 },
  { name: 'Mandopop', region: 'Taiwan', query: 'mandopop indie ballads', color: '#2DD4BF', lat: 25.0, lon: 121.5 },
  { name: 'C-Pop / Guofeng', region: 'China', query: 'chinese guofeng electronic pop', color: '#EF4444', lat: 31.2, lon: 121.5 },
  { name: 'Gamelan Fusion', region: 'Indonesia', query: 'indonesian indie gamelan electronic', color: '#34D399', lat: -6.2, lon: 106.8 },
  // Oceania & Global Electronic
  { name: 'Aussie Psych Rock', region: 'Australia', query: 'australian psychedelic rock indie', color: '#A855F7', lat: -33.8, lon: 151.2 },
  { name: 'Cyberpunk / Darksynth', region: 'Global', query: 'darksynth cyberpunk electronic', color: '#8B5CF6', lat: -37.8, lon: 144.9 },
];

// Stylized land-dot centroids for World Map visual richness (lat, lon)
const CONTINENT_DOTS: Array<[number, number]> = [
  // North America
  [60, -135], [56, -120], [52, -108], [48, -96], [44, -84], [40, -76], [36, -80], [32, -88], [30, -98], [34, -110], [40, -120], [48, -122], [24, -102], [18, -94],
  // South America
  [6, -72], [0, -64], [-6, -54], [-12, -46], [-18, -42], [-24, -48], [-32, -56], [-40, -66], [-48, -70], [-14, -72], [-4, -78],
  // Europe
  [58, 12], [54, 18], [50, 8], [46, 2], [42, -4], [44, 12], [48, 22], [54, 30], [60, 26], [62, 18], [54, -2],
  // Africa
  [32, -4], [30, 12], [28, 28], [20, 14], [14, -8], [10, 8], [8, 24], [6, 38], [0, 20], [-8, 16], [-12, 32], [-22, 20], [-30, 24],
  // Asia
  [62, 60], [60, 88], [58, 118], [52, 134], [48, 72], [44, 96], [40, 114], [36, 136], [32, 108], [26, 86], [22, 76], [14, 78], [22, 102], [14, 106], [36, 48], [28, 46], [40, 34],
  // Oceania
  [-18, 128], [-22, 142], [-28, 150], [-34, 146], [-32, 118], [-40, 174],
];

function latLonToVec3(latDeg: number, lonDeg: number): [number, number, number] {
  const lat = (latDeg * Math.PI) / 180;
  const lon = (lonDeg * Math.PI) / 180;
  const cosLat = Math.cos(lat);
  // Standard globe mapping: +y is South in canvas 2D so flip y with -sin(lat)
  return [
    cosLat * Math.sin(lon),
    -Math.sin(lat),
    cosLat * Math.cos(lon),
  ];
}

function buildGenreNodes(): GenreNode[] {
  const n = RAW_GENRES.length;
  const goldenAngle = Math.PI * (3 - Math.sqrt(5));
  return RAW_GENRES.map((g, i) => {
    const [wx, wy, wz] = latLonToVec3(g.lat, g.lon);
    const gy = 1 - (i / Math.max(1, n - 1)) * 2;
    const radiusAtY = Math.sqrt(Math.max(0, 1 - gy * gy));
    const theta = goldenAngle * i;
    return {
      ...g,
      wx,
      wy,
      wz,
      gx: Math.cos(theta) * radiusAtY,
      gy,
      gz: Math.sin(theta) * radiusAtY,
    };
  });
}

interface ProjectedNode {
  node: GenreNode;
  sx: number;
  sy: number;
  depth: number;
  scale: number;
  pillW: number;
  pillH: number;
  matchesFilter: boolean;
}

export class GenreGlobeRenderer {
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D | null;
  private nodes: GenreNode[];
  private continentVecs: Array<[number, number, number]>;
  private palette: VelocePalette;
  private onSelectGenre: (genre: GenreNode) => void;
  private onBlendChange?: (genres: GenreNode[]) => void;

  private mode: GlobeViewMode = 'WORLD_MAP';
  private modeMorph = 0; // 0 = WORLD_MAP, 1 = GALAXY
  private searchFilter = '';
  private blendMode = false;
  private blendedNames = new Set<string>();

  private rotY = -0.5;
  private rotX = 0.25;
  private targetRotY: number | null = null;
  private targetRotX: number | null = null;
  private velY = 0.0024;
  private velX = 0;
  private zoom = 1.0;
  private dragging = false;
  private movedPx = 0;
  private lastX = 0;
  private lastY = 0;
  private hoveredName = '';
  private selectedName = '';
  private projected: ProjectedNode[] = [];
  private rafId: number | null = null;
  private active = false;
  private stars: Array<{ x: number; y: number; r: number; a: number }> = [];

  constructor(
    canvas: HTMLCanvasElement,
    palette: VelocePalette,
    onSelectGenre: (genre: GenreNode) => void,
    onBlendChange?: (genres: GenreNode[]) => void,
  ) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.palette = palette;
    this.onSelectGenre = onSelectGenre;
    this.onBlendChange = onBlendChange;
    this.nodes = buildGenreNodes();
    this.continentVecs = CONTINENT_DOTS.map(([lat, lon]) => latLonToVec3(lat, lon));
    for (let i = 0; i < 70; i++) {
      this.stars.push({
        x: Math.random(),
        y: Math.random(),
        r: 0.6 + Math.random() * 1.4,
        a: 0.2 + Math.random() * 0.6,
      });
    }
    this.bindEvents();
  }

  getGenreCount(): number {
    return this.nodes.length;
  }

  setPalette(palette: VelocePalette): void {
    this.palette = palette;
  }

  setMode(mode: GlobeViewMode): void {
    this.mode = mode;
  }

  getMode(): GlobeViewMode {
    return this.mode;
  }

  setBlendMode(enabled: boolean): void {
    this.blendMode = enabled;
    if (!enabled) {
      this.blendedNames.clear();
      this.onBlendChange?.([]);
    }
  }

  getBlendedGenres(): GenreNode[] {
    return this.nodes.filter((n) => this.blendedNames.has(n.name));
  }

  clearBlend(): void {
    this.blendedNames.clear();
    this.onBlendChange?.([]);
  }

  removeBlendGenre(name: string): void {
    this.blendedNames.delete(name);
    this.onBlendChange?.(this.getBlendedGenres());
  }

  setSearchFilter(query: string): void {
    this.searchFilter = query.trim().toLowerCase();
    if (this.searchFilter) {
      const match = this.nodes.find(
        (n) =>
          n.name.toLowerCase().includes(this.searchFilter) ||
          n.region.toLowerCase().includes(this.searchFilter),
      );
      if (match) {
        this.focusNode(match);
      }
    }
  }

  private getCoords(node: GenreNode): [number, number, number] {
    const m = this.modeMorph;
    const x = node.wx + (node.gx - node.wx) * m;
    const y = node.wy + (node.gy - node.wy) * m;
    const z = node.wz + (node.gz - node.wz) * m;
    const len = Math.hypot(x, y, z) || 1;
    return [x / len, y / len, z / len];
  }

  private focusNode(node: GenreNode): void {
    const [nx, ny, nz] = this.getCoords(node);
    this.targetRotY = -Math.atan2(nx, nz);
    this.targetRotX = Math.max(-1.05, Math.min(1.05, Math.asin(Math.max(-0.92, Math.min(0.92, ny)))));
  }

  pickRandomGenre(): GenreNode {
    const candidates = this.searchFilter
      ? this.nodes.filter(
          (n) =>
            n.name.toLowerCase().includes(this.searchFilter) ||
            n.region.toLowerCase().includes(this.searchFilter),
        )
      : this.nodes;
    const pool = candidates.length > 0 ? candidates : this.nodes;
    const pick = pool[Math.floor(Math.random() * pool.length)];
    this.selectedName = pick.name;
    this.focusNode(pick);
    if (this.blendMode) {
      this.toggleBlend(pick);
    } else {
      this.onSelectGenre(pick);
    }
    return pick;
  }

  private toggleBlend(genre: GenreNode): void {
    if (this.blendedNames.has(genre.name)) {
      this.blendedNames.delete(genre.name);
    } else {
      if (this.blendedNames.size >= 3) {
        const first = this.blendedNames.values().next().value;
        if (first) this.blendedNames.delete(first);
      }
      this.blendedNames.add(genre.name);
    }
    this.onBlendChange?.(this.getBlendedGenres());
  }

  start(): void {
    this.active = true;
    if (this.rafId !== null) return;
    const tick = () => {
      if (!this.active || document.hidden) {
        this.rafId = null;
        return;
      }

      const targetMorph = this.mode === 'GALAXY' ? 1 : 0;
      this.modeMorph += (targetMorph - this.modeMorph) * 0.1;

      if (!this.dragging) {
        if (this.targetRotY !== null && this.targetRotX !== null) {
          const dy = this.targetRotY - this.rotY;
          const dx = this.targetRotX - this.rotX;
          this.rotY += dy * 0.12;
          this.rotX += dx * 0.12;
          if (Math.abs(dy) < 0.01 && Math.abs(dx) < 0.01) {
            this.targetRotY = null;
            this.targetRotX = null;
          }
        } else {
          this.rotY += this.velY;
          this.rotX = Math.max(-1.15, Math.min(1.15, this.rotX + this.velX));
          this.velY = this.velY * 0.96 + 0.002 * 0.04;
          this.velX *= 0.92;
        }
      }
      this.render();
      this.rafId = requestAnimationFrame(tick);
    };
    this.rafId = requestAnimationFrame(tick);
  }

  stop(): void {
    this.active = false;
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
  }

  private hitTest(clientX: number, clientY: number): GenreNode | null {
    const rect = this.canvas.getBoundingClientRect();
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const mx = (clientX - rect.left) * dpr;
    const my = (clientY - rect.top) * dpr;

    for (let i = this.projected.length - 1; i >= 0; i--) {
      const p = this.projected[i];
      if (p.depth < -0.22) continue;
      if (this.searchFilter && !p.matchesFilter) continue;
      if (
        mx >= p.sx - p.pillW / 2 &&
        mx <= p.sx + p.pillW / 2 &&
        my >= p.sy - p.pillH / 2 &&
        my <= p.sy + p.pillH / 2
      ) {
        return p.node;
      }
    }
    return null;
  }

  private bindEvents(): void {
    this.canvas.addEventListener('pointerdown', (e) => {
      this.dragging = true;
      this.targetRotY = null;
      this.targetRotX = null;
      this.movedPx = 0;
      this.lastX = e.clientX;
      this.lastY = e.clientY;
      this.canvas.setPointerCapture(e.pointerId);
      this.canvas.style.cursor = 'grabbing';
    });

    this.canvas.addEventListener('pointermove', (e) => {
      if (this.dragging) {
        const dx = e.clientX - this.lastX;
        const dy = e.clientY - this.lastY;
        this.movedPx += Math.hypot(dx, dy);
        this.lastX = e.clientX;
        this.lastY = e.clientY;
        this.rotY += dx * 0.0068;
        this.rotX = Math.max(-1.2, Math.min(1.2, this.rotX + dy * 0.0068));
        this.velY = dx * 0.0028;
        this.velX = dy * 0.002;
        return;
      }
      const hit = this.hitTest(e.clientX, e.clientY);
      this.hoveredName = hit?.name ?? '';
      this.canvas.style.cursor = hit ? 'pointer' : 'grab';
    });

    const release = (e: PointerEvent) => {
      if (!this.dragging) return;
      this.dragging = false;
      this.canvas.style.cursor = 'grab';
      if (this.canvas.hasPointerCapture(e.pointerId)) {
        this.canvas.releasePointerCapture(e.pointerId);
      }
      if (this.movedPx < 8) {
        const hit = this.hitTest(e.clientX, e.clientY);
        if (hit) {
          this.selectedName = hit.name;
          if (this.blendMode || e.shiftKey) {
            this.toggleBlend(hit);
          } else {
            this.onSelectGenre(hit);
          }
        }
      }
    };

    this.canvas.addEventListener('pointerup', release);
    this.canvas.addEventListener('pointercancel', release);

    this.canvas.addEventListener(
      'wheel',
      (e) => {
        e.preventDefault();
        this.zoom = Math.max(0.74, Math.min(1.48, this.zoom - e.deltaY * 0.0008));
      },
      { passive: false },
    );
  }

  private render(): void {
    const ctx = this.ctx;
    if (!ctx) return;
    const rect = this.canvas.getBoundingClientRect();
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = Math.max(240, Math.round(rect.width * dpr));
    const h = Math.max(240, Math.round(rect.height * dpr));
    if (this.canvas.width !== w || this.canvas.height !== h) {
      this.canvas.width = w;
      this.canvas.height = h;
    }

    ctx.clearRect(0, 0, w, h);

    const cx = w / 2;
    const cy = h / 2;
    const radius = Math.min(w, h) * 0.36 * this.zoom;
    const [ar, ag, ab] = this.palette.accentRgb;
    const [sr, sg, sb] = this.palette.secondaryRgb;

    // Galaxy mode background star dust
    if (this.modeMorph > 0.05) {
      ctx.save();
      ctx.globalAlpha = this.modeMorph * 0.8;
      for (const st of this.stars) {
        ctx.fillStyle = `rgba(255, 255, 255, ${st.a})`;
        ctx.beginPath();
        ctx.arc(st.x * w, st.y * h, st.r * dpr, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.restore();
    }

    // Ambient sphere halo
    const halo = ctx.createRadialGradient(cx, cy, radius * 0.14, cx, cy, radius * 1.42);
    halo.addColorStop(0, `rgba(${ar}, ${ag}, ${ab}, 0.19)`);
    halo.addColorStop(0.55, `rgba(${sr}, ${sg}, ${sb}, 0.08)`);
    halo.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = halo;
    ctx.beginPath();
    ctx.arc(cx, cy, radius * 1.42, 0, Math.PI * 2);
    ctx.fill();

    // Globe sphere wireframe
    ctx.strokeStyle = `rgba(${ar}, ${ag}, ${ab}, ${this.mode === 'GALAXY' ? 0.12 : 0.2})`;
    ctx.lineWidth = 1 * dpr;
    ctx.beginPath();
    ctx.arc(cx, cy, radius, 0, Math.PI * 2);
    ctx.stroke();

    for (let m = 0; m < 6; m++) {
      const rx = Math.max(3, Math.abs(Math.cos(this.rotY + (m * Math.PI) / 6)) * radius);
      ctx.beginPath();
      ctx.ellipse(cx, cy, rx, radius, 0, 0, Math.PI * 2);
      ctx.stroke();
    }
    for (const lat of [-0.55, -0.25, 0, 0.25, 0.55]) {
      const ly = cy + lat * radius;
      const lr = Math.sqrt(Math.max(0, 1 - lat * lat)) * radius;
      ctx.beginPath();
      ctx.ellipse(cx, ly, lr, lr * 0.2, 0, 0, Math.PI * 2);
      ctx.stroke();
    }

    const cosY = Math.cos(this.rotY);
    const sinY = Math.sin(this.rotY);
    const cosX = Math.cos(this.rotX);
    const sinX = Math.sin(this.rotX);

    // Draw continent dots in World Map mode
    if (this.modeMorph < 0.95) {
      ctx.save();
      const mapAlpha = 1 - this.modeMorph;
      for (const [cx0, cy0, cz0] of this.continentVecs) {
        const x1 = cx0 * cosY + cz0 * sinY;
        const z1 = -cx0 * sinY + cz0 * cosY;
        const y2 = cy0 * cosX - z1 * sinX;
        const z2 = cy0 * sinX + z1 * cosX;
        if (z2 < -0.1) continue;
        const persp = 2.6 / (2.6 - z2 * 0.85);
        const sx = cx + x1 * radius * persp;
        const sy = cy + y2 * radius * persp;
        const dotAlpha = mapAlpha * Math.max(0.08, (z2 + 0.2) * 0.34);
        ctx.fillStyle = `rgba(${ar}, ${ag}, ${ab}, ${dotAlpha.toFixed(2)})`;
        ctx.beginPath();
        ctx.arc(sx, sy, 3.6 * dpr * persp, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.restore();
    }

    const projected: ProjectedNode[] = this.nodes.map((node) => {
      const [nx, ny, nz] = this.getCoords(node);
      const x1 = nx * cosY + nz * sinY;
      const z1 = -nx * sinY + nz * cosY;
      const y2 = ny * cosX - z1 * sinX;
      const z2 = ny * sinX + z1 * cosX;

      const persp = 2.6 / (2.6 - z2 * 0.85);
      const sx = cx + x1 * radius * persp;
      const sy = cy + y2 * radius * persp;
      const scale = Math.max(0.58, Math.min(1.18, 0.68 + (z2 + 1) * 0.24));

      const fontSize = Math.round(11.5 * dpr * scale);
      ctx.font = `600 ${fontSize}px system-ui, -apple-system, Segoe UI, sans-serif`;
      const textW = ctx.measureText(node.name).width;
      const pillW = textW + 20 * dpr * scale;
      const pillH = 24 * dpr * scale;

      const matchesFilter =
        !this.searchFilter ||
        node.name.toLowerCase().includes(this.searchFilter) ||
        node.region.toLowerCase().includes(this.searchFilter);

      return { node, sx, sy, depth: z2, scale, pillW, pillH, matchesFilter };
    });

    projected.sort((a, b) => a.depth - b.depth);
    this.projected = projected;

    // Draw glowing blend connection lines between blended genres
    if (this.blendedNames.size >= 2) {
      const blendPts = projected.filter((p) => this.blendedNames.has(p.node.name));
      ctx.save();
      ctx.strokeStyle = `rgba(${ar}, ${ag}, ${ab}, 0.72)`;
      ctx.lineWidth = 2 * dpr;
      ctx.setLineDash([5 * dpr, 4 * dpr]);
      ctx.beginPath();
      for (let i = 0; i < blendPts.length; i++) {
        const a = blendPts[i];
        const b = blendPts[(i + 1) % blendPts.length];
        ctx.moveTo(a.sx, a.sy);
        ctx.lineTo(b.sx, b.sy);
      }
      ctx.stroke();
      ctx.restore();
    }

    for (const p of projected) {
      const isHovered = p.node.name === this.hoveredName;
      const isSelected = p.node.name === this.selectedName;
      const isBlended = this.blendedNames.has(p.node.name);

      // Cull dense back-hemisphere nodes slightly so 68 genres stay crisp and legible
      if (p.depth < -0.35 && !isBlended && !isSelected && (!this.searchFilter || !p.matchesFilter)) {
        continue;
      }

      let alpha = Math.max(0.18, Math.min(1, 0.28 + (p.depth + 1) * 0.4));
      if (this.searchFilter && !p.matchesFilter) {
        alpha = 0.08;
      }

      ctx.save();
      ctx.globalAlpha = isHovered || isSelected || isBlended ? 1 : alpha;

      ctx.beginPath();
      ctx.roundRect(
        p.sx - p.pillW / 2,
        p.sy - p.pillH / 2,
        p.pillW,
        p.pillH,
        p.pillH / 2,
      );

      if (isBlended) {
        ctx.fillStyle = p.node.color;
      } else if (isSelected) {
        ctx.fillStyle = p.node.color;
      } else if (isHovered) {
        ctx.fillStyle = 'rgba(28, 34, 46, 0.96)';
      } else {
        ctx.fillStyle = 'rgba(13, 17, 25, 0.84)';
      }
      ctx.fill();

      ctx.strokeStyle =
        isBlended || isSelected || isHovered
          ? p.node.color
          : this.searchFilter && p.matchesFilter
            ? `rgba(${ar}, ${ag}, ${ab}, 0.8)`
            : 'rgba(255, 255, 255, 0.16)';
      ctx.lineWidth = (isBlended || isSelected || isHovered ? 2.2 : 1) * dpr;
      ctx.stroke();

      const dotR = 2.9 * dpr * p.scale;
      ctx.fillStyle = isBlended || isSelected ? '#090C10' : p.node.color;
      ctx.beginPath();
      ctx.arc(p.sx - p.pillW / 2 + 9 * dpr * p.scale, p.sy, dotR, 0, Math.PI * 2);
      ctx.fill();

      const fontSize = Math.round(11.4 * dpr * p.scale);
      ctx.font = `600 ${fontSize}px system-ui, -apple-system, Segoe UI, sans-serif`;
      ctx.fillStyle = isBlended || isSelected ? '#090C10' : '#FFFFFF';
      ctx.textAlign = 'left';
      ctx.textBaseline = 'middle';
      ctx.fillText(
        p.node.name,
        p.sx - p.pillW / 2 + 15.5 * dpr * p.scale,
        p.sy + 0.5 * dpr,
      );
      ctx.restore();
    }
  }
}
