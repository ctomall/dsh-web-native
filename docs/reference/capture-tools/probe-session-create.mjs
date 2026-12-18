import fs from 'node:fs';
const ck = JSON.parse(fs.readFileSync('.tmp/dsh-web-ref/refs/cookies.json', 'utf8'));
const cookie = ck.filter((c) => c.name.startsWith('dsh-auth-')).map((c) => c.name + '=' + c.value).join('; ');
const base = 'http://127.0.0.1:53999';
async function rpc(method, args) {
  const res = await fetch(base + '/api/' + method, { method: 'POST', headers: { 'content-type': 'application/json', cookie }, body: JSON.stringify({ type: 'client-request', rpcId: crypto.randomUUID(), method, payload: { args } }) });
  const text = await res.text();
  try { return JSON.parse(text); } catch { return { status: res.status, text: text.slice(0, 500) }; }
}
const list = await rpc('session/list', { _request: {} });
const items = list.result?.value?.items ?? [];
const cwd = items.find((x) => x.cwd)?.cwd;
console.log('cwd', cwd);
const r = await rpc('session/create', { request: { cwd } });
console.log('create result:', JSON.stringify(r).slice(0, 800));
if (r.result?.ok) {
  const after = await rpc('session/list', { _request: {} });
  const it = after.result?.value?.items?.find((x) => x.sessionId === r.result.value.sessionId);
  console.log('created now in list:', !!it, 'blank', it?.blank, 'title', it?.projections?.values?.title, 'seq', it?.projections?.asOfSeq, 'preset', it?.projections?.values?.agentPreset);
  fs.writeFileSync('.tmp/dsh-web-ref/refs/session-create-probe.json', JSON.stringify({ response: r, cwd }, null, 2));
}
