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

## v0.54.0：通用设置下拉选项接 settings/update
- 从 settings/describe schema 解析枚举：ui-chat transcriptView {compact,standard,detailed,verbose,normal,expanded}、collapseTiming {completion,next-input}、foldedReplies {all,final}、performanceUsage {compact,detailed}；ui-conversation busyEnter {queue,steer}。
- REMOTE_OPTIONS 映射（label/value）：工作步骤展示→ui-chat.transcriptView（默认 detailed/详细），工作步骤收起时机→collapseTiming（completion/回答结束后），收起后显示的回复→foldedReplies（all/全部回复），性能与用量→performanceUsage（detailed/详细），繁忙时的发送行为→ui-conversation.busyEnter（queue/排队发送）。
- SettingsContent：optionValues state 从 settings/describe 回填；PreferenceRow 加 options/onOptionSelect，SettingsDropdown 可点击 → Material3 DropdownMenu（menuOpaque 背景；choices 文本可点）；changeOption optimistic 更新→settingsUpdate→成功 log；失败回滚 + remoteNotice；未映射的“会话默认权限”仍本地静态。
- 真机：打开通用设置滚动到性能与用量（当前 详细）→ 点下拉 → 菜单出现 简洁/详细 → 点 简洁 → log `settings/update ok: ui-chat.performanceUsage=compact`，UI 变 简洁；再选 详细 → log `...=detailed`，UI 恢复 详细。截图 `chat-v54-settings-options.png`（菜单打开）。
- 23 单测 + build 过。中文选项标签除当前默认外为按语义命名，未逐一对照网页。
- 未做：会话默认权限/permission 默认、外观/字号、模型增删；transcriptView/foldedReplies 等设置对本 App 的聊天 UI 行为尚未实际生效（目前只读写 DSH settings）；option 缺失默认按本 App 的 detailed/completion/all。

## v0.55.0：外观 preference 与字号 fontSize 接 ui-theme
- schema 枚举：preference {light,dark,system}，fontSize number step1 min10 max22 default14。
- SettingsContent：appearance/fontSize 从 settings/describe 的 ui-theme 回填；GeneralSettingsCard 接收 fontSize 与 onFontSizeChange。
- 外观选择：浅色→light / 深色→dark / 跟随系统→system；点击若与当前不同 → optimistic appearance → settingsUpdate("ui-theme",{preference})；成功 log，失败回滚 + remoteNotice。
- 字号步进：FontSizeStepper 显示动态 fontSize，上/下箭头 Box 可点 → ±1 within 10..22 → settingsUpdate("ui-theme",{fontSize})；成功/失败同模式。屏幕坐标实测：增高在 y≈1265，降低在 y≈1300（图示 Dp 对齐）。
- 真机：浅色 → log `settings/update ok: ui-theme.preference=light` 截图 `chat-v55-theme-light.png`；跟随系统 → `...=system`；点字号 + → `ui-theme.fontSize=15` UI 数字 15；再点 - → `fontSize=14` 恢复。23 单测 + build。
- 重要限制：**仅读写/显示偏好，本 App 颜色和聊天字号仍未实际随 ui-theme 改变**（截图仍深色）；语言下拉/更多字体设置（codeFontSize/terminalFontSize/字体族）仍未接。

## v0.56.0：已配置密钥指示 + 移除按钮
- ModelsSettingsTab 的 ProviderCard 新增 onRemove：
  - configured == true 时显示 accent 色「已配置 API 密钥」+ error 色「移除」小按钮（24 高）。
  - 点击移除 → credentialsUnset("DEEPSEEK_OFFICIAL_API_KEY") → 成功 log `credentials/unset ok: …`、configured=false、notice「已移除保存的 API 密钥」；失败 notice 提示。saving 中禁用。
- 真机：模型 tab 输入 dummy key → 保存 → log credentials/set ok → UI 同时出现「API 密钥已保存」「已配置 API 密钥」与「移除」（bounds [981,981][1056,1035]）；点移除 → log credentials/unset ok → 警告文案「未检测到环境变量…」重新出现，notice「已移除保存的 API 密钥」；直接 credentials/describe 读到 configured=false。23 单测 + build。
- 仍未做：其它 provider 的密钥；密钥 show/hide；模型目录实际非空验证。

## v0.66.0：ui-theme.fontSize 真正作用于 Chat 的字号
- ChatScreen 新增 chatFontSize state（默认14）。models/catalog refresh 的 LaunchedEffect(connection,ui.screen) 在 Chat 时额外 settingsDescribe，读 ui-theme.value.fontSize（coerce 10..22），log `DshTheme chat font size=N (ui-theme.fontSize)`。
- 根布局外包 `CompositionLocalProvider(LocalDensity provides Density(density, baseFontScale * (if screen==Chat chatFontSize/14f else 1f)))`：Chat 屏文本（含 header、空态/时间线/Composer）按 14px→Npx 比例缩放；其它屏幕不受影响。
- 真机：启动 log chat font size=14；设置滑到字号，点涨两次 → log ui-theme.fontSize=15、16 → 返回 Chat → log chat font size=16；uiautomator tab bounds 从 [59,150][140,206] 变 [53,150][146,216]，证明字号实际缩放；截图 chat-v66-font16.png。随后直接 settings/update 把 ui-theme.fontSize 还原14。
- 26 单测 + build。
- 限制：appearance 的 light/dark 仍未实际切色（只是存储/选中状态）；fontSize 会缩放 Chat 屏全部文本（含 header/composer），不是严格只缩放会话正文；codeFontSize/terminalFontSize 仍未接。
