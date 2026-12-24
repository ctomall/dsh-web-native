# 终端 CSI a (HPR) / CSI e (VPR) 相对光标移动（v0.642.0，第 531/644 轮）

- 缺口：已有 CSI C/CUF（右移）、CSI B/CUD（下移）、CSI G/CHA、CSI d/VPA、CSI H/f/CUP，但没有 ECMA-48 的相对别名 `CSI Pn a`（HPR）与 `CSI Pn e`（VPR）。
- 实现于 `DshTerminalClient.kt terminalPlainText` 的 CSI when：
  - `'a' -> col = (col + (arg ?: 1)).coerceAtMost(if(columns>0) (columns-1).coerceAtLeast(0) else 2000)`，与 C/CUF 完全一致（默认1、受宽度/2000上限）。
  - `'e' -> { row=(row+(arg?:1)).coerceAtMost(2000); ensureRow(row) }`，与 B/CUD 完全一致（默认1、向下并保留列，不归零）。
  - 不影响已有 `ESC[2a`/`ESC[2e` 会走新分支，未知 CSI fallback 不再吞它们。
- 新测试 `hprAndVprAliasesMoveRelativeToCursor`（总 **165→166**）：
  - `"abc ESC[2a X"` → `"abc  X"`（col3+2=5，补齐2空格后写 X）
  - `"abc ESC[a X"` → `"abc X"`（省略参数默认1）
  - `"a\nb\nc ESC[2e X"` → `"a\nb\nc\n\n X"`（row2+2=4，保留col1）
  - `"a\nb ESC[e X"` → `"a\nb\n X"`（省略参数默认1）
- 166单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→force-stop/start→15s→ui-smoke16 PASS行/exit0（终端走 terminal-cleared fallback，因之前真实PTY测试clr后banner为空）。
- 仅 JVM 文本模型验证；未做 HPR/VPR 真机 PTY 截图。仍缺 SGR渲染、设备应答、pending-wrap、完整 grapheme/ZWJ 等。

## v0.643.0 第 532 轮：CSI `（HPA）水平绝对定位别名

- ECMA-48 HPA（Horizontal Position Absolute）最终字符为反引号 `，与已支持 CSI G (CHA) 语义一致。terminalPlainText CSI when新增 `'`'` 分支：`col = ((arg?:1)-1).coerceIn(0, if(columns>0)(columns-1).coerceAtLeast(0) else 2000)`；省略参数默认1，超宽夹到最大列。
- 新测试 `hpaBacktickAliasSetsAbsoluteColumn`（总 **166→167**）：
  - `"abcdef ESC[3` X"` → `"abXdef"`（1-based col3 → 0-based2，覆盖 c）。
  - `"abcdef ESC[` X"` → `"Xbcdef"`（默认1 → col0）。
  - `"abc ESC[99` X"` columns=5 → `"abc X"`（夹到最大 col4，补空格后写）。
- 167单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→重启→ui-smoke16 PASS行/exit0。仅JVM，无真机HPA截图。

## v0.644.0 第 533 轮：HPR、HPA、VPR 真实 PTY 验证

- ADBKeyboard→PowerShell encoded→cmd PTY，`Clear-Host` 后 uiautomator 读取：
  - `abc ESC[2a X|HPR` → `abc  X|HPR`：HPR 从 col3 右移2到 col5，补两空格写 X。
  - `abcdef ESC[3` X ESC[7G |HPA` → `abXdef|HPA`：HPA 到0-based col2 写 X 保留 def。
  - `a\nb\nc ESC[2e X|VPR` → `a\nb\nc\n\n X|VPR`：VPR 从 row2 下移2到 row4，保留 col1，空行存在。
- 截图：`docs/reference/android-screens/terminal-hpr-hpa-real-1080.png`（1080×2400，68034B，sha256 5c942d1e…）；`terminal-vpr-real-1080.png`（64611B，sha256 1f2f4262…）。
- 恢复 Gboard、disable+uninstall ADBKeyboard、删.tmp APK、force-stop/start→ui-smoke 仍 terminal-cleared 16 PASS行/exit0（清屏终端 fallback 生效）。无新 app 代码改动；167单测/assemble/lint。
