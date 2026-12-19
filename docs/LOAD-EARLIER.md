# Chat 手动「加载更早的消息」（v0.83.0）

- 之前 history loader 自动最多加载 20 页；到 cap 时 hasMore 被忽略，更早记录没有任何 UI 可取。
- 新增本地状态 historyHasMore / historyOldestSeq / loadingEarlier（不放进 ChatUiState，切 session 的 history effect 开始会清零重置）。
- 初始加载：
  - loop 后记录 `historyHasMore = page.hasMore`，`historyOldestSeq = page.records.firstOrNull()?.seq`。
- Chat 顶部（Spacer 16 后）：
  - 若 historyHasMore，则显示居中 accent 可点击文本「加载更早的消息」；
  - 点击置 loadingEarlier=true，调 `sessionPage(sid, beforeSeq = historyOldestSeq)`；
  - `(newRecords + old).distinctBy(seq).sortedBy(seq)` → buildTimelineFromHistory → ui.copy(historyRecords,timeline)，更新 hasMore/oldestSeq；log `session/page earlier ok: session=… records=261 total=666 hasMore=false`；
  - loading 时文本「正在加载更早的消息…」且不可点击；失败 `historyError`。
- 真机验证（为触发 cap，临时把初始 `pages < 20` 改为 `pages < 1` 构建）：
  - 选 session 73391（session/page 返回 records=405, hasMore=true，实际 API 读到 405 / cursor665 / first261）
  - 滚到顶后 uiautomator 找到「加载更早的消息」bounds [409,264][740,408]；截图 `chat-v83-load-earlier.png`。
  - 点击 → log `session/page earlier ok: session=…73391… records=261 total=666 hasMore=false`；按钮消失。
- 验证后已恢复初始自动 cap=20 并重新 build/install（最终发布代码不会一次只载一页）。28 单测 + assembleDebug 通过；截图为临时 cap 测试下拍摄。

## 限制 / 未做

- 只在存在 hasMore（超大 session >20页）时按钮才会出现；普通 session 看不到。旧消息插入后滚动位置不保持（简单重建 timeline）。
- 并发/切会话已有 sid 校验；但失败会写全局 historyError，重试需重新切会话或 load 流程。
- 没有加载更早的 spinner 动画，只有文字；没有“已全部加载”提示。

## v0.85.0：加载更早后不再自动跳到底部
- 之前 auto-scroll effect `LaunchedEffect(ui.selectedSessionId, ui.timeline.size, scrollState.maxValue)` 会在 earlier 合并后 timeline.size 变化时直接 scrollTo(maxValue)，把用户从顶部拉回底部，旧消息看不到。
- 新增 suppressAutoScrollSize（remember state，初始 -1）：
  - loadEarlier 合并构建 earlierTimeline 后设置 suppressAutoScrollSize = earlierTimeline.size；
  - auto-scroll effect 若 `ui.timeline.size == suppressAutoScrollSize` 则直接 return；所以本次 size 变化及随后的 maxValue 变化不再跳底。
  - 下一次 timeline.size 改变（新消息等）尺寸不同，自动滚底恢复；切 session 的 history load 开头重置 suppressAutoScrollSize=-1。
- 真机（临时 cap1）验证：73391 首屏一页 → 滚到顶 → 点「加载更早的消息」→ log records=261 total=666 hasMore=false；uiautomator 首屏文本变成最早「你好 / 已完成，用时1秒 / 你好！有什么我可以帮你的吗？」；没有 refreshcheck → 证明不再跳到底部。
- 验证后恢复 cap20 rebuild/install；28 单测 + assembleDebug。
- 限制：不锚定原视口内容（保持原 offset，新增旧消息出现在上方），不是严格 position preservation；加载期间无动画。
