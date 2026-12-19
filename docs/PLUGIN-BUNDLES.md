# 插件页：真实插件包清单 pluginManager/listBundles（v0.163.0，第 166 轮）

## 之前

- 第 164-165 轮已接 pluginInventory/list（239 条）与 setPluginEnabled（individual plugin 开关）；
  `pluginManager/listBundles`（29 个 bundle/patch layer）没有 UI，gap-plugins 的 bundles 缺口。

## Host API（CDP 实测）

`pluginManager/listBundles`（无参）→ 29 个对象的数组。示例字段：
`name`, `version: "0.3.0-rc.4"`（有的 null）, `enabled`, `installed`, `optional`, `removable`, `readOnlyReason`,
`description`, `meta.title/description`（本地化）, `rows:[…]`, `availability`。
参考 host：enabled=2（`@deepseek-ai/dsh-base`、`@deepseek-ai/dsh-web-app`，均 installed=false、readOnlyReason=management-required）；
installed=0；许多 `dsh-experimental-*` 是 optional=true、enabled=false；最后 `dsh-subagent-claude-code/codex` version null、rows 0。

## 实现

- `DshApiClient`：新 `DshPluginBundle(name,version,enabled,installed,optional,removable,description)`；
  `pluginListBundles()` → rpcResult `pluginManager/listBundles`，`value` 为数组；description = meta.description 的 localizedMetaText，
  空则回退顶层 description；version null → ""。
- `PluginsContent`：state `bundles` / `bundlesError` / `bundlesLimit=8`；独立 `LaunchedEffect(connection)` →
  log `DshPlugins: pluginManager/listBundles ok: count=29 enabled=2 installed=0`；失败显示 `插件包加载失败：…`。
  - UI 在 插件 summary 之下、已启用/未启用条目之前：summary `插件包 29 项 · 已启用 2 · 已安装 0`；
    `RealPluginBundleRow`：38dp「包」方块 + bundle name（单行省略）+ description（1 行）+ 右侧状态 `已启用/未启用 · 已安装 · 可选`；
    `插件包.take(bundlesLimit)`，`显示更多插件包（还有 ${total - limit} 项）` 点击 limit += 20。
  - 纯只读：没有 bundle 开关。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → sidebar → 插件 → log
   `pluginManager/listBundles ok: count=29 enabled=2 installed=0`；随后 `pluginInventory/list ok: entries=239 enabled=208 …`。
2. UI dump：`插件包 29 项 · 已启用 2 · 已安装 0 @[53,542][542,590]`；`@deepseek-ai/dsh-base`、`@deepseek-ai/dsh-web-app`、
   `@deepseek-ai/dsh-experimental-inspector-profile`（name+desc+状态 `未启用 · 可选`）；
   `显示更多插件包（还有 21 项） @[53,2013][496,2061]`。
3. 点该行（274,2037）→ 之后 dump 只看到 summary（列表变长、link 下移出屏）；滚动后看到第 9 项
   `@deepseek-ai/dsh-experimental-voice-input-bundle`（初始 limit=8 之外）等更多 bundle（已展开）。
4. 截图 `chat-v143-plugin-bundles.png`。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- bundles 只读：未接 `pluginManager/setBundleEnabled` / installBundle / removeBundle；没有 bundle 开关/安装/移除按钮。
- 未显示 readOnlyReason / rows 数 / availability / version；`显示更多` 只 +20（29 里的 28 后仍有 1 项）；无搜索。
- 截图只拍到 bundle 列表上部（展开后未重新截到后面 link）。
