# 右侧边栏文件/终端「新建标签页」+ 按钮（v0.78.0）

- 之前 WorkspaceFilesPanel 和 TerminalPanel 顶部 plus（content-desc 新建标签页）都是 `.clickable {}` 占位。
- 两个 Panel 各增加 `onNewTab: () -> Unit`；RightSidebarContent 调用时传 `browserOpen=false` / `terminalOpen=false`，即关闭当前文件/终端视图回右侧边栏「开始」页，再从中选择 工作区文件 / 新建终端 / 更多工具。
- 真机（dark）：
  - 打开右栏→工作区文件→顶部「新建标签页」bounds [300,33][348,81] → 点击 → 右侧开始页（出现「工作区文件」）；
  - 再点新建终端→等待→顶部「新建标签页」bounds [390,33][438,81] → 点击 → 同样回开始页。
- 26→28 单测已过；build 通过。
- 限制：不是真正多标签栈，只是回到 start；不会保留当前文件路径/终端 session 在标签条上（terminal 进程可能仍在后台 unless X close）；plus 的 content-desc 未改。
