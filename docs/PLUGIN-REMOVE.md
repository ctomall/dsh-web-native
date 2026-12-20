# 插件页：removeBundle API 与「移除插件包？」确认框（v0.238.0，第 129/140 轮）

> 后续（第 143 轮 / v0.252.0）：用本地 dshprobe bundle 已真机完整验证 install→移除按钮→确认框→removeBundle applied→installed0；
> 见 `PLUGIN-INSTALL-REMOVE-SUCCESS.md`。本文的“未实测”限制已被那次实验解决。

## 改动

- `DshApiClient.kt`：新增
  `suspend fun pluginRemoveBundle(name: String): JSONObject = rpc("pluginManager/removeBundle", JSONObject().put("name", name))`。
  返回原始 value JSONObject；失败由 rpc/Throwable 处理。
- `PluginsContent.kt`：
  - 新状态 `removeTarget: DshPluginBundle?`、`removeBusy`、`removeMessage`。
  - `removeBundle(bundle)`：调 `pluginRemoveBundle(bundle.name)`；`application=="failed"` 或 `packageResult.exitCode!=0`
    → `removeMessage="移除失败（stage / application / exit N）"`（保留对话框）；否则清 removeTarget、置
    `pluginActionMessage="已移除插件包 <name>（<application>）"`、`refreshKey+=1` 重载 bundles/inventory。
  - `RealPluginBundleRow` 新可选 `onRemove`：仅当 `bundle.removable` 时在状态字右边显示强调色「移除」
    （disabled while pending；未改其他固定高 58dp 的行）。
  - 点击「移除」→ 新 `Dialog`「移除插件包？」显示包名 + 说明 + 取消/移除（busy 时禁用/移除中…）；确认才发 RPC。
- 无新单测。

## 验证（emulator-5556，light/font1.0/1080x2400，debug 包）

- 重建 test/assemble 成功 → 安装重启 → 侧栏(69,66) → 插件(150,360) → dump：
  `插件包 29 项 · 已启用 2 · 已安装 0 @[53,719][542,767]`，列表前 8 项里 **没有任何「移除」匹配**
  （0 matches），说明在参考 host 上没有任何 `removable` bundle；UI 移除确认框因此无法在当前 host 触发。
- 已按截图/逻辑静态检查；重启回 chat。

## 未做 / 限制（诚实）

- **没有真机/真实 RPC 验证 removeBundle**（无法在参考 host 得到 removable bundle；没有制造假 bundle 改动 host）。
  成功/失败返回字段假设与 installBundle 的 `application/stage/packageResult.exitCode` 类似，未实测。
- 没有验证列表「移除」按钮在行里出现时的实际像素（可能挤，尤其小屏+1.3）；没有撤销/卸载进度/取消请求。
- install 成功路径仍缺（host 无 pnpm）；gap-plugins 仍有缺项。
