import { connect } from './cdp.mjs';
const c = await connect(9333);
await c.setMobile(390, 844, 3);
await c.wait(200);
console.log(await c.evaluate(`(() => { const bs=[...document.querySelectorAll('button')].filter(b => (b.innerText||'').includes('工作区文件') && b.getBoundingClientRect().width>0); if(!bs.length) return 'no files'; bs[0].click(); return 'clicked files'; })()`));
await c.wait(1000);
await c.screenshot('.tmp/dsh-web-ref/refs/right-files.png');
console.log((await c.evaluate('document.body.innerText')).slice(-1200).replace(/\n+/g, ' | '));
c.close();
