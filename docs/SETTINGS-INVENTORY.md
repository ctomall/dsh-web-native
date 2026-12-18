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

## v0.22.0：模型 tab v1 + 设置 tab 可切换

- `SettingsTabStrip` 现在带 `selectedIndex/onSelect`；点 tab 真正切换内容并 `scrollTo(0)`。tab 0 = 通用设置（已完整，重新截图保持 4.70 / 4.4%）；tab 1 = 模型（本轮实现）；tab 2 / 3 = 占位「…设置尚未实现」。
- 实测参考：`docs/reference/screens/23-settings-models-dark.png`（`settings-models-metrics.json`）。
- 模型 tab 内容：
  - h2「模型」16/24 500 @y114（tab 下面无额外 top padding）；描述「填入各提供商的 API 密钥即可使用其模型。」14/22 labelTertiary @y142；gap24。
  - DeepSeek API 提供商卡：bg #353638、radius20、padding 14×16。头部 `DeepSeek API`（14/22 500）+8gap+`deepseek-official`（12/18 labelTertiary，底线对齐）。
  - API 密钥：12/18 500 labelSecondary + ? 图标（questionOutline 14）；输入框 32 高、圆角12、深色底（#202023）、1px borderL3、内部 14/22「留空使用环境认证（DEEPSEEK_API_KEY）」placeholder，可实际输入（本地 state，输入后橙色警告隐藏）。
  - 橙色警告（#DD8629）12/18：「未检测到环境变量。请填写 API 密钥，或设置环境变量 DEEPSEEK_API_KEY。」空输入时显示，2行。
  - 「模型」可折叠标题（13/20 500 + chevron14）；两个模型行 46 高、radius16、1px 白20% 边：deepseek-flash / deepseek-v4-pro；右侧 chevron 14 + 删除图标 16，各有 28×28 按钮占位。「添加模型」90×32 胶囊边框按钮（plus14 + 6gap + 12/18）。
  - 「高级设置」折叠标题（13/20 500 + 右向 chevron）；分隔线；操作条右对齐「取消」58×36 边框 + 8gap +「保存」56×36 白底（bg buttonPrimaryFill，字 #0F1115）。
  - 卡下方 gap24：「添加模型提供商」358×44 圆角20、**虚线** 1px white16% 边框（drawBehind 的 dashPathEffect），plus14 + 6gap + 14/22。
- 对照：`settings-models-v1.png` ↔ `settings-models.png` **mean 6.57 / 5.9%**。
- 仍未做：API Key 保存/请求后端、模型增删/高级设置/添加提供商/取消保存、Agent 预设 tab、远程连接 tab。

## v0.23.0：远程连接 tab v1
- 参考 `docs/reference/screens/24-settings-remote-dark.png` + `settings-remote-metrics.json`。设置 tabs 第4个真正切换：先横向滚 tab 条露出「远程连接」，点选后 tab 条滚回起点（与参考截图的 active tab 被裁切状态一致）；`selectedIndex` 仍高亮可见片段。
- 实现内容（全屏 content 顶部 y114，宽358，h2 16/24 + gap12 的卡片组）：
  - 警告卡：bg #27241F、1px 琥珀 40% 边、radius16、padding12；橙 20 感叹号 + gap8；主文 13/20 两行；下方缩进 20 的两条 1./2. 列表；高约130。
  - 「访问地址」卡：padding16、radius20、1px 白20% 边；h3 14/22 500；gap16；28 高链接框（1px 白12% 边、13/20、单行 ellipsis；显示 `<当前连接 baseUrl>/?token=…`，**不写真实 token**）；8 gap；28 高「复制链接」按钮 → 使用 Compose ClipboardManager 真正复制 baseUrl。
  - 「配对申请」卡：h3 14/22 500 + gap16 + 13/20 两行说明。
  - 外层 gap28 后「设备管理」：h3 14/22 500；gap12；设备卡 radius20 border1 白20%；世界图标 18 +8gap +「Windows 上的 Chrome」14/22 500 + 8gap + 绿色「在线」badge（bg #233C2C，fg #92E0B0，高18，pad 横6，radius4） +8gap + 蓝色「当前设备」badge（bg #34415B，fg #A0C2FE）；下方缩进 26 的「最近登录 2026/12/18 21:08」12/18 labelSecondary。
- 对照：`settings-remote-v1.png` ↔ `settings-remote.png` **mean 9.82 / 8.1%**。主要差异：链接里的 token 用「…」占位、细小间距/排版、警告列表行宽导致换行略不同。
- 未做：真实配对/设备列表来自 `remoteConnection/status` 等 API、复制链接包含 token、吊销/登录时间刷新。设备/时间目前是固定样例展示。

## v0.24.0：Agent 预设 tab v1（设置 tabs 全部有内容）
- 参考 `docs/reference/screens/25-settings-agent-dark.png` + `26-settings-agent-bottom-dark.png` + `settings-agent-metrics.json`。
- 设置 4 个 tab 全部真实切换：0 通用设置、1 模型、2 Agent 预设（新增）、3 远程连接。
- Agent 预设页：
  - h2「Agent 预设」16/24 500 @y114；4 gap；描述「选择 Agent 的工具和工作方式。日常任务用「标准模式」，扩展 DSH 的能力用「创造模式」。」14/22 labelTertiary 两行；24 gap；「内置」12/16 500 labelTertiary；10 gap。
  - 5 张预设卡（358 宽，vertical gap12；radius20；背景 #353638；默认项 border #ADB2B8 其余 1px white20%）：
    * 标准模式 / standard / 新任务默认（白底 pill #F9FAFB 深字 11/17 500）
    * 聊天模式 / chat / 内置（描边 pill）
    * PTC 模式 / ptc / 内置
    * 极简模式 / minimal / 内置
    * 创造模式 / cordis / 内置
    * 标题 15/21 600 + 6 gap + badge；右侧 id 11/21 monospace labelTertiary；描述 13/20.15 labelSecondary 两行 ellipsis；顶部 padding 14×16 bottom12 gap12。
    * 底部 footer 49 高：左起「模式说明」「如何使用」两个 60×36 按钮（12/22 labelTertiary，horizontal gap2），最右 24×24 描边图标（中间一横线）。
  - 第 5 张卡后 28 gap：「自定义」12/16 500 labelTertiary；10 gap；44 高 border1 white16% radius20 按钮「让 Agent 帮我创建预设模式」14/22。
  - 本地 state `selectedPreset` 初始 standard：点卡片切换默认高亮/默认 badge；其它按钮占位。
- 对照：`settings-agent-v1.png` ↔ `settings-agent.png` mean **14.64 / 9.8%**（排版/字重有细微差异：字体换行略不同、footer icon 形状等）。
- 未做：真实 agentPresets API 切换新会话默认 preset、模式说明/如何使用、自定义创建、样式统一。设置 tab 视觉已覆盖完，交互仍有占位。
