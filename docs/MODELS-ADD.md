# 设置 → 模型：添加模型 dialog（v0.135.0，第 138 轮）

## 之前

- 第 137 轮把模型列表接成 `settings/describe llm-deepseek.models` 并做了删除；「添加模型」按钮仍是 `clickable {}`。

## 实现（SettingsContent.kt）

- `ModelsSettingsTab` 新增 `addModelOpen/addModelId/addModelName/addModelNotice/addModelBusy`；
  `ProviderCard` 新参数 `onAddModel` → `ProviderModelsSection(… onAddModel)` → 「添加模型」按钮 `clickable(onClick = onAddModel)`。
- 添加模型 Dialog（340dp）：标题「添加模型」、字段「模型 ID（必填）」、字段「显示名称（可空，默认同 ID）」、错误提示、取消 / 添加
  （ID 非空且不 busy 才可点）。
- 添加逻辑：重新 `settingsDescribe` 取 `llm-deepseek.models` 数组 → 若已有同 id 抛「模型 ID 已存在」→ 复制原数组 →
  追加 `{"id": id}`（name 非空时加 `name`）→ `settingsUpdate("llm-deepseek", {models: next})` →
  `modelIds = modelIds + id`、关 dialog、清空输入、`modelNotice = "已添加模型 $id"`；
  log `DshSettings: settings/update ok: llm-deepseek.models add <id> total=3`。失败：红字「添加失败：…」+ log。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 设置 → 模型 tab → 点「添加模型」（`[164,1395][293,1443]`）→ dialog 两个空 EditText、取消/添加。
2. 点第一个字段（模型 ID）→ `input text TESTMODEL1`：Gboard 打成 **`TEST MODEL1`**（中间多空格，见截图/字段）；
   保留该 id 点「添加」→ log `settings/update ok: llm-deepseek.models add TEST MODEL1 total=3`；
   UI 出现第三行 `TEST MODEL1`（+ 删除 desc `删除 TEST MODEL1`）与提示 `已添加模型 TEST MODEL1`。
3. 点该行删除图标（`[927,1407][969,1449]`）→ log `settings/update ok: llm-deepseek.models delete TEST MODEL1 remaining=deepseek-flash,deepseek-v4-pro`；
   CDP describe 查 `llm-deepseek.models` 的 id = deepseek-flash、deepseek-v4-pro，已还原。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- Dialog 只填 id + 可选 name；没有 contextWindow/输入模态/描述/高级设置；无 ID 字符校验（空格 id 被 Host 接受）。
- 添加后没有检查「模型选择菜单/catalog」是否立刻出现新模型；删除/添加都无二次确认；
  「添加模型提供商」、高级设置、模型行 chevron 仍是 no-op。
