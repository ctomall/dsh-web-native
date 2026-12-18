import { connect } from './cdp.mjs';

const out = '.tmp/dsh-web-ref/refs/';
const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
await c.wait(300);

async function pressEscape() {
  await c.send('Input.dispatchKeyEvent', { type: 'keyDown', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27, nativeVirtualKeyCode: 27 });
  await c.send('Input.dispatchKeyEvent', { type: 'keyUp', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27, nativeVirtualKeyCode: 27 });
  await c.wait(350);
}

async function bodyText() {
  return (await c.evaluate('document.body.innerText')).replace(/\n+/g, ' | ').slice(0, 2000);
}

console.log('initial:', await bodyText());

// 1) switch to 轨迹
let r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.innerText || '').trim() === '轨迹' && x.getBoundingClientRect().width > 0); if (!b) return 'no 轨迹'; b.click(); return 'clicked 轨迹'; })()`);
console.log('轨迹:', r);
await c.wait(900);
await c.screenshot(out + 'int-trajectory.png');
console.log('after 轨迹:', await bodyText());

// back to 对话
r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.innerText || '').trim() === '对话' && x.getBoundingClientRect().width > 0); if (!b) return 'no 对话'; b.click(); return 'clicked 对话'; })()`);
console.log('对话:', r);
await c.wait(600);

// 2) model menu
r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.getAttribute('aria-label') || '') === '请选择模型' || (x.getAttribute('title') || '') === '请选择模型'); if (!b) return 'no model trigger'; b.click(); return 'clicked model trigger'; })()`);
console.log('model:', r);
await c.wait(600);
await c.screenshot(out + 'int-model-menu.png');
console.log('model menu text:', await bodyText());
await pressEscape();

// 3) permission menu
r = await c.evaluate(`(() => { const b = [...document.querySelectorAll('button')].find((x) => (x.getAttribute('aria-label') || '').startsWith('访问模式')); if (!b) return 'no permission trigger'; b.click(); return 'clicked permission: ' + b.getAttribute('aria-label'); })()`);
console.log('permission:', r);
await c.wait(600);
await c.screenshot(out + 'int-permission-menu.png');
console.log('permission menu text:', await bodyText());
await pressEscape();

// 4) type draft into the composer
r = await c.evaluate(`(() => { const e = document.querySelector('[contenteditable="true"]'); if (!e) return 'no editor'; e.focus(); return 'focused ' + (e.innerText || e.textContent || '').slice(0, 50); })()`);
console.log('focus editor:', r);
await c.send('Input.insertText', { text: '你好，测试输入' });
await c.wait(700);
console.log('after typing:', await c.evaluate(`JSON.stringify({ editor: document.querySelector('[contenteditable="true"]')?.innerText, buttons: [...document.querySelectorAll('button')].filter((b) => (b.getAttribute('aria-label') || '').includes('发送')).map((b) => ({ aria: b.getAttribute('aria-label'), disabled: b.disabled, cls: b.className, bg: getComputedStyle(b).backgroundColor, opacity: getComputedStyle(b).opacity })), body: document.body.innerText.slice(0, 800) })`));
await c.screenshot(out + 'int-draft.png');

// clear draft: select all + delete via keyboard events
await c.send('Input.dispatchKeyEvent', { type: 'keyDown', key: 'a', code: 'KeyA', modifiers: 2, windowsVirtualKeyCode: 65, nativeVirtualKeyCode: 65 });
await c.send('Input.dispatchKeyEvent', { type: 'keyUp', key: 'a', code: 'KeyA', modifiers: 2, windowsVirtualKeyCode: 65, nativeVirtualKeyCode: 65 });
await c.send('Input.dispatchKeyEvent', { type: 'keyDown', key: 'Backspace', code: 'Backspace', windowsVirtualKeyCode: 8, nativeVirtualKeyCode: 8 });
await c.send('Input.dispatchKeyEvent', { type: 'keyUp', key: 'Backspace', code: 'Backspace', windowsVirtualKeyCode: 8, nativeVirtualKeyCode: 8 });
await c.wait(300);
console.log('after clear editor:', await c.evaluate(`document.querySelector('[contenteditable="true"]')?.innerText`));
c.close();
