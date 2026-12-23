# 终端 ESC M（RI）顶行滚动修正与真机复核（v0.539.0，第 428/541 轮）

- 问题：v0.529 的 ESC M 在 `row <= scrollTop` 时直接复用 `scrollRegionDown(1)`，按“已使用行数”的模型会在顶行把最后一行挤掉。真实终端在未设置显式滚动区时还有下方空白屏行，反向下标应把现有内容整体下移一行并插入空行，不应丢内容。
- 修正 `terminalPlainText` 的 ESC M 分支：
  - 当 `scrollBottom == null && top == 0`（无显式滚动区、顶边）→ `rows.add(0, StringBuilder())`、`row=0`，列保持原值；
  - 有显式 `scrollBottom` 或 `top>0` 的滚动区仍走原 `scrollRegionDown(1)`；
  - `row>top` 时仍只上移一行；其它 ESC/CSI/宽字逻辑不变。
- 单测 `escReverseIndexMovesUpOrScrollsDownAtTopMargin` 更新/加断言（测试函数数仍133）：
  - `"ab ESC M X"` → `"  X\nab"`（ab 被移到下一行、空顶行写 X；旧为丢弃 ab）
  - `"abc\nxyz ESC M X"` → `"abcX\nxyz"` 不变
  - `"R0\nR1\nR2 ESC[1;1H ESC M TOP"` → `"TOP\nR0\nR1\nR2"`
- 真机复核（临时脚本 m.ps1，已删；含一次错误辨识）：先清屏/归位、写 R0/R1/R2、回到1;1、发 **ESC M**（不是 CSI M）再写 TOP、CSI5;1H 写 MREADY。调试 raw 输出确认收到 `<ESC>[1;1H<ESC>MTOP<ESC>[5;1HMREADY<CR><LF>`，最终 app 右栏 dump：
  `TOP\nR0\nR1\nR2\nMREADY\n\nC:\Users\sdkmgj\...\default-workspace>`
  截图 `docs/reference/android-screens/terminal-ansi-reverse-index-1080.png`。
  注：首版探针误写 `${e}[M`＝CSI M（delete line）导致 TOP/R2/空行的 Host 画面，不是 ESC M 的结果；纠正为 `${e}M` 后吻合。临时 DshTerminalRaw 诊断日志已回滚（grep0）。
- 清理 m.ps1（exists=False），关闭旧终端；安装**最终无诊断日志**的 build 后 `node tools\ui-smoke.mjs`→**16 PASS行/exit0**；133 单测、assembleDebug/lintDebug通过。
- 限制：修正只适用于无显式滚动区的顶行 RI；有显式 scroll region 仍按现有行数模型；仍未实现完整 VT、pending-wrap、grapheme、设备应答；本机 PowerShell/ConPTY。
