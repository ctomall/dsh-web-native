# 终端 CSI REP（重复前一个可打印字符）— v0.607.0（第 496/609 轮）

- 新增 `DshTerminalClient.terminalPlainText` 的 CSI `b` 分支：`REP` 重复前一个被绘制的可打印字符 `PS` 次（默认/0 → 1，范围 clamp 1..10000）。
- 抽出局部 `emitPrinted(text)`：打印单字符/代理对到当前 row/col，处理行首填充、宽字符 continuation、宽字换行（`autoWrap` + `columns`）。原普通可打印分支也改用该 emitter；`lastPrinted` 只在成功绘制非 zero-width code point 后更新，因此 SGR/OSC 等控制序列不会清掉之前的 REP 目标。
- 组合符/变体选择符/ZWJ 等 zero-width 仍沿原逻辑追加到前一字符，不成为 lastPrinted；REP 重复基础可打印字符，不试图重建任意 grapheme cluster（限制）。
- 新增 `DshTerminalTextTest.repeatsPrecedingPrintedCharacterWithCountDefaultsAndWideWrapping`（总测试 **153→154**）：
  - `a ESC[3b` → `aaaa`；
  - `x ESC[b`（省略参数）→ `xx`；
  - `a ESC[31m ESC[2b`（中间 SGR）→ `aaa`；
  - `😀 ESC[2b` → `😀😀😀`（代理对重复）；
  - `汉 ESC[2b` columns=5 → `汉汉\n汉`（第3次宽字换行）；
  - 无前字符 `ESC[3b` → 空串。
- 154 单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍179/171/8 PASSED；安装新 build 后 restart→`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：没有通过真实 PTY 发 CSI REP 的 device 截图/录屏；仅 JVM `terminalPlainText` 验收。REP 对后续组合符/emoji 变体仅重复基础 scalar 不重复完整簇；未支持 8-bit C1 CSI 0x9b。

## v0.620.0 第 509 轮：修 ESC c（RIS）后 REP 还记住旧字符的状态泄漏

- 回归：v0.607 REP 引入 `lastPrinted`；ESC c 仅重置 rows/cursor/saved/scroll/autoWrap，没有把 lastPrinted 清零。全屏复位后执行 CSI b 仍可能重复复位前最后一个字符（例如 `a ESC c ESC[2b` 会错误出 `aa`）。
- 修正：ESC c 分支在清 rows/autoWrap 后加 `lastPrinted = null`；复位后无前一字符时 REP no-op，复位后新打印字符仍可作为 REP 目标。
- 新测试 `DshTerminalTextTest.fullResetClearsTheRepetitionTarget`（总 **162→163**）：`a ESC c ESC[2b` → `""`；`a ESC c X ESC[2b` → `XXX`。
- 163单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 文本模型，无真实 PTY 截图。

## v0.634.0 第 523 轮：真实 PTY 验证 REP 与 HTS+CHT 成功（补先前 JVM-only 限制）

- 环境解锁：下载安装 ADBKeyboard 到 emulator-5556 并设默认 IME；之后 ADBKeyboard `ADB_INPUT_TEXT`/`ADB_INPUT_B64` broadcast 能输入终端 EditText（此前 Gboard+`adb input text`文本仍空，现可确认是 IME/adb 输入环境问题）。临时 APK 仅放 workspace `.tmp`，不进 repo。
- 在右侧栏附着运行中的 cmd.exe → 经 ADBKeyboard 输入 `powershell -NoProfile -EncodedCommand <UTF16LE base64>` → Enter，让真实 PTY 子进程输出 ESC 序列；PowerShell 先 `Clear-Host` 再打印两行标记。
- 真机 uiautomator 终端文本 + 截图 `docs/reference/android-screens/terminal-rep-hts-real-1080.png`（1080×2400，67397B，sha256 86f80b89…）：
  - 第一行 `aaaa|REP`：实际输出 `a ESC[3b |REP`，REP重复3次生效 → aaaa。
  - 第二行 `012345X|HTS+CHT`：输出 `012345 ESC H ESC[1G ESC[I X|HTS+CHT`。HTS在当前 col6 设置 custom stop；CUP回到 col0；CHT (CSI I) 命中 custom stop6，X 写到第6列，故 `012345X`。这同时证明 HTS 自定义 stop + CHT 使用了它。
- C1 真实验证有限：PowerShell `[char]155` 输出经 Windows 控制台编码变成 `?`（终端显示 `PTYREP=aaaa|C1=?31mOK?0m|END`），所以 C1 mapping 仍只 JVM 单测、不宣称真机 PTY 验证。REP/HTS/CHT 的真实 PTY 已验证成功。
- 环境恢复：IME 设回 Gboard、disable+uninstall ADBKeyboard、删除 `.tmp\ADBKeyboard.apk`、force-stop/start；清屏后的旧终端缺启动 banner 令第一次 ui-smoke 的 terminal 断言 FAIL；关闭该终端后重连（smoke fallback 新建终端）再跑 ui-smoke → 16 PASS行/exit0。当前 Gboard/default_ime 已恢复，无测试 IME 残留。
- 无 app 代码变化；165单测/assemble/lint沿用。先前「REP/HTS 仅JVM」限制由此真机证据解除；CBT/默认CHT/其他控制仍仅JVM。
