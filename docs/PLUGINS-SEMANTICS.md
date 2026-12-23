# 插件页全部 clickable 补 Button 语义（v0.576.0，第 465/578 轮）

- `PluginsContent.kt` 全部 **18 行非 import `.clickable`** 改为 `Role.Button`（共用时新增 `import androidx.compose.ui.semantics.Role`）：
  - 帮助 Dialog 的关闭按钮；加载更多插件包；
  - 移除插件的取消/确认（取消在 busy 时可取消操作）；安装 Dialog 的取消/安装；
  - 包启用/停用行切换、精确版本开关行；
  - 顶栏帮助、刷新、添加（两个添加入口）；
  - 插件行卸载按钮、`RealPluginBundleRow` 的 toggle、`RealPluginSection`「更多」；
  - `RealPluginRow` 的启用切换、示例 `PluginSection` 的「更多」、示例 `PluginRow` 的 toggle。
- 仅加角色语义；没有改点击逻辑/布局/视觉。示例 `PluginSection` 的「更多」原本就是 `.clickable {}` 无业务动作，本轮只是补 role，未改其行为。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（plugins 断言 `本机插件`/`插件包`/`已启用` 通过）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role；未做 TalkBack/AccessibilityScanner；开关行暂用 Role.Button 而非带 checked 状态的 Role.Switch；安装/包的 stateDescription、禁用原因等未补；仅覆盖 PluginsContent。

## v0.583.0 第 472 轮：插件开关/勾选改用 toggleable + checked 状态

- 将 `PluginsContent.kt` 5 个只有 Role.Button 的开关类点击改成真正的 `androidx.compose.foundation.selection.toggleable`（新增 import）：
  - PluginInstallDialog 的「安装后启用」checkbox：`toggleable(value = enabled, enabled = !busy, role = Role.Checkbox) { onEnabledChange(it) }`；
  - 同 Dialog 的「保存精确版本」checkbox：`toggleable(value = saveExact, enabled = !busy, role = Role.Checkbox) { onSaveExactChange(it) }`；
  - `RealPluginBundleRow` 的启用开关 Box：`toggleable(value = bundle.enabled, enabled = !pending, role = Role.Switch) { onToggle?.invoke() }`；
  - `RealPluginRow` 的启用开关 Box：`toggleable(value = info.enabled, enabled = !pending && !readOnly, role = Role.Switch) { onToggle?.invoke() }`；
  - 示例 `PluginRow` 开关：`toggleable(value = isOn, role = Role.Switch) { onToggle() }`。
- `toggleable` 的 value/语义让 TalkBack/UIAutomation 能读取 checked/checkable；原 clickable 的启停/禁用逻辑、外观不变（Box背景仍用原 enabled/isOn 值），onValueChange 使用传入布尔或沿用原回调。
- 真机 dump（当前基线 plugin 包两项启用等）：插件页 uiautomator 现在有 **8个 `checkable="true"` 节点**，例如 bundle 前两项 `checked=true clickable=true`（bounds `[917,855][1043,981]`、`[917,1012][1043,1138]`），其余 `checked=false clickable=true`；此前同位置是普通 clickable 无 checked 状态。未实际点插件开关（避免改 Host 启用状态）。
- 验证：146单测、assembleDebug、lintDebug通过；ROLE-AUDIT仍 total176/withRole168/intentional8 PASSED（5个从 clickable 改为 toggleable 仍计入审计）；安装 build→重启→`node tools\\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：UIautomation未暴露具体 Role.Switch vs Role.Checkbox 文本；未用TalkBack实际朗读；安装/保存 checkbox 需打开 Dialog 才能 checkable 验，未在设备上打开；当前 Role 已正确但未补 enabled/disabled 的 stateDescription 文案；示例 PluginRow 仍只是示例数据。
