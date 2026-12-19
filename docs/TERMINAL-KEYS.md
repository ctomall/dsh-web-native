# 终端 xterm 风格快捷键条（v0.128.0，第 131 轮）

## 之前

- `TerminalPanel` 底部只有 BasicTextField（imeAction=Send）+「发送」；软件键盘打不出 Esc/Tab/Ctrl+C/方向键，
  xterm 键盘映射一直缺（见 RIGHT-SIDEBAR-TERMINAL 的未做）。

## 实现（RightSidebarContent.kt）

- 终端输入 Row 上方新增横向滚动键条：`Esc`、`Tab`、`Ctrl+C`、`←`、`↑`、`↓`、`→`，点击调
  `terminalClient.writeText(seq)`（seq 分别是 `\u001b`、`\t`、`\u0003`、`\u001b[D`、`\u001b[A`、`\u001b[B`、`\u001b[C`），
  log `DshTerminal: key <label> sent seq=<len> chars`。
- 新 composable `TerminalKeyButton(label, enabled, onClick)`（高 28dp、圆角 8、bgLayer2，enabled=terminalClient!=null）。
- import：`androidx.compose.foundation.horizontalScroll`。

## 真机验证（emulator-5556，session-57eb）

1. 右侧边栏 → 新建终端 → ws open terminal=9a9e50e5…，key 条 7 个按钮 UI dump 可见（Esc…→，y2208..2256）。
2. 输入框里 `echo ` + `12345`（Gboard 拼音把 KBDTEST 吃掉/未提交，改用数字）→ 发送：
   log `write command chars=10` → ack seq=1 → output → idle snapshot refresh 750ms → ws open → snapshot screen=229 chars。
   UI 输出 `…>echo 12345` / `12345` / 新提示符。
3. 点 ↑（[576,1412] 键盘显示时）：log `write seq=1 chars=3` → `key ↑ sent seq=3 chars` → ack → output；
   UI dump 的 prompt 行变成 `…>echo 12345`（cmd 历史回显，和输入前一致证明 ESC[A 生效）。
4. 点 Ctrl+C：log `key Ctrl+C sent seq=1 chars` → ack → output；提示符重置。
5. 截图 `docs/reference/android-screens/chat-v120-terminal-keybar.png`（键盘收起后，Esc…→ + 输出 + 输入框）。
6. 42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只有单次点击（无长按重复）；无 Ctrl 组合（除 Ctrl+C）、Shift+Tab、Alt 等；没有 Enter 按钮（仍用 IME Send/发送）。
- 未做宽字符/光标覆盖的 xterm 级显示（仍 terminalPlainText 追加流）；terminal/watch/退出码筛选仍缺。
- 输入框里 Gboard 拼音可能把英文单词转成候选未提交（需空格 commit 或输入数字），是 IME 行为不是本轮改动。
