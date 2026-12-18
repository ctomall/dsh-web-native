# 切换会话重新加载真实数据 + 动态标题 / GoalBar 显隐（v0.15.0）

日期：2026-12-18 · goal round 15

## 改了什么

- `ChatScreen` 把“取选中会话数据”从 connection LaunchedEffect 中拆出：
  `LaunchedEffect(connection, ui.selectedSessionId)` → `sessionProjections(selected)` → `sessionPage` 全部分页 → `buildTimelineFromHistory` → `ui.timeline`。
  - 首次：由 list 结果设置 selected 触发（不再重复两次）。
  - 之后：侧栏点另一条 session → `selectedSessionId` 变化 → 自动重新拉。
- `ChatUiState.selectSession(id)`：
  - 点同一条：只关侧栏/菜单，保留 timeline、projection（关闭 sidebar 即返回）。
  - 点不同条：切换 selectedSessionId；`title` 立即用该 session 的 title（无标题 blank 显示「新会话」）；`goalObjective` 取该 session 摘要的 goal；清空 `projection` 与 `timeline` 等新数据。
- `ChatHeader(title = ui.title)` — 标题不再写死「用安卓原生复刻 dsh 手机端」。
- `ChatComposer`：当 `goalObjective == null` 且已载入 sessions（连接态）时**不渲染 GoalBar**（该会话没有 goal）。未连接/sessions 为空仍显示样例目标。
- 底部滚动 effect 改为 `LaunchedEffect(selectedSessionId, timeline.size, scrollState.maxValue)`，切换会话后回到底部。
- 新增 `ChatUiStateTest.selectingDifferentSessionClearsTimelineAndUpdatesTitle`：不同会切换清空 timeline/projection、改 title；同一条保留。单测总数 **16**，全过。

## 真实验证（模拟器）

从侧栏通过 uiautomator 点「湿巾工厂竖屏英文宣传片」（asOfSeq 1102，较小，避免 WhatsApp 10070 条大 session）：

```
I DshBackend: session/projections ok: turns=1 steps=117 tok/s=179 total=32472920 cache=99% ctx=38% perm=danger-full-access
I DshBackend: session/page ok: session=session-1e0a9319-… pages=3 records=1103 mapped=6
```

- 顶栏标题变为「湿巾工厂竖屏英文宣传片」；
- StatsDock 变为 `1 轮 117 步 · …`、`32.5M tok · 缓存 …%`、`38%`（真数据）；
- 因该会话无 goal，GoalBar 隐藏，输入卡片向下贴近原有底部位置；
- 截图 `docs/reference/android-screens/chat-v15-switched-session.png`。

## 当前限制

- 该会话的正文显示仍是**未渲染 Markdown** 的原文（可见 `**质检：**`、`[标题](<C:\…\md>)` 等），下一轮要做 Markdown 渲染。
- 切换时先清空旧 timeline，在拉取完成前会显示空聊天区（无 loading 指示）。
- 一次最多拉 20 页（`pages < 20`）；目前测试的 529 / 1103 条是 2 / 3 页。WhatsApp 这类 asOfSeq 10070 的大会话可能超限/较慢，未测。
- 没有「加载更早」按钮：现在是自动加载到最前面（受 20 页上限）。
- 没有并发/取消保护；快速连点切换时旧请求可能稍后返回（state 会被最后一次覆盖，但 log 会多）。
