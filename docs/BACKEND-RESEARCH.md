# DSH Web 后端接入调研（backend-api，已开始）

日期：2026-12-18 · 对应 goal round 10 末尾，用户追问「什么时候正式接入 DSH」后立即转入。

## 结论先说

- 前 10 轮做的是 **Compose 界面 + 本地 ChatUiState 样例数据**，**还没有接入真实 DSH**。
- 不是不接：已开始，本轮拿到了 DSH Web 的真实 RPC 协议、认证方式与 `session/list` 返回结构，并验证可以从浏览器外带 cookie 调用成功。
- 下一步（下一轮第一件事）：Android 端 `DshApiClient` → 用真实 `session/list` 替换侧栏写死的会话标题，再取 goal、模型目录、消息流。

## 实测到的协议

参考服务：`dsh web --no-open --port 53999`（隔离 DSH_HOME `.tmp/dsh-ref-home`；**不要连用户真实桌面 host**）。

抓包方式：CDP `Page.addScriptToEvaluateOnNewDocument` 包 `window.fetch` 记录全部请求（`probe-network.mjs` → `refs/network-fetch-log.json`），再读结果。

### 传输形态

- 所有 RPC 都是 `POST <相对路径>`，例如 `POST http://127.0.0.1:53999/api/session/list`，`Content-Type: application/json`。
- 请求体统一为：
  ```json
  {"type":"client-request","rpcId":"<uuid>","method":"session/list","payload":{"args":{"_request":{}}}}
  ```
- 响应：
  ```json
  {"type":"server-response","rpcId":"...","result":{"ok":true,"value":{...}}}
  ```
- URL 是相对页面 `base href="./"` 的 `api/session/list`（抓包记录里没有前导 `/`）；注意 GET 该 URL 返回 404，必须是 POST。
- 用 PowerShell 直接 POST 无认证时 → **401 `unauthorized` (12 bytes)**。
- 从浏览器 CDP `Network.getAllCookies` 取出 `dsh-auth-<随机>`（HttpOnly，domain 127.0.0.1，path /）加到 `Cookie:` 头后，同样的 POST → **200，11,496 bytes**，结构正确。→ 说明只要拿到这个会话 cookie 即可从原生客户端调用，不需要浏览器 JS。cookie 值不写入仓库。

### `POST api/session/list`

请求 `payload.args`：`{"_request":{}}`。响应 `result.value.items[]` 每项字段（实测）：

- `sessionId`（如 `session-<uuid>`）、`updatedAt`（epoch ms）
- `agentAvailable`、`formatStatus`（`current`）、`running`、`blank`
- `cwd`
- `projections`: `{ kind: "sequenced", asOfSeq, values: {...} }`，其中：
  - `sessionListMetadata`: `{ blank, lastPromptAt }`
  - `tokenUsage`: `{ uncachedInputTokens, outputTokens, cacheReadTokens, cacheWriteTokens }`
  - `title`（空白新会话为 null，有历史时为「用安卓原生复刻 dsh 手机端」）
  - `agentPreset`（`standard` / `chat` / `ptc` / `minimal` / `cordis` 或自定义）
  - `goal`: 可能 null；存在时为 `{ goal: {id, revision, objective, phase, maxGoalRounds, roundsStarted, createdAt, updatedAt, activation} }`
  - `workingDirectory`
  - `modelSelection`: `{ lastUsed, next }`
  - `permissions`: `{ currentValue: "workspace-write" }`
  - `agentPresetSelectable`、`inbox:{next-turn,next-step}`、`subagentCatalog`、`subagentTiming`、`subagent`、`agentTeam`、`plan`、`conversationContinuation`、`userQuestions`

### 其它已看到的 RPC（性能条目里）

`api/agentPresets/list`（返回 `presets: [{id, order, isDefault}]` = standard/chat/ptc/minimal/cordis）
`api/goals/get`（args `{agentId: sessionId}` → goal 对象）
`api/settings/describe`、`api/models/catalog`、`api/llm/listProviders`、`api/web/listProviders`、`api/credentials/describe`、`api/permissionPresets/catalog`、`api/commands/list`、`api/skills/list`、`api/schedule/catalog`、`api/pluginInventory/list`、`api/dynamicCordisRunner/inventory`、`api/deviceHub/reportBrowserDetails`、`api/cuaAccess/*`、`api/session/projections`、`api/session/create` 等。

### 认证怎么给 Android 用（待做）

- 浏览器是用带 token 的入口 URL 登录后换到 `dsh-auth-...` HttpOnly cookie。
- 计划：下一步做「连接 DSH」流程（用户输入 DSH 地址 / 从带 token 的入口 URL 登录 → WebView 或原生 GET → 拿到 cookie 存本地）；开发期用 `adb reverse tcp:53999 tcp:53999` 让模拟器访问宿主参考服务，cookie 通过本地调试配置注入（不入库）。
- 本机临时验证：`curl.exe` 带该 cookie POST session/list 返回 200（已完成）。

## 还没做（真实进度）

- Android 数据层 `DshApiClient`（HttpURLConnection + org.json 即可，不需要新增依赖）+ JSON-RPC 类型。
- 接入 app 状态：真实 session 列表 → 侧栏；goal → GoalBar；模型目录 → 模型菜单；消息与工具事件 → 时间线（可能用 SSE/订阅，需要继续抓 transport）。
- 写入/发送消息与流式更新的协议还没研究；`api/session/projections` 等读接口已出现，可下一步先拉真数据。
- 现有 SampleChat / 侧栏标题仍是静态样例 → 接入完成前不要对外声称功能全量可用。

## 证据文件

- `.tmp/dsh-web-ref/refs/network-fetch-log.json`（38 条 fetch，含方法与响应片段）
- `.tmp/dsh-web-ref/refs/session-api-probe.json`（GET 404，用于判断必须 POST）
- `.tmp/test-list2.json`（带 cookie 的 200 响应样本，11,496 bytes；仅本地，不提交）
- 采集脚本：`.tmp/dsh-web-ref/tools/probe-network.mjs`、`probe-api.mjs`、`probe-session-api.mjs`
