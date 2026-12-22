# 终端水平光标移动的空格填充与宽度约束（v0.523.0，第 412/525 轮）

- 修复 `terminalPlainText` 的常见 CSI 光标移动边界（gap-terminal 的 VT 部分）：
  - `CSI C`（cursor forward）之前 `col coerceAtMost(rows[row].length)`：若光标右侧还没有字符，向前移动会被截回文本长度（`abc ESC[5C X` 变 `abcX`，而非真终端在空白格写 X）。现在在 `columns>0` 时上限为 `columns-1`，无宽度时上限 2000；随后写字符仍走原 `while (line.length<col) append(' ')`，因此会补空格。
  - `CSI G`（column absolute）与 `CSI H/f`（row;col absolute）的列坐标也按 `columns-1` 截断（无宽度仍 0..2000），避免宽度6终端 `CSI 1;20H X` 写进第20列/误换行。
  - `CSI D` 左移原有下限0不变；`C` 写入最后一格后的 pending `col=columns` 逻辑未动；自动换行/宽字/zero-width/其它控制序列路径未动。
- 单测新增 `horizontalCursorMovesPadBlanksAndClampToTerminalWidth`（3断言）：
  - `"abc ESC[5C X"` columns=10 → `"abc     X"`（5空格后X在第9列）
  - `"abc ESC[9G X"` columns=8 → `"abc    X"`（G=9截到第8列）
  - `"abc ESC[1;20H X"` columns=6 → `"abc  X"`
  **总单测127→128**。
- 真机：安装含改动 debug 后 `node tools\ui-smoke.mjs` 完整通过（terminal 步骤显示 `Microsoft Windows`、`Ctrl+C`、`关闭终端标签`），16 PASS行/exit0；127→128 单测、assembleDebug/lintDebug通过。未在真机单独注入 ANSI 光标序列屏幕核对本修复（只有 JVM 直测 + 终端回归）。
- 限制：仍未实现完整 VT（仅补 C/G/H/f 宽度约束与空格填充）；pending-wrap 光标精细状态、设备应答、复杂 grapheme 仍未做；`CSI C` 在已 pending 的最后格可能对真实终端行为仍有细微差异，未专项。
