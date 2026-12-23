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
## v0.495.0 第 384 轮：1904（Mac）日期系统

- 之前 `xlsxFormatSerialDateTime` 固定 1900 系统，忽略 workbook.xml 的 `<workbookPr date1904="1">`，Mac 起源的 workbook 日期会差 1462 天。本轮：
  - workbook.xml 解析时读 `workbookPr/@date1904`（`1`/`true`，忽略大小写）→ `xlsxDate1904`；
  - `xlsxFormatSerialDateTime(serial, formatCode, date1904=false)` 新增可选参数：date1904 时 `adjusted=serial+1462.0` 再按原 1900 基底转换（1904-01-01 serial0→1904-01-01；2024-01-01 serial43830→2024-01-01）；纯时间格式如 `h:mm:ss` 仍只输出时间（加整数天不改变小数部分）；默认 false 调用保持原行为；
  - XLSX preview 日期格式化传该 flag。数字其它格式与 1900 系统兼容逻辑不变。
- 单测：新增 `formatsMac1904DateSystemSerialsWithOffset`（serial0/1、2024-01-01日/含时间、12:00:00、false对照）1条，**总123→124**。
- 真机：openpyxl `wb.epoch=CALENDAR_MAC_1904`，Scores表改名 MacDates，A1 datetime(2024,1,1) fmt yyyy-mm-dd（serial43830）、B1 2024-01-01 12:34:56 fmt yyyy-mm-dd h:mm:ss、C1 time(12:00) fmt h:mm:ss（serial0.5）；XML确认 workbookPr date1904=1 →右栏打开 dump：
  `—— 工作表 MacDates ——\n2024-01-01 | 2024-01-01 12:34:56 | 12:00:00`
  截图 `docs/reference/android-screens/xlsx-1904-date-system-1080.png`；删 Host probe（exists_after=False）重启OK；124单测、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只处理 workbookPr date1904日期系统开关；持续时长（[h]/[m]/[s]）仍由原日期格式逻辑近似，不专门测试；个别日期格式字符/本地化月名/1900闰年 bug 边界未扩展，沿用旧映射。
## v0.496.0 第 385 轮：累计时长 `[h]` / `[m]` / `[s]`

- 之前日期格式检测跳过方括号里的字母，所以 `[h]:mm:ss` 只按普通时间处理（1.5 会显示 12:00:00 而不是 36:00:00）；bracket-only 的 `[s]` 更因 `xlsxDateFormatLetters` 为空直接回退 raw。
- 新增 `xlsxFormatElapsedSerial(serial, code, unit)`：totalSeconds=round(serial*86400)，支持：
  - `[h]`：`总小时:mm[:ss]`（是否含秒看 code 中括号外是否还有 s/ss），超过24h不取模；
  - `[m]`：`总分钟[:ss]`；
  - `[s]`：总秒数字。
  方括号 token 用 `\[\s*([hHmMsS]+)\s*]` 识别，`[Red]` 等颜色不匹配；在 `xlsxFormatSerialDateTime` 进入日期/1904偏移前处理，所以累计时长不受 date1904 +1462 影响。
- `xlsxDateFormatCode` 接受方括号内纯时长 token 的 format code（即使括号外没有日期字母），否则 `[s]` 不会进入格式化路径。
- 单测新增 `formatsElapsedDurationStylesWithTotalsBeyondADay`（36:00:00、36:30、90:00、5400、date1904=true仍36h）并扩展 code 检测 `[s]`，**总单测124→125**。
- 真机：openpyxl Durations 表 A1 1.5 `[h]:mm:ss`（归一内置46）、B1 1.5208333333 `[h]:mm`、C1 0.0625 `[m]:ss`、D1 0.0625 `[s]` 自定义166 →首轮 dump `36:00:00 | 36:30 | 90:00 | 0.0625`（D 因 dateCode 过滤回退），修后重装 dump：
  `36:00:00 | 36:30 | 90:00 | 5400`
  截图 `docs/reference/android-screens/xlsx-elapsed-durations-1080.png`；删 Host probe（exists_after=False）重启OK；125单测、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：不含亚秒（`.000` 被舍入到整秒）；只做主流冒号布局，不逐字符复刻 `[h]:mm` 与缺失字段/异常分隔符的组合；负数 elapsed 仍由原 `serial<0` 返回 null；颜色/区域段/本地化标签不专门处理。
## v0.498.0 第 387 轮：AM/PM 12 小时制时间

- 之前带 `AM/PM` 的格式（内置18/19、custom）统一按24小时 `HH:mm[:ss]` 输出：例如 18:00 显示 18:00 而非 06:00 PM。本轮在 `xlsxFormatSerialDateTime` 的 time 分支检测 code 中 `AM/PM`（忽略大小写）：
  - 小时使用 `h`（1..12，无前导0）；若 code 含 `hh` 则用两位 `hh`（如 06:00 PM）；
  - 有 s/ss → `:mm:ss a`，否则 `:mm a`；`DateTimeFormatter` 用 Locale.US 输出 AM/PM；
  - 纯日期或普通24h格式行为不变；date1904/日期混合仍使用原 dateTime 计算；累计时长 `[h]` 分支优先不受影响。
- 单测新增 `formatsTwelveHourAmPmDateTimes`：午夜12:00 AM、6:00 AM、正午12:00 PM、6:00 PM、hh 06:00 PM、3:04:05 PM、2024-01-01 3:04:05 PM，**总单测125→126**。
- 真机：openpyxl TimeStyles A1 00:00 h:mm AM/PM、B1 06:00、C1 18:00 hh:mm AM/PM、D1 15:04:05 h:mm:ss AM/PM、E1 datetime(2024-01-01 15:04:05) yyyy-mm-dd h:mm:ss AM/PM →右栏 dump：
  `12:00 AM | 6:00 AM | 06:00 PM | 3:04:05 PM | 2024-01-01 3:04:05 PM`
  截图 `docs/reference/android-screens/xlsx-ampm-time-styles-1080.png`；删 Host probe（exists_after=False）重启OK；126单测、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只识别 `AM/PM`，不专门支持 `A/P` 缩写/本地化 上午/下午/`[locale]`；hh检测是对 code 的简单 contains，引号字面量含 hh 的极端格式未处理；月名等其它日期 token 仍非完整 Excel 格式引擎。
## v0.517.0 第 406 轮：内置英文缩写月名日期

- 之前内置 numFmtId15 `d-mmm-yy`、16 `d-mmm`、17 `mmm-yy` 虽在日期映射中，但 date 输出统一 ISO yyyy-MM-dd，丢月名。本轮对这三个精确格式（忽略大小写）用 `DateTimeFormatter` pattern d-MMM-yy / d-MMM / MMM-yy + Locale.ENGLISH；其它日期/时间/AMPM/1904/累计时长路径不变。原日期输出约定对这三个内置格式例外。
- 单测新增 `formatsBuiltinAbbreviatedMonthNames`（1-Jan-24、1-Jan、Jan-24），**总单测126→127**。
- 真机：openpyxl MonthNames 表三个2024-01-01，styles.xml cellXfs numFmtId=15/16/17 →安装 build→右栏 dump：
  `—— 工作表 MonthNames ——\n1-Jan-24 | 1-Jan | Jan-24`
  截图 `docs/reference/android-screens/xlsx-month-name-dates-1080.png`；删 Host probe（exists_after=False）重启OK；127单测、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅三个精确内置缩写月名格式，不泛化 custom 中的 mmm/ddd、月份全名、大小写/本地化月名、分隔符或 AM/PM 组合；这些仍走原 ISO 日期+时间近似或原路径。
## v0.541.0 第 430 轮：内置斜杠日期/日期时间 m/d/yy 与 m/d/yy h:mm

- `xlsxFormatSerialDateTime` 的 monthNamePattern 精确匹配新增 `m/d/yy` → Java `M/d/yy`（仍 Locale.ENGLISH）和 `m/d/yy h:mm` → 日期 `M/d/yy`（时间仍走原 24h HH:mm 拼接）。因此内置 numFmtId14 `m/d/yy` 不再统一 ISO，而为 `1/1/24`；内置 numFmtId22 为 `1/1/24 15:04`。
- 单测新增 `formatsBuiltinSlashDateAndDateTime`（2断言：1/1/24、1/1/24 15:04），总测试函数 **133→134**。
- 真机：openpyxl Dates 表 A1=2024-01-01 number_format='m/d/yy'（被保存为 custom numFmtId165 formatCode=m/d/yy），B1=2024-01-01 15:04 number_format='m/d/yy h:mm'（numFmtId22）。安装 build 后右栏 dump：
  `—— 工作表 Dates ——\n1/1/24 | 1/1/24 15:04`
  截图 `docs/reference/android-screens/xlsx-slash-dates-1080.png`；删 Host probe（exists_after=False）重启OK；134单测/assembleDebug/lintDebug通过；`node tools\\ui-smoke.mjs`→16 PASS行/exit0（首次 left-sidebar tap race失败，重跑全16；与本次格式解析无关）。
- 限制：仅精确这两个 slash pattern（以及客户自定义同串），其它区域化短日期如 `m/d/yyyy`、`d/m/yy`、`yy-m-d` 仍走原 ISO/时间近似；月名仅内置15–17精确串；AM/PM组合仅原已支持；未引入完整数字/日期格式解析器。
## v0.547.0 第 436 轮：简单纯日期自定义格式的通用翻译（yyyy/mm/dd、dd.mm.yy 等）

- 之前只精确支持内置15–17英缩月名、14/22 slash日期，其它纯日期格式（无时间的自定义 `d/m/yyyy`、`yyyy/m/d`、`dd.mm.yy`、`dd-mmm-yyyy`）会退化成 ISO `yyyy-MM-dd`。本轮新增内部 `xlsxSimpleDatePattern(code)`：
  - 仅接受字符集 y/Y/m/M/d/D 加分隔符 `/ . -` 和空格（纯日期且 hasTime=false 时才用此通用路径）；其它带时间/引号/转义/方括号的格式仍走原精确或近似路径；
  - 将 y→y、m→M、d→d 保留重复次数，用 `DateTimeFormatter.ofPattern(..., Locale.ENGLISH)` 输出月名/数字；月名内置串和 m/d/yy 现在也由同一简单路径覆盖（结果不变）；`m/d/yy h:mm` 仍保留精确日期 `M/d/yy` + 原 HH:mm。
- 单测新增 `formatsSimpleDateOnlyPatternsThroughTranslatedJavaPattern`（4 断言：1/1/2024、2024/1/1、01.01.24、01-Jan-2024），**总测试函数135→136**；原有 6 个日期/时间/AMPM/1904/时长/月名/slash测试仍过。
- 真机：openpyxl DatePatterns 表一行2024-01-01分别设置 custom `d/m/yyyy`(165)、`yyyy/m/d`(166)、`dd.mm.yy`(167)、`dd-mmm-yyyy`(168) → 安装 build → 右栏 dump：
  `—— 工作表 DatePatterns ——\n1/1/2024 | 2024/1/1 | 01.01.24 | 01-Jan-2024`
  截图 `docs/reference/android-screens/xlsx-date-only-patterns-1080.png`；删 Host probe（exists_after=False）重启OK；136单测/assembleDebug/lintDebug通过；`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅纯日期、受限字符集；不处理带引号/转义/区域性标记（如 `[$-F800]`）的格式、带星号填充、`e`/`g`/`b1`、周次/季度等；带时间但仍非支持的复杂日期部分仍走近似（date ISO + time）；仍无完整 Excel number-format 引擎。
## v0.548.0 第 437 轮：简单纯日期+时间的通用日期部分（d/m/yyyy h:mm 等）

- 之前通用翻译仅 `hasTime=false` 的纯日期；有时间的自定义日期如 `d/m/yyyy h:mm` 仍只输出 ISO 日期+时间。本轮 `xlsxFormatSerialDateTime`：
  - 找最早的时间标志（`[hHsS]` 或 `AM/PM`，忽略大小写）作为时间部分起点；取其前的文本 trim 后交给 `xlsxSimpleDatePattern`，得到日期部分 Java pattern（如 d/M/yyyy、dd.MM.yy、d/M/yyyy）；
  - hasTime 的日期部分不再只支持精确 `m/d/yy h:mm`；时间仍按既有规则（`h/hh`、`mm`、`ss`、AM/PM 12小时）拼接；hasTime=false 完全同 v0.547；
  - 带引号/转义/区域标记的日期部分 `xlsxSimpleDatePattern` 返回 null，仍回退 ISO 日期；纯时间格式无日期部分则 date null，只输出 time。
- 单测新增 `formatsSimpleDateWithTimePatterns`：
  - `d/m/yyyy h:mm` → `1/1/2024 15:04`
  - `dd.mm.yy hh:mm:ss` → `01.01.24 15:04:05`
  - `d/m/yyyy h:mm AM/PM` → `1/1/2024 3:04 PM`
  **总测试函数136→137**。
- 真机：openpyxl DateTimes 一行 datetime(2024,1,1,15,4,5) 三格 custom formats：numFmt165 `d/m/yyyy h:mm`、166 `dd.mm.yy hh:mm:ss`、167 `d/m/yyyy h:mm AM/PM` →安装 build→右栏 dump：
  `—— 工作表 DateTimes ——\n1/1/2024 15:04 | 01.01.24 15:04:05 | 1/1/2024 3:04 PM`
  截图 `docs/reference/android-screens/xlsx-date-time-patterns-1080.png`；删 Host probe（exists_after=False）重启OK；137单测/assembleDebug/lintDebug通过；`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：日期部分仍仅 ymd 与 `/ . - space` 的简单字符集；带时间但日期含引号/区域标记/星期等仍近似；时间精度到秒，亚秒舍入沿用既有 roundToLong millis 行为；仍无完整格式引擎。
## v0.555.0 第 444 轮：带颜色/区域标记的日期、完整月名与周几（ddd/dddd）

- `xlsxSimpleDatePattern` 增强：
  - 输入先剥离方括号段落（`[Red]`、`[$-409]` 等颜色/区域标记）再 trim；允许字符集新增逗号 `,`（用于 `mmmm d, yyyy` 等月日逗号格式）；elapsed `[h]/[m]/[s]` 仍在更早分支处理。
  - d 连续 3 个映射 Java `EEE`（英文缩写周几如 Mon），4 个或更多映射 `EEEE`（完整周几如 Monday）；1/2 个仍 `d/dd` 日期数字；这修复了之前直接把 `ddd` 交 Java DateTimeFormatter 抛 `Too many pattern letters: d` 的问题。
  - m 连续映射到 `M…`：`mmmm`=完整英文月名，`mmm`=缩写；y 保留位数。颜色/区域方括号不参与日期 letter 检测已有 `xlsxDateFormatLetters` 行为。
- 单测新增 `formatsColorAndLocaleBracketedDatePatterns`：`[Red]d/m/yyyy`→1/1/2024；`[Red]d/m/yyyy h:mm`→1/1/2024 15:04；`[$-409]mmmm d, yyyy`→January 1, 2024；`[$-409]ddd, mmm d, yyyy`→Mon, Jan 1, 2024。**总测试函数137→138**（首轮 ddd 抛异常已修后通过）。
- 真机：openpyxl LocalizedDates 一行四格 custom165..168 设置上述四格式（含 `[Red]` / `[$-409]`）→安装 build→右栏 dump：
  `—— 工作表 LocalizedDates ——\n1/1/2024 | 1/1/2024 15:04 | January 1, 2024 | Mon, Jan 1, 2024`
  截图 `docs/reference/android-screens/xlsx-localized-date-patterns-1080.png`；删 Host probe（exists_after=False）重启OK；138单测/assembleDebug/lintDebug通过；`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只支持颜色/区域类方括号（全部剥离，不渲染颜色/不按区域改月份语言，仍英文）；仍不支持引号字面量、转义、斜杠区域代码里含字母的其他字段（如 `e/g/b1`）；`dddd`=完整英文 weekday、更多 d 当作完整 weekday；带时间且日期含逗号通用路径可用，但仍只到秒近似。

## v0.556.0 第 445 轮：日期格式中的双引号字面量（中文年月日、前缀、英文固定词）

- `xlsxSimpleDatePattern` 之前只接受 ymd+分隔符，遇到 `"` 返回 null 回退 ISO。本轮改为小型解析器：
  - 双引号包裹的片段作为字面量，转换为 Java DateTimeFormatter 的单引号字面量（内部单引号双写转义），可含中文、英文、冒号、空格等任意文本；
  - 未闭合引号或未识别字符返回 null（回退 ISO），没有任何日期 token 也返回 null；
  - 非引号的 y→y、m→M；d run→d/dd/EEE/EEEE 同 v0.555；允许 `/ . - , space`；颜色/区域 `[...]` 仍先剥离，elapsed 仍先处理。
  - 时间标记查找仍在整串 code 上（因此字面量内若含 h/s 字母可能误判为时间——限制，常见中文/前缀无此问题）。
- 单测新增 `formatsQuotedDateLiteralsIncludingCjkAndLetters` 4断言：
  - `yyyy"年"m"月"d"日"` → `2024年1月1日`
  - `"日期："yyyy-mm-dd` → `日期：2024-01-01`
  - `"Day "dd` → `Day 01`
  - `yyyy"年"m"月"d"日" h:mm` → `2024年1月1日 15:04`
  **总测试函数138→139**。
- 真机：openpyxl QuotedDates 一行四格 custom formats 设置为上述串（含中文，ZIP内 `&quot;` 转义）→安装 build→右栏 dump：
  `—— 工作表 QuotedDates ——\n2024年1月1日 | 日期：2024-01-01 | Day 01 | 2024年1月1日 15:04`
  截图 `docs/reference/android-screens/xlsx-quoted-date-patterns-1080.png`；删 Host probe（exists_after=False）重启OK；139单测/assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：字面量内的 `h/s` 字母可能被时间标记检测误识；仍不支持单引号 Excel 字面量、反斜杠转义、下划线/星号填充、区域日期字母（e/g/b1）；不支持颜色渲染；时间仍到秒近似。

## v0.557.0 第 446 轮：反斜杠转义、_/星号填充忽略与引号内 h/s 不再误判时间

- `xlsxSimpleDatePattern`：
  - 新增 `\x` 转义：把后一字符作为字面量（如 `yyyy\-mm\-dd` → `2024-01-01`）；
  - `_x`（宽度占位）和 `*x`（填充占位）跳过两个字符不输出；末尾缺下一字符则返回 null；
  - 新增 `StringBuilder.appendXlsxDateLiteral`，统一将字面量转 Java 单引号并双写内部 `'`；双引号 literal 复用。
- 新增 `xlsxTimeMarkerIndex`：扫描时跳过双引号内文字、反斜杠转义和方括号段，只有引号外的 h/H/s/S 或 AM/PM 才作为时间部分起点。之前用整串正则导致 `"Date's "yyyy-mm-dd h:mm` 把字面量里的 `s` 当秒标志。`xlsxFormatSerialDateTime` 改为仅 hasTime 时调用它。
- 单测新增 `formatsEscapedDateLiteralsAndIgnoresQuotedTimeLetters`（3断言）：
  - `yyyy\-mm\-dd` → `2024-01-01`
  - `yyyy-mm-dd_(` → `2024-01-01`
  - `"Date's "yyyy-mm-dd h:mm` → `Date's 2024-01-01 15:04`
  **总测试函数139→140**。
- 真机：openpyxl EscapedDates 一行三格 custom165 `yyyy\-mm\-dd`、166 `yyyy-mm-dd_(`、167 `"Date's "yyyy-mm-dd h:mm`（XML `&quot;Date's ...`）→安装 build→右栏 dump：
  `—— 工作表 EscapedDates ——\n2024-01-01 | 2024-01-01 | Date's 2024-01-01 15:04`
  截图 `docs/reference/android-screens/xlsx-escaped-date-literals-1080.png`；删 Host probe（exists_after=False）重启OK；140单测/assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：时间部分的字面量/填充仍不支持（只优化了定位时间起点）；`AM/PM` 之外的时段文字、亚秒、区域日期字母仍未做；\\x 仅按字面量，不扩展格式 token；把 `*`/`_` 简单忽略而非实现列宽填充语义。

## v0.561.0 第 450 轮：时间格式里的字面量、中文时分秒、12/24 小时 token

- 上轮限制「时间部分的字面量仍不支持」本轮补上：新增 `xlsxSimpleTimePattern(code)`，仅当时间片段含双引号 literal 或反斜杠转义时使用（普通时间路径完全不变，避免回归）。
  - 小时：`h/H` 连续 1个输出 `h`（有 AM/PM 时12小时）或 `H`（24小时）；连续≥2 输出两位；AM/PM 转 Java `a`；
  - 分钟：m/M 连续1或≥2输出一/两位 `m`；秒：s/S 同理；
  - 双引号/反斜杠字面量改写为 Java 单引号 literal（内部 `'` 双写）；`_x`/`*x` 跳过；允许 `:` `.` `,` `/` `-` 空格分隔；
  - 未识别 token/未闭合引号返回 null，回退既有简单时间模式。
- 同时修正日期/时间切分：若 `hasDate == false`（纯时间但带前缀字面量，如 `"时间 "hh:mm`），时间片段取完整 code 而不是 timeMarker 之后，否则前缀字面量会丢。
- 单测新增 `formatsTimePatternLiteralsAndHourTokens` 4断言：
  - `"时间 "hh:mm` → `时间 15:04`
  - `hh"时"mm"分"ss"秒"` → `15时04分05秒`
  - `h:mm" hours"` → `15:04 hours`
  - `h" o'clock "mm AM/PM` → `3 o'clock 04 PM`
  **总测试函数140→141**。
- 真机：openpyxl TimeLiterals 一行四格 custom165..168 上述格式，值15:04:05 →安装 build→右栏 dump：
  `—— 工作表 TimeLiterals ——\n时间 15:04 | 15时04分05秒 | 15:04 hours | 3 o'clock 04 PM`
  截图 `docs/reference/android-screens/xlsx-time-pattern-literals-1080.png`；删 Host probe（exists_after=False）重启OK；141单测/assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仍不支持亚秒（`.000`）、`AM/PM` 之外的时段、区域代码 e/g/b1；时间字面量只在有双引号/反斜杠时走新解析；纯时间带字面量现在支持，带日期+时间时日期前的字面量仍由日期 helper 处理，时间前的日期字面量不受影响；`h` run≥3 当两位，不区分 Excel 支持的更长 run。
