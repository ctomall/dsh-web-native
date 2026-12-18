# 真实投影数据：GoalBar / StatsDock / 标题 / 权限（v0.13.0）

日期：2026-12-18 · goal round 13

## 调通的 RPC

`POST api/session/projections`
args：`{request:{sessionId:"session-…"}}`
→ `value = {kind:"sequenced", asOfSeq:528, values:{…}}`

`values` 里的真实字段（本次目标 session）：

| 字段 | 值 |
| --- | --- |
| `title` | 用安卓原生复刻 dsh 手机端 |
| `goal.goal.objective` | 新建独立的 Kotlin + Jetpack Compose 原生 Android 工程，…（完整目标，91 字） |
| `sessionStats` | `{turns:2, steps:64, llmMs:181290, toolMs:327717, ttftMs:27673, ttftSteps:64, decodeMs:153617, decodeTokens:44431}` |
| `tokenUsage` | `{uncachedInputTokens:118600, outputTokens:44431, cacheReadTokens:7437696, cacheWriteTokens:0}` |
| `contextPressure` | `{pressureTokens:180838, projectedTokens:181573, contextWindow:1048576}` |
| `permissions.currentValue` | `danger-full-access` |

### 派生值（与线上截图逐个对上）

- tok/s = `decodeTokens*1000/decodeMs` = 44431*1000/153617 = **289**
- total = 118600+44431+7437696 = 7,600,727 → **7.6M tok**
- 缓存命中 = cacheRead/(uncached+cacheRead) = 98.43% → **98%**
- 上下文 = pressureTokens/contextWindow = 17.24% → **17%**

## 代码改动

- `DshModels.kt`：新增 `DshProjectionSummary`（12 个原始字段 + `tokensPerSecond/totalTokens/cacheHitPercent/contextPercent` 计算属性）；另新增 `DshHistoryRecord` / `DshHistoryPage`（为下一轮消息渲染准备）。
- `DshApiClient.kt`：
  - 新 `suspend fun sessionProjections(sessionId)` → 解析 `values` 的 sessionStats/tokenUsage/contextPressure/goal/title/permissions；
  - 新 `suspend fun sessionPage(sessionId, beforeSeq=null)` → `session/page`，解析 `records[].event`，返回 cursor/hasMore；currently only logged（**尚未映射成 UI 时间线**）。
- `ChatUiState`：新 `projection: DshProjectionSummary? = null`、`goalObjective: String? = null`。
- `ChatScreen`：`listSessions()` 成功后（先 `title/goalObjective` 从 session 列表回填）→ `sessionProjections(selected)` → 写 projection / title / goalObjective / permission（`danger-full-access` → `PermissionMode.FullAccess`，`workspace-write` → …，`read-only` → …）→ 再调 `sessionPage(selected)` 打 log。
  - `GoalBar(objective = state.goalObjective ?: SampleChat.GOAL_OBJECTIVE)`：真目标接入，未连接时仍样例句。
  - `StatsDock(projection=state.projection)`：真 sessionStats/token/上下文数据；未加载时回退样例字符串。
  - `ChatComposer → InputBar → StatsDock` 的参数传递同步调整。
- 新增 `DshProjectionSummary` 派生值单测。

## 验证

- 模拟器 debug（已登录/已保存 cookie）强杀重启，Logcat：
  ```
  I DshBackend: session/list ok: 8 sessions
  I DshBackend: session/projections ok: turns=2 steps=64 tok/s=289 total=7600727 cache=98% ctx=17% perm=danger-full-access
  I DshBackend: session/page ok: records=336 cursor=528 hasMore=true
  ```
- 截图 `docs/reference/android-screens/chat-v13-projection-data.png`；与 `07-chat-dark.png` 仍 12.47 / 9.6% mean diff——因为原样例就是照着这组真实值写的（数值完全一致，界面像素不变），所以这次是“值来源”替换而不是视觉变化。
- 单测总数 **15** 全过：新增 `projectionDerivedMetricsMatchWebReadouts`。

## 已知限制 / 下一步

- **session/page 只通了客户端和 log**，还没有映射成 ChatTimelineItem 替换 SampleChat。下一轮：用完整 529 条历史（2 页：latest 336 @ cursor528 hasMore=true；beforeSeq=193 → 0..192）写映射：
  - user/message（过滤 `<system-reminder>`）→ User；
  - assistant/message 的 text 内容（全部 64 条里只有 1 条有 text，其余是 reasoning/tool-call）→ Assistant；
  - ask_user_question 的 tool/call + tool/result（seq225/226）→ 用户气泡「第一版范围…」（answers JSON）；
  - 其余工具调用按 turn 聚合成 ProcessSummary（web 上「执行了命令，已写入文件，已读取文件等」）与 turn/end 的 completed/interrupted 状态。
  - 这些显示文案（已完成/已停止/耗时）是 web 客户端从 events 计算出来的，不在 events 原文中；需要用启发式接近。
- `selectSession` 仍只改 selectedSessionId/高亮，不重新拉 projections 也不换正文；下一步接“切换会话加载真实消息”。
- stats 里 `ttftMs`、toolMs 等暂未用；`tokenUsage.cacheWriteTokens` 未参与；`goal.phase` 未用于 GoalBar 显隐（目前 goal 为空时仍显示样例句）。
