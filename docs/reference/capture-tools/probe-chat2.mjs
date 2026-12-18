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
  const props = ['display','position','flexDirection','alignItems','justifyContent','gap','padding','margin','borderRadius','backgroundColor','color','border','boxShadow','fontSize','lineHeight','fontWeight','overflow','maxHeight','maxWidth','minWidth','height','width','top','bottom','left','right','zIndex','opacity','transform','whiteSpace','textOverflow','overflowY','textAlign','verticalAlign'];
  const style = (e) => { const cs = getComputedStyle(e); const o = {}; for (const p of props) { const v = cs[p]; if (v !== '' && v !== 'normal' && v !== 'none' && v !== '0px' && v !== 'auto' && v !== 'visible' && v !== 'rgba(0, 0, 0, 0)') o[p] = String(v).slice(0, 180); } return o; };
  const desc = (e) => ({ tag: e.tagName.toLowerCase(), cls: String(e.className).slice(0, 80), rect: rect(e), style: style(e) });
  function textNodeFor(fragment) {
    const w = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    while (w.nextNode()) { if ((w.currentNode.nodeValue || '').includes(fragment)) return w.currentNode.parentElement; }
    return null;
  }
  const chain = (el, max = 9) => { const out = []; let cur = el; for (let i = 0; cur && cur !== document.body && i < max; i++) { out.push(desc(cur)); cur = cur.parentElement; } return out; };
  const out = {};
  for (const t of ['你好！有什么我可以帮你的吗？','你可以把 dsh 网页的手机版','已停止','执行了命令，已写入文件，已读取文件等','待继续的目标','2 轮 64 步','请选择模型','发消息或创建任务','工作区内修改','17%','7.6M tok','会话面板']) out[t.slice(0, 16)] = chain(textNodeFor(t));
  const bodyAttrs = {}; for (const a of document.body.attributes) bodyAttrs[a.name] = a.value.slice(0, 100);
  const htmlAttrs = {}; for (const a of document.documentElement.attributes) htmlAttrs[a.name] = a.value.slice(0, 100);
  const scrollers = [...document.querySelectorAll('body *')].filter((e) => { const cs = getComputedStyle(e); return /(auto|scroll)/.test(cs.overflowY) && e.scrollHeight > e.clientHeight + 2; }).map((e) => ({ cls: String(e.className).slice(0, 80), rect: rect(e), scrollTop: e.scrollTop, scrollHeight: e.scrollHeight, clientHeight: e.clientHeight }));
  return JSON.stringify({ out, bodyAttrs, htmlAttrs, scrollers });
})()`);

const parsed = JSON.parse(result);
fs.writeFileSync('.tmp/dsh-web-ref/refs/chat-probe2.json', JSON.stringify(parsed, null, 2), 'utf8');
for (const [name, chain] of Object.entries(parsed.out)) {
  console.log('\n## ' + name);
  if (!chain || !chain.length) { console.log('missing'); continue; }
  for (const e of chain) console.log(' ', e.tag + '.' + e.cls.split(' ').filter(Boolean).join('.'), JSON.stringify(e.rect), JSON.stringify(e.style).slice(0, 620));
}
console.log('\nbodyAttrs', JSON.stringify(parsed.bodyAttrs));
console.log('htmlAttrs', JSON.stringify(parsed.htmlAttrs));
console.log('scrollers', JSON.stringify(parsed.scrollers));
c.close();
