# 终端纯文本：双宽字符占两列（v0.413.0，第 301 轮）

## 改动

- `terminalPlainText` 的二维行缓冲以“终端列”为单位（`StringBuilder` 每字符即一格）：
  - 常见 BMP 双宽/全角字符（CJK、韩文、片假名、全角标点等）现在在下一格写入内部占位符
    `TERMINAL_WIDE_CONTINUATION='\u0000'`，游标 `col += 2`；输出时移除占位符。
  - 覆盖/清除一笔宽字符的任一半时，末尾 `normalizeTerminalWideCells()` 把孤立半格改为空格，避免 NUL 泄漏。
  - 回退 `\b` 在上一格是宽字符占位时整对删除（两格）；`\r`、CSI G/H、A/B/E/F 后的覆盖仍按列位置工作。
  - CSI X/P/@ 等格级编辑在宽字符半格上切断后由 normalize 修复。不改变既有 ASCII 行为。
- 判定范围为常见 East Asian Wide/Fullwidth BMP：1100–115F、2329/232A、2E80–303E、3040–A4CF、
  AC00–D7A3、F900–FAFF、FE10–FE19、FE30–FE6F、FF01–FF60、FFE0–FFE6（保守近似 wcwidth）。

## 单测（总单测 71→75；DshTerminalTextTest 12→16）

新增 4 条：
- `wideCharactersOccupyTwoCellsAndCursorMovementCountsCells`：`a汉b`、CSI `3G` 命中「汉」的续格→`a Xb`、
  `汉` 后 `1D` 到第二列写 X→` X`，并验证片假名カ。
- `wideCharacterOverwriteClearsBothCells`：`abc\r汉`→`汉c`（宽字覆盖两格）；`汉\rＡ`→`Ａ`；`汉\rX`→`X `。
- `backspaceErasesWidePair`：`汉\bX`→`X`；`X汉\bY`→`XY`。
- `editingRepairsOrphanedWideHalfCells`：`汉X` 后回退2清行尾→宽字符不留半格（输出空格）；
  `a汉b` 在续格 CSI P 删除→`a b`。

## 限制

- 仍只是去 ANSI 的纯文本近似，不是完整终端模拟器；**没有真机 ANSI 宽字符实测**（仅 JVM 单测）。
- 代理对 emoji、零宽/组合标记/变体选择符、宽字符输入法预编辑未按 wcwidth 完整处理；未处理 DECAWM 自动换行回绕。
- 「wide char」此前 gap-terminal 的宽字符宽度子项部分完成；完整 VT、光标/回滚、真机核对等仍在 gap-terminal pending。
