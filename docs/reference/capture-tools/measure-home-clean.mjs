import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);

const close = await c.evaluate(`(() => {
  const buttons = [...document.querySelectorAll('button')].filter((b) => (b.getAttribute('aria-label') || '') === '关闭' && b.getBoundingClientRect().width > 0);
  if (buttons.length) { buttons[buttons.length - 1].click(); return 'closed ' + buttons.length; }
  return 'no dialog';
})()`);
console.log('dialog:', close);
await c.wait(600);
await c.screenshot('.tmp/dsh-web-ref/refs/home-live-clean.png');
console.log((await c.evaluate('document.body.innerText')).slice(0, 700));

const data = await c.evaluate(`(() => {
  const round = (n) => Math.round(n * 10) / 10;
  const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
  const visible = (e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight; };
  const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','boxShadow','fontSize','lineHeight','fontWeight','overflow','zIndex','left','top','bottom','width','height'];
  const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 160); } return o; };
  const all = [...document.querySelectorAll('body *')].filter(visible);
  const boxes = all.filter((e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height >= 20; }).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 110), rect: rect(e), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 100), style: style(e) }));
  const keys = all.filter((e) => e.matches('button, a, input, [role="button"], [aria-label], [contenteditable="true"], h1, h2')).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 90), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 60), rect: rect(e), style: style(e) }));
  const html = document.documentElement.outerHTML;
  return JSON.stringify({ boxes, keys, html });
})()`);
const parsed = JSON.parse(data);
fs.writeFileSync('.tmp/dsh-web-ref/refs/home-clean-metrics.json', JSON.stringify({ boxes: parsed.boxes, keys: parsed.keys }, null, 2));
fs.writeFileSync('.tmp/dsh-web-ref/refs/home-clean-dom.html', parsed.html);
console.log('boxes', parsed.boxes.length, 'keys', parsed.keys.length);
console.log('--- keys ---');
for (const k of parsed.keys.slice(0, 25)) console.log(JSON.stringify(k.rect), k.tag, '|', k.aria || '', '|', k.text.slice(0, 50), '|', JSON.stringify(k.style).slice(0, 320));
console.log('--- largest boxes ---');
for (const b of parsed.boxes.filter((x) => x.rect[2] >= 100 && x.rect[3] >= 24).slice(0, 45)) console.log(JSON.stringify(b.rect), b.tag + '.' + b.cls.split(' ').slice(-1)[0], '|', b.text.slice(0, 60), '|', JSON.stringify(b.style).slice(0, 420));
c.close();
