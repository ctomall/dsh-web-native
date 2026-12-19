# Composer 发送 `/` 指令：commands/execute（v0.158.0，第 161 轮）

## 之前

- `/` picker 只把 `/name ` 插进 draft；发送时所有文本都走 `session/prompt`（把 `/goal` 当普通消息发给模型），没有执行命令。

## Host API（app.asar 描述符 + CDP）

`commands/execute`（direct，scope agent wire agentId）：args `{agentId, line: "complete slash-command line",
submittedAttachments: [{type:"file",receiptId}|{type:"image",mediaType,data,name}]}`。
返回 `{commandId, result:{kind, text}}`（"settled execution"；`undefined` 当语法/名字不解析）。
CDP 实测 `/plan off` → `{commandId:"cmd-acbded50-1", result:{kind:"success", text:"Plan mode is already inactive."}}`。

## 实现

- `DshApiClient`：新 data class `DshCommandOutcome(commandId, kind, text)`；
  `commandsExecute(agentId, line, attachmentReceiptIds=emptyList())` → 组 `submittedAttachments`（file receipt）→ rpcResult
  `commands/execute`；error 抛 IOException；`value` 为 null → 返回 null (unresolved)；解析 commandId/result.kind/text。
- `ChatScreen` onSend（在调用 sessionPrompt 之前）：`commandLine = text.trim()`；若 `startsWith("/")` →
  `commandsExecute(sid, commandLine, receipts)`；outcome != null 时：
  log `DshCommands: commands/execute ok: <line> kind=<kind> commandId=<id> text=<text 前200>`；
  `Toast.makeText(context, outcome.text.take(300), LONG)`（多行 text 直接显示）；`pendingUploads = emptyList()`；
  `refreshToken += 1`；`return@launch`（不调 sessionPrompt、不进发送后的 running 轮询）。
  outcome == null → fallthrough 到原 sessionPrompt 逻辑。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → plus（105,2259）→ 「插入 / 指令」→ slash picker（`commands query='' total=6`）。
2. 点 `/goal @[74,1746][160,1794]` → EditText text `/goal `（带尾空格）。
3. 点发送（957,2259）→ log：
   `DshCommands: commands/execute ok: /goal kind=success commandId=cmd-acbded50-2 text=No goal is currently set.`
   下一行 log `DshCommands: Usage: /goal [<objective>|clear|edit <objective>|pause|resume]`（text 多行）；
   随后 `DshBackend: session/projections ok …`、`session/page ok records=138 mapped=41` 刷新（无 session/prompt 行，说明没发给模型）。
   Toast 显示同一 text；timeline 没新增用户气泡。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 匹配规则简单：draft trim 后以 `/` 开头的所有文本都先试 commands/execute；unresolved 返回 null 时按原逻辑发 session/prompt（未真机验证此分支）。
- 命令结果只 Toast + log，不是持久化卡片；不会解析 outcome 里可能的结构化变更（依赖 refreshToken 的普通刷新）。
- `kind:error` 也只 Toast；没有命令参数补全/hint；`/goal` 等状态变化后的 UI 只靠 refresh。
- 附件以 receipts 传给 submittedAttachments；没有 image 类型附件。
