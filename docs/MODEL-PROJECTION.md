# 从 projections.modelSelection 恢复已选模型显示（v0.103.0）

- 之前 Chat 启动后模型标签总显示「请选择模型」（`selectedModel=null`），即使 host 的 session/projections 里有 `modelSelection.next`。v0.97 切换会话会清掉旧 selectedModel，但没有读回新会话。
- `DshProjectionSummary` 新增 `selectedModelProvider: String? = null`, `selectedModelId: String? = null`（放末尾默认，不破坏旧位置构造）。
- `sessionProjections` 解析 `values.modelSelection.next ?: lastUsed` 的 provider/model。
- ChatScreen 投影加载后：
  - `selectedModel = modelCatalog.firstOrNull { modelId == projection.selectedModelId }?.displayName ?: projection.selectedModelId ?: ui.selectedModel`
  - 如果 projection 先到且 fallback 模型后到，在 fallback 设置 availableModels 时再把 raw id 映射成 displayName。
- 真机：启动 log `session/projections ok: turns=1 steps=1 …` → `models/catalog fallback from settings: 2 models`；uiautomator 模型标签之前显示「请选择模型」，现在显示 **DeepSeek-V4.1-Flash**（host modelSelection: provider deepseek-account, model deepseek-flash, reasoningEffort high）。
- 截图 `chat-v106-model-projection.png`。30 单测 + assembleDebug 通过。

## 限制

- 只映射显示 label；没有显示 reasoningEffort，没有在此处触发模型调用（host 仍无 key）。
- `modelSelection.next` 与 `lastUsed` 都在时优先 `next`；投影缺失 modelSelection 时保持原 selectedModel；未做 `session/selectModel` 成功路径真机验证。

## v0.104.0：模型菜单当前项 checkmark
- 之前 ModelMenu 只列模型名，没有当前选中标记（ui.selectedModel 虽已有但未传）。
- ModelMenu 增 `current: String? = null` 参数；ChatScreen 调用传 `ui.selectedModel`；行末当 model==current 画 DshIcon(CheckMark, labelPrimary, 14dp)。
- 真机：v0.103 projection 标签显示 DeepSeek-V4.1-Flash；点标签 [672,2340][921,2400] → 菜单 uiautomator 文本 DeepSeek-V4.1-Flash | DeepSeek-V4-Pro；截图 chat-v107-model-menu-check.png。
- 30 单测 + assembleDebug。
- 限制：checkmark 无独立 content-desc（仅视觉）；fallback 当前无路由点击仍 toast；未真机验证有效 catalog 的模型切换。
