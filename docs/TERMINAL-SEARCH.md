# 终端输出搜索高亮（v0.650.0，第 539/652 轮）

- 补齐 `gap-tools` 中“终端搜索视图”的首个可用版本：在 `TerminalPanel` 标题栏新增放大镜按钮（`contentDescription` 为「搜索终端」/「关闭终端搜索」，Role.Button）。
- 展开搜索栏：放大镜图标 + `BasicTextField`（占位「搜索终端输出…」）+ 匹配计数（`N 处` 或「无匹配」）+ 清空按钮（contentDescription「清空终端搜索」，Role.Button）。收起搜索栏时清空 query。
- 匹配逻辑：`remember(displayText, searchQuery)`，非空 query 用 `Regex(Regex.escape(searchQuery), RegexOption.IGNORE_CASE).findAll(displayText)` 取所有 `IntRange`；按字面量匹配（不把输入当正则），不区分大小写，基于当前 `terminalPlainText` 的可见文本（已去除控制序列）。
- 高亮逻辑：用 `buildAnnotatedString` 将每个匹配区间包在 `SpanStyle(background = DshColors.accent.copy(alpha = 0.32f))` 中，其余原样输出；仍是同一个垂直滚动 `Text`，不改终端输出内容/光标模型。空查询或无匹配时保持普通文本。
- 清空按钮仅清 query，不关闭搜索栏；标题栏放大镜再次点击关闭搜索并清 query；终端重连/输出刷新时搜索栏状态保持。
- 真机验证（v0.650.0，emulator-5556，debug 构建，临时 ADBKeyboard）：
  - 展开后标题按钮 desc 从「搜索终端」变「关闭终端搜索」；搜索框 EditText `focused=true`。
  - 输入 `IRM` → 输入框 text=IRM，计数 `1 处`，截图 `docs/reference/android-screens/terminal-search-irm-1080.png`（1080×2400，77033B，sha256 61340af2…）；图中 `aXbcdef|IRM` 的 IRM 有高亮底色。
  - 点「清空终端搜索」→ EditText text空，计数与清空按钮消失，搜索栏仍开。
  - 输入小写 `replace` → 计数 `1 处`（不区分大小写匹配 REPLACE）。
  - 输入 `zzz` → `无匹配`。
  - 点放大镜关闭 → 经 Back 收起侧栏再打开终端，标题只显示「搜索终端」（无搜索栏/计数/清空按钮），原 IRM/REPLACE 终端内容仍完整；重新点放大镜可再次展开。
  - 测后 Gboard 恢复、ADBKeyboard disable+uninstall、临时 APK 删除；`node tools\ui-smoke.mjs` → **16 PASS 行 / exit0**（terminal-cleared 分支，因先前真实 PTY 测试已 Clear-Host）。
- 质量门：168 JVM 单测、assembleDebug、lintDebug 通过；ROLE-AUDIT **total=181 withRole=173 intentional=8 PASSED**（新增两个带 Role 的可点按钮）。无新单测断言（Compose UI）。
- 限制：首版只做可见全文的匹配计数与高亮，**无上一处/下一处跳转、无自动滚动到匹配、无正则/大小写开关、无跨行重组语义**；搜索不覆盖已丢弃的控制串；文本非常大时每次 query/displayText 变更会重新扫描。它是搜索高亮视图，不是完整终端搜索器。

## v0.651.0 第 540 轮：终端搜索开关纳入 ui-smoke（自动回归）

- `tools/ui-smoke.mjs` 在现有 terminal-cleared/banner 校验后新增两步（不需要文本输入）：
  - 固定点 tap(437,50) 打开搜索 → `check('terminal-search-open', dump(), ['关闭终端搜索'])` PASS。
  - 再 tap(437,50) 关闭 → `check('terminal-search-closed', dump(), ['搜索终端'])` PASS。
- 当前完整 `node tools\ui-smoke.mjs` 输出 **18 PASS 行 / exit0 / UI-SMOKE PASSED**（新增terminal-search-open/closed；此前16行）。终端此次仍清屏走 terminal-cleared；不依赖ADBKeyboard/Gboard。空query placeholder UIAutomator未暴露，因此smoke只断言箭头toggle；输入/计数/无匹配/清空仍为v0.650手动真机验证。

## v0.654.0 第 543 轮：上一处/下一处匹配、当前项高亮、近似自动滚动

- 状态新增 `searchMatchIndex`、`terminalViewportPx`；`currentSearchIndex` 按 `searchRanges` 夹取（空=0）。query 改变 `LaunchedEffect(searchQuery)` 归零；清空/关闭也归 zero。
- 搜索栏计数由 `N 处` 改为 `当前/N`（如 `1/2`、`2/2`）；有匹配时新增两个 Role.Button 箭头（`DshIcons.chevronDownOutlineRegular`）：
  - 上一处：`(currentSearchIndex - 1 + size) % size`，contentDescription「上一处匹配」，图标旋转180°；
  - 下一处：`(currentSearchIndex + 1) % size`，contentDescription「下一处匹配」。
  - 无匹配时不显示箭头，只显示「无匹配」+清空。
- 高亮：所有匹配仍用 accent α=.32 背景；当前 `currentSearchIndex` 的匹配背景 α=.68，可辨别当前项。
- 自动滚动（近似）：`LaunchedEffect(searchRanges,currentSearchIndex,searchOpen,terminalViewportPx)` 在搜索开且有匹配时 delay32ms，按匹配起点前换行数 × 终端行高（terminalFontSize×1.423）加 top padding，目标约为视口中线，`animateScrollTo(coerceAtMost(scroll.maxValue))`。这个估算基于 terminalPlainText 行（已含终端换行）+ Compose Text 行高，非精确文本布局测量；极长折行可能偏差。
- 原自动滚底 `LaunchedEffect(displayText)` 改为 keys `(displayText,searchOpen,searchQuery)`，仅在 `!searchOpen || searchQuery.isEmpty()` 时滚到底；否则由匹配滚动 effect 接管。终端内容区 Box 加 `onSizeChanged { terminalViewportPx = it.height }`。
- 真机验证（emulator-5556，debug build，临时 ADBKeyboard）：
  - 搜索 `cdef` 命中 aXbc**def**|IRM 与 aYc**def**|REPLACE 两条，计数 `1/2`，content-desc 同时出现「上一处匹配」「下一处匹配」。
  - 点下一处（bounds center≈940,150）→ `2/2`，截图 `docs/reference/android-screens/terminal-search-next-2of2-1080.png`（1080×2400，78703B，sha256 45c183f2…），当前第二处高亮更深；再点下一处 → `1/2`（循环）；点上一处 → `2/2`（反向循环）。
  - 关闭搜索、恢复 Gboard、卸载 ADBKeyboard、删除临时 APK；`node tools\\ui-smoke.mjs` → terminal-search-open/closed + 全部18 PASS行/exit0。
- 质量门：168 JVM单测、assembleDebug、lintDebug通过；**ROLE-AUDIT total=183 withRole=175 intentional=8 PASSED**（新增两个带Role的箭头）。
- 未单独验证：构造远离当前视口的匹配来实测自动滚动落点；折行/长输出精度；键盘输入搜索本身v0.650已验。

## v0.655.0 第 544 轮：远距离匹配自动滚动实测通过（补 v0.654 未验项）

- 重新启用临时 ADBKeyboard，在真实 cmd.exe 终端输入 `for /L %i in (1,1,120) do @echo LINE%i` 生成 `LINE1`…`LINE120`；随后打开终端搜索输入 `LINE42` → 计数 `1/1`、显示上一处/下一处匹配按钮。
- 真机截图 `docs/reference/android-screens/terminal-search-autoscroll-line42-1080.png`（1080×2400，121651B，sha256 0f3d0f00…）：搜索栏下可见 `LINE20` 到 `LINE57`，`LINE42` 位于视口中部且有深色高亮背景。说明自动滚动估算（匹配起始换行数×terminalFontSize*1.423 + top padding − 视口半高）确实把远处匹配带入视口，而非只停在底部。
- uiautomator 同时读到搜索输入 `LINE42`、`1/1`、content-desc 上一处/下一处匹配；终端全文节点仍含全部输出，因此视口位置用截图确认。测试后 Gboard恢复、ADBKeyboard disable+uninstall、临时APK删除；force-stop/start → ui-smoke **18 PASS 行 / exit0**。
- 无 app 代码变更；168单测/assemble/lint；ROLE-AUDIT183/175/8。极端折行文本的滚动估算精度仍未单独验证。

## v0.656.0 第 545 轮：区分大小写 Aa / 正则表达式 .* 开关与无效表达式提示

- 状态：`searchCaseSensitive`、`searchUseRegex` 默认 false。搜索栏固定显示两个可选按钮（空/无匹配时也可切）：
  - `Aa`：点击取反 `searchCaseSensitive`，开时文字用 accent；contentDescription「区分大小写：开/关」，Role.Button。
  - `.*`：点击取反 `searchUseRegex`，开时 accent；contentDescription「正则表达式：开/关」，Role.Button。
- 匹配计算：`remember(displayText, searchQuery, searchCaseSensitive, searchUseRegex)` 返回 `Result<List<IntRange>>?`：
  - query 空→null；
  - pattern = 正则开 ? searchQuery : `Regex.escape(searchQuery)`；
  - options = 大小写开 ? emptySet() : setOf(IGNORE_CASE)；
  - `runCatching { Regex(pattern, options).findAll(displayText).map{it.range}.toList() }`；异常→错误状态。
  - query/大小写/正则任一改变，`searchMatchIndex` 重置0（LaunchedEffect keys 三者）。
- 状态提示：`searchInvalid -> 表达式无效`；有效空→无匹配；有匹配→当前/总数。无效表达式时不显示上一处/下一处按钮、不高亮任何区间（`highlightedTerminal` 判断新增 `searchInvalid`）且不会崩溃。
- 真机验证（emulator-5556、临时 ADBKeyboard、现有 LINE1…120 终端输出）：
  - 默认忽略大小写：输入 `line42` → `1/1`；点 Aa（desc变「区分大小写：开」）→ `无匹配`；输入大写 `LINE42`（case on）→ `1/1`。
  - 点 `.*`（desc「正则表达式：开」），输入 `LINE4[0-2]` → `1/3`，截图 `docs/reference/android-screens/terminal-search-regex-1080.png`（1080×2400，124837B，sha256 4fc27388…）显示 LINE40/41/42 三处高亮，其中 LINE40 为当前更深高亮；Aa与.*均accent。
  - 输入单独 `[` 于正则模式→ `表达式无效`，无匹配导航箭头、无崩溃；无旧高亮。
  - 测后 Gboard恢复、ADBKeyboard卸载、临时APK删除、force-stop/start→`node tools\\ui-smoke.mjs` 18 PASS行/exit0（terminal-search-open/closed仍通过）。
- 质量门：168单测、assembleDebug、lintDebug通过；**ROLE-AUDIT total=185 withRole=177 intentional=8 PASSED**（新增Aa/.*两个Role.Button及content-description语义标记）。无新单测（Compose UI）。
- 限制/注意：非法正则只显示中文提示，不显示具体错误位置；逐字符输入正则过程中会暂时显示无效；正则基于全文已显示plain text，可能跨行匹配并高亮含换行区间；ASCII 大小写折叠（Kotlin Regex IGNORE_CASE），复杂 Unicode 折叠未验证。

## v0.657.0 第 546 轮：ui-smoke 同时断言 Aa / .* 默认标签

- `tools/ui-smoke.mjs` 的 `terminal-search-open` check 从仅断言「关闭终端搜索」扩展为 `['关闭终端搜索','区分大小写：关','正则表达式：关']`，无需输入法；确认 v0.656 新选项按钮在打开搜索时默认关且可被无障碍树读取。
- 完整运行 `node tools\\\\ui-smoke.mjs` → **18 PASS 行 / exit0**；该行 PASS输出包含三个标签。未自动点击切换 Aa/.*，切换与 regex/无效表达式行为仍由 v0.656 真机手动验证。

## v0.658.0 第 547 轮：ui-smoke 自动点按验证 Aa / .* 开关往返

- 新增 `boundsOfDesc(xml, desc)` helper（与 boundsOfText 同法解析 content-desc 中心），在搜索打开后用无障碍标签定位 Aa / .* 按钮，无需输入法或键盘。
- 流程：打开搜索（默认关）→ tap boundsOfDesc「区分大小写：关」→ PASS terminal-search-case-on `区分大小写：开` → tap boundsOfDesc「区分大小写：开」→ PASS terminal-search-case-off `区分大小写：关`,`正则表达式：关` → tap boundsOfDesc「正则表达式：关」→ PASS terminal-search-regex-on `正则表达式：开` → tap boundsOfDesc「正则表达式：开」→ PASS terminal-search-options-restored `区分大小写：关`,`正则表达式：关` → 再点头部放大镜关闭 → terminal-search-closed。
- 完整 `node tools\\ui-smoke.mjs` → **22 PASS 行 / exit0 / UI-SMOKE PASSED**（v0.657为18行，本版新增4行）。仍不自动输入 query；匹配结果/无效表达式仍需手动真机(v0.656)。
