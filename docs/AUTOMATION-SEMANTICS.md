# 自动化任务页补角色语义（v0.575.0，第 464/577 轮）

- `AutomationContent.kt` 全部 22 行非 import `.clickable`：
  - **1行 `Role.Tab`**：顶部筛选标签（`filterIndex = index`）；
  - **21行 `Role.Button`**：新建自动化、任务卡 / 推荐卡、暂停/恢复/运行/交付等任务操作与菜单、跳转会话、历史加载更多、关闭历史、新建/编辑的取消/保存、频率/时区/切回当前等表单按钮、历史/编辑/新建入口；
  - 新增 `import androidx.compose.ui.semantics.Role`（首次编译缺少 import，已补）。
- 仅修改语义，不改布局、坐标、视觉或点击/业务逻辑；没有给「频率/时区」等单选项额外做 RadioButton selected 状态（当前统一 Button）。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（automation 断言 `自动化任务`/`新建`/`已开启`/`已暂停` 通过）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role；未做 TalkBack/AccessibilityScanner 朗读；筛选仅 Role.Tab 无 selected；表单内选择项没有 specialized RadioButton；本轮只覆盖 AutomationContent，其它未覆盖文件另列。

## v0.591.0 第 480 轮：自动化新建表单的频率/时区/目标会话选项改 RadioButton+选中态

- `AutomationContent.kt` 4组单选项共12个选择按钮从 `clickable(role=Role.Button)` 改为 `.selectable(selected=…, enabled=!createBusy, role=Role.RadioButton) { … }`（`foundation.selection.selectable` 已在 v0.584 导入）：
  - 频率预设（每小时 / 每天09:00 / 每周一09:00 / 自定义）`selected = createEvery == index`；
  - 频率扩展（之后 / 定点 / RRULE）同一 createEvery 组；
  - 时区（上海 / 东京 / UTC）`selected = createTimeZone == zone`；
  - 目标会话（新会话默认 / 当前会话）`selected = createToCurrent == toCurrent`。
- 仅语义/选中态，保留原有 enabled 与 onSelect/callback 逻辑、样式与坐标。radio 在 uiautomator 中反映为 `checkable=true` + `checked`（不是 `selected` 属性）。
- 真机（打开自动化→新建）：
  - 默认频率节点 checked=true bounds `[162,1248][311,1374]`（每小时），其它 false；点「每天 09:00」中心430,1310→视图略上移，checked=true 移到 `[327,1169][536,1295]`（daily），原每小时 checked=false。
  - 选中 daily 后出现时区选项：默认上海 checked=true `[158,1423][284,1549]`，Tokyo/UTC false；点 Tokyo 中心354,1480→ checked=true 移到 `[291,1423][417,1549]`，上海变false。
  - 目标会话：新会话（默认）checked=true `[162,1582][440,1708]`、当前会话 false；未实际点当前会话。
- 强制放弃新建 Dialog（force-stop 未提交），重启→`node tools\\ui-smoke.mjs`→16 PASS行/exit0；147单测/assemble/lint；ROLE-AUDIT PASSED。
- 限制：UIautomation 展示 checkable/checked 而非 Role 枚举；未TalkBack；未实际提交新建（避免改Host调度）；扩展3选项group里只能看到默认每小时组，未无逐一验证每个radio；其它非单选项不受影响。
