# 消息级 fork atSeq（v0.115.0，第 118 轮）

## 背景

之前「更多操作 → 分叉会话」只调 `session/fork {sessionId}`（Host 省略 atSeq 时选最近完成轮前缀），没有 web 轮尾的
「分支」动作。web 的 `TurnTailNodeView` 把该轮 `turn/end` 的 seq 传给 `forkAt(seq)`，Host 的
`session/fork` 支持 `atSeq`（**inclusive** 的源事件 seq 边界），cut 到精确位置（未闭合的 cut 会补 synthetic closers）。

## 实现

- `DshApiClient.sessionFork(sessionId, atSeq: Long? = null)`：非 null 时 `request.atSeq = atSeq`。
- `ChatTimelineItem.ProcessDone` 新增 `atSeq: Long? = null`；`DshHistoryMapper` 在 completed turn 的
  ProcessDone 里写 `atSeq = end.seq`（turn/end 事件的 seq）。
- `ChatScreen`：把原 more-menu 的 fork 逻辑提成局部 `forkCurrentSession(atSeq: Long?)`（共享 toast/log/列表刷新/selectSession）；
  more-menu 调 `forkCurrentSession(null)`。
- `TimelineContent(items, onForkAt)`；`ProcessDone` 传 `atSeq` → `ProcessSummaryRow`。
- `ProcessSummaryRow` 在 `atSeq != null` 时行尾渲染一个「分支」按钮（`DshIcons.branchOutlineRegular` + 文本），点击调 `onForkAt(atSeq)`。
  `ProcessSummary`（工具摘要）没有 atSeq，所以不显示分支。

## 真机验证（emulator-5556，真实 V4-Pro 会话 58fb…）

1. 安装后重启进入 58fb 会话：3 个「已完成，用时 N秒」行尾都出现「分支」按钮（UI dump bounds 可点）。
2. 点最新一轮（用时 4秒 / turn 4）的「分支」：log `session/fork ok: session-58fb… atSeq=52 -> session-7b395650…`；
   列表刷新 19 sessions；自动切到新会话，`session/page ok … records=54 mapped=11`（含到 seq=52 的全部内容）。toast「已从该轮创建分支会话」。
3. 在 7b395650 会话里点更早一轮（用时 3秒）的「分支」：`session/fork ok: … atSeq=21 -> session-bd4f1312…`；
   `session/page ok … pages=1 records=23 mapped=3`；UI 只显示 1 轮 1 步（第一轮提问与回答，后两轮被裁掉）。
   → atSeq 的精确边界生效（不是整会话 fork）。
4. 截图 `chat-v113-fork-at-turn.png`（fork 后只剩 1 轮，ProcessDone 带「分支」）。

42 单测 + assembleDebug 通过（未新增单测；依赖真机验证）。

## 未做 / 限制

- 未复刻 web 的 `branchUnavailable`（后面还有 chat node 时禁用分支）逻辑；未做 branch 快捷键。
- fork 后的新会话 model 选择回到了默认 V4.1-Flash（因为 atSeq 前缀里模型切换还没发生）——符合预期。
- 未验证 fork 在 open 轮 / migration preflight（allowMigration）等边界。
