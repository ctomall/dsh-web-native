# 插件页：启用/禁用 individual plugin（pluginManager/setPluginEnabled）（v0.162.0，第 165 轮）

## 之前

- 第 164 轮插件页只读展示 pluginInventory/list（239 项，已启用 208/未启用 31），没有真实开关（旧的静态开关只改本地 set）。

## Host API（app.asar 描述符 + CDP）

`pluginManager/setPluginEnabled`（direct）：args `{id: string (listPlugins entryId), enabled: boolean}`。
result `{stage:"enable", target:"include:tool-todo", enabled:true/false, changed:true, application:"applied", warnings:[]}`。
CDP 实测：`include:tool-todo` 先 enabled=true 再 false 均 `ok:true, application:"applied", warnings:[]`。

## 实现

- `DshApiClient.pluginSetEnabled(id, enabled): DshPluginToggleResult`（新 data class enabled/changed/application/warningCount）；
  rpcResult `pluginManager/setPluginEnabled` `{id,enabled}`，error 抛 IOException，解析 value。
- `PluginsContent`：
  - state `pluginActionBusy: Set<String>`、`pluginActionMessage: String?`、`pluginScope = rememberCoroutineScope()`；
  - `togglePlugin(info)`：不在 busy 才执行 → `pluginSetEnabled(info.entryId, !info.enabled)` → log
    `DshPlugins: setPluginEnabled ok: id=… enabled=… changed=… application=… warnings=0` → 再 `pluginInventoryList()` 刷新 `inventory`
    → log `pluginInventory/list after toggle: entries=239 enabled=209` → `pluginActionMessage = "已启用/已禁用 <title>（applied）"`；
    catch 写 `切换失败：…`；finally 从 busy 移除。actionMessage 用 accent 文本显示在摘要上方。
  - `RealPluginSection(… busyIds, onToggle)` → `RealPluginRow(info, pending, onToggle)`；
    Row 末尾 frame 1 行：fiberPhase 小字 + 36×20 开关（`buttonPrimaryFill`/`borderL3`，16dp thumb 靠右/左，pending 时 `…` 且 clickable=false）。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → sidebar → 插件 → 3 次上滑 → dump `未启用（31） @[53,221][282,279]`、第一个未启用 `插件管理工具 @[179,326][403,379]`。
2. 点该行开关（980,352）→ log：
   `DshPlugins: setPluginEnabled ok: id=include:tool-plugin-manager enabled=true changed=true application=applied warnings=0`
   → `DshPlugins: pluginInventory/list after toggle: entries=239 enabled=209` → UI dump `未启用（30）`（已启用组增到 209）。
3. CDP 调 `/pluginManager/setPluginEnabled {id:"include:tool-plugin-manager", enabled:false}` → ok value enabled:false changed:true
   application:applied；重启 App 回插件页 → log `pluginInventory/list ok: entries=239 enabled=208 …` → UI
   `本机插件 239 项 · 已启用 208 · 未启用 31`（恢复原状态）。
4. 截图 `chat-v142-plugins-toggle.png`（每行末尾开关）。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 没复核「UI 上禁用某已启用插件」这条路径（仅启用一条 disabled，然后 CDP 改回）；没有二次确认/警告弹窗；
- 没校验 readOnlyReason（只靠 Host 返回 error → 显示切换失败）；busy 只显示 `…`；一次一个切换；
- 未接 bundles 29 / setBundleEnabled / installBundle / removeBundle / 添加 / 刷新按钮 / 搜索过滤。
