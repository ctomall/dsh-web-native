# XLSX 日期/时间样式数字格式（v0.462.0，第 351/464 轮）

- 之前 XLSX 数值单元格原样显示 serial（如 2024-01-01 显示 `45292`，带时间显示 `45292.524…`）。本轮在文本预览中识别日期/时间样式并格式化为可读日期/时间。
- `SpreadsheetRef.kt` 新纯函数：
  - `xlsxDateFormatCode(styleIndex, xfNumFmtIds, customFormats)`：按 cell 的 `s` 索引取 `xl/styles.xml` 的 `cellXfs/xf@numFmtId`，先查自定义 `numFmts/numFmt@formatCode`，否则用内置日期/时间 ID 14–22、45–47；无样式/越界/非日期返回 null。
  - `xlsxDateFormatLetters(code)`：去引号字面量、方括号条件/颜色、反斜线/`_`/`*` 转义后收集 ymdhs 字母；日期识别基于结果。 
  - `xlsxFormatSerialDateTime(serial, formatCode)`：Excel 1900 日期系统按天数+小数部分转 `LocalDate/LocalDateTime`（serial≥60 用 1899-12-30 基准，<60 用 1899-12-31）；含 y/d（或仅 m 无时间）→ `yyyy-MM-dd`，含 h/s → `HH:mm` 或 `HH:mm:ss`，两者都有 `yyyy-MM-dd HH:mm:ss`；不接受负数/NaN/超范围；不解析 elapsed `[h]` 为经过时长。
- XLSX preview ZIP 读取新增 `xl/styles.xml`；解析 `numFmt` 自定义表与 `cellXfs` xf numFmtId 列表；sheet 的 `<c>` 记录 `s`，numeric/无 type 且匹配日期样式时用格式化结果替换 raw display（普通数值、文本、布尔、错误值路径不变）。日期预览仍是文本提取，不按数字格式显示货币/百分比/千分位。
- 新增2条 `SpreadsheetRefTest`：日期样式解析（自定义164、内置14、默认/越界/null）与 serial 格式化（2024-01-01、日期时间12:34:56、time0.5=12:00:00、18:00、引号字面量不识别、负数拒绝）。**总单测 106→108**；第一次运行发现返回格式串而非日期值，改用 DateTimeFormatter/ LocalDate.toString 后通过。
- 真机：openpyxl 生成 `xlsxdateprobe.xlsx`（A1 date2024-01-01 `yyyy-mm-dd`；B1 datetime2024-01-01 12:34:56 `yyyy-mm-dd h:mm:ss`；C1 time18:00 `hh:mm`；D1 plain 45292；E1 date默认格式）→右栏搜索打开→dump `2024-01-01 | 2024-01-01 12:34:56 | 18:00 | 45292 | 2024-01-01`，截图 `docs/reference/android-screens/xlsx-date-formatting-1080.png`；普通数值45292保留未误判。
- 验证前参考 Host 已停（搜索失败未连接 DSH），重启隔离 Host@53999 后恢复正常；删 Host probe（exists_after=False），重启回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；108单测、assembleDebug、lintDebug通过。
- 限制：只做常见日期/时间日期系统的可读输出，不完整复刻 Excel 区域化格式（AM/PM、月名、小数秒、elapsed 时间、1904 日期系统、条件格式未做）；普通数字及公式缓存值仍未格式化。
