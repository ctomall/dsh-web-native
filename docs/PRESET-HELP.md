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
