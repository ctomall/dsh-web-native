# 当前会话权限菜单真正切 Host：commands/execute /permission（v0.482.0，第 371/484 轮）

- 上一个 docs-sync 点出的真实缺口：`ChatScreen` 权限菜单 `onSelect = { ui.selectPermission(it) }` 只改本地 `ChatUiState.permission`，没有修改 Host 会话权限；参考实现 `PermissionSelect` 的 `select` → `live.command('/permission <preset>')`。
- 参考源码 + 带认证的本地只读/受控探针确认 wire：
  - `POST /api/commands/execute`，RPC method `commands/execute`，args `{ agentId:<sessionId>, line:'/permission read-only', submittedAttachments:[] }`；
  - 返回 `value.result.kind == "success"`，例如 `text: "preset read-only"`；后续 `session/list` 的 `projections.values.permissions.currentValue` 变为 `read-only`。
- `DshApiClient.sessionCommand(sessionId,line)`：以现有 rpc 调 `commands/execute`，读取 `value.result`，`kind != success` 抛 IOException(error text)；成功返回结果文本。
- `ChatScreen` 权限菜单 `onSelect`：
  - 先做原乐观本地 `ui.selectPermission(mode)`（菜单立刻关、UI 立即选中）；
  - 若 `connection` 与 `ui.selectedSessionId` 都有，`composerScope.launch` 调 `DshApiClient(conn).sessionCommand(sid, "/permission <wire>")`，成功 log `DshBackend: commands/execute ok: /permission <wire> session=<sid>`；
  - 失败 log + Toast「权限切换失败：…」，仅当仍选同一会话且同一模式时回滚到 previous；Full access 仍由外层共享风险确认先拦截；离线/未选会话保留原本地行为。
  - `permissionModeToWire` 改为 internal 供测试：ReadOnly→read-only、WorkspaceWrite→workspace-write、FullAccess→danger-full-access。
- 新增 `ChatUiStateTest.mapsPermissionModesToHostCommandArgumentValues` 1条，**总单测121→122**。
- 真机（安装 v0.481.0 临时构建，Host OK 会话此前经 authenticated curl 置为 read-only）：
  - App 打开 OK → dump `访问模式，当前：仅可查看`（Host projection 展示生效）。
  - 点权限菜单→选「工作区内修改」→ logcat `DshBackend: commands/execute ok: /permission workspace-write session=session-57eb4fe0-4b00-49a2-97c4-68f220559daf`；dump 更新为「当前：工作区内修改」。
  - 直接只读查询 Host `session/list`：OK session `projections.values.permissions.currentValue=workspace-write`, `asOfSeq=213`；Host 实际已切回（不是仅本地）。
  - 重启回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；122单测、assembleDebug、lintDebug通过。
- 限制：仅内置三模式（无 auto）；失败回滚仅乐观 UI，命令若半成功而网络超时可能需刷新确认；未专门验证 `/permission` 在 Host 历史中生成的 command/run 节点在本 App 时间线的显示（仅权限 projection 与状态已读回）；命令需 active/retained 会话，已归档无活动绑定不在本入口。
