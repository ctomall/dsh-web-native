# 首页（新会话空态）v1

- 基准：`docs/reference/screens/03-home-empty-dark.png`（390×844 @3x）
- 线上实测：`docs/reference/measurements/home-clean-metrics.json`（用了 `.tmp/.../measure-home.mjs` + `measure-home-clean.mjs`）
- 实现：`ui/chat/ChatScreen.kt` 里的 `HomeContent / HeroHeadline / HeroWorkspaceRow / HeroComposer / HeroEditor` + `ChatUiState.screen = AppScreen.Home`
- 对照：`docs/reference/compare/home-v1-side.png`（左参考右安卓）

## 入口 / 导航

- 侧边栏「新会话」按钮、品牌按钮 → `ChatUiState.openHome()` → `screen = Home`（侧栏/菜单同时收起）。
- 侧边栏任一会话行 → `openChat()` → `screen = Chat`（样例目前都是同一个聊天页；回退后仍保留滚动位置与状态）。
- 首页左上角同样有侧栏按钮；右上角有镜像的“打开右侧边栏”按钮（仅样式）。
- 不新增独立 Activity/路由；`ChatScreen` 根据 `ui.screen` 在 Chat / Home 两套 body 间切换，共享 sidebar 与权限/模型菜单 overlay。

## 布局（390×844 CSS px）

- 上半部分是 AppFrame 40px 的 top strip；下面 `scrollBody` 宽 383（右侧 2px margin 给 scrollbar），`justify-content:center`。
- `composerSeat`：x0, y322, 383×240，垂直居中在 [40..844]：
  - headline block y322..366（高 44；实际 32 文本行 + 12 神秘 gap）
  - 间隙 12 → 工作区/模式行 y378..406（高 28）
  - 间隙 8 → Composer card y414..530（高 116）
  - 底部 32 → seat 结束 y562
- Headline 行：x24, y322, 335×44，padding 0 24，中心对齐：
  - 鲸鱼标 34×25（x62..96，fill 白），gap 10；
  - 标题组宽 215：`探索未至之境`（26px/32px，500，宽 156） + gap 7 + `预览版` 徽章（52×21，y324，padding `1px 7px 0`，圆角 999，背景 rgb(52,65,91) #34415B，1px 白 8% 边框，12/18 500）。
- 工作区/模式行：x0, y378, 383×28，padding 0 16 0 20，gap 2：
  - 「默认工作区」按钮 117×28：padding 0 8、gap 4、folder 16、label 13/20 500、chevron 14。
  - 「标准模式」按钮 106×28：同上，图标 agent-preset-outline；两按钮 gap 2。
- 首页 Composer（区别于聊天页的 docked composer）：
  - 外层 hero：宽 383，padding 0 16；卡片 351×116，圆角 28，背景 #2C2C2E，描边 0.5px 白 12% + shadow 同聊天卡片，padding-top 8，gap 12。
  - 输入区 347×52（y422..474；margin-right 4）：占位文字 `16px/24px #81858C`，内 padding top4 left14。占位原文 `描述你想要构建的内容, / 调用指令, @ 文件或对话`，在 390 宽下折两行（“...文件或 / 对话”）。draft 为空时显示占位。
  - 控制行 y486..530（351×44，padding 4 8 8）：+ 32 圆 #353638；权限触发 50×28；弹性空隙；模型触发 95×28；16 gap；发送按钮 32 圆 #7AAAFF。与聊天页同一套 `PermissionTrigger / ModelTrigger / SendButton`。
  - **首页没有底部统计 dock**（聊天页才有）。
- 顶部两个浮动按钮：左 28×28 @12,11（打开侧栏），右 28×28 @350,11（右栏，panel-left 水平镜像）；色 `#CFD3D6`。

## 已实现交互

- 输入 draft 共用 `ChatUiState.draft`（home 与 chat 同一 draft 状态）；发送/IME Send → `submit(now)`（未选模型同聊天：打开模型菜单）。
- 权限/模型菜单从首页触发也打开（位置换算：权限 bottom=356dp、模型 bottom=360dp；聊天页分别是 72/76dp）。
- 侧边栏（含遮罩、关闭、新会话→Home、会话行→Chat）在首页同样工作。
- 控件点击区仅占位：工作区选择、标准模式选择、右侧边栏、+ 按钮、发送反馈等未做。
- 未做：首页→聊天真正创建会话、首页的输入后滚动/自适应高度、动效；长文本时 hero 居中高度变化还未验证。

## 对照结果

- `03-home-empty-dark.png` ↔ `chat-v5-home.png`：**平均绝对差 3.67，2.9% 像素 >24**（在现有截图对照里最好的一张）。
- 对齐：顶部两个按钮、鲸鱼标/标题/徽章位置、工作区/模式行、卡片几何、占位折行（两行）、控制按钮位置、无 stats dock。
- 差距：字体度量（标题行 329..349 最差，Noto vs Windows fallback 的题头字重/宽）、模式与工作区小图标、个别文字字重看起来略重、占位 letter-spacing 轻微差。
- 返回聊天后截图与基线一致（`chat-v5-back.png` 363,141 B = chat-v1/v2 同尺寸/同体积）。

## v2 首页选择器菜单（工作区 / 模式）

参考截图：`docs/reference/screens/` 暂无归档时见 `.tmp` 采集的 `home-workspace-menu.png` / `home-mode-menu.png`；安卓：`chat-v6-workspace-menu.png`、`chat-v6-mode-menu.png`；并排：`compare/home-workspace-v1-side.png`、`compare/home-mode-v1-side.png`。

### 工作区菜单（点「默认工作区」）

- 浮层 `[20,410,238.4,293.5]`，圆角 16，padding 4；`menuOpaque` 近似（实测参考模糊后底色约 rgb(38,38,43)）。
- 顶部搜索行高 40：search 图标 16 + 「搜索工作区」占位（15/20），底部 0.5px 分隔线；输入可实时过滤工作区。
- 列表可滚动：项高 34，padding 6 8，圆角 12，gap 6，13/20；文件夹图标 16（当前项 folder-open）。8 个工作区按侧栏同序。
- 列表尾部有分隔线和「+ 添加工作区…」项。
- 选一项 → `selectWorkspace()` 更新 `selectedWorkspace`、关闭菜单、首页 hero 行文字随之改变。

### 模式菜单（点「标准模式」）

- 浮层 `[54,410,324,338]`，圆角 16，padding 4；5 个 item：316×66，padding 6 8，圆角 12。
- 每项：标题 14/20 500 + 描述 13/18（实现字 12.5 以在宽度内放下），被选中项右侧有 ✓。
- 内容（按实测）：
  1. **标准模式** — 处理代码、文件和资料，适合大多数任务。Agent 会按需使用检索、编辑和终端等工具。
  2. **聊天模式** — 接近 DeepSeek 网页端的对话体验：按需联网搜索、阅读链接后作答。不读写文件，也不运行命令。
  3. **PTC 模式** — 包含标准模式的所有能力，更适合批量调用工具，并对结果进行筛选、整理、去重、统计或汇总的任务。
  4. **极简模式** — Agent 使用终端和图片读取工具，并支持上下文压缩，适合测试和对比其基础表现。
  5. **创造模式** — 用对话定制 DSH：让 Agent 编写插件，添加新功能或界面；也能组合工具和提示词，创建自己的模式。
- 选一项 → `selectMode()` 更新 `selectedMode`、关闭菜单、hero 行文字随之改变。

### 交互/状态

- `ChatUiState` 新增 `workspaceMenuOpen/modeMenuOpen/selectedWorkspace/selectedMode`，所有 popover 互斥，`dismissMenus` 一并关闭；打开侧栏/切 screen 也会关闭。
- 共用全屏透明 scrim：点外部关闭；选择后关闭。
- 所有菜单面板（权限/模型/工作区/模式）改用不透明 `menuOpaque #26262B`，修掉半透明 .64 时底层文字穿透的鬼影；GoalBar 仍保留原来的 `menuSurface`（它背后是纯色）。
- 实机 adb 走通：首页→打开模式菜单→点外部关闭→打开工作区菜单；截图已归档。工作区菜单可点选 `erp` 更新 hero 行（`chat-v6-workspace-selected.png`，该张为旧版半透明截屏）。

### 对照结果

- 工作区菜单 `home-workspace-menu.png` ↔ `chat-v6-workspace-menu.png`：平均绝对差 6.52 / 4.1% 像素 >24。
- 模式菜单 `home-mode-menu.png` ↔ `chat-v6-mode-menu.png`：平均绝对差 10.69 / 8.4% 像素 >24。
- 参考图都带 hover tooltip（打开侧边栏）/ 不同滚动位置；我们的菜单滚动位置默认在顶部，底部「添加工作区…」需滚动才可见（参考图滚动在底）。
- 残留：模式描述字在 13sp Noto 下会截断，已降到 12.5sp 近似；个别描述仍可能省略；字体/滚动条细节不同。
