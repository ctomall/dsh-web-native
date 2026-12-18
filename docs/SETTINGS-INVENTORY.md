# 侧栏账号菜单 + 设置页 v1（通用设置上半部，v0.20.0）

- 参考：`docs/reference/screens/19-settings-dark.png`（设置页），`20-account-menu-dark.png`（账号菜单）
- 实测：`docs/reference/measurements/settings-metrics.json`
- 采集：`probe-account.mjs` / `probe-settings.mjs` / `probe-settings-metrics.mjs`
- 实现：`ui/settings/SettingsContent.kt`、`ChatScreen.kt` 的 `AccountMenu` 与路由、`ChatUiState.accountMenuOpen / openAccountMenu() / openSettings()`。

## 入口路径

侧栏底部「更多」现在打开 **账号菜单**（之前会直接打开「连接 DSH」，本轮改了）：
- 菜单 [12,670,124,128]，圆角16、padding4 → 3 行 116×40：`设置 / 意见反馈 / 登录`。
- 「设置」→ `openSettings()`：`AppScreen.Settings`，关侧栏/菜单。
- 「登录」→ 关闭菜单并打开既有的 `ConnectionDialog`（把连接 DSH 的入口暂挂在登录项；web 里这是账号登录）。
- 「意见反馈」→ 仅关菜单；返回键按顺序：先关菜单 → 侧栏/弹层 → 设置页回 Chat。
- 点侧栏遮罩 `closeSidebar()` 会同时清 accountMenuOpen。

## 设置页（全屏弹层，390×844，背景 #2C2C2E）

- Header（0..48）：标题「设置」x16 y22，16/24 weight500；右侧「打开配置文件」94×28 @244,20（radius8、1px borderL3、12/18）+8gap+关闭 28×28 @346,20（+ icon 旋转45°成 ×）。
- Tabs（48..114）：横向滚动行 top padding12 bottom14；按钮高40，宽 108/108/121.1/108（通用设置/模型/Agent 预设/远程连接），gap4、radius12、padding 横14、icon16+gap8+14/22。active = 通用设置 bg **#43454A**；第4个 tab 在 390 宽被裁切（scroll 可滚）。
- 内容滚动区（114..844，横 padding16，top8 bottom24）：
  - h2「通用设置」18/28 500 @y122。
  - y174「常规」h3 13/22 500 → card @y206 宽358（border 1px white20%，radius20，内 padding 16）：
    - 语言 row 68h：label 14/22 + 右侧 82×36 下拉（bg #353638、radius12、padding 14、文字14/22 + chevron）；分隔线 1px。
    - 外观：label 14/22；3 个 84h 选项竖排 gap8（bg #353638、radius20，居中 icon20 + gap4 + 14/22）。**跟随系统**为选中（bg #43454A + 1px #979DA6 边）；点击可切换本地选中（不会改真实主题）。
    - 字号大小：左 title 14/22 + 4gap + 描述 12/18 labelTertiary；右侧 72×36 stepper（"14"+上下箭头）、“px”、chevron；分隔线。
  - y712「会话偏好」h3；card @y744：第一行「会话默认权限」/说明「选择新会话的默认权限模式」/下拉「工作区内修改」138×36；分隔线；第二行「工作步骤展示」/「选择希望看到多少工具调用细节」/下拉「详细」82×36（只到第二行，下方其它偏好未实现）。
- 图标用 material / DshIcons 近似：通用设置 gear=Material Settings、模型 databaseOutline、Agent agentPresetOutline、远程 apiOutline；外观 WbSunny / DarkMode / Computer。
- 画面对照：mean abs **4.70 / 4.4%**（settings-page.png vs settings-v1.png）。

## 交互状态

- 设置页就是 `AppScreen.Settings` 的 Composable 路由，无独立 Activity。返回键 → Chat（uiautomator 验证）。
- 外观选项仅本地 state 高亮切换（深色/浅色/跟随系统不会真的改主题）。
- 其它设置控件（下拉/打开配置文件/字号步进/模型/Agent预设/远程连接 tab）都是占位 clickable，无后端/无状态持久化。
- 尚未实现：设置页的其余 sections（从「工作步骤收起时机」往下：收起后回复、个性化推荐、显示代码工作视图、性能与用量、启用新版文件预览、交互与快捷键、数据管理、版本与更新）；模型 / Agent 预设 / 远程连接 三个 tab 的内容；「设置」里接入 DSH 连接入口（现在只能从账号菜单的「登录」进）。

## 本轮验证

- 流程：装 debug → 开侧栏 → 点「更多」→ 账号菜单 → uiautomator 点「设置」→ 设置截图；对照 4.70/4.4%。
- 返回：设置页按 Back → Chat（uiautomator 查得聊天文本）。
- 新增单测 `accountMenuOpensSettingsAndCloseSidebarClearsMenu`，总数 **20** 条全过。
- 另加截图：`docs/reference/android-screens/account-menu-v1.png`。

## v0.21.0 补充：通用设置其余部分已补齐

- 实测参考（`settings-mid.png` / `settings-bottom.png`，`probe-settings-scroll.mjs`）：设置滚动区 `scrollHeight=1919`、client 730（`settings-mid-metrics` / `settings-bottom-metrics`）。
- 「会话偏好」卡剩余行（全部用实际文案）：
  - 工作步骤收起时机 — 选择何时自动收起工作步骤 — 下拉「回答结束后」124×36
  - 收起后显示的回复 — 工作步骤收起后，保留哪些助手回复 — 下拉「全部回复」110×36
  - 个性化推荐（switch，默认 ON）—「针对你对 DSH 的个性化需求，在回答下方展示推荐卡片」
  - 显示代码工作视图（switch，默认 ON）—「开启后，显示轨迹、本轮代码差异，可选择完整的 Agent 预设切换」
  - 性能与用量 — 选择性能与用量信息展示的详细程度 — 下拉「详细」82×36
  - 启用新版文件预览（switch，默认 OFF；无描述）
- 新 section「交互与快捷键」：繁忙时的发送行为（长描述 + 下拉「排队发送」110×36）/ 快捷键（描述 + 按钮「编辑快捷键」98×36）。
- 新 section「数据管理」：在使用官方模型 API 时上传 Session Log（switch 默认 ON）/ 导入 DeepSeek 会话（长描述 + 按钮「导入」58×36）。
- 新 section「版本与更新」：一张卡「当前版本：0.3.0-rc.4」。
- 本地 state：`switches` 集合（个性化推荐、显示代码工作视图、上传 Session Log 默认 true；启用新版文件预览 false），点击 switch 只切换本地高亮；所有下拉/按钮仍占位。
- 滚动对比：把设置页滑到底后截图 `settings-v1-bottom.png` 对 `settings-bottom.png`：mean **12.96 / 10.9%**。差异来自字体换行导致总高度/底部对齐略有偏移（比如「编辑快捷键」被挤成「编辑快捷」、说明少一行），不是功能缺失。
- 未做：模型 / Agent 预设 / 远程连接三个 tab 的内容；「打开配置文件」「编辑快捷键」「导入」等动作；持久化 / 后端；真正主题切换；字号步进真正改变字号。
