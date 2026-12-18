import fs from 'node:fs';
import { connect } from './cdp.mjs';

const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);

const result = await c.evaluate(`(() => {
  const round = (n) => Math.round(n * 100) / 100;
  const rect = (e) => { const b = e.getBoundingClientRect(); return [round(b.x), round(b.y), round(b.width), round(b.height)]; };
  const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','boxShadow','fontSize','lineHeight','fontWeight','fontFamily','overflow','maxHeight','minHeight','maxWidth','minWidth','height','width','top','bottom','left','right','zIndex','transform','transition','opacity','whiteSpace','textOverflow','overflowY','overflowX'];
  const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible') o[p] = String(v).slice(0, 160); } return o; };
  const desc = (e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 100), rect: rect(e), text: ((e.innerText || '').replace(/\\s+/g, ' ').trim()).slice(0, 60), style: style(e) });
  const chain = (e, max = 14) => { const out = []; let cur = e; for (let i = 0; cur && cur !== document.body && i < max; i++) { out.push(desc(cur)); cur = cur.parentElement; } return out; };
  const all = [...document.querySelectorAll('body *')];
  const exact = (t) => all.filter((e) => (e.textContent || '').trim() === t);
  const contains = (t) => all.filter((e) => (e.textContent || '').includes(t));
  const pickVisible = (list) => {
    for (const e of list) { const b = e.getBoundingClientRect(); if (b.width > 0 && b.height > 0) return e; }
    return list[0];
  };
  const targets = {};
  const queries = {
    header: () => document.querySelector('header'),
    activeTab: () => all.find((e) => e.matches('button') && (e.innerText || '').trim() === '对话'),
    composerEditor: () => document.querySelector('[contenteditable="true"]'),
    assistantMsg: () => pickVisible(contains('你好！有什么我可以帮你的吗？')),
    userBubbleText: () => pickVisible(contains('你可以把 dsh 网页的手机版')),
    processTitle: () => pickVisible(contains('执行了命令，已写入文件，已读取文件等')),
    stopped: () => pickVisible(exact('已停止')),
    goalBar: () => pickVisible(contains('待继续的目标')),
    statPill: () => pickVisible(contains('2 轮 64 步')),
    footer: () => all.filter((e) => { const b = e.getBoundingClientRect(); return b.width > 300 && b.height > 20 && b.bottom >= 840 && b.top > 700; }).slice(-4),
  };
  for (const [name, fn] of Object.entries(queries)) {
    const r = fn();
    if (!r) { targets[name] = null; continue; }
    if (Array.isArray(r)) targets[name] = r.map(desc);
    else targets[name] = chain(r);
  }
  // after pseudo-element of active tab
  const tab = all.find((e) => e.matches('button') && (e.innerText || '').trim() === '对话');
  let after = null;
  if (tab) { const a = getComputedStyle(tab, '::after'); after = { content: a.content, height: a.height, bottom: a.bottom, left: a.left, right: a.right, background: a.backgroundColor, borderRadius: a.borderRadius, position: a.position }; }
  return JSON.stringify({ targets, after });
})()`);

const parsed = JSON.parse(result);
fs.writeFileSync('.tmp/dsh-web-ref/refs/chat-probe.json', JSON.stringify(parsed, null, 2), 'utf8');
console.log(JSON.stringify(parsed, null, 2).slice(0, 20000));
c.close();
