# XLSX 布尔值与共享字符串显示（v0.459.0，第 348/461 轮）

- 之前 XLSX 只对 `t="s"` 查 sharedStrings，其他类型原样输出 raw：布尔单元格显示 `1` / `0` 而不是 Excel 的 `TRUE` / `FALSE`。
- 新增纯函数 `xlsxCellDisplay(cellType, raw, sharedStrings)`：
  - `s` → 按 raw 索引 sharedStrings，越界/非数字返回空串；
  - `b` → raw（trim/lowercase）为 `1`/`true` → `TRUE`，`0`/`false` → `FALSE`，其他原样；
  - `e`（错误值）、`inlineStr`（内联字符串）、`str` 与无 type 数值原样输出。
- XLSX `<c>` 结束改调用 helper；共享字符串内容仍由原 sharedStrings XML 解析。未改变列对齐/空列占位逻辑。
- 新增 `SpreadsheetRefTest.convertsSharedStringsAndBooleanCellsToDisplayText` 1条覆盖 shared/越界/bool 1/false/inlineStr/number/error，**总单测 105→106**。
- 真机：openpyxl 生成 `xlsxboolprobe.xlsx`（A1=True、B1=False、C1='Text'）→右栏搜索打开→dump `—— 工作表 sheet1 ——\nTRUE | FALSE | Text`；截图 `docs/reference/android-screens/xlsx-boolean-values-1080.png`；删 Host probe（exists_after=False）重启回 OK；`node tools\ui-smoke.mjs` →16 PASS行/exit0；106单测、assembleDebug、lintDebug通过。
- 限制：日期/货币/百分比仍按 raw 数值（无样式数字格式解析），公式若没有缓存值仍为空，富文本/公式/样式/图片仍未处理。
