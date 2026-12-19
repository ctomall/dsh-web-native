# 插件页：bundle 插件包启用/禁用（pluginManager/setBundleEnabled）（v0.164.0，第 167 轮）

## 之前

- 第 166 轮已能列出 29 个 `pluginManager/listBundles`（只读）；没有 bundle 开关。gap-plugins 缺 setBundleEnabled。

## Host API（app.asar 描述符 + CDP）

`pluginManager/setBundleEnabled`（direct）：args `{name: package name, enabled: boolean}`；description「Select or remove a bundle layer
while retaining installed dependencies」。返回与 setPluginEnabled 同形：`{stage:"enable", target:"@deepseek-ai/dsh-experimental-session-search",
enabled:true, changed:true, application:"applied", warnings:[]}`。
CDP：`@deepseek-ai/dsh-experimental-session-search` true→false 均 ok/applied（随后已恢复 false）。

## 实现

- `DshApiClient.pluginSetBundleEnabled(name, enabled): DshPluginToggleResult` → rpcResult
  `pluginManager/setBundleEnabled` `{name,enabled}`，解析同 pluginSetEnabled。
- `PluginsContent.toggleBundle(bundle)`：busy set key = bundle.name（与 entryId 共用 pluginActionBusy，无冲突）；调用
  `pluginSetBundleEnabled(bundle.name, !bundle.enabled)`；log
  `DshPlugins: setBundleEnabled ok: name=… enabled=… changed=… application=… warnings=…`；随后重新
  `pluginListBundles()`（log `pluginManager/listBundles after toggle: count=29 enabled=3`）并重新 `pluginInventoryList()`；
  `pluginActionMessage = "已启用/禁用插件包 <name>（applied）"`；失败 `插件包切换失败：…`；finally 清 busy。
- `RealPluginBundleRow(bundle, pending, onToggle)`：在状态小字后加 36×20 开关（enabled buttonPrimaryFill / thumb 右；
  pending 显示 `…` 且 clickable=false；背景/thumb 同 plugin 开关）。调用处传 pending 与 onToggle。
- 原有只读的 name/desc/status（已启用 · 已安装 · 可选）保留。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → sidebar → 插件 → log 两个列表 ok：inventory entries=239 enabled=208；listBundles count=29 enabled=2 installed=0。
2. 初始 dump：`@deepseek-ai/dsh-experimental-inspector-profile @[179,1162][752,1210]`、`未启用 · 可选 @[768,1194][911,1228]`
   → 点该行开关（980,1195）→ log `setBundleEnabled ok: name=@deepseek-ai/dsh-experimental-inspector-profile enabled=true changed=true
   application=applied warnings=0` → `listBundles after toggle: count=29 enabled=3`；
   UI message `已启用插件包 @deepseek-ai/dsh-experimental-inspector-profile（applied）`、summary `插件包 29 项 · 已启用 3 · 已安装 0`。
3. 重排后同一行移到 y1175（title [179,1175][752,1223]）→ 再点开关（980,1199）→ log `enabled=false changed=true application=applied warnings=0`
   → `after toggle: count=29 enabled=2`；UI message `已禁用插件包 …（applied）`、summary 已启用 2、状态回 `未启用 · 可选`。
   （恢复原状态；两次都是 UI 操作，host 回 applied）
4. 截图 `chat-v144-plugin-bundle-toggle.png`。
5. 43 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 只验证了 optional 的 inspector-profile 一个 bundle（开→关恢复）；没有跳过 readOnlyReason 的界面保护（靠 Host 报错）；
  warnings 只显示数量；没有确认弹窗；用户可尝试开关 base/web-app 等 core bundle（可能影响 host）。
- installBundle / removeBundle / 添加 / 刷新 / 搜索仍缺；展开的 listBundles 只加载 8 + 20（到 28/29）。
