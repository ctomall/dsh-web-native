import fs from 'node:fs';
import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
// close the session-panel opened accidentally
console.log(await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.innerText || '').trim() === '会话面板' && x.getBoundingClientRect().width > 0); if (!b) return 'no panel toggle'; b.click(); return 'toggled panel'; })()`));
await c.wait(500);
console.log(await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.getAttribute('aria-label') || '') === '更多操作' && x.getBoundingClientRect().width > 0); if (!b) return 'no more'; b.click(); return 'clicked more'; })()`));
await c.wait(500);
await c.screenshot('.tmp/dsh-web-ref/refs/chat-more-menu.png');
console.log((await c.evaluate('document.body.innerText')).slice(-900).replace(/\n+/g, ' | '));
const items = await c.evaluate(`JSON.stringify([...document.querySelectorAll('[role="menu"], [role="menuitem"], [role="menuitemradio"], [role="dialog"]')].filter((e) => e.getBoundingClientRect().width > 0).map((e) => { const r = e.getBoundingClientRect(); return { tag: e.tagName.toLowerCase(), role: e.getAttribute('role'), aria: e.getAttribute('aria-label'), text: (e.innerText || '').replace(/\\s+/g, ' ').trim().slice(0, 140), rect: [r.x, r.y, r.width, r.height].map((n) => Math.round(n * 10) / 10) }; }))`);
console.log(items.slice(0, 5000));
fs.writeFileSync('.tmp/dsh-web-ref/refs/chat-more-menu.json', items);
c.close();
