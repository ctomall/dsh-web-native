# 右侧边栏全部 clickable 补齐角色语义（v0.572.0，第 461/574 轮）

- `RightSidebarContent.kt` 中所有非 import 的 `.clickable`（共22行）现在都带角色语义：
  - 两个 tab 集合用 `Role.Tab`：终端状态筛选（全部/运行中/已结束）与文件预览多标签 tab；
  - 其余按钮用 `Role.Button`，包括：
    - MoreToolsRow、WorkspaceFileIcon（刷新）、WorkspaceEntryRow（文件/目录项）、RightTopButton、RightToolCard；
    - 关闭/新建文件标签、路径面包屑、搜索清空、文件预览返回、关闭文件预览 tab、加载更多；
    - 关闭/新建终端 tab、TerminalKeyButton、终端发送。
- 原本已有的 `role=Role.Button`（复制文本、错误重试等）保留；本轮只是补语义，未改布局/坐标/点击逻辑/视觉。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（含右侧栏启动/文件/终端等流程）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role 枚举，本轮 Role 语义只通过编译/代码核对；Tab 只有 Role.Tab，没有新增 selected/stateDescription 语义；未 TalkBack/AccessibilityScanner 真机朗读；其它页面（设置等）还没做全量审计。
