# 真机终端 ANSI 屏幕验收（v0.538.0，第 427/540 轮）

- 此前终端 ESC/CSI 改动主要是 JVM 直测 + 终端 UI 回归，没有在真机屏幕看实际 ANSI 序列。本轮在 emulator-5556 的 app「终端」里附到参考 Host 的 cmd.exe，用 app 输入框执行临时 PowerShell 脚本（Host cwd 的 ansi-probe.ps1 / a.ps1；脚本仅 `[Console]::Write` 以下序列，执行后已删除）：
  - `BEFORE ESC c RISOK CRLF` → `ESC c` 清屏/归零，旧 BEFORE 不显示，只显示 RISOK；
  - `NELab ESC E X` → 下一行 X（NEL 归0）；
  - `ANSIPROBEabc ESC[5C XEND` → `ANSIPROBEabc     XEND`（向前5列补5空格，验 v0.523 CUF）；
  - `ESC7ab ESC7 cd ESC8 X` → `ESC7abXd`（DECSC/DECRC 恢复列2覆写 c，验 v0.527）；
  - `INDEXab ESC D X` → `INDEXab` 下一行缩进7空格 X（IND 下移保留列，验 v0.528）。
- 真机 uiautomator dump 的终端文本（截图同屏）：
  ```
  RISOK
  NELab
  X
  ANSIPROBEabc     XEND
  ESC7abXd
  INDEXab
         X
  READY
  ```
  截图 `docs/reference/android-screens/terminal-ansi-real-device-1080.png`（1080×2400，终端输出可读；隐藏键盘后截）。
- 验证脚本输入过程：adb input text 中 `%s` 才是空格（`%20` 会字面显示）；长命令曾被输入法截断，改短脚本名 `a.ps1` 后成功；PowerShell 默认执行策略拦脚本，改用 `-ExecutionPolicy Bypass -File a.ps1`。这些只是探针操作，不是 app 行为。
- 清理：删除 Host cwd 的 ansi-probe.ps1/a.ps1 和 F:\dsh-app\.tmp\ansi-probe.ps1（存在性 False）；关闭被 RIS 清过屏的旧终端标签，随后 `node tools\ui-smoke.mjs` 新建/附新终端 → **16 PASS行/exit0**（Microsoft Windows、Ctrl+C、关闭终端标签）。133 单测/assemble/lint 本轮未变。
- 限制：真机验证覆盖 ESC c / ESC E / CSI C / ESC7-8 / ESC D；ESC M 的顶行滚下等仍未真机屏幕核对（只有 JVM 单测）；未覆盖完整 VT、ZWJ grapheme/pending-wrap、设备应答；PowerShell/ConPTY 输出的 CRLF 被 app 归一化。
