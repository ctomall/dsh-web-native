# 已有终端列表 + 重新 attach（v0.122.0，第 125 轮）

## 之前

- 右侧边栏「开始」只有「新建终端」卡片；`TerminalPanel` 每次进入都会 `terminalCreate` 新开一个终端（v0.62 的设计），
  没有入口看到/回到已经在运行的终端。`DshApiClient.terminalList(sessionId)` 已有但没被使用。
- Host `terminal/list {sessionId}` → `[{id,title,cwd,cols,rows,state,exitCode,origin,control}]`；`terminal/attach` 可按 id attach（DshTerminalClient 已支持）。

## 实现

- `RightSidebarContent` 新增状态 `runningTerminals` / `terminalListError` / `terminalAttachId`。
  在开始页可见时（`LaunchedEffect(startScopeId, connection, terminalOpen, browserOpen)`，terminalOpen/browserOpen 时跳过）：
  `DshApiClient.terminalList(scopeId)` → `runningTerminals`；log
  `DshTerminal: terminal/list ok: count=N <id8>:<state>,…`；失败 log `terminal/list failed: …`。
- 开始页 Column 加 `.verticalScroll(rememberScrollState())`（内容变多时不裁切）。
- 「新建终端」卡片后：`runningTerminals` 非空 → 标题「继续已有终端（N）」+ 最多 3 张 `RightToolCard`
  （title=term.title.ifBlank { 终端 id8 }，subtitle=`${state} · ${id8}`）；点击 → `terminalAttachId = term.id; terminalOpen = true`。
- `TerminalPanel(..., initialTerminalId: String? = null)`：`terminalId` 初始为 `initialTerminalId`；已有 id 时不调用 `terminalCreate`，
  直接 `DshTerminalClient(conn, scopeId, terminalId)` attach。`新建终端` 卡片点击先把 `terminalAttachId = null` 再开面板（仍新建）；关闭标签时清 attachId。

## 真机验证（emulator-5556，参考 host，session-57eb）

1. CDP `terminal/create` 两次（id `21560ee2-…`、`5947d109-…`）→ `terminal/list` 两者 running。
2. 打开右侧边栏「开始」：log `terminal/list ok: count=2 21560ee2:running,5947d109:running`；
   UI 有「继续已有终端（2）」+ 两张 `cmd.exe / running · 21560ee2/5947d109` 卡片。
3. 点第一张 → log `ws open terminal=21560ee2-5188-4c65-9e77-f9b706e4026a`（不是新 id）、
   `snapshot sequence=4 screen=147 chars` → UI 显示 Windows cmd banner 与原 cwd（说明 attach 到同一运行终端）。
4. 点 + 回到开始 →「新建终端」→ 新 id `2cbf845c-820c-4c2f-9814-81d2f7a37f9d`（`ws open terminal=2cbf…`、snapshot seq=0），没有复用已有终端。
5. 再 + 回开始：`terminal/list ok: count=3 …21560ee2:running,5947d109:running,2cbf845c:running`；UI「继续已有终端（3）」。
6. 截图 `chat-v117-terminal-list.png`；CDP `terminal/close` 3 个测试终端 → `terminal/list` 返回 `[]`。42 单测 + assembleDebug。

## 未做 / 限制

- 只显示前 3 个（标题里的 N 是总数），超过 3 个时剩下的要在网页/宿主侧管理；列表仅在切回开始页时重载，无 watch/自动刷新。
- 没有显示退出码/已结束终端筛选；未专门测试已退出终端 attach。
- 仍是单标签终端（+ 回开始页），不支持并行多标签快捷切换；attach 后输入/关闭等沿旧逻辑（close 是 kill）。
