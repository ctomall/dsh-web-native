# 模型提供商卡「高级设置」展开说明（v0.436.0，第 325/438 轮）

- 之前 `ProviderCard` 内 `AdvancedSection()` 只有一行「高级设置」且 `.clickable {}` 是 no-op；现在：
  - `ProviderCard` 接收 `onOpenConfig`（由 `ModelsSettingsTab` 的同一只读配置文档回调传入），`AdvancedSection(onOpenConfig)` 可点。
  - 点击「高级设置」切换 `expanded`：chevron 由 -90° 转 0°，accessibility description 变「展开高级设置/收起高级设置」。
  - 展开显示：`提供商 ID：deepseek-official。API 密钥和模型列表可在此页管理；Base URL、默认模型等高级选项由 Host 的 settings 配置管理。`
  - 下方「打开配置文档」→ 复用既有只读 `settings/describe` 文档 Dialog（PROVIDER-CONFIG-LINK.md）。
- **不是可编辑高级设置**：不能在这里改 Base URL、默认模型、上下文等，只提供说明和跳转只读配置文档；添加模型提供商仍只开配置文档。
- 真机：安装含改动 debug→设置→模型 tab→ProviderCard 底部「高级设置」@[95,1509]→展开后 dump 上述说明与「打开配置文档」，DESC 为收起高级设置；tap 文档链接→现有「配置文件 / settings/describe 当前值（只读）」Dialog 出现；返回、截图 `docs/reference/android-screens/settings-provider-advanced-1080.png`（展开态）；重启回 OK。
- 测试：JVM 单测仍 94（纯 UI 状态改动）；`node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；assemble/lint 通过。
