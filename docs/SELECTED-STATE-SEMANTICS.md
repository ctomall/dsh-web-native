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
