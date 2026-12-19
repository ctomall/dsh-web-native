# 工作区菜单动作：重命名 / 删除 + 侧栏真实工作区列表（v0.116.0，第 119 轮）

## 之前

- `SidebarDrawer` 的工作区列表用的是硬编码 `SIDEBAR_WORKSPACES`（含「默认工作区」），并没有用 `workspace/follow` baseline 的真实工作区；
- 工作区行尾「…」和「在…中新建会话」两个图标是 `clickable {}` 占位。

## 实现

- `ChatScreen.applyWorkspaceBaseline` 额外解析 `item.workspaceId` → `workspaceIds: title→workspaceId`（同时 `workspaceTitles` / `workspacePaths` 仍写）。
- `DshApiClient.workspaceRename(workspaceId, title)` → `workspace/rename {request:{workspaceId,title}}`，返回 `workspace.title`；
  `workspaceDelete(workspaceId)` → `workspace/delete {request:{workspaceId}}`。
- `SidebarDrawer` 新参数：`workspaces: List<String>?`（真实列表，空则回退 SIDEBAR_WORKSPACES 样例）、`defaultWorkspaceTitle`、
  `onRenameWorkspace: suspend (String,String)->String`、`onDeleteWorkspace: suspend (String)->Unit`。
  默认工作区判定：`defaultWorkspaceTitle`（ChatScreen 传首個 title=="default-workspace" 的，否则「默认工作区」）。
- `WorkspaceRow` 所有行都显示「…」→ 打开工作区菜单（Dialog，240dp）：标题 +「重命名工作区」「删除工作区」；默认行仍保留 new-chat 图标。
  - 重命名工作区：300dp Dialog，输入框预填当前 title，保存调 `onRenameWorkspace`，失败在 dialog 内红字显示；busy 禁点。
  - 删除工作区：确认框「删除工作区？」+ 参考文案例：`将把“{name}”从工作区列表中移除。文件夹与会话记录会保留，其会话将显示在“未分组”下。` + 取消/红「删除」。
- ChatScreen 回调：按 title 查 `workspaceIds` → 调 API → log `DshWorkspace: workspace/rename ok: <id> title=…` /
  `workspace/delete ok: <id>` → `refreshWorkspaces(conn)`；如果被重命名的是当前选中工作区，`selectedWorkspace = accepted`。

## 真机验证（emulator-5556，参考 host）

1. 安装重启后打开侧栏：工作区标题是真实 baseline：`erp | llama·… | … | Ctomall | default-workspace`（之前的「默认工作区」不再出现）；
   每行都有「工作区“…”的操作」…。
2. erp 行 … → 菜单「重命名工作区 / 删除工作区」→ 重命名 → 输入框预填 `erp` → 改成 `ERP2`（全大写，避免 Gboard 拼音联想）→ 保存：
   log `workspace/rename ok: 68631ded-… title=ERP2`；随后 baseline `titles=ERP2|…`（来自 handler 的 refresh 与 upsert 帧各一次）。
   之后用 CDP workspace/rename 把 title 还原为 erp，app baseline 回到 `titles=erp|…`。
3. CDP `workspace/create {path:"F:\\dsh-app"}` → app follow 收到 upsert → **自动** refresh baseline 为 9 个工作区 `dsh-app|erp|…`，
   侧栏出现 dsh-app。→ 证明 upsert 帧触发 baseline 重取路径可用。
4. dsh-app 行 … → 删除工作区 → 确认框文案 → 点删除 → log `workspace/delete ok: 26e11aa7-…` → baseline 回到 8 个工作区、dsh-app 从侧栏消失。
5. 截图 `chat-v114-workspace-menu.png`（erp 行菜单）。42 单测 + assembleDebug 通过。

## 未做 / 限制

- 「在…中新建会话」图标仍是空实现（没有按工作区 cwd 新会话的快捷入口）；未做工作区排序（insertBefore）UI、归档所有会话等。
- 工作区同名冲突等错误只会在 dialog 红字显示，未真机验证；upsert/remove 已通过 create/delete 走查，order 帧未专门验证。
- 侧栏默认工作区标题现在是 baseline 的 `default-workspace`（之前样例是「默认工作区」）。
