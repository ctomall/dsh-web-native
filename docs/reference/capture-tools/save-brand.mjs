import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
const raw = await c.evaluate(`(() => {
  const b = [...document.querySelectorAll('button[aria-label="新建会话"]')].find((x) => x.getBoundingClientRect().x < 30);
  const out = [...b.querySelectorAll('svg')].map((s) => ({ w: s.getAttribute('width'), h: s.getAttribute('height'), vb: s.getAttribute('viewBox'), cls: String(s.parentElement.className), html: s.outerHTML }));
  const texts = [...b.querySelectorAll('*')].filter((e) => e.children.length === 0 && (e.textContent || '').trim()).map((e) => ({ text: e.textContent.trim(), cls: String(e.className), rect: (() => { const r = e.getBoundingClientRect(); return [r.x, r.y, r.width, r.height]; })(), font: getComputedStyle(e).font, fontFamily: getComputedStyle(e).fontFamily, letterSpacing: getComputedStyle(e).letterSpacing, color: getComputedStyle(e).color }));
  return JSON.stringify({ out, texts, full: b.outerHTML.length });
})()`);
const p = JSON.parse(raw);
fs.writeFileSync('.tmp/dsh-web-ref/refs/brand-svgs.json', JSON.stringify(p, null, 2));
for (const s of p.out) console.log('svg', s.w, s.h, s.vb, 'html', s.html.length, 'class', s.cls.slice(0, 80));
console.log('texts', JSON.stringify(p.texts));
c.close();
