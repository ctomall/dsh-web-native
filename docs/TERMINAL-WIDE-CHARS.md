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
## v0.421.0 第 309 轮：代理对 emoji 两格与半格修复

- `terminalPlainText` 遇到有效 UTF-16 高/低代理对（如 😀 U+1F600）按两列写入两个 code unit，光标 col+=2；`normalizeTerminalWideCells` 识别有效代理对，孤立高/低代理变空格；`\b` 删除整对代理。
- 新 `DshTerminalTextTest.surrogatePairEmojiOccupiesTwoCellsAndRepairsHalfOverwrites`：emoji+`1D` 写 X→` X`；`a😀b` `3G` 命中低代理→`a Xb`；emoji 后 `\bX`→`X`。总单测 **81→82**（DshTerminalTextTest17）。
- 仍不完整：组合标记/变体选择符/零宽字符仍非零宽；emoji 的 EastAsianWidth/WCWidth 分类（部分 emoji 实际宽1或2）未细分；DECAWM 自动换行/完整 VT 未做；未真机 ANSI emoji 核对。
## v0.425.0 第 313 轮：按列宽自动换行（DECAWM）

- `terminalPlainText(raw: String, columns: Int = 0)`：columns=0 保持旧行为；终端面板取 `DshTerminalInfo.cols`（state info cols>0也更新）并传入。
- 当 columns>0 且 autoWrap=true：打印前若 `col + charWidth > columns && col > 0`，整字符换到下一行（宽字符/代理对宽2整字换行，不留半格）；`advanceLine()` 统一处理滚动区底部滚屏或新行，并重置col=0。
- `CSI ?7 h/l` 切换 autoWrap（默认开）；关闭时超宽不换行。普通换行仍只在显式 `\n`/滚动行结束；填满最后一列后不立刻插入空行。
- 新 `DshTerminalTextTest.autowrapWrapsAtColumnsForNarrowAndWideCharsAndHonorsMode7`（5断言）：abcde+f→换行；ab汉字 cols5→ab汉/字；填满后显式换行不空行；?7l关闭/再?7h恢复。总单测 **83→84**。
- 仍未完整：延迟换行(Cursor pending wrap)下 backspace/光标语义未细测；组合/零宽、device status reply、完整VT未做；无新的真机ANSI截图（面板cols由info读取）。
## v0.426.0 第 314 轮：水平 Tab 到 8 列制表位

- `terminalPlainText` 新增 `\t` 分支：`next=((col/8)+1)*8`；无列宽时补空格到 next；有 columns 时 `target=next.coerceAtMost(columns)`，补空格到 target 并 `col=target`（不再把字面 Tab 当1列打印）。
- 与 DECAWM 配合：cols=8 时 `a\tb`→`a`补7空格后填满，b整字换行（`a       \nb`）；20列时 `12345678\tx`→16列处x（8空格）。
- 新 `DshTerminalTextTest.tabAdvancesToEightColumnStopsAndClipsAtWidth` 4断言；总单测 **84→85**。
- 仍未做：非8倍数自定义 tab stop（HTS/TBC）、vertical tab/form feed、组合/零宽字宽及完整VT。
## v0.443.0 第 332 轮：NFC 预组合 + 组合记号/变体选择符/ZWJ 零宽

- `terminalPlainText` 清洗后先 `java.text.Normalizer.normalize(..., NFC)`：可由预组合字符表达的拉丁重音会合成一个码点，避免组合记号额外推进 col（e+◌́→é）。
- 新增 `isTerminalZeroWidth(codePoint)`：Unicode 类别 NON_SPACING_MARK/ENCLOSING_MARK/COMBINING_SPACING_MARK，以及 U+200B..U+200D、U+2060、U+FEFF、VS U+FE00..FE0F、VS补充 U+E0100..E01EF；打印分支遇到时跳过且不推进 col。不能 NFC 合成的残留重音仍会被忽略（不显示附加符号，但不破坏光标列）。
- 新 `DshTerminalTextTest` 2 条：`e\u0301X`→`éX`、`e\u0301\bX`→`X`、`a\u0308X`→`äX`；emoji+VS16+X/删/emoji+ZWJ+X 不推进列。总单测 **95→97**。
- 开发中发现零宽分支误用 `continue` 未推进 i 导致测试挂起；改为 `i += charCount` 后完整单测5秒内通过。复杂 ZWJ emoji 序列仍按多个宽字符计（未实现 grapheme cluster/字体 shaping 宽2整簇）；完整VT/真机ANSI仍未做。
