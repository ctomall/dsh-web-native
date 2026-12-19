# 终端输入：Ctrl 粘滞修饰键 + 任意 A–Z 字母（v0.176.0，第 179 轮）

## 之前

- 键条只有一堆固定 Ctrl 组合按钮（D/Z/L/R/A/E/U/W/B/F/H/J/K/N/P/Y…），没有「按一下 Ctrl，再输入任意字母」的通用 Ctrl 模态。

## 实现（RightSidebarContent.kt / TerminalPanel）

- 新 state `ctrlArmed`（TerminalPanel）。
- 键条最前（Esc 之前）加 `TerminalKeyButton(if (ctrlArmed) "Ctrl•" else "Ctrl", enabled = terminalClient != null)` →
  `ctrlArmed = !ctrlArmed`；log `DshTerminal: ctrl modifier armed=true/false`。未 armed 的 label 是「Ctrl」，armed 时显示「Ctrl•」。
- 终端输入 `BasicTextField onValueChange`：
  - `addition = if (newValue.startsWith(command)) newValue.substring(command.length) else ""`
  - `ctrlArmed && addition.isNotBlank()` → `letter = addition.trim()[0].uppercaseChar()`；若 `letter in 'A'..'Z'`：
    `control = (letter.code - 'A'.code + 1).toChar().toString()` → `terminalClient.writeText(control)`；
    log `DshTerminal: ctrl modifier key Ctrl+<LETTER> sent seq=1 chars`；`ctrlArmed = false`；**整段 newValue 丢弃**（command 保持原值，
    Gboard 带入的空白/其它提交字符一起丢弃）；
  - 非 A–Z 或 not armed → 正常 `command = newValue`。
- `sendTerminalCommand()` 时也 `ctrlArmed = false`（清状态）。
- 初衷：与固定按钮互补，让 A–Z 26 个字母都能 Ctrl 映射（control code 1–26）。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 右栏 attach running e432167d → 键条最前 dump `Ctrl @[52,2208][106,2256]`（Esc 紧邻其后）。
2. 点 Ctrl (79,2232) → log `ctrl modifier armed=true`；点输入框 (300,2320)，`input text probe` + `input text "%s"`：
   log `DshTerminal: ctrl modifier key Ctrl+P sent seq=1 chars`；EditText text 仍 `''`（整段被消耗），键条 label 回 `Ctrl`。
   注：Gboard 中文下单个 `k` 曾被提交成「可」，不匹配 A–Z 时 fallback 正常进文本；改成「取 addition 首个 ASCII 字母」后
   多字母提交的 `probe ` 也以首字母 P 触发 Ctrl+P。
3. 键盘弹出后键条上移：`Ctrl @[52,1388][106,1436]`；点 79,1412 → log `armed=true` 且 label `Ctrl•`，截图
   `chat-v155-terminal-ctrl-modifier.png`；再点 → log `armed=false`。
4. 44 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 只支持 A–Z 字母控制码（1–26）；标点/数字/组合键（Ctrl+Shift 等）不行；
- armed 时忽略整个新增文本（如果 Gboard 提交的是整词，只取首字母）；中文候选「可」这种非 ASCII 会 fallback 成普通文本；
- 状态只是按钮 label Ctrl•；没有超时/失焦自动取消、没有其它视觉提示；
- 只验证发送日志 Ctrl+P seq=1；未核对 shell 内实际效果；e432167d 终端仍 running。
