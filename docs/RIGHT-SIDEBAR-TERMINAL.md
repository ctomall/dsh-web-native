# 右侧边栏「新建终端」v1（v0.47.0）

## 参考页面实测

- 参考手机页：右侧边栏开始 → 新建终端 → 新标签 `>_ cmd.exe`，下面是 cmd 的 Windows banner 与 prompt `C:\Users\...\default-workspace>`。
- 右侧顶部 tab pill、plus、退出全屏/收起按钮；控制台文字接近 14px 等宽，背景 `#151517`。
- 参考截图：`.tmp/dsh-web-ref/refs/right-terminal-4.png`（验收用机内参，未提交）。

## 协议（从 asar + Node probe + CDP 得到）

- `terminal/list`：args `{sessionId}`，result.value 直接是数组（不是对象），每项 `{id,title,shell,cwd,cols,rows,state,exitCode,origin,control,...}`。
- `terminal/create`：args `{agentId:<sessionId>, request:{id:<uuid>,cols:80,rows:24}}`；返回一个 WebTerminalInfo；会真正开一个 user cmd.exe。
- `terminal/watch` 是 terminal 列表流（未接）。
- `terminal/attach`：WebSocket `/api/remote.mux`，open 帧
  `{"type":"open","streamId":"<uuid>","endpoint":"terminal/attach","payload":{"args":{"agentId":"<sid>","id":"<terminalId>"}}}`。
  服务端 item `value.type`：`snapshot`（sequence+screen+info+writable）、`output`（sequence+data，含 ANSI）、`state`（info）、`ack`。
- 上行输入：`{"type":"item","streamId":"<attach stream uuid>","value":{"type":"write","sequence":<n>,"data":"echo x\\r","typed":true}}`。
  - **重要**：上行 write sequence 是**连接内从 1 开始的计数器**，与 Host snapshot/output sequence 无关；若拿 snapshot seq+1 会收到 `gateway/internal: Terminal input sequence has a gap`。
  - 参考页面 xterm 的 write seq13/14 是因为同一连接前面已经发了 12 次 write；新 attach 直接发 seq=1 即可（Node probe 证实得到 ack seq1、output seq13/14）。

## Android 实现

- `DshApiClient`：`terminalList(sessionId): List<DshTerminalInfo>`（新增 rpcResult 读数组字段）、`terminalCreate(agentId,id,cols=80,rows=24): DshTerminalInfo`；`DshTerminalInfo(id,title,cwd,cols,rows,state)`。
- 新 `data/DshTerminalClient.kt`：
  - OkHttp WebSocket attach；转发 snapshot/output/state/ack 到 Channel；`writeText(data)` 发 item write，`nextSequence` 从 1 自增；onFailure/onClosed 关闭 channel。
  - `terminalPlainText(raw)` 尽力剥 OSC/CSI/字符集转义、CRLF→LF，仅纯文本（没有完整 VT/xterm 模拟）。
- RightSidebarContent：「新建终端」卡现在 `terminalOpen=true`，不再只是占位。`TerminalPanel`：
  - 顶部 38 高：110×28 cmd 标签（终端 icon + 标题 + 关闭 X）、plus 占位、退出全屏/收起按钮。
  - 中间 `verticalScroll` 等宽 13/18.5 文本；空态 `正在准备终端…`；`snapshotFlow { scroll.maxValue }` 自动滚到底。
  - 底部自绘命令输入行（BasicTextField、placeholder 输入命令…）＋发送按钮；发送清空字段、`writeText(command + "\r")`，log `DshTerminal write seq=…`。
  - 打开时 `terminalList` 找 running 的复用，没有才 `terminalCreate(UUID)`；离开时关闭 WS attach（不关终端进程）。
- 真机验证（debug，参考 host）：
  - `DshTerminal: ws open terminal=e968...`；`snapshot sequence=18 screen=492 chars`；界面显示 Windows banner + cmd prompt。
  - 在输入框输入 `echo v47android` 点发送：log `write seq=1 chars=16`、`write command chars=15`、`value type=ack sequence=1`、`output sequence=19 chars=41` / `20 chars=164`；主机 terminal snapshot（Node）确认 `v47android` 输出已执行。
  - 后续多次 `echo dlogcheck`、`echo dataraw` 也收到 ack+output 并执行。
  - 截图：`docs/reference/android-screens/chat-v47-terminal.png`。
- 单测仍 **23 条**过，assembleDebug 通过。

## 已知问题 / 未做

- **实时输出显示尚不稳定**：log 显示 output 已进入 `displayText`，但发送后截图/uiautomator 往往只显示刚输入的命令与下一行 prompt，新输出行要点关闭终端重开（新 attach 的 snapshot）才出现；snapshotFlow 自动滚动仍未能让最新行显示（可能 Text 增高后滚动/布局更新问题，需继续诊断）。
- 纯文本 scrub 不是 xterm：不会响应 DSR（`ESC[6n`）等光标查询，颜色/光标定位/换行宽度、宽字符、回滚缓冲、复制粘贴、Tab/方向键、键盘 IME 的 Enter 发送都没有。
- 前端 web 的终端 tab 关闭/新标签/多终端/分屏/重命名/尺寸 resize 未做；新建终端按钮实际复用已有 running terminal（不是每次新开）。
- 未做终端列表流、终端状态实时更新、错误退出/还原提示；`terminal/close` 未接。
- 参考页面截图未纳入 docs 基准；本页未做像素对照。

## v0.48.0：发送后用新 attach 快照刷新终端显示
- v0.47 的实时 output 追加在状态日志中已看到文本，但截图/布局仍停在不含新输出行的旧底部（snapshotFlow 自动滚动未解决）；重开标签拿到新 attach snapshot 时能看到正确输出。
- 修复（工作区快照式）：TerminalPanel 加 attachEpoch；发送按钮 writeText 成功后 delay(800) → attachEpoch++ → LaunchedEffect(scopeId,connection,attachEpoch) 重新创建 attach WS（旧连接 finally close），新 snapshot 重置 raw 并重绘 displayText。
- 真机验证：发送 `echo v48check` → log `write seq=1 chars=14` → `ack sequence=1` → `output seq39/40` → 800ms 后第二次 `ws open terminal=e968...` → uiautomator 文本含 **v48check 两次**（命令回显 + 输出行），尾部 prompt；截图 `docs/reference/android-screens/chat-v48-terminal.png`。23 单测 + assembleDebug 通过。
- 限制：固定 800ms 后 reconnect 不是通用完成信号；长耗时命令在 800ms 后才输出时会继续缺失（需要再发送或重开），会短暂多一次 attach；仍是 ANSI 纯文本/无 DSR，不是完整 xterm。

## v0.60.0：按输出空闲刷新终端快照（取代固定 800ms）
- TerminalPanel 增 terminalActivity（每收到一个 attach value，包括 ack/output/state，+1）与 sendToken。
- 发送 write 成功后启动 idle watcher：每 150ms 看 terminalActivity 是否变化；一旦 `elapsed>=300ms && quietMs>=600ms` 或最大 8s，就 `attachEpoch++` 重新 attach 取 snapshot（旧连接 finally close）；log `idle snapshot refresh token=N after Nms`。再次发送会递增 sendToken 使旧 watcher 作废。
- 真机：`echo v60idle` → log write seq1 → ack seq1 → `idle snapshot refresh token=1 after 750ms` → 再 `ws open terminal=e968...` → uiautomator 文本含 v60idle 两次（命令回显 + 输出），尾部 prompt。截图 `chat-v60-terminal-idle.png`。23 单测 + build。
- 未做/限制：空闲窗口/最大 8s 仍是启发式，不等于命令完成；若长命令静默 600ms 就重连仍会 snapshot（最新输出应包含）；仍纯文本/无 DSR/xterm。

## v0.61.0：关闭终端标签调用 terminal/close
- DshApiClient.terminalClose(agentId,id) → POST terminal/close args {agentId,id}（withContext(Dispatchers.IO)）；第一次实现在主线程直接 rpc 导致 `NetworkOnMainThreadException`，已改 IO 后验证成功。
- TerminalPanel 记录 terminalId；标签 X 改为 closeTerminalTab：有 connection/id 时异步 terminalClose(scopeId,id)，成功 log `terminal/close ok: <id>` / 失败 warning，然后 onCloseTab() 回右侧「开始」页；若无连接则直接关闭标签。
- 真机：打开终端 attach e968 → uiautomator 关闭终端标签 bounds [291,36][333,78] → 点 X → log `terminal/close ok: e968…`，界面回「开始」；再点新建终端 → ws open terminal=55d446b0…（另一个 running 终端），说明 e968 已从 list 移除、重新打开没有复用已关闭 id。
- 23 单测 + build 通过。
- 未做：plus 新标签、多终端切换、terminal/watch 状态流、关闭确认/错误 UI；关闭是 kill process 不可撤销。

## v0.62.0：“新建终端”卡总是新建（不再复用 running）
- TerminalPanel 效果改为：terminalId==null 时调 terminalCreate(scopeId,UUID) 并设置 title；后续 attachEpoch（空闲 snapshot refresh）只复用当前 terminalId，不再 terminalList 找第一个 running。
- 真机：`55d446b0…` 仍在 running 时点新建终端 → ws open 新 terminal `d16ab70e-d0f1-4d84-a119-d4725e4bd83d`（不是 55d4），界面显示 Windows banner；发送 echo v62new → idle snapshot refresh 750ms → 再次 ws open 同一 d16a id → uiautomator v62new 两次（回显+输出）。截图 chat-v62-new-terminal.png。23 单测 + build。
- 未做：plus 新标签仍占位；多终端切换/关闭其它旧终端需手动 X；新建产生的旧 running terminal 不会自动清理。

## v0.63.0：键盘 IME Send + 终端 scrub 单测
- TerminalPanel 发送逻辑提为本地 sendTerminalCommand()；Bottom BasicTextField 加 KeyboardOptions(imeAction=ImeAction.Send) + KeyboardActions(onSend={sendTerminalCommand()})；按钮 clickable 复用同一函数（发送清空/写 write/空闲 watcher 行为不变）。
- 真机：打开新终端后点输入框，输入 echo v63ime，直接按 Enter（不隐藏键盘）→ log `write seq=1 chars=12`、`write command chars=11`、`idle snapshot refresh token=1 after 750ms` → uiautomator v63ime 两次（命令回显+输出）。截图 `chat-v63-terminal-ime.png`。
- 新增 DshTerminalTextTest 3 条：CSI 颜色去除+CRLF→LF；OSC 标题剥离+`\r`→换行；DSR `ESC[6n` 与 BEL 去除。总单测 23→**26** 全过；assembleDebug 通过。
- 未做：反斜杠/中文输入/粘贴/方向键/Backspace 的 xterm 键盘映射仍没有；终端纯文本 scrub 仍未处理光标移动/覆盖/宽字符。
