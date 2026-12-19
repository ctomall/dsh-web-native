# WebSocket 实时事件接入 v1（v0.41.0）

## 从参考手机网页抓到的协议

- 页面加载后连 `ws://127.0.0.1:53999/api/remote.mux`（同一 cookie；Chrome 抓帧脚本 `probe-ws.mjs`）。
- 客户端发 JSON 行：
  `{"type":"open","streamId":"<uuid>","endpoint":"session/follow","payload":{"args":{"request":{"address":{"kind":"session","sessionId":"<sid>"},"activate":true,"assistantStream":true,"maxMessages":500,"turnWindow":{"minMessages":50,"minTurns":2}}}}}`
- 服务端 `item` 帧中 `value.type` 可见：`snapshot`（会话初始快照）、`event`（{type,seq,time,data}，与 `session/page` 相同事件）、`projection`（seq+changes）、`assistant-stream`（{frame:{type:start|chunk|end,...}}）；`$events` 的 `emit` 如 `api-session/status`。
- 用 `window.WebSocket` monkeypatch + CDP 抓到：发 `wsprobe` prompt 后立即收到 `agent/inbox/spliced`、`turn/start`、`step/start`、`user/message`、`assistant-stream`（该 host 无 API key，于是 `assistant/attempt`/`llm/retry` 错误重试帧）。

## Android 实现

- `app/build.gradle.kts` 加 `com.squareup.okhttp3:okhttp:4.12.0`。
- 新 `data/DshRealtime.kt`：
  - `DshRealtimeClient(connection, sessionId)`：`ws(s)://<base>/api/remote.mux`，`Cookie: connection.cookie`，OkHttp websocket + 20s ping。
  - onOpen 发上述 `session/follow` open 帧；onMessage 里只取相同 streamId 的 item 且 value.type=="event"，把 event 投进 `Channel<JSONObject>`；onFailure/onClosed 关闭 channel；没有自动重连。`dshHistoryRecordFromRealtimeEvent(event)` 转 `DshHistoryRecord`。
  - ChatScreen `LaunchedEffect(connection, ui.selectedSessionId)`：连接、收集 events，对同一 session 按 seq 去重后并入 `ui.historyRecords`，用 `buildTimelineFromHistory(merged)` 重算 timeline，Log `DshRealtime event <type> seq=<n> rows=<n>`。切会话/连接释放时 `close()`。
  - HTTP 的 projections/page 与轮询仍然保留作兜底/状态；WS 只替换「新事件如何更快到 UI」，尚未去掉轮询。
- 真机验证：
  - 启动后 logcat：`DshRealtime: ws open for session-73391...`。
  - 在 app 输入 `wstest` 发送后，`session/prompt ok` 同时 logcat 出现 `DshRealtime event turn/start seq=595 rows=596`、`user/message seq=598 rows=599`、`assistant/attempt seq=599 rows=600`、`llm/retry ...` 等 19 条（3 秒内）；用户气泡/错误块可显示。
  - 截图：`docs/reference/android-screens/chat-v41-ws.png`。

## 尚未做 / 风险

- `assistant-stream` 的 chunk 文本尚未消费：没有真正的逐 token 流式渲染；只做到「持久化事件 WebSocket 实时入 timeline」。
- 初始 `snapshot` 未用于替代 HTTP 加载；WS 没有重连/退避/重复补偿；没有 `$events` / sessionStatus / projection 的实时 updates。
- 发送后仍有 1.2s HTTP 轮询和 immediate refresh；WS 目前是并行追加。
- 隔离参考 host 无 API key，所以未验证成功生成时文本流、工具流、turn/end 正常结束；只验证到错误重试事件。
- 单测 20 条全过（未新增 WS 单测）。

## v0.42.0：turn/start、turn/end 驱动发送状态
- ChatScreen 的 WS 事件循环现会改 sessions running 状态：
  - `turn/start` → 该 session `running=true`；
  - `turn/end` → `running=false`，若 `sendingSessionId == sid` 立即清空 Stop（不再等 HTTP 轮询 quiet），并 `refreshToken += 1` 重拉 projections+pages，log `turn/end -> Stop cleared & projection refresh: <sid>`。
- 发送后的 HTTP 轮询保留为兜底；循环每次 delay 后若 `sendingSessionId != sid` 就 break（避免 WS 已结束时继续轮询）。
- 真机：启动 log `ws open for session-73391...` → 发 `wsend` → 约 22 秒后（宿主 5 次 retry 的错误 turn）log `turn/end -> Stop cleared & projection refresh: ...`、`event turn/end seq=639 rows=640`；uiautomator 显示「发送消息」已回来、`Stop` 消失。
- 未做/未验证：turn/end 的端到端发生在无 API key 的 host；正常回答 turn 未验；assistant-stream chunk 仍没消费；重连/补偿未做。
