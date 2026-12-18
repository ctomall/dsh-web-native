import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);

const close = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => x.getAttribute('aria-label') === '关闭' && x.closest('[role="dialog"], dialog')); if (!b) return 'no close'; b.click(); return 'closed'; })()`);
console.log('close:', close);
await c.wait(900);
await c.screenshot('.tmp/dsh-web-ref/refs/home-empty.png');
console.log('home text:', (await c.evaluate('document.body.innerText')).slice(0, 1500));

const open = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => x.getAttribute('aria-label') === '打开侧边栏' && x.offsetParent !== null); if (!b) return 'no open'; b.click(); return 'opened ' + b.className; })()`);
console.log('open:', open);
await c.wait(1200);
await c.screenshot('.tmp/dsh-web-ref/refs/sidebar.png');
console.log('sidebar text:', (await c.evaluate('document.body.innerText')).slice(0, 3000));
console.log('sidebar links:', await c.evaluate(`JSON.stringify([...document.querySelectorAll('a,[role="listitem"],nav button')].slice(0,50).map(x => (x.innerText||'').replace(/\\s+/g,' ').slice(0,90)).filter(Boolean))`));
c.close();
