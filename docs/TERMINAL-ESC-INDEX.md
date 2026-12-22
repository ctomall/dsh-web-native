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
## v0.529.0 第 418 轮：ESC M（RI，reverse index）

- `terminalPlainText` 非 CSI ESC 分支把 M 与 D/E 一起处理：
  - `row <= scrollTop`：调用既有 `scrollRegionDown(1)`（移除 region bottom、在 top 插入空行），row=top，列不变；
  - `row > scrollTop`：row-=1，列不变；不修改 alt 屏槽/自动换行。
- 单测新增 `escReverseIndexMovesUpOrScrollsDownAtTopMargin`（2断言）：
  - `"ab ESC M X"` → `"  X"`（顶部滚动插入空行，列2写X）
  - `"abc\nxyz ESC M X"` → `"abcX\nxyz"`（row1 上移到 row0，列3写X）
  **总单测130→131**。
- 真机安装含改动 debug 后 `node tools\ui-smoke.mjs`→16 PASS行/exit0（terminal步骤通过）；131单测、assembleDebug/lintDebug通过；未真机单独注入 ESC M；证据=JVM直测+终端回归。
- 限制：RI 顶部滚动在单行/未设置 scroll region 时按本实现向整屏顶插入空行；不实现 ESC c/RIS、DCS；列不重定位；未真机 ANSI。
