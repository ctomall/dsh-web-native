# 插件只读原因 readOnlyReason（v0.271.0，第 161/180 轮）

## 改动

- `DshApiClient.pluginInventoryList()`：解析每个 `pluginInventory/list` entry 的 `readOnlyReason`
  （host schema: `management-required` | `unaddressable`；缺失/null 时为可管理）到
  `DshPluginInfo.readOnlyReason: String? = null`。
- `PluginsContent.RealPluginRow`：`readOnlyReason` 非空时显示「只读」小标 + 开关位置显示「锁」，开关
  `clickable(enabled = !pending && !readOnly)` 禁止切换；普通可管理项 UI 不变。
- 日志：`pluginInventory/list ok: ... readOnly=N`（方便确认参考 host 是否有只读项）。

## 验证（emulator-5556，新构建安装后）

- 安装 debug 构建，重启后等启动动画，再点侧栏69,66 → 插件150,360。logcat：
  `pluginInventory/list ok: entries=239 enabled=208 agentPresets=0 managementAvailable=true readOnly=0`
  → 参考 host 当前没有只读条目，普通行回归显示正常：`本机插件 239 项 · 已启用 208 · 未启用 31`、`插件包 29 项 · 已启用 2 · 已安装 0`。
- 编译、单测通过；**只读锁的真实 UI 尚未在 host 上触发**（readOnly=0），只验了普通路径与解析代码。

## 限制

- 只显示「只读/锁」，未显示原因文案（management-required vs unaddressable）；未实测管理受限条目；
  未改变 host 返回的其它高级字段（approvedBuilds/registry 等）。
