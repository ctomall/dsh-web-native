# 设置 → 模型：真实模型列表 + 删除模型（v0.134.0，第 137 轮）

## 之前

- 模型 tab 的模型行是硬编码的 `deepseek-flash` / `deepseek-v4-pro`（`ModelEntryRow`），删除图标 `clickable {}` 占位；
- Host `settings/describe` 的 `llm-deepseek` ns 有 `models:[{id,name,contextWindow,…}]` 数组；CDP 实测
  `settings/update {ns:"llm-deepseek", patch:{models:[…]}}` 可以整组替换（删掉 deepseek-v4-pro 后 describe 里只剩 flash；可还原）。

## 实现（SettingsContent.kt）

- `ModelsSettingsTab` 新增 `modelIds / modelNotice / modelBusy`；`LaunchedEffect(connection)` 读 settingsDescribe →
  `llm-deepseek.models` → `modelIds`，log `DshSettings: llm-deepseek models loaded: deepseek-flash,deepseek-v4-pro`；
  无值时保留原静态默认。
- `ProviderCard` 增加 `models / modelBusy / modelNotice / onDeleteModel` 并传给 `ProviderModelsSection`；
  `ProviderModelsSection(models, busy, notice, onDeleteModel)` 按 `models` 渲染行 + `modelNotice`；
  `ModelEntryRow(name, enabled, onDelete)` 的删除图标框接 `clickable(enabled, onClick = onDelete)`。
- 删除：`onDeleteModel(id)` → 重新 settingsDescribe 取 models 数组 → 过滤掉 id → `settingsUpdate("llm-deepseek", {models: filtered})`
  → `modelIds -= id` → 提示「已删除模型 <id>」→ log `settings/update ok: llm-deepseek.models delete <id> remaining=…`；
  失败红字「删除模型失败：…」+ log；`modelBusy` 防连点。

## 真机验证（emulator-5556，参考 host）

1. 先用 cdp 备份原 models JSON（`llm-models-backup.json`）；安装重启 → 设置 → 模型 tab：
   log `llm-deepseek models loaded: deepseek-flash,deepseek-v4-pro`，两行及「删除 …」desc 可见。
2. 点「删除 deepseek-v4-pro」`[927,1254][969,1296]` → log
   `settings/update ok: llm-deepseek.models delete deepseek-v4-pro remaining=deepseek-flash`；
   UI 秒变只剩 deepseek-flash 行 + 提示「已删除模型 deepseek-v4-pro」。
3. CDP 把备份 models 通过 settings/update 恢复 → describe 又见两个模型；切去「通用设置」再切回「模型」：
   log models loaded 两个 → UI 两行都回来了。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 没有二次确认，点了立即删除；没做「添加模型」/高级设置/编辑模型（仍 no-op），模型行的 chevron 展开仍 no-op。
- 没验证「删掉默认模型」或删光全部模型（可能被 Host 拒绝或影响默认模型引用）；没有在删除后检查模型选择菜单/catalog。
- 只有 id 文本（未显示 name/上下文）；删除后 settingsDescribe 的 revision 会自增，无需客户端处理。
