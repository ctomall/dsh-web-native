# 终端未知 ESC 序列消费（v0.625.0，第 514/627 轮）

- 问题：`terminalPlainText` 对已知 ESC 7/8/c/D/E/M 与 CSI 有处理，但其它 ESC 序列（例如 HTS `ESC H`、DECALN `ESC # 8`）没有通用消费；ESC 本身落入 ISO control 忽略后，后续 final/intermediate 字节会被当普通文字打印，出现 `H`、`8` 等泄漏字。
- 在 CSI 分支后、主 `when(ch)` 前加通用 ESC 回退：
  - 从 ESC 后的字节开始，跳过 `0x20..0x2F` 的中间字节（如 `#`）；
  - 若遇到 `0x30..0x7E` 的 final 字节，则将 `i` 设为 final+1 消费整个序列；
  - 否则只消费 ESC 本身（不越界，末尾孤立 ESC 仍会被后续 ISO control 检查丢弃）。
- 此回退在已知 ESC/CSI 处理之后执行，所以不影响 ESC 7/8/c/D/E/M 或合法 CSI 的语义。未知 ESC 只是被忽略，不实现其功能（例如 `ESC # 8` 不 fill screen，ESC H 不设自定义 tab stop）。
- 新测试 `DshTerminalTextTest.unknownEscapeSequencesAreConsumedWithoutLeakingFinalByte`（总 **163→164**）：
  - `ab ESC Z cd` → `abcd`
  - `ab ESC H cd` → `abcd`
  - `ab ESC # 8 cd` → `abcd`
  - `ab ESC`（末尾孤立）→ `ab`
- 164单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 文本模型，无真实 PTY 截图。
- 限制：截断/不完整 ESC 后若有中间字节仍可能泄漏其字节（只消费 ESC 本身）；未实现未知 ESC 的功能；未覆盖全部 C1/8-bit escapes。

## v0.626.0 第 515 轮：截断/不完整 ESC 与 CSI 也不再泄漏尾字节

- v0.625 的已知限制：未知 ESC 后只有中间字节到末尾（如 `ab ESC #`）或未拿到 final 的 CSI（如 `ab ESC [ 12`）会把剩余字节当文字打印。本轮在 fallback 中收紧：
  - 末尾孤立 ESC → 只消费 ESC；
  - ESC 后为 `[` 且没有合法 CSI final（合法 CSI 已在前面 `continue`）→ 吞到 `cleaned.length`；
  - 跳过中间字节后到达末尾 → 吞到输入末尾；
  - 找到 final（0x30–0x7E）→ 消费整个序列，否则消费 ESC 本身。
- 在既有 `unknownEscapeSequencesAreConsumedWithoutLeakingFinalByte` 增两断言（总测试数仍164）：`ab ESC#` → `ab`；`ab ESC[12` → `ab`。原 `ESC Z/H/#8` 与末尾孤立 ESC 断言仍通过。
- 164单测、assembleDebug、lintDebug通过；ROLE-AUDIT179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 文本模型，无真实PTY/截图。
- 仍限制：不完整控制串到最后可能隐藏其后的全部文本（终端语义下合理）；不实现未知 ESC 功能；未覆盖全部 C1 边角。
