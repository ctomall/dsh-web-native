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
## v0.468.0 第 357 轮：负数/零分区、括号会计与本地货币标记

- 之前 `xlsxFormatStyledNumber` 只取第一个格式分区，负数一律加 `-`；会计括号/红色负数分区、零值文字（`"-"`/`"Zero"`）不生效。
- 本轮新增 `xlsxSplitFormatSections`（尊重引号/方括号，按分号拆分，支持正;负;零;文本四分区）：
  - value<0 且存在第2分区→用第二分区，按绝对值格式化，不再自动加 `-`；分区内显式 `-` 或 `(...)`（如 `[Red]($#,##0.00)`）分别产生 `-body` / `(body)`。
  - value==0 且存在第3分区→用第三分区；纯字面量零格式（`"-"`、`"Zero"`）经去引号/转义/颜色后返回字面量；含数字占位则正常格式化。
  - value>0 或无对应分区→原第一分区/自动负号逻辑。
  - 货币符号定位改在清理后的 pattern 内查索引（修复 `($#,##0.00)` 被误判为后缀 `$`）；`[$$-409]` 等方括号本地货币标记由 section 提取 `$`、pattern 内没有则按前缀处理。
- 新增1条 `SpreadsheetRefTest.appliesExplicitNegativeAndZeroSections`：会计 `$#,##0.00;[Red]($#,##0.00);"-"` 正/负/零，`0.00%;-0.00%`，零分区 `"Zero"`。首轮会计负值实际为 `($1,234.50)`预期，但初始实现得到 `(1,234.50 $)`，修正符号索引后通过。**总单测112→113**。
- 真机：openpyxl `xlsxnegprobe.xlsx`：A1=1234.5 会计→`$1,234.50`；B1=-1234.5→`($1,234.50)`；C1=0→`-`；D1=-0.25 `0.00%;-0.00%`→`-25.00%`；E1=0 `0.00;0.00;"Zero"`→`Zero`；F1=12.3 `[$$-409]#,##0.00`→`$12.30`。右栏打开 dump：
  `$1,234.50 | ($1,234.50) | - | -25.00% | Zero | $12.30`
  截图 `docs/reference/android-screens/xlsx-negative-sections-1080.png`；删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；113单测、assembleDebug、lintDebug通过。
- 限制：仍是简化文本预览，不是完整 Excel 数字格式引擎；分区条件 `[<100]`、颜色、文本第4分区、科学/分数、缩放/日期1904、区域小数点/分组未完整实现。
## v0.475.0 第 364 轮：第4文本分区与单分区 @ 文本格式

- 之前自定义数字格式只处理正/负/零数值分区；第4个文本分区（如 `0.00;[Red]-0.00;"-";"N/A"`）和单分区文本格式（如 `"Text: "@`）对字符串单元格不生效。
- 新增 `xlsxFormatTextSection(text, formatCode)`：
  - 分区数≥4 时取第4分区；仅1个分区且含 `@` 时也用该分区；其他返回 null（普通 General/数字格式字符串保持原样）。
  - 解析去掉方括号颜色/条件与 `_`/`*` 占位，反斜线保留转义字面量，双引号内文字原样保留到输出；未加引号的 `@` 替换为当前文本，其他字符原样。
  - XLSX 解析对 `t=s/inlineStr/str` 的显示文本应用该样式；数值单元格仍走日期/数字格式化，不受影响。
- 新增 `SpreadsheetRefTest.formatsFourthTextSectionWithAtPlaceholderAndQuotedLiterals` 1条（N/A字面量、`"Text: "@`、单分区、General、空第四分区）；**总单测119→120**。首轮测试把General预期写成hello（实际helper返回null表示不覆盖），修正后通过。
- 真机：openpyxl `xlsxtextfmtprobe.xlsx`（A1 hello 四分区以`"N/A"`结尾；B1 hello 单分区 `"Text: "@`；C1 hello 普通；D1 hello 格式`@`）。首次B1输出仍hello：发现helper只支持四分区而B1是单分区；补单分区含`@`处理后重装→dump：
  `—— 工作表 Sheet ——\nN/A | Text: hello | hello | hello`
  截图 `docs/reference/android-screens/xlsx-text-section-formats-1080.png`；删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；120单测、assembleDebug、lintDebug通过。
- 限制：只支持直接字面量与 `@` 占位，不完整支持 Excel文本格式的缩放/颜色/条件；四分区为空或未含`@`不改写文本。
## v0.477.0 第 366 轮：科学计数格式与内置格式 11/48

- 之前科学计数格式（含 E）在 `xlsxFormatNumberSection` 被直接拒绝，内置 numFmtId 11/48 也不在映射，显示 raw 数值。
- 本轮：
  - `XLSX_BUILTIN_NUMBER_FORMATS` 新增 `11 -> 0.00E+00`、`48 -> ##0.0E+0`。
  - 允许含 E/e 的格式进入数字格式化分支；采用该模式交给 `DecimalFormat`，把 `E+` 规范为 `E` 以符合 Java DecimalFormat 指数语法（否则 Malformed exponential pattern），格式化后再把正指数前的 `E` 补回 `E+`（负指数保持 `E-`）；仍用 `BigDecimal(raw)` 与 `RoundingMode.HALF_UP`。
  - 百分比/货币包装和 negative/zero section 仍复用：指数文本可作为 number 主体，负号前置于自身；不支持分数 `?`/文本 `@` 仍返回 null。
- 新增/扩展单测：`formatsPercentGroupedCurrencyAndPlainDecimals` 中 `1234.5`/`-1234.5` 的 `0.00E+00` 期望 `1.23E+03`/`-1.23E+03`；新增 `mapsBuiltinScientificNumberFormatIds` 验证 id11→`0.00E+00`、id48→`##0.0E+0`。**总单测120→121**。
- 真机：openpyxl `xlsxscientificprobe.xlsx` 的 `1234.5` / `-1234.5` / `0.001234` 指定科学计数被 openpyxl 归一成内置 numFmtId=11。首次设备仍显示 raw（map缺11）；补映射并重装→dump：
  `1234.5 → 1.23E+03 | -1234.5 → -1.23E+03 | 0.001234 → 1.23E-03`
  截图 `docs/reference/android-screens/xlsx-scientific-notation-1080.png`；删 Host probe（exists_after=False）重启OK；121单测、assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：指数位数/符号由 DecimalFormat 对合法模式近似；不实现分数 `?/?`、区域小数分隔符、1904 日期系统；畸形科学格式的 IllegalArgumentException 被捕获并回退 raw。
## v0.483.0 第 372 轮：分数格式（# ?/?、# ??/??、?/?）

- 之前 `?` 占位符格式全部直接返回 raw。本轮在 `xlsxFormatNumberSection` 识别含 `/` 且含 `?` 的分数模式，新增 `xlsxApproxFraction(value, pattern)`：
  - 取分母 `?` 位数（1..3，最大分母 9/99/999），在分母范围内用 `round(frac*denominator)` 搜索最小误差的分子/分母近似；整数部分为 floor，分子达到分母时进位；
  - 含整数占位（`#`/`0` 在第一个 `?` 前）且 whole>0 → 带分数 `"1 1/2"`；whole=0 → `"1/2"`；
  - 无整数占位（`?/?`）→ 假分数 `whole*den+numerator / den`（如 1.5 → `3/2`）；
  - 自动负号仍由外层分区逻辑处理（`-1 1/2`）；日期/科学计数/百分比/文本等分支未改。
  - 内置 `numFmtId 12 → # ?/?`、`13 → # ??/??` 加入映射（openpyxl 保存时自动归一为内置12/13）。
- 单测：新增 `formatsMixedAndImproperFractionNumberStyles`（0.5、1.5、2.25、0.333、假分数、负数）1条，扩展 builtin 映射断言（12/13），**总单测122→123**。
- 真机：openpyxl `xlsxfracprobe.xlsx`（0.5/# ?/?、1.5/# ?/?、2.25/# ??/??、0.333/# ??/??；保存为内置12/13）→右栏打开 dump：
  `1/2 | 1 1/2 | 2 1/4 | 1/3`
  截图 `docs/reference/android-screens/xlsx-fraction-formats-1080.png`；删 Host probe（exists_after=False）重启OK；123单测、assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：近似分数按最小误差循环1..最大分母（最多999次），不处理混合文本/带货币前缀的分数模式、区域小数、固定缩放；大分母性能未测。

## v0.660.0 第 549 轮：补齐内置 numFmtId 37–40 会计数字格式

- `XLSX_BUILTIN_NUMBER_FORMATS` 之前缺 Excel 内置会计格式 ID 37–40（有自定义会计分区解析，但 numFmtId 只映射到 13）。本轮新增：
  - 37 → `#,##0_);(#,##0)`
  - 38 → `#,##0_);[Red](#,##0)`
  - 39 → `#,##0.00_);(#,##0.00)`
  - 40 → `#,##0.00_);[Red](#,##0.00)`
- 既有 `xlsxCleanNumberPattern` 已跳过 `_x`/`*x` 与 `[Red]`；`xlsxFormatStyledNumber` 已有两分区负数括号与 Red 忽略逻辑，所以只需映射。
- 新测试 `mapsBuiltinAccountingNumberFormatIds`（总 **168→169**）：
  - 断言 xlsxStyleFormatCode 对 37/38/39/40 返回上述格式码；
  - 37: `1234`→`1,234`，`-1234`→`(1,234)`；
  - 39: `1234.5`→`1,234.50`，`-1234.5`→`(1,234.50)`。
- 169单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke **22 PASS行/exit0**；ROLE-AUDIT185/177/8 PASSED（无新交互控件）。无新真机 XLSX 截图（本次为纯映射+JVM回归）；41–44 会计格式/区域化货币等仍未映射。

## v0.661.0 第 550 轮：内置 numFmtId 41–44 会计格式的文本等价映射

- 41–44 在 Excel 内置中带对齐填充 `_(* ...`、转义括号 `\(` 与第四文本分区；`xlsxCleanNumberPattern` 会跳过转义括号导致负一区丢括号。本轮以等价的三数值分区+文本分区映射，供纯文本预览：
  - 41 → `#,##0_);(#,##0);"-";@`
  - 42 → `$#,##0_);($#,##0);"-";@`
  - 43 → `#,##0.00_);(#,##0.00);"-";@`
  - 44 → `$#,##0.00_);($#,##0.00);"-";@`
- 正向/负向/零分别用两分区括号与第三分区零字面量；不模拟 Excel 的列宽填充空格/星号重复，只输出文本内容。
- `mapsBuiltinAccountingNumberFormatIds` 增断言（总测试仍169）：断言41/42/43/44的style code；41正 `1,234`、负 `(1,234)`、零 `-`；42 `$1,234`、`($1,234)`、零 `-`；43 `1,234.50`；44负 `($1,234.50)`。
- 169单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM格式映射，无新真机XLSX截图；对齐填充未模拟。

## v0.662.0 第 551 轮：自定义数字格式中的 `\\(` / `\\)` 转义括号保留为字面量

- 问题：`xlsxCleanNumberPattern` 把 `\`、`_`、`*` 一律当作“跳过自己+下一字符”，导致自定义格式 `#,##0.00_);\\(#,##0.00\\)` 的负分区括号被丢掉，负数渲染成无符号/无括号。
- 修复：仅 `_`/`*` 继续跳过下一字符；反斜杠转义改为把下一字符作为字面量 `append` 到 cleaned pattern，再前进2。修复影响数字格式的 `xlsxCleanNumberPattern`（不是日期字母清洗函数）。
- 新测试 `formatsEscapedLiteralParenthesesInCustomNumberPattern`（总 **169→170**）：
  - `#,##0.00_);\\(#,##0.00\\)`：`-1234.5`→`(1,234.50)`，`1234.5`→`1,234.50`；
  - 带 `[Red]` 的 `#,##0.00_);[Red]\\(#,##0.00\\)`：`-1234.5`→`(1,234.50)`。
- 170单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM，无新真机XLSX截图；其他转义符号的边界仍未逐项验证。

## v0.663.0 第 552 轮：内置货币 numFmtId 5–8 补回负数括号分区

- 旧映射把5–8简化为 `$#,##0`/`$#,##0.00`，负数会得到 `-$1,234`，不符合 Excel 内置负分区括号。本轮改为真实风格的两分区码：
  - 5 → `$#,##0_);($#,##0)`；6 → `$#,##0_);[Red]($#,##0)`
  - 7 → `$#,##0.00_);($#,##0.00)`；8 → `$#,##0.00_);[Red]($#,##0.00)`
- 依赖v0.662恢复的反斜杠/括号处理；`[Red]` 继续被忽略为文本颜色，负数负分区括号生效。
- 新测试 `mapsBuiltinCurrencyNumberFormatsWithParenthesizedNegatives`（总 **170→171**）：断言ID5–8的style code与正负渲染（5/6: `$1,234` / `($1,234)`；7/8: `$1,234.50` / `($1,234.50)`）。
- 171单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM格式映射，无新真机XLSX截图；其它 locale currency 仍未覆盖。

## v0.665.0 第 554 轮：数字格式中的引号字面量前后缀（如 `0.00" kg"` / `"USD "0.00`）

- 问题：`xlsxCleanNumberPattern` 会跳过双引号内容（仅 `xlsxCurrencySymbol` 从原始section取常见货币符号），因此非货币的字面量前后缀被丢失。如 `0.00" kg"` 只输出 `1234.50`。
- 新增 `xlsxQuotedNumberLiterals(section)`：顺序扫描原始section，识别引号内文本（带 `[...]`/`_x`/`*x`/`\\x` 跳过），数字占位 `0/#/?` 之前出现的字面量作 prefix，之后作 suffix。为防止货币符号重复，字面量内常见货币字符 `$€£¥￥₹₽₩` 会过滤掉，保留其余文本（如 `"USD "`）。没有数字占位的纯字面量section仍走原 fallback。
- `xlsxFormatNumberSection` 在构造 `body`（含已有symbol/%逻辑）后附加 `literalPrefix + body + literalSuffix`；wrap括号/explicitMinus在外层（负数括号包含单位文字）。
- 新测试 `formatsQuotedLiteralPrefixAndSuffixInNumberPatterns`（总 **171→172**）：
  - `0.00" kg"`：`1234.5`→`1234.50 kg`
  - `"USD "0.00`：`1234.5`→`USD 1234.50`
  - `"$"#,##0.00`：`1234.5`→`$1,234.50`（不重复$）
  - `0.00" kg";[Red]-0.00" kg"`：正→`1234.50 kg`；负→`-1234.50 kg`
- 172单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM，无新真机XLSX截图；多段引号/引号内含转义双引号等边界未验证。

## v0.666.0 第 555 轮：反斜杠转义改走前后缀字面量，避免转义百分号/零误当数字控制符

- v0.662 在 `xlsxCleanNumberPattern` 里直接保留全部反斜杠后的字符，会让 `\%` 被后续误当百分号缩放、`\0` 被误当数字占位。本轮调整为：
  - `xlsxCleanNumberPattern` 恢复为对 `\`/`_`/`*` 都跳过“自己+下一字符”（数值控制语义只看未转义字符）；
  - `xlsxQuotedNumberLiterals` 同时处理反斜杠转义：把下一字符（过滤货币符号防重复）在首个占位符前放 prefix、之后放 suffix，再拼到数值主体周围。
- 结果：`#,##0.00_);\(#,##0.00\)` 的转义括号仍渲染 `(1,234.50)`（经 prefix/suffix），但 `0.0\%` 不再缩放成25%，`0.0\0` 的0不再增加小数位，`0.0\-` 的连字符作为后缀而非负号控制。
- 新测试 `escapedPercentAndZeroAreLiteralsNotNumericControls`（总 **172→173**）：
  - `0.25` + `0.0\%` → `0.3%`；
  - `1.234` + `0.0\0` → `1.20`；
  - `1234.5` + `0.0\-` → `1234.5-`；
  - `-1234.5` + `#,##0.00_);\(#,##0.00\)` → `(1,234.50)`。
- `formatsEscapedLiteralParenthesesInCustomNumberPattern`(v0.662) 的3断言继续通过；173单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM，无新真机XLSX截图；多字符/引号内反斜杠等极端转义仍未逐项验证。

## v0.668.0 第 557 轮：真机 XLSX 会计/货币/字面量格式探针验证

- 用 bundled Python 3.12/openpyxl 3.1.5 生成临时 `numfmt-probe.xlsx`（workspace根，仅测试后删除）：NumFmt 表列 label|value，numFmtId5/7/37/39/41/42/44（workbook styles.xml 确认内置ID），加 custom 164 escapedneg `#,##0.00_);\(#,##0.00\)`、165 unitkg `0.00" kg"`、166 prefixusd `"USD "0.00`、167 escapedpct `0.0\%`、168 escapedzero `0.0\0`。
- 在真机 app 文件列表滚动找到 `numfmt-probe.xlsx` 点开，uiautomator读出一行行（截图 `docs/reference/android-screens/xlsx-accounting-formats-real-1080.png`，1080×2400，178031B，sha256 cf6cdf90…）：
  - id5pos `$1,234` / id5neg `($1,234)`；id7pos `$1,234.50` / id7neg `($1,234.50)`；
  - id37pos `1,234` / neg `(1,234)`；id39pos `1,234.50` / neg `(1,234.50)`；
  - id41pos `1,234` / neg `(1,234)` / zero `-`；id42pos `$1,234` / neg `($1,234)`；
  - id44pos `$1,234.50` / neg `($1,234.50)`；
  - escapedneg `(1,234.50)`；unitkg `1234.50 kg`；prefixusd `USD 1234.50`；escapedpct `0.3%`；escapedzero `1.20`。
- 以上与JVM期望全部一致；验证v0.660–666修复已进入真机预览（不再仅JVM）。截图查看中文标题/工作表明细完整可见。
- 测后删除 workspace 根 `numfmt-probe.xlsx`（不提交）；`node tools\\ui-smoke.mjs` → 22 PASS行/exit0。无app代码变更；173单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.670.0 第 559 轮：更多常见货币符号；引号/转义货币符号按字面量位置保留，不再强行前缀

- 新增 `XLSX_CURRENCY_CHARS` 常量，并在原 `$€£¥￥₹₽₩` 基础上加入 `₫₱₴₦฿₺₸₵₿₪₡₲`（越南盾、比索、格里夫纳、奈拉、泰铢、里拉、坚戈、塞地、比特币、谢克尔、科朗、瓜拉尼等）。
- 原逻辑：quoted currency 被过滤器删掉，再由 `xlsxCurrencySymbol(section)` 自动放在数字前，导致 `0.00" ₴"` 变成前缀甚至多余空格。本轮重构：
  - `xlsxCurrencySymbol(section)` 扫描原始section，跳过双引号内、反斜杠转义和 `_x`/`*x` 的字符；只有未引用/未转义货币符号才参与自动货币前置/后置判断（判断仍用 cleaned `pattern.indexOf(symbol)` 的位置）。
  - `xlsxQuotedNumberLiterals` 不再过滤货币字符：引号内/反斜杠转义的货币符号按 prefix/suffix 的原始位置保留（例如 `0.00" ₴"` → suffix `" ₴"`；`"$"#,##0.00` → prefix `$`）。无引用的 `₫#,##0.00` / `#,##0.00 ฿` 仍走货币自动放置。
- 中间尝试直接改用原始 section.indexOf(symbol) 判断位置导致 `[Red]`/引号偏移误判、4个已有测试失败；改为上述“扫描时排除引用/转义符号”后全部通过（调试 println 已移除）。
- 新测试 `recognizesAdditionalCommonCurrencySymbolsWithoutDuplicatingQuotedOnes`（总 **173→174**）：
  - 未引用前缀 `₫#,##0.00` → `₫1,234.50`；未引用后缀 `#,##0.00 ฿` → `1,234.50 ฿`；`₱#,##0` → `₱1,234`；
  - 引号前缀 `"₫"#,##0.00` → `₫1,234.50`（只一次）；
  - 引号后缀 `0.00" ₴"` → `1234.50 ₴`（不变成前缀，不留多余空格）。
- 174单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM，无新真机XLSX截图；新增符号未逐一出图验证。

## v0.672.0 第 561 轮：真机验证新货币符号与引号/转义货币位置

- openpyxl 3.1.5生成临时 `numfmt-probe2.xlsx` 到 workspace根（测后删除），Currency2表实际单元格格式/value：dongPrefix `₫#,##0.00`、bahtSuffix `#,##0.00 ฿`、pesoPrefix `₱#,##0`、quotedDongPrefix `"₫"#,##0.00`、quotedHryvniaSuffix `0.00" ₴"`、escapedDollarPrefix `\$#,##0`、dollarParenNeg `$#,##0.00_);($#,##0.00)`。
- 真机文件列表滚动找到并打开，uiautomator预览结果：
  - `dongPrefix | ₫1,234.50`
  - `bahtSuffix | 1,234.50 ฿`
  - `pesoPrefix | ₱1,234`
  - `quotedDongPrefix | ₫1,234.50`
  - `quotedHryvniaSuffix | 1234.50 ₴`
  - `escapedDollarPrefix | $1,234`
  - `dollarParenNeg | ($1,234.50)`
- 截图 `docs/reference/android-screens/xlsx-currency-symbols-real-1080.png`（1080×2400，115099B，sha256 9a2bdb22…）；所有显示与v0.670 JVM期望一致。测后删除workspace根probe，`node tools\\ui-smoke.mjs`→22 PASS行/exit0。无app代码变更；174单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.674.0 第 563 轮：XLSX 引号字面量内的双引号转义（`""` → 字面 `"`）

- 问题：`xlsxQuotedNumberLiterals` 用 `section.indexOf('"', i+1)` 找第一个引号，Excel 在引号字面量内用 `""` 表示一个字面双引号，原逻辑会把 `""` 当关闭/重开、只保留前半，丢字面 `"`。
- 修复：改为循环读取 quoted text，遇到相邻 `""` 追加一个 `"` 并跳过2字符，单个 `"` 关闭该引号字面量；未闭合时读到末尾。位置（prefix/suffix）和原有 `_`/`*`/backslash/bracket 跳过逻辑不变。
- `formatsQuotedLiteralPrefixAndSuffixInNumberPatterns` 增断言（总测试仍174）：格式 `0.00" in """`（引号字面量 ` in "`）对 1234.5 → `1234.50 in "`。
- 174单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM，无新真机XLSX截图；引号内更多连续转义/无闭合等极端情形未逐项验证。

## v0.676.0 第 565 轮：补 escaped currency literal 的 JVM 断言

- `recognizesAdditionalCommonCurrencySymbolsWithoutDuplicatingQuotedOnes` 增2断言（总测试仍174）：
  - `\$#,##0`：`1234` → `$1,234`（反斜杠转义的$按字面前缀，不触发自动货币重复）；
  - `\₫#,##0.00`：`1234.5` → `₫1,234.50`。
- 这两个场景在v0.672真机探针里 $ 已验；本轮补JVM防回归，含 ₫转义。
- 仅测试/文档，无app代码；174单测/assemble/lint通过；ROLE-AUDIT185/177/8；ui-smoke22沿用app未变基线（上次clean APK）。

## v0.677.0 第 566 轮：清理 xlsxCleanNumberPattern 重复死分支；隔夜重启emulator/Host复测

- 清理：`xlsxCleanNumberPattern` 中因历史patch留下重复的 `if (ch == '_' || ch == '*')`（第一条件 `\`/`_`/`*` 已覆盖），只删不可达代码，无行为变化。
- 环境：昨夜启动的emulator-5556后台任务完成退出；重启 `emulator -avd pocket -port 5556 -no-snapshot-save -no-boot-anim` → 25s boot；重建 `adb reverse tcp:53999 tcp:53999`；参考Host端口53999返回401说明已启动；重新install debug APK→force-stop/start→15s→`node tools\\ui-smoke.mjs`。这次是新开终端，走 banner 分支 `PASS terminal: Microsoft Windows...`，其余 search-open/case-on/off/regex-on/options-restored/closed等全过，**22 PASS行/exit0**（不是terminal-cleared路径）。
- 174单测/assembleDebug/lintDebug通过；ROLE-AUDIT185/177/8。无新截图。
- 后续注意：新终端默认banner存在；老清屏终端fallback仍在但当前新开cmd已替换。

## v0.678.0 第 567 轮：XLSX locale 括号 `[$€-407]` / `[$USD-409]` 正确取货币符号而非占位 `$`

- 问题：`xlsxCurrencySymbol(section)` 以前扫描原始section里的首个货币字符；locale 括号 `[$€-407]` 的开头 `$` 是格式语法占位，不是货币符号，却被先命中返回 `$`，导致本该 `€1,234.50` 的错误显示为 `$1,234.50`。
- 修复：扫描遇到 `[` 时，若下一字符是 `$`，从其后（跳过空格）收集到 `-` 或 `]` 的货币符号文本并优先返回；例如 `[$€-407]`→€、`[$¥-411]`→¥、`[$USD-409]`→USD、`[$$-409]`→$。非 `$` 开头的 `[Red]` 仍跳过。xlsxCleanNumberPattern继续丢弃整个括号，货币符号由自动 placement 前缀（pattern不含时）输出；原 xlsxQuotedNumberLiterals照旧跳过括号。
- 新测试 `readsCurrencySymbolFromLocaleBracketInsteadOfPlaceholderDollar`（总 **174→175**）：
  - `[$€-407]#,##0.00` 1234.5 → `€1,234.50`
  - `[$¥-411]#,##0` 1234 → `¥1,234`
  - `[$USD-409]#,##0` 1234 → `USD1,234`
  - `[$$-409]#,##0` 1234 → `$1,234`
- 测试Kotlin字符串里的 `$USD` / `$$` 触发模板编译错，已用 `\$` 转义；175单测、assembleDebug、lintDebug通过；安装新build→重启→ui-smoke22 PASS行/exit0；ROLE-AUDIT185/177/8。仅JVM，无新真机XLSX截图。

## v0.680.0 第 569 轮：真机验证 locale 括号货币 `[$€-407]` 等解析

- 隔夜重启emulator-5556（20s boot）、重设adb reverse、参考Host53999（HTTP401）；安装当前debug APK。重启后当前选中旧会话加载HTTP404（参考Host持久化状态问题），`ui-smoke` 部分通过（terminal/search/open/close等），但基于历史内容的 trajectory/chat-process-summary/read_image 步骤失败；本轮不能把 `ui-smoke` 记为PASS。
- 文件列表功能正常：openpyxl3.1.5生成临时 `numfmt-probe3.xlsx`（workspace根，测后删除），表 LocaleCurrency 使用实际number_format `[$€-407]#,##0.00`、`[$¥-411]#,##0`、`[$USD-409]#,##0`、`[$$-409]#,##0`、`$#,##0.00_);($#,##0.00)`。
- 真机app文件列表滚动找到并点开，uiautomator预览结果：
  - `euro | €1,234.50`
  - `yen | ¥1,234`
  - `usd | USD1,234`
  - `placeholderDollar | $1,234`
  - `plainDollarNeg | ($1,234.50)`
- 截图 `docs/reference/android-screens/xlsx-locale-currency-real-1080.png`（1080×2400，90157B，sha256 150b02da…）。结果与v0.678 JVM期望一致。probe已删除。
- 无app代码变更；175单测/assembleDebug/lintDebug通过；ROLE-AUDIT185/177/8。ui-smoke本轮因参考Host旧会话404未全过，需下次环境恢复后复跑。
