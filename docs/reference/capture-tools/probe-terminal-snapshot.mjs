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
const tl = await rpc('terminal/list', { sessionId: sid });
const t = tl.result.value.find(t => t.state === 'running');
const ws = new WebSocket('ws://127.0.0.1:53999/api/remote.mux', { headers: { Cookie: cookie } });
const streamId = crypto.randomUUID();
ws.addEventListener('open', () => ws.send(JSON.stringify({ type: 'open', streamId, endpoint: 'terminal/attach', payload: { args: { agentId: sid, id: t.id } } })));
ws.addEventListener('message', (e) => {
  const f = JSON.parse(String(e.data));
  if (f.streamId !== streamId || !f.value) return;
  if (f.value.type === 'snapshot') {
    console.log('SEQ', f.value.sequence);
    console.log(f.value.screen);
    ws.close();
  }
});
await new Promise((r) => setTimeout(r, 2500));
ws.close();
