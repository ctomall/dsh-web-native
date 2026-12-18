import fs from 'node:fs';
import { connect } from './cdp.mjs';

const tag = process.argv[2] || 'chat';
const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(400);

const data = await c.evaluate(`(() => {
  const r = (el) => { const b = el.getBoundingClientRect(); return [Math.round(b.x * 10) / 10, Math.round(b.y * 10) / 10, Math.round(b.width * 10) / 10, Math.round(b.height * 10) / 10]; };
  const visible = (el) => { const b = el.getBoundingClientRect(); const cs = getComputedStyle(el); return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight && cs.visibility !== 'hidden' && cs.display !== 'none'; };
  const info = (el) => {
    const cs = getComputedStyle(el);
    return {
      tag: el.tagName.toLowerCase(),
      cls: String(el.className).slice(0, 140),
      text: ((el.innerText || '').replace(/\\s+/g, ' ').trim()).slice(0, 140),
      rect: r(el),
      fg: cs.color, bg: cs.backgroundColor, font: cs.fontSize + '/' + cs.lineHeight + ' w' + cs.fontWeight,
      family: cs.fontFamily.slice(0, 120), radius: cs.borderRadius, padding: cs.padding,
      border: cs.borderWidth + ' ' + cs.borderColor, display: cs.display, position: cs.position,
      overflow: cs.overflow, gap: cs.gap, flexDir: cs.flexDirection, z: cs.zIndex, opacity: cs.opacity,
    };
  };
  const all = [...document.querySelectorAll('body *')].filter(visible);
  const keys = all.filter((e) => e.matches('button, a, input, textarea, [role="button"], [role="tab"], [role="tabpanel"], [role="dialog"], header, nav, main, [contenteditable="true"], [aria-label]'));
  const texts = all.filter((e) => e.children.length === 0 && (e.textContent || '').trim()).map(info);
  const cs = getComputedStyle(document.documentElement);
  const vars = {};
  for (const name of cs) if (name.startsWith('--')) vars[name] = cs.getPropertyValue(name).trim();
  const b = getComputedStyle(document.body);
  return JSON.stringify({
    title: document.title, url: location.href,
    viewport: { w: innerWidth, h: innerHeight, dpr: devicePixelRatio, scrollY: scrollY, docH: document.documentElement.scrollHeight },
    htmlClass: document.documentElement.className, bodyClass: document.body.className,
    body: { bg: b.backgroundColor, color: b.color, font: b.fontFamily, fontSize: b.fontSize, lineHeight: b.lineHeight },
    vars, keys: keys.map(info), leaves: texts.slice(0, 250),
    html: document.documentElement.outerHTML,
  });
})()`);

const outDir = '.tmp/dsh-web-ref/refs';
fs.mkdirSync(outDir, { recursive: true });
const dataObj = JSON.parse(data);
fs.writeFileSync(`${outDir}/${tag}-dom.html`, dataObj.html, 'utf8');
fs.writeFileSync(`${outDir}/${tag}-metrics.json`, JSON.stringify({ ...dataObj, html: undefined }, null, 2), 'utf8');
console.log('viewport', JSON.stringify(dataObj.viewport), 'htmlClass', dataObj.htmlClass);
console.log('body', JSON.stringify(dataObj.body));
console.log('vars', Object.keys(dataObj.vars).length, 'keys', dataObj.keys.length, 'leaves', dataObj.leaves.length, 'htmlbytes', dataObj.html.length);
console.log('--- key elements ---');
for (const k of dataObj.keys) {
  console.log(k.rect.join(','), '|', k.tag, '.' + k.cls.split(' ').slice(-1)[0], '|', k.text.slice(0, 50), '|', k.font, k.fg, k.bg, 'r=' + k.radius);
}
c.close();
