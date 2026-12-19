# WS 断网重连真实演练 + 重连后重新同步（v0.119.0，第 122 轮）

## 目的

关闭 gap-realtime：「WS snapshot 初始化与断网重连真实演练」——之前退避重连只有单测（`realtimeReconnectDelayMs`），
没有真正断网演练；且 follow 流断线期间漏掉的事件在重连后没有重新同步。

## 断网方法

- `adb reverse --remove tcp:53999` 不可靠（已建立的 WS 套接字可能继续存活），
- 改用 rooted emulator（`adb -s emulator-5556 root`）的 iptables：
  `iptables -I OUTPUT -p tcp -d 127.0.0.1 --dport 53999 -j REJECT`；恢复用 `-D` 同一规则。
  Host/参考 Chrome 在 PC 上不受影响（prompt 仍可通过 CDP 发送，模拟断线期间别人往会话写了消息）。

## 演练观察（修复前）

1. 加 REJECT 后立即：`DshRealtime: ws failed: EOFException` → `stream ended; reconnect in 2000ms attempt=1`
   → 4000/8000/16000…（exponential backoff）；`DshWorkspace: ws failed: ConnectException` →
   `workspace/follow closed; retry in 1000/2000/4000/8000/10000ms`（封顶 10s）；`DshBackend: selected session load failed: ConnectException`。
2. 断网恢复后：realtime `ws open for session-…` 恢复；workspace baseline 恢复。UI 不崩、历史仍在。
3. **问题**：reconnect 成功后没有重新拉取 `session/page` / `session/projections`。
   `refreshToken++` 只在 for 循环退出（连接失败）时发生；成功连上后 for 循环一直在读，不会触发 HTTP reload。
   follow 流不会重放断线期间的事件 → 断线期间别人产生的消息在 app 里缺失。

## 修复

- `DshRealtimeClient.onOpen`：发送 open 请求后 `events.trySend(JSONObject().put("type","ws-open"))`（同一 Channel 的顺序信号）。
- ChatScreen 的 follow 循环 `when(value.type)` 增 `"ws-open"` 分支：
  log `DshRealtime: ws open -> reload history & projections: <sid>` → `refreshToken += 1`。
  → 触发既有 `LaunchedEffect(connection, selectedSessionId, refreshToken)`：`session/projections` + `session/page`（最多 20 页）
  → `buildTimelineFromHistory` → 与已有 historyRecords 合并去重（seq）。初始连接也会多一次 reload（幂等）。

## 修复后真机验证（emulator-5556，session-57eb4fe0…）

1. 安装重启：`ws open for session-57eb…` → `ws open -> reload history & projections` → `session/projections ok`、`session/page ok`（records=22 mapped=3）。
2. 加 iptables REJECT：ws EOF → reconnect attempt 1/2/3（2000/4000/8000ms）；workspace follow retry、HTTP 加载失败日志。
3. **断线期间**用 CDP 对 57eb 发送 prompt `Reply OK3`（Host 正常处理，app 此时收不到事件）。
4. `iptables -D` 恢复：18:47:20 `ws open for session-57eb…` → `ws open -> reload history & projections` →
   `session/page ok … records=40 mapped=9`（更早 18:46:03 重启后为 records=22 mapped=3；OK2 事件到 seq=30 rows=31）→ `workspace/follow baseline ok`。
5. UI dump 出现 `Reply OK3`、`已完成，用时 1秒`、`OK3`（断线期间漏掉的消息被补回）。之后 prompt 的实时流也正常（上一轮 drill 中 47 tok/s 成功回答）。

42 单测 + assembleDebug 通过（本轮没有新增单测）。

## 未做 / 限制

- 只在 emulator iptables 伪造断网，未做真实移动网络切换/弱网超时；断线期间 app 未显示"离线"提示（沿用旧状态）。
- 重连后的 reload 用 HTTP 全量 page（最多20页），未做基于 seq 的增量补齐；若断线期间产生 >20 页，更早历史需手动加载。
- iptables/adb root 只影响 emulator-5556；规则已删除，反向端口映射 host-22 tcp:53999 仍存在。
