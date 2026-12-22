# 归档当前会话后自动切到下一个活跃会话（v0.469.0，第 358/471 轮）

## 发现的问题

- 用 v0.446 的工作区选择做端到端验证时：新建临时工作区 → 点其行选中 → 顶栏「新会话」实际创建 `session-8d11a550-…`（日志 `workspace=dsh-target-probe cwd=C:\…\dsh-target-probe`，证明选择的 cwd 端到端生效）。
- 随后归档这个**当前选中**的会话，归档成功只把 `running=false`，`selectedSessionId` 仍是它；侧栏里该会话虽收起，屏幕仍停留空白归档会话。重启后也重新打开该归档空白（dump 无标题/0轮0步，ui-smoke 因找不到 OK 基线失败）。清理：归档 probe 会话、删除临时工作区/目录（目录不存在），手动选回 OK 才恢复冒烟。

## 修复

- `ChatUiState` 新增 `afterArchivingSession(sessionId, archivedIds)`：
  - 先把该 session 的 running 置 false；
  - 若归档的是当前选中会话，则从 `sessions` 找第一个 `id != 归档id && id !in archivedIds` 的活跃会话并 `selectSession(next)`（会清空/加载该会话历史，和点击会话行一致）；
  - 若没有其他活跃会话，清 selectedSessionId/title/timeline/history/projection/goal 并 `openHome()`。
  - 归档非选中会话只更新 running，不动选择。
- `ChatScreen` 的 `onSetArchived` 成功后改调 `ui.afterArchivingSession(id, ids)`，并记录 `DshWorkspace: archive session selection: <id|home> screen=<Chat|Home>`。

## 验证

- 新增 `ChatUiStateTest` 2条：
  - `archivingSelectedSessionMovesToNextActiveSession`：A/B/C 中选 B，归档 A+B 后选 C、title C、timeline空、sidebar关、B running false；
  - `archivingNonSelectedSessionKeepsSelectionAndArchivingLastReturnsHome`：归档非选中 B 保持 A；归档最后一个 A 后 selected null、title空、timeline空、historyLoading false。
  - **总单测113→115**；assembleDebug、lintDebug通过。
- 真机（安装含改动 debug，v0.468.0临时构建）：侧栏选中一个可弃的空白会话 `session-64dbdf5e-5978-4692-a3ff-d4623291535d` → 行菜单→归档→确认：
  - log `workspace/archiveSession ok: session-64dbdf5e… archived=10`
  - log `archive session selection: 59144580-a86d-4918-b4f3-a0dd148b1e07 screen=Chat`
  - `session/page ok: session=59144580… records=13`，屏幕标题变为 `Imported auto-refresh probe`（不再是归档的空白）。
  - force-stop/再次启动后仍打开 `Imported auto-refresh probe`，log session/page 为 `59144580…`，没有重开被归档的 `64dbdf5e…`。
- 清除临时工作区 probe：已归档创建的 `session-8d11a550…`；工作区删除 log `workspace/delete ok 05086691-ce3b-411a-8f60-e75aefbb7675`、baseline 8、目录 exists_after=False。注意 probe 空白会话仍保留为已归档（archived=10，无法由当前 UI 删除）。
- 选回 OK 重启后 `node tools\ui-smoke.mjs` 第一次 encounters 插件列表未加载（missing 本机插件...），立即重跑 **16 PASS行 / exit0**；与本修复无关的瞬时加载失败。
- 分页/附件等其它状态未变；不改变 Host 归档 API 或归档确认弹窗。
