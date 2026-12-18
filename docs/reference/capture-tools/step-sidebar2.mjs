import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.send('Page.reload');
await c.wait(4500);
console.log('after reload text:', (await c.evaluate('document.body.innerText')).slice(0, 600));
const close = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => x.getAttribute('aria-label') === '关闭' && x.closest('[role="dialog"], dialog')); if (!b) return 'no close'; b.click(); return 'closed'; })()`);
console.log('close:', close);
await c.wait(500);
const open = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => x.getAttribute('aria-label') === '打开侧边栏' && x.offsetParent !== null); if (!b) return 'no open'; b.click(); return 'opened'; })()`);
console.log('open:', open);
await c.wait(1100);
await c.screenshot('.tmp/dsh-web-ref/refs/sidebar2.png');
console.log('text:', (await c.evaluate('document.body.innerText')).slice(0, 3000));
c.close();
