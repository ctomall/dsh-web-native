# 终端 DCS / SOS / PM / APC 控制字符串清除（v0.613.0，第 502/615 轮）

- 问题：`terminalPlainText` 之前只清除 OSC（ESC ] … BEL/ST）与 charset 选择，不识别 DCS（ESC P）、SOS（ESC X）、PM（ESC ^）、APC（ESC _）等控制字符串；这类带负载序列可能进入可见文本或产生伪字符。
- 新增 `TERMINAL_STRING_CONTROL = Regex("\u001B[P^_X][\\s\\S]*?(?:\u0007|\u001B\\\\)")`，在 NFC 前与 OSC 清理同阶段非贪婪移除；起首为 ESC 后跟 P/X/^/_，终止为 BEL 或 ST（ESC \）。
- 同步扩展 8-bit C1 映射：U+0090→ESC P（DCS）、U+0098→ESC X（SOS）、U+009E→ESC ^（PM）、U+009F→ESC _（APC）；它们与已有 U+009C→ESC\ 配合由新 regex 移除。
- 新测试 `DshTerminalTextTest.stripsDcsApcPmAndSosControlStrings`（总测试 **156→157**）：
  - `ESC P+q544e ESC\ ok` → `ok`
  - `ok ESC_ ignored ESC\` → `ok`
  - `ok ESC^ private ESC\` → `ok`
  - `ok ESCX sos ESC\` → `ok`
  - `ok \u0090data\u009C` → `ok`（C1 DCS/ST 映射后清除）
- 157 单测、assembleDebug、lintDebug 通过；ROLE-AUDIT 仍179/171/8 PASSED；安装新 build→restart→ui-smoke16 PASS行/exit0。
- 限制：仅识别以 BEL 或 ST 终止的序列；未终止的 DCS/APC/etc 不被 regex 消费，可能继续显示/影响文本；只验证 JVM 模型，无真实 PTY/设备 ANSI 截图；未扩展 C1 的其他控制。

## v0.614.0 第 503 轮：未终止的 DCS/SOS/PM/APC 也吞到输入结束

- 修补 v0.613 的显式限制：原 `TERMINAL_STRING_CONTROL` 必须有 BEL 或 ST 结束符才匹配；未终止序列会留下 ESC/负载。
- 正则终止分支加 `\z`（绝对输入结束）：`(?:\u0007|\u001B\\|\\z)`，仍非贪婪；有正常终止时在第一个 BEL/ST停，无终止则吞到末尾。C1 映射在清理前照旧。
- 新测试 `DshTerminalTextTest.unterminatedControlStringsAreDiscardedThroughEndOfInput`（总 **157→158**）：
  - `before ESC P payload` → `before`
  - `before ESC_ unterminated\nnext` → `before`（跨换行至输入结束）
  - `before ESC^ private` / `before ESCX sos` / `before \u0090payload` → `before`
- 158单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 验证，无真实 PTY/截图。
- 仍限制：这不代表支持 DCS 协议内容（只丢弃）；未处理其他 C1；OSC regex 行为未改；应用后整段文本到末尾都被视为控制字符串字节而隐藏，符合终端未终止字符串语义但可能影响异常输入。

## v0.615.0 第 504 轮：OSC 正则改非贪婪并处理未终止标题串

- 原 `TERMINAL_OSC = Regex("\u001B\\][^\u0007]*(?:\u0007|\u001B\\\\)")` 贪婪、只处理有 BEL/ST 的情形；多条 OSC 可能被跨段吞并，未终止 OSC 会把标题负载留下。
- 改为 `Regex("\u001B\\][\\s\\S]*?(?:\u0007|\u001B\\\\|\\z)")`：从 ESC ] 起非贪婪，遇首个 BEL 或 ESC \ 即停；允许 OSC 数据中有换行；若到输入末尾仍未终止则丢弃到 \z。C1 OSC 仍先映射为 ESC ]。
- 新测试 `DshTerminalTextTest.oscStopsAtFirstTerminatorAndDiscardsUnterminatedTail`（总 **158→159**）：
  - `a OSC0;first ST b OSC1;second BEL c` → `abc`（首终止符即停，不吞掉中间 b）；
  - OSC 标题含换行+ST → 保留前后文本 `ab`；
  - `before ESC]0;unterminated-title` → `before`；
  - `before` + C1 OSC 未终止 → `before`。
- 159单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅JVM文本模型，无真实PTY/截图。

## v0.617.0 第 506 轮：已终止控制串后残留的单独 ST 标记也忽略

- 清理顺序：C1 映射 → TERMINAL_STRING_CONTROL、TERMINAL_OSC 移除（终止符一起消耗）→ charset 移除 → 额外 `.replace("\u001B\\", "")` 去掉任何仍孤立的 ST（ESC 反斜杠）；C1 U+009C 在映射阶段就是 ESC\，所以也覆盖。
- 背景：终止符只在被 regex 消耗时有意义；若单独出现在可见文本间，旧 parser 会把 ESC\当普通未知控制处理并可能泄漏出反斜杠/占位。现在统一丢弃。
- 新测试 `DshTerminalTextTest.standaloneStringTerminatorsAreIgnored`（总 **159→160**）：
  - `a ESC\ b` → `ab`
  - `a \u009C b` → `ab`
  - `a ESC\ b \u009C c` → `abc`
- 先前 DCS/OSC unterminated/terminated 测试仍通过；160单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM文本模型，无真实PTY/截图。

## v0.635.0 第 524 轮：真实 PTY 验证 OSC、DCS、默认 CHT、CBT；C1 仍仅 JVM

- 因 v0.634 ADBKeyboard 方案成功，本轮重新临时装载 ADBKeyboard（测后卸载）-> 真实 cmd.exe PTY 发 PowerShell encoded command -> Clear-Host 后输出四行；uiautomator 读取到真实终端文本：
  - `OSC:XY`：`X ESC ] 0;title ESC \ Y` 中 OSC 串被清除、前后文本保留（真实 OSC 终止符 ST 生效）。
  - `DCS:AB`：`A ESC P foo ESC \ B` 中 DCS 串被清除、A/B 保留（真实 DCS 终止符）。
  - `01234567X9|CHT`：默认8列 CHT 从 col0 跳到8，X 覆盖原'8'并保留原'9'，再 G11 写 |CHT；证明默认 CHT。
  - `01234567X9abcdefgh|CBT`：原 `0123456789abcdefgh` 从 col18 CBT2 回到 col8 覆盖 X，保留原9abc…h；证明多步 CBT。
  - 截图 `docs/reference/android-screens/terminal-osc-dcs-cht-cbt-real-1080.png`（1080×2400，84120B，sha256 c68ab49a…）。
- C1 仍无真机成功证据：普通 `[char]155` 与 raw stdout bytes 0x9B 两种方式经 Windows 控制台/ConPTY 路径均变成 `?`（显示 `C1:?1mRED?m`），所以 C1 映射仍仅 JVM 单测。不将 C1 计入真机通过。
- 环境再次恢复：IME回Gboard、disable+uninstall ADBKeyboard、删.tmp APK；清屏旧终端无 banner 使 smoke terminal 需关闭后重连新建，再跑 `node tools\\ui-smoke.mjs`→16 PASS行/exit0；165单测/assemble/lint无app代码。
