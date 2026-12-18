import fs from 'node:fs';
import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
console.log(await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.getAttribute('aria-label') || '') === '打开侧边栏' && x.getBoundingClientRect().width > 0); if (!b) return 'no opener'; b.click(); return 'opened'; })()`));
await c.wait(600);
// find the sidebar footer account menu: aria 账号菜单 from earlier measurements
const candidates = await c.evaluate(`JSON.stringify([...document.querySelectorAll('button')].filter((b) => { const r = b.getBoundingClientRect(); return r.x >= 0 && r.y > 760 && r.width > 100; }).map((b) => ({ text: (b.innerText || '').trim().slice(0, 30), aria: b.getAttribute('aria-label'), rect: (() => { const r = b.getBoundingClientRect(); return [r.x, r.y, r.width, r.height].map(Math.round); })() })))`);
console.log(candidates);
console.log(await c.evaluate(`(() => { const bs = [...document.querySelectorAll('button')].filter((b) => { const r = b.getBoundingClientRect(); return r.x >= 0 && r.y > 760 && r.width > 100; }); if (!bs.length) return 'none'; bs[0].click(); return 'clicked footer'; })()`));
await c.wait(500);
await c.screenshot('.tmp/dsh-web-ref/refs/account-menu.png');
console.log((await c.evaluate('document.body.innerText')).slice(-500).replace(/\n+/g, ' | '));
const items = await c.evaluate(`JSON.stringify([...document.querySelectorAll('[role="menu"], [role="menuitem"], [role="menuitemradio"], [role="dialog"]')].filter((e) => e.getBoundingClientRect().width > 0).map((e) => { const r = e.getBoundingClientRect(); return { role: e.getAttribute('role'), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 100), rect: [r.x, r.y, r.width, r.height].map((n) => Math.round(n * 10) / 10) }; }))`);
console.log(items.slice(0, 5000));
fs.writeFileSync('.tmp/dsh-web-ref/refs/account-menu.json', items);
c.close();
