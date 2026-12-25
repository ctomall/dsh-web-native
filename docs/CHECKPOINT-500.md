# CHECKPOINT-500（第 500 进度轮 / 2026-12-24）

## 当前版本与验收基线

- 最新已发布：**v0.610.0 / versionCode 611**（docs-only；workflow `51505271208` success）。
- latest manifest：versionName `0.610.0`，versionCode `611`，size `11985074`，sha256 `2a0593db76095217edc1247375077abdd08387fcf2e1fe382b8a0ca8413d1704`。
- JVM 单测 **156**；`:app:testDebugUnitTest :app:assembleDebug :app:lintDebug` 通过。
- ROLE-AUDIT：`total=179 withRole=171 intentional=8 PASSED`；已接入 release.yml。
- 真机 `node tools\ui-smoke.mjs` → 16 PASS 行 / exit0（emulator-5556、debug `dev.dsh.webnative.debug`）。
- README / STATUS / PROGRESS / version.properties / git 标签同步；`main...origin/main` 的 `git status -sb` 干净。
- Timeline 树 `tree-23fda552dba66d60` 仍 8 个 pending，因 500 task 上限无法新增 leaf；最新证据写 PROGRESS / STATUS 及本文件。

## 本轮段（v0.582–v0.610）重要增量

### AutoReview / JSON 校验

- v0.582：app `testImplementation("org.json:json:20231013")`（仅 JVM），AutoReviewDenialTest +3 函数总143→146：root tool/result 结构化 Error 映射、非 String reason 降级、PTC inner dispatch 参数/content/error/顺序。
- v0.586：root 与 PTC 分支仅在 **isError=true** 时走 `isAutoReviewDenied`，防止正常结果同名 error 误判；新增真 JSON 回归总147。
- 限制：仍 synthetic records；Host experimental auto-review bundle 仍禁用，无真实 denial / PTC 设备截图；AutoReviewFailedError / dispatch-start / 嵌套树未做。

### 状态语义 / 无障碍

- v0.583：PluginsContent 5 个开关改 `toggleable`（安装后启用/保存精确版本 Role.Checkbox；bundle/plugin/example Role.Switch），真机 checkable=true 节点 8 个。
- v0.584：Automation 筛选、右栏终端筛选、文件预览 tab 改 `selectable(selected=…,Role.Tab)`；Trajectory 只看工具改 `toggleable(value,Role.Checkbox)`。真机选中/复选属性验证。
- v0.586–591 起持续实测 selected/checked 动态翻转：自动化筛选「已暂停」selected 移节点、轨迹 checkbox false↔true、终端筛选 selected 移到已结束、文件 A/B 多 tab selected 随切换移动、自动化新建 4 组12项改 Role.RadioButton checked（每小时→每天、上海→东京）。
- v0.588：给 selectable/toggleable 追 contentDescription 的尝试造成额外节点，已回滚未发布；仍无 TalkBack 实测。
- 限制：uiautomator 不显示具体 Role，名称合并/朗读未做；不能宣称 TalkBack 完整可用。

### TIFF 多页与恢复

- v0.593：TiffImage.pageCount、预览多页提示；v0.594–598：IFD 链/环/越界/负 pageIndex/损坏页单测加固，总到153。
- v0.595：真正翻页 `decodeTiffArgb(data,pageIndex)` + 上一页/下一页/第X/N页 Role.Button；真机64×32两页红→绿，边界 disabled，截图 `tiff-pager-page1-1080.png` / `tiff-pager-page2-1080.png`。
- v0.596：多页图片 contentDescription 跟当前页；v0.597：边界按钮 enabled 属性翻转复核。
- v0.599：同 path 翻页复用 bytes 缓存（log all3/network1/cached1）；v0.600：TIFF state 改 remember(scopeId,path) 隔离工作区；v0.602：每个文件 tab 独立记住 TIFF 页码（A第2→B第1→回A仍第2；字节缓存不跨tab）。
- v0.603：记住的页重读后不存在则回第1页（不静默回退损坏页）；`tiff-shrink-fallback-1080.png`。
- v0.604：抽 `TiffPageResult` / `decodeTiffPageOrFirst` helper + 单测；v0.605：损坏页（compression=99）返回 null 但 count2 的断言；v0.606：损坏页错误页新「返回第 1 页」Role.Button，真机 error→tap恢复第1/2，截图 `tiff-corrupt-page-recovery-1080.png`，ROLE-AUDIT 增到179/171。
- v0.610：真机关 tab→重开回第1/2 验证；关闭 × clickable bounds[385,83][511,192]中心448,137。v0.609 之后 156 单测（末次单测增量是终端 tab，不是TIFF）。
- 限制：每次只解所选页，页缓存仅 bytes 非位图；压缩/复杂多页仍依 base TIFF 支持范围；无 TalkBack。

### 终端控制序列

- v0.607：CSI REP（`ESC[nb` 重复前一可打印字符）抽 emitPrinted；JVM 单测 total154，覆盖 SGR 后仍保留目标、宽字 cols5 换行、emoji 代理对、无前字符；未做真实 PTY 截图。
- v0.608：8-bit C1 映射（0x9B CSI、0x9D OSC、0x9C ST、0x84 IND、0x85 NEL、0x8D RI）复用 ESC 状态机，total155。
- v0.609：CSI I（CHT）/ CSI Z（CBT）固定 8 列 tab stops，columns 夹取/autoWrap/回退/col0边界断言，total156。
- 限制：C1 仅上述子集；tab stops 不支持 HTS/TBC；这些仅 JVM 文本模型，CI/冒烟回归未覆盖真实 PTY 的 REP/C1/CHT/CBT。

## 仍 pending（8 个）

1. gap-settings：账号成功路径/登录 UI；provider/advanced 可编辑；快捷键真实编辑；多语言；预设编辑流程；ZIP 等未验。
2. gap-files：真 BIFF xls；office 样式/图片/复杂合并视觉等（TIFF多页基础翻页已做，复杂压缩/多页未真机）。
3. gap-motion：正常时长/easing/菜单 fade/tab/dialog/滚动动效录屏。
4. gap-tools：每类型独立工具卡、终端搜索视图等。
5. accept-screens：更多错误态/无障碍/TalkBack 等。
6. accept-motion：同 gap-motion。
7. gap-plugins：请求级进度、approvedBuilds 受限真机、文件选择器、Host pnpm 中断回滚。
8. gap-terminal-future：完整 VT、复杂 grapheme/pending-wrap、设备应答、更多真机 ANSI。

## 环境与发布操作备忘

- 工程目录：`C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`（main）。cwd 可能是 F:\dsh-app，命令要显式 cd。
- 参考 Host：`http://127.0.0.1:53999`，隔离 `DSH_HOME=C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\.tmp\dsh-ref-home`。隔夜可能需以 dsh runtime `web --no-open --port 53999` 重启（此前 pid36988）；`adb reverse tcp:53999 tcp:53999` 必须存在。
- 每版流程：改代码/文档 → `node tools/clickable-roles-audit.mjs` → bump `node tools\\bump-version.mjs minor` → gradle 三任务 → commit main → tag -a → push 二者 → `gh run watch <id> --repo ctomall/dsh-web-native --exit-status --interval 10` → 下载 latest `update.json` 读 version/sha/size → 回填 docs → commit/push docs → 确认 `git status -sb` 同步干净。
- 若本地 github TLS/gh 失败：可用 web_fetch GitHub API `.../actions/runs/<id>?refresh=N` 和 `.../releases/latest?refresh=N` 核对 status/conclusion/asset digest；docs commit 可能暂时本地 ahead，下一轮务必推上去。
- 模拟器 emulator-5556，debug `dev.dsh.webnative.debug`，可 `adb -s emulator-5556 install -r app\\build\\outputs\\apk\\debug\\app-debug.apk`、force-stop/start 后等约15s；ui-smoke自带 restart/heal。临时 probe 放 Host workspace 根目录后用 uiautomator/tab上下滚动定位，测试后删除。
- uiautomator text 坐标有时有 padding（如 pager 上一页bounds高度126）；点击取文本范围或中心；必要时用 dump 的 `selected`, `checked`, `enabled`, `content-desc` 作证据。
- Timeline 500 task 上限：不要重复新增；可更新现有 note 或把新证据写 PROGRESS/STATUS/新文档。
- goal `goal-6616c633-f33d-46c6-9282-cd02a78449bc` 保持 active；8 pending 且大量验收/能力未全，不能标 complete。

## v0.612.0 第 501 轮：clean 构建复核（无代码修改）

- 在 v0.611.0 检查点之后执行 `.\gradlew.bat clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --console=plain` → `BUILD SUCCESSFUL in 4s`（54 actionable tasks，26 executed/28 from cache）；重建 test-results 汇总 `tests=156`，无失败。
- 安装 clean 后重建的 `app-debug.apk`（adb emulator-5556）→ force-stop/start 等15s → `node tools\ui-smoke.mjs` → `UI-SMOKE PASSED`，16 PASS行 / exit0。
- 本轮仅验证 clean 产物（app 代码与 v0.611 相同，v0.611 是 docs-only；最近真实代码 v0.609 terminal CHT/CBT），无新功能/新测试断言/新截图。

## 第 510 轮补记（v0.620.0）

- 总 JVM 单测增到 **163**；终端新增 v0.617 孤立 ST 忽略、v0.618 NUL/DEL raw 清理、v0.619 未处理 ISO controls 忽略、v0.620 ESC c 全复位清 `lastPrinted` 修 REP 状态泄漏；ROLE-AUDIT仍179/171/8；最近发布 v0.620.0 code621 size11985074 sha256 6f8f362d…。无真实 PTY。

## 第 511 轮补记：尝试真实 PTY 验证失败于 ADB 文本注入（非终端逻辑结论）

- 状态：在安装 v0.620 debug 的 emulator-5556，ui-smoke 后打开右侧栏，找运行中终端 `cmd.exe` 点击附着成功；终端输入框 `android.widget.EditText` bounds `[58,2272][864,2398]`，tap(400,2330) 后 focused=true。
- 尝试 `adb -s emulator-5556 shell input text 'echo%shi'` →1s后输入框 text 仍空；此前 file search 的 BasicTextField 也出现同样情况。`ime list -s` 只有 Gboard LatinIME（另有语音IME），default_input_method=Gboard；dumpsys 曾显示 mInputShown=true。未发送命令，终端输出未改变，无 PTY 验证结果；随后 force-stop/restart app 恢复干净状态。
- 结论：不能把 ADB `input text`/keyevent 在该模拟器上的无效果直接归因到 app 或 terminal parser；真实 PTY 的 REP/C1/CHT-CBT/DCS/OSC 等仍仅 JVM 单测，未拿真机截图。后续若要真机验证终端输出，考虑用 ADBKeyboard/inputconnection instrumentation/直接 Host RPC 或 shell 向终端发送输出，而不是假定 input text 可用。
- 未改 app 代码；该轮仅环境/验收记录。

## 第 512 轮补记（v0.623.0）：最新终端改动后的 clean 复核

- 执行 `gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 5s（54 actionable tasks，26 executed/28 from cache）；重建测试结果合计 163 tests，无失败。
- 安装 clean 重建的 debug APK（emulator-5556）→ force-stop/start 15s → `node tools\\ui-smoke.mjs` → UI-SMOKE PASSED（16 PASS行/exit0）。
- 覆盖了 v0.607–620 后 REP / C1 / CHT-CBT / DCS-OSC / ST / NUL-DEL / ISO controls / RIS 状态修复之后的新源码，非增量缓存假绿。无代码改动，仍无真实 PTY 验证。

## 第 517 轮补记（v0.628.0）

- 最近发布：**v0.627.0 / versionCode 628**（docs-only，workflow `51527458159` 成功，sha256 `83900e67b0c24ed46853b5a7d4f2a2adc68ccfb1ba8df8e4af0c9ff127e55350`，size 11985078）。
- 当前单测 **164**，ROLE-AUDIT 179/171/8，ui-smoke16；`main...origin/main` 同步。CHECKPOINT 顶部历史数字保留为第500轮当时；以本补记与 STATUS 顶部当前数字为准。
- 新增终端回归：v0.625 未知 ESC 完整序列消费；v0.626 截断 ESC / 未完成 CSI 吞到输入末尾；均 JVM。VT 矩阵已刷新到 v0.626/164。无真实 PTY。

## 第 519 轮补记（v0.630.0）：HTS/TBC 自定义 tab stop 改动后 clean 复核

- `gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 5s（54 actionable tasks，26 executed/28 from cache），重建结果 **165 tests**。
- 安装 clean APK → force-stop/start → 15s → ui-smoke PASSED（16 PASS 行/exit0）。无新代码变化。

## 第 521 轮补记（v0.632.0）

- 当前最近发布 **v0.631.0 / versionCode 632**：workflow `51532332652` completed/success attempt1；manifest size11985074，sha256 `f431d2cbc1ca65a5795997ff009f52b74346b0664098178ae551f6c07541c42e`。当前 JVM 单测165（含 HTS/TBC、CHT 与 custom stop、TBC 只清当前 custom 的断言），ROLE-AUDIT179/171/8，ui-smoke16。

## 第 523 轮补记（v0.634.0）：真实 PTY 验证突破

- 安装临时 ADBKeyboard 后成功向终端 EditText 注入 PowerShell encoded command；真实 PTY 输出经 uiautomator 显示 `aaaa|REP`、`012345X|HTS+CHT`，截图 docs/reference/android-screens/terminal-rep-hts-real-1080.png（67397B，sha25686f80b89…）。REP、HTS、CHT 的真实 PTY 限制解除；C1 `[char]155` 在 Windows 控制台变 `?`，C1 仍 JVM-only。
- 已恢复 Gboard、卸载 ADBKeyboard、删临时 APK；清屏终端无 banner导致一次smoke失败，关闭后smoke新建终端再跑16 PASS。无 app 代码变化。

## 第 524 轮补记（v0.635.0）：真实 PTY 再验证 OSC/DCS/默认 CHT/CBT

- 重装临时 ADBKeyboard → PowerShell encoded command → cmd PTY；输出 OSC:XY、DCS:AB、01234567X9|CHT、01234567X9abcdefgh|CBT；截图 terminal-osc-dcs-cht-cbt-real-1080.png（84120B，sha256 c68ab49a…）。C1 char155 或 raw0x9B 经Windows控制台均变?，仍仅JVM。
- Gboard/默认IME 恢复、ADBKeyboard卸载、tmp APK删除；关闭清屏终端后ui-smoke16 PASS；无app代码165单测。

## 第 525 轮补记（v0.636.0）：真实 PTY TBC 与 RIS tab reset

- 真机 uiautomator：`12345678        X|TBC`（TBC清默认8后CHT跳16）截图 terminal-tbc-cleared-default-real-1080.png (66606B sha db990c61…)；ESC c RIS后 `a       X|RIS`（tab恢复默认8）截图 terminal-ris-restores-tabs-real-1080.png (63736B sha79a4c9b8…)。Gboard恢复/ADBKeyboard卸载/临时APK删，关闭清屏终端后ui-smoke16 PASS；无app代码165单测。

## 第 526 轮补记（v0.637.0）

- 新增 `docs/REAL-PTY-VERIFICATION.md` 固化 ADBKeyboard→PowerShell encodedCommand→cmd PTY 的验证步骤、已验证输出/截图哈希、C1 Windows `?` 限制与测后 IME/终端清理清单，避免后续重复踩坑。
- 当前最近 v0.636.0/code637/sha93f9792c…；165单测、ROLE-AUDIT179/171/8、ui-smoke16；真实PTY已验REP/HTS+CHT/OSC/DCS/默认CHT/CBT/TBC/RIS。

## 第 527 轮补记（v0.638.0）

- 真实 PTY 再验 TBC3 清空全默认→`Xbc|TBC3`（screenshot 64486B sha03e4fd6c…）和 TBC3 后 HTS 在 col6 加 custom→`012345X|HTS-after-TBC3`（67922B sha fcf3024d…）。Gboard恢复/ADBKeyboard卸载/tmp APK删/关旧清屏终端→ui-smoke16 PASS；无app代码165单测。

## 第 530 轮补记（v0.641.0）

- Timeline `gap-terminal-vt-remaining`/`gap-terminal`/`accept-screens` notes滚到 v0.640：真实PTY已验证 REP/HTS+CHT/OSC/DCS/默认CHT/CBT/TBC清默认/RIS/TBC3清空/HTS-after-clear（6张截图），C1仅JVM；ui-smoke终端Clear-Host fallback经真实cls后16 PASS。
- 最近发布 v0.640.0 / code641 / size11985074 / sha81e225435f1fc0b81714b1329270ed523ed86b588091c86cfa40a2643ca29ba1；165测试，ROLE-AUDIT179/171/8，ui-smoke16。

## 第 533 轮补记（v0.644.0）

- HPR/HPA/VPR 真机验证：abc 2a→abc__X|HPR；abcdef 3`→abXdef|HPA；a\nb\nc 2e→a\nb\nc\n\n_X|VPR。截图 terminal-hpr-hpa-real-1080.png（68034B sha5c942d1e…）、terminal-vpr-real-1080.png（64611B sha1f2f4262…）。恢复Gboard/卸载ADBKeyboard/删APK；清屏终端ui-smoke16 PASS。无app代码167单测。

## 第 534 轮补记（v0.645.0）：HPR/VPR/HPA 后 clean 复核（先遇 Gradle lint-cache 锁）

- 首次 `gradlew clean ...` 失败：`:app:clean FAILED`，`java.io.IOException Unable to delete app\build`，子项 `app\build\intermediates\lint-cache\lintAnalyzeDebugUnitTest\migrated-jars\androidx.compose.runtime.lint.RuntimeIssueRegistry-...jar` 被占用（疑似 Gradle daemon 持有）。不是源码/测试失败。
- `gradlew --stop` → 1 Daemon stopped → 等2s → `gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 18s，54 tasks（26 executed/28 from cache），**tests=167**。
- 安装 clean APK→force-stop/start→15s→`node tools\ui-smoke.mjs`→terminal-cleared + 其余15项 PASS，**16 PASS行/exit0**。无新 app 代码。

## 第 535 轮补记（v0.646.0）

- Timeline `gap-terminal-vt-remaining`/`gap-terminal`/`accept-screens` notes滚到 v0.645：167单测；新增 CSI a/e HPR/VPR (v0.642)、CSI ` HPA (v0.643)、真实PTY HPR/HPA/VPR (v0.644)；真实PTY截图共8张；ui-smoke terminal-cleared 在真实cls与clean APK后均16 PASS（v0.640/645）。仍缺SGR实际渲染/复杂grapheme/pending-wrap/设备应答/TalkBack等。
- 最近发布 v0.645.0/code646/sha656de9da…/size11985078；README当前版本行/最新入口已修正为v0.645.0。无app代码改动。


## 第 537 轮补记（v0.648.0）

- IRM真机验证：4h插入X→aXbcdef|IRM；4l后替换Y→aYcdef|REPLACE。截图terminal-irm-real-1080.png 70150B sha7b1c178f…。恢复Gboard/卸载ADBKeyboard/APK删；清屏终端ui-smoke16 PASS。无app代码168单测。

## 第 538 轮补记（v0.649.0）

- Timeline `gap-terminal-vt-remaining`/`gap-terminal`/`accept-screens` notes滚到 v0.648：168单测；新增 CSI a/e HPR/VPR、CSI ` HPA、CSI 4h/4l IRM插入/替换；真实PTY验证 HPR/HPA/VPR及IRM（aXbcdef|IRM、aYcdef|REPLACE）；真实PTY截图共9张。仍缺 SGR实际渲染/复杂grapheme/pending-wrap/设备应答/TalkBack等。
- 最近发布 v0.648.0/code649/sha b4b1c101…/size11985078；README已回填v0.648。无app代码变更。

## 第 541 轮补记（v0.652.0）

- Timeline `gap-tools` note更新：v0.650 终端搜索高亮视图已做（放大镜、全文忽略大小写Regex.escape、N处/无匹配、AnnotatedString高亮、清空；真机IRM=1处截图terminal-search-irm-1080.png；清空/小写replace无匹配/关闭复位），v0.651 ui-smoke自动 terminal-search-open/closed、18 PASS。仍缺上一处/下一处/自动滚动、正则/大小写开关、每类型独立工具卡。
- 最近发布 v0.651.0/code652/size11985074/sha e3421d86…；168单测，ROLE-AUDIT181/173/8，ui-smoke18。

## 第 542 轮补记（v0.653.0）

- Timeline gap-tools/accept-screens notes：记录v0.650搜索高亮截图 terminal-search-irm-1080.png，v0.651 ui-smoke增 terminal-search-open/closed后总18 PASS/exit0，v0.652 docs同步。
- 最近发布 v0.652.0/code653/size11985078/sha059c216b…；168单测，ROLE-AUDIT181/173/8，ui-smoke18。

## 第 544 轮补记（v0.655.0）

- 补验v0.654自动滚动：120行LINE输出中搜索LINE42→1/1，截图terminal-search-autoscroll-line42-1080.png（121651B sha0f3d0f00…）显示LINE20–57且LINE42居中高亮。恢复Gboard/ADBKeyboard卸载/APK删→ui-smoke18 PASS；无app代码168单测。

## 第 548 轮补记（v0.659.0）：终端搜索选项/高亮 UI 后 clean 复核

- `gradlew --stop` → 1 Daemon stopped；`gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 19s；54 tasks，26 executed / 28 from cache；tests=168。
- 安装 clean APK → force-stop/start → 15s → `node tools\\ui-smoke.mjs` → 完整 UI-SMOKE PASSED / exit0；terminal-search-open（含Aa/.*默认关）、case-on/off、regex-on、options-restored、closed 等共 **22 PASS 行**。
- 无 app 代码变更；ROLE-AUDIT185/177/8。

## 第 553 轮补记（v0.664.0）：XLSX会计/转义修复后 clean 复核

- `gradlew --stop` → 1 Daemon stopped；`gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 19s；54 tasks，26 executed / 28 from cache；**tests=171**。
- 安装 clean APK → force-stop/start → 15s → `node tools\\ui-smoke.mjs` → 完整 UI-SMOKE PASSED / exit0，22 PASS 行（含 terminal-search-open/case-on/off/regex-on/options-restored）。
- 无 app 改动；ROLE-AUDIT185/177/8。v0.660–663 XLSX内置会计37–44、货币5–8负括号与转义括号字面量均从clean产物通过。

## 第 556 轮补记（v0.667.0）：XLSX引号/转义字面量重构后 clean 复核

- `gradlew --stop` → 1 Daemon stopped；`gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 15s；54 tasks，26 executed / 28 from cache；**tests=173**。
- 安装 clean APK → force-stop/start → 15s → `node tools\\ui-smoke.mjs` → 完整 UI-SMOKE PASSED / exit0，22 PASS 行。
- 无 app 代码变更；ROLE-AUDIT185/177/8。v0.665引号前后缀及v0.666转义/控制符分离修复均从 clean 构建通过。

## 第 557 轮补记（v0.668.0）

- 真机XLSX格式探针：openpyxl生成numfmt-probe.xlsx（内置ID5/7/37/39/41/42/44+custom164–168），app预览uiautomator显示所有正负/零/货币/引号单位/转义百分号数字符合预期，截图xlsx-accounting-formats-real-1080.png 178031B sha cf6cdf90…。测后删除probe；ui-smoke22 PASS；无app代码173单测。

## 第 558 轮补记（v0.669.0）

- 最近发布 v0.668.0 / code669 / size11985078 / sha793e75d0324c0236df1191afe404610e6d2386fbbe343ba4e57b95a8bfcf6e8e；173单测、ROLE-AUDIT185/177/8、ui-smoke22。
- 已做真机openpyxl探针：ID5/7/37/39/41/42/44+custom164–168→预期数值全部一致，截图xlsx-accounting-formats-real-1080.png（178031B sha cf6cdf90…）；probe删除、用户workspace根保持干净。

## 第 560 轮补记（v0.671.0）：货币符号位置重构后 clean 复核

- `gradlew --stop` → 1 Daemon stopped；`gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 15s；54 tasks，26 executed / 28 from cache；**tests=174**。
- 安装 clean APK → force-stop/start → 15s → `node tools\\ui-smoke.mjs` → 完整 UI-SMOKE PASSED / exit0，22 PASS 行。
- 无 app 代码变更；ROLE-AUDIT185/177/8。v0.670更多货币/引号转义货币位置修复从 clean 构建通过。

## 第 561 轮补记（v0.672.0）

- 真机XLSX第二探针numfmt-probe2.xlsx：dong/baht/peso前缀后缀、quotedDong、quotedHryvnia、escapedDollar、dollarParenNeg全部符合预期（₫1,234.50、1,234.50 ฿、₱1,234、1234.50 ₴、$1,234、($1,234.50)）。截图xlsx-currency-symbols-real-1080.png115099B sha9a2bdb22…。probe删除；ui-smoke22 PASS；无app代码174单测。

## 第 562 轮补记（v0.673.0）

- 复核当前 main干净、workspace根无numfmt-probe*.xlsx残留。最近v0.672.0/code673/size11985078/sha fc4fca481814f1e34fd4c06027c6f8670a7af089b244aa7592625545b3b4beff；174单测、ROLE-AUDIT185/177/8、ui-smoke22；真机XLSX探针二截图xlsx-currency-symbols-real-1080.png已入库。

## 第 564 轮补记（v0.675.0）：XLSX双引号字面量解析后 clean 复核

- `gradlew --stop` → 1 Daemon stopped；`gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 15s；54 tasks，26 executed / 28 from cache；**tests=174**。
- 安装 clean APK → force-stop/start → 15s → `node tools\\ui-smoke.mjs` → 完整 UI-SMOKE PASSED / exit0，22 PASS 行。
- 无 app 代码变更；ROLE-AUDIT185/177/8。v0.674双引号字面量解析从 clean 构建通过。

## 第 568 轮补记（v0.679.0）：XLSX locale 括号货币解析后 clean 复核

- `gradlew --stop` → 1 Daemon stopped；`gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` → BUILD SUCCESSFUL in 19s；54 tasks，26 executed / 28 from cache；**tests=175**。
- 安装 clean APK → force-stop/start → 15s → `node tools\\ui-smoke.mjs` → 完整 UI-SMOKE PASSED / exit0，22 PASS 行。
- 无 app 代码变更；ROLE-AUDIT185/177/8。v0.678 locale bracket解析从 clean 构建通过。

## 第 569 轮补记（v0.680.0）

- 隔夜重启后参考Host持久化旧会话404；ui-smoke部分失败（不能记PASS）。文件浏览正常，openpyxl locale-currency探针真机显示euro€1,234.50、yen¥1,234、usdUSD1,234、placeholderDollar$1,234、plainDollarNeg($1,234.50)，截图xlsx-locale-currency-real-1080.png 90157B sha150b02da…。probe删除；175单测/assemble/lint；ROLE-AUDIT185/177/8；待环境恢复复跑smoke。
