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
## v0.490.0 第 379 轮：命令成功后按 Host projection 对账

- v0.482 命令成功后 UI 只保留乐观模式，没有在应用内读回 Host 实际值；若服务端拒绝/归一/竞态，界面可能与 Host 不一致（之前只靠外部 curl 证明）。
- `ChatScreen` 权限菜单协程在 `sessionCommand` 成功 log 之后新增独立 try：调用 `DshApiClient(conn).sessionProjections(sessionId)`，`permissionModeFromWire(projection.permission)` 得实际模式并 log `permission projection after command: <ReadOnly|WorkspaceWrite|FullAccess> session=…`；若仍选同一 session、当前 UI 仍为该乐观 mode 且 actual != mode，则 `ui.selectPermission(actual)` 对账。projection刷新错误单独捕获只 log，不回滚/不误报命令失败（命令已成功）。
- 真机（装含改动 debug，OK 起始 workspace-write）：
  - 权限菜单→仅可查看：log `commands/execute ok: /permission read-only …` 紧接 `permission projection after command: ReadOnly …`；dump 当前仅可查看且时间线新增一条对应「已执行」行。
  - 权限菜单→工作区内修改：log 同名命令成功 + `permission projection after command: WorkspaceWrite …`；dump 当前工作区内修改；重启 OK。
  - `node tools\ui-smoke.mjs`→16 PASS行/exit0；123单测、assembleDebug、lintDebug通过（无新增单测）。
- 限制：对账只处理权限字段，未用 projection 的其它字段刷新；若 projection 读到旧快照可能短暂对账错，下一次刷新/重启纠正；actual null（未知 preset）则保留乐观；失败路径仍只回滚乐观 UI＋Toast，不重新读 Host。
## v0.501.0 第 390 轮：复用既有 commandsExecute，移除重复 sessionCommand

- 纠正 v0.482 的重复实现：DshApiClient 早已有 `commandsExecute(agentId,line,receipts,images): DshCommandOutcome?`（用于输入的斜杠命令，rpcResult+cancellation watch），v0.482 为权限菜单另加了同协议的 `sessionCommand`。本轮删除后者，权限菜单改用 `commandsExecute(sessionId, permissionLine)`：结果 null→unknown/malformed，kind非success→IOException(text)，成功 log 带 kind/text，再走原 sessionProjections 对账。行为/协议不变，少一份重复错误映射。
- 真机重装后 OK（workspace-write）→权限菜单仅可查看：log `commands/execute ok: /permission read-only kind=success text=preset read-only …` + `permission projection after command: ReadOnly …`，dump仅可查看；再选工作区修改→同样 kind=success text=preset workspace-write + projection WorkspaceWrite，dump工作区内修改。ui-smoke 后续加固见 UI-SMOKE-PLUGIN-WAIT.md。
