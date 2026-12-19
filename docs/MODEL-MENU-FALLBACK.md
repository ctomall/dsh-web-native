# Chat 模型菜单：无 catalog 时的设置模型 fallback（v0.81.0）

- 之前 host `models/catalog` 返回 0 组（无 API key、无 routableProviders）→ 模型菜单只显示「暂无可用模型」。
- 现在 ChatScreen 在 Chat 屏的 `settingsDescribe` 成功且 `modelCatalog` 为空时，读取 `llm-deepseek.value.models`（id/name），构造 fallback DshModelOption：
  - provider `deepseek-official`，providerName `DeepSeek`；
  - 真机读到 `DeepSeek-V4.1-Flash`、`DeepSeek-V4-Pro` → log `models/catalog fallback from settings: 2 models`。
- 同时修复竞态：session/list 的初始 effect 若 catalog 为空，不再把 fallback 的 availableModels 覆盖为空；refresh effect 同样仅在非空时更新，之后 settings 再填 fallback。
- **修复 `DshApiClient.sessionSelectModel` 缺少 withContext(Dispatchers.IO)**：真机选择 fallback 模型时曾抛 NetworkOnMainThreadException；现已 IO 包装。
- 选择保护：当模型来自 fallback（`modelsFallback=true`）时，点击选项不发 selectModel 请求；log `model select ignored: no routable provider (configure API key first)` + Toast「请先配置 API 密钥后再选择模型」+ dismiss。
- 真机：菜单出现两项 DeepSeek-V4.1-Flash / DeepSeek-V4-Pro；点击 Flash 后 log blocked，未调用 API；模型标签仍「请选择模型」。此前未加保护的请求被 host 拒绝 `session/model-unavailable`。截图 `chat-v81-model-available-hint.png`。
- 28 单测 + assembleDebug 通过。

## 限制

- fallback 模型只是设置里配置的模型清单，不代表当前可路由/已配置密钥；无 key 时不能选中。
- 配置有效 API key 后 models/catalog 应会返回真实 groups（未在本 host 验证成功）；此时会走原 session/selectModel 路径。
- Toast文字是提示，不提供跳转 Models 设置页的快捷入口；模型菜单布局不一定与 web 完全一致。

## v0.82.0：模型选择失败时显示 Toast
- ChatScreen 模型菜单 `onSelect` 的 `sessionSelectModel` catch 之前只 log + dismissMenus，用户看不到任何反馈；现在加 Toast「模型选择失败：<message 截断140字>」。
- 真机未触发该通用失败路径（fallback 被 modelsFallback 拦截，无有效 catalog 可成功调用）；仅编译 + 28 单测 + assembleDebug。日志保留原 W 级别 session/selectModel failed。
- 限制：错误消息可能较长/英文原文；没有重试按钮或跳模型设置快捷入口。
