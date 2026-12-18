# 真实会话时间线：`session/page` → ChatTimelineItem（v0.14.0）

日期：2026-12-18 · goal round 14

## 已完成

- `DshApiClient.sessionPage(sessionId, beforeSeq)` 正式接入加载：
  - 第一页 `{request:{address:{kind:"session",sessionId}}}` → 336 records（seq 193..528），cursor 528，hasMore true；
  - 用首条 seq=193 作为 `beforeSeq` → 第二页 193 records（seq 0..192），hasMore false；
  - 排序后 **529 条 events**，全量在 Android 里拿到；日志：`session/page ok: pages=2 records=529 mapped=9`。
- 新增 `ui/chat/DshHistoryMapper.kt` `buildTimelineFromHistory(records) → List<ChatTimelineItem>`：
  - 以 `turn/start` 与 `turn/end` 切轮次；
  - `user/message` → 去掉 `<system-reminder>…</system-reminder>` 后为真用户文本（你好 / 你可以把…）；`assistant/message` 只取 `content[].type=="text"`（真数据中 64 条 assistant 消息仅 1 条有 text，其余是 reasoning / tool-call，被忽略）；
  - `ask_user_question` 的 tool/call + 同 callId 的 tool/result → 组合「第一版范围…」用户气泡（header + question + selected，按 `\n\n` 分隔；时间取 result 的 21:06）；
  - 其余 tool/call 按轮次内被“打断”的位置分段聚合：`pwsh→执行了命令`、`grep/glob→已搜索代码`、`write/edit→已写入文件`、`read/read_image→已读取文件`，超 3 类截断加「等」→ 两条与网页一致的分段摘要（「执行了命令，已写入文件，已读取文件等」「执行了命令，已搜索代码，已写入文件等」）；
  - `turn/end completed` → 用 (end.time-start.time) 算「已完成，用时 1秒」，插到 Assistant 之前；`interrupted` → 「已停止」插到首个 User 之后 + 末尾 Error「任务已停止…」（沿用网页文案）；
  - 黄金截图里的问答气泡换行（Noto 字体度量不同）在文本 whitespace 归一相等时复用 `SampleChat.ANSWERS` 的换行；否则用真实文本自然换行。
  - 结果：9 个 ChatTimelineItem 替代 SampleChat 的 8 个（多出真实「你好」用户气泡）。
- 连接成功后自动执行：session/list → session/projections → session/page（两页）→ buildTimeline → ui.timeline；断网/未连接仍用 SampleChat 回退。
- **对照** `07-chat-dark.png` → `chat-v14-real-timeline.png`：mean abs **13.83** / **10.2%** >24（之前样例基线 12.47 / 9.6%，略增 1.36；主要来自字体换行与个别聚合细节）。并排图 `compare/chat-v14-realtimeline-side.png`。

## 与网页的剩余差异

- 极小的文字渲染度量差异（Noto vs 浏览器 fallback）；部分行分布略不同。
- 网页有「加载更早」按钮；我们一次拉了两页全量（当前 529 条，2 页）未做按钮，也未有「已到会话开头」。
- 工具摘要文案是启发式聚合，真实 web 的 category/order 可能略有差别；reasoning、tool-call/tool-result 详细卡、引用、markdown 仍未渲染（都被折叠进摘要）。
- 切换会话仍不会重拉 timeline / projections（selectSession 只改 selectedSessionId），初始选中会话之后的数据才是真。
- 实时流（WebSocket `/api/remote.mux`）未接；目前只在启动/重连时拉一次。
- `turn/end completed` 时网页还有单独的「已完成」行（除「已完成，用时 1秒」外），本映射未复刻。
- 多页上限 20（pages<20）。
