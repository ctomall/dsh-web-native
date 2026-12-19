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

## v0.43.0：消费 assistant-stream 的文本 chunk + 临时流式气泡
- `DshRealtimeClient` 的 Channel 从「只发 event」改为对 `value.type=="event" | "assistant-stream"` 都转发 value。
- 新 `assistantStreamTextChunk(chunk: JSONObject)`：读取 `frame.chunk` 的 type：
  - `text-delta` → `chunk.text`
  - `text-chunks` → `texts[]` 拼起来（持久化 stream 中看到的分组形式）
  - reasoning-delta/finish/其他 → ""（暂不渲染思考与工具 delta）。
- ChatScreen 的 WS 循环：`frame.type=="start"` 清空 streamingText；`"chunk"` 追加 text（log `stream text len=N`）；`"end"` 只记 log；收到 `assistant/message` 事件或 `turn/end` 时清空 streamingText。
- 若 streamingText 非空，TimelineContent 末尾追加一个临时 `ChatTimelineItem.Assistant("ws-streaming", streamingText, gapBefore=12.dp)`；服务端 final `assistant/message` 事件入 timeline 时由正式气泡接替（避免重复）。
- 单测新增 3 条 `DshRealtimeTest`：text-delta、text-chunks 拼接、reasoning/finish 返回空（纯字符串重载，避免 android.jar JSONObject stub），总 **23 条全过**。
- 真机（host 无 API key）：发 streamprobe 后抓到 `stream start attempt=...:27` → `stream end outcome=committed`，以及后续 attempts（错误重试）；没有 text-delta 文本，因此没有真实文本流验证。
- 未做/未验证：成功回答的逐 token 文本渲染；reasoning-delta、tool-call-delta、block-start/end 的临时工具/思考卡片；stream 重连 rebaseline。

## v0.44.0：WebSocket 断线后自动重连 + 重连后 HTTP 补偿
- ChatScreen WS LaunchedEffect 现在 `while (true)`：每次创建一个 DshRealtimeClient → connect → 收完 channel（onFailure/onClosed）→ close → 清 streamingText → `refreshToken += 1`（HTTP 重拉 history/projection 补回断线期间事件）→ `delay(2000)` → 再 connect。
- 日志 `stream ended; reconnect in 2000ms: <sid>`；取消/切会话时 coroutine 取消，finally close 后不会继续 delay。
- 真机启动后仍只有一个 ws open（7 秒内），没有立刻重连循环；23 条单测 + assembleDebug 通过。
- 未真实演练断网后重连成功（没有主动断开 host）；没有指数退避/最大重试限制，delay 固定 2s；断开期间错过的 transient assistant-stream 文本无法从 HTTP 恢复（历史页只含持久化事件）。

## v0.76.0：WS 重连指数退避 + 单测
- ChatScreen 的 session/follow reconnect while-loop 增加 reconnectAttempt：任意帧收到就 reset=0；流结束 → attempt=min(attempt+1,6) → realtimeReconnectDelayMs(attempt)（2s,4s,8s,16s,30s,30s）；log `stream ended; reconnect in Xms attempt=N: <sid>`；新一轮连接成功并收到任意 value 即回到2s。
- 抽出 `internal fun realtimeReconnectDelayMs(attempt)` 到 DshRealtime.kt。
- 新增 DshRealtimeBackoffTest 2 条：翻倍/cap30s、attempt<=0/99 归一化；总单测 26→**28** 全过。assembleDebug + 真机正常启动 ws open 验证。
- 断网演练未成功：移除 adb reverse tcp:53999 后既有 WS 未断开、无 stream ended 日志；恢复 reverse 后正常。因此退避分支目前只有单测覆盖，没有真实失败重连日志；连接仍未离线处理/health 检查。
