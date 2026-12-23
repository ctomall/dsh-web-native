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
