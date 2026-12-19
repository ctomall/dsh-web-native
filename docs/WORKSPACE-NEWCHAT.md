# 在指定工作区中新建会话（v0.117.0，第 120 轮）

## 之前

- 侧栏顶部「新会话」的内联 `onNewChat` 逻辑会取 `ui.selectedWorkspace` 的 path 作为 `session/create` 的 cwd；
- 但每个工作区行尾的「在…中新建会话」`RowIcon` 是 `clickable {}` 空实现（默认行才有这个图标）。

## 实现

- 把 `onNewChat` 的内联逻辑抽成 ChatScreen 局部函数 `createNewChat(workspaceTitle: String?)`：
  - `chosenWorkspace = workspaceTitle ?: ui.selectedWorkspace`；cwd = `workspacePaths[chosenWorkspace]` → 当前会话 cwd → 任一会话 cwd 兜底；
  - `sessionCreate(cwd, agentPreset)` → `listSessions` → `ui.openChat().copy(selectedSessionId=created, title="新会话", selectedWorkspace=chosenWorkspace, goal 字段清空, timeline 空, historyLoading …)`；
  - log：`session/create ok: <id> preset=… workspace=<title> cwd=<path>`；
  - `conn == null` 时仍 `ui.openHome()`（与原来一致）。
- 侧栏顶部按钮 → `onNewChat = { createNewChat(null) }`；
- 新增 `onWorkspaceNewChat: (String) -> Unit` 一路透传：SidebarDrawer → WorkspaceAndSessions → WorkspaceRow；
  默认工作区的 new-chat `RowIcon` 现在带 `onClick = onNewChat`（`RowIcon` 也补了 onClick 参数，之前写死 `clickable {}`）→ `onWorkspaceNewChat(name)` → `createNewChat(name)`。
- 顶部按钮的原有行为不变。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 开侧栏：`default-workspace` 行仍有 `在“default-workspace”中新建会话`（bounds [644,1390][686,1432]）。
2. 点该图标 → log `session/create ok: session-8dfdadd0-… preset=standard workspace=default-workspace cwd=C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace`
   → `session/projections ok: turns=0 steps=0 …`、`session/page ok … records=3 mapped=0`；UI 标题「新会话」，空聊天页。
3. 侧栏顶部「新会话」按钮回归：`session/create ok: session-57eb4fe0-… preset=standard workspace=default-workspace cwd=…`，UI 同样「新会话」。
4. 42 单测 + assembleDebug 通过。

## 未做 / 限制

- 非默认工作区行的 new-chat 图标没有显示（参考移动测量里只有默认行有这两个图标）；所以「指定工作区」目前只通过默认行验证。
- 未做工作区排序（insertBefore）与 order 帧验证；未做同名冲突错误的真机验证。
