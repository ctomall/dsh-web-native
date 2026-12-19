# 工具调用详情卡（v0.114.0，第 117 轮）

## 之前

`DshHistoryMapper` 只把 `tool/call` 的工具名放进一个 `mutableSetOf<String>()`，turn 内聚成一条
`ProcessSummary(label = processLabel(names))`（如「执行了命令等」）。用户看不到每个调用的参数、结果与是否失败。

## 实现

- `ChatUiState.kt`：新增 `@Immutable data class ToolCallDetail(callId, name, arguments, resultText: String? = null, isError: Boolean = false)`；
  `ChatTimelineItem.ProcessSummary` 增 `details: List<ToolCallDetail> = emptyList()`（默认空，旧样例/其它构造点不受影响）。
- `DshHistoryMapper`：工具集合从 Set 改 `linkedMapOf<callId, ToolCallDetail>`：
  - `tool/call`（非 ask_user_question）→ 记录 callId/name/arguments；
  - `tool/result` → 若不是 ask_user_question 的答案，则回填该 callId 的 `resultText = contentText(content)` 与 `isError = message.optBoolean("isError")`；
  - `flushTools()` → ProcessSummary 附上 `details = tools.values.toList()`，label 仍由 `processLabel(names)` 生成。
  - 实时路径不变：follow 事件并入 historyRecords 后再次 `buildTimelineFromHistory`，因此工具调用/结果到来后详情自动更新。
- `ChatScreen.kt`：
  - `ProcessSummaryRow(text, details)`：有 details 时在行尾显示「N 项 ›」并可点击（整行）打开 Dialog。
  - `ToolDetailsDialog`：宽 340dp，`heightIn(max=560dp)`，标题「工具调用详情 · N 项」+「关闭」，内部纵向滚动列出每个 `ToolCallDetailCard`。
  - `ToolCallDetailCard`：工具名（等宽）、isError 时红字「失败」、右上「展开/收起」；「参数」为等宽原始 arguments 文本（折叠 3 行 / 展开全部）；「结果」（isError 时「错误输出」）为等宽文本（折叠 4 行 / 展开全部），空显示「(空)」。

## 真机验证（emulator-5556，真实 DeepSeek-V4-Pro）

1. 在上一轮真实模型验证的 session-58fb7e6b… 上，用参考 host 的 `session/prompt`（CDP）发送：
   `Use the pwsh tool to run: echo hi. Then reply with exactly: hi`
   （`adb input text` 的英文会被 Gboard 拼音联想改写，所以这轮真实工具 prompt 走 CDP 直接投递给同一会话；
   app 的 follow 流照常收到事件。）
2. DshRealtime logcat：`tool/call seq=43` → `job/registered` → `job/settled` → `tool/result seq=46` →
   `step/end` → `step/start` → `stream text len=2` → `assistant/message seq=50` → `turn/end`。
3. UI dump：时间线出现「执行了命令等」+「1 项 ›」（之前没有），并有「已完成，用时 4秒」和回答 `hi`。
4. 点「1 项 ›」→ dialog：标题「工具调用详情 1 项」、卡片 `pwsh` /「展开」/「参数」/`{"command": "echo hi", "description": "Echo hi"}` /
   「结果」/`hi`（含换行）。点「展开」→ 文本变「收起」（展开态）；截图 `chat-v112-tool-details.png`。点「关闭」回到时间线。
5. 42 单测 + assembleDebug 通过（无新增单测，此路径依赖 JSON 事件解析与真机验证）。

## 未做 / 限制

- 没有 1:1 复刻 web 的按工具类型专用卡（diff 编辑器、终端输出、搜索命中、read_image 预览等），只是统一的参数/结果文本详情卡。
- `contentText` 只取 text part；image 结果不显示（只显示文字/空）。
- 未做「工具调用错误」的专门真机样例（isError 仅按字段映射，UI 有红色错误分支但未验证）。
