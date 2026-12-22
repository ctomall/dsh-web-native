# XLSX 百分比 / 千分位 / 货币简单数字格式（v0.463.0，第 352/465 轮）

- 上一轮 XLSX 日期/时间样式已格式化，但百分比、千分位和货币样式仍显示 raw 数值。本轮扩展 `xl/styles.xml` 样式应用到普通数字。
- `SpreadsheetRef.kt`：
  - 新增 `xlsxStyleFormatCode(styleIndex, xfNumFmtIds, customFormats)` 统一取自定义格式或内置表；内置数字 `0 General,1 0,2 0.00,3 #,##0,4 #,##0.00,5/6 $#,##0,7/8 $#,##0.00,9 0%,10 0.00%,49 @`；`xlsxDateFormatCode` 改为委托它后按日期字母过滤。
  - 新增 `xlsxFormatStyledNumber(raw, formatCode)`：
    - 取第一个 `;` 之前的正数格式；清理引号字面量/方括号条件颜色/转义后识别 `%`、`,` 分组、小数点后 `0/#` 小数位、常见货币符号 `$ € £ ¥ ￥ ₹ ₽ ₩`；
    - 百分比数值×100 后加 `%`；货币按符号位置前缀/后缀；千分位/小数位用 `DecimalFormat(Locale.US)` + **`RoundingMode.HALF_UP`**；负数符号前置；`General`、科学计数 `E`、分数 `?`、文本 `@`、非数字保持 raw；
    - 使用 `BigDecimal(raw)` 做缩放/舍入，避免不同平台 DecimalFormat 默认舍入/Float tie 差异。
  - XLSX 解析对 numeric/无 type 且 `serial` 可解析的单元格：先试日期样式 `xlsxFormatSerialDateTime`，不适用再试 `xlsxFormatStyledNumber`。
- 新增1条单测 `formatsPercentGroupedCurrencyAndPlainDecimals`：25.00%、50.0%、1,234.50、$1,234.50、后缀 €、-$12.35、42、General/E/非数字null；**总单测108→109**。
- 真机：openpyxl `xlsxnumprobe.xlsx` A1=0.25 `0.00%`；B1=1234.5 `#,##0.00`；C1=12.345 `$#,##0.00`；D1=-1234.5 `$#,##0.00`；E1=0.5 `0.0%`；F1 plain45292；G1 date `yyyy-mm-dd`。右栏打开 dump：
  `25.00% | 1,234.50 | $12.35 | -$1,234.50 | 50.0% | 45292 | 2024-01-01`
  首次设备对12.345显示 `$12.34`（DecimalFormat HALF_EVEN与JVM不同），改 BigDecimal + HALF_UP 重装复验 `$12.35`。
  截图 `docs/reference/android-screens/xlsx-number-formats-1080.png`；删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；109单测、assembleDebug、lintDebug通过。
- 限制：仅常见正数格式的简化预览；负数分区/括号会计格式、区域货币 locale、颜色条件格式、科学计数、分数、缩放比例、显式千分位省略、日期系统1904未做。
