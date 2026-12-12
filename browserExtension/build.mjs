import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import esbuild from 'esbuild';
import { generateIcons } from './scripts/generate-icons.mjs';

const ROOT = import.meta.dirname;
const DIST = path.join(ROOT, 'dist');
const CHROME_DIR = path.join(DIST, 'chrome');
const FIREFOX_DIR = path.join(DIST, 'firefox');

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

function collectFiles(dir, base = dir) {
  const out = [];
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      out.push(...collectFiles(full, base));
    } else {
      out.push({
        full,
        rel: path.relative(base, full).replace(/\\/g, '/'),
      });
    }
  }
  return out;
}

function createZip(sourceDir, outZipPath) {
  const files = collectFiles(sourceDir);
  const localParts = [];
  const centralParts = [];
  let offset = 0;

  for (const f of files) {
    const nameBuf = Buffer.from(f.rel, 'utf8');
    const raw = fs.readFileSync(f.full);
    const compressed = zlib.deflateRawSync(raw, { level: 9 });
    const crc = crc32(raw);

    const local = Buffer.alloc(30 + nameBuf.length);
    local.writeUInt32LE(0x04034b50, 0);
    local.writeUInt16LE(20, 4); // version needed
    local.writeUInt16LE(0x0800, 6); // UTF-8
    local.writeUInt16LE(8, 8); // deflate
    local.writeUInt16LE(0, 10); // mod time
    local.writeUInt16LE(0x5421, 12); // mod date
    local.writeUInt32LE(crc, 14);
    local.writeUInt32LE(compressed.length, 18);
    local.writeUInt32LE(raw.length, 22);
    local.writeUInt16LE(nameBuf.length, 26);
    local.writeUInt16LE(0, 28);
    nameBuf.copy(local, 30);

    localParts.push(local, compressed);

    const central = Buffer.alloc(46 + nameBuf.length);
    central.writeUInt32LE(0x02014b50, 0);
    central.writeUInt16LE(20, 4);
    central.writeUInt16LE(20, 6);
    central.writeUInt16LE(0x0800, 8);
    central.writeUInt16LE(8, 10);
    central.writeUInt16LE(0, 12);
    central.writeUInt16LE(0x5421, 14);
    central.writeUInt32LE(crc, 16);
    central.writeUInt32LE(compressed.length, 20);
    central.writeUInt32LE(raw.length, 24);
    central.writeUInt16LE(nameBuf.length, 28);
    central.writeUInt16LE(0, 30);
    central.writeUInt16LE(0, 32);
    central.writeUInt16LE(0, 34);
    central.writeUInt16LE(0, 36);
    central.writeUInt32LE(0, 38);
    central.writeUInt32LE(offset, 42);
    nameBuf.copy(central, 46);
    centralParts.push(central);

    offset += local.length + compressed.length;
  }

  const centralDir = Buffer.concat(centralParts);
  const eocd = Buffer.alloc(22);
  eocd.writeUInt32LE(0x06054b50, 0);
  eocd.writeUInt16LE(0, 4);
  eocd.writeUInt16LE(0, 6);
  eocd.writeUInt16LE(files.length, 8);
  eocd.writeUInt16LE(files.length, 10);
  eocd.writeUInt32LE(centralDir.length, 12);
  eocd.writeUInt32LE(offset, 16);
  eocd.writeUInt16LE(0, 20);

  fs.writeFileSync(outZipPath, Buffer.concat([...localParts, centralDir, eocd]));
}

function copyDir(src, dst) {
  fs.mkdirSync(dst, { recursive: true });
  for (const entry of fs.readdirSync(src, { withFileTypes: true })) {
    const s = path.join(src, entry.name);
    const d = path.join(dst, entry.name);
    if (entry.isDirectory()) copyDir(s, d);
    else fs.copyFileSync(s, d);
  }
}

async function build() {
  generateIcons();

  fs.rmSync(DIST, { recursive: true, force: true });
  fs.mkdirSync(CHROME_DIR, { recursive: true });
  fs.mkdirSync(FIREFOX_DIR, { recursive: true });

  const commonBuild = {
    bundle: true,
    minify: true,
    sourcemap: false,
    target: ['chrome120', 'firefox121'],
    legalComments: 'none',
    logLevel: 'info',
  };

  await esbuild.build({
    ...commonBuild,
    entryPoints: {
      content: path.join(ROOT, 'src', 'content.ts'),
      popup: path.join(ROOT, 'src', 'popup', 'popup.ts'),
    },
    format: 'iife',
    outdir: CHROME_DIR,
  });

  await esbuild.build({
    ...commonBuild,
    entryPoints: {
      background: path.join(ROOT, 'src', 'background.ts'),
    },
    format: 'esm',
    outdir: CHROME_DIR,
  });

  // Minify CSS via esbuild
  await esbuild.build({
    entryPoints: {
      veloce: path.join(ROOT, 'src', 'styles', 'veloce.css'),
      popup: path.join(ROOT, 'src', 'popup', 'popup.css'),
    },
    bundle: true,
    minify: true,
    outdir: CHROME_DIR,
  });

  // Static assets into Chrome dir
  fs.copyFileSync(
    path.join(ROOT, 'src', 'popup', 'popup.html'),
    path.join(CHROME_DIR, 'popup.html'),
  );
  copyDir(path.join(ROOT, 'icons'), path.join(CHROME_DIR, 'icons'));

  // Mirror everything to Firefox dir before placing browser-specific manifests
  copyDir(CHROME_DIR, FIREFOX_DIR);

  fs.copyFileSync(
    path.join(ROOT, 'manifests', 'manifest.chrome.json'),
    path.join(CHROME_DIR, 'manifest.json'),
  );
  fs.copyFileSync(
    path.join(ROOT, 'manifests', 'manifest.firefox.json'),
    path.join(FIREFOX_DIR, 'manifest.json'),
  );

  // Zip packages
  const chromeZip = path.join(DIST, 'veloce-extension-chrome.zip');
  const firefoxZip = path.join(DIST, 'veloce-extension-firefox.zip');
  createZip(CHROME_DIR, chromeZip);
  createZip(FIREFOX_DIR, firefoxZip);

  const stat = (p) => `${(fs.statSync(p).size / 1024).toFixed(1)} KB`;
  console.log('\nBuild complete:');
  console.log('  content.js     :', stat(path.join(CHROME_DIR, 'content.js')));
  console.log('  background.js  :', stat(path.join(CHROME_DIR, 'background.js')));
  console.log('  popup.js       :', stat(path.join(CHROME_DIR, 'popup.js')));
  console.log('  veloce.css     :', stat(path.join(CHROME_DIR, 'veloce.css')));
  console.log('  chrome zip     :', stat(chromeZip));
  console.log('  firefox zip    :', stat(firefoxZip));
}

build().catch((err) => {
  console.error(err);
  process.exit(1);
});
