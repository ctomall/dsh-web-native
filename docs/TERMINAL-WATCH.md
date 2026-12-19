# 右侧开始页：terminal/watch 实时刷新终端列表（v0.155.0，第 158 轮）

## 之前

- 开始页的 `runningTerminals` 只在进入页面时 `terminal/list` 拉一次（LaunchedEffect 依赖 startScopeId/connection/terminalOpen/browserOpen）；
  在页面停留时外部新建/关闭/结束终端都不会更新（gap-terminal 的 terminal watch）。

## Host API（app.asar 描述符）

`terminal/watch`（`terminalController`，mode stream）：参数 `{sessionId}`，结果是从当前集合开始、之后在
创建/移除/任何已发布状态变化时推送「完整的新集合」（数组：id/title/shell/cwd/cols/rows/state/exitCode/error/origin/control…）。

## 实现

- 新文件 `data/DshTerminalWatch.kt`：`DshTerminalWatchClient(connection, sessionId)`：
  OkHttp WebSocket `/api/remote.mux` → `open {streamId, endpoint:"terminal/watch", payload:{args:{sessionId}}}`；
  收 `type=="item"` 且 streamId 匹配的帧 → `events.trySend(Unit)`（只做信号，集合由调用方重新拉 `terminal/list` 复用解析）。
  onFailure/onClosed → finish/close。
- `RightSidebarContent` 在原有 terminal/list LaunchedEffect 之后新增第二个 `LaunchedEffect(startScopeId, connection, terminalOpen, browserOpen)`：
  仅在开始页（`!terminalOpen && !browserOpen`）且 connection/sessionId 有效时 connect；log `DshTerminalWatch: watch open session=…`；
  `for (ignored in watcher.events)` → `DshApiClient(connection).terminalList(startScopeId)` → 写 `runningTerminals` + `terminalListError=null` +
  log `DshTerminalWatch: terminal/watch refresh: count=N id:state:exitCode,…`；异常只写 terminalListError + log.w；finally → watcher.close()。
  离开开始页/切换 session 时 LaunchedEffect 取消 → watcher 关闭；再次进入重新订阅。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 打开右侧边栏开始页 → log：
   `DshTerminalWatch: watch open session=session-57eb…` → `DshTerminal: terminal/list ok: count=1 9a9e50e5:exited` →
   `DshTerminalWatch: terminal/watch refresh: count=1 9a9e50e5:exited:9009`。
2. 不碰界面，CDP `terminal/create`（id 433ee53d-…）→ 不到 1.8s 后 log
   `terminal/watch refresh: count=2 9a9e50e5:exited:9009,433ee53d:running:null`；
   UI dump 立刻变 `全部 2 / 运行中 1 / 已结束 1` 并出现两个 cmd.exe 卡（不用重进页面）。
3. 不碰界面，CDP `terminal/close`（agentId + id）→ log `terminal/watch refresh: count=1 9a9e50e5:exited:9009`；
   UI dump `全部 1 / 运行中 0 / 已结束 1`，只剩一个 cmd.exe 卡。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- watch 只在右侧边栏「开始页」处于组合时订阅；进入终端/文件或离开右栏就关闭（终端正文仍靠 attach stream + idle snapshot）。
- 每收到一帧就整表重拉 `terminal/list`（不直接用帧里的数组）；没有提示 toast；初次进页面会先 list 一次、watch 首帧再 list 一次（重复一次请求）。
- 未做「清除已结束」；宽字符/光标覆盖、通用 Ctrl 修饰键仍未做。
