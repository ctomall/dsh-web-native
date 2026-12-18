import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
console.log(await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].filter((x) => (x.innerText || '').replace(/\\s+/g,' ').trim() === '模型' && x.getBoundingClientRect().width > 0).pop(); if (!b) return 'no models tab'; b.click(); return 'clicked model tab'; })()`));
await c.wait(800);
await c.screenshot('.tmp/dsh-web-ref/refs/settings-models.png');
console.log((await c.evaluate('document.body.innerText')).slice(-1200).replace(/\n+/g, ' | '));
c.close();
