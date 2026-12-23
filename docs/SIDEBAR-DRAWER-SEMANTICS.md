# 左侧抽屉交互控件补 Button 语义（v0.574.0，第 463/576 轮）

- `SidebarDrawer.kt` 所有非 import 的 `.clickable` 共26行：
  - **25行改为 `Role.Button`**，覆盖：
    - 抽屉遮罩以外的所有行为：工作区筛选清除、搜索清空、重命名/归档/删除/添加工作区的取消与确认、添加工作区打开/关闭；
    - `SessionMenuRow`、`BrandHeader` 新会话与关闭、`NewChatButton`、`NavRow`、`HeaderIcon`；
    - 工作区切换行、归档展开、`WorkspaceRow`、`WorkspaceRow` 的菜单 icon、`SessionRow` 本体及其菜单按钮、`BottomMoreRow`。
  - 1行保留无按钮语义：抽屉背景的 `clickable(interactionSource = swallowInteraction, indication = null) {}`（吞点击/阻止穿透，不是按钮）。
- 新增 `import androidx.compose.ui.semantics.Role`；仅语义修改，不改布局、坐标、视觉或点击行为。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（涵盖左侧抽屉打开/插件/自动化/设置导航）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role，未 TalkBack/AccessibilityScanner 真机朗读；没有给抽屉遮罩添加关闭说明角色；其它文件（ChatScreen 余下、Automation、Plugins 等）未全量覆盖；角色统一为 Button，没有给列表项做 specialized role（如 Tab）；未改变原有 nested clickable 结构。
