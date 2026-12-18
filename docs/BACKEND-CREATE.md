# 真实「新会话」创建（v0.26.0）

- 协议：`POST /api/session/create`，body `args = { request: { cwd?, workspaceId?, sessionId?, agentPreset? } }`。
  - 来自安装包 `dsh-api-session-controller` 的 `SessionCreateRequest` 类型（JSON schema，字段均可选；`workspaceId` 与 `cwd` 互斥）。
  - 成功返回 `{ sessionId, agentPreset? }`。
- 参考宿主实测（`.tmp/dsh-web-ref/tools/probe-session-create.mjs`）：
  - `session/create` with `{request:{cwd:"C:\\Users\\...\\default-workspace"}}` → `{sessionId:"session-aff303c2-...",agentPreset:"standard"}`。
  - 随后 `session/list` 出现该会话：blank=true，title=null，asOfSeq=2，preset=standard。
- Android 实现：
  - `DshApiClient.sessionCreate(cwd, agentPreset?)` 调 `session/create`（cwd 来自当前选中会话或首条有 cwd 的会话；没有 workspaceId 时用 cwd）。返回 sessionId。
  - 侧栏「新会话」点击：无连接时仍 `openHome()`；有连接时用协程调用 `sessionCreate`（`Log.i DshBackend session/create ok: <id>`），成功后 `listSessions()` 刷新列表，`openChat()` 并选中新 sessionId，清空 projection/timeline/goal/title → 「新会话」，设置 `historyLoading=true`（v0.25 的加载态）。
  - 新空白会话的 `session/projections` + `session/page` 随后自动加载（内容为空只显示底部 0 轮/0 步统计等）。
  - 失败：`backendStatus=Failed("创建会话失败：…")` 并返回 chat。
- 验证：debug 安装 → 开侧栏 → uiautomator 点「新会话」→ logcat：
  - `session/list ok: 9 sessions`（创建前的列表）
  - `session/create ok: session-bbd9538c-...`
  - `session/page ok: session-bbd9538c-... pages=1 records=3 mapped=0`
  - 结果为「新会话 / 对话 / 轨迹 / 请选择模型 / 0 轮 0 步 · 0 tok/s / 0 tok · 缓存命中 0% / 0%」，侧栏已自动关闭。
- 单测 20 条仍通过（sessionCreate 走真接口，没有单测）。

## 仍未做

- 新会话默认 agent preset / workspace 由宿主默认（cwd）；没有 workspace 列表/工作区切换。
- 未做「取消、删除、归档」等；空会话重发提示仍要手动选择模型（当前 model 菜单是静态）。
- 没有显式「创建中」禁用/错误弹窗；错误仅 backendStatus。
