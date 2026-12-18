# 发送中 Stop / 取消生成（v0.27.0）

- 协议来自安装包 `dsh-api-session-controller`：`session/cancel` params `{request:{sessionId}}`（`SessionCancelRequest`，additionalProperties false）；返回 `{accepted:true}`。
- Android：`DshApiClient.sessionCancel(sessionId): Boolean` 调 `session/cancel`。
- ChatScreen 本地发送状态：`sendingSessionId: String?`（绑定发起发送的 session；不是全局 boolean）。
  - `isSending = sendingSessionId != null && sendingSessionId == ui.selectedSessionId`。
  - 在已连接且有选中会话时 `sessionPrompt` 前设 `sendingSessionId = sid`；轮询到运行结束（或异常）的 finally 中，若仍是同一 sid 则清空。
  - 发送中（同一会话）：右下发送按钮变为 **白色 Stop 方块**（10×10 rounded 2，仍为 32px 圆 accent 底），点击不发送、改为调用 `sessionCancel(sid)`；`Log.i DshBackend session/cancel ok: <sid> accepted=true`。
  - 切到其它会话时 Stop 隐藏（因为 isSending 绑定选中 id）；切回来仍显示直到该轮结束。
  - 无连接/离线样例仍走旧的 `submit` 路径，不受影响。
- 真机验证（debug + 参考 host 无 API key）：
  - logcat `session/prompt ok: session-73391...` → 300ms 后再点同一按钮 → `session/cancel ok: ... accepted=true`。
  - 等轮询 quiet 两个周期后 uiautomator 查得「发送消息」回来了（Stop 消失）。
  - 之前 v0.17 已验证真实发送与 error turn 映射，这次只加取消。
- 单测 20 条仍通过（取消走真接口，没有单测）。

## 限制

- Stop 只取消当前 active Agent turn，不删除 pending inbox（协议如此）。
- 取消请求失败只打 log，不向 UI 报错；点击后要等下一次轮询 quiet 才收起 Stop（最多约 2.4s）。
- 发送中的轮询仍为 1.2s 全量 refresh，并非 WebSocket。
- 切会话/切页面期间发送循环仍会继续刷新 sessions；仅 UI Stop 按选中 id 显示。
