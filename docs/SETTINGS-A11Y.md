# 设置页外观单选与下拉语义（v0.508.0，第 397/510 轮）

- 设置通用页的外观三选项目前只靠 `SelectedControl` 背景+边框表示选中，屏幕阅读器不知道当前选中；所有设置下拉触发器也只是普通 clickable。本轮：
  - `SettingsContent` imports `foundation.selection.selectable` 和 `ui.semantics.Role`；
  - `AppearanceOption` 的外层 Box 从 `.clickable(onClick=onClick)` 改为 `.selectable(selected=selected, role=Role.RadioButton, onClick=onClick)`（背景/边框/点击回调不变）；
  - `SettingsDropdown` 行 `.clickable(onClick=onClick)` 改为 `.clickable(role=Role.DropdownList, onClick=onClick)`，让下拉触发器有列表角色（不改变行为/布局）。
- 真机（含改动 debug，系统浅色）设置→通用，uiautomator dump：
  - 浅色 `[84,844][996,1065]`：`checkable=true checked=false enabled=true`
  - 深色 `[84,1086][996,1307]`：`checkable=true checked=false enabled=true`
  - 跟随系统 `[84,1328][996,1549]`：`checkable=true checked=true enabled=true`（当前主题跟随系统）
  - dump 仍显示 `会话默认权限` 行值 `工作区内修改`。截图 `docs/reference/android-screens/settings-appearance-radio-semantics-1080.png`。
- 重启 OK 后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；126 单测、assembleDebug、lintDebug通过。
- 限制：外观三选已直接验证 checked；SettingsDropdown 的 Role.DropdownList 只加了语义，uiautomator 没提供可单独确认的选中/展开状态，未做 TalkBack 朗读；下拉菜单项（DropdownMenuItem）仍非 RadioButton、未标记当前值；其它设置开关/按钮/副标签页未逐一审计。
## v0.511.0 第 400 轮：设置下拉当前选项语义

- v0.508 只给 dropdown trigger 加 Role.DropdownList；展开后的 `DropdownMenuItem` 没标哪项是当前值，屏幕阅读器只看到可点击项。本轮在 options.forEach 的 DropdownMenuItem 加 `modifier = Modifier.semantics { selected = choice.label == value }`，`value` 是当前显示标签；import `semantics.selected`/`semantics`，不改 onClick/默认关闭逻辑。
- 真机（含改动 debug，OK workspace-write）：设置→通用→点「会话默认权限」值 `780,2050` 打开下拉→uiautomator dump 三个文本的父节点：
  - `仅可查看` parent `checkable=true checked=false enabled=true`
  - `工作区内修改` parent `checkable=true checked=true enabled=true`
  - `完全权限` parent `checkable=true checked=false enabled=true`
  Compose 的 `selected` semantics 在此 DropdownMenuItem 上体现为 checkable/checked；当前选项正确。
  截图 `docs/reference/android-screens/settings-dropdown-checked-semantics-1080.png`；Back 关闭下拉，未选择/未写 Host；重启 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；126 单测、assembleDebug、lintDebug通过。
- 限制：selected 通过 label==value 匹配，若两个 choice label 相同/缺失则可能误标；只验证默认权限下拉，其它下拉同样代码应生效但未逐一 dump；不改展开焦点/TalkBack 朗读顺序。
