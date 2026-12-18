# 右侧边栏「开始」页 v1（v0.33.0）

- 参考：`docs/reference/screens/27-right-sidebar-start-dark.png`（live `.tmp/.../right-sidebar.png`）
- 实测：`docs/reference/measurements/right-sidebar-metrics.json`（probe-right-sidebar*.mjs）
- 安卓截图：`docs/reference/android-screens/chat-v33-right-sidebar.png`
- 对照：**mean abs 2.46 / 2.8%**（非常接近）

## 入口与状态

- ChatHeader 右上「打开右侧边栏」按钮（DshIcons.panelLeftOutline，flip）现在有 onClick → `ChatUiState.openRightSidebar()`。
- 新 AppScreen.RightSidebar；`ChatScreen` when(screen) 加分支 → `ui/panels/RightSidebarContent.kt`。
- BackHandler enabled 包含 RightSidebar → openChat（uiautomator 已验证返回聊天页）。
- 面板里「退出全屏」（CloseFullscreen material icon）与「收起右侧边栏」（DshIcons.panelLeftOutline）都调用 openChat；未做「分栏」（网页在窄栏显示 disabled，本实现没画）。
- 其它菜单/侧栏在打开 anterior 会关闭（sidebarOpen/accountMenu/menus 全部 false）。

## 页面（390×844，底色 #151517）

- 顶部 38 高：左侧 padding start10、28 高 Row：Explore 16 图标 +5 gap +「开始」13/18.2 labelPrimary。
  - 右上 TopEnd padding top10 end6：两个 28×28 圆角8 图标按钮，间隔4（对应网页的「退出全屏」@324、「收起右侧边栏」@356；没有做 [292] 的「分栏」disabled 按钮）。
- 内容宽 342（横 padding 24），居中：先 Spacer 216 → Explore 46×46 tint white 18% → Spacer 30 → 三张卡：
  - **工作区文件** 高68：Folder 图标 20 橙色 #E6A23C +14 gap + 标题 14/19.6 labelPrimary +3 gap + 描述 11/15.4 labelTertiary「浏览会话工作区的文件」。
  - 间隔15。
  - **新建终端** 高66：DshIcons.terminalOutlineRegular accent 蓝 + 标题「新建终端」+4 gap + chevronDown 12（"选择 Shell"）+ 描述 11/15.4「在会话工作区运行命令」。
  - 间隔15。
  - **更多工具** 高56：DshIcons.appsAddOutlineRegular labelTertiary + 标题 14/19.6，无描述。
  - 卡片统一：fill 宽 342、radius20、bg #232324、1px white16% border、横 padding20、Row 垂直居中。点击均空实现（占位）。

## 未做 / 限制

- 「工作区文件」「新建终端」「更多工具」仅卡片；没有文件浏览器、终端、工具菜单页面。
- 无「分栏」按钮；无右侧边栏滑入动效（直接换 screen）。
- 设备窗口/多栏等桌面布局未做；网页此页在手机布局下是全屏。

## v0.34.0：更多工具子菜单
- 参考 `docs/reference/screens/28-right-sidebar-more-dark.png` + `right-sidebar-more-metrics.json`。
- RightSidebarContent 加 `moreToolsOpen` 本地 state：点「更多工具」卡切换展开/收起；点前两张卡会关闭子菜单。
- 子菜单（`MoreToolsSubmenu`）：在第三张卡下 4 gap，宽342、高76、radius16、bg #232324、1px white16%、padding4；两行 334×34（padding横8、radius12、13/20、gap6）：
  - 浏览更多插件（DshIcons.pluginPinwheelOutlineRegular 14）
  - 创建你的插件（DshIcons.plusOutlineMedium 14）
- 真机：右侧边栏→更多工具→截图 `chat-v34-right-more.png`，uiautomator 同时见两行文案；对照参考 **mean 3.88 / 3.5%**。
- 两行仍为空 clickable（打开插件市场/创建插件页未做）。

## v0.36.0：更多工具子菜单两项接线
- 「浏览更多插件」→ `state.openPlugins()`（打开现有 Plugins 页；不是独立的插件市场）。真机验证：右侧边栏→更多工具→点该项→uiautomator 出现「内置插件配置」。
- 「创建你的插件」→ `state.openHome().withDraft("帮我创建一个 DSH 插件")`（回 Home 样例并把提示词放进草稿）；未做点击截图验收。
- 其它入口（工作区文件、新建终端）仍无动作；插件页的安装/发现等也仍静态。
