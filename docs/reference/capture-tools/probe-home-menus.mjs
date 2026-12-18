import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);
console.log('text start:', (await c.evaluate('document.body.innerText')).slice(0, 200).replace(/\n+/g, ' | '));

async function esc() {
  await c.send('Input.dispatchKeyEvent', { type: 'keyDown', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27, nativeVirtualKeyCode: 27 });
  await c.send('Input.dispatchKeyEvent', { type: 'keyUp', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27, nativeVirtualKeyCode: 27 });
  await c.wait(350);
}
async function dump(label) {
  const raw = await c.evaluate(`(() => {
    const vis = (e) => { const r = e.getBoundingClientRect(); const s = getComputedStyle(e); return r.width > 0 && r.height > 0 && s.display !== 'none' && s.visibility !== 'hidden'; };
    const props = ['display','position','backgroundColor','borderRadius','padding','gap','boxShadow','border','color','fontSize','lineHeight','fontWeight','backdropFilter','width','height','zIndex','top','left','overflow'];
    const desc = (e) => { const s = getComputedStyle(e); const r = e.getBoundingClientRect(); return { tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 90), role: e.getAttribute('role'), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 80), rect: [Math.round(r.x*10)/10, Math.round(r.y*10)/10, Math.round(r.width*10)/10, Math.round(r.height*10)/10], style: Object.fromEntries(props.map((p) => [p, String(s[p]).slice(0, 120)])) }; };
    const el = [...document.querySelectorAll('body *')].filter((e) => vis(e) && (e.matches('[role="menu"],[role="menuitem"],[role="menuitemradio"],[role="option"],[role="listbox"],[role="dialog"],[role="menu"]') || (getComputedStyle(e).position === 'fixed' && e.getBoundingClientRect().width > 100)));
    const others = [...document.querySelectorAll('button, [role="button"]')].filter((e) => vis(e) && e.getBoundingClientRect().top > 300).map(desc);
    return JSON.stringify({ el: el.map(desc), others: others.slice(0, 40) });
  })()`);
  const p = JSON.parse(raw);
  console.log('\n### ' + label + ' menu-like=' + p.el.length);
  for (const e of p.el.slice(0, 30)) console.log(e.tag, e.role || '', JSON.stringify(e.rect), JSON.stringify(e.text), '|', JSON.stringify(e.style).slice(0, 480));
  fs.writeFileSync('.tmp/dsh-web-ref/refs/home-' + label + '-menu.json', JSON.stringify(p, null, 2));
  console.log('body text tail:', (await c.evaluate('document.body.innerText')).slice(-700).replace(/\n+/g, ' | '));
}

let r = await c.evaluate(`(() => { const b = document.querySelector('button[aria-label="选择工作区"]'); if (!b) return 'no workspace trigger'; b.click(); return 'clicked workspace'; })()`);
console.log(r);
await c.wait(500);
await c.screenshot('.tmp/dsh-web-ref/refs/home-workspace-menu.png');
await dump('workspace');
await esc();

r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button, [role="button"]')].find((x) => (x.innerText || '').trim() === '标准模式' && x.getBoundingClientRect().width > 0); if (!b) return 'no mode trigger'; b.click(); return 'clicked mode'; })()`);
console.log(r);
await c.wait(500);
await c.screenshot('.tmp/dsh-web-ref/refs/home-mode-menu.png');
await dump('mode');
await esc();
c.close();
