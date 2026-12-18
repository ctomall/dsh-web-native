import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
console.log(await c.evaluate(`(() => { const b = [...document.querySelectorAll('[role="menuitem"]')].find((x) => (x.innerText || '').trim() === '设置'); if (!b) return 'no settings menuitem'; b.click(); return 'clicked settings'; })()`));
await c.wait(1200);
await c.screenshot('.tmp/dsh-web-ref/refs/settings-page.png');
console.log((await c.evaluate('document.body.innerText')).slice(0, 1800).replace(/\n+/g, ' | '));
c.close();
