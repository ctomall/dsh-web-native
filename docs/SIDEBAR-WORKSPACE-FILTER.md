# 侧栏点击工作区按 cwd 过滤会话（v0.446.0，第 335/448 轮）

- 之前 `SidebarDrawer.WorkspaceRow` 整行 `.clickable {}` 是 no-op；现在：
  - `SidebarSessionItem` 新增可选 `cwd`；ChatScreen 映射真实 `DshSessionSummary.cwd`，并把 `workspacePaths` 传给侧栏。
  - 点击工作区行：`workspaceFilter = 当前名称`（再次点击清除）；选中行用 `DshColors.bgLayer2` 背景标示。会话列表只保留 `cwd` 与 `workspacePaths[name]` 匹配的会话；置顶/归档/搜索在过滤后的集合上沿用原逻辑。
  - `sameSidebarWorkspacePath` 归一化反斜杠/正斜杠、首尾空白/末尾斜杠、忽略大小写；`sidebarSessionsForWorkspace` 对 null/blank 路径或缺失 cwd 返回不匹配。工作区列表变化时若当前过滤名失效则清空。
  - 仅本地视图过滤：不改变新任务的工作区选择、不调用 Host、不会移动/删除会话。
- 新 `SidebarWorkspaceFilterTest` 2 条（Windows/Unix 斜杠/大小写/尾斜杠匹配；null/blank/无cwd不匹配），总单测 **98→100**。
- 真机：安装含改动 debug（当时 v0.445.0/code446 源码）→侧栏点 `Ctomall` 行 @[103,1289]→会话列表为空（该工作区无匹配 cwd）；截图 `sidebar-workspace-filter-1080.png`；再次点同一行过滤清除、会话列表恢复（OK/Imported…）；点 `default-workspace` 也显示其匹配子集。重启回 OK，无 Host 写入。
- `node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；100 单测、assembleDebug、lintDebug 通过。
- 限制：按 cwd 字符串匹配，若 Host 路径别名/符号链接不同可能不匹配；没有过滤标签可清空的单独按钮（再点同一行）；搜索内容命中来自 Host 全量，列表仍限制在过滤后的会话上。
