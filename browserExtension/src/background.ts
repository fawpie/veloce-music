const ALLOWED_IMAGE_HOSTS = new Set([
  'lh3.googleusercontent.com',
  'i.ytimg.com',
  'yt3.ggpht.com',
]);

function isAllowedJsonUrl(raw: string): boolean {
  try {
    const u = new URL(raw);
    return u.protocol === 'https:' && u.hostname === 'lrclib.net';
  } catch {
    return false;
  }
}

function isAllowedImageUrl(raw: string): boolean {
  try {
    const u = new URL(raw);
    return u.protocol === 'https:' && ALLOWED_IMAGE_HOSTS.has(u.hostname);
  } catch {
    return false;
  }
}

chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  if (!message || typeof message !== 'object') return false;

  if (message.type === 'FETCH_JSON' && typeof message.url === 'string') {
    if (!isAllowedJsonUrl(message.url)) {
      sendResponse({ ok: false, error: 'Host not allowed' });
      return false;
    }
    fetch(message.url, { headers: { Accept: 'application/json' } })
      .then(async (res) => {
        if (!res.ok) {
          sendResponse({ ok: false, status: res.status });
          return;
        }
        const data = await res.json();
        sendResponse({ ok: true, data });
      })
      .catch(() => sendResponse({ ok: false }));
    return true;
  }

  if (message.type === 'FETCH_IMAGE_DATA_URL' && typeof message.url === 'string') {
    if (!isAllowedImageUrl(message.url)) {
      sendResponse({ ok: false });
      return false;
    }
    fetch(message.url)
      .then(async (res) => {
        if (!res.ok) {
          sendResponse({ ok: false });
          return;
        }
        const buf = await res.arrayBuffer();
        const bytes = new Uint8Array(buf);
        let binary = '';
        const chunk = 0x8000;
        for (let i = 0; i < bytes.length; i += chunk) {
          binary += String.fromCharCode(...bytes.subarray(i, i + chunk));
        }
        const mime = res.headers.get('content-type') || 'image/jpeg';
        sendResponse({ ok: true, dataUrl: `data:${mime};base64,${btoa(binary)}` });
      })
      .catch(() => sendResponse({ ok: false }));
    return true;
  }

  return false;
});
