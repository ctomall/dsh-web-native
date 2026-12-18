import { connect } from './cdp.mjs';

const c = await connect(9333);
console.log('click:', await c.evaluate(`(() => {
  const b = [...document.querySelectorAll('button')].find((x) => x.textContent.trim() === '继续');
  if (!b) return 'no 继续 button';
  b.click();
  return 'clicked ' + (b.outerHTML || '').slice(0, 200);
})()`));
await c.wait(2000);
await c.screenshot('.tmp/dsh-web-ref/refs/home-after.png');
console.log('text:', (await c.evaluate('document.body.innerText')).slice(0, 2000));
console.log('dims:', await c.evaluate('JSON.stringify({w:innerWidth,h:innerHeight,sw:document.documentElement.scrollWidth,sh:document.documentElement.scrollHeight})'));
c.close();
