# 侧栏搜索无结果空态（v0.461.0，第 350/463 轮）

- 之前搜索打开、query 非空、内容搜索已结束且 `shownSessions` 为空时侧栏下方完全空白，没有提示/清除入口。
- `SidebarDrawer` 在 WorkspaceHeader 的搜索状态提示之后新增条件行（仅 `searchOpen && query.isNotBlank() && !searchLoading && shownSessions.isEmpty()`）：
  - 左侧 labelTertiary 11sp「没有匹配的会话」；
  - 右侧 accent 11sp 可点「清除搜索」→ `query = ""`（保留搜索框打开，列表恢复，不调用 Host）。
- 与内容搜索失败提示可同时出现（内容搜索不可用时仍按标题本地过滤，无结果同样给空态）；与工作区筛选条/空态按钮互不冲突。
- 真机：安装含改动 debug→侧栏点搜索 icon @[483,635]→输入 `zzzz-no-such-session-xyz`→等待3s dump：
  `内容搜索不可用，仅按标题筛选`、`没有匹配的会话 @[47,765][549,796]`、`清除搜索 CLICK @[549,723][688,796]`；
  截图 `docs/reference/android-screens/sidebar-search-no-results-1080.png`；点「清除搜索」后输入框 text 为空、空态消失、工作区/会话列表恢复显示。重启回 OK。
- `node tools\ui-smoke.mjs`→16 PASS行/exit0；106单测、assembleDebug、lintDebug通过（纯 UI，无新增单测）。
- 限制：只覆盖 `shownSessions` 为空的情况；搜索加载中保留「正在搜索…」提示。内容搜索在参考 Host 当前报不可用，仅本地标题过滤可用；点击清除只清 query 不收起搜索框/键盘。
