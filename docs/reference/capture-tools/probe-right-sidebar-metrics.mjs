import fs from 'node:fs';
import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
const data = await c.evaluate(`(() => {
  const round = (n) => Math.round(n * 10) / 10;
  const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
  const visible = (e) => { const b = e.getBoundingClientRect(); return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight; };
  const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','fontSize','lineHeight','fontWeight','overflow','zIndex','top','left','width','height'];
  const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 150); } return o; };
  const all = [...document.querySelectorAll('body *')].filter(visible);
  const boxes = all.filter((e) => e.getBoundingClientRect().width > 0 && e.getBoundingClientRect().height > 10).map((e) => ({ tag: e.tagName.toLowerCase(), rect: rect(e), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 100), style: style(e) }));
  const keys = all.filter((e) => e.matches('button, a, input, [role="button"], [aria-label]')).map((e) => ({ tag: e.tagName.toLowerCase(), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 60), rect: rect(e), style: style(e) }));
  return JSON.stringify({ boxes, keys });
})()`);
const p = JSON.parse(data);
fs.writeFileSync('.tmp/dsh-web-ref/refs/right-sidebar-metrics.json', JSON.stringify(p, null, 2));
console.log('keys');
for (const k of p.keys) console.log(JSON.stringify(k.rect), '|', k.aria || '', '|', k.text, '|', JSON.stringify(k.style).slice(0, 220));
console.log('boxes');
for (const b of p.boxes) { if (/开始|工作区文件|新建终端|更多工具|浏览会话|运行命令|分栏|退出全屏|收起右侧/.test(b.text)) console.log(JSON.stringify(b.rect), b.tag, '|', b.text.slice(0,60), '|', JSON.stringify(b.style).slice(0,320)); }
c.close();
