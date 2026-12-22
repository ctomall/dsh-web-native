# 终端 DECSC / DECRC：ESC 7 / ESC 8 光标保存恢复（v0.527.0，第 416/529 轮）

- `terminalPlainText` 此前只支持 CSI s/u 保存恢复，真实程序常用的 DEC `ESC 7`（DECSC）/`ESC 8`（DECRC）会被忽略（ESC 不是 CSI 时直接略过）。本轮在 ESC 分支前处理：
  - `ESC 7` → `savedRow=row; savedCol=col`（与 CSI s 共用保存槽，保持原行为）
  - `ESC 8` → 恢复 `row/col`（coerce 0..2000）、`ensureRow(row)`；
  - 不改 CSI s/u、alternate screen 自己的 `savedMainRow/Col` 槽、宽字/自动换行。
- 单测新增 `decSaveAndRestoreCursorEsc7Esc8`：
  - `"ab ESC7 cd ESC8 X"` → `"abXd"`（保存列2，写 cd 后回列2 覆写 X）
  - `"ab ESC7 \n cd ESC8 X"` → `"abX\ncd"`（保存行0列2，换行写第二行后恢复第一行）
  **总单测128→129**。
- 真机：安装含改动 debug 后 `node tools\ui-smoke.mjs` 完整通过（terminal 步骤仍显示 `Microsoft Windows`、`Ctrl+C`、`关闭终端标签`），16 PASS行/exit0；129单测、assembleDebug/lintDebug通过。未在真机单独注入 ESC7/ESC8 屏幕核对，修复证据为 JVM 单测+终端 UI 回归。
- 限制：保存槽与 CSI s/u 共用，嵌套保存只保留最后值（真实 xterm 可能有栈式情形）；不保存 SGR/字符集状态；不处理 ESC D/E/M 等其它非 CSI 控制；仍非完整 VT。
