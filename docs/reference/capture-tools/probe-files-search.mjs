import fs from 'node:fs';
const ck = JSON.parse(fs.readFileSync('.tmp/dsh-web-ref/refs/cookies.json', 'utf8'));
const cookie = ck.filter((c) => c.name.startsWith('dsh-auth-')).map((c) => c.name + '=' + c.value).join('; ');
const base = 'http://127.0.0.1:53999';
async function rpc(method, args) {
  const res = await fetch(base + '/api/' + method, { method: 'POST', headers: { 'content-type': 'application/json', cookie }, body: JSON.stringify({ type: 'client-request', rpcId: crypto.randomUUID(), method, payload: { args } }) });
  return JSON.parse(await res.text());
}
const list = await rpc('session/list', { _request: {} });
const sid = list.result.value.items[0].sessionId;
const r = await rpc('workspaceFiles/search', { workspaceFileScopeId: sid, request: { query: 'README', excludedPaths: [], includeHidden: false, respectGitignore: true } });
console.log(JSON.stringify(r).slice(0, 2500));
const r2 = await rpc('workspaceFiles/search', { workspaceFileScopeId: sid, request: { query: 'dsh-web-android', excludedPaths: [], includeHidden: false, respectGitignore: true } });
console.log('\npath query:', JSON.stringify(r2).slice(0, 1200));
