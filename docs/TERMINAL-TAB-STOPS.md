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

## v0.628.0 第 518 轮：自定义 Tab Stop — ESC H (HTS) 与 CSI g (TBC)，RIS 恢复默认

- 状态：`defaultTabStops=true`、`customTabStops=sortedSetOf<Int>()`、`clearedDefaultTabStops=mutableSetOf<Int>()`；默认仍每8列。
- `nextTabStop(from)`：default开启时取下一个8倍数，跳过被清除默认 stop；与 custom 中 >from 的最小值取最小；无 → null。
- `previousTabStop(from)`：default开启时取 `<from` 的最近8倍数（跳过清除）；与 custom `<from` 最大值取最大；无且 from>0 → 0（保持旧 CBT 到左边界的回归 expectation），from0 → null。
- ESC H（HTS）：col>0 时，若 default开启且 col%8==0 → 从 clearedDefaultTabStops 移除 col（恢复默认stop），否则加入 customTabStops（可在非8倍数列加stop）。
- CSI g（TBC）：省略/0 → 清除当前列 stop（default8倍数加入 cleared，同列 custom 移除）；3 → 清除全部（defaultTabStops=false，两集合清空）；其它参数忽略。注意 0x9B C1 CSI 已映射，因此同样支持。
- `\t`、CSI I(CHT)、CSI Z(CBT) 改用 next/previous helpers：CHT 逐次找下一 stop 并受 columns 上限约束/补空格，CBT 逐次 previous，超出无 stop 回左边界0（与旧测试一致）。
- ESC c RIS 除原重置外新增 defaultTabStops=true、清 two sets。
- 新测试 `htsAndTbcCustomizeTabStopsAndRisRestoresDefaults`（总 **164→165**）：
  - `012345 ESC H CSI1G \t X` → `012345X`（custom stop6 早于默认8）；
  - `12345678 CSI g CSI1G \t X` → `12345678        X`（清掉8，下一stop16）；
  - `abc CSI3g CSI1G \t X` → `Xbc`（全清后 tab 不动，X覆盖首列）；
  - HTS custom6→ESC c→RIS→`a\tX` 回默认8：`a       X`；
  - 清默认8→ESC c→`a\tX` 也回默认8：`a       X`；
  - 清默认8后 ESC H 在当前 col8 恢复默认 stop→CSI1G→tab → `12345678X`。
- 既有 `forwardAndBackwardTabCommandsUseEightColumnStops` 原6断言仍通过（CHT/CBT backward overflow→col0）。
- 165单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 模型，无真实PTY。
- 限制：HTS col0不设置；TBC1/2等忽略；未验证与各真实终端实现完全一致；未知 ESC fallback 不再吞 ESC H，由专门分支处理。

## v0.631.0 第 520 轮：补 CHT 命中 custom stop 与 TBC 仅清当前 custom stop 断言

- `htsAndTbcCustomizeTabStopsAndRisRestoresDefaults` 增2断言（总测试数仍165）：
  - `012345 ESC H CSI1G CSI[2I X` → `012345  X`：custom stop6 先命中（第一跳 col6），第二跳落到默认8，随后 X 写 col8（行长度补到8）。
  - `012345 ESC H CSI g CSI1G \t X` → `012345  X`：在当前 col6 执行 TBC0 只从 customTabStops 移除6，不清默认8；回col0后 tab 落默认8。
- 验证 `nextTabStop` 同时考虑 custom+default、TBC0 分流逻辑；仅测试/文档，无 app 代码；165单测/assemble/lint通过，ROLE-AUDIT PASSED；无新截图/设备操作。安装/UI smoke16为v0.629 app未变的上一基线。

## v0.633.0 第 522 轮：补 HTS col0 忽略与 TBC1 忽略断言

- `htsAndTbcCustomizeTabStopsAndRisRestoresDefaults` 增2断言（总测试数仍165，全部通过）：
  - `012345 ESC H CSI1g CSI1G \t X` → `012345X`：TBC 参数1按实现忽略，不删除 custom stop6，所以仍停在6。
  - `ESC H a \t X` → `a       X`：在 col0 执行 HTS 不设置 stop，后续 tab 仍用默认8。
- 仅测试/文档，无 app 代码；165单测/assemble/lint通过；ROLE-AUDIT PASSED；无新截图/设备操作（ui-smoke16沿用 app 未变基线）。

## v0.634.0 第 523 轮：HTS+CHT 真机 PTY 实证

- ADBKeyboard 输入 PowerShell encoded command 至 cmd.exe，真实 PTY 输出 `012345 ESC H ESC[1G ESC[I X|HTS+CHT`；终端 uiautomator/screenshot 显示第二行 `012345X|HTS+CHT`：HTS 在 col6 设置 custom stop，CHT 使用 custom stop6 写 X。截图 `terminal-rep-hts-real-1080.png`（同见 TERMINAL-REP v0.634 节）。
- 仍仅 JVM：默认8列CHT/CBT、CHT/CBT 多步/边界、TBC等其余组合。

## v0.635.0 第 524 轮：默认 CHT / CBT 真机 PTY 实证

- 同一 ADBKeyboard→PowerShell→cmd PTY 方法，uiautomator 读取：`01234567X9|CHT`（默认8列 CHT 命中）与 `01234567X9abcdefgh|CBT`（col18 CBT2 回8）；截图 `terminal-osc-dcs-cht-cbt-real-1080.png`。
- 真机现已验证：HTS+CHT custom（v0.634）、默认 CHT、CBT2（v0.635）；TBC / 清默认 / 回默认等仍 JVM。

## v0.636.0 第 525 轮：真实 PTY 验证 TBC 清除默认 stop8 与 ESC c RIS 恢复默认

- 同 v0.634/635 ADBKeyboard→PowerShell→cmd PTY 法。
- 第一条命令 `Clear-Host; ... "12345678"+ESC+"[g"+ESC+"[1G"+ESC+"[I"+"X|TBC"`：TBC省略参数/0在 col8 清除默认 stop；回到 col0 后 CHT 跳过8取下一默认16，X写第16列，保留8个填充空格。真机 uiautomator显示 `12345678        X|TBC`；截图 `docs/reference/android-screens/terminal-tbc-cleared-default-real-1080.png`（1080×2400，66606B，sha256 db990c61…）。
- 第二条命令 `ESC c`（RIS）后输出 `a\tX|RIS`：RIS重置 defaultTabStops=true 并清 custom/cleared，随后 tab 回到默认8 → `a       X|RIS`；截图 `terminal-ris-restores-tabs-real-1080.png`（63736B，sha256 79a4c9b8…）。
- 由此真机 PTY 已验证：REP、HTS+CHT custom、OSC/DCS、默认CHT/CBT、TBC清默认8、RIS恢复默认tab stops。C1仍仅JVM；TBC3全清/custom stop清除等仍JVM。
- 测后 Gboard恢复、ADBKeyboard disable+uninstall、.tmp APK删；关闭清屏终端→重启→ui-smoke16 PASS行/exit0。无app代码变更；165单测/assemble/lint。

## v0.638.0 第 527 轮：真实 PTY 验证 CSI 3g 清空全部 Tab Stop 与之后 HTS 新建 custom stop

- 同 ADBKeyboard→encoded PowerShell→cmd PTY 方法，先执行 `Clear-Host; "abc"+ESC+"[3g"+ESC+"[1G\tX"+ESC+"[4G|TBC3`：TBC3 清除所有默认 stops；回 col0 后 tab 不动，X 覆盖 'a' 得 `Xbc`，G4 写标记 → uiautomator `Xbc|TBC3`。截图 `docs/reference/android-screens/terminal-tbc3-clear-all-real-1080.png`（1080×2400，64486B，sha256 03e4fd6c…）。
- 在 default stops 已清状态下执行 `Clear-Host; "012345"+ESC+"H"+ESC+"[1G"+ESC+"[I X|HTS-after-TBC3`：HTS 把 col6 加为 custom stop，CHT 命中该 stop 写 X → `012345X|HTS-after-TBC3`。截图 `terminal-hts-after-tbc3-real-1080.png`（67922B，sha256 fcf3024d…）。
- 真机 PTY 现已验证 TBC3（全清）与 default=false 时 HTS 添加 custom；TBC0 clear default/custom、TBC0 custom、RIS reset 等也已验证（见前几节）；仅 JVM 的组合更少（例如 HTS 恢复已清默认8的真机路径仍JVM）。
- 测后再次恢复：Back隐藏键盘、IME切回Gboard、disable+uninstall ADBKeyboard、删.tmp APK；关清屏旧终端；force-stop/start→ui-smoke16 PASS行/exit0。无app代码变更；165单测/assemble/lint。
