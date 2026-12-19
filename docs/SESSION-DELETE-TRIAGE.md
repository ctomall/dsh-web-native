# 「会话删除」缺口复核：Host 未提供 session 删除 remote（第 143 轮）

## 背景

README / STATUS-137 的「仍未完成」里一直列着「会话删除」。此前没有认真确认：这是没做，还是 Host 根本没有这个能力？

## 复核证据（2026-12-19）

1. 从 `D:\deepseek\resources\app.asar` 的 typert remote 描述符里提取 `sessionController` 的全部方法（`"<method>":{service:\`sessionController\``）：

   ```
   session/attachment, session/cancel, session/control, session/create, session/events,
   session/follow, session/fork, session/list, session/observeEvent, session/observeProjections,
   session/observeState, session/page, session/projections, session/prompt, session/rename,
   session/search, session/selectModel, session/state, session/updateQueue, session/wait
   ```

   **没有 delete/remove/destroy**。

2. 全量扫描 app.asar 中所有远端方法名的 delete/remove/discard/purge 变体，只有：

   ```
   schedule/deleteInactive, pluginManager/removeBundle, messageFeedback/delete,
   workspace/delete, connectors/removeServer, liveshareShares/removeSessions
   ```

   其中 `liveshareShares/removeSessions` 是 Live Share 分享里的会话成员移除，不是删除会话；
   `workspace/delete` 是删工作区（我们已做）。
   扫描包含 `session` 的 workspace 方法：`archiveSession / archiveAllSessions / unarchiveSession / pinSession / unpinSession / insertSessionBefore`。

3. CDP 直接打 `POST /api/session/delete`（用不存在的 session id，避免误删）→ HTTP **404 not found**，该 remote 不存在。

4. `session/delete` 一词只出现在 app.asar 里捆绑的 **ACP / agent 协议类型**（`sessionCapabilities.delete`）与文档中，
   那是外部 agent 协议，不是本项目的 DSH web remote gateway 可调用的端点。

## 结论

Host 当前没有「删除会话」的 remote；网页端可用的会话级动作是 **归档**（`workspace/archiveSession` 等，已实现并真机验证）。
因此该缺口 **retire**（不是未实现的 UI 工作）：README 的「仍未完成」中移除「会话删除」，timeline 的 `gap-session-delete`
标记为 retired，并记录复现证据。若未来 Host 增加删除能力，再评估接入。
