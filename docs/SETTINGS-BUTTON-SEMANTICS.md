# 设置页主要操作补 Button 语义（v0.573.0，第 462/575 轮）

- `SettingsContent.kt` 的 `.clickable` 共33行（不含 import）。此前仅4行带 role；本轮补到 **28行带 Role.Button**，覆盖：
  - 设置页顶栏：打开配置、关闭、模型/提供商配置按钮；
  - 导入弹窗：选择账号/选择 ZIP 文件、导入确认/关闭、切换导入工作区；
  - 字体大小步进器 +/−；
  - `ActionPreferenceRow` 的 onClick；
  - 添加模型 / 关闭 / 确认，提供商的移除/取消/保存；
  - `ProviderModelsSection` 展开与添加模型，`ModelEntryRow` 展开/删除，`AdvancedSection` 展开与打开配置，`AddProviderButton`；
  - 远程连接地址点击复制；
  - Agent 预设：让 Agent 协助、预设卡选择、页脚按钮。
- 未给下列 **5个非按钮** 加 role（刻意保留）：
  - 4个弹层背景/遮罩关闭：`shortcutsDialogOpen = false`、`languageDialog = false`、`infoOpen = false`、`helpDialog = null`；
  - 1个无动作装饰点击占位 `.clickable {}`（AgentPresetCard 内的小横线装饰框，原实现无 onClick 行为，本轮未改其行为）。
- 原本已带 role 的控件保留；仅语义修改，不改布局、视觉、点击或业务逻辑。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（其中的 settings 断言通过）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role 枚举；未做 TalkBack/AccessibilityScanner 真机朗读；未覆盖 SettingsContent 之外的其它设置子文件/页面；预设卡是 Role.Button（并非带 selected 状态的 RadioButton）；遮罩无按钮语义。
