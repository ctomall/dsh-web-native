# 会话默认权限真正可编辑（v0.476.0，第 365/478 轮）

- v0.474 只是把静态「工作区内修改」改为只读说明。本轮接入 Host 的真实设置：参考 `dsh-client-ui-permission-presets` 源码确认 `permission.defaultPreset` 是未来会话的默认权限，写入只影响之后创建的会话，不切换当前会话；内置可选项 `read-only`（仅可查看）、`workspace-write`（工作区内修改）、`danger-full-access`（完全权限）。设置 descriptor `permission.schema...defaultPreset` 是 string，`defaultOptions` 省略 current-session-only 的 `auto`。
- `SettingsContent.kt`：
  - `REMOTE_OPTIONS` 首项新增 `DshOptionBinding("会话默认权限","permission","defaultPreset","workspace-write", choices[3个内置值与 PermissionMode 相同中文标签])`；
  - 通用设置「会话默认权限」行改传 `optionLabelFor(...)`、`optionsFor(...)` 与 `onOptionChange`，复用现有下拉、乐观更新/失败回滚、`settingsUpdate(ns, patch)`（`settings/update`）；`settings/describe` 读取若已有合法 `permission.defaultPreset` 会显示该值，缺失/非法保持默认 workspace-write。v0.474 的 infoTitle/infoMessage 参数保留为通用能力，但此静态行不再使用。
  - **不是新造 Host 行为**：仍不修改当前会话权限；当前会话继续使用输入框旁权限菜单。没有加入 `auto`（参考说明仅当前会话实验项）。
- 真机：安装含改动 debug→设置通用设置→「会话默认权限」值「工作区内修改」@[671,2022]→点开出现「仅可查看 / 工作区内修改 / 完全权限」→选「仅可查看」：
  - logcat `DshSettings: settings/update ok: permission.defaultPreset=read-only`
  - UI 显示「仅可查看」；直接只读查询参考 Host `settings/describe`：`permission.value={"defaultPreset":"read-only"} revision=1`
  - 截图 `docs/reference/android-screens/settings-default-permission-readonly-1080.png`
  - 再点开选「工作区内修改」→log `settings/update ok: permission.defaultPreset=workspace-write`，UI 回「工作区内修改」，Host `permission.value={"defaultPreset":"workspace-write"} revision=2`（恢复默认语义；初始参考 Host 为 `{}` 隐含 workspace-write）。重启回 OK；`node tools\ui-smoke.mjs` →16 PASS行/exit0。
- 总单测保持120（纯设置binding UI，无新增纯函数测试）；assembleDebug、lintDebug通过。
- 限制：未逐一创建新会话验证三种默认权限对 Host 执行行为的端到端影响（Host 设置值已读回确认，语义来自参考实现）；未提供自动审查 auto；未做 Host 动态自定义 presets 枚举，仅内置三项；不修改当前会话权限。
