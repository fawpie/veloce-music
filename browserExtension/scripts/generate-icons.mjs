import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const ICONS_DIR = path.resolve(import.meta.dirname, '..', 'icons');

function hexToRgba(hex) {
  const clean = hex.replace('#', '');
  if (clean.length === 8) {
    return [
      parseInt(clean.slice(2, 4), 16),
      parseInt(clean.slice(4, 6), 16),
      parseInt(clean.slice(6, 8), 16),
      parseInt(clean.slice(0, 2), 16) / 255,
    ];
  }
  return [
    parseInt(clean.slice(0, 2), 16),
    parseInt(clean.slice(2, 4), 16),
    parseInt(clean.slice(4, 6), 16),
    1,
  ];
}

function sampleLinearGradient(x, y, x0, y0, x1, y1, stops) {
  const dx = x1 - x0;
  const dy = y1 - y0;
  const lenSq = dx * dx + dy * dy || 1;
  let t = ((x - x0) * dx + (y - y0) * dy) / lenSq;
  t = Math.max(0, Math.min(1, t));
  for (let i = 0; i < stops.length - 1; i++) {
    const a = stops[i];
    const b = stops[i + 1];
    if (t >= a.offset && t <= b.offset) {
      const f = (t - a.offset) / ((b.offset - a.offset) || 1);
      return [
        a.c[0] + (b.c[0] - a.c[0]) * f,
        a.c[1] + (b.c[1] - a.c[1]) * f,
        a.c[2] + (b.c[2] - a.c[2]) * f,
        a.c[3] + (b.c[3] - a.c[3]) * f,
      ];
    }
  }
  const last = stops[stops.length - 1].c;
  return [...last];
}

function sampleRadialGradient(x, y, cx, cy, r, stops) {
  const d = Math.hypot(x - cx, y - cy);
  const t = Math.max(0, Math.min(1, d / r));
  for (let i = 0; i < stops.length - 1; i++) {
    const a = stops[i];
    const b = stops[i + 1];
    if (t >= a.offset && t <= b.offset) {
      const f = (t - a.offset) / ((b.offset - a.offset) || 1);
      return [
        a.c[0] + (b.c[0] - a.c[0]) * f,
        a.c[1] + (b.c[1] - a.c[1]) * f,
        a.c[2] + (b.c[2] - a.c[2]) * f,
        a.c[3] + (b.c[3] - a.c[3]) * f,
      ];
    }
  }
  const last = stops[stops.length - 1].c;
  return [...last];
}

function pointInPolygon(px, py, pts) {
  let inside = false;
  for (let i = 0, j = pts.length - 1; i < pts.length; j = i++) {
    const xi = pts[i][0], yi = pts[i][1];
    const xj = pts[j][0], yj = pts[j][1];
    const intersect = (yi > py) !== (yj > py) &&
      px < ((xj - xi) * (py - yi)) / ((yj - yi) || 1e-9) + xi;
    if (intersect) inside = !inside;
  }
  return inside;
}

function pointInCapsule(px, py, x0, y0, x1, y1) {
  const r = (x1 - x0) / 2;
  const cx = (x0 + x1) / 2;
  const topCy = y0 + r;
  const botCy = y1 - r;
  if (py >= topCy && py <= botCy) {
    return px >= x0 && px <= x1;
  }
  const cy = py < topCy ? topCy : botCy;
  return Math.hypot(px - cx, py - cy) <= r;
}

function pointInRoundedRect(px, py, x0, y0, x1, y1, r) {
  if (px < x0 || px > x1 || py < y0 || py > y1) return false;
  if (px >= x0 + r && px <= x1 - r) return true;
  if (py >= y0 + r && py <= y1 - r) return true;
  const cx = px < x0 + r ? x0 + r : x1 - r;
  const cy = py < y0 + r ? y0 + r : y1 - r;
  return Math.hypot(px - cx, py - cy) <= r;
}

function blendOver(dst, src) {
  const sa = src[3];
  const da = dst[3];
  const outA = sa + da * (1 - sa);
  if (outA <= 1e-6) return [0, 0, 0, 0];
  return [
    (src[0] * sa + dst[0] * da * (1 - sa)) / outA,
    (src[1] * sa + dst[1] * da * (1 - sa)) / outA,
    (src[2] * sa + dst[2] * da * (1 - sa)) / outA,
    outA,
  ];
}

// Geometry mapped from Android adaptive icon [24..84] zoomed nicely into [0..108]
const BG_GRAD = [
  { offset: 0.0, c: hexToRgba('#FF050811') },
  { offset: 0.5, c: hexToRgba('#FF0B1222') },
  { offset: 1.0, c: hexToRgba('#FF090D1A') },
];

const CYAN_BLOOM = [
  { offset: 0.0, c: hexToRgba('#4C2DD4BF') },
  { offset: 0.6, c: hexToRgba('#1A14B8A6') },
  { offset: 1.0, c: hexToRgba('#0014B8A6') },
];

const INDIGO_BLOOM = [
  { offset: 0.0, c: hexToRgba('#506366F1') },
  { offset: 0.6, c: hexToRgba('#1C8B5CF6') },
  { offset: 1.0, c: hexToRgba('#008B5CF6') },
];

const FACETS = [
  {
    pts: [[24.5, 39.0], [41.5, 45.2], [44.2, 69.8]],
    grad: {
      x0: 24.5, y0: 39.0, x1: 44.2, y1: 69.8,
      stops: [
        { offset: 0.0, c: hexToRgba('#FF00F0FF') },
        { offset: 0.55, c: hexToRgba('#FF06B6D4') },
        { offset: 1.0, c: hexToRgba('#FF2563EB') },
      ],
    },
  },
  {
    pts: [[24.5, 39.0], [42.0, 51.2], [54.0, 63.2], [44.2, 69.8]],
    grad: {
      x0: 28, y0: 42, x1: 54, y1: 68,
      stops: [
        { offset: 0.0, c: hexToRgba('#FF67E8F9') },
        { offset: 0.6, c: hexToRgba('#FF38BDF8') },
        { offset: 1.0, c: hexToRgba('#FF3B82F6') },
      ],
    },
  },
  {
    pts: [[83.5, 39.0], [66.5, 45.2], [63.8, 69.8]],
    grad: {
      x0: 83.5, y0: 39.0, x1: 63.8, y1: 69.8,
      stops: [
        { offset: 0.0, c: hexToRgba('#FF9333EA') },
        { offset: 0.55, c: hexToRgba('#FF6366F1') },
        { offset: 1.0, c: hexToRgba('#FF4F46E5') },
      ],
    },
  },
  {
    pts: [[83.5, 39.0], [64.8, 52.6], [44.2, 69.8], [54.0, 77.6], [63.8, 69.8]],
    grad: {
      x0: 82, y0: 40, x1: 48, y1: 77,
      stops: [
        { offset: 0.0, c: hexToRgba('#FFA855F7') },
        { offset: 0.45, c: hexToRgba('#FF6366F1') },
        { offset: 1.0, c: hexToRgba('#FF3B82F6') },
      ],
    },
  },
];

const HIGHLIGHTS = [
  { pts: [[24.5, 39.0], [41.5, 45.2], [42.0, 47.2], [26.8, 41.4]], color: hexToRgba('#66FFFFFF') },
  { pts: [[83.5, 39.0], [66.5, 45.2], [66.0, 47.2], [81.2, 41.4]], color: hexToRgba('#48E9D5FF') },
];

const BARS = [
  { x0: 45.8, y0: 40.0, x1: 48.8, y1: 52.0, color: hexToRgba('#80E0F2FE') },
  { x0: 50.3, y0: 34.7, x1: 53.3, y1: 56.3, color: hexToRgba('#A0F0FDFA') },
  { x0: 54.8, y0: 37.5, x1: 57.8, y1: 54.1, color: hexToRgba('#96CCFBF1') },
  { x0: 59.3, y0: 41.0, x1: 62.3, y1: 50.9, color: hexToRgba('#7ADDD6FE') },
];

function sampleIconPixel(u, v) {
  // u, v in [0, 108] — 100% transparent canvas with crisp floating V-Prism + 4 Acoustic Bars
  let col = [0, 0, 0, 0];

  // Center of the faceted V-prism + bars bounding box is (54, 56.15), width ~59, height ~42.9.
  // Scale 1.66x so it fills ~91% of width cleanly with generous breathing margin & zero clipping.
  const fx = (u - 54) / 1.66 + 54;
  const fy = (v - 54) / 1.66 + 56.2;

  for (const f of FACETS) {
    if (pointInPolygon(fx, fy, f.pts)) {
      const g = f.grad;
      col = blendOver(col, sampleLinearGradient(fx, fy, g.x0, g.y0, g.x1, g.y1, g.stops));
    }
  }
  for (const h of HIGHLIGHTS) {
    if (pointInPolygon(fx, fy, h.pts)) {
      col = blendOver(col, h.color);
    }
  }
  for (const b of BARS) {
    if (pointInCapsule(fx, fy, b.x0, b.y0, b.x1, b.y1)) {
      col = blendOver(col, b.color);
    }
  }

  return col;
}

const crcTable = (() => {
  const t = new Uint32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) {
      c = (c & 1) ? (0xedb88320 ^ (c >>> 1)) : (c >>> 1);
    }
    t[n] = c >>> 0;
  }
  return t;
})();

function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c = crcTable[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

function pngChunk(type, data) {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length, 0);
  const typeBuf = Buffer.from(type, 'ascii');
  const crcBuf = Buffer.alloc(4);
  crcBuf.writeUInt32BE(crc32(Buffer.concat([typeBuf, data])), 0);
  return Buffer.concat([len, typeBuf, data, crcBuf]);
}

function encodePng(width, height, rgba) {
  const sig = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 6; // RGBA
  ihdr[10] = 0;
  ihdr[11] = 0;
  ihdr[12] = 0;

  const stride = width * 4;
  const raw = Buffer.alloc((stride + 1) * height);
  for (let y = 0; y < height; y++) {
    const rowOff = y * (stride + 1);
    raw[rowOff] = 0; // filter None
    rgba.copy(raw, rowOff + 1, y * stride, (y + 1) * stride);
  }
  const compressed = zlib.deflateSync(raw, { level: 9 });
  return Buffer.concat([
    sig,
    pngChunk('IHDR', ihdr),
    pngChunk('IDAT', compressed),
    pngChunk('IEND', Buffer.alloc(0)),
  ]);
}

function renderIconPng(size) {
  const ss = size <= 32 ? 6 : 4;
  const rgba = Buffer.alloc(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      let r = 0, g = 0, b = 0, a = 0;
      for (let sy = 0; sy < ss; sy++) {
        for (let sx = 0; sx < ss; sx++) {
          const u = ((x + (sx + 0.5) / ss) / size) * 108;
          const v = ((y + (sy + 0.5) / ss) / size) * 108;
          const p = sampleIconPixel(u, v);
          r += p[0] * p[3];
          g += p[1] * p[3];
          b += p[2] * p[3];
          a += p[3];
        }
      }
      const n = ss * ss;
      const outA = a / n;
      const idx = (y * size + x) * 4;
      if (outA > 1e-4) {
        rgba[idx] = Math.round(Math.min(255, r / a));
        rgba[idx + 1] = Math.round(Math.min(255, g / a));
        rgba[idx + 2] = Math.round(Math.min(255, b / a));
        rgba[idx + 3] = Math.round(Math.min(255, outA * 255));
      }
    }
  }
  return encodePng(size, size, rgba);
}

const LOGO_SVG = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="512" height="512">
  <defs>
    <linearGradient id="f1" x1="24.5" y1="39" x2="44.2" y2="69.8" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#00F0FF"/>
      <stop offset="55%" stop-color="#06B6D4"/>
      <stop offset="100%" stop-color="#2563EB"/>
    </linearGradient>
    <linearGradient id="f2" x1="28" y1="42" x2="54" y2="68" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#67E8F9"/>
      <stop offset="60%" stop-color="#38BDF8"/>
      <stop offset="100%" stop-color="#3B82F6"/>
    </linearGradient>
    <linearGradient id="f3" x1="83.5" y1="39" x2="63.8" y2="69.8" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#9333EA"/>
      <stop offset="55%" stop-color="#6366F1"/>
      <stop offset="100%" stop-color="#4F46E5"/>
    </linearGradient>
    <linearGradient id="f4" x1="82" y1="40" x2="48" y2="77" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#A855F7"/>
      <stop offset="45%" stop-color="#6366F1"/>
      <stop offset="100%" stop-color="#3B82F6"/>
    </linearGradient>
  </defs>
  <g transform="translate(54 54) scale(1.66) translate(-54 -56.2)">
    <path d="M24.5,39.0 L41.5,45.2 L44.2,69.8 Z" fill="url(#f1)"/>
    <path d="M24.5,39.0 L42.0,51.2 L54.0,63.2 L44.2,69.8 Z" fill="url(#f2)"/>
    <path d="M83.5,39.0 L66.5,45.2 L63.8,69.8 Z" fill="url(#f3)"/>
    <path d="M83.5,39.0 L64.8,52.6 L44.2,69.8 L54.0,77.6 L63.8,69.8 Z" fill="url(#f4)"/>
    <path d="M24.5,39.0 L41.5,45.2 L42.0,47.2 L26.8,41.4 Z" fill="#FFFFFF" fill-opacity="0.44"/>
    <path d="M83.5,39.0 L66.5,45.2 L66.0,47.2 L81.2,41.4 Z" fill="#E9D5FF" fill-opacity="0.32"/>
    <rect x="45.8" y="40.0" width="3.0" height="12.0" rx="1.5" fill="#E0F2FE" fill-opacity="0.82"/>
    <rect x="50.3" y="34.7" width="3.0" height="21.6" rx="1.5" fill="#F0FDFA" fill-opacity="0.94"/>
    <rect x="54.8" y="37.5" width="3.0" height="16.6" rx="1.5" fill="#CCFBF1" fill-opacity="0.90"/>
    <rect x="59.3" y="41.0" width="3.0" height="9.9" rx="1.5" fill="#DDD6FE" fill-opacity="0.80"/>
  </g>
</svg>
`;

function buildIco(pngEntries) {
  const count = pngEntries.length;
  const header = Buffer.alloc(6);
  header.writeUInt16LE(0, 0);
  header.writeUInt16LE(1, 2);
  header.writeUInt16LE(count, 4);

  const dir = Buffer.alloc(count * 16);
  let offset = 6 + count * 16;
  pngEntries.forEach(({ size, data }, i) => {
    const off = i * 16;
    dir[off] = size >= 256 ? 0 : size;
    dir[off + 1] = size >= 256 ? 0 : size;
    dir[off + 2] = 0;
    dir[off + 3] = 0;
    dir.writeUInt16LE(1, off + 4);
    dir.writeUInt16LE(32, off + 6);
    dir.writeUInt32LE(data.length, off + 8);
    dir.writeUInt32LE(offset, off + 12);
    offset += data.length;
  });
  return Buffer.concat([header, dir, ...pngEntries.map((e) => e.data)]);
}

function buildIcns(entries) {
  const chunks = entries.map(({ type, data }) => {
    const hdr = Buffer.alloc(8);
    hdr.write(type, 0, 4, 'ascii');
    hdr.writeUInt32BE(8 + data.length, 4);
    return Buffer.concat([hdr, data]);
  });
  const body = Buffer.concat(chunks);
  const top = Buffer.alloc(8);
  top.write('icns', 0, 4, 'ascii');
  top.writeUInt32BE(8 + body.length, 4);
  return Buffer.concat([top, body]);
}

export function generateIcons() {
  fs.mkdirSync(ICONS_DIR, { recursive: true });
  for (const size of [16, 48, 128]) {
    const png = renderIconPng(size);
    fs.writeFileSync(path.join(ICONS_DIR, `icon${size}.png`), png);
  }
  fs.writeFileSync(path.join(ICONS_DIR, 'logo.svg'), LOGO_SVG, 'utf8');
}

export function generateDesktopIcons() {
  const desktopRes = path.resolve(import.meta.dirname, '..', '..', 'desktopApp', 'src', 'desktopMain', 'resources');
  if (!fs.existsSync(desktopRes)) return;
  const p16 = renderIconPng(16);
  const p32 = renderIconPng(32);
  const p48 = renderIconPng(48);
  const p64 = renderIconPng(64);
  const p128 = renderIconPng(128);
  const p256 = renderIconPng(256);
  const p512 = renderIconPng(512);

  fs.writeFileSync(path.join(desktopRes, 'logo.png'), p512);
  fs.writeFileSync(path.join(desktopRes, 'logo_dark.png'), p512);
  fs.writeFileSync(path.join(desktopRes, 'logo.svg'), LOGO_SVG, 'utf8');
  fs.writeFileSync(
    path.join(desktopRes, 'logo.ico'),
    buildIco([
      { size: 16, data: p16 },
      { size: 32, data: p32 },
      { size: 48, data: p48 },
      { size: 64, data: p64 },
      { size: 128, data: p128 },
      { size: 256, data: p256 },
    ]),
  );
  fs.writeFileSync(
    path.join(desktopRes, 'logo.icns'),
    buildIcns([
      { type: 'ic07', data: p128 },
      { type: 'ic08', data: p256 },
      { type: 'ic09', data: p512 },
    ]),
  );
  console.log('Generated 100% transparent Desktop icons (png/svg/ico/icns) in', desktopRes);
}

if (import.meta.url === `file://${process.argv[1].replace(/\\/g, '/')}` || process.argv[1]?.endsWith('generate-icons.mjs')) {
  generateIcons();
  generateDesktopIcons();
  console.log('Generated transparent Veloce icons in', ICONS_DIR);
}
