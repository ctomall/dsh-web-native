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
const sid = list.result?.value?.items?.find((x) => x.sessionId)?.sessionId;
console.log('sid', sid);
const attempts = [
  { workspaceFileScopeId: sid, path: '.' },
  { workspaceFileScopeId: sid, path: '/' },
  { workspaceFileScopeId: sid, path: 'workspace.json' },
  { workspaceFileScopeId: 'session:' + sid, path: '' },
  { sessionId: sid, path: '' },
  { request: { sessionId: sid, path: '' } },
  { request: { sessionId: sid } },
  { sessionId: sid, path: '.' },
  { sessionId: sid, path: null },
];
for (const args of attempts) {
  const r = await rpc('workspaceFiles/list', args);
  console.log('ARGS', JSON.stringify(args), '=>', JSON.stringify(r).slice(0, 900));
}
