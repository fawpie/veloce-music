import type { VelocePalette } from '../types';

export interface GenreNode {
  name: string;
  query: string;
  color: string;
  // Unit sphere coords (Fibonacci lattice)
  x: number;
  y: number;
  z: number;
}

const RAW_GENRES: { name: string; query: string; color: string }[] = [
  { name: 'Synthwave', query: 'synthwave retrowave essentials', color: '#F472B6' },
  { name: 'Lo-Fi Beats', query: 'lofi hip hop chill beats', color: '#38BDF8' },
  { name: 'Deep House', query: 'deep house melodic mix', color: '#2DD4BF' },
  { name: 'Indie Rock', query: 'indie rock alternative hits', color: '#FB923C' },
  { name: 'Turkish Pop', query: 'türkçe pop hit şarkılar', color: '#FF2E54' },
  { name: 'Anatolian Rock', query: 'anadolu rock klasikleri', color: '#F59E0B' },
  { name: 'Hip-Hop', query: 'hip hop rap essentials', color: '#A855F7' },
  { name: 'Jazz', query: 'modern jazz saxophone lounge', color: '#FBBF24' },
  { name: 'Classical', query: 'classical piano symphony masterpieces', color: '#E2E8F0' },
  { name: 'Techno', query: 'melodic techno club mix', color: '#22D3EE' },
  { name: 'R&B / Soul', query: 'r&b soul smooth hits', color: '#C084FC' },
  { name: 'Ambient', query: 'ambient atmospheric electronic', color: '#60A5FA' },
  { name: 'Metal', query: 'heavy metal progressive rock', color: '#EF4444' },
  { name: 'K-Pop', query: 'k-pop top hits', color: '#FB7185' },
  { name: 'Afrobeats', query: 'afrobeats dance essentials', color: '#34D399' },
  { name: 'Latin / Reggaeton', query: 'latin reggaeton hits', color: '#F97316' },
  { name: 'City Pop', query: 'japanese city pop 80s', color: '#F43F5E' },
  { name: 'Drum & Bass', query: 'liquid drum and bass mix', color: '#10B981' },
  { name: 'Chillout', query: 'downtempo chillout sunset', color: '#06B6D4' },
  { name: 'Acoustic', query: 'acoustic guitar folk sessions', color: '#D97706' },
  { name: 'Blues', query: 'electric blues guitar classics', color: '#3B82F6' },
  { name: 'Funk / Disco', query: 'funk disco groove classics', color: '#EC4899' },
  { name: 'Cyberpunk', query: 'darksynth cyberpunk electronic', color: '#8B5CF6' },
  { name: 'Dream Pop', query: 'dream pop shoegaze essentials', color: '#818CF8' },
  { name: 'Reggae / Dub', query: 'roots reggae dub classics', color: '#22C55E' },
  { name: 'Bossa Nova', query: 'bossa nova brazilian jazz', color: '#14B8A6' },
  { name: 'Phonk', query: 'drift phonk bass essentials', color: '#E11D48' },
  { name: 'Soundtracks', query: 'cinematic epic film scores', color: '#94A3B8' },
  { name: 'Arabic Fusion', query: 'modern arabic oud electronic', color: '#F59E0B' },
  { name: 'French House', query: 'french house nu disco', color: '#38BDF8' },
  { name: 'Psychedelic', query: 'psychedelic rock space jam', color: '#A855F7' },
  { name: 'Workout', query: 'high energy workout gym music', color: '#1ED760' },
];

function buildFibonacciNodes(): GenreNode[] {
  const n = RAW_GENRES.length;
  const goldenAngle = Math.PI * (3 - Math.sqrt(5));
  return RAW_GENRES.map((g, i) => {
    const y = 1 - (i / (n - 1)) * 2;
    const radiusAtY = Math.sqrt(Math.max(0, 1 - y * y));
    const theta = goldenAngle * i;
    return {
      ...g,
      x: Math.cos(theta) * radiusAtY,
      y,
      z: Math.sin(theta) * radiusAtY,
    };
  });
}

interface ProjectedNode {
  node: GenreNode;
  sx: number;
  sy: number;
  depth: number; // -1..1
  scale: number;
  pillW: number;
  pillH: number;
}

export class GenreGlobeRenderer {
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D | null;
  private nodes: GenreNode[];
  private palette: VelocePalette;
  private onSelectGenre: (genre: GenreNode) => void;

  private rotY = 0.4;
  private rotX = 0.22;
  private velY = 0.0032;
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

  constructor(
    canvas: HTMLCanvasElement,
    palette: VelocePalette,
    onSelectGenre: (genre: GenreNode) => void,
  ) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.palette = palette;
    this.onSelectGenre = onSelectGenre;
    this.nodes = buildFibonacciNodes();
    this.bindEvents();
  }

  setPalette(palette: VelocePalette): void {
    this.palette = palette;
  }

  pickRandomGenre(): GenreNode {
    const pick = this.nodes[Math.floor(Math.random() * this.nodes.length)];
    this.selectedName = pick.name;
    // Spin smoothly toward the chosen node
    const targetRotY = -Math.atan2(pick.x, pick.z);
    const targetRotX = Math.asin(Math.max(-0.9, Math.min(0.9, pick.y)));
    this.rotY = targetRotY;
    this.rotX = targetRotX;
    this.velY = 0.002;
    this.velX = 0;
    this.onSelectGenre(pick);
    return pick;
  }

  start(): void {
    this.active = true;
    if (this.rafId !== null) return;
    const tick = () => {
      if (!this.active || document.hidden) {
        this.rafId = null;
        return;
      }
      if (!this.dragging) {
        this.rotY += this.velY;
        this.rotX = Math.max(-1.15, Math.min(1.15, this.rotX + this.velX));
        this.velY = this.velY * 0.96 + 0.0026 * 0.04;
        this.velX *= 0.92;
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

    // Traverse front-to-back
    for (let i = this.projected.length - 1; i >= 0; i--) {
      const p = this.projected[i];
      if (p.depth < -0.25) continue;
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
        this.rotY += dx * 0.007;
        this.rotX = Math.max(-1.2, Math.min(1.2, this.rotX + dy * 0.007));
        this.velY = dx * 0.003;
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
          this.onSelectGenre(hit);
        }
      }
    };

    this.canvas.addEventListener('pointerup', release);
    this.canvas.addEventListener('pointercancel', release);

    this.canvas.addEventListener(
      'wheel',
      (e) => {
        e.preventDefault();
        this.zoom = Math.max(0.75, Math.min(1.45, this.zoom - e.deltaY * 0.0008));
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
    const radius = Math.min(w, h) * 0.35 * this.zoom;
    const [ar, ag, ab] = this.palette.accentRgb;

    // Ambient sphere halo
    const halo = ctx.createRadialGradient(cx, cy, radius * 0.15, cx, cy, radius * 1.38);
    halo.addColorStop(0, `rgba(${ar}, ${ag}, ${ab}, 0.16)`);
    halo.addColorStop(0.65, `rgba(${ar}, ${ag}, ${ab}, 0.05)`);
    halo.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = halo;
    ctx.beginPath();
    ctx.arc(cx, cy, radius * 1.38, 0, Math.PI * 2);
    ctx.fill();

    // Subtle wireframe globe rings
    ctx.strokeStyle = `rgba(${ar}, ${ag}, ${ab}, 0.16)`;
    ctx.lineWidth = 1 * dpr;
    ctx.beginPath();
    ctx.arc(cx, cy, radius, 0, Math.PI * 2);
    ctx.stroke();

    for (let m = 0; m < 4; m++) {
      const rx = Math.max(4, Math.abs(Math.cos(this.rotY + (m * Math.PI) / 4)) * radius);
      ctx.beginPath();
      ctx.ellipse(cx, cy, rx, radius, 0, 0, Math.PI * 2);
      ctx.stroke();
    }
    for (const lat of [-0.45, 0, 0.45]) {
      const ly = cy + lat * radius;
      const lr = Math.sqrt(Math.max(0, 1 - lat * lat)) * radius;
      ctx.beginPath();
      ctx.ellipse(cx, ly, lr, lr * 0.22, 0, 0, Math.PI * 2);
      ctx.stroke();
    }

    const cosY = Math.cos(this.rotY);
    const sinY = Math.sin(this.rotY);
    const cosX = Math.cos(this.rotX);
    const sinX = Math.sin(this.rotX);

    const projected: ProjectedNode[] = this.nodes.map((node) => {
      // Rotate around Y then X
      const x1 = node.x * cosY + node.z * sinY;
      const z1 = -node.x * sinY + node.z * cosY;
      const y2 = node.y * cosX - z1 * sinX;
      const z2 = node.y * sinX + z1 * cosX;

      const persp = 2.6 / (2.6 - z2 * 0.85);
      const sx = cx + x1 * radius * persp;
      const sy = cy + y2 * radius * persp;
      const scale = Math.max(0.62, Math.min(1.22, 0.72 + (z2 + 1) * 0.25));

      const fontSize = Math.round(12.5 * dpr * scale);
      ctx.font = `600 ${fontSize}px system-ui, -apple-system, Segoe UI, sans-serif`;
      const textW = ctx.measureText(node.name).width;
      const pillW = textW + 22 * dpr * scale;
      const pillH = 26 * dpr * scale;

      return { node, sx, sy, depth: z2, scale, pillW, pillH };
    });

    // Sort back-to-front
    projected.sort((a, b) => a.depth - b.depth);
    this.projected = projected;

    for (const p of projected) {
      const alpha = Math.max(0.22, Math.min(1, 0.34 + (p.depth + 1) * 0.36));
      const isHovered = p.node.name === this.hoveredName;
      const isSelected = p.node.name === this.selectedName;

      ctx.save();
      ctx.globalAlpha = isHovered || isSelected ? 1 : alpha;

      // Pill container
      ctx.beginPath();
      ctx.roundRect(
        p.sx - p.pillW / 2,
        p.sy - p.pillH / 2,
        p.pillW,
        p.pillH,
        p.pillH / 2,
      );

      if (isSelected) {
        ctx.fillStyle = p.node.color;
      } else if (isHovered) {
        ctx.fillStyle = 'rgba(28, 34, 46, 0.95)';
      } else {
        ctx.fillStyle = 'rgba(14, 18, 26, 0.84)';
      }
      ctx.fill();

      ctx.strokeStyle = isSelected || isHovered ? p.node.color : 'rgba(255, 255, 255, 0.18)';
      ctx.lineWidth = (isSelected || isHovered ? 2 : 1) * dpr;
      ctx.stroke();

      // Colored genre dot
      const dotR = 3.2 * dpr * p.scale;
      ctx.fillStyle = isSelected ? '#090C10' : p.node.color;
      ctx.beginPath();
      ctx.arc(p.sx - p.pillW / 2 + 10 * dpr * p.scale, p.sy, dotR, 0, Math.PI * 2);
      ctx.fill();

      // Genre label
      const fontSize = Math.round(12.2 * dpr * p.scale);
      ctx.font = `600 ${fontSize}px system-ui, -apple-system, Segoe UI, sans-serif`;
      ctx.fillStyle = isSelected ? '#090C10' : '#FFFFFF';
      ctx.textAlign = 'left';
      ctx.textBaseline = 'middle';
      ctx.fillText(
        p.node.name,
        p.sx - p.pillW / 2 + 17 * dpr * p.scale,
        p.sy + 0.5 * dpr,
      );
      ctx.restore();
    }
  }
}
