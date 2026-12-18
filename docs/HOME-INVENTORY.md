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
