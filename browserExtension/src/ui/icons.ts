export const VELOCE_LOGO_SVG = `<svg viewBox="0 0 108 108" width="26" height="26" aria-hidden="true">
  <defs>
    <linearGradient id="vl_f1" x1="24.5" y1="39" x2="44.2" y2="69.8" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#00F0FF"/><stop offset="55%" stop-color="#06B6D4"/><stop offset="100%" stop-color="#2563EB"/>
    </linearGradient>
    <linearGradient id="vl_f2" x1="28" y1="42" x2="54" y2="68" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#67E8F9"/><stop offset="60%" stop-color="#38BDF8"/><stop offset="100%" stop-color="#3B82F6"/>
    </linearGradient>
    <linearGradient id="vl_f3" x1="83.5" y1="39" x2="63.8" y2="69.8" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#9333EA"/><stop offset="55%" stop-color="#6366F1"/><stop offset="100%" stop-color="#4F46E5"/>
    </linearGradient>
    <linearGradient id="vl_f4" x1="82" y1="40" x2="48" y2="77" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#A855F7"/><stop offset="45%" stop-color="#6366F1"/><stop offset="100%" stop-color="#3B82F6"/>
    </linearGradient>
  </defs>
  <rect x="4" y="4" width="100" height="100" rx="24" fill="#091020" stroke="rgba(255,255,255,0.14)" stroke-width="2"/>
  <g transform="translate(54 54) scale(1.26) translate(-54 -56)">
    <path d="M24.5,39.0 L41.5,45.2 L44.2,69.8 Z" fill="url(#vl_f1)"/>
    <path d="M24.5,39.0 L42.0,51.2 L54.0,63.2 L44.2,69.8 Z" fill="url(#vl_f2)"/>
    <path d="M83.5,39.0 L66.5,45.2 L63.8,69.8 Z" fill="url(#vl_f3)"/>
    <path d="M83.5,39.0 L64.8,52.6 L44.2,69.8 L54.0,77.6 L63.8,69.8 Z" fill="url(#vl_f4)"/>
    <rect x="45.8" y="40.0" width="3.0" height="12.0" rx="1.5" fill="#E0F2FE" fill-opacity="0.65"/>
    <rect x="50.3" y="34.7" width="3.0" height="21.6" rx="1.5" fill="#F0FDFA" fill-opacity="0.80"/>
    <rect x="54.8" y="37.5" width="3.0" height="16.6" rx="1.5" fill="#CCFBF1" fill-opacity="0.72"/>
    <rect x="59.3" y="41.0" width="3.0" height="9.9" rx="1.5" fill="#DDD6FE" fill-opacity="0.60"/>
  </g>
</svg>`;

const svg = (body: string, size = 18) =>
  `<svg viewBox="0 0 24 24" width="${size}" height="${size}" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${body}</svg>`;

export const ICONS = {
  home: svg('<path d="M3 10.5 12 3l9 7.5"/><path d="M5 9.5V20a1 1 0 0 0 1 1h4v-6h4v6h4a1 1 0 0 0 1-1V9.5"/>'),
  explore: svg('<circle cx="12" cy="12" r="9"/><polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76"/>'),
  search: svg('<circle cx="11" cy="11" r="7.5"/><path d="m20 20-3.8-3.8"/>'),
  library: svg('<path d="M4 19.5V4.5"/><path d="M9 19.5V4.5"/><path d="m14 5 5.5 14"/>'),
  globe: svg('<circle cx="12" cy="12" r="9"/><ellipse cx="12" cy="12" rx="4" ry="9"/><path d="M3.5 9h17M3.5 15h17"/>'),
  stats: svg('<path d="M4 20V10"/><path d="M10 20V4"/><path d="M16 20v-7"/><path d="M21 20H3"/>'),
  theme: svg('<circle cx="13.5" cy="6.5" r=".7" fill="currentColor"/><circle cx="17.5" cy="10.5" r=".7" fill="currentColor"/><circle cx="8.5" cy="7.5" r=".7" fill="currentColor"/><circle cx="6.5" cy="12.5" r=".7" fill="currentColor"/><path d="M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.9 0 1.7-.7 1.7-1.7 0-.4-.2-.8-.4-1.1-.3-.3-.4-.7-.4-1.1 0-.9.8-1.7 1.7-1.7H17c2.8 0 5-2.2 5-5 0-5-4.5-9.4-10-9.4Z"/>'),
  shield: svg('<path d="M12 3 4 6.5v5.5c0 5 3.4 8.5 8 10 4.6-1.5 8-5 8-10V6.5L12 3Z"/><path d="m9 12 2 2 4-4"/>'),
  settings: svg('<circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51h.01a1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1Z"/>'),
  play: `<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor" aria-hidden="true"><path d="M7.5 4.8a1 1 0 0 1 1.5-.86l11.2 6.8a1 1 0 0 1 0 1.72L9 19.26a1 1 0 0 1-1.5-.86V4.8Z"/></svg>`,
  pause: `<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor" aria-hidden="true"><rect x="6" y="4.5" width="4.2" height="15" rx="1.4"/><rect x="13.8" y="4.5" width="4.2" height="15" rx="1.4"/></svg>`,
  prev: `<svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" aria-hidden="true"><rect x="5" y="5" width="2.4" height="14" rx="1"/><path d="M18.6 5.6a.9.9 0 0 0-1.36-.78L8.4 11.22a.9.9 0 0 0 0 1.56l8.84 6.4a.9.9 0 0 0 1.36-.78V5.6Z"/></svg>`,
  next: `<svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" aria-hidden="true"><rect x="16.6" y="5" width="2.4" height="14" rx="1"/><path d="M5.4 5.6a.9.9 0 0 1 1.36-.78l8.84 6.4a.9.9 0 0 1 0 1.56l-8.84 6.4a.9.9 0 0 1-1.36-.78V5.6Z"/></svg>`,
  shuffle: svg('<path d="M16 3h5v5"/><path d="M4 20 21 3"/><path d="M21 16v5h-5"/><path d="M15 15l6 6"/><path d="M4 4l5 5"/>', 16),
  repeat: svg('<path d="M17 2l4 4-4 4"/><path d="M3 11V9a4 4 0 0 1 4-4h14"/><path d="M7 22l-4-4 4-4"/><path d="M21 13v2a4 4 0 0 1-4 4H3"/>', 16),
  heart: svg('<path d="M19.5 12.57 12 20l-7.5-7.43A5 5 0 0 1 12 5.64a5 5 0 0 1 7.5 6.93Z"/>', 18),
  heartFilled: `<svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" aria-hidden="true"><path d="M19.5 12.57 12 20l-7.5-7.43A5 5 0 0 1 12 5.64a5 5 0 0 1 7.5 6.93Z"/></svg>`,
  thumbUp: svg('<path d="M7 10v11"/><path d="M15 5.88 14 10h5.83a2 2 0 0 1 1.92 2.56l-2.33 8A2 2 0 0 1 17.5 22H4a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h2.76a2 2 0 0 0 1.79-1.11L12 2a3.13 3.13 0 0 1 3 3.88Z"/>', 17),
  thumbDown: svg('<path d="M17 14V3"/><path d="M9 18.12 10 14H4.17a2 2 0 0 1-1.92-2.56l2.33-8A2 2 0 0 1 6.5 2H20a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-2.76a2 2 0 0 0-1.79 1.11L12 22a3.13 3.13 0 0 1-3-3.88Z"/>', 17),
  volume: svg('<polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><path d="M15.54 8.46a5 5 0 0 1 0 7.07"/><path d="M19.07 4.93a10 10 0 0 1 0 14.14"/>', 17),
  volumeMute: svg('<polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><line x1="23" y1="9" x2="17" y2="15"/><line x1="17" y1="9" x2="23" y2="15"/>', 17),
  panelRight: svg('<rect x="3" y="3" width="18" height="18" rx="3"/><line x1="15" y1="3" x2="15" y2="21"/>', 17),
  fullscreen: svg('<path d="M8 3H5a2 2 0 0 0-2 2v3"/><path d="M21 8V5a2 2 0 0 0-2-2h-3"/><path d="M3 16v3a2 2 0 0 0 2 2h3"/><path d="M16 21h3a2 2 0 0 0 2-2v-3"/>', 17),
  exitFullscreen: svg('<path d="M8 3v3a2 2 0 0 1-2 2H3"/><path d="M21 8h-3a2 2 0 0 1-2-2V3"/><path d="M3 16h3a2 2 0 0 1 2 2v3"/><path d="M16 21v-3a2 2 0 0 1 2-2h3"/>', 17),
  chevronLeft: svg('<path d="m15 18-6-6 6-6"/>', 17),
  chevronRight: svg('<path d="m9 18 6-6-6-6"/>', 17),
  chevronDown: svg('<path d="m6 9 6 6 6-6"/>', 16),
  chevronUp: svg('<path d="m18 15-6-6-6 6"/>', 16),
  refresh: svg('<path d="M21 12a9 9 0 1 1-2.64-6.36"/><polyline points="21 3 21 9 15 9"/>', 16),
  sparkles: svg('<path d="m12 3-1.9 5.8a2 2 0 0 1-1.3 1.3L3 12l5.8 1.9a2 2 0 0 1 1.3 1.3L12 21l1.9-5.8a2 2 0 0 1 1.3-1.3L21 12l-5.8-1.9a2 2 0 0 1-1.3-1.3L12 3Z"/>', 16),
  dice: svg('<rect x="3" y="3" width="18" height="18" rx="3"/><circle cx="8.5" cy="8.5" r="1.2" fill="currentColor"/><circle cx="15.5" cy="8.5" r="1.2" fill="currentColor"/><circle cx="12" cy="12" r="1.2" fill="currentColor"/><circle cx="8.5" cy="15.5" r="1.2" fill="currentColor"/><circle cx="15.5" cy="15.5" r="1.2" fill="currentColor"/>', 16),
  music: svg('<path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/>', 15),
  video: svg('<rect x="2" y="6" width="14" height="12" rx="2"/><polygon points="22 8 16 12 22 16 22 8"/>', 15),
  moon: svg('<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79Z"/>', 16),
  gauge: svg('<path d="M12 14l4-4"/><path d="M3.34 19a10 10 0 1 1 17.32 0"/>', 16),
  share: svg('<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/>', 15),
  download: svg('<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>', 16),
  close: svg('<line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>', 16),
  keyboard: svg('<rect x="2" y="5" width="20" height="14" rx="2"/><path d="M6 9h.01M10 9h.01M14 9h.01M18 9h.01M6 13h.01M10 13h.01M14 13h.01M18 13h.01M8 16h8"/>', 16),
  battery: svg('<rect x="2" y="7" width="18" height="10" rx="2"/><line x1="22" y1="11" x2="22" y2="13"/><path d="m11 10-2 2h4l-2 2"/>', 16),
  blend: svg('<circle cx="9" cy="12" r="5"/><circle cx="15" cy="12" r="5"/>', 16),
  trash: svg('<polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>', 15),
  check: svg('<polyline points="20 6 9 17 4 12"/>', 15),
};
