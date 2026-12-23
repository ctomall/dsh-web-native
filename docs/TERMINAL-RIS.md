# 终端 ESC c（RIS，全重置）（v0.531.0，第 420/533 轮）

- `terminalPlainText` 非 CSI ESC 新增 `ESC c`：
  - 清空 `rows` 为单个空行；`row=0 col=0 savedRow=0 savedCol=0`；
  - `alternateScreen=false`，清空 `savedMainRows`，`savedMainRow/Col=0`，恢复 alt 屏相关 scroll 保存值；
  - `scrollTop=0 scrollBottom=null autoWrap=true`；
  - `i+=2` 继续；对后续文本按新终端状态解析。
- 单测新增 `escFullResetClearsTextModesAndAlternateScreen`（3断言）：
  - `"abc\nxyz ESC c X"` → `"X"`（清屏/光标归零）
  - `"abcde ESC[?7l ESC c ABCDEF"` columns=5 → `"ABCDE\nF"`（DECAWM 重置为开）
  - `"main ESC[?1049h ALT ESC c X"` → `"X"`（alternate screen 状态和保存主屏清掉）
  **总单测132→133**。
- 真机：安装含改动 debug 后 `node tools\ui-smoke.mjs`→**16 PASS行/exit0**（terminal 步骤通过）；133 单测、assembleDebug/lintDebug通过。未在真机单独注入 ESC c 做屏核，证据为 JVM 直测+终端 UI 回归。
- 环境备注：本轮中段模拟器 UiAutomation 出现 `Timeout while connecting UiAutomation`，logcat显示 `SystemUI` ANR/高负载；重启 `emulator-5556`、重设 adb reverse/animation scale、等稳定并临时 `pm disable-user` 一批非必要 Google 背景包后恢复，最终 smoke 通过。此为测试机维护，未改产品代码；Host 终端仍可用。
- 限制：RIS 只复位本函数建模的状态（文字/行列/滚动区/autoWrap/alt屏保存）；不重置真实终端的 tab stops/字符集/按键模式/OSC 状态等完整 DEC 软重置模型；仍非完整 VT。
