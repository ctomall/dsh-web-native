# 侧栏顶部「更多」与视图选项接通（v0.438.0，第 327/440 轮）

- `NavSection` 新增 `onMoreClick`；`SidebarDrawer` 调用时传已有的 `onMoreClick`（与底部「更多」相同）。顶部 `NavRow(DshIcons.appsAddOutlineRegular, "更多")` 不再用默认空 onClick。
- `WorkspaceHeader` 新增 `showArchived: Boolean` 与 `onViewOptionsClick`：滑杆按钮由空 `HeaderIcon("视图选项")` 改为切换 `SidebarDrawer.showArchived`，无障碍描述动态为「显示已归档会话 / 隐藏已归档会话」。已有 `WorkspaceAndSessions` 的 `showArchived` 分支不变（有归档会话时显示「已归档」区与行）。
- 真机：安装含改动 debug→侧栏：
  - 顶部「更多」@[111,511] → 出现与底部更多相同的「设置 / 意见反馈 / 登录」菜单；
  - 滑杆按钮 @[589,656] → dump `DESC=隐藏已归档会话`（原为显示已归档会话）；滚动到列表底部未出现「已归档」区（当前 live session 列表没有匹配的归档项，无法在本轮数据真机确认展开后的归档行）。
  - 重启回 `OK`。
- 94 单测、assembleDebug、lintDebug 通过；`node tools\ui-smoke.mjs` → 16 PASS 行 / exit0。
- 限制：视图选项目前只接通已有的显隐已归档开关，不是完整的排序/筛选菜单；首轮归档列表为空，未验证归档行实际出现，也没有新截图。
