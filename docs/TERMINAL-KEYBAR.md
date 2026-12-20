# 终端快捷键栏：导航/编辑/方向 Ctrl/F1–F12（v0.273.0，第 163/180 轮）

## 改动

- 将终端横向 keybar 的发送表提取为可单测的 `terminalKeySequences: List<Pair<String,String>>` 与 `terminalKeySequence(label)`，
  原先内联的 Esc、Tab、Ctrl+A–Z/常用组合、←↑↓→ 原样保留。
- 新增 xterm 常用 keymap：
  - 编辑/导航：`Home`=ESC[H、`End`=ESC[F、`PgUp`=ESC[5~、`PgDn`=ESC[6~、`Ins`=ESC[2~、`Del`=ESC[3~、`Shift+Tab`=ESC[Z；
  - Ctrl 方向：`Ctrl+←`=ESC[1;5D、`Ctrl+↑`=ESC[1;5A、`Ctrl+↓`=ESC[1;5B、`Ctrl+→`=ESC[1;5C；
  - 直接 `Ctrl+Space`=NUL；`F1`–`F4`=ESC OP/OQ/OR/OS、`F5/F6/F7/F8/F9/F10/F11/F12`=ESC[15~/17~/18~/19~/20~/21~/23~/24~。
- 仍用 `DshTerminalClient.writeText(seq)` 发送，key bar 已横向滚动，追加键在右端可滑到。

## 验证

- 新增单测 `navigationEditingAndFunctionKeysUseXtermSequences`：Home/End/PgUp/PgDn/Ins/Del/Shift+Tab/Ctrl方向/F1/F12/Ctrl+Space/←
  序列 & label 无重复；`testDebugUnitTest` 通过（52 条）。
- 真机 emulator-5556：安装新构建，打开已有 cmd.exe 终端；右侧 keybar 横向 swipe 4 次后 dump 看到
  `Home @[178,2208][266,2256]`、`End`、`PgUp`、`PgDn`、`Ins`、`Del`、`Shift+Tab @[981,2208][1080,2256]`。
  点 Home (219,2232) → logcat `DshTerminal: key Home sent seq=3 chars`。
- UI 冒烟重跑 `UI-SMOKE PASSED` exit0（16 PASS行）；51→52 单测、assembleDebug、lintDebug 通过。

## 未做 / 限制

- 仍未实现宽字符/光标覆盖与完整 VT 屏幕模型；终端显示仍是去 ANSI 纯文本。未逐键验证 F5–F12/Ctrl方向在 shell 的具体效果；
  Home 只确认写入 seq=3（未验证 cmd 行编辑的可见效果）。
