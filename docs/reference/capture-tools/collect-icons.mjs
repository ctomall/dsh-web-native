import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Runtime.enable');
const raw = await c.evaluate(`(() => {
  const uses = [...document.querySelectorAll('svg use')];
  const ids = [...new Set(uses.map((u) => (u.getAttribute('href') || u.getAttribute('xlink:href') || '').replace(/^#/, '')).filter(Boolean))];
  const defs = {};
  for (const id of ids) { const sym = document.getElementById(id); if (sym) defs[id] = sym.outerHTML; }
  const ctx = uses.slice(0, 140).map((u) => ({ id: (u.getAttribute('href') || '').replace(/^#/, ''), svg: u.closest('svg')?.outerHTML.slice(0, 300) }));
  return JSON.stringify({ ids, defs, ctx });
})()`);
const parsed = JSON.parse(raw);
fs.writeFileSync('.tmp/dsh-web-ref/refs/icons-used.json', JSON.stringify(parsed, null, 2), 'utf8');
console.log('used icon ids:', parsed.ids.length);
console.log(parsed.ids.join('\n'));
console.log('--- sample symbol html ---');
console.log(String(parsed.defs[parsed.ids[0]]).slice(0, 500));
c.close();
