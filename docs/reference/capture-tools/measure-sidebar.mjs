import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);

let r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].filter((x) => (x.getAttribute('aria-label') || '') === '打开侧边栏' && x.getBoundingClientRect().width > 0); if (!b.length) return 'no opener'; b[0].click(); return 'clicked ' + b.length; })()`);
console.log('open:', r);
await c.wait(900);
await c.screenshot('.tmp/dsh-web-ref/refs/sidebar-live.png');
console.log((await c.evaluate('document.body.innerText')).slice(0, 2500));

const data = await c.evaluate(`(() => {
  const round = (n) => Math.round(n * 10) / 10;
  const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
  const visible = (e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height > 0 && b.x < innerWidth && b.right > 0; };
  const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','boxShadow','fontSize','lineHeight','fontWeight','overflow','zIndex','left','top','bottom','width','height'];
  const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 160); } return o; };
  const all = [...document.querySelectorAll('body *')].filter(visible);
  const boxes = all.filter((e) => { const b = e.getBoundingClientRect(); return b.width >= 150 || (b.x > 250 && b.width > 20); }).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 110), rect: rect(e), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 80), style: style(e) }));
  const keys = all.filter((e) => e.matches('button, a, input, [role="button"], [role="menu"], [role="dialog"], [aria-label]')).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 90), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 50), rect: rect(e), style: style(e) }));
  const html = document.documentElement.outerHTML;
  return JSON.stringify({ boxes, keys, html });
})()`);
const parsed = JSON.parse(data);
fs.writeFileSync('.tmp/dsh-web-ref/refs/sidebar-metrics.json', JSON.stringify({ boxes: parsed.boxes, keys: parsed.keys }, null, 2));
fs.writeFileSync('.tmp/dsh-web-ref/refs/sidebar-dom.html', parsed.html);
console.log('boxes', parsed.boxes.length, 'keys', parsed.keys.length, 'saved');
console.log('--- big boxes ---');
for (const b of parsed.boxes.filter((x) => x.rect[2] >= 250 && x.rect[3] >= 300).slice(0, 15)) console.log(JSON.stringify(b.rect), b.tag + '.' + b.cls.split(' ').slice(-1)[0], JSON.stringify(b.text.slice(0, 40)), JSON.stringify(b.style).slice(0, 500));
console.log('--- buttons ---');
for (const k of parsed.keys.slice(0, 45)) console.log(JSON.stringify(k.rect), '|', k.tag, k.aria || '', '|', k.text.slice(0, 30), '|', JSON.stringify(k.style).slice(0, 260));
c.close();
