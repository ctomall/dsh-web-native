# XLSX 跳过空行标记（v0.473.0，第 362/475 轮）

- 之前 XLSX 预览只输出 XML 中实际存在的 `<row>`，空行会被省略而看不出来：例如只填了 A1/A4/A7 时输出连续的 `row1\nrow4\nrow7`，看不出中间各空2行。
- 新增纯函数 `xlsxSkippedRowsMarker(previousRow, currentRow)`：`gap=current-previous-1`，gap>0 返回 `…（跳过 N 个空行）…`，否则 null（乱序/相邻不产生负计数）。
- XLSX sheet 解析记录每个 `<row r="N">` 的行号（缺失回退上一行+1）、`lastEmittedRow`；在行内容前插入标记行并追加 `\n`；`rowCount`/总表200行上限仍按实际 `<row>` 计数，不把跳过行展开成大量空行。其它 `<row>` 缺失 r 的旧文件行为保持连续。
- 新增 `SpreadsheetRefTest.marksSkippedXlsxRowsWithoutInventingNegativeGaps` 1条（gap2/gap1/相邻/乱序），**总单测118→119**。
- 真机：openpyxl 生成 `xlsxrowgapprobe.xlsx`（A1=row1、A4=row4、A7=row7，XML只写三行）→右栏搜索打开→dump：
  `—— 工作表 Sheet ——\nrow1\n…（跳过 2 个空行）…\nrow4\n…（跳过 2 个空行）…\nrow7`
  截图 `docs/reference/android-screens/xlsx-skipped-rows-1080.png`；删 Host probe（exists_after=False）重启OK；119单测、assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅标记真正未出现在 XML 中的空行；本来存在但全空的 `<row>` 仍输出空行不带标记；对超大稀疏行号只显示计数不会生成对应空白行；不改变 MAX200 行截断。
