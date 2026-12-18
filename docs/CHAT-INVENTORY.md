# 聊天会话页拆解（v1）

基准：`docs/reference/screens/07-chat-dark.png`，390×844 CSS px @3x。
几何与计算样式来源：`docs/reference/measurements/chat-probe*.json`、`chat-metrics.json`（CDP 实测，单位 CSS px）。
源码依据：`dsh-client-ui-conversation/src/client/skeleton/ConversationRoot.module.css`、`InputBar.module.css`、`dsh-client-ui-chat/src/client/chat/{MessageItem,TurnProcessNodeView,StatsPills}.*`、`dsh-client-ui-primitives/src/client/UserMessageBubble.module.css`、`dsh-client-ui-goal/src/client/GoalBar.*`、`dsh-client-ui-theme/src/styles/design-platform.css`。
实现：`app/src/main/java/dev/dsh/webnative/ui/chat/ChatScreen.kt`（静态样例数据，非真实会话）。

## 根与滚动

- 视口 390×844，根背景 `--dsw-alias-bg-base = #151517`；文字主色 `#F9FAFB`。
- 聊天根 `height:100%`，纵向 flex：header 在文档流，下方是 `.scrollBody`（`overflow:hidden`）。
- **滚动视口宽 383**（390 - 7px 滚动条 gutter），水平 padding 32 → **内容列 319 宽**，x 32..351。
- 滚动内容 padding 16px 32px；Composer 是 sticky 覆盖层（z-index 9），不占滚动内容高度。
- 截图态是滚动到底：header 下从“21:00 + 复制”尾部开始，紧接“已停止”。

## Header（0..76）

- `header.an3WzG_header`：390×76，`padding:10px 28px 0 20px`，底部 `0.5px border-l3`（白 16%）。
- 左侧 AppFrame 浮动控制：`打开侧边栏` 28×28 @ (12,11)，圆角 8，图标 16，颜色 `#CFD3D6`（panel-left）。
- 标题行 y=11..39（高 28）：
  - 标题按钮有 4×8 padding；文字起点 x≈56，`14px/20px 500 #F9FAFB`，最大宽 220，单行省略。
  - 右侧 3 个 28×28 图标按钮 @x=278/314/350（gap 8）：会话面板（flat-list，可切换 agents/terminal/cursor）、更多操作（ellipsis）、右侧栏（panel-left 水平镜像）。
  - 图标颜色 `#CFD3D6`，圆角 8。
- 标签行：wrapper x=20 y=50，宽 342 高 25；tab 命中盒 46×35（y=40..75，负 margin），文字 `13px/16px 500`：
  - 激活“对话” `#7AAAFF`，下划线 2px 高、左右各缩 10（宽 26）、bottom -1、圆角 2；
  - 未激活“轨迹” `#ADB2B8`；两个 tab 间距 12（视觉），文本 gap 32+负 margin；
  - 末尾 more 按钮 22×22 @ (124,47)，ellipsis。
- 标签行 z-index 1，压住 header 底边。

## 时间线（内容列 319）

- 用户气泡：`.bubble` `max-width:82%`（=261.58），背景 `#2C2C2E`，圆角 20，padding `10px 16px`，文字 `14px/22px #F9FAFB`，`white-space: pre-wrap`，右对齐。
  - 右缘 351；截图里长回答气泡 x=89.42..351，y=193..521.7（宽 261.58、高 328.7）。
  - 样例里为了复现 Chrome（Windows 字体）下的折行，文本中固定了换行位；真实数据时需按 Android 字体重新测量。
- 时间/操作行：右对齐，时间 `13px/24px #ADB2B8`，其后 8px 接 28×28 copy 图标按钮；整行高 28。
- 已停止过程行：高 33（24 文字 + 8 bottom padding + 0.5 底边）；文字 `14px/24px #ADB2B8`；底边 `border-l2`。
- 过程摘要行（“执行了命令，已写入文件…”）：高 24；16px `api-outline` 图标 + 6 gap + 文本 `14px/24px #ADB2B8`，单行省略；实测按钮宽 = 16+6+252=274（标题无可见 chevron）。
- 错误块：grid `10px minmax(0,1fr) auto`，gap 8，纵向 padding 2；10px 列内 6px 红点（top 5）；标题 13/20 600 `#F25A5A`（“任务已停止”），正文 13/20 `#CFD3D6`；标题与正文同一行内流式接排。
- 目标条（GoalBar）：319×36，圆角 12，padding `4px 5px 4px 12px`，gap 10；
  - 背景 `--dsw-specific-menu = rgba(48,49,54,.64)` 且线上有 backdrop-filter；描边 0.5px 白 6% + 3 段软阴影；圆角 12。
  - 16px goal 图标 `#ADB2B8` → 8 gap → “待继续的目标” 13/24 500 #F9FAFB → 10 gap → objective 13/20 `#EBEEF2` 单行省略 → 右侧 3 个 28×28 图标按钮（编辑/清除/恢复）gap 8。
  - 实测位置：y=672..708；图标按钮 x=246/282/318（右缘 346）。
- 布局节奏（实测同屏）：已停止 108..141 → 过程摘要 157..181 → 气泡 193..521 → 21:06 约 530..554 → 过程摘要 560..584 → 错误块 584..~660 → 目标条 672..708 → 输入区。

## Composer（底部 overlay，总高 172）

- `composerStack` = GoalBar 36 + gap 6 + InputBar root 130；y=672..844，x=0..383，z-index 9。
- InputBar root：383 宽，`padding:0 16px 4px`，纵向 flex。
- 输入卡片：x=16..367（351 宽），y=714..814（100 高），圆角 28，背景 `#2C2C2E`，描边 `0.5px` 白 12%，阴影很轻（0 4 16 rgba(0,0,0,.03)、0 0 24 rgba(0,0,0,.03)）；padding-top 8，卡片内 gap 12。
- 输入文字区：347×36（x16..363），padding `4px 8px 0 14px`；`16px/24px`；占位色 `#81858C`；min-height 36，max-height 336。
  - 占位原文：`发消息或创建任务, / 调用指令, @ 文件或对话`（换行在 390 宽下为一行）。
- 控制行：351×44，padding `4px 8px 8px`；行内 y 774..806（32 高）：
  - + 按钮 32×32 圆形 `#353638`，图标 plus-medium 16 白色，@ x24；
  - 权限触发 50×28 @ x64：16px workspace-write medium 图标 + 14px chevron；aria “访问模式，当前：工作区内修改”；
  - 弹性空隙 → 模型触发 95×28 @ 216..311：padding 0 4 0 8，文字“请选择模型” 13/20 #CFD3D6，gap 4 + 14 chevron；
  - 16 gap → 发送按钮 32×32 圆形 `#7AAAFF` @327..359，白色向上箭头 16。
- 统计 dock：351×26，padding-top 4，内容高 22，居中 gap 12；三个 pill：
  - `pill` 高 22，padding `1px 8px`，圆角 8，字号 12/20，色 `#ADB2B8`，gap 6，图标 14；数字用 tabular-nums。
  - 实测宽：126.72 / 141.5 / 58.8（合计 327 + gap 24 = 351）。
  - **只有前两个统计 pill 参与 flex-shrink 并省略文字**（Chrome：`2 轮 64 步 · 28…`、`7.6M tok · 缓存…`）；末尾 `17%` 的 ContextMeter 是 flex:none，完整显示。实现用 `ShrinkRow`（intrinsic 宽度 + 末尾固定子项）复现。
  - 分隔点视觉上有左右 6px margin（`.sep { margin:0 6px }`），文本中按 ` · ` 书写。
- debug 构建隐藏系统栏（状态栏/导航栏），以与无系统栏的 web 视口逐像素对照；release 不隐藏。

## 颜色 token（暗色，来自 design-platform.css）

| alias | 值 |
| --- | --- |
| bg-base | `#151517` (21,21,23) |
| specific-bubble / specific-input-major | `#2C2C2E` (44,44,46) |
| bg-layer-3 | `#353638` (53,54,56) |
| label-primary | `#F9FAFB` (249,250,251) |
| label-secondary | `#CFD3D6` (207,211,214) |
| label-tertiary | `#ADB2B8` (173,178,184) |
| label-caption | `#81858C` (129,133,140) |
| label-primary-dimmed | `#EBEEF2` (235,238,242) |
| deepseek-400 / 激活 tab | `#7AAAFF` (122,170,255) |
| state-error-primary | `#F25A5A` (242,90,90) |
| border-l1 / l2 / l3 | 白 6% / 12% / 16% |
| interactive hover / active | 白 8% / 14% |
| specific-menu | rgba(48,49,54,.64) |
| radius | xs 4 / sm 8 / md 12 / lg 16 / xl 20 / panel 28 |

字体栈（web）：`-apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Helvetica, Arial, sans-serif`。我们的 Chrome 基准跑在 Windows 上会用 Microsoft YaHei；Android Compose 用系统 Noto Sans CJK，所以字宽/墨迹高度略有差异（见下）。

## 图标

- 从线上页面 `<symbol>` sprite 抓了该屏出现的 44 个图标（`docs/reference/measurements/icons-used.json`），用 `gen-icons.mjs` 生成 `ui/icons/DshIcons.kt`（16×16 viewBox，stroke 或 fill，`currentColor` → Compose tint）。
- 权限图标不在 sprite 里：`PermissionIcon.tsx` 的 workspace-write medium（stroke 1.3），在 `DshPermissionIcons.kt` 手写。
- 发送箭头为自绘等价 stroke 箭头（线上是内联 svg path，后续可精确复制）。

## 当前对照结果（v1）

- 输入：`07-chat-dark.png` ↔ `docs/reference/android-screens/chat-v1.png`；并排图 `docs/reference/compare/chat-v1-side.png`，热力图 `chat-v1-diff.png`。
- 平均绝对差 12.47（0..255）；9.6% 像素差 >24（多来自文字抗锯齿与行高 1–4px 的纵向偏移）。
- 对齐：页头/标签/时间线左右边/气泡宽度（x 268..1052 vs 267..1052）、Composer 卡片位置、三枚统计 pill 与省略号行为、目标条位置。
- 仍存差异：
  - 字体度量（Noto vs Windows Chrome 的 YaHei）导致标题/正文略宽；样例里通过手写换行位把长回答气泡折行对齐。
  - 气泡顶部 y=573 vs 579（约 2 CSS px 偏高）；上方“已停止/过程摘要”也约 1 CSS px 偏高；部分文字行间隔有 ±1–4px 偏差。
  - 目标条菜单表面没有实现 backdrop-filter 模糊（纯色近似已够暗色近似）。
  - v1 时所有点击/滚动/流式/动效尚未实现；v2 已补输入/菜单/复制（见下一节），其余仍未实现。
  - 无真实数据（v1 样例文本写死在 ChatScreen；v2 移入 SampleChat/ChatUiState）；无 Markdown、工具卡、思考块等完整消息类型。
  - 未做亮色主题、平板宽度、字号缩放。

## v2 交互与菜单实测

来源：`explore-interactions.mjs`、`probe-menus.mjs`，截图在 `docs/reference/screens/08..11-*.png`，数据 `permission-menu.json` / `model-menu.json`。

### 输入框

- 点击可编辑区后获得焦点，输入文字替换 placeholder（`16px/24px`、主色 #F9FAFB）。CDP 输入 “你好，测试输入” 后，按钮 `aria-label=发送消息` 的 `disabled` 变为 false；背景仍是 `#7AAAFF`。
- 输入区没有常驻边框；placeholder 原样显示。

### 模型菜单

- 点「请选择模型」→ 固定定位浮层 `[71,726,240,42]`，圆角 16，padding 4（内部一行 232×34），白 16% 描边 + 3 段阴影。
- 无可用模型时只显示一行文字 `暂无可用模型`（13px，tertiary）。
- 菜单打开时触发按钮带 **2px 蓝色（#7AAAFF）圆角 8 描边**，chevron 旋转 180°；按 Esc/点外部关闭。

### 权限菜单

- 点访问模式触发按钮（50×28 @x64,y776）→ 浮层 `[64,662,144,110]`（向上展开），圆角 16、padding 4、白 16% 描边 + 阴影。
- 3 行：`仅可查看` / `工作区内修改` / `完全权限`；每行 136×34、圆角 12、padding 6 8、gap 6、13/20；左侧 16px 权限图标（icon 形状分别对应 readOnly / workspaceWrite / fullAccess 的 medium 变体），当前项右侧显示对勾。
- 菜单打开时权限 chevron 向上翻；点选后状态更新、菜单关闭；点外部或 Esc 关闭。
- 参考隔离 home 重启后默认变成了「完全权限」（v1 截图当时是「工作区内修改」），所以 `08-interaction-permission-menu-dark.png` 的对勾在「完全权限」上；菜单几何一致。我们的初始 state 按 v1 截图设为 WorkspaceWrite。

### 轨迹标签

- 点「轨迹」后页面切到轨迹视图：顶部筛选条（时长 / 轮次 / 调用 / 子调用 / 输入 / 模型 / 工具 / …）、`加载更早的历史`，以及工具调用行（edit 等大量文本）。截图 `11-interaction-trajectory-dark.png`。
- 轨迹视图内容复杂，v2 暂未实现；标签点击也暂未接。需要后续单独做（表格、筛选、行详情）。

### v2 实现（Compose）

- `ChatUiState.kt`：`ChatUiState` + `ChatTimelineItem`（ProcessDone / Assistant / User / Stopped / ProcessSummary / Error，带 gapBefore）+ `SampleChat` 样例 + 纯函数事件：withDraft / togglePermissionMenu / selectPermission / toggleModelMenu / selectModel / dismissMenus / submit。
- `ChatScreen(initialState)` 用 `remember { mutableStateOf(...) }` 持有 state。输入框换成 `BasicTextField`（singleLine，ImeAction.Send，光标 accent，placeholder 与原样式一致），发送按钮 `enabled = draft.isNotBlank()`，Enter 也触发 submit。
- `submit()`：空草稿无动作；未选模型时打开模型菜单并保留草稿；有 selectedModel 时向 timeline 追加 User 消息（时间 HH:mm）并清空草稿。
- 权限 / 模型菜单用 root Box 内 overlay 实现：全屏透明 scrim（无 ripple，点击 dismiss）→ 菜单本体；绝对贴底定位（权限 bottom=72dp/start=64dp；模型 bottom=76dp/start=71dp），按实测尺寸。
- 权限图标三种 medium 变体全部移植（`DshPermissionIcons.kt`）；菜单对勾 `CheckMark` 自绘。
- 复制按钮：`LocalClipboardManager.setText(AnnotatedString(item.text))`。
- 单元测试 `app/src/test/.../ChatUiStateTest.kt`（6 条：输入、空白禁发、无模型→模型菜单、权限选择、菜单互斥/dismiss、选模型后 submit 追加消息）。`testDebugUnitTest` 通过。
- 基线无回归：无交互初始态截图 `chat-v2.png` 与 `chat-v1.png` / 参考的差异仍是 12.47 / 9.6%。
- 交互截图：`chat-v2-permission-menu.png`、`chat-v2-model-menu.png`、`chat-v2-draft.png`（“hello”，键盘收起态）、`chat-v2-permission-selected.png`。实机用 adb input tap/input text 走通：打开权限菜单→选择完全权限→打开模型菜单→点外部关闭→聚焦输入→输入 hello→收起键盘→发送→打开模型菜单。
- 未做：标签切换/轨迹页、菜单开合动画、复制反馈提示、长按/多行输入、键盘与候选词细节、目标条操作菜单、所有其它页面。

## 下一步（按优先级）

1. 标签切换 + 轨迹页（表格/筛选/行详情）——需单独拆。
2. 补 Markdown 渲染、工具调用卡、思考/过程折叠、加载更早、流式消息与动画。
3. 继续拿其他页面（首页、侧边栏、设置）逐屏推；接入真实 DSH 数据。
