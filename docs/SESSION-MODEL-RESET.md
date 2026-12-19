# 切换会话时重置已选模型显示（v0.97.0）

- 发现：`ChatUiState.selectSession(id)` 切换会话时会清 timeline/history/projection，但没有清 `selectedModel`。即使换了 session，模型标签仍显示上一个会话选过的模型（会话级模型本应各自独立）。
- 修复：selectSession 的 `changed=true` 分支 `selectedModel = null`；同 session 重复选择（changed=false）保留原值。
- 新增 ChatUiStateTest `switchingSessionResetsSelectedModelButKeepingSameSessionPreservesIt`：selectedModel demo-model → 同 id 选择保留、不同 id 选择变 null。
- 单测 28→**29** 全过；assembleDebug 通过；真机安装启动 pid 17262 正常，无崩溃。
- 限制：这里只是清掉旧会话显示；新会话若在 host 已选过模型，投影没有返回模型字段，App 仍显示「请选择模型」，需有有效模型路由后再补读取/恢复。
