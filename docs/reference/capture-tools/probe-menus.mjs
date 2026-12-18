import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);

async function escape() {
  await c.send('Input.dispatchKeyEvent', { type: 'keyDown', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27, nativeVirtualKeyCode: 27 });
  await c.send('Input.dispatchKeyEvent', { type: 'keyUp', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27, nativeVirtualKeyCode: 27 });
  await c.wait(400);
}

async function inspect(label) {
  const raw = await c.evaluate(`(() => {
    const vis = (e) => { const r = e.getBoundingClientRect(); const s = getComputedStyle(e); return r.width > 0 && r.height > 0 && s.display !== 'none' && s.visibility !== 'hidden'; };
    const props = ['display','position','backgroundColor','borderRadius','padding','gap','boxShadow','border','color','fontSize','lineHeight','fontWeight','backdropFilter','width','height','zIndex'];
    const desc = (e) => { const s = getComputedStyle(e); const r = e.getBoundingClientRect(); return { tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 90), role: e.getAttribute('role'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 80), rect: [Math.round(r.x*10)/10, Math.round(r.y*10)/10, Math.round(r.width*10)/10, Math.round(r.height*10)/10], style: Object.fromEntries(props.map((p) => [p, String(s[p]).slice(0, 120)])) }; };
    const items = [...document.querySelectorAll('[role="menu"], [role="menuitem"], [role="menuitemradio"], [role="option"], [role="listbox"], [role="dialog"]')].filter(vis).map(desc);
    // take the portal of the popup: elements whose z-index or position fixed near bottom
    const pops = [...document.querySelectorAll('body *')].filter((e) => vis(e) && getComputedStyle(e).position === 'fixed').slice(0, 20).map(desc);
    return JSON.stringify({ items, pops });
  })()`);
  const parsed = JSON.parse(raw);
  console.log('\\n### ' + label + ' items=' + parsed.items.length + ' pops=' + parsed.pops.length);
  for (const i of parsed.items.slice(0, 20)) console.log(' ', i.role, i.tag + '.' + i.cls, JSON.stringify(i.rect), JSON.stringify(i.text), '|', JSON.stringify(i.style).slice(0, 500));
  for (const p of parsed.pops.slice(0, 8)) console.log('  FIXED', p.tag + '.' + p.cls, JSON.stringify(p.rect), '|', JSON.stringify(p.style).slice(0, 300));
  fs.writeFileSync('.tmp/dsh-web-ref/refs/' + label + '-menu.json', JSON.stringify(parsed, null, 2));
}

// permission menu
let r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.getAttribute('aria-label') || '').startsWith('访问模式')); if (!b) return 'missing'; b.click(); return 'clicked'; })()`);
await c.wait(500);
await inspect('permission');
await c.screenshot('.tmp/dsh-web-ref/refs/permission-menu-probe.png');
await escape();

// model menu
r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => x.getAttribute('title') === '请选择模型' || x.getAttribute('aria-label') === '请选择模型'); if (!b) return 'missing'; b.click(); return 'clicked'; })()`);
await c.wait(500);
await inspect('model');
await c.screenshot('.tmp/dsh-web-ref/refs/model-menu-probe.png');
await escape();

c.close();
