# 通用设置真实读写 v1（v0.51.0）

## 协议

- `settings/describe {}` → value `{writable, hasDocument, namespaces:[{ns, schema, value, base, user, revision, applies, secrets}]}`（参考 host 33 个 namespaces）。
- `settings/update {ns, patch}` → merge patch into that namespace's stored user section；result 是 namespace view（含 revision）。
- 参考值：
  - `session-log-deepseek {enabled:true}`
  - `ui-sidebar-documentpreview.newFilePreview:false`
  - `action-cards.enabled:true`
- 说明：schema 也支持 expectedRevision 防覆盖；本实现按设计暂不传（无条件写）。

## Android 实现

- `DshApiClient.settingsDescribe(): List<DshSettingsNamespace(ns,value:JSONObject,revision)>`；`settingsUpdate(ns,patch:JSONObject)`。
- `SettingsContent` 新增 `connection` 参数（ChatScreen 传入）；进入时 `LaunchedEffect(connection)` → settings/describe → 用 remote value 校正本地 switches：
  - `在使用官方模型 API 时上传 Session Log` ↔ `session-log-deepseek.enabled`
  - `启用新版文件预览` ↔ `ui-sidebar-documentpreview.newFilePreview`
  - `个性化推荐` ↔ `action-cards.enabled`（按语义映射，未单独验证该标签对应）
- `toggleSwitch`：映射到的页面开关原为本地假切换，现在 Optimistic 更新 → 后台 `settingsUpdate(ns, {field: newBool})`；成功 log `settings/update ok: ns.field=value`；失败回滚本地并 `remoteNotice="设置保存失败：…"`。
- 不支持/未映射的开关仍只改本地 state；读取失败时 `remoteNotice="读取设置失败：…"` 在通用设置标题下用 error 色显示（不占参考布局）。
- 验证日志：进入设置 `DshSettings: settings/describe ok: namespaces=33`。
- 真机：在通用设置滚动到「在使用官方模型 API 时上传 Session Log」，点右侧 36×20 switch（坐标约 1068,1698）：
  - log1 `settings/update ok: session-log-deepseek.enabled=false`；
  - 再点一次 log2 `...enabled=true`；
  - 之后直接 HTTP settings/describe 读到 server value `{enabled:true}`、user `{enabled:true}`，证明不是本地假切换。
  - 截图 `docs/reference/android-screens/chat-v51-settings-toggle.png`（关闭后）。
- 23 条单测 + assembleDebug 通过。

## 未做 / 限制

- 只映射 3 个视觉开关；其它通用设置（外观/字号/下拉选项/权限默认/繁忙发送行为/快捷键/导入）仍是本地或占位；模型 tab 的 API Key、模型增删、高级设置也未接 credentials API。
- 未传 expectedRevision，无冲突重试；成功后没有重新 describe；不写用户偏好缓存，每次进设置现拉。
- `action-cards.enabled` 与「个性化推荐」的对应是推测；参考 host 该值当前为 true，与默认视觉一致。
