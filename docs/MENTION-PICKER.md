# Composer @ 提及选择器：fileReferences/list + sessionReferenceResolver/candidates（v0.139.0，第 142 轮）

## 之前

- composer「+」按钮 `onAttachClick = { ui = ui.withDraft(ui.draft + "@") }`，只在输入框插了一个 `@`，没有候选列表；
  附件/mention picker 一直是缺口。

## Host API（CDP 实测）

- `fileReferences/list {agentId: sessionId, query}` → `[{path, kind:"file"|"directory"}]`，最多 20 条；
  query 是 `@` 后面的文本：`''` → 根目录前 20 个（全是目录）；`dsh` → `dsh-web-android/app/src/...` 等；`dsh-web-android/docs/` → docs 下的文件。
- `sessionReferenceResolver/candidates {agentId, query}` → `[{sessionId,label,displayTitle,cwd,sameWorkspace,createdAt,mention}]`，
  mention 是规范化串 `@[<displayTitle>](dsh-session:<base64…>)`；`query ''` 返回 21 条。

## 实现

- `DshApiClient`：新 data class `DshFileReference(path,kind)`、`DshSessionMention(sessionId,label,displayTitle,mention)`；
  `fileReferencesList(agentId,query)`、`sessionMentionCandidates(agentId,query)`（array value 走 rpcResult 解析）。
- `ChatScreen` 新增 `mentionFiles/mentionSessions/mentionError` 状态 + `mentionQuery = mentionQueryOf(ui.draft)`：
  `mentionQueryOf`: 取最后一个 `@`，要求它在开头或前一字符是空白，且其后没有空白（有空白 → 不弹）；返回 `@` 后面的串。
  `LaunchedEffect(mentionQuery, ui.selectedSessionId, connection)`：为 null → 清空；否则 `delay(180)` 防抖后并行调
  fileReferencesList + sessionMentionCandidates → 写 state；log `DshMention: mention query='<q>' files=N sessions=M`（失败 log.w + 显示红字）。
  `pickMention(text)`：把 draft 最后一个 `@` 到结尾替换为 `text + " "`，清空候选，log `DshMention: mention picked: …`。
- `ChatComposer` 新参数 `mentionFiles/mentionSessions/mentionError/onMentionPick`（默认空/空操作）；
  Column 顶部在有候选或错误时渲染 `MentionPickerCard`（在 GoalBar/InputBar 上方）。
- `MentionPickerCard`：圆角 18dp、bgLayer1、border、`heightIn(max=300.dp)` + 内部 verticalScroll；两段：
  「文件与目录」最多 8 条（左侧 目录/文件 小标签，右侧 path 单行省略，点击 `onPick("@" + path)`）；
  「会话」最多 8 条（左侧 会话 小标签，右侧 displayTitle/label，点击 `onPick(session.mention)`）；error 红字「提及搜索失败：…」。
- ChatScreen 调用 ChatComposer 时传入上述 state 与 `{ pickMention(it) }`；「+」行为不变（draft + "@" → query ""）。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 会话（OK）→ 点「+」（desc 添加文件或调用指令 [84,2238][126,2280]）→
   log `DshMention: mention query='' files=20 sessions=21`；UI：`文件与目录`、`目录 Weftrix / _aec-tools / … / agent-expert-presets`；
   截图 `chat-v128-mention-picker.png`。
2. 点 `Weftrix` 行 → log `mention picked: @Weftrix`；EditText text `@Weftrix `；选择器关闭（无 文件与目录）。
3. 重启后点「+」→ 在卡片内上滑（两次）→ `会话` 段出现：session-8dfdadd0… / Reply with exactly response ×3 /
   「用安卓原生复刻 dsh 手机端」等；点该会话行 → log `mention picked: @[用安卓原生复刻 dsh 手机端](dsh-session:InNlc3Npb24…Ig)`；
   EditText text = `@[用安卓原生复刻 dsh 手机端](dsh-session:InNlc3Npb24tMmM2YmMyZDgtOTY1Mi00NmE4LTkzNDAtZTg0MmUxZjc4N2RiIg) `；
   截图 `chat-v128-mention-session.png`；重启清掉 draft。
4. CDP 已验证 query 过滤（'dsh'、'dsh-web-android/docs/'、'docs' 等）；43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 真机自动化没成功输入过滤词（Gboard 组合输入/焦点不稳），只经 CDP 验证了 query 参数；UI 的 onValueChange → mentionQuery 逻辑按同一参数。
- 只做了 @mention：没有附件上传（fileUploads）、没有 `/` 命令选择器；mention 选中后就是纯文本串，不做 chip 高亮/图标。
- 每段最多 8 条（API 最多 20 条）；路径含空格时输入阶段 query 会被空白终止（只能从初始/上层目录候选里点选）。
- 「+」按钮仍只能插入 @（未做 + 菜单）。
