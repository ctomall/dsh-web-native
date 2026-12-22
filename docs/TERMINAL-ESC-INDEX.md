# 终端 ESC D / ESC E：IND 与 NEL（v0.528.0，第 417/530 轮）

- `terminalPlainText` 之前忽略除 ESC7/8 外的非 CSI ESC。本轮新增：
  - `ESC D`（IND，index）：下移一行；滚动区/窗口底部滚屏复用 `advanceLine()`；**保留当前列**（列 clamp 到 columns-1，无 columns 2000），使随后输出可在原列继续。
  - `ESC E`（NEL，next line）：下移一行并把列归0（直接 `advanceLine()`，原 LF 语义）。
  - 两者均不改 alternate-screen 保存槽、宽字、DECAWM、SGR 或字符集解析；`advanceLine()` 已处理滚动区 bottom 的滚屏和 ensureRow。
- 单测新增 `escIndexAndNextLineMoveDownWithColumnRules`：
  - `"ab ESC D X"` → `"ab\n  X"`（保存列2，第二行第2列写X）
  - `"ab ESC E X"` → `"ab\nX"`（列归0）
  - `"ab ESC D ESC E X"` → `"ab\n\nX"`（先下移保留列，再下一行归0）
  **总单测129→130**。
- 真机：安装含改动 debug 后 `node tools\ui-smoke.mjs` 完整通过（terminal 步骤通过），16 PASS行/exit0；130单测、assembleDebug/lintDebug通过。未在真机单独注入 ESC D/E 做屏核；证据为 JVM 直测+终端 UI 回归。
- 限制：未实现 ESC M（reverse index）、ESC c（RIS）等其它非 CSI 控制；滚动时列保持按本实现的简化模型；仍非完整 VT。
