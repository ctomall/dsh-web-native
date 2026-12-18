// Minimal Chrome DevTools Protocol helper for DSH web reference capture.
import fs from 'node:fs';
import path from 'node:path';

export async function connect(port = 9333) {
  const list = await (await fetch(`http://127.0.0.1:${port}/json/list`)).json();
  const page = list.find((t) => t.type === 'page');
  if (!page) throw new Error('No page target on CDP port ' + port);
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => {
    ws.addEventListener('open', resolve, { once: true });
    ws.addEventListener('error', (e) => reject(new Error('CDP websocket error: ' + (e.message || 'unknown'))), { once: true });
  });
  let seq = 0;
  const pending = new Map();
  const waiters = new Map();
  ws.addEventListener('message', (event) => {
    const msg = JSON.parse(typeof event.data === 'string' ? event.data : String(event.data));
    if (msg.id) {
      const p = pending.get(msg.id);
      if (p) { pending.delete(msg.id); if (msg.error) p.reject(new Error(JSON.stringify(msg.error))); else p.resolve(msg.result); }
      return;
    }
    const set = waiters.get(msg.method);
    if (set) for (const fn of [...set]) fn(msg.params);
  });
  function send(method, params = {}) {
    return new Promise((resolve, reject) => {
      const id = ++seq;
      pending.set(id, { resolve, reject });
      ws.send(JSON.stringify({ id, method, params }));
    });
  }
  function once(method, timeout = 15000) {
    return new Promise((resolve, reject) => {
      const set = waiters.get(method) || new Set();
      waiters.set(method, set);
      const fn = (params) => { clearTimeout(timer); set.delete(fn); resolve(params); };
      const timer = setTimeout(() => { set.delete(fn); reject(new Error('timeout waiting for ' + method)); }, timeout);
      set.add(fn);
    });
  }
  async function evaluate(expression) {
    const r = await send('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true, userGesture: true });
    if (r.exceptionDetails) throw new Error('evaluate failed: ' + JSON.stringify(r.exceptionDetails.exception || r.exceptionDetails));
    return r.result?.value;
  }
  async function screenshot(file) {
    const { data } = await send('Page.captureScreenshot', { format: 'png', fromSurface: true, captureBeyondViewport: false });
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, Buffer.from(data, 'base64'));
    return file;
  }
  function wait(ms) { return new Promise((r) => setTimeout(r, ms)); }
  async function goto(url, waitMs = 5000) {
    const loaded = once('Page.loadEventFired', 30000).catch(() => null);
    await send('Page.navigate', { url });
    await loaded;
    await wait(waitMs);
  }
  async function setMobile(width = 390, height = 844, dpr = 3) {
    await send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: dpr, mobile: true, screenWidth: width, screenHeight: height });
    await send('Emulation.setTouchEmulationEnabled', { enabled: true, maxTouchPoints: 5 });
    await send('Emulation.setUserAgentOverride', {
      userAgent: 'Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36',
      acceptLanguage: 'zh-CN,zh;q=0.9,en;q=0.8', platform: 'Linux armv8l',
    });
  }
  async function clickPoint(x, y) {
    await send('Input.dispatchMouseEvent', { type: 'mousePressed', x, y, button: 'left', clickCount: 1 });
    await send('Input.dispatchMouseEvent', { type: 'mouseReleased', x, y, button: 'left', clickCount: 1 });
    await wait(500);
  }
  return { send, once, evaluate, screenshot, wait, goto, setMobile, clickPoint, close: () => ws.close(), page };
}

export function abs(p) { return new URL(p, 'file:///' + process.cwd().replaceAll('\\', '/') + '/').pathname.replace(/^\/([A-Za-z]:)/, '$1'); }
