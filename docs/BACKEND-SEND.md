# 真实发送消息：`session/prompt` 接入（v0.17.0）

日期：2026-12-18 · goal round 17

## 协议

`POST api/session/prompt`
args：
```json
{"request":{"requestId":"<uuid>","sessionId":"session-…","mode":"queue",
  "content":[{"type":"text","text":"ping2"}],"clientTimeZone":"Asia/Shanghai"}}
```
响应 `result.ok=true, value:{accepted:true}`。前端拿到 accepted 后还需要重新读取 projections / page 才能看到新事件。

## 实现

- `DshApiClient.sessionPrompt(sessionId, text)`：构造 requestId、queue、text content、clientTimeZone → `rpc("session/prompt", args)` → 返回 accepted。
- `ChatScreen`：
  - 新增局部 `refreshToken` 与 `composerScope`；`LaunchedEffect(connection, ui.selectedSessionId, refreshToken)`，发送后通过 `refreshToken++` 触发重载 projections + history。
  - 当已连接且有 selectedSessionId、draft 非空：点发送 → 先乐观清空 draft（防重复点击）→ `sessionPrompt` → 成功后轮询：
    - 每 1200ms 一次 `listSessions` + `refreshToken++`；
    - 用 `running` 判定：连续 2 次非 running（quiet==2）或最多 60 次后停止；
    - 每轮把最新 session 列表写回 ui.sessions（标题/顺序也更新）。
  - 失败（prompt 调用异常）：logcat + 若 draft 为空则恢复文本。
  - 未连接/无 selected：保留原来的样例 `ui.submit(...)` 行为。
- `DshHistoryMapper` 新增 `turn/end reason.kind == "error"` → `ChatTimelineItem.Error(title="处理失败", message=error.message)`。
- 现有 `ChatUiState` 未新增字段；发送状态/刷新计数是 ChatScreen 局部 state。

## 真机验证

参考 host 的隔离 DSH_HOME 没有 DeepSeek API key，所以 prompt 被接收但本轮最终 error 是预期。

1. 先看 `session/list`：一个新的 blank 会话（session-704f…）通过 HTTP `session/prompt` 收到“请只回复：收到”后，session/page 共 21 records，随后用户提示产生；turn/end error = `MISSING_CREDENTIAL`（llm-deepseek no API key for provider route "deepseek-official"）。
2. 模拟器：打开侧栏点该 session（标题「请只回复：收到」）→ 加载真实历史（mapped=2：用户 + 处理失败）。
3. uiautomator 找 EditText（bounds 90,2135..1077,2279），tap → `adb shell input text ping2` → 找到 content-desc=发送消息 的节点（bounds 1005,1509..1053,1557）→ tap。
4. Logcat：
   ```
   I DshBackend: session/prompt ok: session-704f6344-…
   I DshBackend: session/page ok: session=session-704f6344-… pages=1 records=29 mapped=4
   I DshBackend: session/page ok: … records=29 mapped=4   (polling repeat)
   ```
5. 截图 `docs/reference/android-screens/chat-v17-prompt-sent.png`：用户气泡「ping2」+ 23:32 时间；随后是红色圆点「处理失败 llm-deepseek: no API key…」错误块（真实后端错误）；统计更新后为 2 轮 2 步。
6. 单元测试 17 条仍全过（无新增）。

## 限制 / 下一步

- **未验证成功回答**：隔离参考 host 缺少 API Key，只验证到 prompt 被接受 + user/message 落库 + 后端 error block。真实有 key 的 DSH 上应相同流。
- 没有 WebSocket `/api/remote.mux` 流式：现在靠 1.2s 轮询 listSessions + 重载全量 projections/page；最长约 72s（60×1.2s）；轮询每次刷新全量历史，长会话开销大。
- 发送时无 spinner/失败 toast（只清空 draft，错误走 Error block）；无取消（cancel）按钮；无模型选择（还是「请选择模型」）但 session/prompt 依然被接收。
- 本地样例 `ChatUiState.submit` 的“需要选模型”逻辑仅用于未连接状态。
