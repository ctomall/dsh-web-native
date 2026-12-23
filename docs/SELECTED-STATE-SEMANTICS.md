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
