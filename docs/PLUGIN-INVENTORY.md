# 插件页接真实清单：pluginInventory/list（v0.161.0，第 164 轮）

## 之前

- `PluginsContent` 完全静态：硬编码 `BUILTIN_PLUGINS`（子智能体/网页搜索/Agent 循环/终端/自动电脑操作）+ `EXPERIMENTAL_PLUGINS`
  （语音输入等 6 条）；开关只改本地 `switches` set；不发起任何请求。gap-plugins。

## Host API（CDP 实测）

- `pluginInventory/list`（无参）→ `{entries: 239 项, agentPresets, managementAvailable:true}`。
- entry 字段：`entryId`、`moduleName`、`enabled`、`fiberPhase`（active / null）、`meta.title`（本地化对象 zh/de/en/…）、`meta.description`。
  例：`include` → title `include` desc `cordis:include`；`include:plugin-manager` → `插件管理服务` / 管理描述。
- 另有 `pluginManager/listPlugins`（数组 239）、`pluginManager/listBundles`（数组 29）未接。

## 实现

- `DshApiClient`：新 `DshPluginInfo(entryId,moduleName,enabled,fiberPhase,title,description)`、
  `DshPluginInventory(entries,agentPresets,managementAvailable)`；
  `pluginInventoryList()` → `rpcResult("pluginInventory/list", {})` → 解析 `value.entries`；
  `localizedMetaText(raw)` 依次取 zh / zh-CN / en，再取任一非空；title 为空回退 entryId，description 为空回退 moduleName。
- `PluginsContent(state,onStateChange, connection: DshConnection? = null)`（ChatScreen 的 AppScreen.Plugins 传 connection）：
  - state `inventory`、`inventoryError`、`inventoryLoading`、`enabledLimit=12`、`disabledLimit=12`；
  - `LaunchedEffect(connection)` → pluginInventoryList → log
    `DshPlugins: pluginInventory/list ok: entries=239 enabled=208 agentPresets=0 managementAvailable=true`；
    失败写 `插件清单加载失败：…`。
  - 页面主体（替换原两组静态 PluginSection）：summary `本机插件 239 项 · 已启用 208 · 未启用 31`；
    `RealPluginSection("已启用（208）", entries.take(enabledLimit), total, onMore=+40)`、
    `RealPluginSection("未启用（31）", entries.take(disabledLimit), …)`；`RealPluginRow` 显示首字方块、title、description（1 行省略）、fiberPhase 小字；
    `items.size < total` 时显示 `显示更多（还有 N 项）`（点后 +40）。
  - 原静态 PluginSection/PluginRow/常量保留在文件中但不再被调用。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → sidebar → `插件 @[111,333][186,388]` → 点 150,360。
2. log `DshPlugins: pluginInventory/list ok: entries=239 enabled=208 agentPresets=0 managementAvailable=true`。
3. UI dump：`本机插件 239 项 · 已启用 208 · 未启用 31 @[53,420][648,468]`、`已启用（208） @[53,542][303,600]`，
   条目含 `插件管理服务 / 管理当前运行配置中的插件与插件包，支持安装、移除和启停。/ active`、
   `计时服务 / 为其他插件提供延时和周期执行能力。`、`插件热重载`、`模型调用服务`、`DeepSeek API 扩展`、`会话记录` 等真实 title/desc。
4. 上滑到已启用末尾：`显示更多（还有 196 项）`、`未启用（31）`、`显示更多（还有 19 项）`；
   点未启用「显示更多」→ 该项消失（31 条全展开）。
5. 回到顶部截图 `chat-v141-plugins-inventory.png`。
6. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只读展示：没有接 `pluginManager/setPluginEnabled` / 启用禁用开关 / 安装移除 / bundles 29 / 添加插件 / 刷新按钮。
- 分组是 已启用/未启用 的平铺真实条目，不是原参考页的内置/实验性区块（静态常量留在文件内未调用，旧开关已无）。
- `agentPresets` 字段按 int 解析得 0（可能实际不是数字），未在 UI 使用；无搜索/过滤；无分页（展开 +40 直到全部）。
