# 终端 CSI I / CSI Z（前后跳 Tab stop）— v0.609.0（第 498/611 轮）

- `terminalPlainText` 新增两个 CSI 支持（沿用固定 8 列 tab stops，与 `\t` 一致；也适用于 C1 CSI 0x9B 经归一化后的序列）：
  - `CSI n I`（CHT，向前 n 个 tab stop）：count 默认1、clamp 1..1000；target=((col/8)+count)*8；若 columns>0 则 target <= columns；光标移动并给行补空格到 target（与 `\t` 原逻辑一致）。
  - `CSI n Z`（CBT，向后 n 个 tab stop）：targetIndex=((col-1)/8-(count-1)).coerceAtLeast(0)，col=targetIndex*8（从当前列严格向前，不到同一 stop；col=0 保持0）。
- 仅终端纯文本状态机输出；未改变原有 `\t`、宽字、REP、C1 路径或 PTY 输入。
- 新测试 `DshTerminalTextTest.forwardAndBackwardTabCommandsUseEightColumnStops`（总测试 **155→156**）：
  - `a CSI[2I X` columns20 → `a`+15空格+`X`；
  - `12345678 CSI[I X` columns20 → 在16列落 X；
  - `a CSI[9I X` columns10 → 被夹到 columns10，X 因 autoWrap 到下一行；
  - `0123456789abcdefgh CSI[2Z X` → 从 col18 回退到 col8 覆盖为 X；
  - `abcdefghij CSI[1Z X` → 从 col10 回退到 col8，得到 `abcdefghXj`；
  - `X CSI[9Z` → col0 不越界。
- 156 单测、assembleDebug、lintDebug 通过；ROLE-AUDIT 仍179/171/8 PASSED；安装新 build→restart→`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：tab stops 是固定每8列，不支持 HTS（ESC H）或 TBC（CSI g）自定义清除；未在真实 PTY 设备屏上验证 CHT/CBT；仅 JVM 文本模型测试。
