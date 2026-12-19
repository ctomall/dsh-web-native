# workspace/follow 持续增量（v0.112.0，第 115 轮）

## 背景

之前 `DshWorkspaceClient` 只做一次性的 baseline：拿到第一个 `baseline` 帧就 `close()`，
会话置顶/归档集合只在 app 自己调 RPC 成功时本地更新；别的客户端或桌面端改的置顶/归档，
app 看不到。Host 的 `workspace/follow` 实际是长连接：先 baseline 再增量帧。

## 帧结构（从 ref host 实测 + workspace controller 源码）

- `{type:"baseline", value:{items:[{workspaceId,path,title,sessionIds,...}], archivedSessionIds, pinnedSessionIds}}`
- `{type:"pinned", pinnedSessionIds:[...]}`（全量，最新置顶在前）
- `{type:"archived", archivedSessionIds:[...]}`（全量）
- `{type:"upsert", workspace:{...}}` / `{type:"remove", workspaceId}` / `{type:"order", workspaceIds:[...]}`（工作区行变化）

## 实现

- `DshWorkspaceClient(connection, closeAfterBaseline: Boolean = true)`：新增开关。
  `true` 保持原一次性的 baseline-only 行为（`refreshWorkspaces` 用）；`false` 持续转发
  `value` 帧（baseline、pinned、archived，以及 upsert/remove/order —— 遇到后三者重新取 baseline）。
- ChatScreen：
  - `applyWorkspaceBaseline(value)` 解析 items→workspaceTitles/Paths，以及 pinned/archived 两个集合；
    baseline 日志加了 `pinned=… archived=…`。
  - `applyWorkspaceFrame(frame)`：`pinned`/`archived` 帧直接替换对应集合（日志 `workspace/follow pinned: N` /
    `workspace/follow archived: N`）；`upsert`/`remove`/`order` 返回 true → 用 `refreshWorkspaces(conn)` 重取 baseline。
  - `LaunchedEffect(connection)` 换成常驻 follow：`closeAfterBaseline=false`，收到帧就 apply；
    循环 `while(isActive)`，流结束/失败后 `delay(retryMs)` 再连，`retryMs` 1000→2000→4000→8000→10000 封顶，
    收到任意帧重置为 1000。旧的一次性 `refreshWorkspaces` 保留（打开工作区菜单时刷新）。
- 操作失败/连接断开的 warning 走 `DshWorkspace` tag。

## 真机验证（emulator-5556 / 参考 host 副本）

app 先连上（baseline: 8 workspaces pinned=2 archived=8）。**不碰 app**，用 CDP 在参考 host 上对
smoke `session-6322cb72…` 做操作，观察 app 是否自动更新：

1. host `workspace/pinSession` → app log `workspace/follow pinned: 3`；侧栏 smoke 自动跳最前并出现「已置顶」。
2. host `workspace/unpinSession` → log `pinned: 2`；置顶标记消失，smoke 回原位。
3. host `workspace/archiveSession` → log `archived: 9`；smoke 从列表消失；滚到底自动出现「已归档（1）」。
4. host `workspace/unarchiveSession` → log `archived: 8`；已归档区消失，smoke 回到列表。

每次状态都通过 uiautomator dump 验证；验证后参考 host 状态回到基线（pin=2、archive=8）。

## 未做 / 限制

- `upsert/remove/order` 只做「再来一次 baseline」，未做本地增量行更新；未真机验证工作区新增/改名/删除的帧路径。
- 断线重连的退避循环是按 session follow 的旧模式写的，本轮没有做真实断网演练（gap-realtime 仍 pending）；
  `DshWorkspaceClient` 的 OkHttp 层连接失败才会触发；没有额外单测（逻辑在 composable 内）。
- 未做工作区菜单动作（重命名/删除/排序）。
