(() => {
  const els = [...document.querySelectorAll('button, [role="button"], [role="treeitem"], [role="option"], li')];
  const el = els.find((e) => (e.innerText || '').trim() === '默认工作区');
  if (!el) return 'not found; candidates: ' + JSON.stringify(els.filter((e) => (e.innerText || '').includes('默认工作区')).slice(0, 10).map((e) => ({ tag: e.tagName, cls: String(e.className).slice(0, 80), text: e.innerText.trim().slice(0, 80) })));
  el.click();
  return 'clicked: ' + el.tagName + ' ' + String(el.className).slice(0, 80);
})()
