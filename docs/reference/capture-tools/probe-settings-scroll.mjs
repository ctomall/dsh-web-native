import fs from 'node:fs';
import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
const scrollers = await c.evaluate(`JSON.stringify([...document.querySelectorAll('*')].filter(e => e.scrollHeight - e.clientHeight > 100 && e.getBoundingClientRect().width > 200).map(e => ({tag:e.tagName, cls:String(e.className).slice(0,60), y:e.getBoundingClientRect().y, h:e.clientHeight, sh:e.scrollHeight})))`);
console.log('scrollers', scrollers);
for (const [label, top] of [['mid', 500], ['bottom', 1500]]) {
  const r = await c.evaluate(`(() => {
    const cands = [...document.querySelectorAll('*')].filter(e => e.scrollHeight - e.clientHeight > 100 && e.getBoundingClientRect().width > 200);
    const el = cands.sort((a,b) => (b.scrollHeight-b.clientHeight)-(a.scrollHeight-a.clientHeight))[0];
    if (!el) return 'no scroll';
    el.scrollTop = ${top};
    el.dispatchEvent(new Event('scroll', { bubbles: true }));
    return 'scrollTop=' + el.scrollTop + ' scrollHeight=' + el.scrollHeight + ' client=' + el.clientHeight;
  })()`);
  console.log(label, r);
  await c.wait(500);
  await c.screenshot('.tmp/dsh-web-ref/refs/settings-' + label + '.png');
  const data = await c.evaluate(`(() => {
    const round = (n) => Math.round(n * 10) / 10;
    const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
    const visible = (e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight; };
    const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','fontSize','lineHeight','fontWeight','overflow','zIndex','top','left','width','height'];
    const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 160); } return o; };
    const all = [...document.querySelectorAll('body *')].filter(visible);
    const boxes = all.filter((e) => e.getBoundingClientRect().width > 0 && e.getBoundingClientRect().height >= 16).map((e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 80), rect: rect(e), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 100), style: style(e) }));
    const keys = all.filter((e) => e.matches('button, input, [role="button"], [role="switch"], [aria-label]')).map((e) => ({ tag: e.tagName.toLowerCase(), aria: e.getAttribute('aria-label'), role: e.getAttribute('role'), checked: e.getAttribute('aria-checked'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 60), rect: rect(e), style: style(e) }));
    return JSON.stringify({ boxes, keys });
  })()`);
  fs.writeFileSync('.tmp/dsh-web-ref/refs/settings-' + label + '-metrics.json', data);
  const p = JSON.parse(data);
  console.log(label, 'boxes', p.boxes.length, 'keys', p.keys.length);
  const txt = await c.evaluate('document.body.innerText');
  fs.writeFileSync('.tmp/dsh-web-ref/refs/settings-' + label + '-body.txt', txt);
  console.log(txt.slice(-1000).replace(/\n+/g, ' | '));
}
c.close();
