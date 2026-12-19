# 插件页：刷新按钮真实重新拉取（v0.172.0，第 175 轮）

## 之前

- `PluginsHeader` 的刷新图标 Box 是 `.clickable {}`（空动作）；页面只在 connection 变化时拉 inventory/bundles；
  数据变了只能切走再回来（gap-plugins 的刷新）。

## 实现（PluginsContent.kt）

- 新 state `refreshKey`（Int，默认 0）；两个 `LaunchedEffect(connection)` 都改为 `LaunchedEffect(connection, refreshKey)`
  （inventory 与 listBundles 一起重新请求；refreshKey 变即取消旧 effect 重跑）。
- `PluginsHeader(onRefresh: () -> Unit = {})` 新参数；刷新图标 Box 的 `.clickable {}` → `.clickable(onClick = onRefresh)`。
- `PluginsContent` 调 `PluginsHeader(onRefresh = { refreshKey += 1; pluginActionMessage = null; Log.i("DshPlugins", "refresh requested key=$refreshKey") })`。
- 刷新后由既有 effect 写 inventory/bundles，原来的 summary、已启用/未启用、插件包列表自动重算。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → sidebar → 插件 → log 初始
   `pluginInventory/list ok: entries=239 enabled=208 agentPresets=0 managementAvailable=true`、
   `pluginManager/listBundles ok: count=29 enabled=2 installed=0`；
   UI dump `DESC=刷新 @[751,219][798,266]`（本轮插件页头部）。
2. 点刷新（774,242）→ log 依次：
   `DshPlugins: refresh requested key=1`（02:00:01.506）→ `pluginInventory/list ok …`（01.959）→
   `pluginManager/listBundles ok …`（01.967）。
3. UI dump 仍 `本机插件 239 项 · 已启用 208 · 未启用 31`、`插件包 29 项 · 已启用 2 · 已安装 0`。
4. 截图 `chat-v151-plugins-refresh.png`。
5. 44 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 刷新时没有专门 spinner（inventoryLoading 只在 inventory==null 时显示 loading 文案）；不重置 enabledLimit/disabledLimit/bundlesLimit
  已展开的 Show more 状态（仍保留）；
- 没有防抖/并发保护（多次点 refreshKey 多次请求）；刷新不重读 agentPresets、不重新拉 plugins 列表。
- 添加插件/安装/移除/搜索仍有缺：本轮只做刷新按钮。
