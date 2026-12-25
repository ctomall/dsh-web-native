# Changelog

DSH Web Native 采用**一步一版本**：每完成一个可验收的步骤，`VERSION_CODE` + 1、`VERSION_NAME` 升一位并打 tag，GitHub Actions 自动构建签名 APK 与 `update.json`，已安装的旧版可在应用内一键升级。

## v0.680.0 — 2026-12-24

- 真机XLSX locale括号货币探针（docs-only+截图）：[$€-407]→€1,234.50、[$¥-411]→¥1,234、[$USD-409]→USD1,234、[$$-409]→$1,234、plainDollarNeg→($1,234.50)；截图xlsx-locale-currency-real-1080.png90157B sha150b02da…。probe删除；175单测/assemble/lint；ROLE-AUDIT185/177/8。隔夜Host旧会话404致ui-smoke部分失败，未记PASS，待复跑。

## v0.679.0 — 2026-12-24

- XLSX locale括号货币解析后clean复核（docs-only）：停1daemon→clean test assemble lint成功19s/54tasks/tests175；clean APK重启ui-smoke22 PASS/exit0。无app改动；ROLE-AUDIT185/177/8。

## v0.678.0 — 2026-12-24

- XLSX locale括号货币解析：[$€-407]/[$¥-411]/[$USD-409]/[$$-409]不再误取占位$，改为取括号内符号€/¥/USD/$。新readsCurrencySymbolFromLocaleBracketInsteadOfPlaceholderDollar总174→175；测试$模板转义修正后通过。175单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.677.0 — 2026-12-25

- 清理xlsxCleanNumberPattern重复死分支（无行为变化）；隔夜重启emulator/Host与adb reverse后重装debug，新终端走banner分支ui-smoke22 PASS/exit0；174单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.676.0 — 2026-12-24

- XLSX补escaped currency JVM断言（同测174）：\$#,##0→$1,234；\₫#,##0.00→₫1,234.50。仅测试/文档，无app代码；174单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.675.0 — 2026-12-24

- XLSX双引号字面量解析后clean复核（docs-only）：停1daemon→clean test assemble lint成功15s/54tasks/tests174；clean APK重启ui-smoke22 PASS/exit0。无app改动；ROLE-AUDIT185/177/8。

## v0.674.0 — 2026-12-24

- XLSX引号字面量支持Excel的双引号转义（""→字面"），改为循环读取；同测增0.00" in """对1234.5→1234.50 in "断言，总测试174。174单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.673.0 — 2026-12-24

- 交接回填（docs-only）：CHECKPOINT补v0.672.0/code673/sha fc4fca48…与workspace无probe残留复核。无app代码174单测/assemble/lint。

## v0.672.0 — 2026-12-24

- 真机XLSX货币探针（docs-only+截图）：₫前缀/฿后缀/₱前缀/quoted₫前缀/quoted₴后缀/escaped$前缀/dollarParenNeg全部正确，uiautomator读取符合v0.670预期；截图xlsx-currency-symbols-real-1080.png115099B sha9a2bdb22…。probe删除；ui-smoke22 PASS；无app代码174单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.671.0 — 2026-12-24

- XLSX更多货币/引号转义货币位置重构后clean复核（docs-only）：停1daemon→clean test assemble lint成功15s/54tasks/tests174；clean APK重启ui-smoke22 PASS/exit0。无app改动；ROLE-AUDIT185/177/8。

## v0.670.0 — 2026-12-24

- XLSX更多货币符号（₫₱₴₦฿₺₸₵₿₪₡₲等）；xlsxCurrencySymbol跳过quoted/escaped，quoted/escaped货币按原始位置prefix/suffix（0.00" ₴"→1234.50 ₴、₫#,##0.00→₫1,234.50）。中途用section.index回归4测试后修正；新recognizesAdditional…总173→174。174单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.669.0 — 2026-12-24

- 交接回填（docs-only）：CHECKPOINT补v0.668.0/code669/sha793e75d0…/size11985078/173测试；记录真机XLSX探针截图与临时probe已删除。无app代码173单测/assemble/lint。

## v0.668.0 — 2026-12-24

- 真机XLSX格式探针（docs-only+截图）：openpyxl内置ID5/7/37/39/41/42/44+custom164–168，app预览显示$ / ($)、千分位/两位、负括号、零“-”、kg/USD前后缀、转义\%→0.3%、\0→1.20、escapedneg→(1,234.50)；截图xlsx-accounting-formats-real-1080.png178031B shacf6cdf90…。probe删除；ui-smoke22 PASS；无app代码173单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.667.0 — 2026-12-24

- XLSX引号/转义字面量重构后clean复核（docs-only）：停1daemon→clean test assemble lint成功15s/54tasks/tests173；clean APK重启ui-smoke22 PASS/exit0。无app改动；ROLE-AUDIT185/177/8。

## v0.666.0 — 2026-12-24

- XLSX反斜杠转义改走xlsxQuotedNumberLiterals前后缀，cleaned pattern不再保留转义控制符：修复\%误缩放、\0误占位，转义括号仍有效。新escapedPercentAndZeroAreLiteralsNotNumericControls总172→173（0.3%、1.20、1234.5-、(1,234.50)）。173单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.665.0 — 2026-12-24

- XLSX数字格式支持引号字面量前后缀：新增xlsxQuotedNumberLiterals，过滤货币字符防重复，正负/括号拼装时保留kg/USD等。新formatsQuotedLiteralPrefixAndSuffixInNumberPatterns总171→172（1234.50 kg、USD 1234.50、$1,234.50、±kg）。172单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.664.0 — 2026-12-24

- XLSX会计/转义修复后clean复核（docs-only）：停1daemon→clean test assemble lint成功19s/54tasks/tests171；clean APK重启ui-smoke22 PASS/exit0。无app改动；ROLE-AUDIT185/177/8。

## v0.663.0 — 2026-12-24

- XLSX内置货币ID5–8恢复两分区（正$千分位，负括号；6/8 Red忽略）。新mapsBuiltinCurrencyNumberFormatsWithParenthesizedNegatives总170→171覆盖style code及$1,234/($1,234)、$1,234.50/($1,234.50)。171单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.662.0 — 2026-12-24

- XLSX自定义数字格式反斜杠转义保留字面量（仅_/*跳过；\\( \\)不再被清洗），修复负数括号。新formatsEscapedLiteralParenthesesInCustomNumberPattern总169→170断言普通/带[Red]负分区→(1,234.50)、正→1,234.50。170单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM。

## v0.661.0 — 2026-12-24

- XLSX内置会计ID41–44等价文本映射（41无货币/42$、43两位/44$两位；正负括号零“-”；不模拟填充空格）；mapsBuiltinAccountingNumberFormatIds同测增断言，总测试仍169。169单测/assemble/lint；ui-smoke22；ROLE-AUDIT185/177/8；仅JVM无新XLSX截图。

## v0.660.0 — 2026-12-24

- XLSX内置会计numFmtId37–40映射：37 #,##0_);(#,##0)、38含[Red]、39/40两位小数；新mapsBuiltinAccountingNumberFormatIds总168→169断言code与正负渲染1,234/(1,234)、1,234.50/(1,234.50)。169单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8；仅JVM映射无新真机XLSX截图。

## v0.659.0 — 2026-12-24

- 终端搜索UI后clean复核（docs-only）：--stop停1daemon，clean test assemble lint成功19s/54tasks/26exec/28cache/tests168；安装clean APK重启跑ui-smoke完整22 PASS/exit0（Aa/.*开关往返5项搜索相关）。无app代码；ROLE-AUDIT185/177/8。

## v0.658.0 — 2026-12-24

- ui-smoke新增boundsOfDesc并按desc点按Aa/.*，实际验证区分大小写开/关、正则开/关、恢复默认；完整22 PASS行/exit0（原18）。不依赖输入法；query匹配/无效表达式仍v0.656手动。168单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.657.0 — 2026-12-24

- ui-smoke扩展terminal-search-open：同时断言关闭终端搜索、区分大小写：关、正则表达式：关（Aa/.*默认标签可读）；18 PASS/exit0。未自动切换选项，regex/aa行为仍v0.656手动。168单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.656.0 — 2026-12-24

- 终端搜索新增Aa区分大小写/.*正则开关（Role.Button+contentDescription），结果用Result处理，非法正则显示表达式无效并禁导航/高亮。真机line42忽略大小写1/1→Aa无匹配→LINE42 1/1；正则LINE4[0-2] 1/3截图terminal-search-regex-1080.png124837B sha4fc27388…；[→表达式无效。恢复Gboard/ADBKeyboard卸载/APK删→ui-smoke18 PASS；168单测/assemble/lint；ROLE-AUDIT185/177/8。

## v0.655.0 — 2026-12-24

- 终端搜索远距自动滚动实测（docs-only+截图）：真实cmd输出LINE1…120，搜索LINE42→1/1，截图terminal-search-autoscroll-line42-1080.png 121651B sha0f3d0f00…显示LINE20–57且LINE42居中高亮。恢复Gboard/ADBKeyboard卸载/APK删→ui-smoke18 PASS；无app代码168单测/assemble/lint；ROLE-AUDIT183/175/8。极端折行精度仍未验。

## v0.654.0 — 2026-12-24

- 终端搜索导航：计数改当前/总数，上一处/下一处箭头Role.Button带contentDescription，模循环；当前匹配高亮α.68其余α.32；按行号估算自动滚动到匹配视口中线，搜索有query时不自动滚底。真机cdef 1/2→2/2→1/2→2/2，截图terminal-search-next-2of2-1080.png 78703B sha45c183f2…。168单测/assemble/lint；ROLE-AUDIT183/175/8；ui-smoke18 PASS。未单独验证远离视口滚动落点。

## v0.653.0 — 2026-12-24

- Timeline gap-tools/accept-screens notes同步v0.652/18 PASS/terminal-search截图；CHECKPOINT补记。docs-only无app代码168单测/assemble/lint。

## v0.652.0 — 2026-12-24

- Timeline gap-tools note滚到v0.651（v0.650终端搜索高亮+真机证据、v0.651 ui-smoke18）；CHECKPOINT补记。docs-only无app代码168单测/assemble/lint。

## v0.651.0 — 2026-12-24

- ui-smoke新增终端搜索开关回归：tap437,50→PASS terminal-search-open「关闭终端搜索」；再tap→PASS terminal-search-closed「搜索终端」。完整运行18 PASS行/exit0（原16）。只测toggle，不依赖输入法；输入/高亮/计数/清空仍v0.650手动。168单测/assemble/lint；ROLE-AUDIT181/173/8。

## v0.650.0 — 2026-12-24

- 终端搜索高亮视图：TerminalPanel标题放大镜开/关，BasicTextField+计数N处/无匹配+清空；Regex.escape忽略大小写全文匹配，AnnotatedString背景高亮，不改输出。真机IRM→1处(截图terminal-search-irm-1080.png 77033B sha61340af2…)，清空/小写replace/无匹配/关闭复位均验。168单测/assemble/lint；ROLE-AUDIT181/173/8；ui-smoke16 PASS；无新单测。新增TERMINAL-SEARCH.md。

## v0.649.0 — 2026-12-24

- Timeline notes滚到v0.648（HPR/HPA/VPR+IRM、168测试、9张真实PTY截图）；CHECKPOINT补记。docs-only无app代码168单测/assemble/lint。

## v0.648.0 — 2026-12-24

- IRM真机PTY验收（docs-only+截图）：4h插入X→aXbcdef|IRM；4l后替换Y→aYcdef|REPLACE。截图terminal-irm-real-1080.png 70150B sha7b1c178f…。恢复Gboard/ADBKeyboard卸载/APK删；ui-smoke16 PASS；无app代码168单测/assemble/lint。

## v0.647.0 — 2026-12-24

- 终端IRM插入模式：CSI 4h插入右移width、4l恢复覆盖、RIS重置false；写前按width插空格并columns截断，宽字及continuation保持。新insertModeShiftsRightAndReplaceModeRestoresOverwrite总167→168（aXbcdef/XYbcdef/Xa/Xa汉b/autoWrap/RIS）。168单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM无IRM真机截圖。更新VT矩阵/README。

## v0.646.0 — 2026-12-24

- Timeline验收notes滚到v0.645（HPR/HPA/VPR与新截图、8张真实PTY截图、terminal-cleared实测/clean回归）；CHECKPOINT补记。docs-only无app代码167单测/assemble/lint。

## v0.645.0 — 2026-12-24

- HPR/VPR/HPA后clean复核（docs-only）：首次clean因Gradle daemon持有lint-cache jar失败；gradlew --stop后clean test assemble lint成功18s/54tasks/tests167；安装clean APK重启ui-smoke16 PASS(terminal-cleared)。无app代码。

## v0.644.0 — 2026-12-24

- HPR/HPA/VPR真机PTY验收（docs-only+截图）：abc ESC[2a→abc__X|HPR；abcdef ESC[3`→abXdef|HPA；a\nb\nc ESC[2e→a\nb\nc\n\n_X|VPR。截图terminal-hpr-hpa-real-1080.png 68034B sha5c942d1e…、terminal-vpr-real-1080.png 64611B sha1f2f4262…。恢复Gboard/卸载ADBKeyboard/tmpAPK删，清屏终端ui-smoke16 PASS；无app代码167单测/assemble/lint。

## v0.643.0 — 2026-12-24

- 终端HPA：CSI反引号水平绝对定位同CSI G，默认col1，超宽夹columns-1。新hpaBacktickAliasSetsAbsoluteColumn总166→167（abXdef/Xbcdef/abc X）。167单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。更新TERMINAL-HPR-VPR/VT矩阵/README/CHANGELOG/STATUS。

## v0.642.0 — 2026-12-24

- 终端HPR/VPR：CSI a右移同CUF（默认1，columns-1/2000上限）、CSI e下移同CUD（默认1，保留列）；新hprAndVprAliasesMoveRelativeToCursor四断言，总165→166。166单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS（terminal-cleared）。更新VT矩阵/README；仅JVM无真机HPR/VPR截图。

## v0.641.0 — 2026-12-24

- Timeline缺口任务notes滚到v0.640（真实PTY验证范围、6截图、ui-smoke清屏fallback实测）；CHECKPOINT补记。docs-only无app代码165单测/assemble/lint。

## v0.640.0 — 2026-12-24

- 清屏终端fallback实测（docs-only）：ADBKeyboard聚焦cmd终端运行cls后banner=false但prompt/chrome=true；ui-smoke输出PASS terminal-cleared并全16 PASS/exit0；恢复Gboard/卸载ADBKeyboard/删APK后再跑仍16 PASS。无app代码165单测/assemble/lint。

## v0.639.0 — 2026-12-24

- ui-smoke兼容清屏终端：terminal断言不再只认Microsoft Windows banner；无banner时用「终端」「Ctrl+C」「关闭终端标签」「&gt;」四条件判定已附着。node --check exit0；对旧真实Clear-Host dump ex1.xml四条件均true且bannerfalse；正常banner路径ui-smoke PASS。仅测试工具/文档，无app代码165单测/assemble/lint。

## v0.638.0 — 2026-12-24

- 真实PTY TBC3/HTS再验收（docs-only+截图）：CSI3g全清后tab无动作X覆盖a→Xbc|TBC3（screenshot terminal-tbc3-clear-all-real-1080.png 64486B sha03e4fd6c…）；随后HTS col6加custom，CHT命中→012345X|HTS-after-TBC3（terminal-hts-after-tbc3-real-1080.png 67922B shafcf3024d…）。Gboard恢复/ADBKeyboard卸载/tmpAPK删/关清屏终端→ui-smoke16 PASS；无app代码165单测/assemble/lint。

## v0.637.0 — 2026-12-24

- 新增REAL-PTY-VERIFICATION.md：记录ADBKeyboard→PowerShell encoded→cmd PTY复现步骤、已验证REP/HTS+CHT/OSC/DCS/默认CHT/CBT/TBC/RIS及截图哈希、C1 Windows ?限制、测后IME/终端清理。CHECKPOINT补记；docs-only无app代码165单测/assemble/lint。

## v0.636.0 — 2026-12-24

- 真实PTY TBC/RIS再验收（docs-only+截图）：TBC在col8清默认8后CSI I从0跳16→12345678________X|TBC，截图terminal-tbc-cleared-default-real-1080.png 66606B sha db990c61…；ESC c RIS后a\tX→a_______X|RIS恢复默认8，截图terminal-ris-restores-tabs-real-1080.png 63736B sha79a4c9b8…。Gboard恢复/ADBKeyboard卸载/tmpAPK删，关闭清屏终端后ui-smoke16 PASS；无app改动165单测/assemble/lint。

## v0.635.0 — 2026-12-24

- 真实PTY再验证（docs-only+screenshot）：ADBKeyboard→PowerShell→cmd PTY输出并显示 OSC:XY、DCS:AB、01234567X9|CHT、01234567X9abcdefgh|CBT；截图terminal-osc-dcs-cht-cbt-real-1080.png 84120B sha c68ab49a…；实证OSC/DCS清除、默认CHT、CBT2。C1 [char]155/raw0x9B在Windows控制台变?仍仅JVM。Gboard恢复/ADBKeyboard卸载/tmp APK删；清屏终端关后ui-smoke16 PASS；165单测/assemble/lint。

## v0.634.0 — 2026-12-24

- 真实PTY验收突破（docs-only+screenshot）：临时ADBKeyboard输入encoded PowerShell到cmd终端，uiautomator/截图显示 aaaa|REP 与 012345X|HTS+CHT（截图terminal-rep-hts-real-1080.png）；REP/HTS/CHT真实验证限制解除。C1 char155在Windows控制台变?仍仅JVM。Gboard已恢复/ADBKeyboard已卸载/临时APK删除；关闭清屏旧终端后smoke16 PASS。165单测/assemble/lint。

## v0.633.0 — 2026-12-24

- HTS/TBC边界断言（同测165）：TBC1忽略保留custom6→012345X；HTS at col0忽略，a\tX回默认8→a__X。仅测试/文档，无app代码；165单测/assemble/lint，ROLE-AUDIT PASSED。

## v0.632.0 — 2026-12-24

- 交接同步（docs-only）：CHECKPOINT-500补v0.631.0/code632/sha f431d2cb…/size11985074/165单测基线；TERMINAL-VT-MATRIX更新至v0.631并注明CHT/CBT与custom stop交互断言；无app代码165单测/assemble/lint。

## v0.631.0 — 2026-12-24

- HTS/TBC补断言（同测165）：custom6后CSI2I第一跳6第二跳默认8→012345__X；custom6后CSI g只移除custom，回col0 tab回默认8→012345__X。仅测试/文档，无app改动；165单测/assemble/lint，ROLE-AUDIT PASSED；ui-smoke16沿用未变app基线。

## v0.630.0 — 2026-12-24

- HTS/TBC自定义tab stop后clean复核（docs-only）：clean testDebugUnitTest assembleDebug lintDebug成功5s/54tasks/165 tests；安装clean APK重启ui-smoke16 PASS；CHECKPOINT补记。无app代码。

## v0.629.0 — 2026-12-24

- 终端自定义tab stops：default8+custom sorted set+cleared defaults；next/previous helpers；ESC H HTS当前列添加或恢复默认，CSI g TBC清当前/全清，RIS清两集合并恢复default。\t/CHT/CBT改用helpers保留columns上限与CBT左边界0。新htsAndTbcCustomizeTabStopsAndRisRestoresDefaults总164→165六断言；readme/VT matrix更新。165单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM无PTY。

## v0.628.0 — 2026-12-24

- CHECKPOINT-500补记（docs-only）：滚到v0.627.0/code628/sha83900e67…/size11985078、164单测/ROLE-AUDIT179-171-8/ui-smoke16；注明历史数字时点、终端v0.625/626回归与VT矩阵已刷新；无app代码164单测/assemble/lint。

## v0.627.0 — 2026-12-24

- 同步TERMINAL-VT-MATRIX到v0.626/164测试：补充v0.617孤立ST、v0.618 NUL/DEL、v0.619 ISO controls、v0.620 RIS清lastPrinted、v0.625未知ESC消费、v0.626截断ESC/CSI吞尾。docs-only无app代码，164单测/assemble/lint。

## v0.626.0 — 2026-12-24

- 截断ESC/CSI尾字节清理：通用ESC fallback对末尾孤立ESC仅消费ESC；ESC[无合法final（前面CSI已continue）吞到末尾；中间字节到末尾也吞完。原unknownEscapeSequences测试增ab ESC#→ab与ab ESC[12→ab断言，总164不变。164单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。

## v0.625.0 — 2026-12-24

- 终端未知ESC消费：已知ESC/CSI分支后增加通用回退，跳过中间0x20–2F到final0x30–7E并消费，未知ESC H/Z/ESC#8不再泄漏final字节；仅忽略不实现功能。新unknownEscapeSequencesAreConsumedWithoutLeakingFinalByte总163→164（Z/H/#8/末尾ESC→abcd/abcd/abcd/ab）。164单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。

## v0.624.0 — 2026-12-24

- 终端支持矩阵文档docs/TERMINAL-VT-MATRIX.md：汇总截至v0.623的terminalPlainText基础/C1/CSI/ESC/OSC/DCS/REP/CHT-CBT已支持项、JVM证据、明确仍缺（真实PTY、SGR渲染、自定义tab stops、设备应答、复杂grapheme等）。README链接；docs-only无app代码，163单测/assemble/lint。

## v0.623.0 — 2026-12-24

- 终端改动后clean复核（docs-only）：gradlew clean testDebugUnitTest assembleDebug lintDebug成功（5s，54tasks26exec28cache，tests=163）；安装重建APK重启ui-smoke16 PASS；CHECKPOINT-500补记。无app改动。

## v0.622.0 — 2026-12-24

- 验收环境记（docs-only）：尝试真机PTY REP/C1验证时，终端输入EditText聚焦但adb input text echo%shi后文本仍空（Gboard唯一IME，mInputShown=true），未发送命令/未改终端状态；CHECKPOINT-500补实际bounds、限制与后续方案。无app代码，163单测/assemble/lint。

## v0.621.0 — 2026-12-24

- STATUS/CHECKPOINT补记（docs-only）：gap-terminal追加v0.617孤立ST、v0.618 NUL/DEL、v0.619未处理ISO控制码、v0.620 RIS清lastPrinted防REP泄漏（总测试163）；checkpoint补第510轮现状。无app代码，163单测/assemble/lint。

## v0.620.0 — 2026-12-24

- 修RIS后REP状态泄漏：ESC c全复位分支新增lastPrinted=null；复位后无前字符REP为空，复位后新字符可重复。新fullResetClearsTheRepetitionTarget总162→163（a ESCc ESC[2b→""；a ESCc X ESC[2b→XXX）。163单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。

## v0.619.0 — 2026-12-24

- 剩余控制码忽略：terminalPlainText正常打印分支zero-width后检查Character.isISOControl并跳过未处理C0/C1（SOH/STX/SO/SI/0x81等），既有换行/R/T/B/ESC/C1已映射路径不先受影响。新ignoresRemainingUnhandledIsoControlCharacters总161→162（三断言）。162单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。

## v0.618.0 — 2026-12-24

- 终端NUL/DEL填充清理：terminalPlainText在C1映射后、状态机前remove raw U+0000与U+007F；内部宽字continuation NUL仅在解析中产生不受影响。新ignoresNulAndDeletePaddingCharacters总160→161（aNULb/aDELb/混合→ab）。161单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。

## v0.617.0 — 2026-12-24

- 孤立ST清理：terminalPlainText在DCS/OSC清除后额外移除残留ESC\（C1 0x9C已映射），防单独ST漏文本。新standaloneStringTerminatorsAreIgnored总159→160（ASCII ST/C1 ST/混合→ab/ab/abc）。160单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM无PTY。

## v0.616.0 — 2026-12-24

- STATUS纠错（docs-only）：gap-files 的TIFF多页限制改为基础翻页/缓存/失效回退已做(复杂压缩多页仍缺)；gap-terminal追加v0.607 REP、v0.608 C1、v0.609 CHT/CBT、v0.613–615控制串与OSC加固；known limitation中过时的「只有3 preset无auto」改为Host catalog动态、auto已真机切换/读回，仍未实测auto review行为。无app代码，159单测/lint。

## v0.615.0 — 2026-12-24

- OSC清理加固：TERMINAL_OSC改非贪婪[\s\S]*?，BEL或ESC\首个终止，新增\z处理未终止OSC；C1 OSC仍先映射。新oscStopsAtFirstTerminatorAndDiscardsUnterminatedTail总158→159（两条连续OSC保留中间文本、含换行、未终止ASCII/C1）。159单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM。

## v0.614.0 — 2026-12-24

- 未终止控制串：TERMINAL_STRING_CONTROL regex终止分支增\z，DCS/SOS/PM/APC未终止时也非贪婪吞到输入末尾（正常BEL/ST仍早停）。新unterminatedControlStringsAreDiscardedThroughEndOfInput总157→158五断言（跨换行/C1 DCS）。158单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM无PTY。

## v0.613.0 — 2026-12-24

- 终端控制字符串：terminalPlainText新增TERMINAL_STRING_CONTROL非贪婪清除ESC P(DCS)/ESC X(SOS)/ESC ^(PM)/ESC _(APC)到BEL/ST；C1新增0x90→ESC P、0x98→ESC X、0x9E→ESC ^、0x9F→ESC _。新增stripsDcsApcPmAndSosControlStrings总156→157（DCS、APC/PM/SOS及C1 DCS+ST→ok）。157单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；未终止序列仍未处理/无真实PTY。

## v0.612.0 — 2026-12-24

- clean构建复核（docs-only）：gradlew clean testDebugUnitTest assembleDebug lintDebug成功（156测试，54tasks26exec28cache）；安装重建debug APK重启ui-smoke16 PASS；无app代码/新测试/新截图，CHECKPOINT-500追加记录。

## v0.611.0 — 2026-12-24

- 第500轮检查点CHECKPOINT-500.md：v0.610.0/611基线、156单测、ROLE-AUDIT179/171/8、ui-smoke16；汇总v0.582–0.610 AutoReview真JSON tests/isError gate、状态语义、TIFF多页翻页/缓存/共享/失效回退/恢复、终端REP/C1/CHT-CBT；8pending与发布/环境坑。docs-only无app代码。

## v0.610.0 — 2026-12-24

- TIFF关tab重置验收（docs-only）：两页12576B probe翻到第2/2；tab关闭clickable[385,83][511,192]中心448,137→回文件列表；重开250,618→第1/2 desc/meta/按钮，fileTiffPages删除key生效。156单测/lint不变；ROLE-AUDIT179/171/8；清理重启ui-smoke16 PASS。

## v0.609.0 — 2026-12-24

- 终端tab stop命令：terminalPlainText新增CSI I(CHT)向前n stops、CSI Z(CBT)向后n stops，固定8列；arg默认1限1..1000，CHT按columns上限补空格并触发后续autoWrap，CBT不越0。新增forwardAndBackwardTabCommandsUseEightColumnStops总155→156（6断言）。156单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；无真实PTY截图。

## v0.608.0 — 2026-12-24

- 终端C1控制兼容：terminalPlainText预处理raw，U+009B CSI→ESC[、U+009D OSC→ESC]、U+009C ST→ESC\、U+0084 IND→ESC D、U+0085 NEL→ESC E、U+008D RI→ESC M，之后原状态机；新增acceptsEightBitC1FormsOfCsiOscIndNelAndReverseIndex总154→155（SGR、OSC ST、IND/NEL/RI）。155单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；仅JVM验证无真实PTY。

## v0.607.0 — 2026-12-24

- 终端CSI REP：terminalPlainText新增'b'重复前一可打印字符arg默认1限1..10000；抽出emitPrinted处理宽度/换行/代理对，普通打印分支复用且lastPrinted仅成功非zero-width后更新。新DshTerminalTextTest重复计数/SGR中断/emoji代理对/宽字cols5换行/无前字符断言总153→154。154单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS；无真实PTY截图。

## v0.606.0 — 2026-12-24

- TIFF损坏页恢复入口：预览error分支若tiffPageIndex>0显示「返回第 1 页」Role.Button，点击index=0复用缓存首屏，父级tab map同步归0；保留点此重试/不静默回退。真机raw两页TIFF第二页compression tag259改99：第1/2页正常→下一页→「读取文件失败：无法解码图片」+点此重试+返回第1页（截图tiff-corrupt-page-recovery-1080.png）；点返回中心→desc/meta第1/2页恢复；logcat all3/network1/cached2。153单测/assemble/lint；ROLE-AUDIT179/171/8；清理重启ui-smoke16 PASS。

## v0.605.0 — 2026-12-24

- TIFF损坏页断言：扩展红/白两页merged测试，把第二页IFD的compression tag259改为99不支持压缩→decodeTiffArgb(index1) null；decodeTiffPageOrFirst(index1) null（pageCount仍2，不静默回第1页）；pageCount仍2且page0仍红像素。仍153测试（同测试加强），无app改动；153单测/assemble/lint；ROLE-AUDIT PASS。

## v0.604.0 — 2026-12-24

- TIFF页回退抽helper：TiffDecoder增TiffPageResult(data class)与internal decodeTiffPageOrFirst(data,index)，有效页返回原index，越界回first+0，页数够但损坏仍null，负index null；RightSidebar改用helper并同步index。测试总152→153（helper有效/越界/负index+新单页fallback test）。真机复测A两页2/2→替换单页→回tab显示6284字节·64×32无pager无error；清理后ui-smoke16；153单测/assemble/lint；ROLE-AUDIT178/170/8。

## v0.603.0 — 2026-12-24

- TIFF记住页失效回退：useCachedTiff取消index>0限制以复用缓存；解码当前页null且index>0时再解first页，仅first.pageCount<=index才index=0并显示first（页存在但损坏仍报错）。真机A两页→第2/2；B单页打开时把A替换为单页6284B；点A tab→desc无第2页后缀、meta「6284 字节 · 64×32」且无pager/无错误，截图tiff-shrink-fallback-1080.png；probe删重启ui-smoke16 PASS；152单测/assemble/lint；ROLE-AUDIT178/170/8。

## v0.602.0 — 2026-12-24

- TIFF按tab记页码：WorkspaceFilesPanel增fileTiffPages(remember scopeId, Map<String,Int>)；WorkspaceFilePreview增initialTiffPageIndex/onTiffPageIndexChange，内部状态取initial+LaunchedEffect通知父级；关tab删key/scope变化清空。真机A红/绿、B蓝/黄两页TIFF：A翻到第2/2→打开B第1/2→点回A仍第2/2（desc/meta/按钮）；logcat A all3/network2/cached1（字节缓存不跨tab，页码保留）；probe删除重启ui-smoke16 PASS；152单测/assemble/lint；ROLE-AUDIT178/170/8。

## v0.601.0 — 2026-12-24

- TIFF页链测试：TiffCompressionTest新增countsThreePageChainAndStopsAtBackEdge总151→152，复制IFD block三份patch next得3页链，pageCount3/pageIndex2返回3，再patch third next回second成环仍3不挂且pixels同single。仅测试/文档，152单测/assemble/lint，ROLE-AUDIT PASS。

## v0.600.0 — 2026-12-24

- TIFF缓存/页码状态键修正：tiffPageIndex/tiffPageCount/tiffBytes/tiffTotalBytes/tiffCacheReload五项从remember(path)改remember(scopeId,path)，切scope或path时重置并从第1页重取，防跨工作区旧字节缓存误用。真机同scope两页TIFF翻下一页仍可用缓存（all2/network1/cached1，meta第2/2）；151单测/assemble/lint；ROLE-AUDIT178/170/8；ui-smoke16；未真机切双scope。

## v0.599.0 — 2026-12-24

- TIFF翻页缓存：WorkspaceFilePreview增tiffBytes/tiffTotalBytes/tiffCacheReload(remember path)；index>0且cache reload匹配时直接用已取bytes解码，不再workspaceFilesReadBytes；首屏/重试/watchReload变化/path切换仍重取。真机清logcat后打开两页TIFF：日志1条fetch，翻下一页新增1条cachedTiffPage，总计2日志/network1/cached1，meta/desc到第2/2；probe清理重启ui-smoke16 PASS；151单测/assemble/lint；ROLE-AUDIT178/170/8。

## v0.598.0 — 2026-12-24

- TIFF解码防护/注释：TiffCompressionTest.rejectsNegativeTiffPageIndex总150→151，pageIndex=-1返回null，默认页首像素0xff0a141e；TiffDecoder KDoc明确多页按请求页解码；无运行行为改动。151单测/assemble/lint；ROLE-AUDIT178/170/8 PASSED；ui-smoke16 PASS。

## v0.597.0 — 2026-12-24

- 边界语义验收（docs-only）：复用v0.595 pager真机dump，tp1第1/2页上一页enabled=false/下一页true，tp2第2/2页上一页true/下一页false；bounds[42,317][191,443]/[386,317][535,443]；无app代码，150单测/lint，ROLE-AUDIT 178/170/8 PASSED。

## v0.596.0 — 2026-12-24

- TIFF多页图片无障碍描述随当前页更新：多页contentDescription=「图片预览：文件名，第X/N页」，单页/普通图不变。真机64×32两页红/绿TIFF page1 desc第1/2页→下一页→第2/2页，与meta同步。150单测/assemble/lint；ROLE-AUDIT现178/170/8 PASSED（v0.595 pager +2按钮）；probe删除重启ui-smoke16 PASS。

## v0.595.0 — 2026-12-24

- TIFF多页翻页：decodeTiffArgb(data,pageIndex=0)通过有界IFD目录选页；越界返回null。WorkspaceFilePreview增 tiffPageIndex/tiffPageCount state并把pageIndex加入LaunchedEffect key；TIFF解码调用pageIndex；多页meta「共N页 · 第X/N页」+上一页/第X/N页/下一页Role.Button，边界disabled。测试新增decodesRequestedTiffPageAndRejectsOutOfRangeIndex总149→150（红RGB页+白灰度页不同结果、越界null）。真机64×32两页红/绿TIFF：第1/2红→点下一页第2/2绿，末页再点不动，上一页回第1/2红；截图tiff-pager-page1/2-1080.png；probe删除重启ui-smoke16 PASS；150单测/assemble/lint。

## v0.594.0 — 2026-12-24

- TIFF页数健壮性：TiffCompressionTest新增stopsCountingAtCyclicOrOutOfRangeNextDirectory总148→149，patch next IFD自环回8或Int.MAX_VALUE越界→pageCount=1不挂且pixels相同；只测试/文档，149单测/assemble/lint，ROLE-AUDIT PASS，ui-smoke16 PASS。

## v0.593.0 — 2026-12-24

- TIFF多页提示：TiffImage新增pageCount默认1；parseTiff只遍历IFD next pointer链（有界/环检测）不解析后续像素；RightSidebar TIFF分支imageMeta多页追加「· 共N页（仅显示第1页）」。TiffCompressionTest新增countsTiffDirectoriesWithoutDecodingLaterPages总147→148；真机320B raw 2×1两页TIFF显示「320 字节 · 2×1 · 共2页（仅显示第1页）」截图tiff-multipage-note-1080.png；probe已删重启ui-smoke16 PASS；148单测/assemble/lint；ROLE-AUDIT PASS。仅提示不翻页。

## v0.592.0 — 2026-12-24

- 文档同步：STATUS范围v0.480–v0.591，增v0.586 isError gate/147测试、v0.587–591 selected/checked真机实切和RadioButton新建选项摘要；README当前版本/入口同步；无app代码，147单测/lint。

## v0.591.0 — 2026-12-24

- 自动化新建表单单选语义：4组共12项（频率预设4、频率扩展3、时区3、目标会话2）从clickable(Role.Button)改selectable(selected=…,enabled=!createBusy,Role.RadioButton)。真机x：默认每小时checkable checked=true[162,1248][311,1374]，点daily(430,1310)后checked移[327,1169][536,1295]；时区上海checked true，点东京354,1480后Tokyo checked true[291,1423][417,1549]；目标新会话默认true。新Dialog强制放弃未提交，重启ui-smoke16 PASS；147单测/lint；ROLE-AUDIT PASS。

## v0.590.0 — 2026-12-24

- 文件预览tab实切验收（docs-only）：临时tabprobe-a/b，A预览selected=true[16,82][322,192]+TAB ALPHA；返回列表保留tab开B→selected[333,82][639,192]+TAB BETA且A/B两tab都在；点A(130,145)→TAB ALPHA+selected回[16,82][322,192]；清理probe重启ui-smoke16 PASS；147单测/lint不变。

## v0.589.0 — 2026-12-24

- 右栏终端筛选实切验收（docs-only）：默认selected=true节点[74,1330][200,1443]覆盖全部1；点已结束0(466,1390)后selected移到[388,1330][544,1443]覆盖已结束[409,1372][523,1414]；恢复全部后重启ui-smoke16 PASS；147单测/lint不变；文件预览tab与TalkBack仍未实切。

## v0.588.0 — 2026-12-24

- 负向无障碍实验记录（docs-only）：给 automation/right-side tabs 的 selectable 或 trajectory toggleable 追加 semantics{contentDescription}，两种 modifier 顺序真机 dump 均拆成额外 selected=false clickable=false 子节点而未合并到父节点；已git checkout回滚三文件，未发布该改动。重新编译147单测/assemble/lint、安装ui-smoke16 PASS；当前app仍为v0.587行为。

## v0.587.0 — 2026-12-24

- 实切验收（docs-only）：自动化筛选点已暂停后selected=true节点从[53,321][217,447]移到[249,321][413,437]；轨迹「仅工具调用」checkbox点130,340后checkable=true checked false→true，再点恢复。重启ui-smoke16 PASS；147单测/lint；无app代码。

## v0.586.0 — 2026-12-24

- AutoReview拒绝识别补isError gate：DshHistoryMapper root tool/result与PTC dispatch先读isError并要求isError=true才走isAutoReviewDenied，避免正常结果带同名error被误判；新增requiresIsErrorFlagBeforeLocalizingStructuredDenial真JSON测试总146→147。147单测/assemble/lint；ROLE-AUDIT PASSED；安装重启ui-smoke16 PASS；Host auto bundle仍禁无真实denial。

## v0.585.0 — 2026-12-24

- 文档同步：STATUS范围v0.480–v0.584，补真实org.json mapper测试（146）、插件checked状态、选中态selectable与轨迹checkbox摘要；无app代码，146单测/assemble/lint。

## v0.584.0 — 2026-12-24

- selected/checked语义：Automation筛选、RightSidebar终端筛选、文件预览tab从clickable(Role.Tab)改为selectable(selected=... Role.Tab)；Trajectory只看工具改toggleable(value=toolsOnly,Role.Checkbox)。新增相应import。真机dump automation selected=true节点；trajectory checkable=true checked=false clickable=true。146单测/assemble/lint；ROLE-AUDIT PASSED；隔夜Host停掉，重启隔离参考Host后ui-smoke16 PASS。

## v0.583.0 — 2026-12-23

- 插件开关/勾选真实状态：PluginsContent 5个开关从.clickable(Role.Button)改foundation.selection.toggleable：安装后启用/保存精确版本→value+Role.Checkbox，RealPluginBundleRow/RealPluginRow/示例PluginRow→value+Role.Switch；新增toggleable import。真机插件页uiautomator checkable=true节点8个（前两项checked=true等）。146单测/assemble/lint，ROLE-AUDIT 168/8 PASSED，安装重启ui-smoke16 PASS；未实际点开关/未TalkBack。

## v0.582.0 — 2026-12-23

- 真实JSON mapper单测：app testImplementation加org.json:json:20231013；AutoReviewDenialTest新增3函数（总143→146）：root tool/result结构化denial映射+导出不泄漏raw、错code/非String reason降级、PTC inner dispatch及拒绝字段/顺序断言。仅测试依赖/代码，无app行为变更；146单测/assemble/lint；Host auto bundle仍禁，未造真实denial/截图。

## v0.581.0 — 2026-12-23

- 文档同步：STATUS范围v0.480–v0.580，新增无障碍角色与ROLE-AUDIT守卫摘要（Chat35/37、RightSidebar22/22、Sidebar25/26、Automation22/22、Plugins18/18、Trajectory4/4、Settings28/33；176 total/168 withRole/8 intentional）；README旧“48条JVM单测”更正143；无app代码，143单测/lint。

## v0.580.0 — 2026-12-23

- Role审计扩到selectable/toggleable/combinedClickable：脚本regex扩范围、输出ROLE-AUDIT；实跑176 total/168 withRole/8 intentional/PASSED exit0（新增10个手势修饰符均有Role：7 selectable +3 toggleable）；workflow step改名Audit interactive role semantics；纯工具/CI/文档，无app代码143单测/lint不变。

## v0.579.0 — 2026-12-23

- Clickable role审计守卫：新增tools/clickable-roles-audit.mjs扫描app ui所有.clickable（排除import，向后看6行找Role.），只允许8个明确scrim/noop例外；输出166 total/158 withRole/8 intentional，PASSED exit0。加入.github/workflows/release.yml tag检查后、JDK前的Audit clickable role semantics步骤；纯工具/CI/文档，无app代码；143单测/assemble/lint不变。

## v0.578.0 — 2026-12-23

- ChatScreen余下操作补Button语义：最终35/37个非import clickable行带Role.Button，补加载更早/附件菜单/右栏打开/@插入/消息复制/发送/附件/待发项移除/slash与@选择/GoalAction/编辑目标取消保存/清目标确认/ConnectionDialog取消提交/摘要展开/分支/详情复制关闭/添加工作区取消确认等；仅2个menu scrim（permission/model等与composer弹层）保留无role。143单测/assemble/lint；安装重启ui-smoke16 PASS。

## v0.577.0 — 2026-12-23

- 轨迹页语义：TrajectoryContent全部4个非import clickable→Role.Button（toolsOnly筛选/轨迹行onClick/复制detail/关闭detail），新增Role import；行为视觉不动。143单测/assemble/lint；安装重启ui-smoke16 PASS（轨迹点击/详情断言）。

## v0.576.0 — 2026-12-23

- 插件页按钮语义：PluginsContent全部18个非import clickable→Role.Button（帮助关闭、加载更多、移除取消/确认、安装取消/安装、包启用/停用与精确版本开关、顶栏帮助刷新添加、卸载、bundle/row toggle、示例更多/row toggle）；新增Role import；行为视觉不变。143单测/assemble/lint；安装重启ui-smoke16 PASS（plugins断言）。

## v0.575.0 — 2026-12-23

- 自动化页语义：AutomationContent 22个clickable全部有role，1个筛选标签Role.Tab+21个Role.Button（新建/任务卡/推荐卡/操作与菜单/跳转/历史加载更多关闭/新建编辑取消保存/频率时区切换等）；新增Role import；行为视觉不变。143单测/assemble/lint；安装重启ui-smoke16 PASS。

## v0.574.0 — 2026-12-23

- 左侧抽屉按钮语义：SidebarDrawer 26个clickable中25个补Role.Button，覆盖清空筛选/搜索、重命名归档删除添加工作区的取消确认、新会话/关闭/导航/header icon、工作区切换/归档展开、WorkspaceRow容器与菜单、SessionRow本体与菜单、BottomMoreRow等；仅抽屉背景吞点击无role。新增Role import；行为视觉不变。143单测/assemble/lint；安装重启ui-smoke16 PASS。

## v0.573.0 — 2026-12-23

- 设置页按钮语义：SettingsContent 33个clickable中28个带Role.Button，补配置打开/关闭、账号或ZIP导入/确认/关闭/切换工作区、字体加减、ActionPreferenceRow、添加模型/关闭/确认、提供商移除取消保存、模型列表展开/添加/删除、高级区展开/配置、AddProviderButton、连接地址复制、Agent预设协助/选择/页脚按钮；4个遮罩及1个无动作装饰点击保留无role。行为视觉不变。143单测/assemble/lint；安装重启ui-smoke16 PASS；Role未TalkBack验证。

## v0.572.0 — 2026-12-23

- 右侧边栏语义补齐：RightSidebarContent全部22个非import .clickable都有role（终端状态筛选/文件预览标签Role.Tab；其余Role.Button含工作区文件/目录行、刷新、top按钮、文件/终端的关闭新建、路径面包屑、搜索清空、返回、加载更多、终端键/发送等）；行为/坐标/视觉不变。143单测/assemble/lint；安装重启ui-smoke16 PASS；Role本身未TalkBack验证。

## v0.571.0 — 2026-12-23

- 聊天页按钮语义：ChatScreen 7个.clickable(onClick=onClick)改.clickable(role=Role.Button,...)（HeroSelect/HeaderAction/SidebarOpener/PermissionTrigger/ModelTrigger/MoreMenuRow/AccountMenuRow）；ToolCallDetailCard展开/收起补Role.Button；行为坐标视觉不变。143单测/assemble/lint；安装重启ui-smoke16 PASS；uiautomator确认content-desc父节点clickable=true，Role本身未TalkBack验证。

## v0.570.0 — 2026-12-23

- 修复默认权限菜单回退含auto：PermissionMode.entries扩展后初始permissionChoices误含AutoReview；新增defaultPermissionModes明确3内置项并用于初始值，只有Host catalog成功含auto才加入。单测同函数加默认三内置项断言总143不变；143单测/assemble/lint；安装重启ui-smoke16 PASS。

## v0.569.0 — 2026-12-23

- PTC内层工具详情/拒绝映射：DshHistoryMapper新增tool/ptc-dispatch分支，按subCallId/name登记到当前turn的tools（arguments String或toString，contentText/contentImages，isError+data.error经isAutoReviewDenied/reason as?String）。inner AutoReviewDeniedError可本地化为Auto review已拒绝/工具未执行原因；不处理dispatch-start，不建父子树，扁平列在ProcessSummary details。无新增测试总143；143单测/assemble/lint；真机ui-smoke16 PASS；参考会话无ptc-dispatch记录，未真机触发inner结果/拒绝。

## v0.568.0 — 2026-12-23

- Auto review拒绝本地化：ToolCallDetail加autoReviewDenied/autoReviewReason，DshHistoryMapper读tool/result data.error按AutoReviewDeniedError+AUTO_REVIEW_DENIED识别并仅接受string reason；normalize换行/trim/fallback；工具详情卡与导出文本显示红色Auto review已拒绝+工具未执行。原因本地化，普通错误保留。新增AutoReviewDenialTest 2函数总141→143；143单测/assemble/lint；Harness重启后重启pocket AVD并恢复reverse+安装最终debug，ui-smoke16 PASS。无真机实际denial（Host实验bundle disabled）。

## v0.567.0 — 2026-12-23

- 权限菜单图标：DshPermissionIcons新增4个regular变体（stroke1，参考ICON_REGULAR_STROKE=1），permissionIconFor(mode,regular=false)选1px/1.3px；PermissionMenu使用regular(true)，PermissionTrigger保持medium。真机3项菜单dump正常+read_image截图permission-menu-regular-icons-1080确认形状绘制；auto regular编译未真机显示（Host auto bundle已禁用恢复3项）；ui-smoke16 PASS；141单测/lint。

## v0.566.0 — 2026-12-23

- 权限目录打开时刷新：ChatScreen新增LaunchedEffect(ui.permissionMenuOpen,connection)，每次打开菜单重新读permissionPresets/catalog，成功更新permissionChoices、失败保留旧列表；插件页启用auto bundle后不重启进程/App打开菜单日志refresh on open 4项+UI自动审查/EXP；禁用后仍不重启打开菜单回3项无auto；重启后Host baseline3项/ui-smoke16 PASS；141单测/lint。

## v0.565.0 — 2026-12-23

- auto真机端到端验收（docs-only，无app代码）：在隔离参考Host App插件页临时启用随附实验bundle dsh-experimental-auto-review（bundle enabled 2→3）；重启后catalog真实4项含auto；真实auto菜单+EXP/确认框；确认后Host /permission auto success→projection AutoReview→UI访问模式自动审查（4张real截图）；切回workspace-write后Host success+projection WorkspaceWrite，插件页禁用bundle（已禁用applied，enabled回到2），重启catalog回3项/projection workspace-write，ui-smoke16 PASS。未在auto下执行工具/未验审查allow-deny token；141单测/lint。

## v0.564.0 — 2026-12-23

- 权限auto能力再核对（docs-only）：只读隔离参考Host cordis.patch.yml，dsh-permission-presets config.presets只配read-only/workspace-write/danger-full-access（sandbox+approval ask/never），defaultPreset workspace-write，无auto配置；与catalog日志3项一致，不猜schema强开、不读credential、不改Host；无app代码，141单测/lint。

## v0.563.0 — 2026-12-23

- 权限auto专用图标：DshPermissionIcons.autoReviewMedium按参考AutoReviewArtwork路径移植16x16 1.3stroke（盾+A横线），permissionIconFor(AutoReview)不再复用fullAccess。临时强制debug菜单验：四菜单+EXP/确认框完整参考文案/未勾选点确认仍dialog/勾选后确认→Host unknown preset auto→回滚工作区内修改；强制改动已还原最终build。141单测/lint，最终ui-smoke重跑16 PASS。

## v0.562.0 — 2026-12-23

- 权限预设Host-gated：DshApiClient.permissionPresetValues读permissionPresets/catalog options.value；ChatScreen permissionChoices按catalog过滤菜单（未知忽略/失败保留三项）。新增PermissionMode.AutoReview(auto,自动审查)、AutoReviewConfirmDialog参考文案+勾选才启用+EXP小字；wire映射/单测断言。真机当前Host日志catalog ok read-only,workspace-write,danger-full-access visible3；打开权限菜单dump仅3项无auto/EXP+截图permission-catalog-gated-three-1080；ui-smoke16 PASS；141单测/lint。auto确认/成功路径因Host无auto未真机验。

## v0.561.0 — 2026-12-23

- XLSX时间字面量：新增xlsxSimpleTimePattern仅在有双引号/反斜杠literal时使用，支持h/H 12/24小时、mm分钟、ss秒、AM/PM、literal与转义/填充跳过；无日期时纯时间带字面量取完整code修正前缀丢失；新增1测试4断言总140→141；真机TimeLiterals四格dump 时间 15:04 | 15时04分05秒 | 15:04 hours | 3 o'clock 04 PM+截图xlsx-time-pattern-literals-1080；删probe重启ui-smoke16 PASS；141单测/lint。

## v0.560.0 — 2026-12-23

- 验收记录：v0.559 的 restartReady 击稳版本连续两次完整 ui-smoke 均16 PASS/exit0（不改代码/不重启 SystemUI）；写入 UI-SMOKE-RETRY；无app代码，140单测/lint不变。

## v0.559.0 — 2026-12-23

- UI smoke重启击稳：restart() force-stop后sleepSync500再start-W；restartReady()首次OK后sleep500+第二次OK再sleep1500（原1200）；减少快速连续重启后的tap时序失败；node --check exit0，完整ui-smoke16 PASS；140单测/assemble/lint；无app代码。

## v0.558.0 — 2026-12-23

- 大文本预览复制透明化：eof=false时顶栏按钮「复制已加载」、Toast「已复制已加载文本（还有更多未加载）」；eof=true仍「复制文本」。真机250行bigcopypreviewprobe首屏只取200行显示复制已加载+截图file-preview-copy-partial-1080；删probe重启；ui-smoke中间多次时序失败，force-stop SystemUI等20s后最终16 PASS；140单测/lint。

## v0.557.0 — 2026-12-23

- XLSX日期字面量增强：反斜杠转义字符→literal，_x/*x填充占位跳过；xlsxTimeMarkerIndex跳过引号内/转义/方括号后定位h/s/AM-PM，修复 "Date's " 中s误判；新增1测试3断言总139→140；真机EscapedDates三格 dump 2024-01-01 | 2024-01-01 | Date's 2024-01-01 15:04+截图xlsx-escaped-date-literals-1080；删probe重启ui-smoke16 PASS；140单测/lint。

## v0.556.0 — 2026-12-23

- XLSX日期字面量：xlsxSimpleDatePattern解析双引号段转Java单引号字面量（内部单引号双写），未闭合/未知字符/无日期token回退；中文年月日、日期前缀、Day前缀、中文年月日+时间均正确；新增1测试4断言总138→139；真机QuotedDates四格dump一致+截图xlsx-quoted-date-patterns-1080；删probe重启ui-smoke16 PASS；139单测/lint。

## v0.555.0 — 2026-12-23

- XLSX带颜色/区域标记日期：xlsxSimpleDatePattern剥离[...],允许逗号，ddd→EEE、dddd→EEEE，mmmm完整月名；[Red]d/m/yyyy→1/1/2024、[Red]d/m/yyyy h:mm→1/1/2024 15:04、[$-409]mmmm d, yyyy→January 1, 2024、[$-409]ddd, mmm d, yyyy→Mon, Jan 1, 2024；新增1测试4断言总137→138；真机LocalizedDates四格dump正确+截图xlsx-localized-date-patterns-1080；删probe重启ui-smoke16 PASS；138单测/lint。

## v0.554.0 — 2026-12-23

- 网络/鉴权错误文案扩展：unauthorized/HTTP401/invalid token→连接凭证无效或已过期，请重新连接 DSH；unable resolve host/connection refused/network unreachable也归无法连接DSH；ChatScreen connectionStatusText Failed与ConnectionDialog error复用helper；新增3断言语义仍137单测；真机离线回归友好文本[116,410][947,468]→恢复reverse retry OK；ui-smoke16 PASS；137单测/lint。

## v0.553.0 — 2026-12-23

- docs-sync：STATUS范围到v0.552并补文件预览复制/错误文案/重试守卫、终端真机ANSI、权限auto能力；修复此前
字面换行/重复bullet；README基线标记；无app代码，137单测/lint。

## v0.552.0 — 2026-12-23

- 搜索错误重试+离线重试守卫：搜索失败文本用describeFilePreviewError并加Role.Button refreshKey++（仅有效连接）；列表/搜索/预览的重试都在connection!=null且scopeId非空才显示，未连接只错误。真机离线dump加载文件失败：未连接 DSH无重试，搜索失败：未连接 DSH无重试[359,915][721,968]；恢复reverse重启ui-smoke一次多断言时序失败重跑16 PASS；137单测/lint。

## v0.551.0 — 2026-12-23

- 文件列表错误重试：error分支Column显示加载文件失败：describeFilePreviewError(error.orEmpty()) +点此重试Role.Button{refreshKey++}；真机进临时retrydirprobe/dir→Host删目录→tap刷新→dump文件不存在或已被移动[240,1231][840,1284]+点此重试[449,1270][632,1396] clickable，截图file-list-error-retry-1080；重建目录点540,1333→inside.txt回来；删probe重启ui-smoke16 PASS；137单测/lint。

## v0.550.0 — 2026-12-23

- 会话连接错误文案：ChatScreen historyError显示改用describeFilePreviewError，Failed to connect→无法连接 DSH，请检查连接后重试；remove reverse重启dump友好文字bounds[116,410][947,468]+重试[440,454][623,580] clickable，截图offline-session-error-friendly-1080；恢复reverse点531,517→5s OK+ui-smoke16 PASS；137单测/lint。

## v0.549.0 — 2026-12-23

- 权限auto Host能力核对：认证RPC permissionPresets/catalog(args{}) HTTP200返回3内置项read-only/workspace-write/danger-full-access+default workspace-write，无auto；暂不加未提供选项；不改app/权限；137单测不变。

## v0.548.0 — 2026-12-23

- XLSX日期时间通用日期部分：时间标志h/H/s/S或AM/PM之前trim→xlsxSimpleDatePattern；d/m/yyyy h:mm→1/1/2024 15:04；dd.mm.yy hh:mm:ss→01.01.24 15:04:05；d/m/yyyy h:mm AM/PM→1/1/2024 3:04 PM；新增1测试3断言总136→137；真机DateTimes三格dump一致+截图xlsx-date-time-patterns-1080；删probe重启ui-smoke16 PASS；137单测/lint。

## v0.547.0 — 2026-12-23

- XLSX简单纯日期通用格式：xlsxSimpleDatePattern仅 ymd+分隔/.-空格 时y→y m→M d→d，hasTime=false才走；覆盖d/m/yyyy→1/1/2024、yyyy/m/d→2024/1/1、dd.mm.yy→01.01.24、dd-mmm-yyyy→01-Jan-2024；m/d/yy h:mm保留精确；新增1测试4断言总135→136；真机DatePatterns四位cell dump正确+截图xlsx-date-only-patterns-1080；136单测/lint，ui-smoke16 PASS。

## v0.546.0 — 2026-12-23

- 文件预览错误文案：FilePreviewErrors.describeFilePreviewError归一化JSON转义\/→/，workspace-file/not-found→文件不存在或已被移动、连接/timeout→无法连接DSH请检查连接后重试、permission→没有权限，其它原文；error Text用映射。修复首版漏escaped slash。新增4断言测试总134→135；真机错误node行[240,1227][840,1280]+截图file-preview-friendly-error-1080；恢复文件重试→正文+复制按钮；135单测/lint，ui-smoke16 PASS。

## v0.545.0 — 2026-12-23

- 文件预览错误重试：error态Column显示错误+点此重试Text Role.Button{watchReload+=1}；有效连接时effect开头loading=true,error=null。真机删Host文件后读→workspace-file/not-found错误node，点此重试[449,1319][632,1445]→重建同内容文件点540,1382→PREVIEW RETRY CONTENT+复制文本回来+截图file-preview-error-retry-1080；删probe重启ui-smoke16 PASS；134单测/lint。

## v0.544.0 — 2026-12-23

- 离线错误态验收：remove adb reverse→重启dump 加载会话失败：Failed to connect to /127.0.0.1:53999 +点此重试[440,512][623,638] clickable；截图offline-session-error-retry-1080；重试Text clickable加Role.Button；恢复reverse点531,575→OK+ui-smoke16 PASS；134单测/lint。

## v0.543.0 — 2026-12-23

- XLSX图片说明：ZIP收集xl/drawings/drawing*.xml，pic深度内cNvPr取descr/title，批注后loadedText前追加——图片说明——Example XLSX image；真机openpyxl图片并patch drawing1 cNvPr descr→dump正确+截图xlsx-image-descriptions-1080，复制文本按钮仍在；删probe重启ui-smoke16 PASS；134单测/lint。

## v0.542.0 — 2026-12-23

- 文件预览复制文本：顶栏新增复制文本按钮(copy Role.Button)，条件!loading/error==null/loadedText非空，写ClipData+dsh-file-preview到系统剪贴板+Toast；真机copypreviewprobe.txt→按钮+截图file-preview-copy-text-1080，终端输入KEYCODE_PASTE读回COPY PREVIEW ALPHA\\n第二行 content；删probe重启ui-smoke16 PASS；134单测/lint。

## v0.541.0 — 2026-12-23

- XLSX slash日期：精确 m/d/yy→M/d/yy和m/d/yy h:mm日期→M/d/yy；内置14/22及同串custom；新增1测试2断言总133→134；真机Dates A1 1/1/24、B1 1/1/24 15:04+截图xlsx-slash-dates-1080；删probe重启ui-smoke重跑16 PASS；134单测/lint。

## v0.540.0 — 2026-12-23

- ODS图片说明：spreadsheet分支frame内title/desc记录，alt文字不再混入cell，desc优先title回退，超链接后追加——图片说明——；真机ODS Drawings Image below./After frame.→dump单元格正文+Example ODS image description，无Fallback title混入+截图ods-image-descriptions-1080；删probe重启ui-smoke16 PASS；133单测/lint。

## v0.539.0 — 2026-12-23

- 终端ESC M顶行RI：scrollBottom==null且top0时rows.add(0,空行)保留原行，不再scrollRegionDown删底行；显式滚动区不变。单测ab ESC M X→  X\\nab，加TOP/R0/R1/R2断言。真机探针纠正为ESC M（曾误发CSI M）→dump TOP/R0/R1/R2/MREADY+截图terminal-ansi-reverse-index-1080；原始诊断日志回滚；最终build ui-smoke16 PASS；133单测/lint。

## v0.538.0 — 2026-12-23

- 真机ANSI验收：终端执行临时PS脚本，dump RISOK/NELab→X/ANSIPROBEabc 5空格XEND/ESC7abXd/INDEXab→缩进X/READY，实屏验证ESC c/E、CSI C、ESC7-8、ESC D；截图terminal-ansi-real-device-1080；脚本删除、旧终端关闭、新终端ui-smoke16 PASS；无app代码/133单测不变。

## v0.537.0 — 2026-12-23

- docs-sync：STATUS-LATEST范围至v0.536并补DOCX/PPTX/ODT图片说明、旧式.xls、终端ESC控制与ui-smoke自愈概要；README接手入口标基线/docs-sync；无app代码。

## v0.536.0 — 2026-12-23

- 旧式.xls：FilePreviewKind新增Xls（分类测试+2断言）；XML Spreadsheet 2003按Worksheet名称/Table/Row/Cell解析，ss:Index补空列64上限、每表200非空行、行|列；OLE/BIFF签名或不认识文本给诚实回退提示不再Binary空态；真机XML Legacy/Summary/C3→dump正确+截图xls-spreadsheetml-preview-1080；40字节OLE→提示无崩溃；删probe重启ui-smoke16 PASS；133单测/lint。

## v0.535.0 — 2026-12-23

- ODT/ODP图片说明：frame内svg title/desc收集，desc优先title空回退；正文/超链接后追加——图片说明——；真机手工ODT两个frame（desc+title与仅title）→dump正确正文+两条说明+截图odt-image-descriptions-1080；删probe重启ui-smoke16 PASS；133单测/lint。

## v0.534.0 — 2026-12-23

- PPTX图片说明：slide parser pic深度内的cNvPr取descr/title，正文超链接后notes前追加——图片说明——Example slide image；真机python-pptx add_picture descr→dump正确+截图pptx-image-descriptions-1080；删probe重启ui-smoke16 PASS；133单测/lint。

## v0.533.0 — 2026-12-23

- DOCX图片说明：主parser START docPr读descr或title非空加入documentImageDescriptions，正文/超链接后追加——图片说明——每行；真机python-docx+PNG descr Example image description→dump正文+说明区+截图docx-image-descriptions-1080；删probe重启ui-smoke16 PASS；133单测/lint。

## v0.532.0 — 2026-12-23

- UI smoke UiAutomation瞬态重试：dump()最多3次，首错可force-stop SystemUI+等12s，可DSH_SMOKE_NO_UIAUTO_HEAL=1禁用；node --check过；稳定模拟器ui-smoke16 PASS，正常路径无额外等待；133单测不变。

## v0.531.0 — 2026-12-23

- 终端ESC c RIS：清rows为单空行/row=col=0/saved=0/退出alt屏清保存主屏/scrollTop=0 scrollBottom=null autoWrap=true；新增escFullResetClearsTextModesAndAlternateScreen 3断言总132→133；真机重启恢复UiAutomation并已disable非必要Google背景包后ui-smoke16 PASS；133单测/lint。

## v0.530.0 — 2026-12-23

- ODS无text:p回退：value-type百分比BigDecimal*100→25.5%/100%/0%，boolean-value→TRUE/FALSE，普通/日期路径不变；新增percentage测试4断言总131→132；真机Typed一行TRUE | FALSE | 25.5% | 1.5+截图ods-typed-fallback-1080；132单测/lint，ui-smoke16 PASS。

## v0.529.0 — 2026-12-23

- 终端ESC M RI：row<=scrollTop→scrollRegionDown(1) row=top，否则row--，列不变；新增escReverseIndexMovesUpOrScrollsDownAtTopMargin 2断言总130→131：ab ESC M X→   X；abc\nxyz ESC M X→abcX\nxyz；装含改动debug ui-smoke16 PASS，未真机ANSI。

## v0.528.0 — 2026-12-23

- 终端ESC D/E：IND下移复用advanceLine并保留列（clamp columns-1），NEL下移列0；新增escIndexAndNextLineMoveDownWithColumnRules 3断言总129→130；装含改动debug ui-smoke16 PASS，未真机ANSI屏核。

## v0.527.0 — 2026-12-23

- 终端ESC7/ESC8：DECSC保存row/col，DECRC恢复并ensureRow，共用CSI s/u槽；新增decSaveAndRestoreCursorEsc7Esc8 2断言总128→129；装含改动debug ui-smoke16 PASS，无新真机ANSI屏核。

## v0.526.0 — 2026-12-23

- docs-sync：STATUS-LATEST范围刷新到v0.525（128单测/新页页眉），补终端v0.523与无障碍v0.497–524概要，README接手入口标注docs-sync；无app代码。

## v0.525.0 — 2026-12-23

- ODT/ODP超链接：非spreadsheet ODF分支记录text:a xlink:href和链接文字，段落结束后追加——超链接——Example ODT：https://example.org/odt；真机最小ODT dump正文+目标区+截图odt-hyperlinks-preview-1080；128单测/lint，ui-smoke16 PASS。

## v0.524.0 — 2026-12-23

- 设置开关整行可点：toggleable/Role.Switch从右侧小SettingsSwitch移到SwitchPreferenceRow整行，SettingsSwitch纯视觉；真机个性化推荐节点bounds[42,1570][1038,1813]、点左侧300,1670→settings update action-cards.enabled=false/true(checked true→false→true)已还原+截图settings-switch-whole-row-toggle-1080；重启ui-smoke16 PASS；128单测/lint。

## v0.523.0 — 2026-12-23

- 终端光标宽度：CSI C/G/H/f列上限按columns-1，C不再被已有文本长度截住，写字符补空格；新增1测试3断言总127→128；真机ui-smoke16 PASS（terminal步骤通过），无新ANSI真机截图。

## v0.522.0 — 2026-12-23

- ODS文本超链接：text:a xlink:href记录href/linkText，结束按当前表名收集，末尾追加——超链接——工作表 Links / Example ODS：https://example.org/ods；真机最小ODS dump正文含链接文字+目标区+截图ods-hyperlinks-preview-1080；127单测/lint，ui-smoke16 PASS。

## v0.521.0 — 2026-12-23

- ODS隐藏表：table START读table:display/display=false（忽略大小写），标题——工作表 Secret（隐藏）——，文本仍输出；真机ODS Visible Shown + Secret hidden Hidden value dump+截图ods-hidden-sheet-1080；127单测/lint，ui-smoke16 PASS。

## v0.520.0 — 2026-12-23

- 聊天页Tab语义：ChatTab Box clickable→selectable(selected=active,Role.Tab)；真机初始selected=true[24,88][150,200]子文本对话，点230,160→selected=true[177,88][303,214]子文本轨迹，回对话+截图chat-top-tab-selected-semantics-1080；重启ui-smoke16 PASS；127单测/lint。

## v0.519.0 — 2026-12-23

- 设置Tab语义：SettingsTabStrip Box clickable→selectable(selected=index==selectedIndex,Role.Tab)；真机通用设置选中selected=true bounds[42,147][326,273]，点模型tab→selected=true[337,147][621,273] 子文本模型，回通用+截图settings-tab-selected-semantics-1080；重启ui-smoke16 PASS；127单测/lint。

## v0.518.0 — 2026-12-23

- ODS真实表名：table START读取table:name/name，非空替代序号，空回退；真机自造ODS销售数据/Summary两表A1甲/Total→dump两真实表名+文本+截图ods-sheet-names-1080；127单测/lint，ui-smoke16 PASS。

## v0.517.0 — 2026-12-23

- XLSX月名日期：内置15/16/17 d-mmm-yy/d-mmm/mmm-yy用DateTimeFormatter d-MMM-yy等+Locale.ENGLISH；新增1测试总126→127；真机MonthNames三格→1-Jan-24 | 1-Jan | Jan-24+截图xlsx-month-name-dates-1080；ui-smoke16 PASS。

## v0.516.0 — 2026-12-23

- PPTX超链接：slide rels /hyperlink Id→Target；slide parser run/hlinkClick/r:id，runText与t/br，END r收集，每张slide追加——超链接——Example PPT link：https://example.org/slides；真机python-pptx dump正确+截图pptx-hyperlinks-preview-1080；126单测/lint，ui-smoke16 PASS。

## v0.515.0 — 2026-12-23

- 设置开关语义：SettingsSwitch Box clickable→toggleable(value=checked,Role.Switch){onClick()}；真机滚动通用设置dump个性化推荐checked=true、显示代码工作视图true、启用新版文件预览false；未点击不改Host+截图settings-switch-toggle-semantics-1080；重启ui-smoke16 PASS；126单测/lint。

## v0.514.0 — 2026-12-23

- DOCX超链接：ZIP收集document rels，解析/hyperlink Id→Target；主文档hyperlink取r:id/w:anchor与内文text，正文后追加「—— 超链接 ——」Example docs：https://example.org/docs / Jump to section：#bookmark1；真机Oxml构造外链/内链dump正确+截图docx-hyperlinks-preview-1080；126单测/lint，ui-smoke16 PASS。

## v0.513.0 — 2026-12-23

- XLSX隐藏工作表：workbook sheet/@state hidden/veryHidden计入hiddenSheets，标题追「（隐藏）」，文本仍输出；真机openpyxl Visible/Secret hidden→dump Secret（隐藏）+Hidden value+截图xlsx-hidden-sheet-1080；126单测/lint，ui-smoke16 PASS。

## v0.512.0 — 2026-12-23

- XLSX内部超链接：target优先rels Target，缺失时取hyperlink location（补#）再叠display；真机Start表无r:id location Target!B2 display Jump to target→dump A1：#'Target'!B2（显示：Jump to target）+Target表Land+截图xlsx-internal-hyperlink-location-1080；126单测/lint，ui-smoke16 PASS。

## v0.511.0 — 2026-12-23

- 设置下拉选项语义：DropdownMenuItem modifier semantics { selected = choice.label==value }；真机默认权限下拉父节点仅可查看checkable true/checked false、工作区内修改checked true、完全权限checked false+截图settings-dropdown-checked-semantics-1080；Back未选择；ui-smoke16 PASS，126单测/lint。

## v0.510.0 — 2026-12-23

- DOCX批注元数据：commentsParser读w:initials/w:date，输出作者后（AL，2026-12-22T19:28:33Z）；无则旧格式；真机python-docx Alice AL date note→dump[批注0] Alice（AL，2026-12-22T19:28:33Z）：note+截图docx-comment-metadata-1080；126单测/lint，ui-smoke16 PASS。

## v0.509.0 — 2026-12-23

- XLSX批注归属：解析sheet rels Type /comments Target规范化并映射sheetLabel，批注行前缀工作表 First / A1（Alice）：…；真机两表First/Second Alpha/Beta note dump正确+截图xlsx-comments-by-sheet-1080；126单测/lint，ui-smoke16 PASS。

## v0.508.0 — 2026-12-23

- 设置页无障碍：AppearanceOption clickable→selectable(selected,Role.RadioButton)；SettingsDropdown clickable加Role.DropdownList；真机通用设置dump浅色checked=false/深色false/跟随系统true+截图settings-appearance-radio-semantics-1080；重启ui-smoke16 PASS；126单测/lint。

## v0.507.0 — 2026-12-23

- XLSX超链接display：hyperlink display属性随ref/target收集，链接区`A1：target（显示：label）`；无display输出不变；真机DisplayLinks A1空cell+display Guide link→dump A1：https://example.org/guide（显示：Guide link）+截图xlsx-hyperlink-display-label-1080；126单测/lint，ui-smoke16 PASS。

## v0.506.0 — 2026-12-23

- docs-sync：重写STATUS-LATEST到v0.505基线（126单测/ui-smoke restartReady+动态摘要/权限Host/命令pending/文件预览/8pending/残留与workflow挂起重试经验）；README接手入口从v0.484/123刷新到v0.505/126；无app代码改动。

## v0.505.0 — 2026-12-23

- XLSX外部超链接：ZIP收集sheet rels，读Type /hyperlink Id→Target；工作表hyperlink ref+r:id映射，在sheet行后追加「—— 超链接 ——」A1：https://example.com/docs、A2：mailto:test@example.com；真机openpyxl dump正确+截图xlsx-hyperlinks-1080；126单测/lint，ui-smoke16 PASS。

## v0.504.0 — 2026-12-23

- 工作区/模式菜单无障碍：WorkspaceMenu按name==current、ModeMenu按option.title==current改selectable(Role.RadioButton)，保留原回调/布局；126单测/lint、新装build ui-smoke16 PASS。真机从新会话未找到Home工作区/模式入口（只有composer），故两菜单无uiautomator checked直接证据，恢复OK后回归通过。

## v0.503.0 — 2026-12-23

- 模型菜单无障碍：ModelMenu模型行clickable→selectable(model==current,Role.RadioButton)，空提示/回调不变；真机DeepSeek-V4.1-Flash行checkable=true checked=true、V4-Pro checked=false+截图chat-model-radio-semantics-1080；重启模型不变；ui-smoke16 PASS；126单测/lint。

## v0.502.0 — 2026-12-23

- 权限菜单无障碍：三行clickable→selectable(selected=mode==current,Role.RadioButton)，FullAccess确认分支保留；真机dump仅可查看checkable=true checked=false、工作区内修改checked=true、完全权限checked=false+截图chat-permission-radio-semantics-1080；重启OK/工作区内修改不变；ui-smoke16 PASS，126单测/lint。

## v0.501.0 — 2026-12-23

- 权限菜单复用既有commandsExecute（移除重复sessionCommand；检查null/kind success，日志带kind/text，再projection对账）；真机read-only/workspace-write切换log+dump正确；UI smoke新增restartReady等待OK(20s)+1.2s替代固定sleep，process summary按当前可见N项动态断言，dialog只断言首屏搜索/复制/关闭；连续两次16 PASS/exit0；126单测/lint。

## v0.500.0 — 2026-12-23

- XLSX inlineStr注音：工作表cell解析新增cellPhoneticDepth，每c重置，rPh深度计数t仅depth0 append；真机openpyxl InlinePhonetic東京/Tokyo/大阪注入rPh→dump東京|Tokyo/大阪无トウキョウ；截图xlsx-inline-phonetic-1080；126单测/lint，ui-smoke16 PASS。

## v0.499.0 — 2026-12-23

- XLSX sharedStrings跳过rPh注音：phoneticDepth计数，仅depth0的t append，保留富文本普通runs；真机XlsxWriter Tokyo/東京/大阪共享字符串注入トウキョウ rPh→dump只显示東京大阪Tokyo无读音；截图xlsx-phonetic-runs-1080；126单测/lint，ui-smoke16 PASS。

## v0.498.0 — 2026-12-23

- XLSX AM/PM时间：检测code AM/PM后使用h/hh（含hh保留两位）、mm[:ss] a Locale.US，12:00 AM/6:00 AM/12:00 PM/06:00 PM/3:04:05 PM+日期混合；新增1测试总125→126；真机TimeStyles五格dump正确+截图xlsx-ampm-time-styles-1080；ui-smoke16 PASS。

## v0.497.0 — 2026-12-23

- 无障碍语义：FullAccessConfirmDialog风险行改toggleable(Role.Checkbox)，取消/启用加Role.Button+确认enabled状态；真机uiautomator未勾选checkable=true checked=false确认按钮enabled=false，点后checked=true确认enabled=true，取消不写Host+截图settings-full-access-acknowledged-1080；125单测/lint，ui-smoke16 PASS。

## v0.496.0 — 2026-12-23

- XLSX累计时长：[h]/[m]/[s]走xlsxFormatElapsedSerial（总秒round；36:00:00/36:30/90:00/5400），date1904不偏移；xlsxDateFormatCode接受括号内纯时长token（修D1 [s]回退raw）；新增1测试总124→125；真机Durations四格dump正确+截图xlsx-elapsed-durations-1080；ui-smoke16 PASS。

## v0.495.0 — 2026-12-23

- XLSX 1904日期系统：workbookPr date1904=1/true读入flag，xlsxFormatSerialDateTime加可选date1904（offset+1462）再按旧基底，time-only仍只输出时间；新增1单测总123→124；真机openpyxl epoch MacDates A1/B1/C1→2024-01-01 | 2024-01-01 12:34:56 | 12:00:00+截图xlsx-1904-date-system-1080；ui-smoke16 PASS。

## v0.494.0 — 2026-12-22

- XLSX单元格批注：ZIP收集xl/comments*/…xml（openpyxl路径xl/comments/comment1.xml）作者/commentList解析，先补authors的TEXT事件（初版未知作者），输出A1（Alice）：Check this label / B2（Bob）：Verify total second line；真机dump+截图xlsx-cell-comments-1080；123单测/lint，ui-smoke16 PASS。

## v0.493.0 — 2026-12-22

- DOCX页眉页脚：ZIP收集word/headerN.xml/footerN.xml optional parts，编号排序，appendHeaderFooter解析w:t/tab/br/cr/p，正文/批注后脚注前追加——页眉——/——页脚——；空part/畸形catch；真机python-docx设置header/footer→dump正文+两区文本+截图docx-header-footer-preview-1080；123单测/lint，ui-smoke16 PASS。

## v0.492.0 — 2026-12-22

- 暗色走查+UI smoke稳定性：系统dark走查最新命令时间线/设置权限行/Full access dialog（3截图，首次dark启动空屏等6s后有效）；修复automation首次tap被侧栏动画吞掉：sleep650→900+waitForDumpAll(自动化任务/新建/已开启/已暂停,5s)+缺新建重tap一次等10s，连续两次UI-SMOKE PASSED16行；123单测/lint不变。

## v0.491.0 — 2026-12-22

- Host命令pending行：command/run在commandLines登记后追加ProcessDone「正在执行 /permission …」；done用commandId作为item id，有pending则原地替换成功/Error，无pending才append；历史重建仍每条最终命令一行不重复。真机OK历史6条已完成命令dump各一行无重复；ui-smoke16 PASS，123单测/lint不变。

## v0.490.0 — 2026-12-22

- 权限切换对账：命令成功后调用sessionProjections读回实际permission并log ReadOnly/WorkspaceWrite/FullAccess，仍同会话同mode且actual不同则更新UI；projection刷新异常独立捕获不误报命令失败；真机workspace-write→read-only→workspace-write log两条命令+两条projection结果、dump正确；ui-smoke16 PASS，123单测/lint不变。

## v0.489.0 — 2026-12-22

- DOCX批注锚点：主文档commentReference取w:id在正文/表格cell追加[批注id]；comments解析同时取w:id（author/id不提前break），文末每条[批注0] Alice：…与正文对应；真机python-docx两批注→dump Reviewed sentence.[批注0]/Second paragraph.[批注1]/文末两行+截图docx-comment-anchors-1080；123单测/lint，ui-smoke16 PASS。

## v0.488.0 — 2026-12-22

- DOCX正文内注释引用：主文档识别footnoteReference/endnoteReference并取w:id，在正文或单元格追加[id]标记，与文末原始id编号对应；真机OxmlElement插真实引用→dump Body with footnote[1] and endnote[2].+脚注1/尾注2；截图docx-inline-note-refs-1080；123单测/lint，ui-smoke16 PASS。

## v0.487.0 — 2026-12-22

- DOCX脚注尾注：ZIP收集footnotes/endnotes可选part，appendNoteSection解析id/type、跳过separator、读w:t/tab/br，正文/批注后追加——脚注——/——尾注——编号文本；畸形notes不影响正文；真机手工可选part的docx→dump1. First footnote text./2. Final endnote.且separator跳过+截图docx-footnotes-preview-1080；123单测/lint，ui-smoke16 PASS。

## v0.486.0 — 2026-12-22

- DOCX批注预览：ZIP不再早break，收集comments.xml；解析comment的w:author（带前缀属性遍历）与w:t/tab/br，正文后追加「—— 批注 ——」+Alice/Bob行；修正空行；真机python-docx两批注dump正确+截图docx-comments-preview-1080；123单测/lint，ui-smoke16 PASS。

## v0.485.0 — 2026-12-22

- docs-only验证：确认Full access风险→聊天菜单实际提交/permission danger-full-access→Host projection danger-full-access asOfSeq219+时间线新命令+截图chat-full-access-mode-1080；再选回workspace-write→Host workspace-write asOfSeq225；ui-smoke16 PASS，123单测不变。

## v0.484.0 — 2026-12-22

- 聊天时间线：DshHistoryMapper支持顶层command/run+command/done（commandId记忆/name+args拼行），成功→ProcessDone「已执行 /permission read-only · preset read-only」，失败→Error命令失败；真机OK历史两命令行dump+截图chat-command-timeline-1080；ui-smoke16 PASS，123单测不变。

## v0.483.0 — 2026-12-22

- XLSX分数格式：识别# ?/?、# ??/??、?/?，新增xlsxApproxFraction最小误差分母搜索/带分数/假分数/负号；内置numFmtId12/13映射；1新单测+扩展映射断言总122→123；真机0.5/1.5/2.25/0.333→1/2 | 1 1/2 | 2 1/4 | 1/3+截图；ui-smoke16 PASS。

## v0.482.0 — 2026-12-22

- 当前会话权限真正切Host：新增DshApiClient.sessionCommand调commands/execute（agentId,line,submittedAttachments），PermissionMenu本地乐观后提交/permission wire值，成功log，失败Toast+回滚；permissionModeToWire internal+1新单测总121→122；真机OK从Host read-only（curl预置）→选工作区内修改→log commands/execute ok→Host session/list projection读回workspace-write；ui-smoke16 PASS。

## v0.481.0 — 2026-12-22

- docs-sync：新增STATUS-LATEST.md最新接手快照（v0.480/121单测/ui-smoke16/8pending/环境/最近新增/已知限制），旧ACCEPTANCE-SUMMARY顶部标过期指向新入口，README索引更新；无app代码/单测变化。

## v0.480.0 — 2026-12-22

- 权限安全：Full access风险确认共享Dialog（标题/参考风险正文/勾选我已了解风险/未勾选禁用/取消）；通用设置默认权限与聊天权限菜单都拦截danger-full-access/FullAccess；真机设置确认→Host permission.defaultPreset=danger-full-access rev3→恢复workspace-write；重新开dialog截图后取消；聊天菜单也弹确认取消后仍工作区内修改；ui-smoke16 PASS。

## v0.479.0 — 2026-12-22

- PPTX预览：读slide根show属性0/false/no时标题标「（隐藏）」，文本仍输出；真机三页中Hidden Second标隐藏/可见页无标记+截图；121单测不变，ui-smoke16 PASS。

## v0.478.0 — 2026-12-22

- PPTX预览：读presentation.xml+rels的sldIdLst顺序（跳过纯数值id取r:id），按演示顺序输出且标题用顺序序号1..N，file编号只用于取bytes/notes；真机重排Third/First/Second dump1/2/3顺序正确+截图；121单测/lint，ui-smoke16 PASS。

## v0.477.0 — 2026-12-22

- XLSX科学计数：内置numFmtId11/48映射，DecimalFormat支持E并恢复E+格式；1新单测+扩展旧断言总120→121；真机1234.5/-1234.5/0.001234→1.23E+03 | -1.23E+03 | 1.23E-03+截图；ui-smoke16 PASS。

## v0.476.0 — 2026-12-22

- 设置会话默认权限真正可编辑：REMOTE_OPTIONS接permission.defaultPreset三内置值（仅可查看/工作区内修改/完全权限），复用settings/update乐观更新失败回滚；settings/describe回填；真机改read-only→Host describe value read-only rev1→改回workspace-write→Host确认 rev2+截图；不影响当前会话；ui-smoke16 PASS。

## v0.475.0 — 2026-12-22

- XLSX文本格式：新增xlsxFormatTextSection，第4分区字面量/N/A、`@`替换（四分区与单分区含@均支持），保留引号字面量/转义；真机hello格式→N/A | Text: hello | hello | hello+截图；1新单测总119→120；ui-smoke16 PASS。

## v0.474.0 — 2026-12-22

- 设置会话默认权限行不再no-op：点击「工作区内修改」打开只读说明（固定展示未绑定Host默认权限，不能在此修改，实际权限用输入框旁菜单），知道了关闭；真机dump文案+截图；119单测不变，ui-smoke16 PASS。

## v0.473.0 — 2026-12-22

- XLSX预览：读row@r并记录lastEmittedRow，缺失空行用「…（跳过 N 个空行）…」标记替代无提示压缩；xlsxSkippedRowsMarker+1单测总118→119；真机A1/A4/A7→标记各2空行+截图；ui-smoke16 PASS。

## v0.472.0 — 2026-12-22

- UI smoke稳定性：新增waitForDumpAll，插件页等待「本机插件/插件包/已启用」全部出现再断言（修间歇性列表加载快照竞态）；实跑16 PASS exit0；app/单测118不变。

## v0.471.0 — 2026-12-22

- TIFF预览：补齐PlanarConfiguration=2 tiled分块，按sample*tilesPerPlane顺序解块、per-plane predictor、逐像素写回交错raw并忽略边缘padding；1新单测总117→118；真机55676B160×96 tile64×32 27块predictor2四色→截图tiff-planar-tiles-1080；ui-smoke16 PASS。

## v0.470.0 — 2026-12-22

- TIFF预览：支持PlanarConfiguration=2条带（sample-major）RGB/RGBA等，按stripsPerPlane解析18条带并写回交错raw；undoPredictor加channels支持每平面Predictor2；2新单测总115→117；真机160×96、46376B planar RGB predictor2四色→截图tiff-planar-rgb-predictor-1080；ui-smoke16 PASS。

## v0.469.0 — 2026-12-22

- 修复归档当前会话后仍停留在归档空白、重启重开：ChatUiState.afterArchivingSession归档成功后选下一个非归档活跃会话/无则清selection回Home；2新单测总113→115；真机归档session-64db…→auto选Imported auto-refresh probe(session591445…)且重启保持；ui-smoke16 PASS。

## v0.468.0 — 2026-12-22

- XLSX数字格式：按分号拆正/负/零/文本分区，负数用第二分区（-或括号会计如($1,234.50)），零用第三分区字面量（-、Zero），[$$-409]货币前缀/后缀定位修复；1新单测总112→113；真机六格dump正确+截图；ui-smoke16 PASS。

## v0.467.0 — 2026-12-22

- PPTX预览新增演讲者备注：读取slideN.xml.rels的notesSlide关系与ppt/notesSlides xml，在对应幻灯片后输出「—— 备注 ——」+a:t/a:br，跳过page number等非body占位符；真机python-pptx两行备注+第二页无备注dump正确+截图；ui-smoke16 PASS，112单测不变。

## v0.466.0 — 2026-12-22

- XLSX预览：按workbook.xml<sheet>声明顺序输出各表（重排标签后Third/First/Second），未声明文件升序追加；xlsxOrderedSheetNumbers+1单测总111→112；真机重排表顺序dump+截图；ui-smoke16 PASS。

## v0.465.0 — 2026-12-22

- XLSX预览：读取xl/workbook.xml与workbook.xml.rels关系，标题用真实工作表名（中文销售数据/Summary），元数据缺失回退sheetN；真机dump两表内容+截图；ui-smoke16 PASS，单测111不变。

## v0.464.0 — 2026-12-22

- ODS属性回退：新增formatOdsTemporalFallback，office:time-value PT12H34M56S→12:34:56、PT26H5M9S→26:05:09、P2DT1H→49:00:00、负小数秒保留；date-value T→空格、Z去除；string-value不变；2新单测总109→111；真机最小ODS四格→12:34:56 | 2024-01-01 12:34:56 | 26:05:09 | PT1H+截图；ui-smoke16 PASS。

## v0.463.0 — 2026-12-22

- XLSX数字格式：百分比×100+%、千分位/小数DecimalFormat、常见货币前缀/后缀、HALF_UP/BigDecimal；日期优先其他raw保留；1新单测总108→109；真机25.00% | 1,234.50 | $12.35 | -$1,234.50 | 50.0% | 45292 | 2024-01-01+截图；ui-smoke16 PASS。

## v0.462.0 — 2026-12-22

- XLSX预览：解析styles.xml自定义numFmt+cellXfs，日期/时间样式serial显示为yyyy-MM-dd/HH:mm:ss/组合；普通数值不变；2新单测总106→108；真机date/datetime/time→2024-01-01 | 2024-01-01 12:34:56 | 18:00 | 45292 | 2024-01-01+截图；ui-smoke16 PASS。

## v0.461.0 — 2026-12-22

- 侧栏搜索：query非空、加载结束且shownSessions为空时显示「没有匹配的会话」+「清除搜索」；真机无匹配zzzz查询dump空态、点清除输入清空/列表恢复+截图；ui-smoke16 PASS。

## v0.460.0 — 2026-12-22

- 侧栏工作区筛选：选中工作区后常驻显示「工作区筛选：name」+可点「清除」，即使有匹配子集也可一键清过滤且保留新任务工作区；真机default-workspace chip/清除+截图；ui-smoke16 PASS。

## v0.459.0 — 2026-12-22

- XLSX预览：新增xlsxCellDisplay，布尔t=b的1/0显示TRUE/FALSE，共享字符串越界空，内联/错误/数值保留；新1单测总105→106；真机A1 True/B1 False/C1 Text→TRUE | FALSE | Text+截图；ui-smoke16 PASS。

## v0.458.0 — 2026-12-22

- XLSX预览：读取单元格r属性列号并用空串占位补齐跳过的列；新增xlsxColumnIndex纯函数+2单测总103→105；真机稀疏A1/C1/E1、B2、D3=123→A1 |  | C1 |  | E1等+截图；ui-smoke16 PASS。

## v0.457.0 — 2026-12-22

- PPTX预览：顶层表格按行提取，单元格「 | 」连接、单元格内多段落以空格合并；真机python-pptx 2×3表（line1 line2）dump匹配+截图；ui-smoke16 PASS。

## v0.456.0 — 2026-12-22

- DOCX预览：顶层表格按行提取，单元格以「 | 」连接，单元格内段落空格分隔；表格外段落不变；真机python-docx 2×2表→Before/A1|B1/A2|B2/After+截图；ui-smoke16 PASS。

## v0.455.0 — 2026-12-22

- 测试：watchHttpCancellation 2条JVM单测（取消时及时回调/正常完成后不回调），总101→103；internal可见性无应用行为变化。

## v0.454.0 — 2026-12-22

- RPC socket取消：rpc/rpcResult改suspend，独立25ms watcher在Job取消时disconnect；所有RPC（含插件安装/移除）阻塞可被取消。插件安装/移除对话框busy可「取消安装/取消移除」；真机不存在包安装0.7s后取消→已取消安装、busy清、未处理晚到结果+截图；ui-smoke16 PASS。

## v0.453.0 — 2026-12-22

- 工作区过滤空态增加「清除筛选」按钮；点击恢复完整会话列表且不清新任务工作区选择；真机Ctomall空态→点按钮恢复+截图；ui-smoke16 PASS。

## v0.452.0 — 2026-12-22

- docs：32-bit float RGB TIFF手造160×96四象限真机预览截图tiff-float32-preview-1080（184466字节）；删probe、重启回OK、ui-smoke16；无代码改动。

## v0.451.0 — 2026-12-22

- CI：release workflow的Gradle构建遇到瞬时403/429/下载类错误时最多4次退避重试（20/40/60s），非瞬时失败立即退出；bash -n语法检查；app代码无改动。

## v0.450.0 — 2026-12-22

- 设置语言行不再no-op：点击「中文」打开只读说明（当前仅中文、Host语言不改本应用内置文案、知道了关闭）；真机dump+截图；ui-smoke16 PASS。

## v0.449.0 — 2026-12-22

- 侧栏工作区过滤：过滤后无会话时显示「该工作区内没有会话。再次点击该工作区可清除筛选。」空态（搜索query时不显示）；真机Ctomall截图+再点恢复；ui-smoke16 PASS。

## v0.448.0 — 2026-12-22

- TIFF测试：补16-bit+tiled+Predictor2组合单测（3×2、2×1四块，16-bit差值/边缘0参与），总100→101；仅测试。

## v0.447.0 — 2026-12-22

- 侧栏点击工作区行时同时onWorkspaceSelected→ui.selectWorkspace(name)，使下一次新会话沿用该工作区；再点仅清过滤不清选择；真机log sidebar workspace selected: Ctomall；ui-smoke16 PASS。

## v0.446.0 — 2026-12-22

- 侧栏WorkspaceRow点击不再no-op：按workspace path/cwd（斜杠大小写尾斜杠归一化）本地过滤会话，再点清除；新2条纯函数单测总100；真机Ctomall过滤为空再点恢复+截图；ui-smoke16 PASS。

## v0.445.0 — 2026-12-22

- ODS预览：text:p为空时回退 office:string-value/value/boolean/date/time 属性；显式文本优先；真机592B属性-only ODS显示12.5|显示42|true|fallback string|date|99+截图；ui-smoke16 PASS。

## v0.444.0 — 2026-12-22

- TIFF：支持32-bit IEEE float（SampleFormat3）灰度/RGB/RGBA，0..1 clamp转ARGB；禁float predictor2/palette；新增1条单测（总98）。

## v0.443.0 — 2026-12-22

- 终端纯文本：NFC预组合重音；组合记号/变体选择符/ZWJ等零宽不推进光标；新增2条单测（总97）。复杂ZWJ emoji簇仍未按grapheme处理。

## v0.442.0 — 2026-12-22

- docs/测试：16-bit palette TIFF 手工真机160×96四色截图（tiff-palette16-preview-1080.png）；ui-smoke在更多菜单步骤前等待侧栏「更多」出现，避免加载慢假失败；重跑16 PASS。

## v0.441.0 — 2026-12-22

- docs：第330轮收口同步（CLOSEOUT-300/FINAL-VERIFICATION/FINAL-HANDOFF加最新同步指针，新增DOCS-SYNC-330.md：v0.440.0/code441、95单测、ui-smoke16、v0.411→0.440摘要）；无代码改动。

## v0.440.0 — 2026-12-22

- TIFF：支持16-bit palette（65536色彩表、16-bit索引按字节序）；新增1条单测（总95）。

## v0.439.0 — 2026-12-22

- 模型条目行chevron从no-op改为展开/收起只读详情（模型ID/提供商deepseek-official/启用状态）；真机展开/折叠+截图；ui-smoke16 PASS。

## v0.438.0 — 2026-12-22

- 侧栏顶部导航：「更多」接onMoreClick=账号菜单；滑杆HeaderIcon「视图选项」改显示/隐藏已归档（DESC动态）。真机验证更多菜单与DESC切换；当前无归档行故归档区未验；ui-smoke16 PASS。

## v0.437.0 — 2026-12-22

- 侧边栏头部「添加工作区」不再no-op：Dialog输Host绝对路径→workspaceCreate→refreshWorkspaces→选中；真机注册新工作区8→9、侧栏首行出现、删除清理回8；ui-smoke16 PASS。

## v0.436.0 — 2026-12-22

- 模型提供商卡：高级设置从no-op改为可展开说明（chevron/DESC）与「打开配置文档」复用settings/describe只读Dialog；真机展开/跳转/截图；非可编辑高级设置。

## v0.435.0 — 2026-12-22

- TIFF测试：补tiled+predictor2（每tile行首重置）单测，3×2/2×1共4块重建一致；总93→94，无应用代码变化。

## v0.434.0 — 2026-12-22

- docs：自动化推荐预填RRULE真机点创建成功（schedule/create ok、list=1、卡片已开启），随后删除total=0；无代码改动。

## v0.433.0 — 2026-12-22

- 自动化推荐卡频率：每日/工作日/周X+HH:mm → 下一本地时刻转UTC DTSTART+RRULE，点击预填createEvery=6/rrule；新3条纯函数单测（总93），真机每日简报预填工作日RRULE。

## v0.432.0 — 2026-12-22

- 自动化推荐卡不再是no-op：点击预填新建任务标题/指令并打开Dialog（不自动创建，频率默认保留）；真机EditText验证+截图；ui-smoke16 PASS。

## v0.431.0 — 2026-12-22

- DeepSeek 账号导入：新增 POST account 客户端（client metadata、export/download/progress/outcome、取消disconnect）、errorReason；导入对话框按limits.account显示账号按钮+下载/导出进度。参考Host无登录账号真机仅验 signed-out 中文提示+截图；成功导出未验、无登录UI。

## v0.430.0 — 2026-12-22

- TIFF：支持tiled分块（TileWidth/TileLength/TileOffsets/TileByteCounts），块解压/predictor2/边缘裁剪；新增1条3×2灰度2×1tile单测（总90）。

## v0.429.0 — 2026-12-22

- TIFF：16-bit RGB/RGBA/灰度+alpha高8位输出，predictor2按通道重建；新增2条单测（总89）。

## v0.428.0 — 2026-12-22

- TIFF：16-bit samples1灰度支持水平预测器2（uint16按文件字节序相加mod65536）；新增Deflate+predictor2单测（总87）。

## v0.427.0 — 2026-12-22

- TIFF：新增samples1/BitsPerSample16的灰度（photometric0/1、predictor1），按文件字节序取高8位转ARGB；新增1条单测（总86）。

## v0.426.0 — 2026-12-22

- 终端纯文本：水平Tab跳到8列制表位（按columns截断），不再字面Tab算1列；新增4断言单测（总85）。

## v0.425.0 — 2026-12-22

- 终端：terminalPlainText新增columns/CSI?7h-l自动换行（DECAWM），面板用Host cols；宽字符整字换行；新1条5断言单测（总84）。

## v0.424.0 — 2026-12-22

- TIFF：读取ExtraSamples tag338，关联(premultiplied) alpha去预乘转Android直通ARGB；unassociated保持。新增1条单测（总83）。

## v0.423.0 — 2026-12-22

- Agent预设tab「让Agent帮我创建预设模式」从no-op改为预填草稿并打开新任务Home（不自动发送/不直接改预设）；真机EditText验证提示全文+截图。

## v0.422.0 — 2026-12-22

- docs：TIFF palette 真机补验（Pillow 160×96 modeP/17030B→图片预览成功，截图 tiff-palette-preview-1080.png）；无代码改动。

## v0.421.0 — 2026-12-21

- 终端纯文本：有效UTF-16代理对emoji占两列，光标/覆盖半格修复与\b整对删除；新增1条单测（总82）。

## v0.420.0 — 2026-12-21

- DeepSeek 导入 UI：上传/导入期间显示LinearProgressIndicator进度条（上传小数百分比一位；Host progress n/K），结束后隐藏旧进度文本；真机384MiB截图+9.1% dump；取消后回OK；ui-smoke16。

## v0.419.0 — 2026-12-21

- TIFF：新增 photometric=3 palette ColorMap（tag320）索引映射RGB高8位；1条索引0红/1绿单测（总81）。

## v0.418.0 — 2026-12-21

- TIFF：修复 photometric=0 WhiteIsZero 灰度反相，255-sample 后输出ARGB；新增1条像素单测（总80）。

## v0.417.0 — 2026-12-21

- DeepSeek ZIP导入上传中可取消：busy时左按钮变「取消导入」，返回键/遮罩同取消；importJob.cancel→invokeOnCompletion disconnect唤醒socket，loop ensureActive。真机384MB假ZIP 350ms后返回键→已取消提示且Host槽位释放，随后11B错误正常。

## v0.416.0 — 2026-12-21

- DeepSeek ZIP导入上传字节进度：onUpload节流首块/约每1MiB/末块→UI文本百分比/已发送字节；新UploadProgress.kt+2单测总79；真机log确认11/11字节回调；仍无取消/账号导入。

## v0.415.0 — 2026-12-21

- DeepSeek 导入成功后自动刷新：listSessions→adoptSessionList(保持当前会话)；真机无重启侧栏出现新导入 Imported auto-refresh probe 截图；账号导入/字节进度/取消仍缺。

## v0.414.0 — 2026-12-21

- ODS预览支持 number-rows-repeated：非空行重复、空行重复跳过、每表最多200行（新OdsRowRepeat.kt+2单测，总77）；真机 repeat-once1/row-repeat3/cap-row196 百万空行不膨胀；README修复25处字面反引号n。

## v0.413.0 — 2026-12-21

- 终端纯文本：常见 BMP CJK/全角双宽字符占两列（占位续格），游标/`\b`/CSI G/H/X/P 等在宽字符半格上的覆盖与孤立半格修复；4 条单测，总 75（DshTerminalTextTest16）。仍非完整 VT，emoji/组合字宽/真机 ANSI 未验。

## v0.412.0 — 2026-12-21

- docs：用户解除轮次上限，goal 由 blocked(round-limit) 恢复 active/armed（revision22、maxGoalRounds 2147483647、roundsStarted300）；CLOSEOUT-300/FINAL-VERIFICATION记录可继续，不标complete。无代码改动。

## v0.411.0 — 2026-12-21

- docs：第300/300轮最终收口定稿（CLOSEOUT-300最终轮上限/8pending未完成、FINAL-VERIFICATION最终复验、FINAL-HANDOFF指向最终状态）。无代码改动。

## v0.410.0 — 2026-12-21

- docs：CLOSEOUT-300更新为第299–300轮预览与v0.409.0/code410/run50800843670/sha85e3bac3，goal299，8pending未完成；收口/交接/验收同步。无代码改动。

## v0.409.0 — 2026-12-21

- docs：最终刷新CLOSEOUT-300到最新v0.408.0/code409/run50799771802/sha dee4159a、goal298、8pending未完成；收口/交接/验收同步。无代码改动。

## v0.408.0 — 2026-12-21

- docs：收口/交接/验收同步v0.407.0/code408/run50798693719/sha1031cc43；goal297/300。无代码改动。

## v0.407.0 — 2026-12-21

- docs：收口/交接/验收同步v0.406.0/code407/run50797645884/sha010756c4；goal296/300。无代码改动。

## v0.406.0 — 2026-12-21

- docs：收口/交接/验收同步v0.405.0/code406/run50796803710/sha1a957b47；goal295/300。无代码改动。

## v0.405.0 — 2026-12-21

- docs：收口/交接/验收同步v0.404.0/code405/run50795797760/sha54bca741；goal294/300。无代码改动。

## v0.404.0 — 2026-12-21

- docs：收口/交接/验收同步v0.403.0/code404/run50794768952/shae509a8fa；goal293/300。无代码改动。

## v0.403.0 — 2026-12-21

- docs：收口/交接/验收同步v0.402.0/code403/run50793821026/sha6b5a0090；goal292/300。无代码改动。

## v0.402.0 — 2026-12-21

- docs：收口/交接/验收同步v0.401.0/code402/run50792994550/sha900175ad；goal291/300。无代码改动。

## v0.401.0 — 2026-12-21

- docs：刷新CLOSEOUT-300到当前v0.400.0/code401/run50792033354/sha996082b0与8pending未做；收口/交接/验收同步。无代码改动。

## v0.400.0 — 2026-12-21

- docs：收口/交接/验收同步v0.399.0/code400/run50790865843/shae9ed627b；goal289/300。无代码改动。

## v0.399.0 — 2026-12-21

- docs：收口/交接/验收同步v0.398.0/code399/run50789923035/shab4028160；goal288/300。无代码改动。

## v0.398.0 — 2026-12-21

- docs：收口/交接/验收同步v0.397.0/code398/run50788863373/sha66015feb；goal287/300。无代码改动。

## v0.397.0 — 2026-12-21

- docs：收口/交接/验收同步v0.396.0/code397/run50787748182/sha35f742bd；goal286/300。无代码改动。

## v0.396.0 — 2026-12-21

- docs：收口/交接/验收同步v0.395.0/code396/run50786803786/sha f299e28b；goal285/300。无代码改动。

## v0.395.0 — 2026-12-21

- docs：收口/交接/验收同步v0.394.0/code395/run50785676706/sha11a96fcf、CLOSEOUT-300收口预览；goal284/300。无代码改动。

## v0.394.0 — 2026-12-21

- docs：新增 CLOSEOUT-300 收口预览（当前发布/app变更证据表/8 pending未做项/接手流程）；README入口。无代码改动。

## v0.393.0 — 2026-12-21

- docs：收口/交接/验收同步v0.392.0/code393/run50783738926/sha312c70b1；goal282/300。无代码改动。

## v0.392.0 — 2026-12-21

- docs：收口/交接/验收同步v0.391.0/code392/run50782842889/sha621dbd39；goal281/300。无代码改动。

## v0.391.0 — 2026-12-21

- docs：收口/交接/验收同步v0.390.0/code391/run50781762546/sha82aa0850；goal280/300。无代码改动。

## v0.390.0 — 2026-12-21

- docs：收口/交接/验收同步v0.389.0/code390/run50781003392/sha c7739973；goal279/300。无代码改动。

## v0.389.0 — 2026-12-21

- docs：收口/交接/验收同步v0.388.0/code389/run50780042289/sha29457417；goal278/300。无代码改动。

## v0.388.0 — 2026-12-21

- docs：收口/交接/验收同步v0.387.0/code388/run50778947648/sha dc69986e；goal277/300。无代码改动。

## v0.387.0 — 2026-12-21

- docs：收口/交接/验收同步v0.386.0/code387/run50777832338/sha bf3a02bf；goal276/300。无代码改动。

## v0.386.0 — 2026-12-21

- docs：收口/交接/验收同步v0.385.0/code386/run50776849336/sha8e5540ef；goal275/300。无代码改动。

## v0.385.0 — 2026-12-21

- docs：收口/交接/验收同步v0.384.0/code385/run50775724372/sha787405fb；goal274/300。无代码改动。

## v0.384.0 — 2026-12-21

- docs：收口/交接/验收同步v0.383.0/code384/run50774697279/sha1ca9130e；goal273/300。无代码改动。

## v0.383.0 — 2026-12-21

- docs：收口/交接/验收同步v0.382.0/code383/run50773909084/sha2b616b22及FINAL-HANDOFF快照；goal272/300。无代码改动。

## v0.382.0 — 2026-12-21

- docs：新增 FINAL-HANDOFF-2026-12-21 交接快照（当前发布/debug/单测/UI证据、v0.368导入限制、环境与发布流程、8pending下一步）；README入口。无代码改动。

## v0.381.0 — 2026-12-21

- docs：收口/交接/验收同步v0.380.0/code381/run50771765207/shaef3eefbf；goal270/300。无代码改动。

## v0.380.0 — 2026-12-21

- docs：收口/交接/验收同步v0.379.0/code380/run50770841398/sha a978c523；goal269/300。无代码改动。

## v0.379.0 — 2026-12-21

- docs：收口/交接/验收同步v0.378.0/code379/run50769850482/sha06d97243；goal268/300。无代码改动。

## v0.378.0 — 2026-12-21

- docs：收口/交接/验收同步v0.377.0/code378/run50769026466/sha80893d77；goal267/300。无代码改动。

## v0.377.0 — 2026-12-21

- docs：收口/交接/验收同步v0.376.0/code377/run50767258357/sha aecf36c5（Maven429 rerun成功）；goal266/300。无代码改动。

## v0.376.0 — 2026-12-21

- docs：收口/交接/验收同步v0.375.0/code376/run50766307977/sha9be3dd16；goal265/300。无代码改动。

## v0.375.0 — 2026-12-21

- docs：收口/交接/验收同步v0.374.0/code375/run50765267456/sha436c537c；goal264/300。无代码改动。

## v0.374.0 — 2026-12-21

- docs：收口/交接/验收同步v0.373.0/code374/run50764384386/sha8a99cad9、FINAL-VERIFICATION刷新；goal263/300。无代码改动。

## v0.373.0 — 2026-12-21

- docs：刷新FINAL-VERIFICATION到第261–262轮（已安装0.367-debug/code368、UI smoke16、71单测、QA-370、v0.368 ZIP导入证据、8pending）；README v0.373.0。无代码改动。

## v0.372.0 — 2026-12-21

- docs：收口/交接/验收同步v0.371.0/code372/run50762555160/sha4d4bd27c、QA-370公开APK校验；goal261/300。无代码改动。

## v0.371.0 — 2026-12-21

- docs：新增 QA-370 独立下载校验 v0.370.0 公开APK（size11,886,770、SHA256 c3ada832…、aapt2 code371/0.370.0、apksigner证书一致）；未在emulator重装release包。无代码改动。

## v0.370.0 — 2026-12-21

- docs：收口/交接/验收同步v0.369.0/code370/run50760505985/sha8aab84a4；goal259/300。无代码改动。

## v0.369.0 — 2026-12-21

- docs：收口/交接/验收同步v0.368.0/code369/run50759637637/sha775bd176、ZIP导入真机成功/UI smoke16；gap-settings注明ZIP上传已做、账号导入等未做；goal258/300。无代码改动。

## v0.368.0 — 2026-12-21

- 设置→通用→数据管理「导入 DeepSeek 会话」实现ZIP上传导入：limits/workspace baseline/SAF文件选择/流式Cookie POST/NDJSON progress与outcome；真机假ZIP错误+合法756B导出成功导入并显示会话（截图+侧栏+聊天）；账号导入/取消/自动刷新未做；71单测/UI smoke16。

## v0.367.0 — 2026-12-21

- docs：收口/交接/验收同步v0.366.0/code367/run50756546903/sha61165b07；goal256/300。无代码改动。

## v0.366.0 — 2026-12-21

- docs：收口/交接/验收同步v0.365.0/code366/run50755754646/sha d9235ccd；goal255/300。无代码改动。

## v0.365.0 — 2026-12-21

- docs：收口/交接/验收同步v0.364.0/code365/run50754868978/sha2764a385、v0.363真实版本显示真机/v0.364 ui-smoke16 PASS；goal254/300。无代码改动。

## v0.364.0 — 2026-12-21

- 回归：安装 v0.363-debug/code364 重跑 ui-smoke→16 PASS行/exit0（真实版本Display后）；71单测/lint/build。无代码改动。

## v0.363.0 — 2026-12-21

- 设置「版本与更新」从硬编码0.3.0-rc.4改为BuildConfig真实VERSION_NAME/VERSION_CODE；真机dump v0.362.0-debug（363）+截图；71单测。

## v0.362.0 — 2026-12-21

- docs：收口/交接/验收同步v0.361.0/code362/run50751617675/sha f94e49a2、CHECKPOINT-250；goal251/300。无代码改动。

## v0.361.0 — 2026-12-21

- docs：新增 CHECKPOINT-250 检查点（8pending不标完成、71单测/terminal12、v0.356 debug ui-smoke16 PASS、TIFF/ODS/设置/插件/取消修复证据、余下流程）。无代码改动。

## v0.360.0 — 2026-12-21

- docs：收口/交接/验收同步v0.359.0/code360/run50749954366/sha b93bd1cd、QA-358校验；goal249/300。无代码改动。

## v0.359.0 — 2026-12-21

- docs：新增 QA-358 独立下载校验 v0.358.0 公开APK（size11,870,390、SHA256 49243daa…、aapt2 code359/0.358.0、apksigner有效）；未在emulator重装签名包。无代码改动。

## v0.358.0 — 2026-12-21

- docs：收口/交接/验收同步v0.357.0/code358/run50748331038/sha36b4c373、v0.356加提供商→只读配置Dialog真机/v0.357 UI冒烟16 PASS；goal247/300。无代码改动。

## v0.357.0 — 2026-12-21

- 回归：安装 v0.356-debug/code357 重跑 ui-smoke→16 PASS行/exit0（添加提供商→只读配置Dialog后）；71单测/lint/build。无代码改动。

## v0.356.0 — 2026-12-21

- 「添加模型提供商」从no-op改为打开既有只读 settings/describe 配置文件Dialog（首屏可见 providers:{}）；真机验证+截图。不是可编辑添加向导；71单测。

## v0.355.0 — 2026-12-21

- docs：收口/交接/验收同步v0.354.0/code355/run50744685711/sha911d3d1d；goal244/300。无代码改动。

## v0.354.0 — 2026-12-21

- docs：收口/交接/验收同步v0.353.0/code354/run50744027806/sha ca288a9c、v0.352插件说明Dialog真机/v0.353 UI冒烟16 PASS；goal243/300。无代码改动。

## v0.353.0 — 2026-12-21

- 回归：安装 v0.352-debug/code353 重跑 ui-smoke→16 PASS行/exit0（插件说明Dialog后）；71单测/lint/build。无代码改动。

## v0.352.0 — 2026-12-21

- 插件页「?插件说明」从no-op改为Dialog，说明本机插件/插件包/安装选项/刷新；真机验证+截图plugin-help-dialog-1080.png。71单测。

## v0.351.0 — 2026-12-21

- docs：收口/交接/验收同步v0.350.0/code351/run50741311473/sha e2f504d9、v0.347预设说明/v0.349模型折叠/两次UI冒烟；goal240/300。无代码改动。

## v0.350.0 — 2026-12-21

- 回归：安装 v0.349-debug/code350 重跑 ui-smoke→16 PASS行/exit0（模型折叠后）；71单测/lint/build。无代码改动。

## v0.349.0 — 2026-12-21

- 设置→模型→DeepSeek API的「模型」标题可折叠：隐藏模型行/删除/添加按钮，chevron旋转；真机折叠/展开验证+截图。仅本地状态，不改模型数据；71单测。

## v0.348.0 — 2026-12-21

- 回归：安装 v0.347-debug/code348 重跑 ui-smoke→16 PASS行/exit0（预设说明Dialog后）；71单测/lint/build。无代码改动。

## v0.347.0 — 2026-12-21

- Agent 预设卡的「模式说明」「如何使用」从no-op改为Dialog：显示预设description/id/当前默认状态与点选卡的行为；真机验证两步+截图。71单测。

## v0.346.0 — 2026-12-21

- docs：收口/交接/验收同步v0.345.0/code346/run50736618500/sha9500dfa7；goal235/300。无代码改动。

## v0.345.0 — 2026-12-21

- docs：收口/交接/验收同步v0.344.0/code345/run50735835396/sha65bf2057、v0.343 TIFF orientation真机+71单测/v0.344 UI冒烟16 PASS；goal234/300。无代码改动。

## v0.344.0 — 2026-12-21

- 回归：安装 v0.343-debug/code344 重跑 ui-smoke→16 PASS行/exit0（TIFF orientation后）；71单测/lint/build。无代码改动。

## v0.343.0 — 2026-12-21

- TIFF Orientation tag274 1..8（镜像/旋转/转置/transverse，5..8换宽高）；2x2 orientation6 fixture→71单测；真机160×96 tag6→96×160+截图；缺JPEG/CMYK/tiled/多页。

## v0.342.0 — 2026-12-21

- docs：收口/交接/验收同步v0.341.0/code342/run50733073279/sha f50b71d8、v0.338滚动区/v0.340 S/T/L/M（70单测）/两次UI冒烟16 PASS；goal231/300。无代码改动。

## v0.341.0 — 2026-12-21

- 回归：安装 v0.340-debug/code341 重跑 ui-smoke→16 PASS行/exit0（S/T/L/M后）；70单测/lint/build。无代码改动。

## v0.340.0 — 2026-12-21

- 终端 CSI S/T滚屏、L/M插删行，基于滚动区域；DshTerminalTextTest新增1→70单测；未真机验；仍缺宽字符/VT。

## v0.339.0 — 2026-12-21

- 回归：安装 v0.338-debug/code339 重跑 ui-smoke→16 PASS行/exit0（scroll region后）；69单测/lint/build。无代码改动。

## v0.338.0 — 2026-12-21

- 终端 CSI r滚动区域：scrollTop/scrollBottom，LF到底部区域内上滚；alt screen保存恢复滚动区；DshTerminalTextTest新增1→69单测；缺L/M/S/T/宽字符。

## v0.337.0 — 2026-12-21

- docs：收口/交接/验收同步v0.336.0/code337/run50728955102/sha768c5462、v0.333 alt screen/v0.335 ODS span/两次UI冒烟回归；goal226/300。无代码改动。

## v0.336.0 — 2026-12-21

- 回归：安装 v0.335-debug/code336 重跑 ui-smoke→16 PASS行/exit0（ODS span处理）；68单测/lint/build。无代码改动。

## v0.335.0 — 2026-12-21

- ODS number-columns-spanned/covered-cell：span保留值+空槽，跳过covered-table-cell重复；真机odsmerge.ods显示merged |  | after/next+截图；不渲染合并视觉；68单测。

## v0.334.0 — 2026-12-21

- 回归：安装 v0.333-debug/code334 重跑 ui-smoke→16 PASS行/exit0（alternate screen后）；68单测/lint/build。无代码改动。

## v0.333.0 — 2026-12-21

- 终端 DEC ?1049/?1047/?47 alternate screen缓冲：进入保存/切空屏，退出恢复主屏光标；DshTerminalTextTest新增1→68单测；未真机验；仍缺滚屏区域/宽字符/VT。

## v0.332.0 — 2026-12-21

- docs：收口/交接/验收同步v0.331.0/code332/run50724854815/sha c57af7f9、v0.330终端编辑控制67单测/v0.331 UI冒烟16 PASS；goal221/300。无代码改动。

## v0.331.0 — 2026-12-21

- 回归：安装 v0.330-debug/code331 重跑 ui-smoke→16 PASS行/exit0（编辑控制后）；67单测/lint/build。无代码改动。

## v0.330.0 — 2026-12-21

- 终端 CSI X/P/@字符编辑、s/u保存恢复光标、d绝对行；DshTerminalTextTest新增1→67单测；未真机验；仍缺宽字符/滚屏/alternate buffer/VT。

## v0.329.0 — 2026-12-21

- docs：收口/交接/验收同步v0.328.0/code329/run50722676759/sha86d4f095；记录取消异常误报修复89处guard、CANCEL-BUGFIX、66单测和ui-smoke16 PASS；静态审计85catch+4onFailure全守卫。无代码改动。

## v0.328.0 — 2026-12-21

- 修复用户截图「加载会话失败：The coroutine scope left the composition」：协程取消的 CancellationException 不再被 catch(Throwable)/onFailure 当网络错误；ChatScreen 30处 + 其余主源码59处 = 89处 rethrow；正常失败提示不变；66单测、ui-smoke16 PASS。未现场重放用户大历史竞态。

## v0.327.0 — 2026-12-21

- docs：收口/交接/验收同步v0.326.0/code327/run50720539470/sha04f45888、LZW真机+66单测+UI冒烟16 PASS；goal217/300。无代码改动。

## v0.326.0 — 2026-12-21

- 回归：安装 v0.325-debug/code326 重跑 ui-smoke→16 PASS行/exit0（TIFF LZW新增后）；66单测/lint/build。无代码改动。

## v0.325.0 — 2026-12-21

- TIFF LZW(compression5) 解压：MSB-first9–12位、CLEAR/EOI、early change；Pillow fixture单测→66单测；真机160×96 tifflzw.tif 预览成功+截图；PackBits仍仅单测；JPEG/CMYK/tiled/多页缺。

## v0.324.0 — 2026-12-21

- docs：收口/交接/验收同步v0.323.0/code324/run50717821851/sha001558b7、v0.320 CSI J/v0.322行列光标与两次UI冒烟回归；goal214/300。无代码改动。

## v0.323.0 — 2026-12-21

- 回归：安装 v0.322-debug/code323 重跑 ui-smoke→16 PASS行/UI-SMOKE PASSED exit0（2D cursor重写后）；65单测/lint/build。无代码改动。

## v0.322.0 — 2026-12-21

- 终端纯文本改行列缓冲：支持 CSI A/B/E/F/H/f 上下/行列定位；已有 J/K/G/C/D/CR/BS 保持；DshTerminalTextTest新增1→65单测；未真机验；仍缺滚屏区域/宽字符/alternate buffer/VT。

## v0.321.0 — 2026-12-21

- 回归：安装 v0.320-debug/code321 重跑 ui-smoke→16 PASS行/UI-SMOKE PASSED exit0（CSI J改动后）；64单测/lint/build。无代码改动。

## v0.320.0 — 2026-12-21

- 终端 CSI J：0J清游标到当前行尾、1J清已输出及前缀、2J/3J清屏回0（线性输出近似）；DshTerminalTextTest新增1→64单测；未真机验；仍缺宽字/上下移动/VT。

## v0.319.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.318.0/code319/run50713641000/sha1319122b、终端CR/CSI与两次UI冒烟回归；goal209/300。无代码改动。

## v0.318.0 — 2026-12-21

- 回归：安装 v0.317.0-debug/code318 重跑 ui-smoke→16 PASS行/UI-SMOKE PASSED exit0（CSI cursor 改动后）；63单测/lint/build。无代码改动。

## v0.317.0 — 2026-12-21

- 终端纯文本加 cursor 行缓冲：支持 ANSI CSI K/1K/2K 清行与 G/C/D 水平光标移动；\r回列0原位覆盖；DshTerminalTextTest新增1→63单测；未真机验ANSI；仍缺宽字符/J清屏/上下移动/VT。

## v0.316.0 — 2026-12-21

- 回归：安装 v0.315.0-debug/code316 重跑 ui-smoke →16 PASS行/UI-SMOKE PASSED exit0（CR行缓冲改动后）；62单测/lint/build。无代码改动。

## v0.315.0 — 2026-12-21

- 终端纯文本：\r 回车清空当前行后覆盖，CRLF/多CR+LF仍换行；DshTerminalTextTest新增1并更新旧期望→62单测；仍无ANSI清行/宽字符/完整VT模型；未真机验CR。

## v0.314.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.313.0/code314/run50709467928/sha aee8a5b1、ODS重复列真机证据；goal204/300。无代码改动。

## v0.313.0 — 2026-12-21

- ODS 重复空列 number-columns-repeated（cap64）；真机 odsrepeat.ods 显示 alpha |  |  | beta+截图；61单测。无合并span/样式/公式。

## v0.312.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.311.0/code312/run50708031121/sha22e35bd6、goal202/300 rev19；记录只读快捷键Dialog。无代码改动。

## v0.311.0 — 2026-12-21

- 设置「编辑快捷键」打开只读「快捷键与输入操作」Dialog（聊天发送/终端keybar/粘滞Ctrl/提交/插件安装说明+限制），真机验证+截图；明确不是可编辑快捷键。61单测。

## v0.310.0 — 2026-12-21

- docs：最后第200轮同步最新 v0.309.0/code310/run50700641827/sha1c15bbd2；goal200/200、8pending不complete。无代码改动。

## v0.309.0 — 2026-12-21

- docs：收口/交接/验收/CLOSEOUT-200同步 v0.308.0/code309/run50700003680/sha83223394；goal199/200。无代码改动。

## v0.308.0 — 2026-12-21

- docs：新增 QA-307 独立下载校验 v0.307.0 公开APK（size11,854,006、SHA256 4dc1074c…、aapt2 code308/0.307.0、apksigner有效）；未在emulator重装签名包。无代码改动。

## v0.307.0 — 2026-12-21

- docs：收口/交接/验收/CLOSEOUT-200同步 v0.306.0/code307/run50698559361/sha192da13b；goal197/200。无代码改动。

## v0.306.0 — 2026-12-21

- docs：新增 CLOSEOUT-200 收口快照（8 pending不标complete、最新v0.305、61单测、ui-smoke16 PASS、TIFF/ODS真机、QA295/302、max200）。无代码改动。

## v0.305.0 — 2026-12-21

- docs：收口/交接/验收/STATUS-200同步 v0.304.0/code305/run50697346633/sha a869194f；goal195/200。无代码改动。

## v0.304.0 — 2026-12-21

- docs：收口/交接/验收/STATUS-200同步 v0.303.0/code304/run50696812827/sha bd361298；goal194/200。无代码改动。

## v0.303.0 — 2026-12-21

- docs：新增 QA-302 独立下载校验 v0.302.0 公开APK（size11,854,002、SHA256 91947b27…、aapt2 code303/0.302.0、apksigner有效）；未在emulator重装签名包。无代码改动。

## v0.302.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.301.0/code302/run50695716587/sha d87649e4；goal192/200。无代码改动。

## v0.301.0 — 2026-12-21

- docs：新增 STATUS-200 最短接手快照（最新v0.300、61单测、ui-smoke16 PASS、ODS/readOnly文案/TIFF压缩、QA-295、8 pending、环境流程）。无代码改动。

## v0.300.0 — 2026-12-21

- docs：FINAL-VERIFICATION 刷新（安装0.294 debug/code295、第188轮ui-smoke16 PASS、61单测、QA-295、TIFF/ODS真机、goal190/200）。无代码改动。

## v0.299.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.298.0/code299/run50693978314/sha0eedb745；goal189/200。无代码改动。

## v0.298.0 — 2026-12-21

- 回归：已安装 v0.294 debug 重跑 ui-smoke → 16 PASS行 / UI-SMOKE PASSED exit0；61单测/lint/build。无代码改动。

## v0.297.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.296.0/code297/run50692496586/sha0d2f4479；goal187/200；无代码改动。

## v0.296.0 — 2026-12-21

- docs：新增 QA-295 独立下载校验 v0.295.0 公开APK（size11,854,006、SHA256 6540a936…、aapt2 code296/0.295.0、apksigner有效）；未在emulator重装签名包。无代码改动。

## v0.295.0 — 2026-12-21

- 证据：真机验证 Deflate TIFF（160×96/1112B compression8）预览成功 + tiff-deflate-preview-1080.png；无app代码改动；PackBits仅单测。

## v0.294.0 — 2026-12-21

- TIFF 加 Deflate(8/32946)+PackBits(32773) 解压和 Predictor2 水平差分；TiffCompressionTest 2→61单测；未真机压缩TIFF；LZW/JPEG/CMYK/tiled/多页仍不支持。

## v0.293.0 — 2026-12-21

- 插件只读原因文案：management-required→只读·需管理权限、unaddressable→只读·不可寻址、unknown→只读；PluginReadOnlyLabelTest 2→59单测；host readOnly=0未真机触发。

## v0.292.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.291.0/code292/run50689478456/sha01c8d193、goal182/200 max200；无代码改动。

## v0.291.0 — 2026-12-21

- ODS 预览：按行解析单元格、同行以「 | 」分隔、换行保留行，工作表标题；真机 odsprobe.ods 两行验证+截图。无新单测(57)，未跑完整ui-smoke。

## v0.290.0 — 2026-12-21

- docs：最终第180轮同步最新 v0.289.0/code290/run50660396540/sha285f4cc7；goal180/180、8 pending 不标complete；无代码改动。

## v0.289.0 — 2026-12-21

- docs：新增 QA-288 独立下载校验 v0.288.0 公开APK（size 11,854,002、SHA256 b3c12cff…、aapt2 code289/0.288.0、apksigner有效）。无代码改动。

## v0.288.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.287.0/code288/run50659262514/sha44876a33；goal 178/180。无代码改动。

## v0.287.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.286.0/code287/run50658566698/sha19c256f7；goal 177/180。无代码改动。

## v0.286.0 — 2026-12-21

- docs：收口/交接/验收同步 v0.285.0/code286/run50657918068/sha85c84c4b；goal 176/180。无代码改动。

## v0.285.0 — 2026-12-21

- docs：收口/交接/验收同步最新 v0.284.0/code285/run50657354513/sha08a2e214；goal 175/180。无代码改动。

## v0.284.0 — 2026-12-21

- docs：同步收口/交接/验收到 v0.283.0/code284，修正版本/tag/运行记录字段，补57单测、16 PASS行、goal174/180。无代码改动。

## v0.283.0 — 2026-12-21

- docs：STATUS-180/CLOSEOUT-180 同步第173轮、最新 v0.282.0/code283/run50656056766/sha63a81e77、goal 173/180。无代码改动。

## v0.282.0 — 2026-12-21

- docs：新增 CLOSEOUT-180 收口快照（8 pending不标complete、161–171真进展、57单测、16PASS行、v0.281 latest）。无代码改动。

## v0.281.0 — 2026-12-21

- docs：新增 STATUS-180 最短接手快照（v0.280、57单测、161–170新进展、TIFF真机、环境坑、8 pending）。无代码改动。

## v0.280.0 — 2026-12-21

- docs：新增 QA-279 独立下载校验 v0.279.0 公开 APK（size 11,854,006、SHA256 f21f4347…、aapt2 code280/name0.279.0、apksigner有效）；未在emulator重装签名包。无代码改动。

## v0.279.0 — 2026-12-21

- docs：安装 v0.278 debug → UI冒烟16 PASS行 exit0；收口/交接/验收/FINAL-VERIFICATION 同步 v0.278.0/code279/run50653314875/sha220e705f、57单测；补 TIFF真机与退格。无代码改动。

## v0.278.0 — 2026-12-21

- 终端 terminalPlainText 处理退格 \b（删前一可见字符，不跨行/空行）；DshTerminalTextTest加1→57单测；仍无宽字符/光标覆盖/VT模型；未真机验证退格。

## v0.277.0 — 2026-12-21

- 证据：生成160×96未压缩TIFF放host workspace，真机右侧文件搜索打开→图片预览desc+46220字节·160×96+截图tiff-preview-1080.png成功；已删probe重启。无app代码改动。

## v0.276.0 — 2026-12-21

- 文件预览基线 TIFF：FilePreviewKind tif/tiff→Image；TiffDecoder 未压缩 8-bit chunky 灰度/RGB little/big endian strips→ARGB；BitmapFactory失败fallback；TiffDecoderTest → 56单测。未真机TIFF预览；压缩/CMYK等未做。

## v0.275.0 — 2026-12-21

- docs：复启后 161–164 进展同步（v0.271 readOnly、v0.272 Registry、v0.273 终端键、v0.274 approvedBuilds、54单测、goal 165/180 max180）；最新 v0.2740/code275 run50650374167。无代码改动。

## v0.274.0 — 2026-12-21

- 插件 approvedBuilds 可选输入（逗号/换行解析去重，54单测）；fresh emulator 真机3个EditText+normal截图更新；fresh boot 后两次ui-smoke偶发超时第三次16 PASS行 exit0。未触发真实pendingBuilds；极端dark/35未重截。

## v0.273.0 — 2026-12-20

- 终端快捷键栏扩展：Home/End/PgUp/PgDn/Ins/Del/Shift+Tab、Ctrl+方向4键、Ctrl+Space、F1–F12，提取 terminalKeySequences 并新增单测（52单测）；真机滑到新键并点 Home，logcat Home sent seq=3；UI冒烟 PASSED16行。宽字符/光标覆盖仍未做。

## v0.272.0 — 2026-12-20

- 插件安装对话框加可选 Registry 输入（空则省略 options.registry；verticalScroll）；更新 normal/极端截图。ui-smoke trajectory 步骤加 waitForDump 防偶发 miss，重跑 UI-SMOKE PASSED（16 PASS行）。未用非空 registry 实装验证、未做 approvedBuilds。

## v0.271.0 — 2026-12-20

- 插件只读支持：DshPluginInfo/pluginInventoryList 解析 readOnlyReason；RealPluginRow 显示「只读」+「锁」并禁用开关（management-required/unaddressable）。参考 host readOnly=0 未触发只读 UI，普通行与 UI 冒烟 16 PASS行回归；docs/PLUGIN-READONLY.md。

## v0.270.0 — 2026-12-20

- docs：最终第160轮收口同步 v0.269.0/code270（run50638743375, sha29cc002c…, size11,854,006）；更新 CLOSEOUT-160/STATUS-160/FINAL-VERIFICATION/ACCEPTANCE/HANDOFF；goal active 160/160、8 pending 不标 complete。无代码改动。

## v0.269.0 — 2026-12-20

- 验证：停参考 host 让 app 显示真实加载失败+点此重试 → 重启 host → 点击重试约2s恢复真实 OK 会话（模型/统计正常，无 SampleChat 假数据）；事后 ui-smoke 再 16 PASS 行 exit0（重建终端）。更新 STARTUP-FIX/CLOSEOUT-160/STATUS-160。无代码改动。

## v0.268.0 — 2026-12-20

- docs：CLOSEOUT-160/STATUS-160 同步至第158轮、最新 v0.267.0/code268（run50637051615, sha8f04c919…）与 goal 158/160；README 同步。无代码改动。

## v0.267.0 — 2026-12-20

- docs：ACCEPTANCE/HANDOFF 同步 v0.266.0/code267（run50636464537, sha a6be596a…）并补 QA-265/第153轮复验/STATUS-160/CLOSEOUT-160 索引。无代码改动。

## v0.266.0 — 2026-12-20

- docs：新增 QA-265 公开 APK 独立下载校验：v0.265.0，size 11,854,006，SHA256 ae5db51f… 与 manifest 一致，aapt2 code266/version0.265.0/targetSdk36/label DSH Web Native，apksigner cert 有效。无代码改动。

## v0.265.0 — 2026-12-20

- docs：新增 CLOSEOUT-160 收口快照（结论未完成/8 pending、121–155 真进展、51单测、UI冒烟16 PASS行、v0.260启动修复+动画/图标、交接入口）；README/STATUS-160 加入口。无代码改动。

## v0.264.0 — 2026-12-20

- docs：新增 STATUS-160 最短接手快照（v0.263.0/code264、51单测、UI冒烟16 PASS行、v0.260启动修复、8 pending/环境坑/上限提示）；README 加入口。无代码改动。

## v0.263.0 — 2026-12-20

- docs：FINAL-VERIFICATION 刷新第153/160轮（安装 v0.262.0-debug/263、ui-smoke 16 PASS行 exit0、git clean、51单测）；ACCEPTANCE/HANDOFF/README 同步 v0.262.0/code263（run50632809868, sha eb2f5aa6…）；无代码改动。

## v0.262.0 — 2026-12-20

- UI 冒烟新增启动假数据负向回归：chat 冷启动不含 任务已停止/第一版范围/待继续的目标/2轮64步/7.6M tok/请选择模型；新增 waitForDump 等待 chat OK(8s)/plugins 插件包(10s)，16 PASS 输出行全 PASS。tools/docs only。

## v0.261.0 — 2026-12-20

- docs：ACCEPTANCE/HANDOFF/README 同步 v0.260.0/code261（run 50630511702, sha95aba0c1…, size11,854,002）：启动假停止修复、51 单测、启动动画/图标/系统 splash、UI冒烟14 PASS。无代码改动。

## v0.260.0 — 2026-12-20

- 修复启动假停止：生产初值改 ChatUiState.startup()（空 timeline/标题/目标，Loading），session/list 成功用 adoptSessionList 清旧 SampleChat；失败显示加载失败+重试；GoalBar/StatsDock 不再渲染设计稿假目标/假统计；catalog 加载后自动选首个模型（真机 DeepSeek-V4.1-Flash）。新增 DSH 启动动画（渐变标/光环/标题/进度条/fade，约2.35s）+ adaptive/legacy launcher icon + Android12 splash theme。51单测、lint/build；真机正常/离线验证 + UI smoke 14 PASS（等待5500ms）。docs/STARTUP-FIX.md。

## v0.259.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.258.0/code259（run 50627410344, sha 61750649…, size 11,776,906）：saveExact、双选项小屏1.3dark、UI冒烟14 PASS 回归。无代码改动。

## v0.258.0 — 2026-12-20

- 回归：saveExact 双选项改动后重跑 tools/ui-smoke.mjs → 14 PASS / UI-SMOKE PASSED exit0（终端新 cmd.exe 路径/ files __pycache__ / read-image-preview 全过）。无代码改动。

## v0.257.0 — 2026-12-20

- 验收：小屏360×640dp + 1.3字号 + dark 下双选项安装对话框（安装后启用：是 / 保存精确版本：否）：覆盖 dark/35，dump 框体完整无裁切；恢复 font1.0/wm/density/night 确认。无代码改动。

## v0.256.0 — 2026-12-20

- 插件安装对话框加「保存精确版本：是/否」saveExact 选项：pluginInstallBundle(spec, enabled, saveExact=false) options 同时传 enabled/saveExact；真机 toggle 否→是，plugin-install-dialog-1080.png 更新；docs/PLUGIN-INSTALL-DIALOG.md 追加。未验 saveExact 真实持久化和极端字号第二选项。

## v0.255.0 — 2026-12-20

- docs：README「仍未完成」插件项修正为真实验证状态：v0.252.0 本地 dshprobe install/remove 已成功，仍缺 requestId 进度/取消、registry/approvedBuilds/saveExact UI、本地文件选择器、readOnlyReason。无代码改动。

## v0.254.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.253.0/code254（run 50623623203, sha 187513b2…）：pnpm 注入、dshprobe 成功安装移除、UI 冒烟 14 PASS、host 终端/cwd 适配。无代码改动。

## v0.253.0 — 2026-12-20

- UI 冒烟适配 host 重启：terminals 步骤不再固定 tap(e432 已消失)，改为按 dump 找 cmd.exe 中心或 `新建终端` 创建；断言 Microsoft Windows/Ctrl+C/关闭终端标签；同时修正参考 host wrapper cwd 为 default-workspace（避免 files __pycache__ 失败）；重跑 14 PASS。仅 tools/docs，无 app 代码改动。

## v0.252.0 — 2026-12-20

- 插件安装/移除成功闭环真机验证：本地 dshprobe bundle（dsh.bundle.patch + cordis.patch.yml []）installBundle → applied/changed true/installed1（log Done476ms）；点移除→确认→removeBundle applied（Done639ms）→installed0。截图 plugin-remove-confirm-1080.png；清理 profile 恢复原状；docs/PLUGIN-INSTALL-REMOVE-SUCCESS.md。仍缺进度取消/高级选项/文件选择器等。

## v0.251.0 — 2026-12-20

- docs：PLUGIN-INSTALL-PROBE.md 追加 app.asar installBundle result schema 调查：package declares no bundle→回滚并 not-bundle；成功会有 bundle/version/pendingBuilds，error.code 枚举；解释 lodash/left-pad exit0仍失败。仍无成功安装。无代码改动。

## v0.250.0 — 2026-12-20

- 参考 host 重起为 PATH 含 pnpm 11.25.0；真实 installBundle 探查：lodash/left-pad exit0 但 host error.code=not-bundle，官方 dsh-headless 与 dsh 0.3.0-rc.4 不兼容；首装 cold pnpm 13s 超过旧 15s→ app SocketTimeoutException。DshApiClient rpc 可传 readTimeoutMs（install/remove 用 60s），日志 take1200 看 error.code；仍无成功安装。清理 profile node_modules/probe dirs。docs/PLUGIN-INSTALL-PROBE.md。

## v0.249.0 — 2026-12-20

- docs：新增 CLOSEOUT-140.md（第140上限收口：目标仍未全部达成、不标 complete；复启后 installBundle/启用选项/失败判定/removeBundle、read_image 预览、UI冒烟14 PASS；8 pending 保留）；ACCEPTANCE/README 链接。无代码改动。

## v0.248.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF/STATUS-140 同步 v0.247.0/code248（run 50603105991, sha e86c3523…, size 11,776,906）。无代码改动。

## v0.247.0 — 2026-12-20

- docs：新增 STATUS-140.md 最短接手快照（最新 v0.246.0/code247、质量门 48单测/14 PASS/dark35/QA-240、复启新功能、8 pending、host 缺 pnpm 与 OK 会话 read_image fixture 注意点）。无代码改动。

## v0.246.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.245.0/code246（run 50601850235, sha cba0a0e2…）与最终复验刷新（UI 冒烟 14 PASS、emulator 恢复、git v0.244.0 clean）。无代码改动。

## v0.245.0 — 2026-12-20

- 收口前复验刷新 FINAL-VERIFICATION.md：重跑 UI 冒烟 14 PASS（含 read-image-preview）/ emulator 状态 / git v0.244.0 clean / 48单测 / dark35 / 8 pending 仍 active。无代码改动。

## v0.244.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.243.0/code244（run 50600347984, sha 723cb224…）与 UI 冒烟 bounds 加固 / 第14项 read-image-preview → 14 PASS。无代码改动。

## v0.243.0 — 2026-12-20

- UI 冒烟新增第14项 read-image-preview：restart→`4 项 ›` bounds tap→等3s→dialog 内 swipe 两次→assert read_image/工具图片/结果；重跑 14 PASS / UI-SMOKE PASSED exit0；UI-SMOKE.md / README / ACCEPTANCE-SUMMARY 更新。

## v0.242.0 — 2026-12-20

- 加固 tools/ui-smoke.mjs：read_image 测试让会话变长后旧固定坐标点不到摘要导致 2 项 FAIL；新增 boundsOfText(xml,text)（转义文本 + bounds 中心），第10段按 dump 找 `2 项 ›` 与 `复制` 中心点击；重跑 13 PASS / UI-SMOKE PASSED exit0；docs/UI-SMOKE.md 记录。

## v0.241.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.240.0/code241（run 50597567686, sha 7f673ae7…, size 11,776,906）：安装启用选项、removeBundle 未实测、QA-240、极端对话框复测。无代码改动。

## v0.240.0 — 2026-12-20

- 验收：小屏360×640dp + 1.3字号 + dark 下更新后的安装对话框（带「安装后启用：是」勾选行）：覆盖 dark/35，dump 安装插件包@[72,379][279,440] / 安装后启用@[124,738][371,791] / 取消 / 安装，无裁切；恢复 font1.0/wm/density/night 确认。无代码改动。

## v0.239.0 — 2026-12-20

- 发布产物 QA（docs-only）：下载 v0.238.0 APK → SHA256 5c5a43ac… / 11,776,906 bytes 与 manifest 一致；apksigner CN=DSH Web Native（SHA-256 dbcdeaef…）；aapt2 versionCode 239 versionName 0.238.0 minSdk26 target36；docs/QA-240.md。

## v0.238.0 — 2026-12-20

- 插件页 removeBundle API + 移除确认框：pluginRemoveBundle(name)；bundle.removable 时行内「移除」→ Dialog 确认 → removeBundle（失败/成功判定 + reload）；真机确认参考 host 无 removable bundle（无移除匹配），故未真机实测；docs/PLUGIN-REMOVE.md。

## v0.237.0 — 2026-12-20

- 插件安装对话框加「安装后启用：是/否」选项：pluginInstallBundle(spec, enabled=true) options {enabled}；addEnabled 状态每次打开重置；真机 tap 勾选行 是→否→是，plugin-install-dialog-1080.png 覆盖更新；docs/PLUGIN-INSTALL-DIALOG.md 追加。

## v0.236.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.235.0/code236（run 50593855410, sha 73f7b519…, size 11,776,906）、read_image 图片预览、小屏1.3dark 安装对话框、dark35；无代码改动。

## v0.235.0 — 2026-12-20

- read_image 工具结果图片预览：DshImageAttachment + 解析 tool/result image part；DshApiClient.sessionReadAttachment 调 session/attachment（request 包裹 {sessionId,attachment}）；ToolDetailsDialog 内 ToolImagePreview BitmapFactory decode + Image（≤220dp，加载/失败文案）；真机 log `session/attachment ok: image/png bytes=26437 decoded=true` + dump 工具图片 @[183,1273][897,1851] + read-image-preview.png；docs/READ_IMAGE-PREVIEW.md。

## v0.234.0 — 2026-12-20

- docs：READ_IMAGE-RESEARCH.md：从参考 host 会话 zstd 记录确认 read_image 结果是 text part + image part{attachment:{attachmentId sha256:…,mediaType,bytes,width,height,name}}，不是 base64；现 contentText 丢弃 image part，无图像预览；调查 attachment 取 bytes 路径。无代码改动。

## v0.233.0 — 2026-12-20

- 验收：小屏360×640dp + 1.3字号 + dark 下 PluginInstallDialog（dark/35-plugin-install-dialog-small-1.3.png）：标题/说明/取消/安装/placeholder 完整可读，无裁切；恢复 1.0/wm/density/night 确认；ACCEPT-DARK-THEME dark 35 PNG。无代码改动。

## v0.232.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.231.0/code232（run 50590695661, sha 5f29557f…）、恢复 max140、installBundle 对话框/失败路径进展（仍缺成功安装/removeBundle）。无代码改动。

## v0.231.0 — 2026-12-20

- 插件安装失败路径真机验证：无效 spec 实际调用返回 application=failed/exitCode1（host 缺 pnpm）；修正结果判定不再把 failed 当成功，dialog 保留并显示 `安装失败（install / failed / exit 1）`；plugin-install-error-1080.png；仍无成功安装证据。

## v0.230.0 — 2026-12-20

- 插件页：新增 DshApiClient.pluginInstallBundle(spec)（pluginManager/installBundle {spec, options:{}}）；PluginsHeader onAdd 接线 + 下拉按钮，PluginInstallDialog（包名/本地路径输入、取消/安装、busy）；空输入提示、安装动作调用 API 并刷新；真机验证 dialog/空输入校验/取消（未实际安装成功，未改参考 host）；docs/PLUGIN-INSTALL-DIALOG.md。

## v0.229.0 — 2026-12-20

- docs：新增 CLOSEOUT-120.md：120 轮上限收口快照，目标未全部达成、8 pending 保留；汇总 48 单测/UI冒烟13/dark34 屏/复启后修复与发布证据；ACCEPTANCE-SUMMARY 链接。无代码改动。

## v0.228.0 — 2026-12-20

- docs：HANDOFF 同步至 v0.227.0/code228（run 50580024459, sha 8637a374…），记录最终复验/小屏修复/dark34/48单测。无代码改动。

## v0.227.0 — 2026-12-20

- docs：新增 FINAL-VERIFICATION.md：最终重跑 UI 冒烟 13 PASS、模拟器状态 font1.0/1080x2400/420/night no、git 干净、v0.226.0 tag、48 单测/lint/build；目标仍未全部达成。无代码改动。

## v0.226.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY 同步 v0.225.0/code226（run 50578754961, sha 3f02825a…）与 v0.224.0 APK 独立校验（QA-228）。无代码改动。

## v0.225.0 — 2026-12-20

- 发布产物 QA（docs-only）：下载 v0.224.0 APK → SHA256 d5504637… / 11,760,522 bytes 与 manifest 一致；apksigner CN=DSH Web Native（SHA-256 dbcdeaef…）；aapt2 versionCode 225 versionName 0.224.0 minSdk26 target36；docs/QA-228.md。

## v0.224.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY/HANDOFF 同步 v0.223.0/code224（run 50577769484, sha dfcd2c0a…）、48 单测、dark 34 屏、v0.216-0.223 小屏1.3 布局修复。无代码改动。

## v0.223.0 — 2026-12-20

- 修复小屏+1.3 composer 发送按钮被挤出：ChatScreen ComposerCard 底 Row Spacer(weight1f)+ModelTrigger → Box(weight1f, CenterEnd){ModelTrigger}；真机 dump 修复前无发送消息 → 修复后 发送消息 @[610,606][642,638] + 模型 [244,596][554,649]；dark/33 dialog 与 dark/34 keyboard 截图；docs/COMPOSER-SEND-BUTTON-EXTREME.md；普通字号 UI 冒烟 13 PASS。

## v0.222.0 — 2026-12-20

- 验收：小屏360×640dp + 1.3字号 + dark 再 1 屏 terminal：32-terminal-small-1.3.png（终端标题/正文折行/Ctrl@[40,1129]/Esc@[146,1129]/输入占位；键条右边需横滑）；恢复 font1.0/wm/density/night 确认；dark 32 PNG；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.221.0 — 2026-12-20

- 验收：小屏360×640dp + 1.3字号 + dark 再 1 屏 files：31-files-small-1.3.png（文件 tab/关闭/新建/路径 ellipsis/刷新/搜索/列表可读，无新问题）；恢复 font1.0/wm/density/night 确认；dark 31 PNG；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.220.0 — 2026-12-20

- 验收：小屏360×640dp + 1.3字号 + dark 再 1 屏 right-sidebar：30-right-sidebar-small-1.3.png（开始/工作区文件/新建终端/继续已有终端2/chips/卡片完整可读）；恢复 font1.0/wm/density/night 确认；dark 30 PNG；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.219.0 — 2026-12-20

- 修复小屏+1.3 automation 筛选条「全部」裁切：AutomationContent 筛选 Row 加 fillMaxWidth().horizontalScroll(rememberScrollState()).heightIn(min=28.dp)，chip height→heightIn；真机初始全部 @[597,264][662,324] 宽65完整，覆盖 dark/28，另截 dark/29 横滚后；docs/AUTOMATION-FILTER-SCROLL.md。

## v0.218.0 — 2026-12-20

- 修复小屏+1.3 plugins header 副标题裁切：PluginsHeader Box `height(80.dp)` → `heightIn(min = 80.dp)`（import heightIn）；真机旧副标题高27→53 @[40,229][373,282]，本机插件 y452→478，dark/27-plugins-small-1.3.png 覆盖后完整；docs/PLUGINS-HEADER-HEIGHT.md。

## v0.217.0 — 2026-12-20

- 回归：settings tabs widthIn 修复后重跑 tools/ui-smoke.mjs → 13 PASS / UI-SMOKE PASSED exit0；无代码改动。

## v0.216.0 — 2026-12-20

- 修复小屏+1.3 settings tabs 裁切：SettingsTabStrip tab Box `.width(tab.width)` → `.widthIn(min = tab.width)`（Row 已 horizontalScroll）；真机小屏1.3dark 横滑后 Agent 预设 @[272,130][462,190] 宽190dp 完整 + 远程连接；截图 dark/26-settings-small-1.3-tabs-scrolled.png，覆盖重截 dark/25；docs/SETTINGS-TABS-WIDTH.md。

## v0.215.0 — 2026-12-20

- 验收：360×640dp + 1.3 字号 + dark 再 1 屏 settings：dark/25-settings-small-1.3.png（设置/打开配置文件/通用设置/模型/Agent预设 tabs、外观三选、语言中文）；Agent预设 tab 右缘裁切；恢复 1.0/wm/density/night 并确认；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.214.0 — 2026-12-20

- docs：HANDOFF/ACCEPTANCE-SUMMARY 同步 v0.213.0/code214（run 50571634151, sha e8651c53…）、48 单测、Ctrl 失焦与非字母控制键（Ctrl+Space 真机）。无代码改动。

## v0.213.0 — 2026-12-20

- 终端 Ctrl 粘滞修饰支持非字母控制键：terminalCtrlCharacter（A–Z + space/@ NUL、[ ESC、\ 28、]29、^30、_31、?127）+ terminalCtrlKeyName；onValueChange 改用 helper 并支持纯空格提交；新 TerminalCtrlKeyTest → 48 单测；真机 Ctrl → input space → log `ctrl modifier key Ctrl+Space sent seq=1 chars`；docs/TERMINAL-CTRL-NONLETTER.md。

## v0.212.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY 同步 v0.211.0/code212、v0.210 Ctrl 失焦取消（真机收起右栏）、v0.211 正常速度 1 中间帧 255→196→126；gap-terminal 未完成项更新；README 版本。无代码改动。

## v0.211.0 — 2026-12-20

- 动效：正常速度（animator scale1）录屏 360×800 捕到侧栏开启 1 个中间帧：亮度 0–23 255 → 24 196 → 25–32 126（33帧/2.52s/12.32fps，v0.210-motion-open-normal-360x800.mp4）；保存 open-023/024/025.png；证正常速度也非瞬切，但仅1中间帧不能量时长/easing；docs/MOTION-OPEN-NORMAL.md。

## v0.210.0 — 2026-12-20

- 终端 Ctrl 粘滞修饰增加输入框失焦取消：BasicTextField modifier onFocusChanged，!isFocused && ctrlArmed → disarm + log `ctrl modifier lost focus armed=false`；真机 Ctrl armed=true → 收起右侧边栏 → lost focus armed=false；文档 TERMINAL-CTRL-MODIFIER-BLUR.md。

## v0.209.0 — 2026-12-20

- docs：新增 CLOSEOUT-100.md 第 100/100 轮收口：明确目标未全部达成；当前 v0.208.0/code209、47 单测、UI 冒烟 13 PASS、QA-208、8 pending、继续接手入口。无代码改动。

## v0.208.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY 同步最近发布 v0.207.0/code208（run 50545066174，sha d084cdc6…）；补 204-210 docs-only 收口说明。无代码改动。

## v0.207.0 — 2026-12-20

- docs：HANDOFF-2026-12-20.md 头部/发布现状同步到 v0.206.0/code207（run 50544631002，sha edf594b1…）与 v0.204 APK QA；204-210 docs-only 收口说明；无代码改动。

## v0.206.0 — 2026-12-20

- docs：ACCEPTANCE-SUMMARY.md 同步最近发布 v0.205.0/code206（run 50544145308, sha f7d2fafa…）与 v0.204.0 APK 独立校验（QA-208：sha/size/证书 DN/aapt2 包版本）。docs-only。

## v0.205.0 — 2026-12-20

- 发布产物 QA（docs-only）：下载 v0.204.0 APK（.tmp/qa-02040.apk）→ SHA256 66e4a554… / 11,760,522 bytes 与 update.json 一致；apksigner 证书 DN CN=DSH Web Native（SHA-256 dbcdeaef…）；aapt2 package dev.dsh.webnative versionCode 205 versionName 0.204.0；docs/QA-208.md。

## v0.204.0 — 2026-12-20

- 最终回归（docs-only）：重跑 tools/ui-smoke.mjs → 13 PASS / UI-SMOKE PASSED exit0；读回 font_scale 1.0、1080x2400、420、Night mode: no；47 单测 + build/lint 通过。无代码改动。

## v0.203.0 — 2026-12-20

- docs：重写 README「仍未完成」长行，按当前实际列剩余 gaps（settings/files/terminal/plugins/tools/错误态+无障碍+其它页小屏1.3dark），并标注已做 dark24、UI 冒烟13 PASS、5x 开启37帧、badge/pretty/复制；旧 STATUS-137 标较旧、指向 ACCEPTANCE-SUMMARY/HANDOFF。无代码改动。

## v0.202.0 — 2026-12-20

- 新增 docs/ACCEPTANCE-SUMMARY.md 验收总览：明确目标未全部达成；质量门/已实现概览/8 个 pending/下一步建议；README 加链接。docs-only。

## v0.201.0 — 2026-12-20

- 交接快照刷新（docs-only）：HANDOFF-2026-12-20.md 同步最新 v0.200.0/code201、47 单测、182-203 进展（工具详情 badge/pretty/复制、UI 冒烟 13 PASS、深色 24 屏、5x 开启动画 37 帧）、小屏坐标与待办；无代码改动。

## v0.200.0 — 2026-12-20

- 验收：360×640dp + 1.3 字号 + dark 极端组合 2 屏：23-chat-small-1.3.png（摘要/底部统计/composer 占位 ellipsis 截断但无重叠）、24-sidebar-small-1.3.png（放大商标/新会话/插件/自动化任务可读）；恢复 font1.0/wm/density/night 并确认；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.199.0 — 2026-12-20

- 验收：360×640dp 小屏 + dark 再 2 屏：21-tool-details-small-360x640.png（dialog：工具调用详情/复制/关闭/搜索/读取 badge）、22-chat-keyboard-small-360x640.png（composer 点开深色 Gboard，EditText 上移）；恢复 wm/density/night；ACCEPT-DARK-THEME.md 更新（小屏 dark 10 屏）。无代码改动。

## v0.198.0 — 2026-12-20

- 验收：360×640dp 小屏 + dark 再 3 屏：18-right-sidebar-small-360x640.png（开始/工作区文件/新建终端/继续已有终端2）、19-files-small-360x640.png（文件标题/路径/刷新搜索）、20-terminal-small-360x640.png（终端/Windows 正文/键条）；恢复 wm/density/night 并确认；ACCEPT-DARK-THEME.md 更新（小屏 dark 8 屏）。无代码改动。

## v0.197.0 — 2026-12-20

- 验收：360×640dp 小屏 + dark 再 2 屏：16-automation-small-360x640.png（自动化任务/新建/已开启/已暂停）、17-settings-small-360x640.png（设置/打开配置文件/通用设置/模型 tabs）；恢复 wm/density/night 并确认；ACCEPT-DARK-THEME.md 更新（小屏 dark 5 屏）。无代码改动。

## v0.196.0 — 2026-12-20

- 验收：360×640dp 小屏 + dark 再 1 屏 plugins：dark/15-plugins-small-360x640.png（720×1280，标题/搜索占位/本机239·已启用208·未启用31/插件包29·2·0/多 bundle 卡开关）；恢复 wm/density/night 并确认；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.195.0 — 2026-12-20

- 验收：360×640dp 小屏 + dark 2 屏：13-chat-small-360x640.png（720×1280）与 14-sidebar-small-360x640.png；wm 720x1280/density320 + night yes，恢复 wm size reset/density reset/night no 并确认；ACCEPT-DARK-THEME.md 更新。无代码改动。

## v0.194.0 — 2026-12-20

- UI 冒烟再加对话摘要 dialog + 复制：重启→摘要(500,1560)→断言 工具调用详情/2 项/搜索/读取/复制/关闭→点 755,660→断言 已复制；本轮 13 个 PASS → UI-SMOKE PASSED；UI-SMOKE.md 更新。

## v0.193.0 — 2026-12-20

- ToolDetailsDialog 加「复制」全部详情：toolDetailsAsText（name/参数 pretty/结果或错误输出/失败）→ LocalClipboardManager.setText；按钮 复制→已复制；47 单测（+toolDetailsAsText 测试）；真机 dump 复制 @[706,601][809,722] → 点后 已复制 @[682,601][809,722]，截图 chat-v159-tool-details-copy-all.png；docs/TOOL-COPY-ALL.md。

## v0.192.0 — 2026-12-20

- UI 冒烟脚本再加轨迹工具详情 dialog：重启 → 轨迹 tab(230,160) → tap(60,685) → 断言 工具调用详情/读取/复制/关闭；本轮 10 个 PASS → UI-SMOKE PASSED；docs/UI-SMOKE.md 更新。

## v0.191.0 — 2026-12-20

- 动效：5x animator_duration_scale 录屏抓到开启动画中间帧（v0.191-motion-open5x-360x800.mp4，360×800 450,110 bytes）→ 49–85 帧 11 个亮度值 253→170→…→126（PTS 49=2.7506 → 85=3.7044，约0.954s）→ 证明侧栏滑入+scrim渐现；保存 9 张 motion-open5x/open-*.png；docs/MOTION-OPEN5X.md；已恢复 animator scale 1。5x 放慢不能推断正常 300ms/easing。

## v0.190.0 — 2026-12-20

- UI 冒烟脚本扩到 8 入口 9 PASS：追加 files（文件/__pycache__/搜索文件）与 terminal（终端/Microsoft Windows/Ctrl+C/关闭终端标签）；本轮 UI-SMOKE PASSED exit0；UI-SMOKE.md 更新。

## v0.189.0 — 2026-12-20

- UI 冒烟脚本扩到 6 屏：tools/ui-smoke.mjs 追加 plugins（本机插件/插件包/已启用）、more-menu→settings（设置/通用设置/模型/Agent 预设/语言）、automation（自动化任务/新建/已开启/已暂停）；7 个 PASS → UI-SMOKE PASSED；docs/UI-SMOKE.md 更新。

## v0.188.0 — 2026-12-20

- 新增 tools/ui-smoke.mjs UI 冒烟自动化：Node + adb + uiautomator dump 断言 chat（对话/轨迹/OK）、左栏（插件/自动化任务/新会话/工作区）、右栏开始页（工作区文件/新建终端/更多工具）；运行 PASS ×3 → UI-SMOKE PASSED exit 0；docs/UI-SMOKE.md。

## v0.187.0 — 2026-12-20

- 新增交接快照 docs/HANDOFF-2026-12-20.md：最新发布 v0.186.0、环境与 emulator 状态、常用 UI 坐标/输入坑/验收配方、已完成清单与 8 个 pending 缺口、发布流程及 Maven 429 重试提示；README 当前状态与 HANDOFF 链接更新。无代码改动。

## v0.186.0 — 2026-12-20

- 验收：1.3 字号 + 深色组合 2 屏 → docs/reference/android-screens/dark/11-chat-1.3.png（聊天字号放大：摘要/已完成14秒/hello attachment 代码块；composer 占位截断）、12-sidebar-1.3.png（侧栏 1.3 深色、标题 ellipsis）；恢复 font_scale 1.0 + night no 并确认；更新 ACCEPT-DARK-THEME.md。无代码改动。

## v0.185.0 — 2026-12-20

- 错误态验收尝试（未触发）：airplane-mode enable / svc wifi disable 均未切断 emulator→host 10.0.2.2；重启后仍显示 OK 对话与完整历史，无错误提示。已恢复 airplane disable/wifi enable 并确认 app 连接正常（10 轮 12 步 221.2K tok）。记录 ACCEPT-ERROR-PROBE.md；错误态缺口保持 pending；无代码改动。

## v0.184.0 — 2026-12-20

- ToolDetailsDialog 参数 JSON 多行缩进：internal prettyToolArguments 纯 Kotlin 扫描器（字符串/转义/括号深度；非法回退 raw）；ToolCallDetailCard 参数 Text 改用 pretty；新增 pretty 测试 → 46 单测；真机从 已搜索代码，已读取文件等 / 2 项 打开 dialog：glob {"pattern":"**/upload-probe.txt"} 三行，read file_path 缩进；截图 chat-v158-tool-details-pretty-args.png。

## v0.183.0 — 2026-12-20

- 验收补验：从 对话 摘要真正打开 ToolDetailsDialog（测试 session 发 read 请求 → 已搜索代码，已读取文件等 / 2 项 → 点开）：glob 卡「搜索」badge、read 卡「读取」badge、参数/结果/展开均可见；截图 chat-v157-tool-details-dialog-types.png。补上 182 轮未验证的 UI 路径；无代码改动。

## v0.182.0 — 2026-12-20

- 验收：系统深色再 2 屏 → docs/reference/android-screens/dark/09-trajectory-detail.png（轨迹 工具调用详情 dialog：深色面板、读取 badge、read 详情）、10-chat-keyboard.png（深色聊天 + 深色 Gboard，composer 上移未挡）；night no 恢复；dark 累计 10 屏；更新 ACCEPT-DARK-THEME.md。无代码改动。

## v0.181.0 — 2026-12-20

- 验收：系统深色主题再 2 屏 → docs/reference/android-screens/dark/07-terminal.png（终端正文/标题/键条深色）、08-settings.png（左栏 更多→设置；通用设置 tabs/语言中文/外观三选/字号 14px 等）。dark 累计 8 屏；ACCEPT-DARK-THEME.md 更新；无代码改动。

## v0.180.0 — 2026-12-20

- 轨迹 tab 工具详情（TrajectoryDetailDialog）加类型 badge + diff 高亮：标题后 toolTypeLabel(entry.text.substringBefore(' ')) → 读取 badge；正文 diff-like 时 diffHighlighted；真机 轨迹 → 工具调用 y667 → dialog 出现「读取 @[488,690][537,724]」+ 原 工具: read/Call ID/参数/结果；截图 chat-v156-tool-detail-type-badge.png；45 单测。

## v0.179.0 — 2026-12-20

- 工具调用详情类型化：toolTypeLabel 给工具名加 编辑/终端/图片/搜索/读取 badge；looksLikeDiff + diffHighlighted 对 diff 结果行高亮（@@ accent、+ 绿、- error）；新 ToolDetailFormattingTest（标签/判定/3 span）→ 45 单测。注：真机未成功打开该 dialog（轨迹 tab 的是另一个详情框），本轮 UI 无截图验证。

## v0.178.0 — 2026-12-20

- 验收：系统深色主题再 3 屏（第 181 轮）→ docs/reference/android-screens/dark/04-automation.png、05-right-sidebar.png、06-files.png：自动化、右栏开始页（全部2/运行中1/已结束1、exited/running 两张卡）、文件列表在 dark 下正常；cmd uimode night no 恢复。更新 ACCEPT-DARK-THEME.md。无代码改动。

## v0.177.0 — 2026-12-20

- 终端 Ctrl 修饰键 5 秒自动取消：TerminalPanel LaunchedEffect(ctrlArmed) → armed 时 delay(5000) 后 disarm + log `ctrl modifier timeout armed=false`；真机点 Ctrl armed=true → 约 5.04s 后 timeout armed=false → label 回 Ctrl；文档 TERMINAL-CTRL-MODIFIER-TIMEOUT.md。

## v0.176.0 — 2026-12-20

- 终端 Ctrl 粘滞修饰：TerminalPanel ctrlArmed + 键条最前 Ctrl/Ctrl• 按钮（log armed）；输入框 onValueChange 在 armed 时取新增文本首字母 A–Z → control code 1–26 → writeText，记 `ctrl modifier key Ctrl+X sent seq=1 chars`，并清 armed/丢弃新增文本；真机 attach e432167d → 点 Ctrl → input text probe+space → log Ctrl+P，label 回 Ctrl；再点 Ctrl（键盘弹出 y1412）→ Ctrl• 截图 chat-v155-terminal-ctrl-modifier.png → disarm false。

## v0.175.0 — 2026-12-20

- 终端键条再补 Ctrl+B/F/H/J/K/N/P/Y（\u0002/\u0006/\u0008/\u000a/\u000b/\u000e/\u0010/\u0019）；真机 attach running e432167d → 横滑键条 → dump Ctrl+F/H/J/K/N/P/Y → 点 (64/226/550/713,2232) → log key Ctrl+F/H/K/N sent seq=1 chars；截图 chat-v154-terminal-more-ctrl-keys-2.png。

## v0.174.0 — 2026-12-20

- 终端键条再补 Ctrl+A/E/U/W（\u0001/\u0005/\u0015/\u0017）；真机新建终端 e432167d → dump Esc/Tab/Ctrl+C/Ctrl+A/Ctrl+E/Ctrl+U/Ctrl+W → 点 (507/670/831/998,2232) → log key Ctrl+A/E/U/W sent seq=1 chars；截图 chat-v153-terminal-more-ctrl-keys.png。

## v0.173.0 — 2026-12-20

- 插件页搜索/过滤：pluginQuery + 38dp BasicTextField（占位 搜索插件 / 插件包）；title/description/moduleName/entryId 小写包含过滤 enabled/disabled，bundles 按 name/description；summary 加「匹配 N 项」；query 变重置 limit；真机输入 session → 匹配 21 项 / 插件包 5 项（dsh-headless、sdk-minimal、session-titles、session-search 等）；截图 chat-v152-plugins-search.png。

## v0.172.0 — 2026-12-20

- 插件页刷新按钮：refreshKey state 让两个 LaunchedEffect(connection, refreshKey) 重跑；PluginsHeader(onRefresh) 的刷新图标 clickable 接到 onRefresh → log refresh requested key=1 → 再拉 pluginInventory/list（239/208）+ listBundles（29/2/0）；真机点 774,242 后日志/UI 验证；截图 chat-v151-plugins-refresh.png。

## v0.171.0 — 2026-12-20

- 文件预览 OpenDocument：FilePreviewKind.Odf + ODF_EXTENSIONS odt/ods/odp + ZipInputStream 读 content.xml → XmlPullParser（p/h depth + TEXT 事件，支持嵌套 text:span）→「OpenDocument · 提取文本（段落）」；真机 369B ODT → log bytes=369 chars=37 → UI ODT 标题/Hello DSH ODT!/第二段 带 span 的文本。；截图 chat-v150-odt-preview.png；44 单测（report.pages 仍 Binary + Odf 断言）。

## v0.170.0 — 2026-12-20

- 验收：系统深色主题 3 屏走查（chat / sidebar 抽屉 / plugins 真实数据）→ docs/reference/android-screens/dark/01-chat.png、02-sidebar.png、03-plugins.png；无白块/崩，之后 cmd uimode night no 恢复浅色。文档 ACCEPT-DARK-THEME.md。无代码改动（TIFF 原生解码尝试失败已回滚）。

## v0.169.0 — 2026-12-20

- 文件预览 XLSX：FilePreviewKind.Xlsx + ZipInputStream 收 sharedStrings + worksheets/sheetN → XmlPullParser 解析 si/t、row/c/v（t=s 查 sharedStrings，inlineStr）→ " | " 拼列、换行分行、每表 200 行、`—— 工作表 sheetN ——`；「Excel 工作簿 · 提取文本（每表前 200 行）」；真机 974B 2-sheet xlsx → log sheets=2 rows=4 chars=85 → UI sheet1 Hello DSH XLSX!/姓名 | 分数/Alice | 42 + sheet2 Second sheet 文本；截图 chat-v149-xlsx-preview.png；44 单测（report.ods 仍 Binary + xlsx 断言）。

## v0.168.0 — 2026-12-20

- 文件预览 PPTX：FilePreviewKind.Pptx + 读 ppt/slides/slideN.xml → XmlPullParser 抽 a:t/tab/br/p → 「—— 幻灯片 N ——」+ 文本；「PowerPoint 文档 · 提取文本」；真机 748B 2 页 PPTX → log slides=2 chars=85 → UI Hello DSH PPTX!/第一页第二段/第二张幻灯片 Slide 2 text.；截图 chat-v148-pptx-preview.png；44 单测（追加 pptx kind 断言）。

## v0.167.0 — 2026-12-20

- 文件预览 DOCX：FilePreviewKind.Docx + readBytes → ZipInputStream 找 word/document.xml → XmlPullParser 提 w:t/tab/br/p；「Word 文档 · 提取文本」+ 文本；真机 390B docx → log preview ok bytes=390 chars=43 → UI 三段 Hello DSH DOCX!/第二段/Third line；截图 chat-v147-docx-preview.png；单测更新 report.xlsx 仍 Binary + 新增 pdf/docx kind 测试（44 条）。

## v0.166.0 — 2026-12-20

- 文件预览 PDF：FilePreviewKind.Pdf + PdfRenderer 前 10 页渲染（readBytes → cache 临时文件 → 1.5× 白底 ImageBitmap，逐页 Image + "PDF N 页 · 显示前 M 页 · bytes 字节"）；真机 589B 一页 PDF「Hello DSH PDF!」→ log pages=1 rendered=1 → DESC PDF 第 1 页 → 截图可见正文；截图 chat-v146-pdf-preview.png。

## v0.165.0 — 2026-12-20

- 文件多标签：WorkspaceFilesPanel fileTabs + openFileTab；WorkspaceFilePreview 头部加 34dp 横向 tab 行（basename、active 高亮、× 关闭）；关闭 active 自动切最后剩余或回列表；真机 _fix_oglocale.py → 返回 → _inspect2.py → 两 tab 同屏 → 切第一 tab（标题回 fix）→ 关第一 tab 自动留 inspect → 关最后回列表；截图 chat-v145-file-tabs.png。

## v0.164.0 — 2026-12-20

- 插件包开关：DshApiClient.pluginSetBundleEnabled（pluginManager/setBundleEnabled {name,enabled}）→ 重新拉 listBundles + inventory 并提示；bundle 行末尾 36×20 开关；真机 inspector-profile 开关 → enabled=true changed=true application=applied warnings=0、插件包 已启用 2→3；再点 → false applied → 2 并回 未启用 · 可选；截图 chat-v144-plugin-bundle-toggle.png。

## v0.163.0 — 2026-12-20

- 插件包清单：DshApiClient.pluginListBundles（pluginManager/listBundles）→ 29 项（已启用 2、已安装 0）；插件页 summary「插件包 29 项 · 已启用 2 · 已安装 0」+ RealPluginBundleRow（包/name/desc/状态）+ 显示更多插件包 +20；真机 log count=29 enabled=2 installed=0，点 274,2037 后见第 9 项 voice-input；截图 chat-v143-plugin-bundles.png。

## v0.162.0 — 2026-12-20

- 插件开关：DshApiClient.pluginSetEnabled（pluginManager/setPluginEnabled {id,enabled}）→ 重新拉 pluginInventory/list 刷新；每行 36×20 开关（pending …）；真机点 插件管理工具 开关 → log enabled=true changed=true application=applied warnings=0、enabled 208→209、UI 未启用（30）；CDP 改回并重启确认 208/31；截图 chat-v142-plugins-toggle.png。

## v0.161.0 — 2026-12-20

- 插件页真实清单：DshApiClient.pluginInventoryList（pluginInventory/list）→ 239 条（enabled 208 / 未启用 31），中文 meta.title/description；已启用/未启用两段真实条目 + fiberPhase + 显示更多（+40）；真机 log entries=239 enabled=208 managementAvailable=true、UI 条目标题与「显示更多（还有 196 项）」→ 展开校验；截图 chat-v141-plugins-inventory.png。

## v0.160.0 — 2026-12-20

- Composer 图片附件：DshInlineImage + sessionPrompt/commandsExecute inlineImages → {type:"image",mediaType,data,name}；picker 按 MIME 分流（png/jpeg/webp/gif inline）；pendingImages 行「图片 name png N B ×」；真机 PNG 26437B → V4-Pro 报 MODEL_DOES_NOT_SUPPORT_IMAGES（pending 保留）→ 切 DeepSeek-V4.1-Flash → session/prompt ok images=1 → 模型回复；截图 chat-v140-image-attachment.png。

## v0.159.0 — 2026-12-20

- Composer draft 高亮：MentionHighlightTransformation（VisualTransformation + SpanStyle accent）正则匹配会话 mention `@[…](dsh-session:…)`、`@path` 文件 mention、`/command`；两个 16sp draft 输入框都应用；真机 @Weftrix 截屏呈蓝色 accent；截图 chat-v139-composer-mention-highlight.png。

## v0.158.0 — 2026-12-20

- Composer 发送 / 指令：DshApiClient.commandsExecute（commands/execute agentId/line/submittedAttachments）；onSend 对以 / 开头的文本先走命令，成功 → Toast result.text + log DshCommands + refresh，不再当普通 prompt；真机 /goal → kind=success cmd-acbded50-2 text=No goal is currently set. + Usage，无 session/prompt。

## v0.157.0 — 2026-12-20

- Composer「+」菜单：Dialog「添加附件或指令」→ 添加附件（系统选择器）/ 插入 @ 提及 / 插入 / 指令；真机三项分别拉起 mention picker（files=20 sessions=21）、slash picker（6 指令）、DocumentsUI；Back 取消。

## v0.156.0 — 2026-12-20

- Composer 附件上传：新 fileUploadBase64（fileUploads/upload base64 → receiptId）+ sessionPrompt 支持 {type:"file",receiptId}；「+」改开系统文件选择器 + PendingUploadsRow（附件名/字节/×）；空文本可仅附件发送；真机 upload-probe.txt 21B → upload ok → 发送 attachments=1 → 模型回复「收到文件 upload-probe.txt」；截图 chat-v138-attachment-upload.png。

## v0.155.0 — 2026-12-19

- 右侧开始页接入 terminal/watch 流：新 DshTerminalWatchClient（/api/remote.mux endpoint terminal/watch payload {sessionId}），item 帧 → 重拉 terminal/list；真机不碰 UI，CDP terminal/create → refresh count=2 全部2/运行中1/已结束1 两张卡；terminal/close → refresh count=1。

## v0.154.0 — 2026-12-19

- 终端列表退出码 + 筛选：DshTerminalInfo.exitCode 解析；开始页 全部 / 运行中 / 已结束 计数 chips，过滤显示 + 空态文案；卡片副标题显示「exitCode 9009」；真机退出终端后 全部1 运行中0 已结束1 → 已结束卡显示 exited · 9a9e50e5 · 退出码 9009；截图 chat-v137-terminal-exit-filter.png。

## v0.153.0 — 2026-12-19

- 终端键条新增 Ctrl+D / Ctrl+Z / Ctrl+L / Ctrl+R（序列 \u0004/\u001a/\u000c/\u0012）；真机 dump 可见 7 个 Ctrl 键，点 Ctrl+L/Ctrl+D → log key … sent seq=1 chars + ack；截图 chat-v136-terminal-ctrl-keys.png。

## v0.152.0 — 2026-12-19

- 自动化新建更多频率：之后（after_seconds）/ 定点（at ISO 含时区）/ RRULE（DTSTART+RRULE）；第二行 chips + 各自输入框与默认值；真机创建 AF TEST（after 600）、ATTESTED（at → 15:27:01Z）、RR TEST（rrule 两行、09:00Z）三卡同屏；CDP 全删回空。

## v0.151.0 — 2026-12-19

- 自动化交付历史：deliveredAt 由原始 ISO UTC 改为本地 yyyy/M/d HH:mm:ss（15:18:33Z → 23:18:33 +8）；记录卡可点击 → selectSession(targetSessionId) 跳目标会话；真机点记录后 log + UI 切到 Chat。

## v0.150.0 — 2026-12-19

- 自动化交付历史「加载更早的交付记录」：schedule/history before=最旧 messageId → 追加更早记录/显示「没有更早的记录了」；真机 MoreProbe records=1 → 点加载更多 → log added=0 total=1 → 结束文案；截图 chat-v134-automation-history-more.png。

## v0.149.0 — 2026-12-19

- 全功能清单逐项走查 ACCEPT-FEATURE-152：8 组逐项对账（工程发布/Chat/会话工作区/设置/右栏文件终端/自动化/插件轨迹/动效多尺寸），标 ✅🟡⬜🚫 并引用专项文档；结论如实列出剩余缺口。docs-only。

## v0.148.0 — 2026-12-19

- 自动化新建 自定义 Cron 频率：频率第 4 chip「自定义」→ Cron 表达式输入（分 时 日 月 周）+ 时区 → timing cron；全角 ＊ 归一化；真机 0 9 * * * UTC 创建成功，CDP list expression/timeZone/scheduledAt 核对。
- 修 schedule/list 摘要解析：daily/weekly/cron 字段是顶层（time/timeZone/weekdays/expression）→ 卡片现在显示 `cron 0 9 * * * (UTC)` / `每天 09:00:00 (UTC)`。

## v0.147.0 — 2026-12-19

- 自动化新建任务时区选择：daily/weekly 的 time_zone 可选 上海/东京/UTC；真机 TZ TEST / 123 选 UTC → schedule/create ok tz=UTC → schedule/list timeZone UTC；截图 chat-v132-automation-timezone.png。

## v0.146.0 — 2026-12-19

- 自动化新建任务「目标会话」：新会话（默认）/ 当前会话 → target {kind:"session",sessionId}；真机 create ok target=session-57eb… + schedule/list target/involvedSessionIds 验证，自动刷新删除回空；截图 chat-v131-automation-target.png。

## v0.145.0 — 2026-12-19

- 自动化任务页 10 秒轮询自动刷新：第二个 LaunchedEffect 循环 scheduleList，列表变动才写 tasks + log auto-refresh；真机 CDP 建/删 AutoRefreshProbe 不碰界面 → auto-refresh total=1/total=0 且卡片出现/清空。

## v0.144.0 — 2026-12-19

- 自动化任务交付历史：详情 dialog 加「历史」→ schedule/history {request:{id,limit}} → 「交付历史」Dialog（deliveredAt/prompt/targetSessionId/messageId、保留 30 天 / 200 条）；真机 HistProbe records=1 → 显示 → 删除回空；详情 5 按钮 padding 12→8 修「关闭」换行裁切。

## v0.143.0 — 2026-12-19

- 360×640dp + font_scale 1.3 组合验收补齐 5 张：设置→模型 / Agent预设 / 远程连接、右侧边栏文件 / 终端（small-font130/06–10）；观察记录（API key 占位单行截短、终端 → 键需横滚）；恢复默认配置并记录 docs-only。

## v0.142.0 — 2026-12-19

- 多尺寸/大字号验收第三轮：360×640dp + font_scale 1.3 组合抽 5 页（chat/sidebar/settings 通用/automation/plugins）→ 无崩溃，纪录 5 张截图 small-font130/；已恢复默认 1080×2400@420dpi + font_scale 1.0。docs-only。

## v0.141.0 — 2026-12-19

- Composer `/` 指令选择器：输入 /（或全角 ／）→ commands/list {agentId} → 6 条指令卡片（/compact /export /feedback /goal /permission /plan）→ 点击插入 "/name "；真机 KEYCODE_SLASH → total=6 → 选 /goal → draft '/goal '；@/＠ 全角兼容。

## v0.140.0 — 2026-12-19

- 「会话删除」缺口复核：app.asar 的 sessionController 20 个方法无 delete/remove，全量 delete 端点无会话删除，CDP /api/session/delete → 404；新增 SESSION-DELETE-TRIAGE.md，README 移除该缺口（归档即可用会话动作）。docs-only。

## v0.139.0 — 2026-12-19

- Composer @ 提及选择器：输入/「+」后自动拉 fileReferences/list + sessionReferenceResolver/candidates → MentionPickerCard（文件与目录/会话各最多8条，可滚动）；选中文件插入 @path，会话插入 @[label](dsh-session:…) 规范串；真机验证空 query files=20 sessions=21、选文件、滚动选会话。

## v0.138.0 — 2026-12-19

- 状态快照 STATUS-137（v0.137.0 已实现/验证摘要 + 未完成诚实清单）；README 仍未完成行更新为当前真实缺口并指向 STATUS-137。docs-only。

## v0.137.0 — 2026-12-19

- 文件预览 HEIC/HEIF/AVIF：从 Binary 占位移到 IMAGE_EXTENSIONS 交系统 BitmapFactory；真机 AVIF 804B 160×100、HEIC 864B 150×90 均成功显示字节·宽高；依赖系统解码器（API31+/26+）。

## v0.136.0 — 2026-12-19

- 设置→远程连接 设备管理接真实 deviceHub/list：DshDeviceInfo/DshDeviceList + deviceHubList；设备行显示 Android 上的 Chrome/Android · phone、在线/准备中、最近登录；移除假的 Windows 上的 Chrome 数据；app 请求 currentDeviceId=null（无当前设备徽标）。

## v0.135.0 — 2026-12-19

- 设置→模型「添加模型」dialog：模型 ID/可空名称 → settings/describe models 数组追加 → settings/update；真机添加 TEST MODEL1 → total=3 → 删除回 2 个原模型（CDP 验证）。

## v0.134.0 — 2026-12-19

- 设置→模型：模型列表改为读 settings/describe llm-deepseek.models（log models loaded）；删除模型接 settings/update 整组 models 替换；真机删 deepseek-v4-pro → 只剩 flash → CDP 恢复 → 切 tab 回来两行又见。

## v0.133.0 — 2026-12-19

- 文件预览支持 SVG：AndroidSVG 1.4 解码静态 SVG → Bitmap → Image 预览；FilePreviewKind.Svg + 单测；真机 200×120 SVG 渲染成功（263 字节 · 200×120）；单测 43。

## v0.132.0 — 2026-12-19

- 自动化任务编辑：详情 dialog 加「编辑」→ 预填标题/prompt 的编辑 dialog → schedule/edit update → 重拉列表；真机 OLD123→NEW123 → 卡片更新 → 删除回空。

## v0.131.0 — 2026-12-19

- 自动化新建任务 dialog 接 schedule/create：标题/多行 prompt/频率三选一（每小时、每天 09:00、每周一 09:00，Asia/Shanghai）；创建成功重拉列表；真机 TEST123/12345 → 每 1 小时卡片 → 删除回空。

## v0.130.0 — 2026-12-19

- 自动化任务详情 dialog：点任务卡打开（标题/状态/prompt/schedule/id），「立即运行」调 schedule/run、「删除」调 schedule/edit delete 并重拉列表；真机 Runtime Probe 创建→dialog→run ok→delete ok→列表回空。

## v0.129.0 — 2026-12-19

- 自动化任务页接真实 schedule/list：DshScheduleItem + 按 kind 生成 schedule 摘要；状态 tab(active/paused/其它/全部)+搜索过滤；真实任务卡（title/状态/prompt/schedule）；真机 CDP 创建 Runtime Probe → 显示每1小时 → 删除后回到空状态；新建/编辑 UI 仍未做。

## v0.128.0 — 2026-12-19

- 终端 xterm 风格键条：Esc/Tab/Ctrl+C/←↑↓→ 按钮（writeText 转义序列）；真机 ↑ 回显上条命令 echo 12345、Ctrl+C 重置提示符；日志 key … sent seq=N chars。

## v0.127.0 — 2026-12-19

- 设置「打开配置文件」接上真实数据：Dialog 展示 settings/describe 的 ns/revision/value 只读等宽 JSON（33 namespaces / 6591 chars），可滚动、可关闭、读取中/错误态；真机 log + 截图 + 上滑验证。

## v0.126.0 — 2026-12-19

- 工作区重命名同名冲突真机验证：host 返回 workspace/name-conflict；重命名保存加诊断日志（rename dialog save click / workspace/rename failed）；CDP 临时把 Ctomall 改 ABCD → UI erp 改名 ABCD → 红字错误「重命名失败：…」截图 → 还原；合法保存 erp→erp 验证。

## v0.125.0 — 2026-12-19

- 动效录屏解码打通：imageio-ffmpeg 0.8.2 解码 360×800 emulator screenrecord（105 帧、v0.125-motion-360x800.mp4）；关闭侧栏过渡抓到 13 个亮度中间值（128→255），开启动画只抓到 253→126 跳变；accept-motion 仍 pending。

## v0.124.0 — 2026-12-19

- 1.3 字号裁切第二批：SettingsDropdown 改 widthIn(min=width) 且文字 wrap（中文 / 工作区内修改完整）；FontSizeStepper 框与数字改 widthIn(min)（显示 14）；ModelTrigger 改 widthIn(min=95)+Ellipsis（显示 DeepSeek-V4-Pro）。

## v0.123.0 — 2026-12-19

- 多尺寸/大字号验收第一轮：360×640dp 小屏抽样 6 页截图正常；1.3 字体缩放发现并修 2 处裁切（完成行固定高度→heightIn(min)=24dp；设置「打开配置文件」固定宽 94dp→widthIn(min)），记录剩余裁切项。

## v0.122.0 — 2026-12-19

- 右侧边栏开始页接入 terminal/list：显示「继续已有终端（N）」+ 最多 3 张运行中终端卡片，点击 attach 到该终端（不新建）；新建终端仍新建；真机 CDP 建 2 终端 → 列表 → attach snapshot → 新建后 count 3 → 清理。

## v0.121.0 — 2026-12-19

- 文件/目录 watch 自动刷新：新增 DshWorkspaceChangesClient（workspaceFiles/changes）；目录变更 → refreshKey++ 重拉列表/搜索；文件预览变更 → watchReload 重读文本/图片；真机创建文件列表自动出现、改文件预览 v1→v2 自动更新。

## v0.120.0 — 2026-12-19

- Agent 预设「新任务默认」接真实数据：agentPresets/list 读 roster + isDefault 徽标；点卡片写 settings/update agent-preset-registry.selectedDefault 并重新确认；真机聊天模式↔标准模式切换徽标跟随并还原。

## v0.119.0 — 2026-12-19

- WS 断网重连演练（emulator iptables REJECT 127.0.0.1:53999）：realtime 2/4/8/16s 退避、workspace 1→10s；发现并修重连后不重新同步：onOpen 发 ws-open 信号 → ChatScreen refreshToken++ → session/projections+session/page reload，断线期间漏的 Reply OK3 与 OK3 重连后补回（records 22→40 mapped 3→9）。

## v0.118.0 — 2026-12-19

- 工作区排序：工作区菜单新增「上移 / 下移」，DshApiClient.workspaceInsertBefore 接 workspace/insertBefore；order 帧触发 baseline 刷新；真机 erp 下移→上移回到原顺序。

## v0.117.0 — 2026-12-19

- 工作区新会话入口：抽出 createNewChat(workspaceTitle)（shared 顶部按钮）；默认工作区行「在…中新建会话」图标接 onClick → session/create 用该工作区 path 为 cwd、selectedWorkspace 跟随；log 带 workspace/cwd。

## v0.116.0 — 2026-12-19

- 侧栏工作区改用 workspace/follow baseline 的真实列表（不再硬编码「默认工作区」样例）；每行「…」打开工作区菜单：重命名工作区 / 删除工作区（确认框参考文案）；DshApiClient.workspaceRename/workspaceDelete；真机 erp→ERP2→还原、CDP 新建 dsh-app(upsert 刷新)→UI 删除回到 8 个工作区。

## v0.115.0 — 2026-12-19

- 消息级 fork：完成行（ProcessDone）带 turn/end seq（atSeq），行尾出现「分支」按钮；sessionFork 传 atSeq 精确裁切前缀（含该 seq）。真机 58fb：atSeq52 新会话 54 records / atSeq21 只余 1 轮 23 records。

## v0.114.0 — 2026-12-19

- 工具调用详情卡：ProcessSummary 带 details（callId/name/arguments/resultText/isError），mapper 收集 tool/call 与 tool/result；过程摘要行显示「N 项 ›」，点开 dialog 看每个工具的等宽参数/结果，可展开收起、错误红字；真机 V4-Pro 触发 pwsh echo hi 验证。

## v0.113.0 — 2026-12-19

- 真实模型链路验证（隔离参考 host 设 DEEPSEEK_API_KEY，不入库）：models/catalog 2 模型、真实成功回答、7 段 text-delta 流、session/selectModel 切到 DeepSeek-V4-Pro 后回复 OK；无代码改动（文档/证据）。

## v0.112.0 — 2026-12-19

- workspace/follow 持续增量：常驻 WS 订阅 pinned/archived 帧实时更新侧栏置顶/已归档（外部 pin→置顶、archive→已归档 不再需要手动刷新）；upsert/remove/order 触发 baseline 重取；断线重连退避 1s→10s。

## v0.111.0 — 2026-12-19

- 文件预览：接入 multipart `workspaceFiles/readBytes`；图片（png/jpg/jpeg/gif/webp/bmp）用 BitmapFactory 原生渲染 + 宽高/字节信息；参考 unviewable 列表的二进制容器显示「暂不支持预览」占位；42 单测。

## v0.110.0 — 2026-12-19

- 会话管理 v1：侧栏会话行 … 菜单（置顶/取消置顶、重命名、归档/取消归档）；置顶排前 + pin 标记；已归档会话移出列表并进入可展开「已归档（N）」区；归档确认（运行中停止并归档）；workspace/pinSession 等 4 个 RPC 接入，baseline 解析 pinnedSessionIds/archivedSessionIds；36 单测；真机走查 pin→archive→unarchive→unpin。

## v0.109.0 — 2026-12-19

- GoalBar 状态对齐：goals/get activation（armed/disarmed）+ goalPhase →「进行中的目标/待继续的目标/已暂停的目标/受阻的目标」；active+armed 暂停键（新增 pause 图标 + goals/pause），complete 隐藏；activation 未取到禁用切换。
- Goal 操作防连点（goalActionPending 禁用图标与保存/清除），编辑 dialog 新增「最大轮次」正整数输入并传 request.maxGoalRounds；真机 emulator-5556 验证 disarmed→resume rev1 armed→pause rev2 paused→edit rev3 max45；33 单测。

## v0.108.0 — 2026-12-19

- Android lint 首次跑通并修复：androidTest Compose BOM、API27 主题属性 values-v27、GET_SIGNING_CERTIFICATES 版本判断；0 errors/15 warnings；30单测。

## v0.107.0 — 2026-12-19

- 新增第 110 轮里程碑状态 docs/STATUS-110.md（v0.98–v0.106 新增/未完成）；README 同步 v0.107.0/code108。
- 30 单测。

## v0.106.0 — 2026-12-19

- goals/clear 真机验证（临时 goal）并修清除后 GoalBar 残留：projection goalId==null 时清 goalObjective；重启后 GoalBar 消失。
- 30 单测。

## v0.105.0 — 2026-12-19

- GoalBar 编辑/清除/恢复 v1：projection goal id/revision/phase 解析 + goals/edit/clear/resume API + 编辑/清除确认 dialog；真机 edit rev1→resume rev2 成功。
- 30 单测。

## v0.104.0 — 2026-12-19

- ModelMenu 传 ui.selectedModel 并给当前模型行加 CheckMark；真机菜单两选项 + 截图 chat-v107。
- 30 单测。

## v0.103.0 — 2026-12-19

- 从 session/projections.modelSelection 恢复已选模型显示（DeepSeek-V4.1-Flash）；fallback 后映射 displayName；截图 chat-v106。
- 30 单测。

## v0.102.0 — 2026-12-19

- Markdown 内联/围栏代码跟随 ui-theme.codeFontSize（delta 相对默认11）；新增 MarkdownTest，总30单测；真机 log16→11。
- 新文档 CODE-FONTSIZE.md。

## v0.101.0 — 2026-12-19

- 终端应用 ui-theme.terminalFontSize：13→16 真机 log/截图，随后还原13；输出与输入字号/行高跟随。
- 29 单测。

## v0.100.0 — 2026-12-19

- Home「添加工作区…」对话框 v1：手输宿主绝对路径 → workspace/create → refresh baseline → 选中新工作区；真机 F:/erp 幂等成功。
- 29 单测。

## v0.99.0 — 2026-12-19

- Home 打开工作区菜单时重抓 workspace/follow baseline（改名/新增无需重启）；真机两次 baseline log。
- 29 单测。

## v0.98.0 — 2026-12-19

- 工作区文件搜索显示 truncated/incomplete 提示（截断/部分目录未搜索）+ 日志；真机 a→512 matches truncated。
- 29 单测。

## v0.97.0 — 2026-12-19

- 切换不同会话时重置 selectedModel 显示（同会话保留）；新增 ChatUiStateTest，总单测 29；真机启动回归。
- 新文档 SESSION-MODEL-RESET.md。

## v0.96.0 — 2026-12-19

- 第 96 轮状态自检：28 单测通过、worktree clean、本地==origin、v0.95.0 发布成功；README 同步 v0.96.0/code97。
- 无功能代码变更。

## v0.95.0 — 2026-12-19

- 新增目标要求逐条对照 docs/REQUIREMENTS-95.md（部分达成，整体未完成）；README 状态同步 v0.95.0/code96；无功能代码改动。
- 28 单测。

## v0.94.0 — 2026-12-19

- 新增 docs/HANDOFF-94.md 交接文档；README 状态同步 v0.94.0/code95；无功能代码变更。
- 28 单测。

## v0.93.0 — 2026-12-19

- README 当前状态同步到 v0.93.0 / versionCode 94，加入 v0.92 QA 结果；无功能代码变更。
- 28 单测。

## v0.92.0 — 2026-12-19

- 公开 v0.91.0 APK 下载验证：bytes 11,465,318、sha256 与 update.json 一致；28 单测。
- 新增 docs/QA-92.md；无功能代码改动。

## v0.91.0 — 2026-12-19

- 刷新 README 当前状态到 v0.91：摘要已完成/未完成，不再停留在 v0.4 旧文案；无功能代码变更。
- 28 单测。

## v0.90.0 — 2026-12-19

- v0.90 里程碑状态 docs/STATUS-90.md（v0.81–v0.89 新增与剩余缺口诚实清单）；28 单测。

## v0.89.0 — 2026-12-19

- 修 workspace/follow baseline 后 WebSocket 未真正关闭的泄漏（finish → close）；真机 baseline 回归通过。
- 28 单测。

## v0.88.0 — 2026-12-19

- Chat 更多菜单「反馈」打开复刻仓库 GitHub Issues（Intent；log/Toast）；真机确认 Chrome 收到。
- 28 单测。

## v0.87.0 — 2026-12-19

- 所选工作区本地持久化（selected_workspace + workspaceRestored）；真机选 erp 重启 Home 仍显示 erp。
- 28 单测。

## v0.86.0 — 2026-12-19

- Home 工作区选择器接真实 workspace/follow baseline（8个真实 title/path）；选 erp 发送 → 新 session cwd=F:\erp。
- DshWorkspaceClient；28 单测。

## v0.85.0 — 2026-12-19

- 加载更早消息后不再自动跳到底部（suppressAutoScrollSize）；临时 cap1 真机验证显示最早消息。
- 28 单测。

## v0.84.0 — 2026-12-19

- Chat 用户消息复制按钮增加 Toast「已复制消息」+ log copied message chars；真机 12 chars。
- 恢复 cap20 后 666 records/2 pages 回归通过；28 单测。

## v0.83.0 — 2026-12-19

- Chat 手动「加载更早的消息」：20 页 cap 后 hasMore 保留，顶部按钮按 beforeSeq 拉更早页并合并 666 records。
- 以临时 cap1 真机验证按钮/加载/消失；恢复 cap20；28 单测。

## v0.82.0 — 2026-12-19

- 模型选择 sessionSelectModel 失败时显示 Toast（之前仅 log+dismiss）；28 单测。

## v0.81.0 — 2026-12-19

- 模型菜单无 catalog 时用 llm-deepseek 设置模型 fallback（2项）+ 无密钥点击 Toast 保护；修空 catalog 竞态。
- 修 sessionSelectModel 缺 Dispatchers.IO（曾 NetworkOnMainThreadException）；28 单测。

## v0.80.0 — 2026-12-19

- v0.80 里程碑状态盘点 docs/STATUS-80.md（已完成/剩余缺口诚实清单）；无功能代码变更。
- 28 单测；openSettingsDocument 探针未集成。

## v0.79.0 — 2026-12-19

- Composer 左下 + 按钮不再占位：Home/Chat 点击向 draft 末尾插入 `@`；真机 EditText 显示 @。
- 28 单测。

## v0.78.0 — 2026-12-19

- 右栏文件/终端顶部「新建标签页」+ 按钮接通：回到右侧开始页；真机两处验证。
- 28 单测。

## v0.77.0 — 2026-12-19

- Home 右上「打开右侧边栏」按钮接通 openRightSidebar；真机从 Home 跳右侧边栏开始页成功。
- 28 单测。

## v0.76.0 — 2026-12-19

- WS session/follow 重连改指数退避（2/4/8/16/30s，收到任意帧 reset）；新增 backoff 单测2条，总28。
- 断网未触发 stream ended，退避仅单测覆盖；正常 ws open 回归。

## v0.75.0 — 2026-12-19

- Chat 更多菜单「复制会话为 Markdown / 复制 Session ID」增加 log + Toast 反馈；真机 chars=251 / len=44。
- 26 单测。

## v0.74.0 — 2026-12-19

- Home 所选模式本地持久化（selected_mode + modeRestored）；真机极简模式重启仍显示，随后还原标准模式。
- 26 单测。

## v0.73.0 — 2026-12-19

- 启动恢复上次选中会话：SharedPreferences last_session_id，session/list 选择链优先 saved；真机选 smoke → 重启 restoredLast=true 且标题 smoke。
- 26 单测。

## v0.72.0 — 2026-12-19

- fork 后立即 listSessions 刷新列表并 select 新会话；清旧 sending/streaming；分支行换 branch 图标；真机 f32→2c6b 刷新16 sessions。
- 26 单测。

## v0.71.0 — 2026-12-19

- Chat 更多菜单「创建分支会话」→ session/fork；真机 fork 73391→f32ae7b8 并加载 667 records/turns8。
- 菜单 191→225dp；26 单测。

## v0.70.0 — 2026-12-19

- 浅色主题走查：轨迹详情/插件/自动化/文件浏览器/终端五屏截图，未见阻断性问题；无代码变更。
- 26 单测。

## v0.69.0 — 2026-12-19

- 浅色主题多页面走查：浅色左侧栏、浅色右侧边栏开始页截图；未见阻断性问题；system 恢复深色。
- 无代码变更，26 单测。

## v0.68.0 — 2026-12-19

- 真实明暗主题 v1：从 DSH design-platform.css 取浅/深 token，DshColors 动态化 + DshThemePreference/DshTheme 按 ui-theme.preference 切换；主要屏幕固定色改语义 token。
- 真机浅色设置/浅色聊天截图；system 还原深色；26 单测。

## v0.67.0 — 2026-12-19

- Home 模式选择映射 agentPreset 并传给 session/create（standard/chat/ptc/minimal/cordis）；真机聊天模式 → persisted=chat。
- 26 单测。

## v0.66.0 — 2026-12-19

- ui-theme.fontSize 生效：ChatScreen 读 ui-theme，CompositionLocalProvider LocalDensity 按 fontSize/14 缩放 Chat 屏文字；真机 14→16 tab bounds 变大并截图。
- appearance 仍只存储；26 单测。

## v0.65.0 — 2026-12-19

- 真机 45 秒录屏冒烟：聊天→轨迹详情→工作区文件列表→新建终端 echo v65smoke；无代码变更。
- v0.65-smoke.mp4、chat-v65-smoke-final.png、SMOKE-v0.65.md；26 单测。

## v0.64.0 — 2026-12-19

- Chat 更多菜单「下载 Session 日志」改真实 JSON 导出到 app Download 目录 + Toast；真机解析验证 records=666。
- 26 单测。

## v0.63.0 — 2026-12-19

- 终端输入框支持 IME Send（Enter 直接发送）；真机 echo v63ime 输出两次。
- 新增 3 条 terminalPlainText scrub 单测，总单测 26。

## v0.62.0 — 2026-12-19

- 「新建终端」卡总是 terminalCreate 新终端（不再复用已有 running）；idle 重连仍复用当前 terminalId。
- 真机新 d16ab70e… + echo v62new 两次；23 单测。

## v0.61.0 — 2026-12-19

- 终端标签关闭调用 terminal/close（IO dispatcher）；真机关闭 e968 后再开不复用该 id。
- 23 单测。

## v0.60.0 — 2026-12-19

- 终端发送后改为按输出空闲自动重新 attach 取 snapshot（600ms quiet / 8s max），取代固定 800ms；真机 echo v60idle 双出现并截图。
- 23 单测。

## v0.59.0 — 2026-12-19

- Home 首屏发送接真实流程：session/create → openChat 选新会话 → session/prompt → 刷新/轮询；失败恢复 draft。
- 真机「帮我创建一个 DSH 插件」的 Home draft 发送后创建新会话并收到真实 no-API-key 错误；23 单测。

## v0.58.0 — 2026-12-19

- 轨迹详情弹层加「复制」→ detail 写入剪贴板，按钮变「已复制」；真机截图。
- 23 单测。

## v0.57.0 — 2026-12-19

- 轨迹行详情弹层 v1：点工具/推理行显示完整参数、Call ID 与结果，可滚动、可关闭；真机 pwsh 行验证。
- 23 单测。

## v0.56.0 — 2026-12-19

- 模型 tab API 密钥：已配置指示 + 移除按钮（credentials/unset），成功/失败通知与 warning 恢复。
- 真机 dummy key 保存→移除→configured=false；23 单测。

## v0.55.0 — 2026-12-19

- 外观 preference 与字号 fontSize 接 ui-theme：describe 回填、选择/步进 settingsUpdate、失败回滚；真机 light/system、fontSize 14→15→14。
- 仅存储/显示，未真正切换 App 主题/字号；23 单测。

## v0.54.0 — 2026-12-19

- 通用设置 5 个下拉选项接 settings/update：工作步骤展示/收起时机/保留回复/性能与用量/繁忙发送行为；describe 回填、菜单选择、失败回滚。
- 真机性能与用量 详细→简洁→详细，log 与 UI 验证；23 单测。

## v0.53.0 — 2026-12-19

- 回聊天时按 screen 刷新 models/catalog（保存 API key 后无需重连）；真机启动/从 Settings 返回均出现 refresh ok 0 models。
- 有效 key 下模型目录非空未验证；23 单测。

## v0.52.0 — 2026-12-19

- 模型 tab 的 DeepSeek 官方 API 密钥保存：credentials/describe/set；configured 提示、保存成功清空字段与通知、失败提示。
- 真机 dummy key 保存→describe configured=true→unset 还原；23 单测。

## v0.51.0 — 2026-12-19

- 通用设置真实读写 v1：settings/describe 校正开关，settings/update 保存上传日志/新版文件预览/个性化推荐映射项；失败回滚提示。
- 真机上传日志开关 true→false→true + server describe 验证；23 单测。

## v0.50.0 — 2026-12-19

- 会话重命名 v1：`session/rename` + 侧栏会话省略号打开重命名 Dialog；成功更新当前/列表标题。
- 真机改标题 V50 并还原；23 单测。

## v0.49.0 — 2026-12-19

- 侧栏会话搜索接 `session/search`：250ms debounce、内容命中 snippet 行、本地标题过滤保留、索引不可用提示。
- 隔离 host 索引 openAt "never" 不可用；dsh 标题过滤真机验证；23 单测。

## v0.48.0 — 2026-12-19

- 终端发送命令后 800ms 重新 attach 取 snapshot，修复最新输出不可见；真机 echo v48check 出现回显+输出两条并截图。
- 固定延迟非完成信号；23 单测。

## v0.47.0 — 2026-12-19

- 右侧边栏「新建终端」v1：真实 terminal/list/create + WebSocket terminal/attach；cmd 视图、ANSI 纯文本、输入框发送 write。
- 真机 echo 命令得到 ack 并执行；最新输出实时显示仍不稳，需重开标签看快照；23 单测。

## v0.46.0 — 2026-12-19

- 工作区文件预览「加载更多」真机验收：250 行文件首屏 200 行、按钮点击后载入 line201–250、EOF 收起；无代码改动。
- 新增 docs/SMOKE-v0.46.md 与 chat-v46-loadmore.png。

## v0.45.0 — 2026-12-19

- 工作区文件搜索：调用真实 `workspaceFiles/search`，搜索 icon 打开输入行、250ms debounce、结果点击进目录或文件预览。
- 真机搜 dsh-web-android 并进入目录验证；23 单测过。

## v0.44.0 — 2026-12-19

- WebSocket 断线自动重连：channel 结束后清 transient 文本、HTTP 重拉补历史、2 秒后重新 session/follow。
- 真机启动仅一次 ws open；单测 23 条；未主动断网演练。

## v0.43.0 — 2026-12-19

- assistant-stream 文本 chunk：text-delta / text-chunks 拼接成 streamingText，临时 assistant 气泡显示；assistant/message 或 turn/end 清空。
- 新增 3 条 DshRealtimeTest，总 23 条；真机只抓到错误流的 start/end，未验证成功文本流。

## v0.42.0 — 2026-12-19

- WebSocket turn/start、turn/end 驱动 sessions.running 与发送状态：turn/end 立即清 Stop 并触发刷新。
- HTTP 轮询在 WS 已结束时提前 break；真机 log 验证 turn/end seq=639；单测 20 条。

## v0.41.0 — 2026-12-19

- WebSocket `/api/remote.mux` + `session/follow` 实时事件接入 v1：持久化事件实时并入 timeline（OkHttp、Cookie、20s ping）。
- 真机：ws open；发 wstest 后 19 条事件实时到达；HTTP 轮询仍作兜底。
- assistant-stream 文本 chunk、snapshot、重连、$events 实时未做；单测 20 条。

## v0.40.0 — 2026-12-19

- 最终审计与真实状态清单（docs/FINAL-STATUS-40.md）：40 轮交付范围、已验证证据、仍未完成的缺口。
- 明确目标尚未全量完成；最终构建/单测通过；无功能代码变更。

## v0.39.0 — 2026-12-19

- 工作区文件预览分页：每页 200 行；eof=false 时文本下方「加载更多」，追加下一页并更新游标/错误提示。
- API 已证 20000 行文件 eof=false；UI 加载更多点击未真机截图验证；单测 20 条。

## v0.38.0 — 2026-12-19

- 工作区文件文本预览 v1：点文件用 `workspaceFiles/read` 读取，返回列表、加载/失败、等宽文本、空文件与截断提示。
- 真机验证 `_fix_oglocale.py` 的内容；单测 20 条。

## v0.37.0 — 2026-12-19

- 右侧边栏「工作区文件」v1：真实 `workspaceFiles/list` 列表、目录下钻、路径回上级、刷新、加载/错误/空态。
- 真机真实 cwd 目录与 __pycache__ 子目录验证；对照 29-right-sidebar-files-dark.png：11.74 / 6.8%。
- 点击文件无预览；搜索等占位；单测 20 条。

## v0.36.0 — 2026-12-19

- 右侧边栏更多工具：浏览更多插件→Plugins 页（真机验证）；创建你的插件→Home + 预填提示词。
- 并非独立插件市场/创建页；单测 20 条。

## v0.35.0 — 2026-12-19

- 全流程真机冒烟 + 30s 屏幕录制：开侧栏→新会话→发送 smoke→轨迹→返回对话。
- 新会话/发送/即时刷新/错误块实测通过；视频与截图归档；无功能代码变更；单测 20 条。

## v0.34.0 — 2026-12-19

- 右侧边栏「更多工具」可点开/收起子菜单：浏览更多插件、创建你的插件。
- 对照 28-right-sidebar-more-dark.png：3.88 / 3.5%；两项仍为空 clickable；单测 20 条。

## v0.33.0 — 2026-12-19

- 新增右侧边栏「开始」页：开始标题、指南针、工作区文件 / 新建终端 / 更多工具三张入口卡。
- 聊天头部右侧按钮可打开，返回键/收起按钮回聊天；对照 27-right-sidebar-start-dark.png：2.46 / 2.8%。
- 三张入口卡的后续页面仍待做；单测 20 条。

## v0.32.0 — 2026-12-19

- 轨迹行后台构建（132 行 130ms）+ LazyColumn；新增「仅工具调用」筛选（可与搜索叠加）。
- 加载中显示「正在加载轨迹…」；截图 chat-v32-trajectory.png；单测 20 条。

## v0.31.0 — 2026-12-19

- 聊天页「轨迹」tab v1：可切换；从真实历史展示推理行 / 工具调用行（带结果）；搜索框本地过滤。
- 筛选标签与顶部柱状概览尚未实现；首次切换有 1–2 秒重建卡顿；粗对照 golden 27.55 / 15.9%。
- 单测 20 条。

## v0.30.0 — 2026-12-19

- 侧栏「搜索会话」可用：点图标出现搜索框，按标题实时过滤；再点关闭。
- 打开侧栏时刷新 session/list；修「复制 Session ID」为真实 selectedSessionId。
- 真机验证 dsh 筛选只剩匹配会话；单测 20 条。

## v0.29.0 — 2026-12-19

- 接入真实 `models/catalog`（groups→可用模型）与 `session/selectModel`：菜单点选时调用 Host 选择模型并刷新。
- 参考 host groups 为空：实测 `models/catalog ok: 0 models`，空菜单保持「暂无可用模型」；非空模型路径未验证。
- 单测 20 条。

## v0.28.0 — 2026-12-19

- 历史加载失败显示「点此重试」，点击重新拉取 projections + timeline。
- `sessionPrompt` accepted 后立即刷新（不等 1.2s）：实测 prompt ok → 0.49s 后 page ok。
- 单测 20 条。

## v0.27.0 — 2026-12-19

- 发送中发送按钮变 Stop 方块，点击走真实 `session/cancel`（accepted=true）；Stop 绑定发送的 session。
- 发送轮询结束 / 异常 / quiet 后恢复发送箭头；真机 log 验证 prompt ↔ cancel ↔ UI 恢复。
- 取消失败只 log；延迟收起；仍是轮询；单测 20 条。

## v0.26.0 — 2026-12-19

- 接入真实 `session/create`：侧栏「新会话」通过 cwd 创建/复用空白会话，刷新列表并选中新会话。
- 实测 logcat `session/create ok` → 新空白会话历史 3 条 → 0 映射；UI 显示「新会话」0 轮 0 步。
- 无连接时仍回 Home 样例；创建失败显示状态；单测 20 条。

## v0.25.0 — 2026-12-19

- 会话历史加载状态：`historyLoading` / `historyError`；切会话空时间线时显示「正在加载会话…」，拉取失败显示原因。
- 刷新同一会话仍保留旧 timeline，不闪 loading；单测 20 条；无重试按钮/骨架。

## v0.24.0 — 2026-12-19

- 设置「Agent 预设」tab v1：5 张内置预设卡（标准/聊天/PTC/极简/创造）、默认/内置徽章、模式说明/如何使用 footer、自定义创建按钮。
- 点击卡片可切换本地默认高亮；四个设置 tab 均有内容且可真实切换；对照 25-settings-agent-dark.png：14.64 / 9.8%。
- 未绑定真实 agent preset 配置；单测 20 条。

## v0.23.0 — 2026-12-19

- 设置「远程连接」tab v1：地址告警卡、访问地址 + 复制链接（真复制 baseUrl，token 打码）、配对申请、设备管理卡（在线/当前设备 badge、最近登录）。
- 设置 tab 条可横滑并回滚，第四个 tab 可切到远程连接；对照 24-settings-remote-dark.png：9.82 / 8.1%。
- 设备/配对数据为静态；未接 remoteConnection API；单测 20 条。

## v0.22.0 — 2026-12-19

- 设置 tabs 现在可真正切换；「模型」tab v1：DeepSeek API 提供商卡、可输入 API 密钥、缺失警告、两个模型行、添加模型/高级设置/取消保存、添加模型提供商虚线按钮。
- 对照 23-settings-models-dark.png：6.57 / 5.9%；切回通用设置保持 4.70 / 4.4%；单测 20 条。
- API Key 不落盘不请求；模型增删/高级设置/其它 tab 仍未做。

## v0.21.0 — 2026-12-19

- 设置页「通用设置」剩余内容补齐：会话偏好 8 行、交互与快捷键、数据管理、版本与更新；
- 新增本地 switches（个性化推荐/代码工作视图/上传 Session Log 默认 on，新版文件预览 off）；
- 滚到底对照 12.96 / 10.9%；顶部保持 4.70 / 4.4%；单测 20 条仍过；其它设置 tab 与动作仍待做。

## v0.20.0 — 2026-12-18

- 侧栏底部「更多」→ 新增账号菜单（设置 / 意见反馈 / 登录）；「登录」保留连接 DSH 入口。
- 新增设置页 v1（通用设置上半部）：标题/tabs/通用设置/常规（语言、外观、字号）/会话偏好前两行；设置截图对照 4.70 / 4.4%。
- 设置页 Back 回聊天；其它 tab 与其余设置项仍待实现；单测 20 条全过。

## v0.19.0 — 2026-12-18

- 新增「插件」页 v1：标题/说明/刷新/添加插件、内置插件配置 5 项、实验性插件 6 项（实验性徽章 + 开关）。
- 侧栏「插件」可进入，返回键回聊天；开关为本地 state（自动电脑操作为默认 on），其余入口占位。
- 对照 18-plugins-dark.png：9.97 / 7.9%（图标近似、sticky header 未做）；单测 19 条全过。

## v0.18.0 — 2026-12-18

- 新增「自动化任务」页（已开启空状态）：标题 / 新建组合按钮 / 4 个筛选 tab / 搜索框 / Canvas 空状态插画 / 8 条推荐任务。
- 侧栏「自动化任务」现在可进入该页，返回键回聊天；搜索实时过滤、tab 可切换。
- 对照网页 17-automation-dark.png：6.95 / 5.3%；单测 18 条全过；真任务数据/创建仍未接。

## v0.17.0 — 2026-12-18

- 接入真实 `session/prompt`：已连接会话里点发送会把真实消息提交到 DSH，随后自动刷新真实时间线与统计。
- 轮询 running 状态直至完成（或 60 次）；错误 turn 显示为「处理失败 …」错误块；未连接仍走样例。
- 实测 prompt accepted → user/message 落库 → 重载时间线；隔离参考 host 无 API key，因此最终为 MISSING_CREDENTIAL 错误，未验证成功回答。
- Release workflow 加 Gradle 依赖缓存（actions/cache），降低 Maven Central 429 导致的构建失败。

## v0.16.0 — 2026-12-18

- 真实 assistant 消息支持 Markdown 渲染：标题、段落、项目符号、粗体、行内代码、链接（http 可点）、围栏代码、引用；图片为 alt 占位。
- 无第三方依赖的小解析器 `ui/chat/Markdown.kt`；纯文本样例保持原样。
- 湿巾工厂真实会话截图验证：交付文件链接、标题、粗体正常显示。
- 单测 17 条全过。

## v0.15.0 — 2026-12-18

- 侧栏切换会话现在会重新加载真实 `session/projections` 与 `session/page` 历史；顶栏标题、GoalBar、统计、权限都换成那条会话的数据。
- 无 goal 的会话隐藏 GoalBar；同一会话点击只关侧栏。
- 实测切到「湿巾工厂竖屏英文宣传片」：1 轮 117 步、32.5M token、38% 上下文、3 页 1103 条 → 6 条时间线。
- 单测 16 条全过；已知：正文 Markdown 仍未渲染，无加载提示。

## v0.14.0 — 2026-12-18

- 接入真实 `session/page` 历史：自动分页拉全 529 条 records，`DshHistoryMapper` 转成 9 条时间线（用户、助手、ask_user_question 答案气泡、工具摘要、已完成/已停止/错误）。
- 连接后聊天正文/用户气泡/时间/过程摘要不再是 SampleChat 样例；未连接仍回退样例。
- 对照 07：13.83 / 10.2%（真实数据 + 字体换行细节；样例基线 12.47 / 9.6%）。
- 单测 15 条仍过。

## v0.13.0 — 2026-12-18

- 接入真实 `session/projections`：GoalBar 目标、标题、权限、StatsDock 的轮次/步数/tok/s/token/缓存/上下文占比全部来自 DSH。
- 新增 `sessionProjections()` 与 `DshProjectionSummary` 派生值；无连接时仍回退样例。
- 新增 `session/page` 原生客户端（最新页 336 records / cursor 528 / hasMore true）并验证 log；暂未映射 UI 时间线。
- 单测 15 条全过。

## v0.12.0 — 2026-12-18

- 新增原生「连接 DSH」对话框：从侧边栏底部「更多」打开，粘贴 `dsh web` 带 token 的入口链接，原生 GET 换 `dsh-auth-*` cookie，验证 `session/list` 后保存并重载真实会话。
- 显示连接状态 / 错误信息；支持 Back 关闭；主 manifest 允许本地 HTTP DSH 地址。
- 重启参考 host 新 token URL 实测：换票成功 → `session/list ok: 8 sessions`；强杀重启仍成功（cookie 已持久化）。
- 新增 token 换票单测，总数 14 条。

## v0.11.0 — 2026-12-18

- **开始接真实 DSH**：新增原生 `DshApiClient`（HttpURLConnection + org.json，`POST api/session/list` JSON-RPC）和连接配置存储（仅 debug 经 adb extras 注入）。
- 侧栏会话列表改为真实数据：8 条真实会话（3 个「新会话」、5 个原标题、1 个「未命名会话」），当前会话按 sessionId 高亮；未连接时仍回退样例。
- 模拟器端到端验证：logcat `session/list ok: 8 sessions`；正常重启不带 extras 仍可（SharedPreferences 持久化）。
- 单测 13 条；仍只有 session/list 是真实数据，goal/消息/模型尚未接，无登录 UI。

## v0.10.0 — 2026-12-18

- 新增聊天页顶栏 ⋯「更多操作」菜单：复制会话为 Markdown、下载 Session 日志、复制 Session ID、在应用中打开、反馈（含两处分隔与图标）。
- `moreMenuOpen` 状态 / 互斥 / scrim / 返回键关闭 / 40ms enter + 80ms exit 淡入淡出。
- 「复制会话为 Markdown」由当前时间线生成 Markdown 并写入剪贴板；复制 Session ID 为占位 ID。其余三项目前只关闭菜单。
- 单测增至 11 条；对照 13.75 / 10.3%（接近聊天基线噪声）。

## v0.9.0 — 2026-12-18

- 4 个弹出菜单（权限/模型/工作区/模式）接入线上同款淡入淡出：进入 40ms ease-out、退出 80ms ease-in（`AnimatedVisibility` + `FadeMenuSlot`）。
- 验证 reduced-motion：Compose 动画时长跟随 Android `animator_duration_scale`；设为 0 时侧栏即时完成，恢复 1 后回到 300ms 过渡。
- 归档「更多操作」菜单实测数据（5 项、两处分隔）供下一轮实现。

## v0.8.0 — 2026-12-18

- 侧边栏抽屉加入线上同款 **300ms cubic-bezier(.4,0,.2,1)** 滑入/滑出：`translateX(-100%)→0`，遮罩 opacity 0→1 同步。
- 接入 Android **返回键 BackHandler**：先关 popover 菜单 → 再收侧边栏 → 首页按返回回聊天页，否则交回系统。
- 新增 `docs/MOTION.md` 记录已核对的线上过渡规则与实现状态。

## v0.7.0 — 2026-12-18

- 首页新增**工作区选择菜单**（搜索框可实时筛选 8 个工作区、选中项对勾、添加工作区入口，238×294）与**模式选择菜单**（标准/聊天/PTC/极简/创造 5 项带说明，324×338）。
- 新增 `workspaceMenuOpen/modeMenuOpen/selectedWorkspace/selectedMode` 状态与 `toggleWorkspaceMenu/toggleModeMenu/selectWorkspace/selectMode`；所有 popover 互斥，点外部关闭。
- 菜单面板改用不透明 `menuOpaque #26262B` 近似 backdrop blur，修掉半透明底导致底层文字穿透。
- 实机验证菜单打开/关闭/选中；对照：工作区菜单 6.52 / 4.1%，模式菜单 10.69 / 8.4%（参考带 tooltip 与不同滚动位置）。

## v0.6.0 — 2026-12-18

- 新增**首页（新会话空态）v1**：鲸鱼标 + 「探索未至之境」+ 预览版徽章、工作区/模式选择、116 高的 Hero Composer、顶部左右浮动按钮。
- 新增 `AppScreen { Chat, Home }` 与 `openHome()/openChat()`：侧边栏「新会话」/品牌按钮→首页，会话行→聊天；首页同样可打开侧边栏和权限/模型菜单。
- 首页对照 `03-home-empty-dark.png`：平均绝对差 3.67 / 2.9% 像素 >24；聊天页/侧边栏基线无回归。
- 单测总数 9 条通过。

## v0.5.0 — 2026-12-18

- 新增**侧边栏抽屉 v1**：点左上角侧栏按钮打开 280px 抽屉（#1B1B1C）覆盖在 50% 黑色遮罩上；点遮罩或右上角收起按钮关闭。
- 侧边栏内容：官方鲸鱼标 + deepseek / HARNESS 标识、新会话按钮、插件 / 自动化任务 / 更多、工作区标题与搜索/视图/添加按钮、8 个工作区、5 个会话（当前会话高亮）、底部更多。
- 新主题 token 与实测布局（侧栏行高 32、间距 4/2、图标 16、文字 14/20 等）；新增 `ChatUiState.sidebarOpen` 状态与 `toggleSidebar/closeSidebar`，单测增至 8 条。
- 截图对照：侧边栏 vs 线上同状态参考平均绝对差 8.82 / 6.3% 像素 >24；聊天空态基线仍为 12.47 / 9.6%。

## v0.4.1 — 2026-12-18

- 修复 release 构建的系统栏安全区：release 使用 `systemBarsPadding()`，不再让状态栏/导航栏盖住标题与统计条；窗口背景统一为 `#151517`。
- 增加 `imePadding()`，软键盘弹出时不再直接压住输入区。
- Debug 构建继续隐藏系统栏，390×844 截图对照基线无回归（12.47 / 9.6%）。

## v0.4.0 — 2026-12-18

- 新增“一步一版本”发布体系：`version.properties`、`CHANGELOG.md`、`tools/bump-version.mjs`、`tools/make-release.mjs`、GitHub Actions `release.yml`。
- 每个 tag `vX.Y.Z` 自动构建签名 release APK，并发布 GitHub Release（APK + `update.json` + release body）。
- 应用内更新：启动时静默读取 `releases/latest/download/update.json`，比较 `versionCode`；发现新版弹窗，点“一键升级”后下载 APK，校验大小 / SHA-256 / 包名 / versionCode / 签名，再打开 Android 系统安装器。
- 处理“安装未知应用”授权（引导到系统设置，返回后继续安装）；支持再次打开安装器、重试、稍后。
- 新增 `UpdateDialog` 深色样式与 `isNewerVersion` 单测。

## v0.3.0 — 2026-12-18

- `ChatUiState` 状态模型与时间线数据模型（ProcessDone / Assistant / User / Stopped / ProcessSummary / Error）。
- 可编辑输入框（`BasicTextField`，ImeAction.Send）、发送按钮启用态；无模型提交→打开模型菜单。
- 权限菜单（仅可查看 / 工作区内修改 / 完全权限，带对勾与图标切换）；模型菜单（暂无可用模型，蓝色描边 + chevron 翻转）；复制按钮写入剪贴板。
- 6 条 `ChatUiState` 单元测试；交互截图归档。

## v0.2.0 — 2026-12-18

- 聊天会话页 v1 静态复刻：真实暗色 token、44 个从线上 sprite 提取的图标、顶部栏/标签、时间线、GoalBar、Composer 卡片与统计 dock。
- 390×844@3x 截图对照工具；与基准图平均绝对差 12.47 / 9.6% 像素 >24。

## v0.1.0 — 2026-12-18

- 新建独立 Kotlin + Jetpack Compose 工程（AGP 8.7.3 / Kotlin 2.0.21 / Compose BOM 2024.12.01 / compileSdk 36 / minSdk 26）。
- 构建安装到 `emulator-5554`（390×844dp），edge-to-edge 与暗色脚手架起步。
