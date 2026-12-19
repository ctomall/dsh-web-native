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

## v0.52.0：模型 tab 的 DeepSeek 官方 API 密钥保存
- 协议：`credentials/describe {refs:["DEEPSEEK_OFFICIAL_API_KEY"]}` → `{configured,writable,...}`；`credentials/set {ref,value}`；`credentials/unset {ref}`。凭据引用按 models 源码 `deriveKeyRef(provider) = <PROVIDER>_API_KEY`，官方 provider route `deepseek-official` → `DEEPSEEK_OFFICIAL_API_KEY`。
- DshApiClient 增 `credentialsDescribe(refs): Map<String,DshCredentialInfo>`、`credentialsSet(ref,value)`、`credentialsUnset(ref)`；日志只记 ref，不记值。
- SettingsContent 的 ModelsSettingsTab(connection)：
  - 进入 LaunchedEffect 调 credentials/describe → configured 状态；
  - ProviderCard 传入 configured/saving/notice/onSave/onCancel；API Key field 是现有 BasicTextField；
  - 保存：trim 非空 + 未保存中 → credentials/set → 清空字段、configured=true、notice「API 密钥已保存」，日志 `credentials/set ok: DEEPSEEK_OFFICIAL_API_KEY`；失败 `保存 API 密钥失败：…`；取消清空输入/提示。
  - 缺少密钥警告仅在 configured==false 且输入为空时显示（之前无条件看 input 空）；notice 用 accent 色显示。
- 真机验证：模型 tab → log `credentials/describe ok ... configured=false`；输入 dummy `sk-dummy-v52-test` → 保存 → log `credentials/set ok`；UI 出现「API 密钥已保存」；随后 credentials/describe 读到 configured=true、source=file、masked=•••、writable=true（未打印或保存真实密钥）；截图 `chat-v52-apikey.png`。随后 credentials/unset 还原 configured=false，恢复参考 host 原状。
- 23 单测 + build 过。
- 未做：只支持官方 DeepSeek API 这一条 ref；保存后没有刷新 models/catalog、模型列表界面、ChatScreen.modelCatalog 或提示模型可用性；未用真实有效 key 验证模型可用；credentials/unset 无 UI，只能外部还原；API key 是明文 field（无 show/hide）。

## v0.53.0：保存密钥后回聊天自动刷新模型目录
- ChatScreen 新增 `LaunchedEffect(connection, ui.screen)`：仅 `screen == AppScreen.Chat` 时调用 `DshApiClient.modelsCatalog()` 并更新 `modelCatalog` / `ui.availableModels`；log `models/catalog refresh ok: N models`，失败 log warning。
- 这样从 Settings 保存 API Key 后按返回回 Chat（无需重连）会重新拉模型目录；启动时也会运行（和旧连接 effect 的模型加载并存，日志可见两条）。
- 真机验证：启动 log `models/catalog refresh ok: 0 models`；进 Settings 后 back 回 Chat 再出现 `models/catalog refresh ok: 0 models`。当前 host 没有有效 API key / groups 为空，所以仍 0 个模型。
- 未验证：有效 key 保存后 models/catalog 会返回 groups；ChatScreen 的模型菜单实际切换；模型列表相关 UI 仍空态。23 单测 + build 通过。
