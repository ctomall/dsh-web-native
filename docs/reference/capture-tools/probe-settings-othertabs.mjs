import fs from 'node:fs';
import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
for (const [name, label, file] of [['agent', 'Agent 预设', 'settings-agent'], ['remote', '远程连接', 'settings-remote']]) {
  const r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].filter((x) => (x.innerText || '').replace(/\\s+/g,' ').trim() === ${JSON.stringify(label)} && x.getBoundingClientRect().width > 0).pop(); if (!b) return 'no tab'; b.click(); return 'clicked tab'; })()`);
  console.log(name, r);
  await c.wait(800);
  await c.screenshot('.tmp/dsh-web-ref/refs/' + file + '.png');
  const t = await c.evaluate('document.body.innerText');
  fs.writeFileSync('.tmp/dsh-web-ref/refs/' + file + '-body.txt', t);
  console.log(name, t.slice(-700).replace(/\n+/g, ' | '));
  const data = await c.evaluate(`(() => {
    const round = (n) => Math.round(n * 10) / 10;
    const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
    const visible = (e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight; };
    const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','fontSize','lineHeight','fontWeight','overflow','zIndex','top','left','width','height'];
    const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 160); } return o; };
    const all = [...document.querySelectorAll('body *')].filter(visible);
    const boxes = all.filter((e) => e.getBoundingClientRect().width > 0 && e.getBoundingClientRect().height >= 16).map((e) => ({ tag: e.tagName.toLowerCase(), rect: rect(e), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 100), style: style(e) }));
    const keys = all.filter((e) => e.matches('button, input, [role="button"], [role="switch"], [aria-label]')).map((e) => ({ tag: e.tagName.toLowerCase(), aria: e.getAttribute('aria-label'), role: e.getAttribute('role'), checked: e.getAttribute('aria-checked'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 60), rect: rect(e), style: style(e) }));
    return JSON.stringify({ boxes, keys });
  })()`);
  fs.writeFileSync('.tmp/dsh-web-ref/refs/' + file + '-metrics.json', data);
  console.log(name, 'boxes saved');
}
c.close();
