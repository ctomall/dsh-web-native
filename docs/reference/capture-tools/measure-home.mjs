import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);

// Make sure the sidebar is open (we may have left it open in an earlier probe).
let r = await c.evaluate(`(() => {
  const sidebar = [...document.querySelectorAll('button')].find((b) => (b.getAttribute('aria-label') || '') === '收起侧边栏' && b.getBoundingClientRect().width > 0);
  if (!sidebar) {
    const opener = [...document.querySelectorAll('button')].find((b) => (b.getAttribute('aria-label') || '') === '打开侧边栏' && b.getBoundingClientRect().width > 0);
    if (opener) { opener.click(); return 'opened'; }
    return 'no opener';
  }
  return 'already open';
})()`);
console.log('sidebar:', r);
await c.wait(600);
r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].filter((x) => (x.innerText || '').trim() === '新会话' && x.getBoundingClientRect().width > 0); if (!b.length) return 'no new chat'; b[0].click(); return 'clicked new chat ' + b.length; })()`);
console.log('new chat:', r);
await c.wait(1200);
await c.screenshot('.tmp/dsh-web-ref/refs/home-live.png');
console.log((await c.evaluate('document.body.innerText')).slice(0, 1200));

const data = await c.evaluate(`(() => {
  const round = (n) => Math.round(n * 10) / 10;
  const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
  const visible = (e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight; };
  const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','fontSize','lineHeight','fontWeight','overflow','zIndex','left','top','bottom','width','height'];
  const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 160); } return o; };
  const all = [...document.querySelectorAll('body *')].filter(visible);
  const boxes = all.filter((e) => { const b = e.getBoundingClientRect(); const cs = getComputedStyle(e); return b.width > 0 && (b.height >= 20) && (b.width >= 60 || cs.fontSize !== '16px'); }).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 110), rect: rect(e), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 100), style: style(e) }));
  const keys = all.filter((e) => e.matches('button, a, input, [role="button"], [aria-label], [contenteditable="true"], h1, h2')).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 90), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 60), rect: rect(e), style: style(e) }));
  const html = document.documentElement.outerHTML;
  return JSON.stringify({ boxes, keys, html, dims: [innerWidth, innerHeight] });
})()`);
const parsed = JSON.parse(data);
fs.writeFileSync('.tmp/dsh-web-ref/refs/home-metrics.json', JSON.stringify({ boxes: parsed.boxes, keys: parsed.keys, dims: parsed.dims }, null, 2));
fs.writeFileSync('.tmp/dsh-web-ref/refs/home-live-dom.html', parsed.html);
console.log('boxes', parsed.boxes.length, 'keys', parsed.keys.length, 'dims', JSON.stringify(parsed.dims));
console.log('--- keys ---');
for (const k of parsed.keys.slice(0, 40)) console.log(JSON.stringify(k.rect), k.tag, '|', k.aria || '', '|', k.text.slice(0, 50), '|', JSON.stringify(k.style).slice(0, 260));
console.log('--- big boxes ---');
for (const b of parsed.boxes.filter((x) => x.rect[2] >= 150 && x.rect[3] >= 20).slice(0, 40)) console.log(JSON.stringify(b.rect), b.tag + '.' + b.cls.split(' ').slice(-1)[0], '|', b.text.slice(0, 50), '|', JSON.stringify(b.style).slice(0, 350));
c.close();
