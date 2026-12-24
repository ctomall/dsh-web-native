# 终端 NUL / DEL 填充字符忽略（v0.618.0，第 507/620 轮）

- 背景：PTY 输出可能带 NUL（U+0000）或 DEL（U+007F）等不显示的填充/控制字符；此前 `terminalPlainText` 会把它们留在最终文本。
- 在 `terminalPlainText` 的 C1 映射链后、进入解析状态机前新增：
  - `.replace("\u0000", "")`
  - `.replace("\u007F", "")`
- 注意：终端内部宽字占位 `TERMINAL_WIDE_CONTINUATION='\u0000'` 是在解析期间写入行缓冲的；本改动只清输入 raw 中的 NUL，不影响内部宽字占位/修复逻辑。不会移除正常可见字符。
- 新测试 `DshTerminalTextTest.ignoresNulAndDeletePaddingCharacters`（总测试 **160→161**）：
  - `a\u0000b` → `ab`
  - `a\u007Fb` → `ab`
  - `\u0000a\u007Fb\u0000` → `ab`
- 161单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 文本模型，未在真实 PTY 发 NUL/DEL 验证。
- 限制：未处理其他 C0 如 SO/SI 等；本改动只清 raw，不扩张终端协议。

## v0.619.0 第 508 轮：忽略仍未处理的 C0 / 未映射 C1 控制字符

- 在正常可打印分支中、zero-width 检查之后加入 `if (Character.isISOControl(codePoint)) { i += charCount; continue }`；原先已处理的 \n、\r、\t、\b、ESC 路径及 C1 映射仍先走各自分支，不会受影响；未处理的 SOH/STX/SO/SI/0x81/0x82 等不再被当可见字符写入行。
- 新测试 `DshTerminalTextTest.ignoresRemainingUnhandledIsoControlCharacters`（总 **161→162**）：
  - `a\u0001b\u0002\u000E\u000F\u0081c` → `abc`
  - `\u0000\u0007ok\u001F` → `ok`
  - `\u0003\u0004\u0082` → `""`
- 162单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍179/171/8 PASSED；安装新build→restart→ui-smoke16 PASS行/exit0。仅 JVM 文本模型，无真实 PTY/截图。
- 限制：这只是不显示未定义控制码，不实现 SO/SI charset 切换或其他 C0/C1 语义；保留现有 zero-width/组合符逻辑。
