# Home 首屏输入发送 → 真实新会话（v0.59.0）

## 之前的问题

Home 的 HeroComposer 直接调 `ChatUiState.submit`：只在本地 timeline 追加一个 User 气泡；`selectedModel == null` 时甚至只打开 modelMenu。Home 仍停着，服务端没收到任何 session/create 或 prompt。

## 实现

- `ChatScreen` 新增 `sendFromHome` lambda（在 compose 作用域里，与 chat onSend 同样的状态机）：
  1. 取 `ui.draft.trim()`，空或 `creatingHomeSession` 中则忽略；
  2. connection==null 保留旧行为（`ui.submit(time)` 本地样例）；
  3. 否则 `creatingHomeSession=true`、`ui.withDraft("")`；
  4. 协程：`DshApiClient(conn).sessionCreate(cwd)`（cwd=当前会话 cwd 或第一个有 cwd 的会话）→ log `session/create ok: <id>`；
  5. 重新 `listSessions()` → `ui.openChat().copy(sessions, selectedSessionId=created, title="新会话", timeline=emptyList(), historyRecords=emptyList(), historyLoading=true, ...)`；
  6. `sendingSessionId=created` → `sessionPrompt(created,text)` → log `session/prompt ok: <id>` → `refreshToken += 1` → 与 Chat onSend 相同的 1.2s listSessions 轮询 quiet 退出（WS turn/end 也会提前清 sending）。
  7. 失败：log `home prompt failed: …`，清 sendingSessionId，恢复 draft=原文本；finally creatingHomeSession=false。
- `HomeContent`/`HeroComposer` 加可选 `onSendDraft: (() -> Unit)?`；Home 的 editor Enter 和 SendButton 都优先走真实回调，无回调时才保留旧 submit（供单独预览/测试）。
- `AppScreen.Home -> HomeContent(..., onSendDraft=sendFromHome)`。

## 真机验证

- 右按钮打开右侧边栏 → 更多工具 → 创建你的插件 → Home（action 预填 draft「帮我创建一个 DSH 插件」）。
- 点发送按钮（content-desc 发送消息，bounds center 1040,1518）：
  - log：`session/create ok: session-778fe914-5859-43df-87b7-a8ddf246bb15`
  - log：`session/prompt ok: session-778fe914-5859-43df-87b7-a8ddf246bb15`
  - UI 立即进入 Chat：标题「帮我创建一个 DSH 插件」、User 气泡带 10:47；随后真实错误块「处理失败 — llm-deepseek: no API key for provider route "deepseek-official"; store DEEPSEEK_API_KEY through the credentials service …」；stats「1 轮 1 步 · 0 tok/s」。
  - 截图：`docs/reference/android-screens/chat-v59-home-send.png`。
- 23 条单测 + assembleDebug 通过。

## 限制

- 该 host 仍无 API key，所以成功回答仍未验证；prompt 会接受后失败。
- 不检查 selectedModel（Home 原 `submit` 在 selectedModel null 时只开菜单）；现在直接发送，若以后模型路由不可用会由服务端报错。
- 新建会话成功后不改 Home 的 selectedWorkspace（只用现有 cwd）；不会自动关闭 Home 状态以外菜单（openChat 已清）。
- 失败时若 session 已创建，draft 会填到新会话 Composer；若 create 失败仍在 Home 恢复 draft。

## v0.67.0：Home 所选模式映射为真实 agentPreset
- ChatScreen 新增 `agentPresetIdFor(label)`：标准模式→standard、聊天模式→chat、PTC 模式→ptc、极简模式→minimal、创造模式→cordis。
- sendFromHome 调 `sessionCreate(cwd, agentPreset=presetId)`，log `session/create ok: <id> preset=<id>`；listSessions 后 log `session/create preset persisted=<summary.agentPreset>`。侧栏 onNewChat 也传当前 selectedMode 的 preset。
- 真机：右栏→更多工具→创建你的插件→Home 标准模式改为「聊天模式」→点发送 → log `session/create ok: session-98bae0ff… preset=chat`；紧接着 `session/create preset persisted=chat`；prompt accepted 后真实 no API key 错误。证明模式选择进入真实 session 创建。
- 26 单测 + build 通过。
- 限制：Home 的「标准模式/聊天模式/…」只映射到这 5 个已知 id（未知 label fallback standard）；其他 mode 菜单项/自定义 preset 未支持；已选 mode 只保存在内存，不持久化。

## v0.74.0：Home 所选模式本地持久化（selectedMode restore）
- SharedPreferences dsh_ui_prefs 新 key selected_mode。ChatScreen 增加 modeRestored 门控：
  - LaunchedEffect(Unit) 读 selected_mode → 非空则 ui.copy(selectedMode=saved) → modeRestored=true；
  - LaunchedEffect(ui.selectedMode, modeRestored)：仅 restored 后写回，避免启动瞬间用默认 标准模式 覆盖。
- 真机：右栏→更多工具→创建你的插件→Home，选「极简模式」；prefs 出现 `selected_mode=极简模式`；force-stop/start→同样进 Home→uiautomator 显示「极简模式」。随后手动切回「标准模式」并确认 prefs 还原。
- 26 单测 + build。
- 限制：仅本地模式 label（仍只映射5个已知 id）；不跨设备；不持久化 Home 草稿。
