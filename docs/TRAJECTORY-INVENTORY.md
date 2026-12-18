# 聊天页「轨迹」tab v1（v0.31.0）

- 参考截图：`docs/reference/screens/11-interaction-trajectory-dark.png`。
- 入口：ChatHeader 的 `对话 / 轨迹` 两个 tab 现在可点击；`chatView` 本地 state，`ChatTab` 增加 onClick。切到其它 session 时 `LaunchedEffect(ui.selectedSessionId)` 重置回「对话」。
- 数据：`ChatUiState` 新增 `historyRecords: List<DshHistoryRecord>`。历史分页加载成功后与 timeline 一起存入原 records；`selectSession` 切会话时清空。
- 新 `ui/chat/TrajectoryContent.kt`：
  - `buildTrajectoryEntries(records)` 从真实 session/page 事件流派生行：
    * `assistant/message` 的 `message.content` 里 `type=="reasoning"` 的 text → 推理行（DshIcons.sparkle，accent 紫）；
    * `tool/call` → 工具行（Icons.Outlined.Build，橙 #E6A23C），文本 `name arguments`，并从 `tool/result` 按 callId 找到输出末尾 ` → result`（只留前160字符）；
    * 事件按 seq 排序；空白压缩为单空格；每行单行 ellipsis。
  - 顶部筛选标签（时长 / 轮次 / 调用 / 子调用，带小 chevron，**还是死的**）；右上 170×32 搜索框（DshIcons.search 15、placeholder「搜索」、可输入并本地过滤行文本）；空态「正在加载轨迹…」/「没有匹配的轨迹」/「暂无轨迹」。
  - 行：左右 padding16、上下5、icon15 + gap9 + text13/20 labelSecondary；内容滚动区底部按 goal bar 是否存在留 176/132 dp 空。
  - 底部 GoalBar、ChatComposer 等仍与对话页共用。
- 真机：开 73391 → 点「轨迹」→ 截图 `docs/reference/android-screens/chat-v31-trajectory.png`；uiautomator 得到「时长 轮次 调用 子调用」和推理/工具行真实文本。
- 与 golden 11 的粗略 compare：**27.55 / 15.9%**。差异原因：golden 是 2轮64步的旧画面，当前 4轮66步；没有实现顶部「输入/模型/工具」彩色柱状概览；没有「（仅工具调用）」分组标签；筛选按钮无功能；首行/字重/行高与网页不同；行文字直接用推理原文，网页有自己截断与分组。
- 单测 20 条仍过。

## 未做

- 顶部柱状/耗时图与四个筛选 dropdown 交互；turn/step 分组、折叠、只工具调用标记；
- 虚拟化列表/分页（当前一次性 Column 约百行，首次切换可能有 1–2 秒卡顿）；
- 点击行展开详情、与对话页滚动位置互通、搜索防抖/高亮。
