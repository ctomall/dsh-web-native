# 会话管理 v1 — 置顶 / 取消置顶 / 归档 / 取消归档（v0.110.0，第 113 轮）

## 来源

参考 `dsh-client-ui-workspace` 的 session 菜单（context-menus.tsx）与 `workspace/follow` baseline：
baseline 的 `value` 除 `items` 外还带 `archivedSessionIds` 与 `pinnedSessionIds`（置顶数组最新置顶在前）。
`session/list` 仍会返回已归档会话，所以客户端要自己按 archivedSessionIds 过滤。

## RPC

| 方法 | args | 返回 |
|---|---|---|
| `workspace/pinSession` | `{request:{sessionId}}` | `{pinnedSessionIds:string[]}`（全量） |
| `workspace/unpinSession` | `{request:{sessionId}}` | 同上 |
| `workspace/archiveSession` | `{request:{sessionId, stopActivity?}}` | `{archivedSessionIds:string[]}`（全量） |
| `workspace/unarchiveSession` | `{request:{sessionId}}` | 同上 |

DshApiClient：`workspacePinSession` / `workspaceUnpinSession` / `workspaceArchiveSession(sessionId, stopActivity)` / `workspaceUnarchiveSession`，都 withContext(IO)，数组用 `stringArray(value, key)` 解析。

## 状态与加载

- ChatScreen 新增 `pinnedSessionIds` / `archivedSessionIds` 状态；`refreshWorkspaces` 解析 baseline 的 `pinnedSessionIds` / `archivedSessionIds` 并写入（`LaunchedEffect(connection)` 与打开工作区菜单时刷新）。
- 操作成功用返回值整体替换对应数组（不重拉 baseline）；失败 Toast + `DshWorkspace` warning。
- 归档成功时把该会话在本地的 `running` 置 false（若它是运行中，Host 端已 stopActivity）。

## 侧栏行为

- 置顶会话排在最前（顺序 = pinnedSessionIds 顺序），其余按 session/list 顺序；置顶行左侧显示 pin 图标（content-desc 已置顶）。
- 已归档会话从普通会话列表隐藏，底部出现「已归档（N）」；点开展开「已归档（N）· 收起」，可按同样方式点会话行/菜单。
- 行尾 … 菜单（Dialog）：「置顶会话 / 取消置顶」「重命名」「归档会话 / 取消归档」；已归档行不显示置顶项。
- 重命名沿用原重命名 dialog（由菜单项打开）。
- 归档前确认：非运行中「归档此会话？…归档」；运行中「停止并归档此会话？…停止并归档」，调用 `archiveSession(stopActivity = running)`。
- 纯函数 `orderSidebarSessions` / `archivedSidebarSessions` 放 SidebarDrawer.kt 顶层，单测覆盖。

## 真机验证（隔离模拟器 emulator-5556，参考 host 副本）

用 smoke 会话 `session-6322cb72-…` 完整走查：

1. 初始 baseline：8 workspaces，archived=8（均不在 session/list 中）、pinned=2（均不在 session/list 中）。
2. 打开 smoke 行 … → 菜单出现「置顶会话 / 重命名 / 归档会话」，截图 `chat-v109-session-menu.png`。
3. 点置顶会话 → `DshWorkspace: workspace/pinSession ok: session-6322… pinned=3`；smoke 移到列表最上并出现 content-desc「已置顶」；再开菜单显示「取消置顶」。
4. 点归档会话 → 确认框「归档此会话？」→ 点归档 → `workspace/archiveSession ok: … archived=9`；smoke 从列表消失；滚到底出现「已归档（1）」；点开展示 smoke；其菜单只有「重命名 / 取消归档」。
5. 点取消归档 → `workspace/unarchiveSession ok: … archived=8`；smoke 回到普通列表（仍置顶）。
6. 再开菜单点取消置顶 → `workspace/unpinSession ok: … pinned=2`；恢复基线顺序。

36 单测（新增 SidebarSessionOrderTest 3 条）+ assembleDebug 通过。

## 未做 / 限制

- 未订阅 workspace/follow 增量（archived/pinned 变更只在 baseline 刷新或本端操作时更新）。
- 无「归档所有会话」、视图选项（仅显示已归档/隐藏已归档）的完整筛选菜单，只有可折叠的「已归档」区。
- 无撤销 Toast；运行中会话的「停止并归档」确认文案未在真正 running 的会话上真机执行（只验证了非运行分支）。
- 归档当前选中的会话后仍留在该聊天页（侧栏隐藏），未自动切换/拦截；重命名会话的菜单入口仅验证 dialog 能打开。
