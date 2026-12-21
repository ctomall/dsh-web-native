# 「添加模型提供商」→ 打开配置文档（v0.356.0，第 245/300 轮）

- 设置→模型 页底部 `AddProviderButton` 原 `clickable {}` no-op；现在点击调用 SettingsContent 的 `openSettingsDocument()`，
  打开既有的「配置文件」Dialog（`settings/describe` 当前值）。
- 真机：安装新 debug→设置→模型 tab→dump「添加模型提供商」@[436,1900]→tap→等待→dump 有「配置文件」「settings/describe 当前值（只读）」；
  截图 `docs/reference/android-screens/provider-open-config-1080.png`（可见 JSON 的 `llm-pi-ai.providers: {}` 等）；
  点关闭配置文件 X 后重启 app。
- **注意**：这是只读的当前设置文档查看，不是可编辑的“添加提供商”表单，也不会写入或新增 provider。真正的添加提供商向导/编辑仍是 gap-settings 缺口。
