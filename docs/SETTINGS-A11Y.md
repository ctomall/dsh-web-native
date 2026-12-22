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
## v0.515.0 第 404 轮：设置开关 toggle 语义

- 通用设置里的自定义 `SettingsSwitch` 只是 36×20 的 clickable Box，读屏只能看到可点击，不知道它是开关/当前开/关。本轮：
  - import `androidx.compose.foundation.selection.toggleable`；
  - `SettingsSwitch` 的 Box `.clickable(onClick=onClick)` → `.toggleable(value=checked, role=Role.Switch) { onClick() }`；颜色、滑块位置、点击行为不变（父层仍将 checked 反转/写 Host）。
- 真机（含改动 debug，light）：设置→通用→上滑到开关区，dump checkable nodes：
  - `个性化推荐` switch `[886,1531][1012,1657]`：`checkable=true checked=true enabled=true`
  - `显示代码工作视图` switch `[886,1777][1012,1903]`：`checkable=true checked=true enabled=true`
  - `启用新版文件预览` switch `[886,2171][1012,2297]`：`checkable=true checked=false enabled=true`
  截图 `docs/reference/android-screens/settings-switch-toggle-semantics-1080.png`；未点击开关、不改 Host；重启 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；126 单测、assembleDebug/lintDebug通过。
- 限制：只有开关 Box 可点/带 Switch 语义，整行文字区域不切换（沿用原交互）；未验证 TalkBack 朗读/开关动画；外观/dropdown/其他自定义按钮未纳入本轮。
## v0.519.0 第 408 轮：设置 Tab 的选中语义

- 设置顶部 tab strip 的 `SETTINGS_TABS` Box 之前是普通 clickable，不知当前选中的「通用设置」。本轮把 `.clickable { onSelect(index) }` → `.selectable(selected = index == selectedIndex, role = Role.Tab) { onSelect(index) }`（保留 SelectedControl 背景/回调/布局）。
- 真机（含改动 debug）：打开设置→通用，uiautomator dump `selected=true` 节点 `[42,147][326,273]` 的子文本为 `通用设置`；其余三个 tab clickable selected=false。点 `480,210` 切到模型 tab → dump `selected=true [337,147][621,273]` 子文本 `模型`；再点 `180,210` 回通用截图 `docs/reference/android-screens/settings-tab-selected-semantics-1080.png`；重启 OK，ui smoke→16 PASS行/exit0。127 单测、assembleDebug/lintDebug通过。
- 限制：Role.Tab 在 uiautomator 中体现为 `selected=true`（与 RadioButton 的 checked 不同）；未做 TalkBack 翻页/键盘左右键 Tab 导航、焦点管理；设置各页内容语义仍未全部审计。
## v0.524.0 第 413 轮：开关整行可点（扩大触控目标）

- v0.515 只给 36×20 的 `SettingsSwitch` Box 加了 toggleable/ Switch 语义，整行标题/描述区域点不动，手机触控目标太小。本轮：
  - `SwitchPreferenceRow` 的外层 Row 加 `.toggleable(value=checked, role=Role.Switch) { onClick() }`，保留 horizontal16/vertical16 padding；整行成为开关点击/语义节点；
  - `SettingsSwitch(checked)` 改为纯视觉 Box（移除内部 clickable/toggleable/onClick 参数），避免嵌套两个可切换节点；颜色/滑块/布局不变。
- 真机（含改动 debug、light）：设置→通用→上滑，checkable=true 的个性化推荐节点 bounds `[42,1570][1038,1813]`（原先只覆盖右侧约 126×126 的开关），显示代码工作视图 `[42,1816][1038,2059]`，启用新版文件预览 `[42,2260][1038,2400]`。点击左侧标签 `300,1670` → log `settings/update ok: action-cards.enabled=false`，节点 checked 由 true→false；再点同处 → `settings/update ok: action-cards.enabled=true`，checked 恢复 true（已还原原设置）。截图 `docs/reference/android-screens/settings-switch-whole-row-toggle-1080.png`。
- 重启后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；128 单测、assembleDebug/lintDebug通过。
- 限制：只改 SwitchPreferenceRow 通用行；真机只点测了个性化推荐，其它开关共用代码但未逐项点击；整行 toggle 不改变原 onToggle/Host 保存逻辑；未做 TalkBack 朗读顺序。
