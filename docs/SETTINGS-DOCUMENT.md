# 设置「打开配置文件」→ settings/describe 只读文档查看（v0.127.0，第 130 轮）

## 之前

- 设置页右上「打开配置文件」是 `clickable {}` 占位（v0.20 就有按钮，一直没动作）。

## 实现（SettingsContent.kt）

- 新状态：`configDialogOpen` / `configText` / `configError` / `configLoading`。
- `openSettingsDocument()`：`DshApiClient(conn).settingsDescribe()` → 拼 `JSONObject { ns: {revision, value} }` → `toString(2)`；
  log `DshSettings: settings document ok: namespaces=33 chars=6591`；失败 `settings document failed: …` 并显示红字「读取失败：…」；
  connection==null → 「未连接 DSH」。
- `SettingsHeader` 加 `onOpenConfig` 回调并接到按钮 `.clickable(onClick = onOpenConfig)`。
- Dialog（340dp 宽、max 580dp 高）：标题「配置文件」+ X（desc `关闭配置文件`，关闭）+
  副标题「settings/describe 当前值（只读）」+ 可上下滚的等宽字体 JSON（Box max 430dp + verticalScroll）；读取中/错误/文本三态。
- 新 import：`androidx.compose.foundation.layout.heightIn`、`androidx.compose.ui.window.Dialog`。

## 真机验证（emulator-5556，参考 host）

1. 重启 → 侧栏 → 账号菜单 → 设置 → 点「打开配置文件」（[723,66][917,114]）。
2. log `DshSettings: settings document ok: namespaces=33 chars=6591`；
   UI dump 有「配置文件」「关闭配置文件」「settings/describe 当前值（只读）」；截图 `chat-v119-config-file-dialog.png`（JSON 起点是 `session-log-deepseek` / `agent-default-model` 等）。
3. 在对话框内上滑：截图（内容已换到 `agent-preset-registry`→`pwsh-sandbox`→`subagent` 段）证明可滚动。
4. 点 X（[851,563][911,623]）：dialog 关闭，回到设置页（dump 有 打开配置文件/通用设置）。
5. 42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 不是打开宿主机的实际配置文件（没有路径/编辑器），只是把 `settings/describe` 的 ns/revision/value 只读展示；
- 不含 credentials 值（API key 在 credentials 服务，不在 settings describe 里）；
- 文本只读，不可编辑/保存；没有搜索/复制按钮（长文本仍可手动选择？Compose Text 默认不可选）。
