# 终端 Ctrl 粘滞修饰：非字母控制键（Ctrl+Space 等）（v0.213.0，第 104/120 轮）

## 之前

- 粘滞 Ctrl 只支持 A–Z（control code 1–26）；`addition.isNotBlank()` 也把只有空格的提交排除了；
  gap-terminal 的「非字母 Ctrl」仍未做。

## 实现（RightSidebarContent.kt）

- 新 `internal fun terminalCtrlCharacter(key: Char): Char?`：
  - `A–Z/a–z` → control code 1–26（既有行为，抽成 helper）；
  - `' '` / `'@'` → `\u0000`；`'['` → `\u001b`；`'\\'` → `\u001c`；`']'` → `\u001d`；`'^'` → `\u001e`；
    `'_'` → `\u001f`；`'?'` → `\u007f`；其余 null（如 `!`、中文「可」）。
- 新 `internal fun terminalCtrlKeyName(key)`：日志 label（`Ctrl+A` / `Ctrl+Space` / `Ctrl+[` / `Ctrl+?` …）。
- BasicTextField onValueChange：`ctrlArmed && addition.isNotEmpty()`；
  `key = addition.trim().firstOrNull() ?: addition.first()`（纯空白提交 → 空格键）；`control = terminalCtrlCharacter(key)`；
  非空 → `writeText(control.toString())`、log `ctrl modifier key <label> sent seq=1 chars`、`ctrlArmed=false`；
  null → 沿用 `command=newValue`（仍 armed）。
- 新单测 `TerminalCtrlKeyTest`（1 条）：a→1、Z→26、space/@ NUL、[ ESC、\ 28、]29、^30、_31、?DEL；
  `!`/中文 null；label Ctrl+A / Ctrl+Space / Ctrl+[ / Ctrl+?。总单测 47 → **48 条**。

## 真机验证（emulator-5556）

1. `testDebugUnitTest`（48 条）+ `assembleDebug` 通过；安装重启。
2. 右栏 (1011,66) → e432167d 卡 (500,1660) → 等 1.5s → 点 Ctrl (79,2232) → 点输入框 (300,2320) → `input text "%s"`。
3. log：`DshTerminal: ctrl modifier armed=true`（10:39:28.922）→
   `DshTerminal: ctrl modifier key Ctrl+Space sent seq=1 chars`（10:39:30.355）；dump label 回 `Ctrl @[52,1388][106,1436]`。
4. 重启 app 回 chat。
5. 只有 Ctrl+Space 做了真机输入验证；其它字符只有 TerminalCtrlKeyTest 映射单测。

## 未做 / 限制

- 未真机验证 Ctrl+[ / \ / ] / ^ / _ / ? / @ 的实际输入（Gboard 提交中文/候选，坐标与输入成本高）；
- 仍不支持功能键/方向/Home/End/PageUp 等 Ctrl 组合，也不支持数字组合；无完整终端 emulator 网格/光标；
- 宽字符/光标覆盖仍未做；未核对 shell 实际效果。
