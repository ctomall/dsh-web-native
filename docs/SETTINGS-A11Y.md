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
