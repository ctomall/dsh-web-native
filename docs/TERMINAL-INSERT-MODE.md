# 终端 IRM 插入模式（CSI 4h / 4l，v0.647.0，第 536/649 轮）

- 缺口：`terminalPlainText` 之前只实现替换模式（新字符覆盖当前格），但 ECMA-48 ANSI mode 4（IRM，Insert/Replace Mode）为 `CSI 4h` 打开、`CSI 4l` 关闭，终端软件可能发送。
- 实现：
  - `var insertMode = false` 状态；CSI h/l 分支识别 `params == "4"`，h 设 true、l 设 false。
  - `emitPrinted(text)` 在计算 width、必要时 auto-wrap、补空格后：若 insertMode，以 `width` 个空格插入到 `line` 的 col 位置（`repeat(width){ line.insert(col,' ') }`）；若 columns>0 且行超宽则 `setLength(columns)` 截尾；随后照常在该位置写文本/宽字 continuation。
  - 这样普通字符右移一列；surrogate pair 或宽字右移两列并保留 wide continuation 配对；光标推进仍由原 `col += width`。
  - ESC c RIS 重置 `insertMode=false`（与 autoWrap 等一起），避免意外粘滞。
  - 默认仍 replace 模式；`4l` 恢复覆盖，不影响 `?7h/l DECAWM`、alternate screen modes 分支。
- 新测试 `insertModeShiftsRightAndReplaceModeRestoresOverwrite`（总 **167→168**）：
  - `abcdef ESC[4h ESC[2G X` → `aXbcdef`（插入 X，原 b…右移）
  - `abcdef ESC[4h ESC[1G X ESC[4l Y` → `XYbcdef`（关 insert 后 Y 覆盖原 a 位置）
  - `a ESC[4h ESC[1G X` → `Xa`
  - `a汉b ESC[4h ESC[1G X` → `Xa汉b`（宽字及 continuation 保持）
  - `abcde ESC[4h f` columns=5 → `abcde\nf`（autoWrap 仍生效）
  - `abcdef ESC[4h ESC c Y` → `Y`（RIS 清 insert 状态/屏）
- 168单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→force-stop/start→15s→ui-smoke16 PASS行/exit0。
- 限制：仅 JVM 模型验证，无 IRM 真机 PTY 截图；行超宽按 columns 截断在插满时可能不保留最右宽字半格，复杂 grapheme/pending-wrap 仍未实现。

## v0.648.0 第 537 轮：IRM 插入/替换模式真实 PTY 验证

- ADBKeyboard→PowerShell encoded→cmd PTY，`Clear-Host` 后输出 `abcdef ESC[4h ESC[2G X ESC[8G |IRM` → `aXbcdef|IRM`（插入 X 使 b..f 右移一列）；第二行 `abcdef ESC[4l ESC[2G Y ESC[7G |REPLACE` → `aYcdef|REPLACE`（4l 恢复覆盖，不再右移）。uiautomator文本与截图一致。
- 截图 `docs/reference/android-screens/terminal-irm-real-1080.png`（1080×2400，70150B，sha256 7b1c178f…）。
- 恢复 Gboard、disable+uninstall ADBKeyboard、删.tmp APK、force-stop/start→ui-smoke 仍 terminal-cleared16 PASS行/exit0（清屏终端 fallback 生效）。无 app 代码变更；168单测/assemble/lint。
- 仍仅 JVM：宽字/emoji IRM、RIS 清 insertMode、autoWrap 等边界。
