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
console.log('sid', sid);
let tl = await rpc('terminal/list', { sessionId: sid });
console.log('terminal list', JSON.stringify(tl).slice(0, 900));
const id = crypto.randomUUID();
const created = await rpc('terminal/create', { agentId: sid, request: { id, cols: 80, rows: 24 } });
console.log('create', JSON.stringify(created).slice(0, 700));
if (created.result?.ok) {
  const ws = new WebSocket('ws://127.0.0.1:53999/api/remote.mux', { headers: { Cookie: cookie } });
  const streamId = crypto.randomUUID();
  ws.addEventListener('open', () => {
    ws.send(JSON.stringify({ type: 'open', streamId, endpoint: 'terminal/attach', payload: { args: { agentId: sid, id } } }));
  });
  let n = 0;
  ws.addEventListener('message', (e) => {
    console.log('frame', String(e.data).slice(0, 1200));
    if (++n >= 3) { ws.close(); }
  });
  await new Promise((r) => setTimeout(r, 4000));
  ws.close();
}
