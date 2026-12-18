import { connect } from './cdp.mjs';

const outName = process.argv[2] || 'reload.png';
const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.send('Page.reload');
await c.wait(5000);
console.log('dims:', await c.evaluate('JSON.stringify({w:innerWidth,h:innerHeight,dpr:devicePixelRatio,sw:document.documentElement.scrollWidth,sh:document.documentElement.scrollHeight})'));
await c.screenshot('.tmp/dsh-web-ref/refs/' + outName);
console.log('text:', (await c.evaluate('document.body.innerText')).slice(0, 2500));
c.close();
