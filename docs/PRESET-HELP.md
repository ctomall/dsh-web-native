# Agent 预设卡「模式说明」「如何使用」Dialog（v0.347.0，第 236/300 轮）

- 之前 `AgentPresetCard` 的两个 `PresetFooterButton` 是 no-op；现在：
  - 「模式说明」Dialog：标题、预设 title、`preset.description` 全文、预设标识 id、是否新任务默认；
  - 「如何使用」Dialog：点按预设卡设置为当前默认模式（连接 Host 时会 `settings/update agent-preset-registry.selectedDefault`）、回聊天新建任务使用当前默认、当前是否新任务默认；
  - 底部「关闭」按钮关闭；每个 preset 自己的 help 状态 `remember(preset.id)`，切换不串。
- 真机：安装新 debug → 设置 → Agent 预设 tab → tap「模式说明」@[83,923] → dump 含 `模式说明`、`标准模式`、
  `处理代码...` + `预设标识：standard · 新任务默认`；截图 `docs/reference/android-screens/preset-mode-help-1080.png`。
  关闭后 tap「如何使用」→ dump 含「点按此预设卡…」「当前状态：新任务默认。」与关闭；随后重启回 chat。
- 71 单测未增；assemble/lint compile；未跑完整ui-smoke。
- 说明：仅展示已有预设描述和已实现的选择行为，不新增可自定义预设/编辑工具权限。
## v0.423.0 第 311 轮：让 Agent 帮我创建预设模式入口

- Agent 预设 tab 底部「自定义 → 让 Agent 帮我创建预设模式」原 `.clickable {}` no-op；现点击 `onAskAgent(PRESET_AGENT_PROMPT)`：
  - `SettingsContent` 把 `state.withDraft(prompt).openHome()` 写给 ChatUiState——关闭设置到新任务 Home，预填输入框；
  - 提示文案：先了解当前 DSH Agent 预设定义格式/字段，再确认名称、说明、系统提示词、工具范围，保存为新非默认预设，不覆盖/删除现有预设。
  - **只是预填草稿，不自动发送、不自动创建/修改预设**；用户仍需确认并点发送。
- 真机：设置→Agent 预设 tab（4个内置卡）→滚到底 tap「让 Agent 帮我创建预设模式」@[312,2250]→新任务 Home，EditText 完整显示提示文案，
  「访问模式/发送消息」可见；截图 `docs/reference/android-screens/preset-agent-prompt-1080.png`；重启回 OK，草稿清空。
- 82 单测未增；无网络/无Host写入；自定义预设编辑器/工具范围选择仍未实现，gap-settings pending。
