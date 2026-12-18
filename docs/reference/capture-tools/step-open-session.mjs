import { connect } from './cdp.mjs';

const titleArg = process.argv[2] || '用安卓原生复刻 dsh 手机端';
const outName = process.argv[3] || 'chat-first.png';
const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
const click = await c.evaluate(`(() => {
  const wanted = ${JSON.stringify(titleArg)};
  const els = [...document.querySelectorAll('a,button,[role="button"],[role="treeitem"],div')];
  const el = els.find((e) => (e.innerText || '').trim().startsWith(wanted) && e.getBoundingClientRect().width > 50 && e.getBoundingClientRect().width < 360 && e.children.length < 8);
  if (!el) return 'not found';
  el.click();
  return 'clicked ' + el.tagName + ' ' + String(el.className).slice(0, 100);
})()`);
console.log('click:', click);
await c.wait(5000);
await c.screenshot('.tmp/dsh-web-ref/refs/' + outName);
console.log('text:', (await c.evaluate('document.body.innerText')).slice(0, 2500));
console.log('dims:', await c.evaluate('JSON.stringify({w:innerWidth,h:innerHeight,sw:document.documentElement.scrollWidth,sh:document.documentElement.scrollHeight,url:location.href})'));
c.close();
