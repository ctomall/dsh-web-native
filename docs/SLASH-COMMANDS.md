# Composer `/` 指令选择器：commands/list（v0.141.0，第 144 轮）

## 之前

- Composer 占位文案有「/ 调用指令」，但输入 `/` 没有任何候选列表；上一轮只做了 `@` mention picker。

## Host API（CDP 实测）

`commands/list {agentId: <sessionId>}` → 6 个指令（`definitionId,name,description,input.hint`）：

- compact — Compact older conversation history
- export — Download this Session log as a ZIP archive
- feedback — Record feedback about this session（hint `<text>`）
- goal — Set or view the goal for a long-running task（hint `[<objective>|clear|edit <objective>|pause|resume]`）
- permission — Switch the permission preset (sandbox mode + approval policy)（hint `<preset>`）
- plan — Enter or leave plan mode（hint `[off|message]`）

缺 agentId 会被 gateway 以 arguments-invalid 拒绝。

## 实现

- `DshApiClient`：data class `DshSlashCommand(name, description, hint)`；`commandsList(agentId)` → `commands/list`（array 走 rpcResult）。
- `ChatScreen`：`slashQueryOf(draft)` 取最后一个 `/`（也接受全角 `／`），要求它位于开头/空白之后且尾部无空白；
  `LaunchedEffect(slashQuery, selectedSessionId, connection)` 延迟 120ms → `commandsList(sid)` → log
  `DshSlash: commands query='<q>' total=6`；`slashMatches` = name/description 包含 q（ignoreCase）；
  `pickSlashCommand(name)` → draft 最后 `/` 到结尾替换为 `"/$name "`，log `DshSlash: command picked: /<name>`。
- `ChatComposer` 新参数 `slashCommands/onSlashPick`；`slashQueryOf(state.draft) != null && slashCommands.isNotEmpty()` 时
  在 MentionPickerCard 之前渲染 `SlashCommandPickerCard`：标题「指令」，每行 `/name` + description（单行省略），最多 8 行，
  300dp 内滚动，点击即插入。
- 全角兼容：Gboard 中文输入法下 `/` 会变 `／`、`@` 会变 `＠`。`slashQueryOf/pickSlashCommand` 接受 `/`/`／`，
  `mentionQueryOf/pickMention` 接受 `@`/`＠`（插入时统一写半角）。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 点 draft 聚焦 → `input keyevent KEYCODE_SLASH` → Gboard 输入 `／`：
   log `DshSlash: commands query='' total=6`；UI dump：`指令`、`/compact`、`/export`、`/feedback`、`/goal`、`/permission`、`/plan`；
   截图 `chat-v129-slash-picker.png`。
2. 点 `/goal` 行 → log `command picked: /goal`；EditText text `/goal `；picker 关闭；重启清 draft。
3. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 选中只做「插入 `/name `」文本；**没有**调用 `commands/execute`（发送后的命令执行路径未验证）。
- 未显示 input.hint 参数提示；未做参数补全。
- 过滤逻辑在客户端（name/description contains q），真机未输入过滤词验证；无匹配时卡片不显示（无「无匹配」提示）。
- `/` 与 `@` 的 picker 同时存在时只按当前 query 显示对应一个。
