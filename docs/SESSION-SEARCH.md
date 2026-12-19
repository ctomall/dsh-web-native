# 左侧栏会话搜索（标题 + session/search 内容命中）v1（v0.49.0）

## 协议

- `session/search` args `{request:{query:"<literal>"}}`；结果 `value={items:[{sessionId,snippet}],hasMore}`（schema 来自 `dsh-api-session-controller`）。
- 参考 host（隔离 `DHS_HOME`）实际返回：
  `gateway/internal: session search failed: SessionQueryError: session search is disabled: this deployment configures the session-query index with openAt "never"`。
  所以该 host 不可用/未启用内容索引；不能在这里验证 snippet。非禁用部署才可返回命中。
- 不是 `session/list` 的标题过滤：内容索引由 Host 配置，`openAt "never"` 时只能本地按标题筛。

## Android 实现

- `DshApiClient.sessionSearch(query)` → `DshSessionSearchResult(hits:List<DshSessionSearchHit(sessionId,snippet)>, hasMore)`。
- `SidebarDrawer` 新增 optional `connection`；`LaunchedEffect(searchOpen, query, connection)`：
  - 空/未打开搜索：清空 hits/error/loading；
  - 250ms debounce → `sessionSearch(query)`；loading/error 状态；错误保存 message。
  - `hitBySession = hits.associateBy{sessionId}`。
- 过滤保持本地标题匹配为主体，并合并内容命中：
  `shownSessions = local titles.contains(query) + sessions in hitBySession`（distinctBy id）。
  因此 search API 禁用时标题过滤照旧工作。
- 新增搜索结果下方提示（在 WorkspaceHeader 下）：
  - loading: 「正在搜索会话内容…」；
  - error: 「内容搜索不可用，仅按标题筛选」。
- `SessionRow` 新增 optional `snippet`；命中会话行高度 46（title 14/20 + snippet 11/16 labelTertiary，均单行 ellipsis）；无 snippet 保持原 32 高布局。
- ChatScreen 把 `connection` 传给 SidebarDrawer。

## 真机验证

- 新构建 → 左侧栏 → 搜索 icon → 输入 `wstest`：Host 返回上述内容索引禁用错误 → 侧栏显示「内容搜索不可用，仅按标题筛选」，无结果。
- 改输入 `dsh` → 同一错误提示；隐藏键盘后列表仍显示本地标题匹配 `用安卓原生复刻 dsh 手机端`。
- 截图：`docs/reference/android-screens/chat-v49-sidebar-search.png`；23 单测 + assembleDebug 过。

## 未做 / 未验证

- 未在生产/启用索引的 Host 上验证 `items[].snippet` 渲染（只用 schema/示例类推导）；如果该 Host 实际返回多条同 session 的 hit，目前 `associateBy` 只保留最后一条。
- 无 `hasMore` 翻页；搜索不会在高亮 snippet 内匹配词；`wstest` 无本地命中时空白列表没显式空态；搜索 loading/error 不是滚动列表内部分。
- 搜索大小写遵循 API query 语义；输入框每次关闭搜索清空 query。
