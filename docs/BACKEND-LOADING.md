# 会话历史加载 / 失败状态（v0.25.0）

- `ChatUiState` 新增 `historyLoading: Boolean = false`、`historyError: String? = null`。
- `selectSession()` 切到不同会话时立即 `historyLoading = true`、`historyError = null`，同时保留原有清空 timeline/projection 的逻辑；切回同一条会话不清 loading。
- `ChatScreen` 历史加载 effect 开始时 `ui = ui.copy(historyLoading = true, historyError = null)`；projections + 全部分页映射成功后 `timeline = mapped, historyLoading = false`；异常时 `historyLoading = false, historyError = t.message ?: "加载会话失败"`。
- UI：当 `timeline.isEmpty() && historyLoading` 时，在历史列顶部（padding top 64）居中显示 **「正在加载会话…」**（14sp / 22sp labelTertiary）；`timeline` 为空且 `historyError != null` 时显示 **「加载会话失败：…」**；其它情况仍走 `TimelineContent(ui.timeline)`。
- 之所以只在空 timeline 时显示：切会话已主动清空 timeline；刷新同一会话（refreshToken 轮询）时仍保留旧内容，不会闪 loading。
- 单测 `selectingDifferentSessionClearsTimelineAndUpdatesTitle` 增加 `historyLoading` 断言（切换后 true、同一会话 false）；总计 20 条全过。
- 真机：重装 debug 启动后聊天文本与选中会话正常（`chat ready: True`）。

## 仍未做

- 没有 loading 骨架/动画，只是文字占位。
- 加载失败无重试按钮（可通过再次切换会话/重启刷新）；`historyError` 只展示 message。
- 只覆盖投影+时间线拉取，不包括 prompt 提交后的轮询 loading；WebSocket 流式仍未接。
