# Chat 更多菜单：创建分支会话 v1（v0.71.0）

## API

- `DshApiClient.sessionFork(sessionId)` → RPC `session/fork {request:{sessionId}}`，读 `result.value.sessionId`。
- 无 atSeq → host 选择 latest completed-turn prefix（最新完整轮边界），不是整段未完成 turn；结果是新 Session，不修改源 Session。

## UI

- ChatMoreMenu 新增第四行「创建分支会话」，菜单高度 191dp → 225dp（多一行34dp）。
- 点击后 `onDismiss()` 关闭菜单；`ChatScreen` 传 onForkSession：
  - 若 selectedSessionId/connection 缺失 → Toast「当前会话不可创建分支」；
  - `composerScope.launch` 调 sessionFork；成功 log `session/fork ok: <src> -> <new>`，Toast「已创建分支会话」，`ui = ui.selectSession(newId)`（触发已有历史加载 effect 并刷新 WS）；
  - 失败 log `session/fork failed` + Toast「创建分支会话失败：…」。
- 没有新图标：复用 copyOutlineRegular（v1 视觉临时）。

## 真机验证（dark）

- 当前 session `session-73391e98…` → 更多操作 → uiautomator「创建分支会话」bounds [702,468][1104,528] → 点击
- log：
  - `session/fork ok: session-73391e98-… -> session-f32ae7b8-9001-41f9-aa46-8516eb92acf6`
  - `session/projections ok: turns=8 steps=70 …`
  - `session/page ok: session=session-f32ae7b8-… pages=2 records=667 mapped=20`
  - 原 session records=666；fork 多 1 条 fork 边界事件，历史已切到新 session。
- 截图 `chat-v71-fork-menu.png` 展示更多菜单含「创建分支会话」。
- 26 单测 + assembleDebug 通过。

## 未做 / 限制

- sessions 列表不会立刻本地追加；下次打开侧栏时 effect 会重新 session/list 获取（新 fork 通常会出现）。
- 无确认 dialog / 进行中 loading 状态 / 防连续点击；fork 时如正在发送未强制取消旧 sendingSessionId（v1 未处理）。
- 只支持最新完整轮边界；不支持自定义 atSeq、side origin、选择指定消息 fork。
- fork 后 title 来自 projections（host 复制的源标题），不是新名称；UI 没有显式「分支」标记。
