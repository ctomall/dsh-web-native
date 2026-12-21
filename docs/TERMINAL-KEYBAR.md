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

## 第 168/180 轮补充（v0.278.0）：退格控制符

- `terminalPlainText` 改为字符级输出：`\b` 删除前一个可见字符（不跨行、空行不动），其余 ESC/OSC/CSI/CR 清洗保持原逻辑。
- `DshTerminalTextTest` 新增 backspace 断言（OX\bK→OK、A\n\bB→A\nB、A\b\b→空）→ 总 **57 单测**；
  仍无完整 VT 屏幕/宽字符/光标覆盖；未真机观察退格显示。

## 第 205/300 轮：回车覆盖当前行（v0.315.0）

- `terminalPlainText` 改逐字符行缓冲：`\r` 把当前行游标回到列0并清空当前行缓冲，后续字节覆盖本行；`\r\n` / 多个`\r`+`\n` 仍换行；
  `\b` 删除当前行上一字符；普通`\n` 提交当前行。此前所有`\r`都当换行，进度刷新会刷成多行。
- `DshTerminalTextTest`：更新 OSC+CR 旧期望 hello\rworld→world；新增 carriageReturnOverwrites / CRLF / 多CR+LF 断言 → **62 单测**。
- 仍只是文本行简化模型：不处理 ANSI CSI 清行/光标左右移动、宽字符宽度、完整 VT 屏幕；未真机验证 CR 进度。

## 第 207/300 轮：CSI 清行/光标水平移动（v0.317.0）

- `terminalPlainText` 改为支持少量 ANSI CSI 控制：`K`（0 从游标清到行尾）、`1K`（清到游标）、`2K`（清整行）、`G`（1-based列）、
  `C`/`D`（向右/左 n 列）。行缓冲带 cursor：`\r` 仅回列0，后续字符覆盖而非清整行；`\b` 删游标前字符；普通字符可原位覆盖。
- 仍忽略颜色/光标显隐等其它 CSI（像此前一样不影响文字）。`DshTerminalTextTest` 新增 CSI K/G/C/D 断言 → **63 单测**；未真机验证。
- 仍未做宽字符宽度、CSI J 清屏、上/下移动/设备状态应答/完整 VT 屏幕模型；本轮未跑 UI 冒烟。

## 第 210/300 轮：CSI J 清屏语义（v0.320.0）

- `terminalPlainText` 的 CSI 处理新增 `J`：`0J` 清当前行游标到行尾，`1J` 清已输出行 + 当前行游标前，`2J`/`3J` 清空整屏与当前行；
  仍无法上移行列，所以是线性输出的近似屏幕清空。
- `DshTerminalTextTest` 新增 screenEraseControlsDiscardRenderedLines → **64 单测**。仍缺宽字符、上下移动、完整 VT 屏幕；未真机验证 CSI J。

## 第 212/300 轮：终端带行列的光标模型（v0.322.0）

- `terminalPlainText` 从单行+历史输出改为 `rows` 行缓冲 + row/col：支持 CSI A(上)/B(下)/E(下n列0)/F(上n列0)/H或f(行;列 1-based) 定位；
  J/K/G/C/D 现有语义在新行缓冲上保留；`\n` 换行回列0，`\r` 回列0原位覆盖，`\b` 删除并左移，普通字符可空格补位/覆盖；输出按行 join。
- 新单测 `movesCursorVerticallyAndAddressesRowsAndColumns`（4 asserts）→ **65 单测**；仍为终端模型近似（无 scroll region/宽字符/alternate buffer 等），
  未真机验证上下移动；未跑完整 UI 冒烟。

## 第 219/300 轮：终端字符编辑与保存/恢复光标（v0.330.0）

- `terminalPlainText` 新增 CSI `X`（擦除n字符为空格）、`P`（删除n字符）、`@`（游标处插入n空格）、`s`（保存行列）、`u`（恢复行列）、
  `d`（VPA 1-based行，保留列）；在已有 rows/row/col 模型上操作。
- `DshTerminalTextTest` 新增 editsCharactersAndSavesRestoresCursor（5断言）→ **67 单测**；仍缺宽字符/滚动区域/alternate buffer/完整VT，未真机验证。

## 第 222/300 轮：alternate screen 缓冲（v0.333.0）

- 终端解析 DEC 私有模式 `CSI ?1049h/l`、`?1047h/l`、`?47h/l`：进入时保存主缓冲 rows/row/col 并切空 alt 屏幕；退出时恢复主缓冲与光标。
  其它私有模式继续忽略。`DshTerminalTextTest` 新增 switchesAlternateScreenAndRestoresMainBuffer（3断言）→ **68 单测**。
- 仍未实现滚动区域、宽字符宽度、鼠标、更多 VT；未真机验证 alternate screen；全屏 TUI 的输入/回显仍有其它未支持序列。

## 第 227/300 轮：滚动区域 CSI r（v0.338.0）

- `terminalPlainText` 支持 `CSI top;bottom r`（1-based，顶部/底部夹在0..2000，会 ensureRow 到底部）；滚动区外行不受影响。
  当 LF 到达/超过 `scrollBottom` 时在区域内上滚一行（删 scrollTop 行、在 scrollBottom 插空行），光标停在底部。进入 alternate screen 时
  保存/恢复主屏 scrollTop/scrollBottom，alt 屏幕滚动区重置。
- `DshTerminalTextTest` 新增 scrollRegionKeepsLinesOutsideRegionAndScrollsInsideIt（2断言）→ **69 单测**；未真机验证；未实现 L/M 插入删除行、
  scroll up/down CSI S/T、宽字符等。

## 第 229/300 轮：CSI S/T 滚屏与 L/M 插删行（v0.340.0）

- `terminalPlainText` 新增 `CSI S n`（区域上滚n）、`T n`（区域下滚n）、`L n`（在游标行插n空行，区域内）、`M n`（删除游标行起n行）
  基于滚动区域 top/bottom，操作空行区；默认区域为当前 rows。
- `DshTerminalTextTest` 新增 scrollsRegionAndInsertsOrDeletesLines（4断言）→ **70 单测**；未真机验证；仍缺宽字符宽度/更多VT/终端输入交互等。
