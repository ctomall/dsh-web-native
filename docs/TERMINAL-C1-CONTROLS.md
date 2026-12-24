# 终端 8-bit C1 控制形式（v0.608.0，第 497/610 轮）

- `terminalPlainText(raw, columns)` 在归一化/清 OSC 前先把 8-bit C1 编码映射为已有 7-bit ESC 形式：
  - `U+009B` CSI → `ESC [`
  - `U+009D` OSC → `ESC ]`
  - `U+009C` ST → `ESC \`（让 `TERMINAL_OSC` 正则的 ST 结束符可匹配 C1 OSC）
  - `U+0084` IND → `ESC D`
  - `U+0085` NEL → `ESC E`
  - `U+008D` RI → `ESC M`
- 映射后继续原有 NFC → OSC 删除 → charset 删除 → CRLF 归一 → 现有 CSI/ESC 状态机；不改变 7-bit 路径/打印/REP/宽字逻辑。
- 新测试 `DshTerminalTextTest.acceptsEightBitC1FormsOfCsiOscIndNelAndReverseIndex`（总测试 **154→155**）：
  - `\u009B31mred\u009B0m` → `red`；
  - `\u009D0;title\u009Cok` → `ok`（8-bit OSC + ST 被移除）；
  - `ab\u0084X` → `ab\n  X`（IND 下移保列）；
  - `ab\u0085X` → `ab\nX`（NEL 下移归零）；
  - `ab\u008DX` → `  X\nab`（RI 顶行反向滚动）。
- 154→155 JVM 单测、assembleDebug、lintDebug 通过；ROLE-AUDIT 仍179/171/8 PASSED；安装新 build→restart→`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只映射上述 C1 子集；其他 C1（如 NEL之外的SS2/SS3/DC1等）未处理；未在真实 PTY 设备屏上验证 C1 输出；仅 JVM `terminalPlainText` 断言；C1 映射会作用于输入字符串中的对应 U+0084/0085/008D/009B/009C/009D 字符。
