# 选择/勾选控件的 selected / checked 状态语义（v0.584.0，第 473/586 轮）

- 之前部分筛选用 `clickable(role = Role.Tab/Button)` 只有角色没有选中状态；本轮改成语义更完整的 Compose API：
  - `AutomationContent.kt`：顶部筛选 `clickable(role=Role.Tab)` → `selectable(selected = filterIndex == index, role = Role.Tab) { filterIndex = index }`，新增 `foundation.selection.selectable` import；
  - `RightSidebarContent.kt`：终端状态筛选 → `selectable(selected = terminalFilter == index, role = Role.Tab)`；文件预览多 tab Row 已有 `val active = tab == path`，改 `selectable(selected = active, role = Role.Tab) { onSelectTab(tab) }`；新增 selectable import；
  - `TrajectoryContent.kt`：「只看工具」开关 `clickable(role=Role.Button)` → `toggleable(value = toolsOnly, role = Role.Checkbox) { toolsOnly = it }`，新增 toggleable import。
- 仅状态语义修改，不改布局/坐标/视觉/点击行为；业务选择仍由原 state 管理。
- 真机 dump（安装含改动 build）：
  - 自动化页可见 `selected=true` 的 android.view.View（bounds `[53,321][217,447]`，覆盖当前筛选 chip），子文本有 已开启/已暂停/全部；说明 Tab 选中状态已暴露。
  - 轨迹页出现 `checkable=true clickable=true checked=false bounds=[42,279][236,405]`（只看工具 checkbox）。当时参考 Host 端口已不在（页面显示暂无轨迹/读取失败），但筛选控件语义仍正常。
- ROLE-AUDIT 仍 `total=176 withRole=168 intentional=8 PASSED`（这些手势 APIs 已包含在审计）；146单测、assembleDebug/lintDebug通过。
- 环境插曲：隔夜后参考 Host（53999）进程不在，app 日志 `unexpected end of stream`、ui-smoke 多项断言失败；用隔离 DSH_HOME 的 DSH runtime 以 `web --no-open --port 53999` 重新启动 Host（pid 36988）并 force-stop 重启 app 后，`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（chat OK、轨迹详情、plugins、files 等全通过）。
- 限制：UIautomation 只展示 selected/checked 属性和节点，不显示具体 Role；未用 TalkBack 朗读；未实际切换自动化筛选/终端筛选/文件 tab/工具开关来确认状态变化后的 dump（仅初始/默认）；Host 重启使用的仍是本机隔离参考环境，非 app 功能改动。

## v0.587.0 第 476 轮：真机实际切换验证 selected / checked 会随状态更新

- 自动化筛选（真机，Host 在线）：
  - 进入自动化页默认 dump：`selected=true` 节点 bounds `[53,321][217,447]`，覆盖「已开启」；
  - 点「已暂停」文本中心 `331,384` →1s 后 dump：selected=true 节点移动到 `[249,321][413,437]`，正好覆盖「已暂停」文本 `[275,355][387,413]`；证明 selectable(selected=filterIndex==index) 不只是初始静态属性。
- 轨迹页「仅工具调用」checkbox：
  - 新启动后点顶部轨迹，dump：`checkable=true checked=false clickable=true bounds=[42,279][236,387]`，内部文本为「仅工具调用」；
  - 点中心 `130,340` →1s 后 dump：同 bounds `checkable=true checked=true clickable=true`（false→true 翻转）；
  - 再点同样位置恢复 false（未单独 dump），然后 force-stop 重启 app。
- 回归：重启后 `node tools\\ui-smoke.mjs`→16 PASS行/exit0；147单测、assembleDebug/lintDebug不变；ROLE-AUDIT 仍 PASS。仅验收/文档，无 app 代码修改；未单独验证右侧终端筛选/文件预览 tab 的点击切换，也未 TalkBack。

## v0.588.0 第 477 轮：尝试给 selected/toggleable 控件显式 contentDescription，真机发现拆节点后回滚

- 目标：自动化筛选、右栏终端筛选、文件预览 tab 的父 selectable 节点在 uiautomator 中 text/desc 为空，想在父节点显式加 `semantics { contentDescription = label }`，让朗读名称与 selected 在同一节点；trajectory 的 checkbox 同样加「仅工具调用」。
- 两种 modifier 顺序都试了（`selectable(...).semantics{contentDescription}` 与 `.semantics{...}.selectable(...)`，并重编译/安装）：uiautomator 中 `selected=true` 父节点仍然 `desc=[]`，另出现一个独立 `android.view.View desc=[已开启/已暂停/全部] selected=false clickable=false` 子节点（bounds 比 parent 稍小），即显式名字没有合到可选择节点上，反而多了独立节点；对 TalkBack 是否更差未经测试，不冒进。
- 处理：**未发布该改动**；`git checkout --` 回滚 AutomationContent.kt / RightSidebarContent.kt / TrajectoryContent.kt 三文件，`dirty=0`；重新编译（147单测/assembleDebug/lintDebug通过）、重装 build、force-stop 重启，`node tools\\ui-smoke.mjs`→16 PASS行/exit0。当前发布代码仍为 v0.587.0 的行为（selectable/toggleable with Role 但没有额外 contentDescription）。
- 结论/限制：Compose/UIAutomation 实际节点如何合并名字还需专门无障碍调研；不能简单在链上追加 semantics。此次为无 app 代码变更的负向证据；未做 TalkBack 验证，现存 tab 的可读名称仍依赖子 Text 与父状态节点，可能朗读不理想。

## v0.589.0 第 478 轮：右栏终端状态筛选 selected 实切验证（补上 v0.587 未测项）

- 环境：Host 53999（pid36988）、emulator-5556 在线；重启 app 后点右上打开右侧边栏，运行中1 / 已结束0，默认 filter selected 节点 `selected=true` bounds `[74,1330][200,1443]`（覆盖全部1的文本 `[95,1372][179,1414]`）。
- 点「已结束 0」文本中心 `466,1390`→1s 后 dump：`selected=true` 节点移到 `[388,1330][544,1443]`，覆盖已结束文本 `[409,1372][523,1414]`；运行中等其它 label 的 selected 仍 false。证明 `selectable(selected = terminalFilter == index)` 真机随筛选动态更新。
- 恢复点「全部 1」中心 `137,1390` 后 force-stop 重启 app；`node tools\\ui-smoke.mjs`→16 PASS行/exit0；147单测/assemble/lint不变（无 app 代码变更）；ROLE-AUDIT仍 PASS。
- 仍未实切：文件预览多 tab（需要打开多个文件）和 TalkBack 朗读；本字段不验证 contentDescription（v0.588 的尝试已回滚，未发布）。

## v0.590.0 第 479 轮：文件预览多 tab selected 实切验证（补最后未实切项）

- Host 工作区创建临时 `tabprobe-a.txt`（TAB ALPHA）、`tabprobe-b.txt`（TAB BETA）；app 重启→打开右侧栏工作区文件→列表滚动至 t 段（根文件很多；搜索 BasicTextField 此时收到 adb input text 但文本为空，改用滚动定位，未改 app）→点 A。
- A 预览 dump：顶栏 tab 文本 A `[37,121][222,169]`、正文 `TAB ALPHA`，`selected=true` 节点 `[16,82][322,192]`（覆盖 A tab）；随后点「返回文件列表」保留 tabs，列表滚动回原位置后点 B。
- 打开 B 后 dump：顶栏显示 A、B 两个 tab；正文 `TAB BETA`；selected 节点变为 `[333,82][639,192]`，覆盖 B tab（文本 `[354,121][539,169]`），A tab 仍在。
- 点 A tab（`130,145`）→1s 后正文 `TAB ALPHA`；selected 节点回到 `[16,82][322,192]`。证明多 tab `selectable(selected = active, role=Role.Tab)` 随切换动态移动。
- 清理：Remove-Item tabprobe-a/b（probes_exist=False）；force-stop 重启 app→`node tools\\ui-smoke.mjs`→16 PASS行/exit0；147单测/assemble/lint不变（无 app 代码）；ROLE-AUDIT PASS。
- 剩余：未做 TalkBack 实际朗读；contentDescription 尝试已 v0.588 回滚；搜索输入问题可能只是本机 adb/IME 环境，与 app 逻辑未证实有关。
