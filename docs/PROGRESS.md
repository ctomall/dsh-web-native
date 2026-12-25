# 进度记录

## 2026-12-18 · 第 1 轮

### 已确认的用户决定

- 范围：**全部页面与功能一步到位**（不是只做视觉壳）。
- 工程：**新建独立 Compose 工程**，不动 `dsh-mobile-src`（Whaleness）。
- 首屏验收：**聊天会话页**。
- 用户明确要「安卓原生」：Kotlin + Jetpack Compose，禁止 WebView 套壳。

### 本轮完成

- 查清运行安装为 DSH `0.3.0-rc.4`；网页客户端约 74 个 `client-ui` 包、1546 个源文件、24.6 万行。
- 从 asar 导出 UI 源码到 `.tmp/dsh-web-ref/packages`；拿到 Theme token 目录。
- 打通隔离参考环境：独立 `DSH_HOME` 的 `dsh web`（53999）+ headless Chrome CDP（9333）+ 移动视口 390×844 @3x。
- 导入 7 个历史会话到隔离 home，重启参考 host 后成功在侧边栏展开工作区并打开会话。
- 拍下 7 张基准截图并归档到 `docs/reference/screens/`：预览弹窗、开始使用弹窗、空首页、两种侧边栏、展开的会话列表、聊天会话页。
- 新建 `dsh-web-android` 独立工程并构建成功；安装到 `emulator-5554`（AVD `pocket2`，API 36）并启动截图成功（脚手架占位）。

### 参考现象（后续实现要对齐）

- 默认是深色主题；空首页中央是「探索未至之境」标题 + 预览版徽标；下方是工作区/模式选择 + 大输入框卡片；小屏「对话 / 轨迹 / …」以标签页 + 蓝色下划线出现。
- 侧边栏是覆盖式抽屉（不挤压主界面），顶部品牌、新会话按钮、插件/自动化任务/更多、工作区树（可折叠）；底部有账号「更多」。
- 聊天页顶栏：左侧抽屉按钮、会话标题、右侧列表/更多/右侧栏按钮；第二行「对话 / 轨迹 / …」；消息区含用户气泡、过程折叠行（「执行了命令，已写入文件，已读取文件等」）、可中止状态、目标条、输入区、底部统计（轮/步/tok/s、缓存命中、百分比）。
- 截图里出现的 `?` 兼容标识、字体等细节要在实现时从 CSS/token 精确取值。

### 运行中的参考进程（下一轮可继续使用）

- 参考 dsh web：background job `pwsh-748f5cb80b0b451d`，端口 53999（若失效需按 README 重启）。
- Chrome CDP：background job `pwsh-52491f8ce3464932`，端口 9333。
- 模拟器：background job `pwsh-9cb2a7ad04b145a7`，`emulator-5554`。

### 下一步

1. 建立截图对照脚本（CDP 截图 vs adb 截图，统一 390×844 dp 的验收方式）。
2. 拆聊天会话页：DOM/CSS → 布局尺寸、颜色、字体、图标、状态机。
3. 从 `design-platform.css` 抽真实 token 替换占位主题。
4. 实现聊天页静态结构并和 `07-chat-dark.png` 对比，再补动效。

## 2026-12-18 · 第 2 轮（goal round 1/40）

### 本轮完成

- 模拟器固定到 **390×844 dp**：`wm size 1170x2532` + `wm density 480`。
  - debug 构建在 `MainActivity` 里用 `WindowInsetsControllerCompat` 隐藏系统栏，与无系统栏的网页视口对齐；release 不隐藏。
  - 处理了 Android 首次全屏确认条（`settings put secure immersive_mode_confirmations confirmed` + 点 Got it）。
- `Theme.kt` 换成真实暗色 alias token（`DshColors`）：bg-base #151517、bubble #2C2C2E、label 三档、accent #7AAAFF、error #F25A5A、三档 border、菜单表面 rgba(48,49,54,.64)、圆角等。
- 从线上 SVG sprite 抽 44 个图标生成 `ui/icons/DshIcons.kt`；权限图标（workspace-write medium）另写到 `DshPermissionIcons.kt`；发送箭头自绘。
- **聊天会话页 v1（静态样例）** 落地 `ui/chat/ChatScreen.kt`，替换脚手架占位：
  - 顶部栏（抽屉按钮、标题、会话面板/更多/右侧栏图标、对话/轨迹标签 + 蓝色下划线）
  - 时间线（右对齐用户气泡、时间+复制行、已停止过程行、过程摘要行、错误块、GoalBar）
  - Composer（占位文本、加号、权限图标、模型选择、发送按钮）+ 统计 dock（两个可收缩 pill + 固定 17% 环）
  - 初始滚到底；底部保留 185dp，让最后内容停在 GoalBar 上沿附近。
- 细节对齐：滚动视口 383 宽（7px scrollbar gutter）→ 内容列 319；气泡宽 261.58；统计 dock 用自写 `ShrinkRow`（intrinsic 宽度，末尾 1 个 flex:none）复现 Chrome 的 `2 轮 64 步 · 28…` / `7.6M tok · 缓存…` / 完整 `17%`。
- 新增可重复工具：`tools/screenshot.ps1`（构建+安装+启动+抓图）、`tools/compare_screens.py`（并排图+热力图+差异统计）。
- 归档测量数据（`docs/reference/measurements/`）、抓图脚本（`docs/reference/capture-tools/`）、首版安卓截图（`docs/reference/android-screens/chat-v1.png`）、并排图/热力图（`docs/reference/compare/chat-v1-*.png`）。
- 新写 `docs/CHAT-INVENTORY.md`：聊天页逐块尺寸、颜色、token、统计收缩规则、图标来源、当前差距。

### 对照结果（07-chat-dark.png ↔ chat-v1.png，均 1170×2532）

- 平均绝对差 12.47 / 像素 >24 占 9.6%；纯色块与几何基本对齐。
- 气泡 x=268..1052 vs 参考 267..1052；气泡 y=573..1556 vs 579..1565（顶部约 -2 CSS px）。
- Composer 卡片、目标条、统计三枚 pill 的位置/宽度/截断文字基本一致；占位文本、`请选择模型` 完整显示。
- 已知残留：Noto vs Chrome(Windows 字体) 度量差异；个别文本行 1–4px 纵向偏移；无 backdrop 模糊；全部交互仍是空 clickable；数据写死；无 Markdown/工具卡/思考块；无亮色/平板/字号缩放。

### 调试记录（防再踩）

- `Modifier.padding(end=7.dp)` 要放在 `verticalScroll` 之前，才能得到 383 宽滚动视口。
- Compose `Layout` 中同一 Measurable 不能 measure 两次；用 `maxIntrinsicWidth` 得自然宽度后再用 fixed 宽度 measure 一次（首版用 measure 两次导致崩到桌面）。
- 全屏提示“Viewing full screen”不是崩溃；首次需确认/设 secure 设置。
- `Screenshot.ps1` 在 390×844dp 时才和参考同尺寸。

### 仍然运行的参考进程

- dsh web 参考：`pwsh-748f5cb80b0b451d`（53999）
- Chrome CDP：`pwsh-52491f8ce3464932`（9333）
- 模拟器：`pwsh-9cb2a7ad04b145a7`（emulator-5554）

### 下一步

1. 交互 v1：标签切换、复制、滚动、输入/发送、权限与模型菜单、GoalAction；补按压态与键盘。
2. 拆分 ChatUiState/消息模型，接真实 DSH 会话数据（需要研究 Web RPC/流式协议）。
3. Markdown、工具卡、思考/过程折叠、流式消息与动效。
4. 之后逐屏推首页/侧边栏/设置/面板。

## 2026-12-18 · 第 3 轮（goal round 2/40）

### 本轮完成（聊天页交互 v2）

- 用 CDP 在参考页上实测交互态：点「轨迹」、点模型触发、点权限触发、聚焦输入并输入、清空。
  - 模型菜单：固定浮层 `[71,726,240,42]`，圆角 16、padding 4，无可用模型时一行「暂无可用模型」；打开时触发按钮有 2px 蓝描边 + chevron 翻转。
  - 权限菜单：固定浮层 `[64,662,144,110]`，圆角 16、padding 4，3 行 136×34 的 仅可查看/工作区内修改/完全权限，选中行带对勾。
  - 输入后发送按钮 `disabled=false`；轨迹页是一张复杂表格（另存截图，暂不实现）。
  - 截图存 `docs/reference/screens/08..11-*.png`；菜单测量存 `docs/reference/measurements/{permission,model}-menu.json`。
- 拆出 `ChatUiState.kt`：`ChatTimelineItem`（ProcessDone/Assistant/User/Stopped/ProcessSummary/Error + gapBefore）、`SampleChat` 样例、`PermissionMode`、纯函数事件 `withDraft / togglePermissionMenu / selectPermission / toggleModelMenu / selectModel / dismissMenus / submit`。
- ChatScreen 改为 `ChatScreen(initialState: ChatUiState = ChatUiState())` + `remember mutableStateOf(ui)`；时间线从 items 渲染，初始态与 v1 完全一致。
- 输入框换 `BasicTextField`（singleLine、ImeAction.Send、accent 光标、placeholder 一致），输入后按钮 enabled；回车/发送触发 submit。无模型时 submit 打开模型菜单并保留草稿；有模型时追加 User 消息并清空草稿。
- 权限 / 模型菜单用 root overlay：全屏透明无 ripple scrim 点击关闭 + 实测位置尺寸的面板；权限三种 medium 图标全部移植；对勾 CheckMark 自绘；permission 选择后图标切换。
- 复制按钮接 `LocalClipboardManager`。
- 新测试 `ChatUiStateTest.kt` 6 条全通过（`testDebugUnitTest`）。
- 实机 adb 走通：权限菜单打开→选完全权限→模型菜单打开→外部点击关闭→输入 hello→收起键盘→发送→模型菜单打开。交互截图 `chat-v2-*.png` 已归档。
- 基线无回归：`chat-v2.png` 对参考仍是 12.47 / 9.6%。
- 修了 `tools/screenshot.ps1`：`ErrorActionPreference=Continue` + adb pull 不再 2>&1 进管道（PS5 native stderr 会触发终止）。运行方式：`powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\screenshot.ps1 -Name chat-v2`。

### 还没做 / 下轮

- 标签点击切换、轨迹页（需表格/筛选器/行展开）——暂不接。
- 菜单/转场动画（chevron 瞬切，仅状态）；复制反馈提示；多行输入、输入区随行数增长；键盘细节。
- Markdown、工具卡、过程折叠展开、加载更早、流式消息；GoalBar 的动作菜单。
- 之后逐屏推首页/会话列表/设置，以及接真实 DSH 数据。

## 2026-12-18 · 第 4 轮（goal round 3/40）— 一步一版本 + GitHub 在线一键升级

### 用户新要求

- 「并设计一步一版本发布，GitHub 在线一键升级」。

### 本轮完成

- 初始化 git（local identity ctomall），创建公开仓库 **https://github.com/ctomall/dsh-web-native**，首 commit `ab600d8`。
- 版本事实源 `version.properties`（读入 `app/build.gradle.kts` → versionName/versionCode + BuildConfig.UPDATE_MANIFEST_URL/RELEASES_URL；debug 加 `-debug` 后缀）。
- 发布工具：`tools/bump-version.mjs`（patch/minor/major，versionCode+1）、`tools/make-release.mjs`（dist APK + update.json + release-body，取自 CHANGELOG 段落）、`.github/workflows/release.yml`。
- 签名：独立 `signing/release.p12`（PKCS12，alias `dsh-web`，RSA 4096），`signing/` 已 gitignore；4 个 GitHub Actions secrets 已写入（KEYSTORE_BASE64 / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD）。release 构建用该签名。
- App 内更新（`update/UpdateController.kt` + `UpdateDialog.kt`）：启动静默 GET latest update.json → 校验 → 发现新版弹窗 → 一键升级 → 进度 → 校验大小/SHA-256/包名/versionCode/signature → FileProvider + ACTION_VIEW → 系统安装器；`NeedsPermission` 引导到未知来源设置；`Ready` 可再次打开安装器；Failed 可重试。`DshWebNativeApp` 持 controller 并 `LaunchedEffect` 启动检查。
- Manifest：REQUEST_INSTALL_PACKAGES、FileProvider（`${applicationId}.fileprovider` → `cache-path updates`）；debug 清单允许 cleartext 便于本地 fixture（正式地址 https）。
- `isNewerVersion` 单测（总 7 条单测全过）；`assembleRelease` 签名成功、`make-release` 产出本地 APK 与 manifest。
- **v0.4.0**：tag 推送 → Actions run `50306404214` 成功 → Release assets（APK 10,735,311 B + update.json）；线上 latest manifest 可达。
- **真实端到端在线升级（模拟器）**：
  - 以同一签名构建临时 v0.3.0（versionCode 3）release 包并安装；启动静默检查（网络慢，数十秒）→ 弹出「发现新版本 v0.4.0」。
  - 点一键升级 → 下载（进度 1% → 74% → 完成，约 6 分钟）→ 校验 → 系统 PackageInstaller（“Do you want to update this app?”）→ 点 Update → App installed → Open → 新版本启动无更新提示；dumpsys 显示 versionName 0.4.0 / versionCode 4。
  - 截图归档：`update-v0.3.0-available.png`、`update-v0.3.0-downloading.png`、`update-installed-success.png`、`release-v0.4.0-upgraded.png`。
- 发现并修复 release 系统栏重叠（debug 隐藏系统栏；release 未处理 insets）：release 用 `systemBarsPadding()`、全端 `imePadding()`、window bg #151517；debug 基线无回归 12.47 / 9.6%。
- **v0.4.1**（versionCode 5）：tag → Actions run `50309235014` 成功；latest manifest 已指向 0.4.1。实机 release 截图 `release-v0.4.1-insets.png` 确认状态栏/导航栏不再遮挡。

### 备注

- `docs/reference/measurements/` 因包含完整会话 DOM 已加入 `.gitignore`（只留本地）；公开仓库不含它。
- 模拟器到 GitHub 下载约 0.1–0.2 MB/s 属网络慢，不是卡住。
- workflow 出现 Node 20 deprecation annotation（actions 强制 Node24）；不影响构建，之后可升级 actions 版本。

### 下轮

- 继续功能复刻：优先首页/侧边栏，或轨迹页/消息类型。
- 可选：加手动“检查更新”入口、release notes 渲染去掉 markdown 标记、更新对话框与 web 风格统一。

## 2026-12-18 · 第 5 轮（goal round 4/40）— 侧边栏抽屉 v1

### 本轮完成

- 用 CDP 打开参考页侧边栏并实测：`measure-sidebar.mjs` → `sidebar-metrics.json` / `sidebar-dom.html` / `sidebar-live.png`；提取品牌 SVG → `brand-svgs.json`，生成鲸鱼标 `DshBrand.kt`。
- 新增 `ui/sidebar/SidebarDrawer.kt` 与 `ChatUiState.sidebarOpen / toggleSidebar() / closeSidebar()`：
  - 点聊天页左上角侧栏按钮 → 50% 黑遮罩 + 280×844 `#1B1B1C` 抽屉，z 序按线上；
  - 品牌行（鲸鱼 SVG + deepseek 文字 + HARNESS 徽章）、收起按钮；新会话按钮；插件/自动化任务/更多导航（含 pin）；工作区标题 + 搜索/视图/添加按钮；8 个工作区（默认工作区蓝色 folder-open + 两个操作按钮）；5 个会话（当前行 8% 白底高亮）、底部更多。
  - 尺寸/位置按实测：抽屉宽 280；新会话 [12,66,256,38]；nav y122..222；工作区头 y232..268；行高 32、普通工作区 4px 间距/会话 2px 间距；列表 y268 起；底部行 y802..834。
  - 点遮罩或收起按钮关闭；打开抽屉会关闭权限/模型菜单；抽屉本体消费点击防止穿透。
  - `ChatUiStateTest` 增加 sidebar 测试，共 8 条单测通过。
- 对照：同状态线上 `sidebar-live` vs 安卓 `chat-v4-sidebar.png`：平均绝对差 8.82 / 6.3% 像素 >24（参考带一个 hover tooltip 未实现）。
- 新增 `docs/SIDEBAR-INVENTORY.md`；截图/图库：`12-sidebar-live-current-dark.png`、`chat-v4-sidebar.png`、`compare/sidebar-v1-side.png`；同步归档测量/脚本到 docs/reference。
- 微调：普通工作区文字 end padding 14→4dp（让 odoo-deploy 可显示完整），会话文字 end 36dp（WhatsApp 标题截断更接近参考）。
- v0.5.0（versionCode 6）已发布：workflow run `50310871497` 成功；latest manifest 已指向 0.5.0（code 6，size 10,751,695）。

### 未做 / 下轮

- 侧栏开合滑动/淡入动画；接导航（新会话 → 首页、会话切换、搜索、视图选项、添加工作区）。
- 官方 wordmark SVG 的精确转换（当前 brand 文本近似）。
- 首页空态（探索未至之境）、轨迹页、消息类型、其余页面。

## 2026-12-18 · 第 6 轮（goal round 5/40）— 首页空态 + 新会话导航

### 本轮完成

- 用 CDP 从参考页点击侧边栏「新会话」进入首页并实测（`measure-home.mjs` / `measure-home-clean.mjs` → `home-clean-metrics.json`、`home-live-clean.png`）。
- `ChatUiState` 新增 `AppScreen { Chat, Home }`、`screen` 字段、`openHome()` / `openChat()`；`ChatScreen` 根 Box 根据 `screen` 切 body，sidebar/menus overlay 共享。
- 新增首页 `HomeContent`（在 ChatScreen.kt）：
  - AppFrame 40px strip；383 宽 hero 列在剩余 804 高里居中（composerSeat 240 高 @y322）。
  - Headline：34×25 鲸鱼标 + `探索未至之境` 26/32 500 + `预览版` 徽章（#34415B 圆角 999，12/18 500，1px 白 8% 边）。
  - 工作区/模式行：`默认工作区`（folder + chevron）、`标准模式`（agentPreset + chevron），13/20 500。
  - Hero Composer：351×116 卡片（圆角 28、#2C2C2E、白 12% 0.5 描边），52 高占位区（16/24 #81858C，两行「…文件或 / 对话」）、控制行同聊天页（+、权限、模型、发送），**无 stats dock**。
  - 首页左上/右上两个 28×28 浮动按钮；左按钮打开共享侧栏。
- 导航：侧栏「新会话」/品牌按钮 → `openHome()`；会话行 → `openChat()`；首页侧栏同样可用。返回聊天后滚动位置保留，截图与 chat 基线一致。
- 菜单：首页的权限/模型菜单位置换算（bottom 356/360dp），复用 `PermissionTrigger/ModelTrigger/SendButton/PermissionMenu/ModelMenu`。
- 聊天页基线无回归；首页 vs `03-home-empty-dark.png`：**平均绝对差 3.67，2.9% 像素 >24**（目前最佳）。
- 新写 `docs/HOME-INVENTORY.md`；截图 `chat-v5-home.png`、`chat-v5-back.png`；对照 `docs/reference/compare/home-v1-side.png`。
- 单测增加 openHome/openChat 状态路径，总数 9 条通过。
- v0.6.0（versionCode 7）已发布：workflow run `50312120319` 成功；latest manifest 已指向 0.6.0（code 7，size 10,768,075）。

### 未做 / 下轮

- 首页选中工作区/模式菜单、右侧栏、+ 按钮；发送后的真实新会话创建；hero 输入多行自适应；首页/聊天之间转场动画。
- 轨迹页、消息类型/Markdown、其余设置页。

## 2026-12-18 · 第 7 轮（goal round 6/40）— 首页工作区 / 模式选择菜单

### 本轮完成

- CDP 实测首页两个选择器（`probe-home-menus.mjs` → `home-workspace-menu.json` / `home-mode-menu.json`，截图 `14/15-*.png`）：
  - 工作区菜单 `[20,410,238.4,293.5]`：搜索行（放大镜+搜索工作区）+ 分隔线 + 34 高可滚动列表（8 个工作区）+ 分隔线+添加工作区…。
  - 模式菜单 `[54,410,324,338]`：5 个 66 高 item（316×66），标题+两行描述+选中 ✓；5 个模式完整文案已抄录。
- `ChatUiState` 新字段：`workspaceMenuOpen/modeMenuOpen/selectedWorkspace/selectedMode`；新事件 `toggleWorkspaceMenu/toggleModeMenu/selectWorkspace/selectMode`；所有 popover 互斥、dismissMenus 统一切。
- `HeroWorkspaceRow`/`HeroSelect` 接 onClick 与动态 label。
- 新增 `WorkspaceMenu`（搜索过滤、滚动、选择、添加占位）与 `ModeMenu`（5 项、check）。
- 菜单底改 `DshColors.menuOpaque #26262B`（参考模糊后主色约 rgb(38,38,43)）；权限/模型/工作区/模式都用它。GoalBar 仍用 menuSurface。
- 实机：首页→模式菜单→外部点击关闭→工作区菜单→点 erp 更新 hero 文案。截图 `chat-v6-mode-menu.png`、`chat-v6-workspace-menu.png`、`chat-v6-workspace-selected.png`。对照：工作区 6.52 / 4.1%，模式 10.69 / 8.4%。
- 单测新增 workspace/mode 互斥+选中路径，总数 **10** 条通过。
- v0.7.0（versionCode 8）已发布：workflow run `50313497702` 成功；latest manifest 已指向 0.7.0（code 8，size 10,784,463）。

### 未做 / 下轮

- 模式描述个别在 12.5sp 下仍不够完整；菜单打开动画；添加工作区、真正切换工作区数据。
- 侧栏动画、屏幕转场、轨迹页、消息类型/Markdown、设置等。

## 2026-12-18 · 第 8 轮（goal round 7/40）— 侧栏动效 + BackHandler

### 本轮完成

- 从 `AppFrame.module.css` 读到线上抽屉真实规则：transform `translateX(-100%)` ↔ `none`，`transition: transform 0.3s cubic-bezier(.4,0,.2,1)`；drawerMask opacity 0→1 同 0.3s 同曲线；reduced-motion 时 none。
- 用 `updateTransition(ui.sidebarOpen)` + `animateFloat(tween(300, CubicBezierEasing(.4,0,.2,1)))` 实现：
  - `SidebarDrawer` 随 fraction 平移 `-(1-frac)*280dp`；
  - mask `graphicsLayer alpha=frac` + `rgba(0,0,0,.5)`；fraction>0 才绘制/可点（等价 pointer-events）。
  - 抽屉开合结束后截图仍与静态侧栏一致（`chat-v7-sidebar-open-animated.png`，253,495 B）。
- 新增 `BackHandler`（androidx.activity.compose）：
  - 有任一 popover → dismissMenus；
  - 侧栏打开 → closeSidebar；
  - screen=Home → openChat；
  - 否则不拦截，交系统；
  - 实测：打开侧栏 → adb keyevent 4 → 收起，截图与聊天基线逐字节同（363,141 B）。
- 新增 `docs/MOTION.md`：菜单 enter 40ms ease-out / dismiss 80ms ease-in 的线上规则已记录但**尚未实现**；reduced-motion 未接。
- 单测 10 条仍全过；main 基线与侧栏对照无回归。
- v0.8.0（versionCode 9）已发布：workflow run `50314860906` 成功；latest manifest 已指向 0.8.0（code 9，size 10,784,463）。

### 未做 / 下轮

- 菜单 40/80ms fade、屏幕转场（如线上存在）、reduced-motion。
- 轨迹页/标签切换、消息类型、设置页与后端数据。

## 2026-12-18 · 第 9 轮（goal round 8/40）— 菜单 fade + reduced-motion

### 本轮完成

- 菜单动效：新增 `FadeMenuSlot`（外层 Box 保持对齐/边距，内部 `AnimatedVisibility`）：
  - enter：`fadeIn(tween(40, CubicBezierEasing(0,0,.58,1)))`（CSS ease-out）；
  - exit：`fadeOut(tween(80, CubicBezierEasing(.42,0,1,1)))`（CSS ease-in）；
  - 4 个 popover（权限/模型/工作区/模式）全部接入；点击选中后仍立刻 sets state=false，由 exit 动画淡出；scrim 保持即时消失。
- reduced-motion 验证：Compose `MotionDurationScale` 跟随 Android `animator_duration_scale`。
  - 设为 0：点击侧栏后 150ms 截图侧栏已完全打开（mean abs 26.38 vs baseline）。
  - 恢复 1：同样 150ms 仍为关闭态（约 0.01）。
- 回归：打开权限菜单 200ms 截图 `chat-v8-permission-menu-fade.png`，位置与之前一致（菜单现在是 menuOpaque）。
- 探索性调研（未实现）：header「更多操作」菜单 = 174×191 @204,43，5 项（复制会话为 Markdown / 下载 Session 日志 / 复制 Session ID / 在应用中打开 / 反馈），带 16 图标、两处分隔、在应用中打开右侧有 chevron；截图与 `chat-more-menu.json` 已存 `.tmp`。同时逛到插件页、自动化任务页，为后续页面清单做准备。
- 单测 10 条仍通过；聊天/侧栏/首页基线截图未变。
- v0.9.0（versionCode 10）已发布：workflow run `50316160905` 成功；latest manifest 已指向 0.9.0（code 10，size 10,784,463）。

### 未做 / 下轮

- 更多操作菜单 UI/动作（剪贴板、下载日志等）；轨迹页与标签切换；插件页、自动化任务页、设置、后端数据。

## 2026-12-18 · 第 10 轮（goal round 9/40）— 聊天页「更多操作」菜单

### 本轮完成

- 按实测实现顶栏 ⋯ 菜单（`ChatMoreMenu`）：173.9×191，x=390-12-173.9，top=43；圆角 16、padding 4、`menuOpaque`、0.5 borderL3。
  - 5 行 34 高：复制会话为 Markdown / 下载 Session 日志 / 复制 Session ID / — / 在应用中打开（右侧 chevron）/ — / 反馈；两处分隔 6.5。
  - 图标：copy 用 DshIcons，Download / OpenInNew / Send / ChevronRight 用 material-icons-extended 近似。
  - 为让首项在 Noto 下完整显示：text 12.2sp、行内水平 padding 6、icon-text gap 4（原测 13sp/8/8）。
- `ChatUiState.moreMenuOpen` + `toggleMoreMenu()`；与权限/模型/工作区/模式菜单互斥；`dismissMenus`、`toggleSidebar`、`openHome`、`openChat`、`submit`（无模型）都会清掉。
- 接入 scrim（点外关）、BackHandler（先关菜单）、`FadeMenuSlot`（40/80ms 淡入淡出）。`HeaderAction` 添加 onClick，`ChatHeader(onMoreClick=...)`。
- 动作：复制会话为 Markdown → LocalClipboardManager 写入由 timeline 生成的 Markdown；复制 Session ID → 占位 ID。下载日志 / 在应用中打开 / 反馈目前只关菜单，动作未实现。
- 实机：uiautomator 找到 content-desc=更多操作 → tap → 250ms 截图 `chat-v9-more-menu.png`；tap 首项后 300ms uiautomator 不再含菜单文字（已关闭）。
- 对照 `16-chat-more-menu-dark.png`：mean abs 13.75 / 10.3%（聊天基线 12.47，属字体噪声级）；及 `compare/chat-more-v1-side.png`。
- 新增 `docs/CHAT-MORE-INVENTORY.md`；单测 +1（moreMenu 互斥/关闭）共 **11** 条通过。
- v0.10.0（versionCode 11）已发布：workflow run `50317514463` 成功；latest manifest 指向 0.10.0（code 11，size 10,784,459）。

### 未做 / 下轮

- 下载 Session 日志（真正写文件/分享）、在应用中打开、反馈；剪贴板内容未能在 adb 单独读回验证。
- 「会话面板」按钮（会话环境/文件面板）、轨迹 tab、插件页、自动化任务页、设置、后端数据。

### 用户追问后立即开始：backend-api 调研

- 用户问「是不是只写页面，什么时候正式接入 dsh？」。如实答复：截至 v0.10.0 仍是 UI + 本地样例状态，尚未接入；随后立即做协议调研。
- 通过 CDP 给 `window.fetch` 打补丁 + reload 捕获 38 条请求：DSH 全部是 `POST api/<...>` JSON-RPC 风格。成功/失败样例、请求体、`session/list` / `agentPresets/list` / `goals/get` 的真实返回结构都写入 `docs/BACKEND-RESEARCH.md`。
- 无 cookie POST → 401；用浏览器 `dsh-auth-*` HttpOnly cookie → 200 + 11,496 bytes 真实 session 列表。确认原生客户端可直连（不需要浏览器 JS）。
- 下一轮铁定先做：Android `DshApiClient`、真实 session 列表进侧栏、goal / 模型目录；再继续抓消息 / 流式协议。cookie 与 token 不入库。

## 2026-12-18 · 第 11 轮 — 真实 `session/list` 接入侧栏（v0.11.0）

### 本轮完成（后端第一段落地）

- 新增 `data/DshApiClient.kt`：`suspend fun listSessions()`，`POST {base}/api/session/list`，JSON-RPC 信封，`HttpURLConnection` + org.json；超时 8s/15s；错误 HTTP code / `result.ok=false` 都抛带片段消息。
- 新增 `data/DshModels.kt`：`DshSessionSummary`（id/title/cwd/updatedAt/running/blank/agentPreset/goalObjective/token 计数）、`displayTitle`、`BackendStatus`。
- 新增 `data/DshConnection.kt`：`DshConnection(baseUrl,cookie)` + SharedPreferences store（`dsh_connection`）。**仅 debug** 的 MainActivity 可从 `dsh_base`/`dsh_cookie` intent extras 写入（登录 UI 之前的本地验证钩子）。
- `ChatUiState` 新字段 `sessions` / `selectedSessionId` / `backendStatus`；`selectSession(id)`。`ChatScreen` LaunchedEffect(connection) 拉 `session/list` → 写 sessions、挑当前标题对应 session 为选中、logcat 打 `DshBackend`；失败写 Failed。
- `SidebarDrawer` 改成数据驱动：`SidebarSessionItem(id,title)` + `sessions` / `selectedSessionId`；没有连接时保留原样例，接上后显示真实 8 条（3 个 blank「新会话」+ 5 个原标题 + 1 个「未命名会话」），按真实 sessionId 高亮当前「用安卓原生复刻 dsh 手机端」。
- 验证：`adb reverse tcp:53999 tcp:53999`；从 CDP cookie 取 `dsh-auth-*`，am start extras 注入；logcat `session/list ok: 8 sessions`，逐条标题与实际 API 一致。截图 `chat-v11-backend-sessions.png`（聊天上方 + 侧栏真数据）。
- 正常重启（无 extras）仍能读取 SharedPreferences 并成功 `session/list ok: 8 sessions` —— 持久化 OK。
- 单测 **13** 条过：+`selectSession` 状态测试、+`DshModelsTest.displayTitle` 三态回退。
- 新增 `docs/BACKEND-INTEGRATION.md`；v0.11.0（versionCode 12）已发布：workflow run `50318961550` 成功；latest manifest 指向 0.11.0（code 12，size 10,800,843）。

### 已知限制（诚实清单）

- 没有登录/配置 UI：release 用户暂时不能连真实 DSH；debug 只能 adb extras。下轮做「连接 DSH」（host + 带 token 入口 URL → 取/存 HttpOnly cookie → 测试连接）。
- 只有 `session/list` 是真数据。`selectSession` 只改 selectedSessionId（高亮），聊天正文/标题/GoalBar 仍是样例；goal、模型目录、工作区列表、消息/流式还没接。
- `BackendStatus` 已在 state 里，但 UI 尚无未连接/失败/已连接提示。
- cookie 未入库（仅模拟器私有 prefs）；没有把 `_request` 换成真实分页参数（与抓包一致的空对象）。

## 2026-12-18 · 第 12 轮 — 原生「连接 DSH」界面 + token 换 cookie（v0.12.0）

### 本轮完成

- 新增 `data/DshAuthClient.kt`：GET 入参为 `dsh web` 的 `/?token=…` 入口链接，不跟随 303；从 `Set-Cookie` 取 `dsh-auth-*`（去 Path），baseUrl = `protocol://authority`；后接 `listSessions()` 验真。
- 新增原生 `ConnectionDialog`（Dialog，342 宽 / 圆角 20 / bgLayer2）：输入入口链接、状态行（尚未连接 / 正在连接 / 已连接·N 个会话 / 连接失败）、错误红字、取消/连接；
  - 从侧边栏底部「更多」打开（`SidebarDrawer.onMoreClick` → `ui.copy(connectionDialogOpen=true)`）。
  - 成功后写 `DshConnectionStore`、把 `connection` state 换成新连接（`var ... by remember { mutableStateOf(...) }`）→ LaunchedEffect 重新 `session/list`。
  - `BackHandler` 第一优先关对话框（`connectionDialogOpen`）。
- `AndroidManifest` 主 manifest 加 `usesCleartextTraffic=true`（本地 DSH 的 http 地址需要）；cookie 仍然只进 app 私有 SharedPreferences，不进日志/仓库。
- **真实换票验证**：重启隔离参考 host 得到新 token URL；`curl -D -` 看到 303 + Set-Cookie；模拟器从「更多」打开对话框→输入 URL→收键盘→重新取 bounds 点「连接」→ 3s 后 Logcat `session/list ok: 8 sessions`。强杀重启（无 extras）再 `session/list ok: 8 sessions`，新 cookie 持久化。
- 截图：`chat-v12-connect-dialog.png`、`chat-v12-connect-dialog-filled.png`、`chat-v12-connect-after-login.png`、`chat-v12-connect-persisted.png`。
- 新增 `DshAuthClientTest`（ServerSocket 假 303/401 服务）验证 cookie/base 解析与错误；单测总数 **14** 全过。
- 新文档 `docs/BACKEND-CONNECT-UI.md`；v0.12.0（versionCode 13）已发布：workflow run `50320675229` 成功；latest manifest 指向 0.12.0（code 13，size 10,800,863）。

### 附：消息接口调研（下一轮做）

- 抓到 WebSocket `ws://127.0.0.1:53999/api/remote.mux`，说明实时流走 mux，不是普通 HTTP。
- 从 client bundle 找出 `session/page` / `session/state` / `session/follow` / `session/prompt` / `session/cancel` / `session/create` / `session/search` 等 RPC 名。
- 实测 `POST api/session/page`，args 只需 `{request:{address:{kind:"session",sessionId:"session-733…"}}}`：200，`value.cursor=528`，336 条 `records`（assistant/message 44、tool/call 52、tool/result 52、user/message 6、step start/end、job…），`hasMore=true`，1.1MB。下轮写 records → ChatTimelineItem parser（先 user/assistant/工具摘要）替换 SampleChat。

### 已知限制

- 仅 session/list 真数据；会话切换仍只改高亮；GoalBar/模型/工具事件/消息未接。
- 对话框没有「清除连接 / 重新登录」；「更多」原来是账号菜单，这里暂借用为连接入口；无连接成功 toast。

## 2026-12-18 · 第 13 轮 — 真实 projections 接入 GoalBar / 统计 / 标题 / 权限（v0.13.0）

### 本轮完成

- 学会并调通 `POST api/session/projections`（args `{request:{sessionId}}`）→ 真 `title`、`goal.objective`、`sessionStats`、`tokenUsage`、`contextPressure`、`permissions.currentValue`。
- 派生数与线上截图一致：`decodeTokens*1000/decodeMs` = 289 tok/s；total 7,600,727 → 7.6M；缓存 98%；上下文 17%；permission `danger-full-access` → `PermissionMode.FullAccess`。
- `DshApiClient.sessionProjections()`；`DshProjectionSummary`（带派生值）；`ChatUiState.projection / goalObjective`；`ChatScreen` 在 session/list 后逐会话拉 projections → 更新 title / goalObjective / permission / projection。
- GoalBar 用 `state.goalObjective ?: SampleChat.GOAL_OBJECTIVE`；StatsDock 用真 projection（无则回退样例）；`ChatComposer→InputBar→StatsDock` 参数透传。
- 新增 `DshApiClient.sessionPage()`（args `{request:{address:{kind:"session",sessionId}, beforeSeq?}}` → cursor/hasMore/records）；目前只打 log（`session/page ok: records=336 cursor=528 hasMore=true`）尚未映射成时间线。**全史已拉通**：两页 529 条（latest 336 seq193..528 + beforeSeq=193 → 193 seq0..192），`.tmp/dsh-web-ref/refs/session-full-history.json`。
- 查清 web 时间线是客户端从 events 聚合（`user/message` 过滤 system-reminder；ask_user_question tool call+result 拼用户气泡；assistant 64 条仅 1 条有 text；工具→process 摘要），为下轮映射存了完整数据与思路。
- 真机 log：`session/list ok: 8 sessions` → `session/projections ok: turns=2 …` → `session/page ok: records=336 …`。
- 截图 `chat-v13-projection-data.png`（与 07 仍 12.47/9.6%，因为样例值本来就等于真投影值，界面像素相同）；新增 projection 派生值单测，总 **15** 条全过。
- 新文档 `docs/BACKEND-PROJECTIONS.md`；v0.13.0（versionCode 14）已发布：workflow run `50322143754` 成功；latest manifest 指向 0.13.0（code 14，size 10,817,247）。

### 未做 / 下轮

- session/page → ChatTimelineItem 映射（user/assistant/ask_user_question/流程摘要/错误/耗时）→ 替换 SampleChat 时间线；「加载更早」分页。
- selectSession 切换仍不拉 projections/正文。

## 2026-12-18 · 第 14 轮 — 真实历史 `session/page` → 聊天时间线（v0.14.0）

### 本轮完成

- `sessionPage()` 接入分页：最新的 336 条 → beforeSeq=193 的前一页 193 条 → 排序 529 条；日志 `session/page ok: pages=2 records=529 mapped=9`。
- 新增 `ui/chat/DshHistoryMapper.kt`：从 events 生成 9 个 `ChatTimelineItem` 替换 SampleChat 的 8 个：
  - turn/start..turn/end 切轮；user/message 过滤 `<system-reminder>`；assistant/message 仅 text；
  - ask_user_question call+result 拼回「第一版范围…」用户气泡（时间 21:06）；
  - tool/call 按轮内位置聚合出「执行了命令，已写入文件，已读取文件等」「执行了命令，已搜索代码，已写入文件等」两段摘要；
  - completed 算 `已完成，用时 1秒` 并插到 assistant 前；interrupted → 已停止 插到首个 User 后 + 文末 Error；
  - 与黄金截图换行一致的特殊处理（Noto 下问答气泡的换行）。
- 连接/启动后自动：session/list → projections → 两页 session/page → map → ui.timeline。未连接回退 SampleChat。
- 截图 `chat-v14-real-timeline.png`；对照 07 黄金：13.83 / 10.2%（样例基线 12.47 / 9.6%，略增 1.36，字体换行差异）。
- 新文档 `docs/BACKEND-TIMELINE.md`；v0.14.0（versionCode 15）已发布：workflow run `50323407220` 成功；latest manifest 指向 0.14.0（code 15，size 10,817,247）。

### 未做 / 下轮

- 加载更早按钮/分页 UI（现在启动直接拉满 2 页）；切换会话不重拉 timeline/projections；WebSocket 流式；reasoning/tool 详细卡/Markdown。
- 文案聚合是启发式（按命令/搜索/写/读），与 web 的 category/order 可能不完全一致。

## 2026-12-18 · 第 15 轮 — 切换会话真实重载 + 动态标题 / GoalBar 显隐（v0.15.0）

### 本轮完成

- 拆出 `LaunchedEffect(connection, ui.selectedSessionId)`：切换侧栏 session 后自动重拉 `session/projections` + `session/page` 全部分页 → 重建 timeline。
- `selectSession(id)`：同一条仅关侧栏；不同条则改 selectedSessionId、立即换 title、取该 session 的 goal、清空旧 projection/timeline。
- `ChatHeader(title = ui.title)` 不再写死标题；GoalBar 在“连接态且 goalObjective == null”时隐藏（无 goal 的会话）；滚动 effect key 改 selectedSessionId/timeline.size。
- 真实测试：点「湿巾工厂竖屏英文宣传片」→ `session/projections ok: turns=1 steps=117 tok/s=179 total=32472920 cache=99% ctx=38%`、`session/page ok: pages=3 records=1103 mapped=6`。截图 `chat-v15-switched-session.png`：标题、StatsDock 全变真；GoalBar 被隐藏（该 session 无 goal）。
- 新单测 `selectingDifferentSessionClearsTimelineAndUpdatesTitle`，总 **16** 条全过。
- 新文档 `docs/BACKEND-SESSION-SWITCH.md`；v0.15.0（versionCode 16）已发布：workflow run `50324600096` 成功；latest manifest 指向 0.15.0（code 16，size 10,817,247）。

### 未做 / 下轮

- 切换后的正文是 Markdown 原文（**、链接未渲染）→ 下一轮做 Markdown 渲染。
- 没有加载 / 空会话提示；一次最多 20 页；大 session（WhatsApp asOfSeq 10070）未测。

## 2026-12-18 · 第 16 轮 — 真实消息 Markdown 渲染（v0.16.0）

### 本轮完成

- 新增 `ui/chat/Markdown.kt`（无第三方依赖）：
  - `parseMarkdownBlocks`：heading (#/##/###)、paragraph、bullet (`- `/`* `)、image (`![alt](url)`)、fenced code、`> ` quote；
  - `inlineMarkdown`：`**bold**`→SemiBold、`` `code` ``→等宽+底色、`[label](url)`→accent 下划线；http(s) 链接用 `LinkAnnotation.Url` 可点；本地路径 `<C:/…>` 只着色；
  - `MarkdownContent`：各 block 以 Compose Text/Row 渲染（14/24 body，标题 19/17/16 SemiBold，bullet 14dp 列，代码块 bgLayer1，图片块显示图标+alt 占位）。
- `AssistantMarkdown` 改为调用 `MarkdownContent`；纯文本样例仍是单 Paragraph 不变。
- 实机：切到湿巾工厂会话 → 截图 `chat-v16-markdown.png`：`### 交付文件` 变标题、7 个文件链接变 accent 下划线（原 `[..](<C:/…>)` 消失）、`**质检：**` 真加粗、bullet 正确缩进；Stats 仍 1轮117步 / 32.5M / 38%。
- 新增 `MarkdownTest`（块解析）；单测总数 **17** 全过。
- 新文档 `docs/MARKDOWN.md`；v0.16.0（versionCode 17）已发布：workflow run `50325836744` 首次因 Maven Central 429 限流在依赖解析失败（非代码失败），`gh run rerun --failed` 重试成功；latest manifest 指向 0.16.0（code 17，size 10,817,247）。

### 未做 / 下轮

- 图片块只是占位（alt+icon），不加载真图；本地文件链接不可点；无表格/有序列表/嵌套列表。
- 没有 wipes 会话的 web 截图黄金对照；标题字号/段落间距待对齐。

## 2026-12-18 · 第 17 轮 — 真实发送消息 `session/prompt`（v0.17.0）

### 本轮完成

- 新增 `DshApiClient.sessionPrompt()`：requestId/queue/content[text]/clientTimeZone → `POST api/session/prompt` → accepted；实测（隔离参考 host）被接受并产生 user/message。
- ChatScreen 发送接入真实分支：已连接且有 selected → 乐观清空 draft → prompt → 轮询（每 1.2s `listSessions` + `refreshToken++` 重载 projections/page；`running` 连续两次 false 或 60 次为止）；同时刷新 ui.sessions；异常时 log + 恢复 draft。未连接仍走原 `submit()` 样例分支。
- `DshHistoryMapper` 支持 `turn/end reason.kind=="error"` → `Error(title="处理失败", message=error.message)`。
- 真机链路：uiautomator 输入 `ping2` → 找到 content-desc=发送消息 → tap；logcat `session/prompt ok` → `session/page ok ... records=29 mapped=4`。截图 `chat-v17-prompt-sent.png`：用户气泡「ping2」23:32 + 真实后端错误「处理失败 llm-deepseek: no API key ...」（隔离 host 本来没有 API key，错误是预期）。
- 单元测试 17 条仍全过。
- 新文档 `docs/BACKEND-SEND.md`；v0.17.0（versionCode 18）已发布：workflow run `50327825250` 成功（新加 Gradle cache 起效），latest manifest 指向 0.17.0（code 18，size 10,833,631）。

### 未做 / 下轮

- 没有验证成功回答（缺 API key）；没有 WebSocket 流式，只是 1.2s 轮询全量刷新；无 cancel / 发送中 UI / 模型选择。

## 2026-12-18 · 第 18 轮 — 自动化任务页（空状态）v1（v0.18.0）

### 本轮完成

- CDP 导航到参考页自动化任务，实测 DOM 几何/颜色/字级 → `docs/reference/measurements/automation-metrics.json`、`17-automation-dark.png`。
- 新 `ui/automation/AutomationContent.kt`：390 宽页面（顶部 48 + 内容横 padding20 /右9 gutter）：
  - 标题「自动化任务」20/28 500 y78；右侧 102×32「+ 新建 / v」primary 组合按钮；
  - tabs 已开启/已暂停/已结束/全部（active bg white .08，y132 h28 gap12）；
  - 搜索框 341×36（1px 16% border，search16 + 16/22 placeholder）；
  - 空状态：Canvas 自绘 110 插画 + 「没有已开启的自动化任务」+ 新建按钮（y274..478）；
  - 推荐：8 条 341×114 卡（40×40 图标块、14/22 标题、13/20 描述、13/20 时间、gap4），全文案从实测录入，material 图标近似。
- 导航：`AppScreen.Automation` / `openAutomation()`；侧栏「自动化任务」NavRow 接 onClick；根 Box 用 when(screen) 路由 Chat/Home/Automation；BackHandler 改为 Automation→Chat（首次漏 enabled 导致会退出 app，已修并验证）。
- 交互：tab 切换（对应空状态文案按直觉）、搜索实时过滤（`issue` 只剩 Issue 扫描，uiautomator 验证）；新建/推荐卡点击目前空实现。
- 对比：`automation-now.png` ↔ `automation-v1.png` = mean **6.95 / 5.3%**（参考带 hover tooltip）。
- 新增 `automationOpensFromSidebarAndClosesOverlays` 单测，总 **18** 条过。
- 新文档 `docs/AUTOMATION-INVENTORY.md`；v0.18.0（versionCode 19）已发布：workflow run `50329369452` 成功；latest manifest 指向 0.18.0（code 19，size 10,833,631）。

### 未做 / 下轮

- 自动化任务真数据/API（`/api/schedule/catalog`）、创建向导、真实运行/暂停、新建按钮；插画是 Canvas 近似。
- 其余页面：插件页、设置、右侧面板、轨迹页等。

## 2026-12-18 · 第 19 轮 — 插件页 v1（v0.19.0）

### 本轮完成

- CDP 导航插件页测量：`plugins-metrics.json` / `18-plugins-dark.png` / DOM；DOM 结构→ `docs/PLUGINS-INVENTORY.md`。
- 新 `ui/plugins/PluginsContent.kt`：Header（标题20/28、副标题13/20+info、刷新32、加插件64 组合）、内置插件配置5行、实验性插件6行（实验性 badge + switch）。
  - 行 66 高 gap2；icon 50×50 border radius16；文字列 title14/20 500 + gap4 + desc13/18 单行；builtin普通行末 spacer14；带 switch 行 gap36 + 36×20 switch；on/off 颜色按实测（#F9FAFB vs white16；knob 16）。
  - 11 条文案+完整 description 从 body innerText 录入；图标用 DshIcons / material 近似。
- 路由：`AppScreen.Plugins` / `openPlugins()`；SidebarDrawer `onPluginsClick`；when(screen) 分支；BackHandler enabled 一并含 Plugins（Back→Chat 已 uiautomator 验证）。
- 交互：开关改 composable 内 `switches` 本地 state（自动电脑操作默认 on，其余 off）；刷新/添加/更多/行标题/配置页均占位无后端。
- 对比 `plugins-now.png`↔`plugins-v1.png`：mean **9.97 / 7.9%**（主要差：彩色图标→单色近似、sticky header 未做、hover tooltip）。
- 新增 `pluginsOpensFromSidebarAndClosesOverlays` 单测，总 **19** 条过。
- 新文档 `docs/PLUGINS-INVENTORY.md`；v0.19.0（versionCode 20）已发布：workflow run `50330700538` 成功；latest manifest 指向 0.19.0（code 20，size 10,850,015）。

### 未做 / 下轮

- 插件真数据/配置详情/添加插件/发现/市场；sticky header；开关持久化与后端联动。
- 设置、右侧面板、轨迹页等仍未做；聊天仍是轮询而非 WebSocket。

## 2026-12-18 · 第 20 轮 — 账号菜单 + 设置页 v1（通用设置上半部，v0.20.0）

### 本轮完成

- 侧栏底部「更多」改开**账号菜单**（原来直接开连接对话框）：124×128 @12,670（bottom46），3 行40：设置 / 意见反馈 / 登录；「登录」开既有 ConnectionDialog，设置开设置页，意见反馈仅关菜单；mask 关闭时 `closeSidebar` 也清 accountMenuOpen；Back 顺序含 account。
- 新 `AppScreen.Settings` / `openSettings()` / `SettingsContent.kt`：全屏 390×844 #2C2C2E：
  - Header 48：设置 16/24 @16,22；打开配置文件 94×28 @244,20 + 关闭 28×28；tabs（48..114）宽108/108/121/108 gap4 icon16+gap8+14/22，active #43454A；横向可滚，4th 被裁切。
  - 内容：h2 通用设置 18/28；常规 card（border1 white20 radius20）含语言下拉 / 外观三选项（84h；跟随系统默认选中，本地可切换） / 字号步进 72×36+px+chevron；会话偏好 card 前两行（会话默认权限→工作区内修改 138×36；工作步骤展示→详细 82×36）。
  - 颜色/布局用 settings-metrics.json 实测；图标用 material/DshIcons 近似。
- 真机：侧栏→更多→账号菜单→uiautomator 点设置→设置页 screenshot；与 reference settings-page.png：mean **4.70 / 4.4%**。Back 回 Chat 已验证。
- 新增 `accountMenuOpensSettingsAndCloseSidebarClearsMenu` 单测，总 **20** 条全过。
- 新文档 `docs/SETTINGS-INVENTORY.md`、截图 `settings-v1.png`/`account-menu-v1.png`、参考 screens 19/20；v0.20.0（versionCode 21）已发布：workflow run `50332204848` 成功；latest manifest 指向 0.20.0（code 21，size 10,882,779）。

### 未做 / 下轮

- 设置页其余部分（工作步骤收起/收起后回复/个性化推荐/显示代码视图/性能与用量/新版文件预览/交互快捷键/数据管理/版本更新）；模型、Agent 预设、远程连接 tabs；「打开配置文件」；外观仅为本地高亮不改主题。
- 聊天流式/加载提示/真正成功回答仍未验证；设置正在半途。

## 2026-12-19 · 第 21 轮 — 设置页通用设置全部补齐（v0.21.0）

### 本轮完成

- CDP 滚动设置页到中/底，截图并实测（`settings-mid.png`/`settings-bottom.png`、`settings-mid-metrics`/`settings-bottom-metrics`；scrollHeight 1919、client730）。
- `SettingsContent.kt` 补齐「通用设置」：
  - 会话偏好：工作步骤收起时机/收起后回复/个性化推荐 switch ON/显示代码工作视图 switch ON/性能与用量/启用新版文件预览 switch OFF；
  - 交互与快捷键 card：繁忙时的发送行为→排队发送；快捷键→编辑快捷键；
  - 数据管理 card：上传 Session Log switch ON；导入 DeepSeek 会话→导入；
  - 版本与更新 card：当前版本：0.3.0-rc.4。
- 本地 `switches: Set<String>` 状态 + 本地外观选中（不落盘，不调后端）；`PreferenceRow` 不变，新增 `SwitchPreferenceRow`/`SettingsSwitch`/`ActionPreferenceRow`/`VersionCard`。
- 顶部画面保持 v0.20 对照 4.70/4.4%；滚到底后 `settings-v1-bottom.png` 对 `settings-bottom.png`：mean **12.96 / 10.9%**（字体换行导致内容总高度略短、底部对齐有偏移，例如「编辑快捷键」显示成「编辑快捷」）。
- 单测 20 条仍过（无新增）。
- 新截图 `settings-v1-bottom.png`，参考 screens 21/22；v0.21.0（versionCode 22）已发布：workflow run `50333465603` 成功；latest manifest 指向 0.21.0（code 22，size 10,882,783）。

### 未做 / 下轮

- 设置：模型 / Agent 预设 / 远程连接三个 tab、打开配置文件/编辑快捷键/导入动作、外观真正改主题、字号步进生效、持久化。
- 聊天 WebSocket 流式、加载提示、工具详细卡、轨迹页，右侧面板等。

## 2026-12-19 · 第 22 轮 — 设置「模型」tab v1 + tab 切换（v0.22.0）

### 本轮完成

- 设置 tab 改为真正 stateful：`selectedIndex/onSelect`，切换后 `scrollTo(0)`；0=通用设置（回归 4.70/4.4%），1=模型（新），2/3=占位。
- 测了参考模型 tab 的 DOM（`settings-models-metrics.json`，`settings-models.png`）。
- 新 `ModelsSettingsTab`：h2 模型 + 描述；DeepSeek API 提供商卡（DeepSeek API/deepseek-official）；API 密钥 label+?，32 高 ApiKeyField（BasicTextField 可输入，输入后橙色警告消失）；缺失提示橙文字；模型折叠头、deepseek-flash / deepseek-v4-pro 两个 46 高行+chevron/删除按钮；添加模型 90×32；高级设置；取消 58×36 / 保存 56×36；下方 24 gap 的 44 高虚线「添加模型提供商」按钮（drawBehind dashPathEffect）。
- 真机：侧栏→更多→账号→设置→点「模型」tab→截图 `settings-models-v1.png`；与参考：**mean 6.57 / 5.9%**。再切回通用设置截图仍 4.70/4.4%。
- 未加单测（仍 20 条）。
- 新参考 screens 23、metrics、probe 脚本；v0.22.0（versionCode 23）已发布：workflow run `50334976261` 成功；latest manifest 指向 0.22.0（code 23，size 10,899,167）。

### 未做 / 下轮

- 模型 tab 的 API Key 保存、模型增删、高级设置/添加提供商/取消保存动作；Agent 预设、远程连接 tab。
- 聊天 WebSocket 流式/加载提示/工具详细卡/轨迹页、右侧面板等。

## 2026-12-19 · 第 23 轮 — 设置「远程连接」tab v1（v0.23.0）

### 本轮完成

- 测了 Agent 预设/远程连接两个剩余 tab（`settings-agent.png`/`settings-remote.png` 与 metrics）；本轮选做远程连接 v1。
- `SettingsContent` 加 `connectionUrl` 参数（ChatScreen 传 `connection?.baseUrl`）；tab index 3 → `RemoteSettingsTab`。
- Tab 条改为外部 `ScrollState`；横滑露出远程连接，点选后 tab 条回滚到 0 —— 与参考截图 remote active 但被裁切的形态一致。
- 远程连接页：标题；橙色警告卡（#27241F bg、amber40% border、padding12、感叹号 + 两行主说明 + 缩进两行列表）；访问地址卡（链接框 `baseUrl/?token=…` 不含真实 token、13/20 单行 ellipsis、复制链接按钮用 ClipboardManager 真复制 baseUrl）；配对申请卡；设备管理卡（Windows 上的 Chrome + 在线绿 badge + 当前设备蓝 badge + 最近登录日期）。
- 真机：settings → 横滑 tabs → 点远程连接 → 截图 `settings-remote-v1.png`；对照 `settings-remote.png` **mean 9.82 / 8.1%**。
- 单测 20 条仍通过；新参考 screens 24、metrics、probe 脚本；v0.23.0（versionCode 24）已发布：workflow run `50336369739` 成功；latest manifest 指向 0.23.0（code 24，size 10,899,167）。

### 未做 / 下轮

- 设置还剩「Agent 预设」tab（5 个内置卡片+custom）；远程连接的设备/配对数据是静态展示，未接 remoteConnection API。
- 聊天 WebSocket 流式/加载提示/工具详细卡/轨迹页、右侧面板等；模型设置仅静态。

## 2026-12-19 · 第 24 轮 — 设置「Agent 预设」tab v1（v0.24.0）

### 本轮完成

- 测了 Agent 预设参考（顶部 `settings-agent.png`、底部滚动 `settings-agent-bottom.png` 与 metrics）。
- `SettingsContent` when: `2 -> AgentPresetsTab()`；至此 4 个设置 tab（通用设置/模型/Agent 预设/远程连接）都有真实内容。
- Agent 预设页：h2 + 2 行描述 +「内置」h3；5 张 358 宽卡（标准模式/聊天模式/PTC 模式/极简模式/创造模式），有 title15/21 600、badge（新任务默认白胶囊 / 内置描边胶囊）、右侧 monospace id、13/20.15 两行描述、49h footer（模式说明/如何使用 60×36 + 24×24 描边图标）；卡后「自定义」h3 + 44h「让 Agent 帮我创建预设模式」按钮。
- 默认高亮标准模式，点击卡片可本地切换 isDefault/badge（`selectedPreset` 本地 state）；footer/自定义按钮占位。
- 真机：settings → Agent 预设 tab → 截图 `settings-agent-v1.png`；对照参考 mean **14.64 / 9.8%**（字体换行/字重细节差异）。
- 单测 20 条通过；新参考 screens 25/26、metrics、probe；v0.24.0（versionCode 25）已发布：workflow run `50337648229` 成功；latest manifest 指向 0.24.0（code 25，size 10,915,551）。

### 未做 / 下轮

- 设置动作：API Key 保存/模型增删、打开配置文件/编辑快捷键/导入、真实主题/字号/持久化；Agent preset 只本地高亮未绑定新会话。
- 聊天 WebSocket 流式/加载提示/工具详细卡/轨迹页、右侧面板；整体仍未全量。

## 2026-12-19 · 第 25 轮 — 会话历史加载/失败状态（v0.25.0）

### 本轮完成

- `ChatUiState` 新增 `historyLoading` / `historyError`；`selectSession` 切会话立即 loading true；ChatScreen 历史 effect 开始置 true、成功后随 timeline 归 false、异常置 error。
- 空 timeline + loading 时显示「正在加载会话…」；空 timeline + error 显示「加载会话失败：…」；其它仍走 TimelineContent。刷新同一会话不清旧 timeline，不闪 loading。
- 增加断言（切换后 historyLoading true、同一会话 false），单测 20 条全过；debug 重装启动聊天正常（uiautomator 验证）。
- 新文档 `docs/BACKEND-LOADING.md`；v0.25.0（versionCode 26）已发布：workflow run `50338991672` 成功；latest manifest 指向 0.25.0（code 26，size 10,915,551）。

### 未做 / 下轮

- 加载失败无重试按钮；无 skeleton/spinner；prompt 轮询没有 loading；WebSocket 流式仍未接。
- 设置动作/后端、新会话创建、取消生成、轨迹页、右侧面板等仍待做。

## 2026-12-19 · 第 26 轮 — 真实「新会话」创建（v0.26.0）

### 本轮完成

- 从安装包 `dsh-api-session-controller` 的 `SessionCreateRequest` 定义确认 `session/create`：`{request:{cwd?,workspaceId?,sessionId?,agentPreset?}}` → `{sessionId, agentPreset?}`。
- 对隔离参考宿主实测：cwd 建会话成功，`session/list` 出现 blank、seq2 的 `session-aff303c2-...`。
- `DshApiClient.sessionCreate(cwd, agentPreset?)`；侧栏「新会话」：有连接时协程调用 create → listSessions → openChat → 选中新 id，清空 title/goal/projection/timeline，historyLoading=true；失败 `创建会话失败：…` 置 backendStatus。无连接仍 `openHome()`。
- 真机验证：点新会话后 logcat `session/create ok: session-bbd9538c-...` + `session/page ok pages=1 records=3 mapped=0`；UI 到「新会话 / 对话 / 轨迹 / 请选择模型 / 0 轮 0 步 · 0 tok/s / …」，侧栏关闭。
- 新文档 `docs/BACKEND-CREATE.md`；单测 20 条；v0.26.0（versionCode 27）已发布：workflow run `50340223458` 成功；latest manifest 指向 0.26.0（code 27，size 10,915,551）。

### 未做 / 下轮

- 新会话用宿主默认 preset/workspace；模型仍需手选（空菜单）；create 中无禁用/进度；错误仅状态。
- WebSocket 流式、取消生成、加载更早、工具详细卡、轨迹页、右侧面板；设置动作仍静态。

## 2026-12-19 · 第 27 轮 — 发送中 Stop + 真实取消生成（v0.27.0）

### 本轮完成

- 从安装包 `dsh-api-session-controller` 读取 `session/cancel`：`{request:{sessionId}}` → `{accepted:true}`。
- `DshApiClient.sessionCancel(sessionId)`；ChatScreen 用 `sendingSessionId` 绑定发起发送的 session；`isSending` 仅在同会话为 true。
- 发送中同一会话的发送按钮变为白色 Stop 方块；点击调用 `sessionCancel` 并 log `session/cancel ok`。轮询 quiet 结束或异常 finally 清空；切到其它会话隐藏 Stop，切回仍可见。
- 真机验证：`session/prompt ok` → 300ms 后第二次点 → `session/cancel ok accepted=true`；等待轮询结束后「发送消息」按钮回来（uiautomator）。
- 新文档 `docs/BACKEND-CANCEL.md`；单测 20 条；v0.27.0（versionCode 28）已发布：workflow run `50341399158` 成功；latest manifest 指向 0.27.0（code 28，size 10,915,551）。

### 未做 / 下轮

- 取消失败不显示错误；Stop 收起要等约 2.4s 轮询；仍是 1.2s 全量轮询不是 WebSocket。
- 加载更早、工具详细卡、轨迹页、右侧面板、设置动作、模型选择等。

## 2026-12-19 · 第 28 轮 — 加载失败重试 + accepted 后立即刷新（v0.28.0）

### 本轮完成

- 历史错误态新增「点此重试」：点击置 historyLoading=true/error=null 并 refreshToken++，复用加载 effect 重拉 projections+page。
- `sessionPrompt` 返回 accepted 后立即 `refreshToken += 1`，不再干等 1.2s 首次轮询。真机 log：prompt ok 53.039 → page ok 53.529（0.49s）；下一轮 54.422 刷新到 records=557。
- 更新 `docs/BACKEND-LOADING.md`；单测 20 条全过。
- v0.28.0（versionCode 29）已发布：workflow run `50342496270` 成功；latest manifest 指向 0.28.0（code 29，size 10,915,551）。

### 未做 / 下轮

- WebSocket 流式仍未接（仍 1.2s 全量轮询）；加载更早/工具详细卡/轨迹页/右侧面板、设置动作、模型选择仍待。

## 2026-12-19 · 第 29 轮 — 真实模型目录 + session/selectModel（v0.29.0）

### 本轮完成

- 读 `models/catalog` / `session/selectModel` 协议：options 来自 groups[].models；selectModel request {sessionId,provider,model,reasoningEffort?}。
- 新 `DshModelOption`；`DshApiClient.modelsCatalog()` 展平 groups→模型选项；`sessionSelectModel()`。
- ChatScreen 连接建立 listSessions 成功后拉 catalog：存 `modelCatalog` 并写 `ui.availableModels`，log `models/catalog ok: N models`。菜单 onSelect：有 option 协程 selectModel→成功 ui.selectModel+refreshToken++；失败 log+dismiss；离线仍走本地 selectModel。
- 真机：debug 启动 log `session/list ok: 10 sessions` → `models/catalog ok: 0 models`（参考 host 凭据缺失 groups=[]）；无视觉回归。
- 新文档 `docs/BACKEND-MODELS.md`；单测 20 条全过。
- v0.29.0（versionCode 30）已发布：workflow run `50343806014` 成功；latest manifest 指向 0.29.0（code 30，size 10,915,551）。

### 未做 / 下轮

- 参考 host groups 为空，非空菜单与 selectModel 成功路径**无法截图验证**；当前 selectedModel 未从 projection 回填；无 reasoningEffort UI、无 provider 分组样式。
- WebSocket 流式、加载更早、工具详细卡、轨迹页、右侧面板、设置各项真实动作。

## 2026-12-19 · 第 30 轮 — 侧栏搜索 + 打开刷新 + 真 Session ID 复制（v0.30.0）

### 本轮完成

- SidebarDrawer：`searchOpen/query` 状态；点「搜索会话」图标把「工作区」标题行换成 28 高搜索框（search14、BasicTextField 13/20、placeholder、borderL3 radius8）；再点关闭清空；按标题 contains 实时过滤 sessionRows。
- ChatScreen `LaunchedEffect(ui.sidebarOpen)`：Open 时再拉 `session/list`，log `session/list refresh ok: 10 sessions`，失败 log。
- ChatMoreMenu「复制 Session ID」改为复制 `state.selectedSessionId`（之前是 title hash 伪 ID）。
- 真机：输入 dsh（收键盘后）侧栏只剩「用安卓原生复刻 dsh 手机端」；开启侧栏 log refresh ok；单测 20 条过。
- 新文档 `docs/SIDEBAR-SEARCH.md`；v0.30.0（versionCode 31）已发布：workflow run `50345246210` 成功；latest manifest 指向 0.30.0（code 31，size 10,915,551）。

### 未做 / 下轮

- 搜索不调 session/search、不自动滚到选中；不显示无结果提示；打开刷新不更新选中 title/goal；复制 ID 无 toast。
- WebSocket 流式、加载更早、工具详细卡、轨迹页、右侧面板、设置各项真实动作。

## 2026-12-19 · 第 31 轮 — 聊天页「轨迹」tab v1（v0.31.0）

### 本轮完成

- ChatUiState 增加 `historyRecords`（真实 session/page 原始事件）；加载成功随 timeline 一起存，切会话清空。
- ChatHeader 的 对话/轨迹 tab 可点击；`chatView` 本地 state + ChatTab onClick；切 session 重置回对话。
- 新 `TrajectoryContent.kt`：从历史派生真实轨迹行（assistant/message 的 reasoning → 紫 sparkle；tool/call → 橙 Build，args + tool/result 结果前160字）；顶部 4 个筛选标签（占位）+ 搜索框（本地过滤）；空态；单行 ellipsis 行；底部按 goal 是否留 176/132 dp。
- 真机点轨迹：uiautomator 得到「时长 轮次 调用 子调用」与推理/工具行；截图 `chat-v31-trajectory.png`。
- 粗对照 golden 11：27.55 / 15.9%（golden 是 2轮64步旧状态、当前 4轮66步；缺柱状概览、分组、筛选功能；首次切换约1–2秒因一次性构建百行）。
- 新文档 `docs/TRAJECTORY-INVENTORY.md`；单测 20 条过；v0.31.0（versionCode 32）已发布：workflow run `50346625259` 成功；latest manifest 指向 0.31.0（code 32，size 10,931,935）。

### 未做 / 下轮

- 轨迹：柱状图/筛选 dropdown/分组折叠/仅工具调用/行详情/虚拟列表。
- WebSocket 流式、加载更早、工具详细卡、右侧面板、设置主要仍静态。

## 2026-12-19 · 第 32 轮 — 轨迹后台构建 + LazyColumn + 仅工具调用筛选（v0.32.0）

### 本轮完成

- `buildTrajectoryEntries` 移到 `Dispatchers.Default`（LaunchedEffect(historyRecords, sessionId)）；加载中显示「正在加载轨迹…」；log `DshTrajectory trajectory rows=132 in 130ms`。
- 轨迹列表改 `LazyColumn(items, key=id)`，过滤结果 remember(allEntries, query, toolsOnly)。
- 搜索行左侧新增「仅工具调用」toggle（accent 选中态，12/18，h28），只显示 Tool 行；可叠加搜索；无结果显示「没有匹配的轨迹」。
- 真机：装后切轨迹 log 132 行 130ms；截图 `chat-v32-trajectory.png`；uiautomator 有「仅工具调用」。
- 更新 `docs/TRAJECTORY-INVENTORY.md`；单测 20 条过；v0.32.0（versionCode 33）已发布：workflow run `50347707903` 成功；latest manifest 指向 0.32.0（code 33，size 10,931,935）。

### 未做 / 下轮

- 轨迹仍缺柱状概览/筛选 dropdown/分组折叠/行详情；顶部四标签仍占位。
- WebSocket 流式、加载更早、工具详细卡、右侧面板、设置剩余动作。

## 2026-12-19 · 第 33 轮 — 右侧边栏「开始」页 v1（v0.33.0）

### 本轮完成

- 用 CDP 在参考网页点「打开右侧边栏」并测量：`right-sidebar.png`、`right-sidebar-metrics.json`。
- 新 `AppScreen.RightSidebar` / `openRightSidebar()`；ChatHeader 的「打开右侧边栏」onClick 接入；when 分支渲染新 `ui/panels/RightSidebarContent.kt`；BackHandler 回 chat（已验证）。
- 页面：顶部 38「开始」+ Explore；右上退出全屏/收起侧栏；居中用 Explore 46 @白18%；三张 card（工作区文件68、新建终端66、更多工具56；342宽、radius20、bg #232324、border 白16%、padding 20、gap15；Folder橙、terminal蓝、appsAdd灰；新建终端带 chevron「选择 Shell」）。
- 对照参考截图 **mean 2.46 / 2.8%**（最接近的一页）；真机截图 `chat-v33-right-sidebar.png`；uiautomator 文本全对。
- 新文档 `docs/RIGHT-SIDEBAR-INVENTORY.md`；单测 20 条过；v0.33.0（versionCode 34）已发布：workflow run `50348974510` 成功；latest manifest 指向 0.33.0（code 34，size 10,948,319）。

### 未做 / 下轮

- 三张卡片只有 UI，无文件浏览/终端/更多工具页；无分栏按钮和滑入动效。
- WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 34 轮 — 右侧边栏「更多工具」子菜单（v0.34.0）

### 本轮完成

- CDP 点参考网页的「更多工具」→ `right-more-tools.png`、新 metrics：子菜单 342×76 @[24,552.3]，radius16、padding4；两行 334×34。
- RightSidebarContent：`moreToolsOpen` 本地 state；更多工具卡点击展开/收起；前两卡点击收起；子菜单「浏览更多插件」「创建你的插件」+14px 图标、13/20、gap6。
- 真机：右侧边栏→更多工具 → 截图 `chat-v34-right-more.png`；对照参考 **3.88 / 3.5%**；uiautomator 两行都在。
- 更新 `RIGHT-SIDEBAR-INVENTORY.md`；单测 20 条；v0.34.0（versionCode 35）已发布：workflow run `50349971668` 成功；latest manifest 指向 0.34.0（code 35，size 10,948,319）。

### 未做 / 下轮

- 浏览更多插件/创建你的插件菜单项无动作；文件浏览器/终端/更多工具目标页仍未做。
- WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 35 轮 — 真机全流程冒烟 + 屏幕录制（v0.35.0）

### 本轮完成

- 用 debug 构建对隔离参考 host 跑：启动→开侧栏→新会话→输入 smoke→发送→轨迹→返回对话，并 `screenrecord` 录制 30s。
- logcat：`session/create ok session-6322...` → `session/page records=3 mapped=0` → `session/prompt ok` → 约0.2s 后 `records=19 mapped=2`；UI 有 smoke 气泡、01:34、红色「处理失败 …no API key…」错误块、1 轮 1 步。
- 产出：`docs/reference/android-videos/v0.35-smoke.mp4`（约 1.48MB）、`chat-v35-smoke-result.png`、`chat-v35-smoke-trajectory.png`；新文档 `docs/SMOKE-v0.35.md`。
- 单测 20 条仍过；无功能代码更改（版本号 + 文档）。v0.35.0（versionCode 36）已发布：workflow run `50350991351` 成功；latest manifest 指向 0.35.0（code 36，size 10,948,315）。

### 未做 / 下轮

- 无成功回答（host 没 API key）；未复查设置各 tab/自动化/插件在本次录屏流程内。
- WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 36 轮 — 右侧边栏「更多工具」入口接线（v0.36.0）

### 本轮完成

- `MoreToolsSubmenu` 两项接通已有页面：「浏览更多插件」→ `openPlugins()`；「创建你的插件」→ `openHome().withDraft("帮我创建一个 DSH 插件")`。
- 真机：右侧边栏→更多工具→浏览更多插件→uiautomator 出现「内置插件配置」（Plugins 页）。「创建你的插件」未做点击截图验收。
- 更新 RIGHT-SIDEBAR-INVENTORY.md；单测 20 条；v0.36.0（versionCode 37）已发布：workflow run `50352203677` 成功；latest manifest 指向 0.36.0（code 37，size 10,948,319）。

### 未做 / 下轮

- 没有插件市场/创建插件页：两个入口只是复用已有 Plugins/Home；工作区文件/新建终端动作仍未接。
- WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 37 轮 — 右侧边栏「工作区文件」浏览器 v1（v0.37.0）

### 本轮完成

- 通过 CDP 打开参考文件页、测 DOM；探明 `workspaceFiles/list`：args 需 `workspaceFileScopeId`+非空 path（根用 `.`），本 Host 可直接用 sessionId 做 scope id（试通，返回真实根目录 entries）。
- `DshApiClient.workspaceFilesList(scopeId,path)` + `DshWorkspaceEntry(name,type,size?)`。
- RightSidebarContent 加 `connection` 参数；点「工作区文件」→ 同 AppScreen 切 WorkspaceFilesPanel（browserOpen）。
- 顶部文件标签（80×28 带 Folder 橙 / 文件 / 关闭X）+ plus 占位；路径/刷新/搜索占位；LazyColumn 29.5 高行（folder/file icon、13/19.5）；加载/错误/空态；点击目录按 path/name 递归调用，点路径回上级；刷新 refreshKey。
- 真机：默认 cwd 列出 __pycache__ 等；点 __pycache__ 列出 _verify_p11...pyc / _verify_p5...pyc。截图 `chat-v37-files.png`；对照参考 **11.74 / 6.8%**。
- 新文档 `WORKSPACE-FILES-INVENTORY.md`；单测 20 条过；v0.37.0（versionCode 38）已发布：workflow run `50353484574` 成功；latest manifest 指向 0.37.0（code 38，size 10,964,703）。

### 未做 / 下轮

- 点击文件没有预览/读取；搜索文件/自动刷新/文件资源管理器打开/新建标签页未做。
- 新建终端页仍未做；WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 38 轮 — 工作区文件文本预览 v1（v0.38.0）

### 本轮完成

- `workspaceFiles/read`：`DshApiClient.workspaceFilesRead(scopeId,path,offset=1,limit?)` → `DshWorkspaceFileText(text,lines,eof,offset,bytes)`；args 加 `range:{offset,limit?}`。
- WorkspaceFilesPanel：点 file 设置 previewPath（相对路径）→ `WorkspaceFilePreview`：返回文件列表、文件名、加载/失败、等宽12/18 text 阅读，空文件提示、eof=false 时说明只有文件开头。
- 真机：目录→点 `_fix_oglocale.py` → uiautomator 读到 `#!/usr/bin/env python3`、`# -*- coding: utf-8 -*-` 和 docstring；截图 `chat-v38-file-preview.png`。
- 更新 WORKSPACE-FILES-INVENTORY.md；单测 20 条过；v0.38.0（versionCode 39）已发布：workflow run `50354544731` 成功；latest manifest 指向 0.38.0（code 39，size 10,964,703）。

### 未做 / 下轮

- 文件阅读加载更多/二进制/图片预览/编辑/搜索高亮；顶部 chrome 与网页不完全一样。
- 新建终端页、WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 39 轮 — 文件预览分页「加载更多」（v0.39.0）

### 本轮完成

- `WorkspaceFilePreview` 分页状态 loadedText/eof/nextOffset；首次 read `limit=200`（FILE_PREVIEW_PAGE_LINES）。
- eof=false 时文本下方「加载更多」按钮（32 h、bgLayer3、radius12）；点击 offset=nextOffset 再读 200 行，追加文本、更新 eof/nextOffset；加载中/失败提示。
- API 证据：临时 20000 行文件 read 不传 limit 时 lines=5000 eof=false（可分页），测试后已删除恢复工作区。
- 不足：UI 自动滚动未成功到达「加载更多」按钮，分页点击未做真机截图验证（只有编译/单测+API）。
- 更新 WORKSPACE-FILES-INVENTORY.md；单测 20 条过；v0.39.0（versionCode 40）已发布：workflow run `50356564050` 成功；latest manifest 指向 0.39.0（code 40，size 10,964,703）。

### 未做 / 下轮

- 文件二进制/图片/编辑/搜索、新建终端页、WebSocket 流式、加载更早、工具详细卡、设置剩余动作。

## 2026-12-19 · 第 40 轮 — 最终审计（v0.40.0，目标仍未完成）

### 本轮完成

- 最终审计：`git status` 干净；`version.properties` 0.39.0/code40；`:app:testDebugUnitTest :app:assembleDebug` 成功（20 单测）；curl latest manifest 0.39.0/code40/10,964,703。
- 新增 `docs/FINAL-STATUS-40.md`：明确 **目标未完成**，列已交付、仍缺/未验证、下一步优先级。
- v0.40.0（versionCode 41）最终审计已发布：workflow run `50357528075` 成功；latest manifest 指向 0.40.0（code 41，size 10,964,703）；无功能代码变更。

### 仍未完成（leave goal active）

- WebSocket 流式、真实成功回答验证（参考 host 无 API Key）、工具详细卡/加载更早；
- 设置页各项真实动作与持久化、主题/字号；右侧边栏新建终端/更多工具落点/文件图片预览/加载更多 UI 验证；
- 视觉 1:1 与动效、多尺寸/无障碍/性能/UI 自动化测试。

## 2026-12-19 · 第 41 轮 — WebSocket 实时事件接入 v1（v0.41.0）

### 本轮完成

- 用 CDP monkeypatch WebSocket 抓参考手机页帧：`ws://127.0.0.1:53999/api/remote.mux`，`session/follow` open 帧带 address/activate/assistantStream/maxMessages/turnWindow；服务端 item value.type snapshot/event/projection/assistant-stream。
- app 加依赖 `com.squareup.okhttp3:okhttp:4.12.0`；新 `data/DshRealtime.kt`（OkHttp WS、Cookie、20s ping、open 帧、只提取 session/follow 的 event → Channel、无重连）。
- ChatScreen 增加 `LaunchedEffect(connection, ui.selectedSessionId)`：收集事件→按 seq 去重合并 historyRecords→`buildTimelineFromHistory`→更新 timeline；Log `DshRealtime event <type> seq=… rows=…`；离开时 close。
- 真机验证：启动 log `ws open for session-73391...`；发 `wstest` 后 log 出现 19 条事件：turn/start seq595 → user/message 598 → assistant/attempt 599 → llm/retry …；截图 `chat-v41-ws.png`。HTTP 轮询仍保留兜底。
- 新文档 `docs/BACKEND-REALTIME.md`；单测 20 条过；v0.41.0（versionCode 42）已发布：workflow run `50420062891` 成功；latest manifest 指向 0.41.0（code 42，size 11,367,014）。

### 未做 / 下轮

- 只接持久化 event；assistant-stream chunk 没消费（无逐 token 渲染）；snapshot 未替代 HTTP；无重连/补偿；$events/sessionStatus/projection 实时未接；轮询仍在。
- 成功回答仍因 host 无 API key 无法验证；其它 UI/设置缺口同 v0.40 审计。

## 2026-12-19 · 第 42 轮 — WS turn 状态驱动 Stop 与刷新（v0.42.0）

### 本轮完成

- WS 事件循环现在处理 turn/start → sessions.running=true；turn/end → running=false、清 sendingSessionId 立即收起 Stop、refreshToken++ 重拉 projections+pages，log `turn/end -> Stop cleared & projection refresh: <sid>`。
- HTTP 发送轮询保留兜底；每次 delay 后若 sendingSessionId != sid 就 break（WS 结束不再多轮询）。
- 真机：发 wsend → 约22s（5次retry错误turn）后 log turn/end seq639 → Stop 清掉，uiautomator「发送消息」after。
- 更新 BACKEND-REALTIME.md；单测 20 条过；v0.42.0（versionCode 43）已发布：workflow run `50420885116` 成功；latest manifest 指向 0.42.0（code 43，size 11,367,014）。

### 未做 / 下轮

- assistant-stream chunk 文本仍未消费；没有正常回答验证；重连/补偿/snapshot/projection 实时未接；其它 UI/设置缺口同 v0.40 审计。

## 2026-12-19 · 第 43 轮 — assistant-stream 文本 chunk 与临时流式气泡（v0.43.0）

### 本轮完成

- DshRealtimeClient Channel 对 event 和 assistant-stream 的 value 都转发。
- 新 assistantStreamTextChunk：text-delta → text；text-chunks → texts[] 拼接；reasoning/finish 返回空。
- ChatScreen WS 循环：start 清空 streamingText；chunk 追加文本并 log `stream text len=N`；assistant/message 或 turn/end 清空；streamingText 非空时 TimelineContent 末尾追加临时 `ChatTimelineItem.Assistant("ws-streaming", ...)`，final assistant/message 到达由正式时间线替换。
- 新增 DshRealtimeTest 3 条（纯字符串重载避开 android.jar JSONObject stub）；总单测 **23 条**全过。真机抓到 stream start/end attempt=27/28/29（host 无 API key 故全是错误 finish，无 text-delta）；没有实证逐 token 文本。
- 更新 BACKEND-REALTIME.md；v0.43.0（versionCode 44）已发布：workflow run `50421745039` 成功；latest manifest 指向 0.43.0（code 44，size 11,383,398）。

### 未做 / 下轮

- 成功回答的逐 token 文本渲染未验证；reasoning-delta、tool-call-delta、block 事件未显示；无重连 rebaseline；成功回答/snapshot 等缺口同前。

## 2026-12-19 · 第 44 轮 — WebSocket 断线自动重连 + HTTP 补偿（v0.44.0）

### 本轮完成

- ChatScreen WS 循环改为 while(true)：创建 client/connect → channel 结束（onFailure/onClosed）→ close → 清 streamingText → refreshToken++（HTTP 重拉补回断线期间历史）→ delay(2000) → 再 connect；日志 `stream ended; reconnect in 2000ms: <sid>`。切会话/取消时协程取消退出。
- 真机重启安装：7 秒内只有一次 ws open、没有立即重连循环；单测 23 条 + assembleDebug 通过。
- 更新 BACKEND-REALTIME.md；v0.44.0（versionCode 45）已发布：workflow run `50422376092` 成功；latest manifest 指向 0.44.0（code 45，size 11,383,398）。

### 未做 / 下轮

- 没有主动断网演练重连成功；固定 2s 无退避/无限重试；断线期间 transient 文本不补；其它同前。

## 2026-12-19 · 第 45 轮 — 工作区文件搜索（v0.45.0）

### 本轮完成

- 探明并接入 `workspaceFiles/search`：args workspaceFileScopeId + request{query,excludedPaths:[],includeHidden:false,respectGitignore:true} → matches[{path,type}] + truncated/incomplete。
- DshApiClient.workspaceFilesSearch + DshWorkspaceSearchMatch/Result。
- WorkspaceFilesPanel：搜索 icon toggle → 38 高搜索输入行（BasicTextField 13/19.5、清空 X、placeholder 搜索工作区文件…、1px divider）；250ms debounce；loading/error/无匹配/空结果提示；结果行显示完整路径，点目录 path=match.path 并关搜索，点文件 previewPath。
- 真机：搜索 dsh-web-android → directory 结果；点击进入并列出 .git .github .gitignore .gradle .kotlin app build.gradle.kts CHANGELOG.md；截图 `chat-v45-files-search.png`；23 单测过。
- 新 probe-files-search.mjs 归档；更新 WORKSPACE-FILES-INVENTORY.md；v0.45.0（versionCode 46）已发布：workflow run `50423138986` 成功；latest manifest 指向 0.45.0（code 46，size 11,383,398）。

### 未做 / 下轮

- 未对照网页搜索态视觉；truncated/incomplete 未提示；选项固定；不搜文件内容（API 名称匹配）；其它缺口同 v0.40 审计。

## 2026-12-19 · 第 46 轮 — 文件预览「加载更多」真机验收（v0.46.0）

### 本轮完成

- 新增 `docs/SMOKE-v0.46.md`：在参考工作区根建临时 250 行文件（已删）→ 文件搜索进入预览 → 首屏 200 行 → 8 次上滑后 uiautomator 见「加载更多」[84,2421][234,2475] → 点击后 900ms XML 出现 line201 与 line250、按钮消失。
- 截图 `chat-v46-loadmore.png`；补上 v0.39 未跑通的 UI 证据。无功能代码变更；23 单测 + 构建。
- 更新 WORKSPACE-FILES-INVENTORY.md；v0.46.0（versionCode 47）已发布：workflow run `50423666730` 成功；latest manifest 指向 0.46.0（code 47，size 11,383,398）。

### 未做 / 下轮

- 只测一页→二页（250行）；多页连续、加载中、失败、刷新并发、二进制/图片预览未测；其它缺口同 v0.40 审计。

## 2026-12-19 · 第 47 轮 — 右侧边栏「新建终端」v1（v0.47.0）

### 本轮完成

- 参考实测：点击新建终端后 tab `>_ cmd.exe`，Windows banner + prompt；通过 asar/Node 探明 `terminal/list`（数组 value）、`terminal/create {agentId,request:{id,cols,rows}}`、`terminal/attach` WS open；上行 write item `{type:"write",sequence,data,typed:true}`，sequence 是连接内从 1 自增（与 Host sequence 无关；snapshot seq+1 → `Terminal input sequence has a gap`；seq=1 → ack）。
- DshApiClient：rpcResult + terminalList/terminalCreate + DshTerminalInfo。
- 新 DshTerminalClient（OkHttp attach WS、snapshot/output/state/ack Channel、writeText sequence 从1、终端纯文本 ANSI scrub）。
- RightSidebarContent：新建终端卡 `terminalOpen=true` → TerminalPanel：cmd tab/plus/关闭/顶部按钮；等宽13/18.5 滚动文本；底部输入框+发送（write command+"\r"）；打开时复用 running terminal，无则 terminalCreate(UUID)；离开关闭 attach。
- 真机：`ws open terminal=e968...`；显示 Windows banner/prompt；输入 echo v47android 发送 → log write seq=1 chars=16、ack seq1、output seq19/20；Node snapshot 确认命令执行。多次 echo 验证。截图 `chat-v47-terminal.png`。
- 新 doc `RIGHT-SIDEBAR-TERMINAL.md`；单测 23 条过；v0.47.0（versionCode 48）已发布：workflow run `50425545547` 成功；latest manifest 指向 0.47.0（code 48，size 11,399,782）。

### 未做 / 已知问题

- **实时输出显示不稳**：日志显示 output 入 displayText，但截图往往只有命令+prompt，最新输出需关标签重开（snapshot）才出现；snapshotFlow 自动滚动仍没解决（后续诊断）。
- 纯文本不是 xterm：DSR/色彩光标/宽字符/键盘事件未处理；无多终端/新标签/关闭/resize/rename；新建终端实际复用已有 running；terminal/watch、close、状态流未接。

## 2026-12-19 · 第 48 轮 — 修复终端发送后最新输出不可见（v0.48.0）

### 本轮完成

- 复核：snapshotFlow 自动滚动后，发送 v47final 的输出仍未出现在截图；但重开标签的新 attach snapshot 含输出。确认是实时追加后的滚动/布局更新问题。
- 采用“快照式刷新”修复：TerminalPanel 增 attachEpoch；发送按钮 writeText 成功后 `delay(800); attachEpoch += 1`，LaunchedEffect(scopeId,connection,attachEpoch) 重建 attach WS（旧连接 finally close），新 snapshot 重置 raw 并重绘。
- 真机：发送 echo v48check → log write seq=1、ack=1、output39/40 → 800ms 后第二次 ws open → uiautomator v48check 出现 **2 次**（回显+输出）尾部 prompt；截图 `chat-v48-terminal.png`。23 单测 + assembleDebug 通过。
- 更新 RIGHT-SIDEBAR-TERMINAL.md；v0.48.0（versionCode 49）已发布：workflow run `50426203805` 成功；latest manifest 指向 0.48.0（code 49，size 11,399,782）。

### 未做 / 限制

- 固定 800ms 后 reconnect 不是命令完成信号：长命令 800ms 后才输出仍会被漏；短暂多一次 attach。xterm/DSR/宽字符/多终端等同 v0.47 文档。

## 2026-12-19 · 第 49 轮 — 侧栏会话搜索接 session/search（v0.49.0）

### 本轮完成

- 从 session-controller schema 得到 `session/search {request:{query}}` → `items[{sessionId,snippet}],hasMore`；新增 DshApiClient.sessionSearch + DshSessionSearchHit/Result。
- SidebarDrawer 接收 connection；LaunchedEffect(searchOpen,query,connection) 250ms debounce → search；hits 合并本地标题过滤（不丢原本地过滤）。SessionRow 支持 optional snippet（命中行 46 高，title14/20 + snippet11/16）。
- 真机：搜索 `wstest` → Host 返回 `gateway/internal: session search failed: ... session-query index with openAt "never"` → 侧栏提示「内容搜索不可用，仅按标题筛选」；搜 `dsh` 隐藏键盘后仍显示未标题匹配 `用安卓原生复刻 dsh 手机端`，截图 `chat-v49-sidebar-search.png`。23 单测 + build 过。
- 新文档 `SESSION-SEARCH.md`；v0.49.0（versionCode 50）已发布：workflow run `50427059939` 成功；latest manifest 指向 0.49.0（code 50，size 11,399,782）。

### 未做 / 未验证

- 该 Host 禁用了内容索引，snippet 渲染未真实验证；hasMore 未翻页；wstest 无本地命中时空白无空态；搜索 loading/error 非列表内状态。

## 2026-12-19 · 第 50 轮 — 会话重命名 v1（v0.50.0）

### 本轮完成

- 接入 `session/rename {request:{sessionId,title}}` → accepted title；新增 DshApiClient.sessionRename。
- SidebarDrawer：SessionRow 省略号从装饰变为可点击 → 打开 300 宽圆角 Dialog：标题、预填当前标题 BasicTextField、取消/保存、busy/错误提示、空标题禁用保存。
- ChatScreen 传 suspend lambda：rename 成功 log `session/rename ok` 并更新 ui.sessions.title + 当前 ui.title。
- 真机：点首条 ellipsis → dialog 原标题 → 末尾追加 ` V50` → 隐藏键盘 → 保存 → 侧栏标题变 `… V50`；log success；截图 `chat-v50-rename.png`；随后同 API 还原原标题成功（seq665）。23 单测 + build 过。
- 新文档 `SESSION-RENAME.md`；v0.50.0（versionCode 51）已发布：workflow run `50427802285` 成功；latest manifest 指向 0.50.0（code 51，size 11,416,166）。

### 未做 / 限制

- 省略号直接开重命名 dialog（无菜单）、其它会话操作未做；无长度校验、无 seq 冲突处理、无重新拉 session/list；网页入口视觉未对照。

## 2026-12-19 · 第 51 轮 — 通用设置真实读写 v1（v0.51.0）

### 本轮完成

- 探明 `settings/describe`（33 namespaces）与 `settings/update {ns,patch}`；新增 DshApiClient.settingsDescribe/settingsUpdate + DshSettingsNamespace。
- SettingsContent 接收 connection；进入时 describe 校正 3 个开关：上传日志↔session-log-deepseek.enabled、新版文件预览↔ui-sidebar-documentpreview.newFilePreview、个性化推荐↔action-cards.enabled（语义映射）。
- toggleSwitch 对映射项 optimistic 更新→settingsUpdate→成功 log；失败回滚并在通用标题下显示 error；未映射仍本地。
- 真机：进设置 log `settings/describe ok: namespaces=33`；滚动到「在使用官方模型 API 时上传 Session Log」点 switch：log `settings/update ok: session-log-deepseek.enabled=false`，再点 true；直接 API describe 读到 value/user enabled:true 已恢复。截图 `chat-v51-settings-toggle.png`。
- 新文档 `SETTINGS-ACTIONS.md`；23 单测 + build；v0.51.0（versionCode 52）已发布：workflow run `50428457080` 成功；latest manifest 指向 0.51.0（code 52，size 11,416,166）。

### 未做 / 限制

- 只有 3 个开关接真 API；外观/字号/下拉/API Key/模型增删/快捷键等仍未做；未传 expectedRevision、无冲突处理、成功后不重 describe；action-cards 映射为推测。

## 2026-12-19 · 第 52 轮 — 模型 tab 保存 DeepSeek 官方 API 密钥（v0.52.0）

### 本轮完成

- 探明 credentials/describe {refs:["DEEPSEEK_OFFICIAL_API_KEY"]}、credentials/set {ref,value}、credentials/unset；ref 来自 deriveKeyRef(deepseek-official)。
- DshApiClient：credentialsDescribe→Map<String,DshCredentialInfo>、credentialsSet、credentialsUnset。
- ModelsSettingsTab(connection)：进入 describe 取 configured；保存调 credentials/set（成功清空字段、configured=true、notice API 密钥已保存，log 只记 ref）；取消清空；失败提示；警告仅 configured=false 且 input 空时显示。
- 真机：模型 tab log configured=false → 输入 dummy key → 保存 log `credentials/set ok` → UI「API 密钥已保存」→ API describe configured=true/source=file/masked/writable；截图 `chat-v52-apikey.png`；随后 credentials/unset 还原 configured=false。
- 更新 SETTINGS-ACTIONS.md；23 单测 + build；v0.52.0（versionCode 53）已发布：workflow run `50429458946` 成功；latest manifest 指向 0.52.0（code 53，size 11,416,166）。

### 未做 / 限制

- 仅官方 DeepSeek ref；保存后不刷新 models/catalog/模型列表/ChatScreen.modelCatalog；未用真实 key 验证模型可用；unset 无 UI；API key field 无 show/hide。

## 2026-12-19 · 第 53 轮 — 保存密钥后回聊天刷新模型目录（v0.53.0）

### 本轮完成

- ChatScreen 增 `LaunchedEffect(connection, ui.screen)`：仅 AppScreen.Chat 时调 modelsCatalog 更新 modelCatalog/availableModels；成功 log `models/catalog refresh ok: N models`，失败 warning。
- 真机：启动 log refresh ok 0 models（另有旧连接 effect 的 `models/catalog ok: 0 models`）；进 Settings 后按 back 回 Chat 再出现 refresh ok；当前 host 无有效 key，仍 0 模型。
- 更新 SETTINGS-ACTIONS.md；23 单测 + build；v0.53.0（versionCode 54）已发布：首次 run 50430142188 因 Gradle wrapper 下载 10s 超时失败，rerun 后成功；latest manifest 指向 0.53.0（code 54，size 11,416,166）。

### 未做 / 未验证

- 有效 key 保存后 models/catalog groups 非空、模型菜单切换未验证；模型目录相关 UI 仍空态；两条模型加载并存（无害重复一次）。

## 2026-12-19 · 第 54 轮 — 通用设置下拉选项接 settings/update（v0.54.0）

### 本轮完成

- 解析 settings-describe schema 的枚举：ui-chat transcriptView/collapseTiming/foldedReplies/performanceUsage、ui-conversation busyEnter。
- 新增 REMOTE_OPTIONS；SettingsContent optionValues 从 describe 回填；PreferenceRow 支持 options/onOptionSelect，SettingsDropdown 可点击开 Material3 DropdownMenu；changeOption optimistic→settingsUpdate→成功 log/失败回滚+remoteNotice。
- 映射 5 个下拉：工作步骤展示、工作步骤收起时机、收起后显示的回复、性能与用量、繁忙时的发送行为；中文选项标签除当前默认外为语义命名未对照网页。
- 真机：性能与用量 详细→打开菜单→简洁 → log `settings/update ok: ui-chat.performanceUsage=compact` UI 变简洁；再选详细 → log detailed 恢复；截图 `chat-v54-settings-options.png`。23 单测 + build。
- 更新 SETTINGS-ACTIONS.md；v0.54.0（versionCode 55）已发布：workflow run `50430828725` 成功；latest manifest 指向 0.54.0（code 55，size 11,432,550）。

### 未做 / 限制

- 会话默认权限仍静态；这些选项只写入 DSH settings，本 App 的聊天 UI 行为未据其改变（仅读回显示）；无异常/超时真实测试。

## 2026-12-19 · 第 55 轮 — 外观 preference 与字号 fontSize 接 ui-theme（v0.55.0）

### 本轮完成

- settings/describe 的 ui-theme 回填 appearance/fontSize；外观选择浅色/深色/跟随系统→light/dark/system，settingsUpdate 保存；字号步进可点（10..22），显示动态数字；成功 log/失败回滚+remoteNotice。
- 真机：浅色 → log ui-theme.preference=light（截图 chat-v55-theme-light.png，界面仍深色）；恢复跟随系统=system；字号 14→点+→15→点-→14 两次 log 确认。23 单测 + build。
- 更新 SETTINGS-ACTIONS.md；v0.55.0（versionCode 56）已发布：workflow run `50431388830` 成功；latest manifest 指向 0.55.0（code 56，size 11,432,550）。

### 未做 / 限制

- **仅读写/显示偏好，未真正切换 App 主题和聊天字号**；语言、code/terminal 字号、字体族、更多字体设置未接。

## 2026-12-19 · 第 56 轮 — API 密钥已配置指示与移除（v0.56.0）

### 本轮完成

- ProviderCard configured=true 显示 accent「已配置 API 密钥」+ error「移除」按钮；点击 credentialsUnset → 成功 configured=false、notice 已移除保存的 API 密钥、log credentials/unset ok；失败提示。
- 真机：模型 tab dummy key 保存 → log credentials/set ok → UI 同时见已保存/已配置/移除；点移除 → log credentials/unset ok → 警告「未检测到环境变量…」重现 + notice；credentials/describe configured=false 恢复。23 单测 + build。
- 更新 SETTINGS-ACTIONS.md；v0.56.0（versionCode 57）已发布：workflow run `50432104017` 成功；latest manifest 指向 0.56.0（code 57，size 11,432,550）。

### 未做 / 限制

- 只支持官方 DeepSeek ref；无 key show/hide；其它 provider 密钥未做；模型目录非空仍未验证。

## 2026-12-19 · 第 57 轮 — 轨迹行详情弹层 v1（v0.57.0）

### 本轮完成

- TrajectoryEntry 加 detail 字段：reasoning detail=全文；tool detail=工具名/Call ID/pretty arguments/完整 result（摘要仍只160字）。
- TrajectoryRow 整行 clickable → TrajectoryDetailDialog（Dialog，max 560dp，bgLayer1，radius18，关闭按钮，verticalScroll；工具与推理标题/icon/字号区分）。
- 真机：轨迹 tab → 点 pwsh 行 → dialog 含「工具调用详情」「工具：pwsh」「Call ID：call_01_…」「参数：」等；截图 `chat-v57-trajectory-detail.png`；点关闭 dialog 消失。23 单测 + build。
- 新文档 TRAJECTORY-DETAIL.md；v0.57.0（versionCode 58）已发布：workflow run `50432748370` 成功；latest manifest 指向 0.57.0（code 58，size 11,432,550）。

### 未做 / 限制

- 详情 dialog 是自定义，未对照网页视觉；无复制按钮；reasoning 详情未单独真机验证；图表/筛选 dropdown 仍未做。

## 2026-12-19 · 第 58 轮 — 轨迹详情复制（v0.58.0）

### 本轮完成

- TrajectoryDetailDialog 标题行加「复制」按钮（LocalClipboardManager + AnnotatedString(entry.detail)）；点击变 accent「已复制」。
- 真机轨迹 tab → pwsh 行 → dialog 显示复制 bounds [795,489][870,543] → 点后 uiautomator「已复制」；截图 chat-v58-trajectory-copy.png。23 单测 + build。
- 更新 TRAJECTORY-DETAIL.md；v0.58.0（versionCode 59）已发布：workflow run `50433227883` 成功；latest manifest 指向 0.58.0（code 59，size 11,432,550）。

### 未做 / 限制

- 未读回系统剪贴板逐字比对；无单独复制 Call ID/参数按钮；轨迹图表/筛选项仍未做。

## 2026-12-19 · 第 59 轮 — Home 首屏发送创建真实新会话（v0.59.0）

### 本轮完成

- 修 Home HeroComposer 只本地 submit 的问题：ChatScreen 新增 sendFromHome lambda，HomeContent/HeroComposer 可选 onSendDraft。
- 流程：create session(cwd)→log→list→openChat 选新会话/清 timeline/historyRecords→sendingSessionId=created→sessionPrompt(text)→refreshToken++→同款 quiet 轮询；失败恢复 draft，创建期间防重。
- 真机：右栏→更多工具→创建你的插件→Home draft「帮我创建一个 DSH 插件」→点发送 → log session/create ok (778fe...) + session/prompt ok → 进入 Chat 新会话，标题同 prompt，User 气泡，真实错误 no API key，stats 1轮1步；截图 chat-v59-home-send.png。23 单测 + build。
- 新文档 HOME-SEND.md；v0.59.0（versionCode 60）已发布：workflow run `50433780371` 成功；latest manifest 指向 0.59.0（code 60，size 11,432,550）。

### 未做 / 限制

- host 无 API key，成功回答仍未验；不检查 selectedModel；cwd 仅用现有会话/默认；失败恢复草稿策略。

## 2026-12-19 · 第 60 轮 — 终端按输出空闲刷新快照（v0.60.0）

### 本轮完成

- TerminalPanel 增 terminalActivity/sendToken；每次 attach value +1 活动计数；write 后启动 150ms 轮询 watcher，在 elapsed≥300 且 quiet≥600ms 或 8s 上限时 attachEpoch++（新 attach snapshot 刷新），log idle snapshot refresh token=N after Nms；新发送使旧 watcher 作废。
- 真机：echo v60idle → write seq1 → ack → log idle snapshot refresh token=1 after 750ms → 第二次 ws open → uiautomator v60idle 两次（回显+输出）尾部 prompt；截图 chat-v60-terminal-idle.png。23 单测 + build。
- 更新 RIGHT-SIDEBAR-TERMINAL.md；v0.60.0（versionCode 61）已发布：workflow run `50434298053` 成功；latest manifest 指向 0.60.0（code 61，size 11,432,550）。

### 未做 / 限制

- 空闲窗口/8s 仍是启发式不是完成信号；仍 ANSI 纯文本无 DSR/宽字符/多终端/关闭 resize。

## 2026-12-19 · 第 61 轮 — 终端标签关闭调用 terminal/close（v0.61.0）

### 本轮完成

- DshApiClient.terminalClose(agentId,id) withContext(IO)（首版漏 IO 导致 NetworkOnMainThreadException，已修）。
- TerminalPanel 记 terminalId；标签 X → async terminalClose → 成功 log / 失败 warning → onCloseTab 回开始页。
- 真机：打开 e968 → 点击关闭终端标签 → log `terminal/close ok: e968…` → 回开始；再点新建终端 → ws open terminal=55d446b0…（另一个 running），说明已关闭 id 不再被复用。23 单测 + build。
- 更新 RIGHT-SIDEBAR-TERMINAL.md；v0.61.0（versionCode 62）已发布：workflow run `50434806938` 成功；latest manifest 指向 0.61.0（code 62，size 11,432,550）。

### 未做 / 限制

- plus 新标签、多终端切换、terminal/watch、关闭确认/错误 UI 未做；关闭 kill 不可撤销。

## 2026-12-19 · 第 62 轮 — 「新建终端」总是创建新终端（v0.62.0）

### 本轮完成

- TerminalPanel 首次进入（terminalId==null）调用 terminalCreate(UUID) 并 title；后续 idle attachEpoch 只复用当前 terminalId，不再 terminalList 选 running。
- 真机：55d4 仍 running 时点新建终端 → ws open 新 d16ab70e…（非 55d4），出现 Windows banner；echo v62new → idle refresh 750ms → 再 ws open 同 d16a → v62new 两次。截图 chat-v62-new-terminal.png。23 单测 + build。
- 更新 RIGHT-SIDEBAR-TERMINAL.md；v0.62.0（versionCode 63）已发布：workflow run `50435443722` 成功；latest manifest 指向 0.62.0（code 63，size 11,432,550）。

### 未做 / 限制

- plus 新标签、多终端切换未做；旧 running terminal 不自动清理（需手动关闭）；关闭 kill 不可撤销。

## 2026-12-19 · 第 63 轮 — 终端 IME Send + scrub 单测（v0.63.0）

### 本轮完成

- 终端发送逻辑抽为 sendTerminalCommand；底部 BasicTextField 加 ImeAction.Send + KeyboardActions(onSend) 和按钮复用；行为不变。
- 真机点输入框输入 echo v63ime → 直接按 Enter → log write seq1/写12、idle refresh 750ms → v63ime 两次；截图 chat-v63-terminal-ime.png。
- 新增 DshTerminalTextTest 3 条（CSI/OSC/DSR/BEL/CRLF scrub），总单测 23→26 全过；build 通过。
- 更新 RIGHT-SIDEBAR-TERMINAL.md；v0.63.0（versionCode 64）已发布：workflow run `50436149382` 成功；latest manifest 指向 0.63.0（code 64，size 11,432,550）。

### 未做 / 限制

- 反斜杠/中文输入/粘贴/方向键/Backspace 的 xterm 键盘映射未做；scrub 未处理光标移动/宽字符；其它同前。

## 2026-12-19 · 第 64 轮 — 下载 Session 日志 JSON 导出（v0.64.0）

### 本轮完成

- ChatMoreMenu 的「下载 Session 日志」不再只是 onDismiss：IO 协程写 JSON {sessionId,title,exportedAt,records[{seq,time,type,data}]} 到 app external files/Download，Toast 成功/失败，log DshExport。
- 真机：更多操作 → 下载 Session 日志 → 1.5s 后文件 1,835,975 bytes；Node JSON.parse 验证 records=666、首 permission/preset、末 session/title；截图 chat-v64-export.png。26 单测 + build。
- 新文档 SESSION-LOG-EXPORT.md；v0.64.0（versionCode 65）已发布：workflow run `50436781982` 成功；latest manifest 指向 0.64.0（code 65，size 11,448,934）。

### 未做 / 限制

- 仅 app-specific Download，无公共 Downloads/分享；自定义 JSON 非同官方格式；只导出已加载 historyRecords（最多20页可能不全）；无压缩/附件。

## 2026-12-19 · 第 65 轮 — v0.65 真机录屏冒烟（v0.65.0）

### 本轮完成

- 录制 `v0.65-smoke.mp4`（45s，3,196,331 bytes）+ 尾帧 `chat-v65-smoke-final.png`。
- 录制流程：Chat 历史滑动 → 轨迹 tab → 点 pwsh 行开详情 → 关闭回对话 → 右栏工作区文件列表 → 返回 → 新建终端 → 输入 echo v65smoke IME Enter → 输出两次/空闲刷新750ms。
- 新文档 SMOKE-v0.65.md（明确不覆盖设置/全部页面）。26 单测 + build；无功能代码变更；v0.65.0（versionCode 66）已发布：workflow run `50437458252` 成功；latest manifest 指向 0.65.0（code 66，size 11,448,934）。

### 未做 / 限制

- 录制末尾设置的 tap 未进入（键盘 Back 先收键盘），视频不含设置/文件预览演示；host 无 key 无成功回答。

## 2026-12-19 · 第 66 轮 — ui-theme.fontSize 真正作用于 Chat 字号（v0.66.0）

### 本轮完成

- ChatScreen 加 chatFontSize；connection/ui.screen effect 在 Chat 时 settingsDescribe 读 ui-theme.fontSize，log DshTheme chat font size。
- root 外包 CompositionLocalProvider(LocalDensity fontScale = base * fontSize/14 仅 screen==Chat)；Chat 屏文本缩放。
- 真机：启动字体14 → 设置涨两次 log 15、16 → 返回 Chat log chat font size=16，uiautomator tab bounds 59→53/140→146 变大；截图 chat-v66-font16.png；随后 API 还原 fontSize=14。26 单测 + build。
- 更新 SETTINGS-ACTIONS.md；v0.66.0（versionCode 67）已发布：workflow run `50438077110` 成功；latest manifest 指向 0.66.0（code 67，size 11,448,934）。

### 未做 / 限制

- appearance light/dark 仍未实际切色；字号缩放 Chat 全部（含 header/composer）不严格仅正文；codeFontSize/terminalFontSize 未接。

## 2026-12-19 · 第 67 轮 — Home 模式选择映射真实 agentPreset（v0.67.0）

### 本轮完成

- agentPresetIdFor：标准/聊天/PTC/极简/创造 → standard/chat/ptc/minimal/cordis。
- sendFromHome 与侧栏 newChat 的 sessionCreate 传 agentPreset=当前 selectedMode；日志记录 preset 及 listSessions 后 persisted agentPreset。
- 真机：Home 选「聊天模式」→发送 → log create ok preset=chat → persisted=chat；prompt accepted 后 no API key 错误。26 单测 + build。
- 更新 HOME-SEND.md；v0.67.0（versionCode 68）已发布：首次 run 50438697003 因 Maven Central 429 依赖请求限流失败，rerun 后成功；latest manifest 指向 0.67.0（code 68，size 11,448,934）。

### 未做 / 限制

- 仅映射 5 个已知 label，未知 fallback standard；不支持自定义预设；selectedMode 只内存不持久化。

## 2026-12-19 · 第 68 轮 — 真实明暗主题 v1（v0.68.0）

### 本轮完成

- 从 design-platform.css 解析浅/深 alias tokens；DshColors 改动态 getter（lightMode state）并补 selectedControl/sidebarBackground/newSessionFill/switchThumb；DshThemePreference 状态 + DshTheme 组合 isSystemInDarkTheme/pref → 动态 darkColorScheme。
- SettingsContent/ChatScreen 的 ui-theme describe 与 selectAppearance 同步 DshThemePreference（失败回滚）；替换主要屏幕固定 surface/border/button ink/switch 颜色为语义 token。
- 真机：设置点浅色 → log preference=light；设置页白底/选中浅灰/深字，截图 chat-v68-light-settings.png；返回 Chat 白底、浅蓝用户气泡、红错误、蓝发送按钮，截图 chat-v68-light-chat.png。API 恢复 preference=system 并重启回深色。26 单测 + build。
- 新文档 THEME.md；v0.68.0（versionCode 69）已发布：workflow run `50439799251` 成功；latest manifest 指向 0.68.0（code 69，size 11,448,934）。

### 未做 / 限制

- 浅色只覆盖主要 set；部分插画/图标/徽标/warning/静态 alpha 仍深色采样，未全量对照网页浅色；codeFontSize/terminalFontSize/字体族未接。

## 2026-12-19 · 第 69 轮 — 浅色主题多页面真机走查（v0.69.0）

### 本轮完成

- host 置 light → 重开 app → 截图浅色左侧栏（浅灰底/深字/浅灰选中/浅蓝新会话/scrim）与浅色右侧边栏开始页（白卡灰边、图标清晰）；设置+Chat 沿用 v0.68 截图。
- 走查结果：这几屏未见阻断性残留或跑版；settings/update preference=system 后重启回深色。26 单测 + build；无功能代码变更。
- 追加 THEME.md；v0.69.0（versionCode 70）已发布：workflow run `50440236802` 成功；latest manifest 指向 0.69.0（code 70，size 11,448,934）。

### 未做 / 限制

- 浅色 file browser / terminal / plugins / automation / trajectory detail dialog 未逐屏截图走查；其它浅色固定色风险仍同 v0.68。

## 2026-12-19 · 第 70 轮 — 浅色主题下一批页面真机走查（v0.70.0）

### 本轮完成

- 置 light 重开 app，逐屏截图：轨迹详情 dialog、插件页、自动化页、工作区文件浏览器、新建终端（等 snapshot 后）。
- 结果：详情白底深字清晰；插件/自动化白底深字、开关与按钮可读；文件列表正常；终端白底深字。未见阻断性对比度/跑版；自动化插画仍深灰可接受。截图 chat-v70-light-* 共5张。
- 之后 preference=system，重启回深色。26 单测 + build；无代码变更。追加 THEME.md；v0.70.0（versionCode 71）已发布：workflow run `50440899697` 成功；latest manifest 指向 0.70.0（code 71，size 11,448,934）。

### 未做 / 限制

- 未逐屏检查浅色文件文本预览/搜索、terminal 长内容、其余设置 tab、菜单/dialog；静态深色图标等残余风险仍在。

## 2026-12-19 · 第 71 轮 — Chat 更多菜单创建分支会话（v0.71.0）

### 本轮完成

- DshApiClient.sessionFork → session/fork {request:{sessionId}} → 新 sessionId。
- ChatMoreMenu 加「创建分支会话」行（高度191→225dp），ChatScreen 传 onForkSession：关闭菜单 → Toast/失败；成功 log、Toast、ui.selectSession(newId) 触发历史/WS 重新加载。
- 真机：73391 → fork 到 f32ae7b8…；projection turns8 steps70；page records667（源666 + fork边界）；成功切换并重载。截图 chat-v71-fork-menu.png；26单测 + build。
- 新文档 SESSION-FORK.md；v0.71.0（versionCode 72）已发布：workflow run `50441452702` 成功；latest manifest 指向 0.71.0（code 72，size 11,448,934）。

### 未做 / 限制

- sessions 列表不立刻追加（下次开侧栏刷新）；无确认/loading/防连点，发送中 fork 未取消 sending；只支持最新完整轮边界，无 atSeq/标题分支标记。

## 2026-12-19 · 第 72 轮 — fork 后立即刷新列表与清理旧流状态（v0.72.0）

### 本轮完成

- fork 成功追加 listSessions → ui.selectSession(newId).copy(sessions=latest)（失败不影响导航，fail-soft）；log fork list refresh ok N。
- 清 sendingSessionId（若等于源）与 streamingText；分支行换 DshIcons.branchOutlineRegular。
- 真机：f32ae7b8 → 再次 fork 2c6bc2d8…；紧接着 log list refresh ok 16 sessions。26 单测 + build。
- 追加 SESSION-FORK.md；v0.72.0（versionCode 73）已发布：workflow run `50441931839` 成功；latest manifest 指向 0.72.0（code 73，size 11,448,934）。

### 未做 / 限制

- 仍无确认/loading/防连点/自定义 atSeq；fork 仍复制源标题，无分支 UI 标记。

## 2026-12-19 · 第 73 轮 — 启动恢复上次选中会话（v0.73.0）

### 本轮完成

- SharedPreferences dsh_ui_prefs 的 last_session_id 在 selectedSessionId 变化时保存；session/list 首次加载选择顺序改为 existing ui selection → saved（仍存在）→ title 匹配 → 非空标题 → 第一个；log restoredLast。
- 真机：侧栏选 smoke（6322cb72…），prefs 写入该 id；force-stop/start 后 log restoredLast=true，投影 turns1 steps1，标题 smoke（非默认标题）。26 单测 + build。
- 新文档 SESSION-RESTORE.md；v0.73.0（versionCode 74）已发布：workflow run `50442500338` 成功；latest manifest 指向 0.73.0（code 74，size 11,448,934）。

### 未做 / 限制

- 只恢复 sessionId；不记滚动位置/草稿/右栏 tab；无效 id 回退 title fallback；无清理；本地 prefs 非 host 持久化。

## 2026-12-19 · 第 74 轮 — Home 模式选择本地持久化（v0.74.0）

### 本轮完成

- dsh_ui_prefs 新 key selected_mode；modeRestored 门控：启动读 saved → ui.copy(selectedMode=saved) → 再允许写回，避免默认标准模式覆盖。
- 真机：Home 选极简模式 → prefs selected_mode=极简模式；重启再次进 Home uiautomator 显示极简模式；随后手动切回标准模式确认 prefs 为 标准模式。26 单测 + build。
- 追加 HOME-SEND.md；v0.74.0（versionCode 75）已发布：workflow run `50443037236` 成功；latest manifest 指向 0.74.0（code 75，size 11,448,934）。

### 未做 / 限制

- 只本地 label（仍仅映射5个已知 id）；不跨设备；草稿和其它 Home 状态未持久化。

## 2026-12-19 · 第 75 轮 — Chat 更多菜单复制反馈（v0.75.0）

### 本轮完成

- 「复制会话为 Markdown」→ clipboard setText + log chars + Toast「已复制会话 Markdown」；「复制 Session ID」→ log len + Toast。
- 真机：更多操作点 Markdown → DshClipboard chars=251；再开菜单点 Session ID → len=44；截图 chat-v75-copy-toast.png。26 单测 + build。
- 新文档 CHAT-COPY-FEEDBACK.md；v0.75.0（versionCode 76）已发布：workflow run `50443518274` 成功；latest manifest 指向 0.75.0（code 76，size 11,448,934）。

### 未做 / 限制

- 仅 Toast/log；未读回系统剪贴板逐字验证；无复制失败处理。

## 2026-12-19 · 第 76 轮 — WS 重连指数退避 + 单测（v0.76.0）

### 本轮完成

- ChatScreen WS reconnect loop：any frame reset attempt；stream ended attempt+1(cap6) → realtimeReconnectDelayMs 2/4/8/16/30/30s；log 新格式；正常启动 ws open 验证。
- 抽 helper 到 DshRealtime.kt；新增 DshRealtimeBackoffTest 2条，总单测26→28全过；build。
- 尝试断网：adb reverse remove 后既有 WS 未断（无 stream ended），恢复后正常，故退避分支仅单测覆盖。追加 BACKEND-REALTIME.md；v0.76.0（versionCode 77）已发布：workflow run `50444183263` 成功；latest manifest 指向 0.76.0（code 77，size 11,448,934）。

### 未做 / 限制

- 未实测真实失败重连/指数等待日志；无离线 health；其余 WS 缺口（snapshot/重放等）同前。

## 2026-12-19 · 第 77 轮 — Home 顶部右侧边栏按钮接通（v0.77.0）

### 本轮完成

- HomeContent 右上「打开右侧边栏」从 clickable{} 改为 `onStateChange(state.openRightSidebar())`，与 ChatHeader 入口一致。
- 真机：Home 右上节点 [1068,51][1116,99] 点击 → 右侧边栏开始页（工作区文件/新建终端/更多工具）文本出现。28 单测 + build。
- 新文档 HOME-RIGHT-SIDEBAR.md；v0.77.0（versionCode 78）已发布：workflow run `50444734338` 成功；latest manifest 指向 0.77.0（code 78，size 11,448,934）。

### 未做 / 限制

- Home 的「添加工作区…」、Composer 左下「添加文件或调用指令」等 no-op 仍在；仅接通右按钮。

## 2026-12-19 · 第 78 轮 — 右栏文件/终端「新建标签页」+ 按钮（v0.78.0）

### 本轮完成

- WorkspaceFilesPanel/TerminalPanel 增 onNewTab；right-sidebar 两处 plus 从 clickable{} 改为回 start（browserOpen=false/terminalOpen=false）。
- 真机：文件 plus [300,33][348,81] → start；终端 plus [390,33][438,81] → start。28 单测 + build。
- 新文档 RIGHT-SIDEBAR-NEW-TAB.md；v0.78.0（versionCode 79）已发布：workflow run `50445311780` 成功；latest manifest 指向 0.78.0（code 79，size 11,448,934）。

### 未做 / 限制

- 实际不是多标签栈；只回 start；当前文件路径/终端 tab 未保留；old terminal 需 X close 才 kill。

## 2026-12-19 · 第 79 轮 — Composer ＋ 插入 @ v1（v0.79.0）

### 本轮完成

- Home HeroComposer plus → state.withDraft(draft+"@")；Chat Composer 新增 onAttachClick 并贯穿 InputBar/ComposerCard，ChatScreen 传 draft+"@"。
- 真机：Chat 底部「添加文件或调用指令」[96,2346][144,2394] → tap → EditText text=`@`；force-stop 清草稿。28 单测 + build。
- 新文档 COMPOSER-ATTACH-BUTTON.md；v0.79.0（versionCode 80）已发布：workflow run `50445860914` 成功；latest manifest 指向 0.79.0（code 80，size 11,448,934）。

### 未做 / 限制

- 仅插入@提示，无 mention 自动完成/文件选择/附件 picker/候选菜单/附件 chip；Home 仅编译未单独真机点击。

## 2026-12-19 · 第 80 轮 — v0.80 里程碑状态盘点（v0.80.0）

### 本轮完成

- 新增 docs/STATUS-80.md：汇总工程/发布、已完成功能、主要剩余缺口（诚实清单）。README 加链接。
- 尝试 `settings/openSettingsDocument` 探针：host 打开了 Notepad（新建 文本文档 (2).txt），RPC 未在30s内返回（open 后疑似等待编辑器接受），关闭该 Notepad 后 eval 仍挂起 → 已 kill job；**未集成**设置页「打开配置文件」仍是占位。当时未留 notepad 进程。
- 28 单测 + build 未变；v0.80.0（versionCode 81）已发布：workflow run `50446490427` 成功；latest manifest 指向 0.80.0（code 81，size 11,448,934）。

### 未做 / 限制

- 同上 STATUS-80 诚实清单；openSettingsDocument 未集成且行为需进一步验证。

## 2026-12-19 · 第 81 轮 — 模型菜单设置 fallback + sessionSelectModel IO 修复（v0.81.0）

### 本轮完成

- Chat 屏 settingsDescribe 成功且 modelCatalog 为空时读 llm-deepseek.models（deepseek-flash→DeepSeek-V4.1-Flash、deepseek-v4-pro→DeepSeek-V4-Pro）填 fallback availableModels；修复初始/models refresh 的空 catalog 结果覆盖 fallback 竞态。
- 修复 DshApiClient.sessionSelectModel 缺 withContext(IO)：真机选择曾抛 NetworkOnMainThreadException；改 IO 后请求被 host session/model-unavailable 拒绝。
- 加 modelsFallback 保护：点击 fallback 模型仅 Toast「请先配置 API 密钥后再选择模型」+ log，不发 selectModel；原有效 catalog 路径不变。
- 真机：启动 log fallback 2 models；菜单显示两模型；点击 Flash blocked log，仍「请选择模型」。截图 chat-v81-model-available-hint.png；28 单测 + build。
- 新文档 MODEL-MENU-FALLBACK.md；v0.81.0（versionCode 82）已发布：workflow run `50447269147` 成功；latest manifest 指向 0.81.0（code 82，size 11,448,934）。

### 未做 / 限制

- fallback 仅设置里的模型清单非可路由；无 key 不能选；无 Toast 跳转模型设置；有效 key 后的真实 session/selectModel 成功仍未验证。

## 2026-12-19 · 第 82 轮 — 模型选择失败反馈（v0.82.0）

### 本轮完成

- session/selectModel 的 catch 新增 Toast「模型选择失败：…」截断140字，保留 log，随后 dismissMenus。
- 28 单测 + build；通用失败路径真机未触发（fallback 被前置拦截，host 无有效 catalog）。
- 追加 MODEL-MENU-FALLBACK.md；v0.82.0（versionCode 83）已发布：workflow run `50447721671` 成功；latest manifest 指向 0.82.0（code 83，size 11,448,934）。

### 未做 / 限制

- 错误 Toast 原文可能较长/英文；无重试按钮/跳模型设置入口；成功选择仍未真机验证。

## 2026-12-19 · 第 83 轮 — Chat 手动加载更早消息（v0.83.0）

### 本轮完成

- 增历史分页本地状态 historyHasMore/historyOldestSeq/loadingEarlier；初始 cap 后保留 hasMore；顶部显示「加载更早的消息」，点击按 beforeSeq 取更早页合并去重排序更新 timeline。
- 临时把初始 cap 改 1 来真机触发：73391 首屏 records405 hasMore=true；顶部按钮 [409,264][740,408]；点击 → earlier log records261 total666 hasMore=false，按钮消失；截图 chat-v83-load-earlier.png。验证后恢复 cap20 重 build/install。
- 28 单测 + build；新文档 LOAD-EARLIER.md；v0.83.0（versionCode 84）已发布：workflow run `50448374949` 成功；latest manifest 指向 0.83.0（code 84，size 11,448,934）。

### 未做 / 限制

- 按钮只在 >20 页大会话出现；加载旧页后不保持滚动位置；loading 只有文字；无「全部加载完成」提示。

## 2026-12-19 · 第 84 轮 — 消息复制 Toast/log + v0.83 恢复回归（v0.84.0）

### 本轮完成

- 恢复 cap20 后正常启动随机回归：log `session/page ok: … pages=2 records=666 mapped=20`、restoredLast=true，顶部无加载更早按钮（正常）。
- ChatScreen MetaRow 消息复制按钮加 LocalContext + setText 后 log copied message chars=12 + Toast「已复制消息」；真机首个复制按钮 bounds [987,363][1035,411] 点击验证；截图 chat-v84-message-copy.png。
- 28 单测 + build；追加 CHAT-COPY-FEEDBACK.md；v0.84.0（versionCode 85）已发布：workflow run `50448961424` 成功；latest manifest 指向 0.84.0（code 85，size 11,448,934）。

### 未做 / 限制

- 未读回系统剪贴板逐字验证；只覆盖 MetaRow/user 气泡的复制入口；无复制失败处理。

## 2026-12-19 · 第 85 轮 — 加载更早后保持视口不跳底（v0.85.0）

### 本轮完成

- 增 suppressAutoScrollSize：loadEarlier 得到 earlierTimeline.size 后设置；auto-scroll effect 遇到同 size 跳过；下一次 timeline.size 变化恢复滚底；history load 开头重置 -1。
- 临时 cap1 真机：点击加载更早 log records261 total666 hasMore=false；首屏变成最早「你好…」没有 refreshcheck，证明不自动跳底。恢复 cap20 重 build/install。
- 追加 LOAD-EARLIER.md；28 单测 + build；v0.85.0（versionCode 86）已发布：workflow run `50449464337` 成功；latest manifest 指向 0.85.0（code 86，size 11,448,934）。

### 未做 / 限制

- 不严格保持原视口内容（保持原 offset；新增旧消息出现在上方）；无加载动画。

## 2026-12-19 · 第 86 轮 — Home 工作区选择器接入真实 workspace/follow baseline（v0.86.0）

### 本轮完成

- 新增 DshWorkspaceClient（WS workspace/follow 首 baseline）；ChatScreen 收集 title/path，更新 Home 列表/选择并把缺失的当前值改为 default-workspace。
- HomeContent/HeroWorkspaceRow/WorkspaceMenu 接真实 titles；sendFromHome 与侧栏 newChat 的 cwd 优先 workspacePaths[selectedWorkspace]。
- 真机：log baseline 8 workspaces；Home 显示 default-workspace；选 erp→发送→新 session 2c9e8179…；host session/list 确认 cwd=F:\erp；截图 chat-v86-home-workspace-erp.png。28 单测 + build。
- 新文档 WORKSPACES-REAL.md；v0.86.0（versionCode 87）已发布：首次 run 50450032963 因 Maven Central 429 限流失败，rerun 成功；latest manifest 指向 0.86.0（code 87，size 11,465,318）。

### 未做 / 限制

- 仅首个 baseline，未持续 follow 增量/重连；选择不持久化；添加工作区仍占位；baseline 前显示静态列表；cwd fallback 仍在。

## 2026-12-19 · 第 87 轮 — 所选工作区本地持久化（v0.87.0）

### 本轮完成

- dsh_ui_prefs 新 selected_workspace + workspaceRestored 门控读写，与 baseline 有序配合。
- 真机：首次保存 default-workspace；Home 选 erp→prefs erp；force-stop/start 后 prefs 仍 erp，Home 显示 erp。28 单测 + build。
- 追加 WORKSPACES-REAL.md；v0.87.0（versionCode 88）已发布：workflow run `50450808629` 成功；latest manifest 指向 0.87.0（code 88，size 11,465,318）。

### 未做 / 限制

- 仅本地 title；workspace 删除/改名时回退 default；添加工作区/增量 follow 仍未做。

## 2026-12-19 · 第 88 轮 — Chat 更多菜单「反馈」打开 GitHub Issues（v0.88.0）

### 本轮完成

- 反馈行从 onDismiss 改为 ACTION_VIEW 打开 https://github.com/ctomall/dsh-web-native/issues；成功 log / 失败 Toast；仍 onDismiss。
- 真机：菜单反馈 bounds [702,712][1104,772] → 点击 → log opened feedback page；topResumed Chrome FirstRunActivity；返回回 app。
- 28 单测 + build；新文档 FEEDBACK-ACTION.md；v0.88.0（versionCode 89）已发布：workflow run `50451228654` 成功；latest manifest 指向 0.88.0（code 89，size 11,465,318）。

### 未做 / 限制

- 是本复刻仓库 Issues 非 DSH 官方反馈；Chrome 首次启动向导挡住，未验证 issue 页加载。

## 2026-12-19 · 第 89 轮 — workspace/follow baseline 后真正关闭 WebSocket（v0.89.0）

### 本轮完成

- 修 DshWorkspaceClient：baseline 后从 finish() 改为 close()，真正 socket.close + channel.close + shutdown，避免 host 订阅泄漏。
- 真机启动 log baseline ok 8 workspaces，进程仍在无崩溃；28 单测 + build。
- 追加 WORKSPACES-REAL.md；v0.89.0（versionCode 90）已发布：workflow run `50451627351` 成功；latest manifest 指向 0.89.0（code 90，size 11,465,318）。

### 未做 / 限制

- 仍未做 workspace/follow 增量/重连（一次性 baseline 后断开）。

## 2026-12-19 · 第 90 轮 — v0.90 里程碑状态与剩余清单（v0.90.0）

### 本轮完成

- 新增 docs/STATUS-90.md：汇总 v0.81–v0.89 新增与仍未完成项；README 链接。
- 复跑 28 单测 + assembleDebug 通过；无功能代码变更；v0.90.0（versionCode 91）已发布：workflow run `50452126179` 成功；latest manifest 指向 0.90.0（code 91，size 11,465,318）。

### 未做 / 限制

- 同 STATUS-90 的保持 goal active 清单；整目标未完成。

## 2026-12-19 · 第 91 轮 — README 当前状态刷新到 v0.91（v0.91.0）

### 本轮完成

- README「当前状态」还是 v0.4 阶段旧文案（说聊天 v1/6单测/真实数据未接等）→ 重写为 v0.91.0 当前状态：
  - 摘要已完成功能、设置/主题/工作区/终端/轨迹、发布与版本、28单测；
  - 明确未完成清单并链接 docs/STATUS-90.md、PROGRESS.md；参考环境章节未动。
- README 链接新文档，无功能代码变更；28 单测 + build 已过；v0.91.0（versionCode 92）已发布：首次 run 因 Maven 429 失败，rerun 后成功；latest manifest 指向 0.91.0（code 92，size 11,465,318）。

### 未做 / 限制

- 同 STATUS-90；README 只是摘要，逐项限制仍需看专题文档。

## 2026-12-19 · 第 92 轮 — 公开 release 产物与哈希自洽 QA（v0.92.0）

### 本轮完成

- 跑 28 单测 + assembleDebug 成功；git fetch 后 local==origin/main==ceff682，status 干净。
- 下载公开 latest v0.91.0 APK：11,465,318 bytes；SHA256 5363510e…46fe 与 update.json 完全一致；manifest code92。
- 新文档 QA-92.md。无功能代码改动；v0.92.0（versionCode 93）已发布：workflow run `50453493029` 成功；latest manifest 0.92.0（code 93，size 11,465,318，sha256 b5ac0321…bd7）。

### 未做 / 限制

- 未 clean install 全新设备；未测 release 签名覆盖 debug；非功能完成。

## 2026-12-19 · 第 93 轮 — README 版本/QA 信息同步到 v0.93（v0.93.0）

### 本轮完成

- README 当前状态版本抬头 v0.91→v0.93、versionCode 92→94、发布措辞改 v0.92.0 及以前均已发布；测试 bullet 加 v0.92 QA（公开 APK size/sha 与 update.json 一致）。
- 无功能代码改动；28 单测 + build 此前已过；v0.93.0（versionCode 94）已发布：workflow run `50454013761` 成功；latest manifest 指向 0.93.0（code 94，size 11,465,318）。

### 未做 / 限制

- 同 STATUS-90；本轮仅文档同步。

## 2026-12-19 · 第 94 轮 — 交接文档 HANDOFF-94（v0.94.0）

### 本轮完成

- 新增 docs/HANDOFF-94.md：当前基线/发布流程、环境、验证过的能力、优先未做项、快速回归命令与 PowerShell logcat 注意。
- README 当前状态版本同步 v0.94.0/code95，并链接 HANDOFF-94；28 单测之前已过；无功能代码改动；v0.94.0（versionCode 95）已发布：workflow run `50454500584` 成功；latest manifest 指向 0.94.0（code 95，size 11,465,318）。

### 未做 / 限制

- 同 STATUS-90 清单；交接文档不上替代实测证据。

## 2026-12-19 · 第 95 轮 — 目标要求逐条对照（v0.95.0）

### 本轮完成

- 新增 docs/REQUIREMENTS-95.md：对原目标各项（独立工程/聊天先行/逐屏/1:1/动效/全量功能/截图录屏/一步一版本/GitHub 在线升级/不虚报完成）逐条列状态与证据，结论部分达成整体未完成。
- README 版本同步 v0.95.0/code96 + 链接 REQUIREMENTS-95。
- 28 单测 + build（上轮已验，随后仅文档）；无功能代码改动；v0.95.0（versionCode 96）已发布：workflow run `50454856519` 成功；latest manifest 指向 0.95.0（code 96，size 11,465,318）。

### 未做 / 限制

- 同 REQUIREMENTS-95/STATUS-90；目标仍 active，未调用 update_goal complete。

## 2026-12-19 · 第 96 轮 — 第 96 轮最终状态自检（v0.96.0）

### 本轮完成

- 重新跑 28 单测 + assembleDebug 成功；git fetch 后 local==origin/main=d54c4bf，worktree clean；release workflow v0.95.0 最新 success；latest manifest 0.95.0 code96 size 11,465,318 asset dsh-web-native-v0.95.0.apk。
- README 版本同步 v0.96.0/code97（v0.95.0 及以前已发布）；无功能代码改动。
- v0.96.0（versionCode 97）已发布：workflow run `50455387835` 成功；latest manifest 指向 0.96.0（code 97，size 11,465,318）。

### 未做 / 限制

- 同 REQUIREMENTS-95 的未达成项；目标仍 active。

## 2026-12-19 · 第 97 轮 — 切换会话清 selectedModel 显示（v0.97.0）

### 本轮完成

- ChatUiState.selectSession(changed) 新增 selectedModel=null；同 session 保留。修复切换会话仍显示上一会话所选模型。
- 新增 ChatUiStateTest 1 条（29 全过）；assembleDebug；真机安装启动 pid 正常。
- 新文档 SESSION-MODEL-RESET.md；README 状态同步；v0.97.0（versionCode 98）已发布：workflow run `50455872511` 成功；latest manifest 指向 0.97.0（code 98，size 11,465,318）。

### 未做 / 限制

- 未从 host 读回新会话已选模型（投影无该字段，且 host 无路由）；只清旧显示。

## 2026-12-19 · 第 98 轮 — 发布前只读验收（无新版本）

### 本轮完成

- 重新运行 29 单测 + assembleDebug 成功；git fetch 后 local==origin/main=47cf270e，worktree clean。
- README 相对链接检查 0 missing；最新 release workflow v0.97.0 completed success。
- 本轮只读验收，无功能代码改动，不发新版本；当前 latest 仍 0.97.0/code98/size 11,465,318。

### 未做 / 限制

- 整体目标仍未完成：成功回答/真实 API 路由、全量设置/终端/文件/workspace 增量、完整 1:1 与 UI 自动化等仍在 REQUIREMENTS-95.md 的未完成清单。

## 2026-12-19 · 第 99 轮 — 最终状态快照

- 新增 docs/STATUS-99.md：当前最新 v0.97.0/code98、29 单测、已实现摘要、未完成清单、证据入口；README 链接。无功能代码变动、无新版本。

## 2026-12-19 · 第 101 轮 — 工作区文件搜索 truncated/incomplete 提示（v0.98.0）

### 本轮完成

- 文件搜索 result 增加日志 matches/truncated/incomplete；结果列表顶部在 truncated 或 incomplete 时显示小字提示（截断 / 部分目录未搜索）。
- 真机：搜索 a → log matches=512 truncated=true incomplete=false → uiautomator 文本「结果已截断，请缩小搜索范围」；截图 chat-v101-files-truncated.png。
- 29 单测 + build；新文档 FILE-SEARCH-TRUNCATION.md；README 同步 v0.98.0/code99；v0.98.0（versionCode 99）已发布：workflow run `50461588701` 成功；latest manifest 指向 0.98.0（code 99，size 11,465,318）。

### 未做 / 限制

- 只提示不解决 cap512：无分页/加载更多/过滤；incomplete 分支未真机触发。

## 2026-12-19 · 第 102 轮 — 打开 Home 工作区菜单时刷新 baseline（v0.99.0）

### 本轮完成

- ChatScreen baseline 抓取提为 refreshWorkspaces(conn)；新增 LaunchedEffect(connection, ui.workspaceMenuOpen) 打开菜单时重抓 baseline（启动仍抓一次）。
- 真机：启动 baseline 15:51:28.644；进 Home 点 erp 开菜单后 15:51:37.867 再次 baseline ok。29 单测 + build。
- 追加 WORKSPACES-REAL.md；README v0.99.0/code100；v0.99.0（versionCode 100）已发布：workflow run `50462055128` 成功；latest manifest 指向 0.99.0（code 100，size 11,465,318）。

### 未做 / 限制

- 仍为一次性 baseline 后关闭；无持续 upsert/replace/remove 增量；仅菜单打开时刷新。

## 2026-12-19 · 第 103 轮 — Home「添加工作区…」对话框 v1（v0.100.0）

### 本轮完成

- DshApiClient.workspaceCreate(path)（workspace/create request.path → title）；WorkspaceMenu 的「添加工作区…」改为 onAddWorkspace 回调 → AddWorkspaceDialog（path/busy/error）。
- 成功 log workspace/create ok → refreshWorkspaces → 选新 title → 关 dialog；失败保留 error；busy 禁点。
- 真机：Home 菜单滚到底点添加 → 输入 F:/erp → 添加 → log `workspace/create ok: title=erp path=F:/erp` + baseline ok 8 → dialog 关闭 Home erp。幂等 resolve（已存在）。29 单测 + build。
- 新文档 WORKSPACE-ADD-DIALOG.md；README v0.100.0/code101；v0.100.0（versionCode 101）已发布：首次 run 50462639043 因 Maven 429 失败，rerun 成功；latest manifest 0.100.0（code 101，size 11,465,314）。

### 未做 / 限制

- 只手输宿主绝对路径；无目录选择器/路径浏览/校验/重名校验 UI；F:/erp 已存在只验证幂等；失败路径未真机。

## 2026-12-19 · 第 104 轮 — 终端应用 ui-theme.terminalFontSize（v0.101.0）

### 本轮完成

- DshThemePreference.terminalFontSize + ChatScreen 读 ui-theme.terminalFontSize（coerce 8..24，log 修复插值）；TerminalPanel 输出/输入引用该值（输出 lineHeight×1.423、输入×1.5）。
- 真机：settings/update terminalFontSize=16 → 重启 log terminal=16 → 新终端显示 F:\erp> banner，截图 chat-v104-terminal-font16.png；随后 API 还原13 并重启 log terminal=13。
- 29 单测 + build；新文档 TERMINAL-FONTSIZE.md；README v0.101.0/code102；v0.101.0（versionCode 102）已发布：workflow run `50463772281` 成功；latest manifest 指向 0.101.0（code 102，size 11,465,318）。

### 未做 / 限制

- App 通用设置 UI 无独立 terminalFontSize 控件，仅 host 设置生效；codeFontSize/fontFamily 未做；终端仍非 xterm。

## 2026-12-19 · 第 105 轮 — Markdown 代码应用 ui-theme.codeFontSize（v0.102.0）

### 本轮完成

- DshThemePreference.codeFontSize；ChatScreen 读 ui-theme.codeFontSize 并 log；MarkdownContent 以 delta(cfs-11) 调 inline (13+delta)/code block (12+delta)；inlineMarkdown 新增参数默认13。
- 新增 MarkdownTest 1 条（18.sp/13.sp span），总单测29→30 全过；真机 log code=16→还原11 成功；assembleDebug。
- 新文档 CODE-FONTSIZE.md；README v0.102.0/code103、30单测；v0.102.0（versionCode 103）已发布：workflow run `50464397669` 成功；latest manifest 指向 0.102.0（code 103，size 11,465,318）。

### 未做 / 限制

- 未截图对照含围栏代码块样本；未做 codeFontFamily/terminalFontFamily/UI独立控件。

## 2026-12-19 · 第 106 轮 — projections.modelSelection 恢复已选模型显示（v0.103.0）

### 本轮完成

- DshProjectionSummary 尾部新增 selectedModelProvider/selectedModelId（默认 null）；sessionProjections 读 modelSelection.next ?: lastUsed 的 provider/model。
- ChatScreen projection load 设置 selectedModel=modelCatalog 按 modelId 的 displayName ?: raw id ?: 旧值；fallback 后到也做 id→displayName 再映射。
- 真机：投影 turns1 steps1 + fallback 2 models 后 uiautomator 模型标签显示 DeepSeek-V4.1-Flash（之前请选择模型）；截图 chat-v106-model-projection.png。30单测+build。
- 新文档 MODEL-PROJECTION.md；README v0.103.0/code104；v0.103.0（versionCode 104）已发布：workflow run `50464982219` 成功；latest manifest 指向 0.103.0（code 104，size 11,465,318）。

### 未做 / 限制

- 仅显示 label；不显示 reasoningEffort；无 key 无成功调用；next/lastUsed 优先next；未做 selectModel 成功验证。

## 2026-12-19 · 第 107 轮 — 模型菜单当前项 checkmark（v0.104.0）

### 本轮完成

- ModelMenu 增 current 参数；ChatScreen 传 ui.selectedModel；当前模型行末画 CheckMark 14dp。
- 真机：标签 DeepSeek-V4.1-Flash → 点开菜单（两选项），截图 chat-v107-model-menu-check.png；30 单测 + build。
- 追加 MODEL-PROJECTION.md；README v0.104.0/code105；v0.104.0（versionCode 105）已发布：workflow run `50465630649` 成功；latest manifest 指向 0.104.0（code 105，size 11,465,318）。

### 未做 / 限制

- checkmark 无 content-desc；fallback 无路由点击仍 toast；有效 catalog 模型切换仍未验。

## 2026-12-19 · 第 108 轮 — GoalBar 编辑/清除/恢复 v1（v0.105.0）

### 本轮完成

- Projection 增 goalId/revision/phase/maxGoalRounds/roundsStarted 解析；ChatUiState 保存并在切换/新会话清除；DshApiClient goalsEdit/Clear/Resume（agentId,ref,request）。
- GoalBar 三个 icon 接通 EditGoalDialog / ConfirmGoalClearDialog / goalsResume；ChatComposer 透传；成功 log+refreshToken，失败 Toast。
- 真机：编辑 dialog 预填121字，Back 不改 revision1；清除确认框显示，未执行；不改文本保存 → `goals/edit ok … rev=1` + projections 刷新；点恢复 → `goals/resume ok … rev=2`。30单测+build。
- 新文档 GOAL-ACTIONS.md；README v0.105.0/code106；v0.105.0（versionCode 106）已发布：workflow run `50466410508` 成功；latest manifest 指向 0.105.0（code 106，size 11,481,702）。

### 未做 / 限制

- clear 真机未确认；edit 仅相同文本验证；无 busy/防连点/maxGoalRounds 编辑/phase 标签动态。

## 2026-12-19 · 第 109 轮 — goals/clear 真机验证 + 清除后 GoalBar 修复（v0.106.0）

### 本轮完成

- smoke 会话新建临时目标（goal-682b0703… objective 临时目标验证 clear/max3）；UI GoalBar 显示 → 清除确认 → log `goals/clear ok … rev=1`。
- 发现清除后 UI 仍显示旧 GoalBar：projection goalId 变 null 而 goalObjective 沿用旧值；修 `goalObjective = projection.goalObjective ?: if (projection.goalId == null) null else ui.goalObjective`；重建安装重启后 GoalBar 消失（历史仍含文本）。
- 30单测+build；追加 GOAL-ACTIONS.md；README v0.106.0/code107；v0.106.0（versionCode 107）已发布：workflow run `50466938313` 成功；latest manifest 指向 0.106.0（code 107，size 11,481,702）。

### 未做 / 限制

- clear 不可撤销；未再建新 goal；busy/防连点未做。

## 2026-12-19 · 第 110 轮 — v0.110 里程碑状态快照（v0.107.0）

### 本轮完成

- 新增 docs/STATUS-110.md：汇总 v0.98–v0.106 新增（file search提示/workspace baseline+添加/terminal+code fontSize/model projection+checkmark/GoalBar actions/clear修复）与未完成清单；README 链接。
- 30 单测 + build（本轮仅文档）；v0.107.0（versionCode 108）已发布：workflow run `50467362284` 成功；latest manifest 指向 0.107.0（code 108，size 11,481,702）。

### 未做 / 限制

- 同 STATUS-110/REQUIREMENTS-95；整体未完成保持 active。

## 2026-12-19 · 第 111 轮 — Android lint 首次通过（v0.108.0）

### 本轮完成

- 修 `lintDebug` 无法运行：androidTest 加 compose BOM platform；修 2 个 NewApi error（API27 主题属性迁到 values-v27）；修 GET_SIGNING_CERTIFICATES API guard warning。
- `testDebugUnitTest + assembleDebug + lintDebug` 全部成功；lint **0 errors / 15 warnings**；30 单测。
- 新文档 LINT-FIXES.md；README v0.108.0/code109；v0.108.0（versionCode 109）已发布：workflow run `50468197397` 成功；latest manifest 指向 0.108.0（code 109，size 11,481,902）。

### 未做 / 限制

- 未在 API26/27 模拟器实测；15 warnings 未清（依赖版本/Modifier顺序/无图标/数据提取规则等）。

### 接手记录（第 111 轮收尾）

- 原会话 goal 已暂停（rev9，activation=disarmed）并取消在途 turn，agent 回到 idle；本会话接手同一目标、同一仓库与发布线，新 timeline `tree-23fda552dba66d60`。
- v0.108.0 发布已由接手会话核对：run `50468197397` 成功，update.json versionName=0.108.0 / versionCode=109 / sizeBytes=11481902 / sha256=a70b4c13…。

## 2026-12-19 · 第 112 轮 — GoalBar 状态/激活对齐 + 防连点 + maxGoalRounds 编辑（v0.109.0）

### 本轮完成

- `goals/get` + `DshGoalView`/`parseGoalView` 读进程内 activation；ChatUiState 加 `goalActivation`（切会话/新会话清空）。
- 参考 goal locale 对齐：active+armed=进行中的目标、active+disarmed=待继续的目标、paused=已暂停的目标、blocked=受阻的目标；complete 隐藏条；新增 pause 图标与 `goalsPause`（`goals/pause`）；active+armed 显示暂停，否则恢复；pending/activation 未知时禁用切换。
- 防连点：`goalActionPending` 包住 edit/clear/resume/pause 四动作并禁用图标；编辑 dialog 加「最大轮次」数字输入（留空保持上限，正整数校验），`goalsEdit(…, maxGoalRounds)`。
- 真机（隔离 emulator-5556 / AVD pocket，参考 host 副本会话 2c6b…）：disarmed→「待继续的目标」；resume rev1 → armed→「进行中的目标」+暂停键；pause rev2 → paused→「已暂停的目标」；编辑 40→45 → `goals/edit ok rev=3 max=45`，goals/get rounds=1/45；截图 chat-v108-goal-paused.png。
- 33 单测（+3）+ assembleDebug 通过；文档 GOAL-ACTIONS.md 追加、LINT-FIXES 不动；README v0.109.0/code110；v0.109.0（versionCode 110）已发布：workflow run `50469542828` 成功；latest manifest 指向 0.109.0（code 110，size 11,481,902，sha256 fe0dd603…）。

### 未做 / 限制

- activation 只在投影加载时读一次，未订阅 goal/activation-changed 推送；未做 revision 冲突 UI 提示；沿用另一会话共用 emulator-5554 的冲突，故验证换了独立 emulator-5556。

## 2026-12-19 · 第 113 轮 — 会话置顶 / 归档 / 取消归档 + 侧栏行菜单（v0.110.0）

### 本轮完成

- DshApiClient 新增 workspacePinSession / workspaceUnpinSession / workspaceArchiveSession(stopActivity) / workspaceUnarchiveSession（args `{request:{sessionId[,stopActivity]}}`，返回 pinnedSessionIds / archivedSessionIds 全量数组）。
- ChatScreen：`pinnedSessionIds` / `archivedSessionIds` 状态，refreshWorkspaces 解析 workspace/follow baseline 的这两个数组；置顶/取消置顶/归档/取消归档回调成功用返回值替换数组，失败 Toast + log。
- SidebarDrawer：行尾 … 从直接重命名改为会话菜单（置顶会话/取消置顶、重命名、归档会话/取消归档）；置顶行显示 pin 图标并排最前（pinnedSessionIds 顺序）；已归档会话移出普通列表，底部「已归档（N）」可展开；归档先确认（运行中「停止并归档」）；新增纯函数 orderSidebarSessions / archivedSidebarSessions。
- 真机 emulator-5556 / smoke 会话：pinSession ok pinned=3（smoke 到顶 + 已置顶）→ archiveSession ok archived=9（smoke 消失、已归档（1）出现、菜单只有重命名/取消归档）→ unarchiveSession ok archived=8（恢复）→ unpinSession ok pinned=2（回基线顺序）；重命名 dialog 可从菜单打开；截图 chat-v109-session-menu.png。
- 36 单测（+3 SidebarSessionOrderTest）+ assembleDebug 通过；新增文档 SESSION-MANAGE.md；README v0.110.0/code111；v0.110.0（versionCode 111）已发布：workflow run `50470608843` 成功；latest manifest 指向 0.110.0（code 111，size 11,498,282，sha256 1e10da9b…）。

### 未做 / 限制

- 未订阅 workspace/follow 增量；无「归档所有会话」及完整视图筛选；无撤销 Toast；running 会话的「停止并归档」分支未真机执行；归档当前选中会话仍停留聊天页。

## 2026-12-19 · 第 114 轮 — 文件字节预览：图片预览 + 二进制占位（v0.111.0）

### 本轮完成

- 发现 `workspaceFiles/readBytes` 回 multipart（bytes-0 原始字节 + metadata 的 server-response envelope）；新增 `DshMultipart.parseReadBytesMultipart` 纯函数与 `DshApiClient.workspaceFilesReadBytes(scopeId, path, maxBytes?)`，返回 `DshWorkspaceFileBytes`。
- 新增 `filePreviewKind(path)`：png/jpg/jpeg/gif/webp/bmp → Image；参考 unviewable.ts 的二进制容器列表 → Binary；其余 Text。
- WorkspaceFilePreview：Image 走 readBytes → BitmapFactory → Image 全宽 Fit + 「字节数 · 宽×高」；Binary 显示「该文件为二进制格式，暂不支持预览。」；文本分页原样。
- 真机 emulator-5556：临时 preview-test.png（244496 字节 1080×2400）→ `DshFiles: workspaceFiles/readBytes ok … bytes=244496`，UI 「图片预览：preview-test.png」「244496 字节 · 1080×2400」，截图 chat-v110-image-preview.png；临时 zip → 二进制占位，截图 chat-v110-binary-preview.png；验证后已删临时文件。
- 42 单测（+6：DshMultipartTest×3、FilePreviewKindTest×3）+ assembleDebug 通过；新增文档 FILE-BYTES-PREVIEW.md；README v0.111.0/code112；v0.111.0（versionCode 112）已发布：workflow run `50471843302` 成功；latest manifest 指向 0.111.0（code 112，size 11,514,666，sha256 714da6d6…）。

### 未做 / 限制

- 只支持 BitmapFactory 可解码位图（不含 svg/tiff/heic/avif）；无 watch 自动刷新/多标签/文档渲染；readBytes 只整文件读（≤32MiB）。

## 2026-12-19 · 第 115 轮 — workspace/follow 持续增量（v0.112.0）

### 本轮完成

- DshWorkspaceClient 增 closeAfterBaseline 开关：false 时持续转发 value 帧（baseline/pinned/archived 及 upsert/remove/order）。
- ChatScreen：applyWorkspaceBaseline + applyWorkspaceFrame（pinned/archived 直接替换集合，upsert/remove/order 重取 baseline）；
  LaunchedEffect(connection) 改为常驻 follow + 重连退避（1s→2s→4s→8s→10s 封顶，收帧重置 1s）；baseline 日志加 pinned/archived 数。
- 真机 emulator-5556：不碰 app，用 CDP 在参考 host 上对 smoke 做 pin → app 日志 pinned:3 + 侧栏自动置顶；unpin→pinned:2 回原位；
  archive→archived:9 smoke 消失 + 已归档（1）出现；unarchive→archived:8 已归档区消失 smoke 回列表。验证后参考 host 回基线。
- 42 单测 + assembleDebug 通过；新增文档 WORKSPACE-FOLLOW-LIVE.md；README v0.112.0/code113；v0.112.0（versionCode 113）已发布：workflow run `50472658149` 成功；latest manifest 指向 0.112.0（code 113，size 11,514,670，sha256 8038c1f7…）。

### 未做 / 限制

- upsert/remove/order 仅重取 baseline，未真机验证工作区行变化；未做真实断网演练；工作区菜单动作未做。

## 2026-12-19 · 第 116 轮 — 真实模型链路验证：成功回答 / text-delta / 模型切换（v0.113.0）

### 本轮完成

- 只在隔离参考 host（`.tmp/dsh-ref-home`）通过 CDP `credentials/set` 设置了 `DEEPSEEK_API_KEY`（值来自本机 .credentials.yaml refs；不打印不入库）；
  models/catalog 由 groups=[] 变为 2 个模型（DeepSeek API：DeepSeek-V4.1-Flash / DeepSeek-V4-Pro），routableProviders=["deepseek-official"]。
- 重启 app：models/catalog ok: 2 models；模型菜单显示两项；侧栏新会话 → session/create ok session-58fb7e6b…（turns0 steps0）。
- 输入 prompt 发送：DshRealtime `stream text len=4..30` → assistant/message seq=19 committed → turn/end → projections turns=1 steps=1 tok/s=167 total=16465；
  UI「已完成，用时 3秒」+ 真实模型回复；截图 chat-v111-real-answer.png。
- 模型菜单选 DeepSeek-V4-Pro → `session/selectModel ok: deepseek-official/deepseek-v4-pro`，标签随之变化。
- 再发 `Reply OK`：stream text len=2 → committed → turn/end；UI 出现 model changed 系统提示 +「已完成，用时 2秒」+「OK」；
  projections turns=2 steps=2 tok/s=141 total=33069 ctx=1%；截图 chat-v111-real-answer-ok.png。
- 新文档 REAL-MODEL-VERIFICATION.md；README 移除已解决的“成功回答/真实流式未验证”条目（并更新其它已做项）；本轮无代码改动，42 单测沿用；
  v0.113.0（versionCode 114）已发布：workflow run `50473368532` 成功；latest manifest 指向 0.113.0（code 114，size 11,514,670，sha256 065e6ac2…）。

### 未做 / 限制

- 只有文档/证据轮；单 session 真实验证，未演练网络错误/限流/断流重试；参考 host 保持设置了该 key（隔离 DSH_HOME）。

## 2026-12-19 · 第 117 轮 — 工具调用详情卡（v0.114.0）

### 本轮完成

- 新增 ToolCallDetail(callId,name,arguments,resultText,isError)；ProcessSummary 增 details 列表（默认空）。
- DshHistoryMapper：工具集合改 linkedMap<callId, ToolCallDetail>；tool/call 记参数；tool/result 回填结果文本与 isError；flushTools 附 details（label 不变）；实时路径复用同一 mapper。
- ChatScreen：ProcessSummaryRow 有 details 时显示「N 项 ›」可点开 ToolDetailsDialog（340dp 宽、max 560dp、滚动）；
  ToolCallDetailCard 显示工具名/失败标记/展开收起、参数与结果等宽文本（折叠 3/4 行，展开全部；空显示「(空)」）。
- 真机 emulator-5556（V4-Pro，58fb session）：CDP 发 prompt 让模型用 pwsh echo hi；logcat tool/call seq43→job→tool/result seq46→stream→turn/end；
  UI 出现「执行了命令等 1 项 ›」；点开 dialog 显示 pwsh / 参数 {"command":"echo hi","description":"Echo hi"} / 结果 hi；
  点展开变收起；截图 chat-v112-tool-details.png。42 单测 + assembleDebug 通过。
- 文档 TOOL-DETAILS.md；README v0.114.0/code115；v0.114.0（versionCode 115）已发布：workflow run `50474191924` 成功；latest manifest 指向 0.114.0（code 115，size 11,514,670，sha256 de381eaf…）。

### 未做 / 限制

- 无按工具类型的专用卡（diff/终端/搜索/图片）；image 结果不显示；isError 红字分支未真机验证。

## 2026-12-19 · 第 118 轮 — 消息级 fork atSeq + 轮尾「分支」按钮（v0.115.0）

### 本轮完成

- DshApiClient.sessionFork(sessionId, atSeq: Long? = null)（request.atSeq 仅非 null 时传，Host 语义为 inclusive 边界）。
- ChatTimelineItem.ProcessDone 加 atSeq（mapper 写 end.seq）；ProcessSummaryRow 在 atSeq != null 时行尾渲染 branch 图标+「分支」按钮；
  TimelineContent 传 onForkAt；ChatScreen 抽出局部 forkCurrentSession(atSeq)，more-menu fork 复用（null）。
- 真机 emulator-5556（58fb，真实会话）：3 个完成行出现「分支」；点最新轮 → atSeq=52 → session-7b395650（records54 mapped11）；
  在新会话点更早一轮 → atSeq=21 → session-bd4f1312（records23 mapped3，UI 只剩 1 轮 1 步）证明精确裁切。
- 截图 chat-v113-fork-at-turn.png；文档 FORK-AT-SEQ.md；README v0.115.0/code116；42 单测；v0.115.0（versionCode 116）已发布：workflow run `50474938703` 成功；latest manifest 指向 0.115.0（code 116，size 11,514,670，sha256 9129269a…）。

### 未做 / 限制

- 未复刻 branchUnavailable（有后续 chat node 时禁用分支）与快捷键；未验证 open 轮/migration 分支。

## 2026-12-19 · 第 119 轮 — 工作区菜单：重命名/删除 + 侧栏真实工作区列表（v0.116.0）

### 本轮完成

- applyWorkspaceBaseline 解析 workspaceId → workspaceIds；workspaceTitles 仍是真实 titles。
- DshApiClient.workspaceRename / workspaceDelete；SidebarDrawer 新参数 workspaces/defaultWorkspaceTitle/onRenameWorkspace/onDeleteWorkspace；
  侧栏工作区改用真实 baseline 列表（空时回退样例）；WorkspaceRow 每行…→工作区菜单（重命名工作区/删除工作区）；
  重命名 dialog 预填+红字错误；删除确认框（参考文案）；默认行仍保留新会话图标（空实现）。
- 真机 emulator-5556：侧栏真实 titles（default-workspace 结尾）；erp→ERP2 rename ok + baseline 更新；CDP 还原 erp；
  CDP workspace/create F:\dsh-app → upsert 帧触发 baseline 9 个工作区；UI 删除 dsh-app → delete ok → baseline 8 个、侧栏消失；
  截图 chat-v114-workspace-menu.png；42 单测 + assembleDebug。
- 文档 WORKSPACE-MENU.md；README v0.116.0/code117；v0.116.0（versionCode 117）已发布：workflow run `50475878868` 成功；latest manifest 指向 0.116.0（code 117，size 11,531,050，sha256 6e94fb5d…）。

### 未做 / 限制

- 工作区 new-chat 图标空实现；无排序/归档所有；同名冲突错误未真机验证；order 帧未验证。

## 2026-12-19 · 第 120 轮 — 在指定工作区中新建会话（v0.117.0）

### 本轮完成

- 抽出局部 createNewChat(workspaceTitle: String?)：chosenWorkspace = 参数 ?: selectedWorkspace；cwd=workspacePaths[chosen] 兜底；
  sessionCreate → listSessions → openChat().copy(selectedSessionId, title 新会话, selectedWorkspace=chosen, 清 goal/timeline/historyLoading)；
  log 带 workspace=<title> cwd=<path>；conn==null 仍 openHome。
- 侧栏顶部新会话 → createNewChat(null)；新增 onWorkspaceNewChat 透传；默认工作区行 new-chat RowIcon 接 onClick（RowIcon 之前写死 clickable{}）。
- 真机 emulator-5556：点 default-workspace 行新会话图标 → session/create ok session-8dfdadd0… workspace=default-workspace cwd=…\default-workspace；
  turns0 steps0 records3 mapped0；顶部新会话回归 → session-57eb4fe0… 正常。
- 文档 WORKSPACE-NEWCHAT.md；README v0.117.0/code118；42 单测；v0.117.0（versionCode 118）已发布：workflow run `50476548228` 成功；latest manifest 指向 0.117.0（code 118，size 11,531,054，sha256 3fba11b0…）。

### 未做 / 限制

- 非默认工作区行无 new-chat 图标（按参考测量只有默认行有）；未做排序/order 帧和同名冲突错误验证。

## 2026-12-19 · 第 121 轮 — 工作区排序：上移/下移（insertBefore，v0.118.0）

### 本轮完成

- DshApiClient.workspaceInsertBefore(workspaceId, beforeWorkspaceId?) → workspace/insertBefore，返回 workspaceIds；
- SidebarDrawer onMoveWorkspace 回调 + 工作区菜单按位置插入「上移」/「下移」（下移 before=workspaces[index+2]，最后→null）；workspaceMoveError 菜单内显示；
- ChatScreen onMoveWorkspace: title→id，insertBefore，log，refreshWorkspaces（order 帧也会触发 baseline）。
- 真机 emulator-5556：erp index0 菜单只有下移 → 点下移 → insertBefore ok before=llama·cesi → 顺序 llama·erp|erp|llama·cesi…；
  erp 现 index1 菜单有上移/下移 → 上移 → before=llama·erp → 回原始顺序。截图 chat-v115-workspace-order-menu.png；
  42 单测 + assembleDebug 通过。
- 文档 WORKSPACE-ORDER.md；README v0.118.0/code119；v0.118.0（versionCode 119）已发布：workflow run `50477244419` 成功；latest manifest 指向 0.118.0（code 119，size 11,531,054，sha256 ad32fcb7…）。

### 未做 / 限制

- 只做菜单逐项上移/下移，无拖拽；before=null 路径未真机验证；同名冲突错误未验证。

## 2026-12-19 · 第 122 轮 — WS 断网重连真实演练 + 重连后重新同步（v0.119.0）

### 本轮完成

- 用 rooted emulator 的 iptables 对 127.0.0.1:53999 REJECT 模拟断网（adb reverse --remove 不可靠）。
- 观察：realtime reconnect 2s/4s/8s/16s；workspace follow retry 1s/2s/4s/8s/10s；HTTP ConnectException；恢复后 ws open。
- 发现并修：重连成功后不重新拉 page/projections → 断线期间漏事件。DshRealtimeClient.onOpen 往 events Channel 发 {type:"ws-open"}；
  ChatScreen follow 循环 "ws-open" → log ws open -> reload history & projections → refreshToken++（触发 projections+page reload）。
- 修复后演练：加 REJECT → ws EOF / reconnect attempts → 断线期间 CDP 发 Reply OK3 → 删规则 → 18:47:20 ws open → reload →
  session/page ok records=40 mapped=9 → UI 出现 Reply OK3 / 已完成 / OK3；workspace baseline 恢复。
- 文档 RECONNECT-DRILL.md；README v0.119.0/code120；42 单测；v0.119.0（versionCode 120）已发布：workflow run `50478232226` 成功；latest manifest 指向 0.119.0（code 120，size 11,531,054，sha256 e8b2fe75…）。

### 未做 / 限制

- 只 iptables 伪造断网，无弱网/真实网络切换；未显示离线提示；reload 用 HTTP 全量（最多20页）非 seq 增量；emulator 仍为 adb root，规则已删、reverse 存在。

## 2026-12-19 · 第 123 轮 — Agent 预设「新任务默认」接真实数据（v0.120.0）

### 本轮完成

- DshApiClient.agentPresetsList → agentPresets/list（presets:[{id,order,isDefault}]）+ DshAgentPresetRow。
- SettingsContent.AgentPresetsTab(connection)：LaunchedEffect 载入 roster（日志 agentPresets/list ok: … default=…），
  isDefault → 选中 + 「新任务默认」徽标；点卡片 → settingsUpdate("agent-preset-registry", {selectedDefault:id}) →
  log settings/update ok → 重新 list 确认；错误红字 presetNotice；presetSaving 防连点；无 connection 静态回退。
- 实测 agentPresets/select 对已开始会话返回 agent-preset/locked（This session has already started），故只改 new-task default。
- 真机 emulator-5556：tab 打开 → 5 卡 + 标准模式徽标；点聊天模式 → selectedDefault=chat → 徽标移动（截图 chat-v116-agent-preset-default.png）；
  点回标准模式 → selectedDefault=standard → 徽标归位；CDP list 确认 isDefault。42 单测 + assembleDebug。
- 文档 AGENT-PRESET-DEFAULT.md；README v0.120.0/code121；v0.120.0（versionCode 121）已发布：workflow run `50479042333` 成功；latest manifest 指向 0.120.0（code 121，size 11,531,054，sha256 6a8be331…）。

### 未做 / 限制

- 只改新任务默认；未接 select；title/description 仍本地文案；创建自定义预设等按钮仍占位。

## 2026-12-19 · 第 124 轮 — 文件/目录 watch 自动刷新（v0.121.0）

### 本轮完成

- 新增 DshWorkspaceChangesClient（workspaceFiles/changes over /api/remote.mux，scopeId+path，events Channel）；CDP 实测帧
  {kind:"ready"} / {kind:"change",change:{absolutePath,version}}。
- RightSidebarContent：WorkspaceFilesPanel 增目录 watch LaunchedEffect → change → refreshKey++ → 重拉列表/搜索；
  WorkspaceFilePreview 增 watchReload，读取 effect key 含它 → 文件 change → 重读文本或 readBytes 图片；
  log watch open/ready/change/reload preview；CancellationException 重抛避免切换时 warning。
- 真机 emulator-5556：打开工作区文件 → watch open/ready: .；PC 创建 watchprobe.txt → change -> refresh list；
  列表打开时创建 __watchprobe_b.txt → UI 自动出现（dump）；点开预览 v1 → PC 改 v2 → change -> reload preview → UI v2；
  清理 probe 文件；42 单测 + assembleDebug。
- 文档 FILES-WATCH.md；README v0.121.0/code122；v0.121.0（versionCode 122）已发布：workflow run `50480101464` 成功；latest manifest 指向 0.121.0（code 122，size 11,547,438，sha256 893cd2ab…）。

### 未做 / 限制

- absent/类型变化重订阅未演练；watch 失败仅 log，无 UI 提示/无轮询回退；每目录一条 WS 未复用。

## 2026-12-19 · 第 125 轮 — 已有终端列表 + 重新 attach（v0.122.0）

### 本轮完成

- RightSidebarContent 开始页：LaunchedEffect(startScopeId, connection, terminalOpen, browserOpen) → terminalList(scopeId) →
  runningTerminals；log terminal/list ok: count=N …；开始页 Column 加 verticalScroll；新建终端卡片后加「继续已有终端（N）」+
  最多 3 张 RightToolCard（title/state·id8）→ terminalAttachId=id; terminalOpen=true。
- TerminalPanel(initialTerminalId)：terminalId 初始 initialTerminalId；非空则直接 attach 不再 terminalCreate；
  新建终端卡片先 terminalAttachId=null；关闭清 attachId。
- 真机 emulator-5556：CDP 建 2 个终端 → 开始页 terminal/list ok count=2 + UI 两卡片；点第一张 → ws open terminal=21560ee2… snapshot seq4 147 chars；
  + → 新建终端 → 新 id 2cbf845c…（不复用）；再回开始 count=3；截图 chat-v117-terminal-list.png；CDP close 3 个 → list []。
- 文档 TERMINAL-LIST-RESUME.md；README v0.122.0/code123；42 单测；v0.122.0（versionCode 123）已发布：workflow run `50480861503` 成功；latest manifest 指向 0.122.0（code 123，size 11,547,438，sha256 c21574bf…）。

### 未做 / 限制

- 只显示前3（N 为总数）；无 watch 自动刷新；未测已退出终端 attach；仍单标签终端，无并行多标签切换。

## 2026-12-19 · 第 126 轮 — 多尺寸 / 大字号验收第一轮（v0.123.0）

### 本轮完成

- 小屏 360×640dp（wm size 720x1280 + density 320）：聊天/侧栏/设置三个 tab/自动化共 6 张截图 → docs/reference/android-screens/small-360x640/；无崩溃、无关键裁切。
- 1.3 字体缩放：发现并修 ProcessSummaryRow 固定 height(24.dp)→heightIn(min=24.dp)（完成行不再上下截断）；
  设置「打开配置文件」width(94.dp)→widthIn(min=94.dp)+padding(horizontal=10.dp)（不再裁成「打开配置文」）。
- 其余 1.3 裁切记录：语言下拉中文、字号 stepper、tab 4、模型名 DeepSeek-V4、统计 dock ellipsis。截图 docs/reference/android-screens/large-font-130/。
- 已恢复 wm size reset / density reset / font_scale 1.0；42 单测 + assembleDebug。
- 文档 ACCEPT-SIZE-FONT.md；README v0.123.0/code124；v0.123.0（versionCode 124）已发布：workflow run `50481799803` 成功；latest manifest 指向 0.123.0（code 124，size 11,547,438，sha256 eeb0b0a3…）。

### 未做 / 限制

- 只是 accept-screens 的抽样第一轮；剩余 1.3 字号裁切未修；未做全页面 × 多配置逐张对照。

## 2026-12-19 · 第 127 轮 — 1.3 字号第二修复批：固定宽度控件改 min 宽（v0.124.0）

### 本轮完成

- SettingsDropdown width→widthIn(min) + Text 去 weight（wrap）：1.3 字号「中文」「工作区内修改」完整。
- FontSizeStepper Box widthIn(min=72)+数字 widthIn(min=20)：1.3 显示完整 14。
- ModelTrigger width(95)→widthIn(min=95)+overflow Ellipsis：1.3 composer 显示 DeepSeek-V4-Pro。
- 截图 05-chat-after-model-width.png / 06-settings-after-responsive-widths.png；已恢复 font_scale 1.0 并重启正常。
- 文档 ACCEPT-SIZE-FONT.md 追加第二轮；README v0.124.0/code125；42 单测；v0.124.0（versionCode 125）已发布：workflow run `50482511849` 成功；latest manifest 指向 0.124.0（code 125，size 11,547,438，sha256 16577a5d…）。

### 未做 / 限制

- tab 条第4个在1.3屏外（可滚）、统计 dock ellipsis 仍留；未做全页面×多配置逐张对照。

## 2026-12-19 · 第 128 轮 — 动效录屏解码打通 + 首轮帧分析（v0.125.0）

### 本轮完成

- bundled python 3.12 pip 安装 imageio-ffmpeg 0.8.2；ffmpeg 可解码 emulator screenrecord mp4（以前失败）。
- 360x800 / 1.5Mbps / 8s 录屏：105 帧（约 12.95fps 平均，PTS 不规整）；期间开侧栏→返回→开→返回。
- 亮度采样 (330,400)：关闭 255→打开 126；关闭过渡 13 帧中间值 128,131,149,164,183,199,212,232,238,246,248,251,255；
  打开 253→126 只一帧跳变（中间帧丢）。视频 v0.125-motion-360x800.mp4 + 14 张 close 帧。
- 另试 animator_duration_scale=5 + screencap 循环（~220ms/张）：只抓到 0→.82→1，未能确认按比例放慢。
- 文档 MOTION-RECORDING.md；MOTION.md 追加指向；README v0.125.0/code126；v0.125.0（versionCode 126）已发布：workflow run `50483571498` 成功；latest manifest 指向 0.125.0（code 126，size 11,547,438，sha256 1895abc7…）。

### 未做 / 限制

- accept-motion 仍 pending：未抓到 30fps+ 连续帧/开启动画中间帧，无法逐帧核对 easing 与 300ms；菜单 fade 等未录。

## 2026-12-19 · 第 129 轮 — 工作区重命名同名冲突真机验证（v0.126.0）

### 本轮完成

- CDP：workspace/rename 冲突 → ok:false code workspace/name-conflict message "Workspace name 'Ctomall' is already in use" details name。
- SidebarDrawer 重命名保存加诊断日志：rename dialog save click: name=… new=…；workspace/rename failed: <class>: <message>（并加 android.util.Log import）。
- 真机：CDP Ctomall→ABCD，使冲突标题可被 adb 输入（Gboard 需空格 commit）；erp 重命名→ABCD→保存 →
  log rename dialog save click / workspace/rename failed IOException: DSH error {workspace/name-conflict…}；截图红字「重命名失败：…」；
  取消；CDP 改回 Ctomall；合法保存 erp→erp ok 日志也验证。
- 文档 WORKSPACE-CONFLICT.md + 截图 chat-v118-workspace-name-conflict.png；42 单测；README v0.126.0/code127；
  v0.126.0（versionCode 127）已发布：workflow run `50484542735` 成功；latest manifest 指向 0.126.0（code 127，size 11,547,438，sha256 eceb51a4…）。

### 未做 / 限制

- 错误红字是 raw DSH error JSON，未本地化美化；一次「对话框打开时 CDP 改 baseline 后保存点击无反应」未复现/未定位（重启后成功）。

## 2026-12-19 · 第 130 轮 — 设置「打开配置文件」只读文档 dialog（v0.127.0）

### 本轮完成

- SettingsContent 新增 configDialogOpen/configText/configError/configLoading + openSettingsDocument()：
  settingsDescribe → JSONObject {ns:{revision,value}} → toString(2)，log settings document ok: namespaces=33 chars=6591。
- SettingsHeader 新增 onOpenConfig 回调，按钮 clickable 接上；新增 Dialog（340dp / heightIn max 580dp / 内文 max 430dp verticalScroll / 等宽 JSON / 读取中、失败、关闭 X）。
- 真机 emulator-5556：点打开配置文件 → log + dialog 显示 → 上滑换段 → 点 X 回到设置；截图 chat-v119-config-file-dialog.png；42 单测 + assembleDebug。
- 文档 SETTINGS-DOCUMENT.md；README v0.127.0/code128；v0.127.0（versionCode 128）已发布：workflow run `50485475279` 成功；latest manifest 指向 0.127.0（code 128，size 11,547,438，sha256 81877ab3…）。

### 未做 / 限制

- 只读 settings/describe 文档，不是宿主机实际配置文件/编辑器；不可编辑/搜索/复制；不含 credentials。

## 2026-12-19 · 第 131 轮 — 终端 xterm 风格键条（v0.128.0）

### 本轮完成

- TerminalPanel 输入区上方：horizontalScroll 键条 Esc \u001b / Tab \t / Ctrl+C \u0003 / ← \u001b[D / ↑ \u001b[A / ↓ \u001b[B / → \u001b[C；
  TerminalKeyButton（28dp，启用条件 terminalClient!=null）；点击 writeText(seq) + log key … sent seq=N chars。
- 真机 emulator-5556：新建终端 9a9e50e5… → 键条7键出现；输入 echo 12345 发送 → write command chars=10 → ack/output →
  idle snapshot → snapshot 229 chars；点 ↑ → write seq=1 chars=3 → output；UI prompt 回显 echo 12345；
  点 Ctrl+C → ack/output → prompt 重置。截图 chat-v120-terminal-keybar.png；42 单测 + assembleDebug。
- 文档 TERMINAL-KEYS.md；README v0.128.0/code129；v0.128.0（versionCode 129）已发布：workflow run `50486362173` 成功；latest manifest 指向 0.128.0（code 129，size 11,547,438，sha256 ca83feb7…）。

### 未做 / 限制

- 单次点击无重复；无 Ctrl 其它组合/Shift+Tab/Alt；无 Enter 按钮；宽字符/光标覆盖仍未做；terminal/watch 未做。

## 2026-12-19 · 第 132 轮 — 自动化任务页接真实 schedule/list（v0.129.0）

### 本轮完成

- DshApiClient.scheduleList → schedule/list {request:{}}；DshScheduleItem(id,title,prompt,status,kind,schedule)；
  schedule 摘要 every→每1小时、daily/weekly/cron/rrule/after/at。
- AutomationContent(state, connection, onStateChange)（ChatScreen 传 connection）：LaunchedEffect 载入 → log
  DshAutomation schedule/list ok total/statuses；filterIndex(active/paused/其它/全部)+query 过滤；非空显示 AutomationTaskCard
  （title/状态/prompt/schedule）；空回空插画；tasksError 红字；推荐区保留。
- 真机 emulator-5556：CDP schedule/create Runtime Probe(every 3600s, session 57eb) → 自动化页 total=1 statuses={active=1}，
  UI 见 Runtime Probe/已开启/Reply OK/每1小时；已暂停→空，全部→又见；CDP schedule/edit delete → list [] → 再进页面 total=0 空状态。
- 截图 chat-v121-automation-list.png；42 单测 + assembleDebug；文档 AUTOMATION-LIST.md；README v0.129.0/code130；
  v0.129.0（versionCode 130）已发布：workflow run `50487175955` 成功；latest manifest 指向 0.129.0（code 130，size 11,547,438，sha256 e9f8f607…）。

### 未做 / 限制

- 新建/编辑/运行/删除 UI、history 未做；新建按钮仍 no-op；星期数字未本地化；无倒计时/详情；只在进入页面加载一次无 watch。

## 2026-12-19 · 第 133 轮 — 自动化任务详情 dialog：立即运行 / 删除（v0.130.0）

### 本轮完成

- DshApiClient.scheduleRun(id) → schedule/run {request:{id}}；scheduleDelete(id) → schedule/edit {request:{id,action:"delete"}}。
- AutomationContent：selectedTask/taskNotice/taskBusy/taskScope；AutomationTaskCard 可点击 → Dialog 340dp 显示
  title+状态/prompt/schedule/id + 「立即运行 / 删除 / 关闭」；run → log schedule/run ok + 已触发运行；
  delete → log schedule/edit delete ok → 重拉 scheduleList → total=0 → 关 dialog 回空状态。
- 真机 emulator-5556：CDP 建 Runtime Probe（schedule-83c49bf4…）→ 点卡片 dialog 截图 chat-v122-automation-task-dialog.png →
  立即运行 ok → 删除 ok → log total=0 + UI 空状态 + CDP list []。
- 42 单测 + assembleDebug；文档 AUTOMATION-ACTIONS.md；README v0.130.0/code131；v0.130.0（versionCode 131）已发布：workflow run `50487983211` 成功；latest manifest 指向 0.130.0（code 131，size 11,563,822，sha256 39cdaeab…）。

### 未做 / 限制

- 立即运行只确认 API ok，未验证投递/回答；删除无二次确认；无编辑/新建 UI/history；列表无 watch 自动刷新。

## 2026-12-19 · 第 134 轮 — 自动化「新建任务」dialog 接通 schedule/create（v0.131.0）

### 本轮完成

- DshApiClient.scheduleCreate(title,prompt,timing) → schedule/create {request:{title,prompt,timing}} 返回 id。
- AutomationContent：createOpen/createTitle/createPrompt/createEvery/createNotice/createBusy；NewAutomationActions(onNew)
  接新建/chevron；空状态「新建自动化任务」也开 dialog。Dialog：标题、多行 prompt、频率三选一（每小时 every3600 /
  每天09:00 daily Asia/Shanghai / 每周一09:00 weekly [1]）、取消/创建（非空可点）。
- 创建 → log schedule/create ok + schedule/list ok after create total=1；失败红字。
- 真机 emulator-5556：空状态点新建 → dialog（截图 chat-v123-automation-create-dialog.png）→ 输 TEST123/12345 → 创建 →
  log id schedule-d06c0f66… + total1 → UI 卡片 TEST123 / 12345 / 每1小时 → 详情节删除 → total0 空；CDP list []。
- 42 单测 + assembleDebug；文档 AUTOMATION-CREATE.md；README v0.131.0/code132；v0.131.0（versionCode 132）已发布：workflow run `50488626180` 成功；latest manifest 指向 0.131.0（code 132，size 11,563,822，sha256 fad7046e…）。

### 未做 / 限制

- 仅 3 个预设频率；无 cron/rrule/at/after、时区选择、target 选择（默认 Host 新建会话）；无编辑已有任务；标题长度未客户端校验。

## 2026-12-19 · 第 135 轮 — 自动化任务：编辑已有任务（v0.132.0）

### 本轮完成

- DshApiClient.scheduleUpdate(id,title,prompt) → schedule/edit {id,action:"update",patch:{title,prompt}}（timing 不变）。
- AutomationContent 新增 editTask/editTitle/editPrompt/editNotice/editBusy；详情按钮行 立即运行/编辑/删除/关闭；
  编辑 → 预填 dialog（标题/指令；提示频率不变）→ 保存 → log schedule/edit update ok → 重拉 list → 卡片 NEW123。
- 真机 emulator-5556：CDP 建 OLD123/12345 → 详情点编辑 → 改标题 NEW123 → 保存 → log update ok + list total1 + UI NEW123；
  截图 chat-v124-automation-detail-edit.png；删除 → total0 空；42 单测 + assembleDebug。
- 文档 AUTOMATION-EDIT.md；README v0.132.0/code133；v0.132.0（versionCode 133）已发布：workflow run `50489360250` 成功；latest manifest 指向 0.132.0（code 133，size 11,580,206，sha256 c5d94958…）。

### 未做 / 限制

- 仅改标题/prompt，不能改 timing/target；无长度校验/修改记录；编辑入口只在详情 dialog。

## 2026-12-19 · 第 136 轮 — 文件预览支持 SVG（v0.133.0）

### 本轮完成

- 加依赖 com.caverock:androidsvg-aar:1.4；FilePreviewKind 增 Svg（SVG_EXTENSIONS=svg）；FilePreviewKindTest 增 svgUsesTheSvgPreview。
- RightSidebarContent：读取/渲染分支纳入 Svg（readBytes → decodeSvgBitmap → Bitmap → Image + meta）；
  decodeSvgBitmap: SVG.getFromString → documentWidth/Height → Canvas.renderToCanvas；log svg decoded。
- 真机 emulator-5556：建 __svgtest.svg（200×120/263B）→ 打开文件列表点它 → log svg decoded 200x120 + readBytes ok 263；
  UI「图片预览：__svgtest.svg」「263 字节 · 200×120」；截图 chat-v125-svg-preview.png；删除测试文件。
- 单测 42→43（新增 svg）；assembleDebug；文档 SVG-PREVIEW.md；README v0.133.0/code134；
  v0.133.0（versionCode 134）已发布：workflow run `50490289615` 成功；latest manifest 指向 0.133.0（code 134，size 11,662,218，sha256 1f51b33f…）。

### 未做 / 限制

- 仅静态 SVG（无动画/外部资源）；位图未放大（200×120 原尺寸）；tiff/heic/avif/office/pdf 仍不支持。

## 2026-12-19 · 第 137 轮 — 设置→模型：真实模型列表 + 删除模型（v0.134.0）

### 本轮完成

- ModelsSettingsTab：LaunchedEffect 读 settings/describe llm-deepseek.models → modelIds（fallback 静态），log models loaded；
  新增 modelIds/modelNotice/modelBusy；ProviderCard/ProviderModelsSection/ModelEntryRow 接 models、busy、notice、onDeleteModel。
- 删除：settingsDescribe models 过滤 id → settingsUpdate("llm-deepseek",{models:filtered}) → modelIds -= id +
  「已删除模型 <id>」+ log settings/update ok ... remaining=…。
- 真机 emulator-5556：备份 models → 模型 tab 两行 loaded → 点删除 deepseek-v4-pro → UI 只剩 flash + 提示 →
  CDP 观察只剩 flash → 恢复备份 → 切 tab 回来 → 两行又见（log 两个）。43 单测 + assembleDebug。
- 文档 MODELS-DELETE.md；README v0.134.0/code135；v0.134.0（versionCode 135）已发布：workflow run `50491029720` 成功；latest manifest 指向 0.134.0（code 135，size 11,662,218，sha256 d5a0530d…）。

### 未做 / 限制

- 删除无确认；添加模型/高级设置仍 no-op；未验删默认/删光；未看删除后的模型选择菜单/catalog。

## 2026-12-19 · 第 138 轮 — 设置→模型：添加模型 dialog（v0.135.0）

### 本轮完成

- ModelsSettingsTab 新增 addModelOpen/addModelId/addModelName/addModelNotice/addModelBusy；ProviderCard/ProviderModelsSection 接 onAddModel，
  「添加模型」按钮 clickable 接上；Dialog（模型 ID 必填、显示名称可空、取消/添加）。
- 添加：settingsDescribe models 数组 → 重名抛错 → 追加 {"id","name"?} → settingsUpdate llm-deepseek.models →
  modelIds + id、提示「已添加模型 <id>」+ log settings/update ok ... add ... total=3。
- 真机 emulator-5556：添加模型 → 输入 TESTMODEL1（Gboard 变 TEST MODEL1）→ 添加 ok total=3 → 第三行出现 →
  点该行删除 → remaining=deepseek-flash,deepseek-v4-pro → CDP 断言两个原模型已恢复。
- 43 单测 + assembleDebug；文档 MODELS-ADD.md；README v0.135.0/code136；v0.135.0（versionCode 136）已发布：workflow run `50491773320` 成功；latest manifest 指向 0.135.0（code 136，size 11,662,218，sha256 f0a4d6f9…）。

### 未做 / 限制

- 只 id+name；无字符校验（空格 id 被接受）/无 contextWindow 等；未检查模型菜单/catalog 是否立刻出现；添加删除无确认。

## 2026-12-19 · 第 139 轮 — 设置→远程连接：设备管理接真实 deviceHub/list（v0.136.0）

### 本轮完成

- 新 DshDeviceInfo/DshDeviceList + DshApiClient.deviceHubList() → deviceHub/list；RemoteSettingsTab(connectionUrl, connection)
  LaunchedEffect 拉 devices/currentDeviceId/devicesError，log deviceHub/list ok devices=2 current=null states=live,preparing。
- RemoteDevicesSection 改真实：DeviceRow（标签「Android 上的 Chrome」/「Android · phone」、状态徽标 在线/准备中、
  id==current 才 当前设备、最近登录格式化）；空/错误；去掉假数据。
- 真机 emulator-5556：设置左滑 tab → 远程连接 → log + UI dump Android 上的 Chrome/在线/Android · phone/准备中/最近登录；
  截图 chat-v126-remote-devices.png；43 单测 + assembleDebug。
- 文档 REMOTE-DEVICES.md；README v0.136.0/code137；v0.136.0（versionCode 137）已发布：workflow run `50492604967` 成功；latest manifest 指向 0.136.0（code 137，size 11,678,602，sha256 395a4a43…）。

### 未做 / 限制

- app 请求 currentDeviceId=null → 当前设备徽标没显示；无 requestLogout；无轮询/pollIntervalMs；标签未用 model；
  远程连接其它卡片仍静态。

## 2026-12-19 · 第 140 轮 — 文件预览：HEIC/HEIF/AVIF 走系统解码（v0.137.0）

### 本轮完成

- FilePreviewKind：IMAGE_EXTENSIONS + heic/heif/avif，从 UNVIEWABLE 移除这三项（tiff 仍 Binary）；测试加 3 断言。
- 真机 emulator-5556：Pillow 生成 __aviftest.avif（804B,160×100）→ 列表点开 readBytes ok + 图片预览/804 字节 · 160×100；
  pillow-heif 生成 __heictest.heic（864B,150×90）→ 864 字节 · 150×90；截图 chat-v127-avif-preview.png / chat-v127-heic-preview.png；
  测试文件已删；43 单测 + assembleDebug。
- 文档 HEIC-AVIF-PREVIEW.md；README v0.137.0/code138；v0.137.0（versionCode 138）已发布：workflow run `50493232928` 成功；latest manifest 指向 0.137.0（code 138，size 11,678,602，sha256 1f35b558…）。

### 未做 / 限制

- 依赖系统解码器（AVIF API31+，HEIC API26+）；旧设备 AVIF 会解码失败；TIFF/office/pdf 仍不支持；多帧未处理。

## 2026-12-19 · 第 141 轮 — 状态快照 STATUS-137 + 诚实缺口清单更新（v0.138.0，docs-only）

### 本轮完成

- 新增 docs/STATUS-137.md：v0.137.0/code138 状态快照（已实现/已验证摘要，未完成诚实清单）。
- 更新 README 的「仍未完成」行为当前真实状态：会话删除；设置快捷键/导入/添加提供商/高级设置/语言；文件多标签/TIFF/office-pdf；
  附件 mention；终端余项；自动化历史/自动刷新/自定义频率；插件静态；动效逐帧/无障碍/UI 自动化/多尺寸全量；并指向 STATUS-137。
- 无代码改动；43 单测沿用；v0.138.0（versionCode 139）已发布：workflow run `50493838960` 成功；latest manifest 指向 0.138.0（code 139，size 11,678,602，sha256 8aa850ad…）。

### 未做 / 限制

- 状态快照不是完成声明；整体目标未达成，goal 保持 active。

## 2026-12-19 · 第 142 轮 — Composer @ 提及选择器（v0.139.0）

### 本轮完成

- 研究 Host API：fileReferences/list {agentId,query} → [{path,kind}]（最多 20）；sessionReferenceResolver/candidates →
  [{sessionId,label,displayTitle,mention}]（mention 为 @[label](dsh-session:base64…)）；CDP 验证 query 过滤。
- DshApiClient：DshFileReference/DshSessionMention + fileReferencesList/sessionMentionCandidates。
- ChatScreen：mentionFiles/Sessions/Error + mentionQueryOf(draft)（最后一个 @ 前缀空白、尾部无空白）+ LaunchedEffect 180ms 防抖
  并行拉取 → log DshMention mention query='' files=20 sessions=21 → pickMention 用选中值替换 @query + 空格。
- ChatComposer/MentionPickerCard：文件与目录/会话 各最多 8 条、圆角卡片 300dp 内滚动、点击选择；红字错误；+ 仍插 @。
- 真机 emulator-5556：+ → picker files=20 sessions=21 截图 chat-v128-mention-picker.png；点 Weftrix → draft @Weftrix ；
  滚动会话段 → 点会话 → draft @[用安卓原生复刻 dsh 手机端](dsh-session:…) 截图 chat-v128-mention-session.png；重启清 draft。
- 43 单测 + assembleDebug；文档 MENTION-PICKER.md；README v0.139.0/code140；v0.139.0（versionCode 140）已发布：workflow run `50494988403` 成功；latest manifest 指向 0.139.0（code 140，size 11,678,602，sha256 73218fc5…）。

### 未做 / 限制

- 未做附件上传 / `/` 命令选择器；mention 为纯文本串无高亮；每段最多 8 条；真机过滤词输入未验证（Gboard 组合输入）；+ 无菜单。

## 2026-12-19 · 第 143 轮 — 「会话删除」缺口复核：Host 无此 remote → retire（v0.140.0，docs-only）

### 本轮完成

- 从 app.asar 提取 sessionController 全部 20 个方法（无 delete/remove）；全量 delete-ish 方法只有 schedule/deleteInactive、pluginManager/removeBundle、
  messageFeedback/delete、workspace/delete、connectors/removeServer、liveshareShares/removeSessions（非删会话）；CDP POST /api/session/delete → 404。
- 新增 docs/SESSION-DELETE-TRIAGE.md 记录证据/结论：会话级可用动作是归档（已做）；该缺口 retire，不是未实现 UI。
- README 仍未完成行移除「会话删除」并链接 triage 文档；README 文档列表加 SESSION-DELETE-TRIAGE。
- 无代码改动；43 单测沿用；v0.140.0（versionCode 141）已发布：workflow run `50495654646` 成功；latest manifest 指向 0.140.0（code 141，size 11,678,602，sha256 8e0d2788…）。

### 未做 / 限制

- 若未来 Host 提供 session 删除 remote，再评估；其它缺口不变，goal 保持 active。

## 2026-12-19 · 第 144 轮 — Composer `/` 指令选择器（v0.141.0）

### 本轮完成

- CDP 探明 commands/list {agentId} → 6 条（compact/export/feedback/goal/permission/plan，含 description/input.hint）。
- DshApiClient：DshSlashCommand + commandsList(agentId)。
- ChatScreen：slashQueryOf（/ 或全角 ／，开头/空白后，尾部无空白）+ LaunchedEffect 120ms 拉取 → slashMatches 过滤 →
  pickSlashCommand 替换为 "/name " + log DshSlash；ChatComposer 新 slashCommands/onSlashPick → SlashCommandPickerCard
  （指令，/name + description，最多 8 行，300dp 内滚动）；全角兼容同时加 @/＠ mention 兼容。
- 真机 emulator-5556：KEYCODE_SLASH 输入 ／ → log commands query='' total=6 → UI 6 个指令 → 截图 chat-v129-slash-picker.png →
  点 /goal → log command picked: /goal → EditText '/goal ' → 重启清 draft。
- 43 单测 + assembleDebug；文档 SLASH-COMMANDS.md；README v0.141.0/code142；v0.141.0（versionCode 142）已发布：workflow run `50496429246` 成功；latest manifest 指向 0.141.0（code 142，size 11,678,602，sha256 46a56244…）。

### 未做 / 限制

- 只插入 /name，未调用 commands/execute（发送后执行未验证）；未显示 input.hint；无 no-match 提示；过滤未真机验证。

## 2026-12-19 · 第 145 轮 — 360×640dp + font_scale 1.3 组合验收第三轮（v0.142.0，docs-only）

### 本轮完成

- 配置 wm size 720x1280 + density 320 + font_scale 1.3 → 360×640dp + 1.3 字号，重启 App 后抽 5 页截图：
  docs/reference/android-screens/small-font130/ 01-chat / 02-sidebar / 03-settings / 04-automation / 05-plugins。
- 结果：无崩溃；聊天完成行/模型名/复制/分支完整；侧栏 8 工作区与账号菜单可达；设置 打开配置文件/中文/外观三卡竖排完整；
  自动化 4 tab 一行+空状态+推荐；插件内置 4 项描述完整。仍留：设置 tab 条第 3 个 Agent预设 右半被裁（可横向滚）；
  chat 占位/统计 dock ellipsis（既有）；模型/预设/远程 tab 与右栏文件终端未在组合配置逐张看。
- 更新 docs/ACCEPT-SIZE-FONT.md 第三轮记录；已恢复 wm size reset / density reset / font_scale 1.0 并重启。
- docs-only；43 单测沿用；v0.142.0（versionCode 143）已发布：workflow run `50497144607` 成功；latest manifest 指向 0.142.0（code 143，size 11,678,602，sha256 8393b3e1…）。

### 未做 / 限制

- accept-screens 仍不关闭：全页面×多配置未逐张对照，无障碍/UI 自动化未做。

## 2026-12-19 · 第 146 轮 — 360×640dp + 1.3 字号：补齐设置其余 tab 与右栏（v0.143.0，docs-only）

### 本轮完成

- 同配置补齐 5 张截图 small-font130/：06-settings-models、07-settings-agent-preset、08-settings-remote、09-right-files、10-right-terminal。
- 观察：模型 tab 描述换行、两行模型+删除/添加模型完整；API key 占位在 1.3 下被单行截短（留空使用环境认证）；
  Agent 预设 标准模式 新任务默认 standard 一行完整；远程 tab 警告/说明换行、访问地址省略号完整；文件列表/路径省略号完整；
  终端 banner 正常、键条 Esc/Tab/Ctrl+C/←/↑/↓ 可见（→ 需横滚）。
- 新建终端标签已关闭；恢复 wm size reset / density reset / font_scale 1.0 并重启。更新 ACCEPT-SIZE-FONT.md 第三轮补充。
- docs-only；43 单测沿用；v0.143.0（versionCode 144）已发布：workflow run `50497863491` 成功；latest manifest 指向 0.143.0（code 144，size 11,678,602，sha256 075f9de2…）。

### 未做 / 限制

- accept-screens 未关闭：错误态/键盘弹出布局、dark theme 组合、无障碍/UI 自动化未做。

## 2026-12-19 · 第 147 轮 — 自动化：交付历史 Dialog（schedule/history，v0.144.0）

### 本轮完成

- 探明 schedule/history schema：request{id,limit(1..100),before?} → {records:[{scheduledAt,deliveredAt,messageId,targetSessionId,prompt}],
  earlierRecordsUnavailable, earlierRecordsPruned, retention{days,records}}；CDP 建 HistProbe → schedule/run → 1 秒后 records=1。
- DshApiClient：DshScheduleHistoryRecord/DshScheduleHistory + scheduleHistory(id,limit=20,before)。
- AutomationContent：详情加「历史」按钮（行变 立即运行/历史/编辑/删除/关闭）；点历史→Dialog「交付历史」
  （加载中/暂无/错误；记录卡 deliveredAt、prompt、→ targetSessionId、消息 messageId；note 保留 30 天 / 200 条）；
  log schedule/history ok records=1 ...；把 5 个按钮 padding 12→8dp 修「关闭」被挤成竖排。
- 真机 emulator-5556：HistProbe 详情 5 按钮 → 点历史 → log records=1 → UI 数据正确 → 截图 chat-v130-automation-history.png /
  chat-v130-automation-detail-history.png → 删除 → total=0 空。
- 43 单测 + assembleDebug；文档 AUTOMATION-HISTORY.md；README v0.144.0/code145；v0.144.0（versionCode 145）已发布：workflow run `50498798650` 成功；latest manifest 指向 0.144.0（code 145，size 11,694,986，sha256 00a89f9e…）。

### 未做 / 限制

- 只取第一页 20 条，before 游标未做加载更多；未测 pruned/unavailable；ISO 时间原样显示；点击记录不跳会话；无自动刷新。

## 2026-12-19 · 第 148 轮 — 自动化任务页：10 秒轮询自动刷新（v0.145.0）

### 本轮完成

- AutomationContent 新增第二个 LaunchedEffect(connection)：while(true) { delay(10_000); scheduleList(); if (list != tasks) { tasks=list;
  tasksError=null; Log.i("DshAutomation","schedule/list auto-refresh: total=N") } }；异常仅 log.w；离开页面即取消。
- 真机 emulator-5556：进入自动化页 log total=0 → 不碰 UI，CDP schedule/create AutoRefreshProbe →
  ~10s 后 log auto-refresh total=1 → dump 卡片 AutoRefreshProbe 出现 → CDP 删除 → ~10s 后 log auto-refresh total=0 →
  dump「没有已开启的自动化任务」。测试任务已清理。
- 43 单测 + assembleDebug；文档 AUTOMATION-REFRESH.md；README v0.145.0/code146；v0.145.0（versionCode 146）bump + CHANGELOG，待发版。

### 未做 / 限制

- 固定 10s 轮询非推送；无手动刷新/刷新指示；历史 dialog 不自动刷新；其它页/后台不轮。
- v0.145.0（versionCode 146）已发布：workflow run `50499459638` 成功；latest manifest 指向 0.145.0（code 146，size 11,694,986，sha256 764c1bce…）。

## 2026-12-19 · 第 149 轮 — 自动化新建：目标会话选择（target=当前会话/默认，v0.146.0）

### 本轮完成

- DshApiClient.scheduleCreate 加 target: JSONObject? = null（非空才 put("target")，缺省保持 new_once）。
- AutomationContent 新增 createToCurrent；新建 dialog 在频率后显示「目标会话」chips：新会话（默认）/当前会话（选中显示 → sessionId）；
  创建时当前会话 → {kind:"session",sessionId:state.selectedSessionId}；log schedule/create ok: <id> target=<sessionId|default>。
- 真机 emulator-5556：新建 dialog 有 目标会话 两个 chip → 输入 TG TEST/12345 → 点 当前会话（显示 → session-57eb…）→ 创建 →
  log target=session-57eb… + list total=1 → CDP schedule/list target kind=session sessionId=… + involvedSessionIds → 卡片出现 →
  重开 dialog 截图 chat-v131-automation-target.png → 取消 → CDP 删除 → auto-refresh total=0 空。
- 43 单测 + assembleDebug；文档 AUTOMATION-TARGET.md；README v0.146.0/code147；v0.146.0（versionCode 147）已发布：workflow run `50500142280` 成功；latest manifest 指向 0.146.0（code 147，size 11,694,986，sha256 1667944f…）。

## 2026-12-19 · 第 150 轮 — 自动化新建：时区选择（daily/weekly time_zone，v0.147.0）

### 本轮完成

- AutomationContent 新增 createTimeZone（默认 Asia/Shanghai）；新建 dialog 选每天/每周时显示「时区」chips 上海/东京/UTC；
  timing daily/weekly 使用 createTimeZone；log 加 tz=…；成功后重置。
- 真机 emulator-5556：点 每天 09:00 → dump 时区 上海/东京/UTC + 目标会话；点 UTC → TZ TEST / 123 → 创建 →
  log schedule/create ok id target=default tz=UTC + list total=1 → CDP list kind daily time 09:00:00.000 timeZone UTC →
  重开 dialog 截图 chat-v132-automation-timezone.png → Back → CDP 删 → auto-refresh total=0。
- 43 单测 + assembleDebug；文档 AUTOMATION-TIMEZONE.md；README v0.147.0/code148；v0.147.0（versionCode 148）已发布：workflow run `50500941819` 成功；latest manifest 指向 0.147.0（code 148，size 11,694,986，sha256 18d9f38f…）。

### 未做 / 限制

- 只有 3 个时区；只对 daily/weekly；编辑不能改时区/频率；未验证 Host 实际按 UTC 触发投递。

### 未做 / 限制

- 仅 默认新会话 / 当前会话 两种 target；无任意会话选择；未等任务实际投递验证 target 会话收到消息；
  编辑不能改 target；无时区/自定义频率。

## 2026-12-19 · 第 151 轮 — 自动化新建：自定义 Cron 频率 + daily/weekly/cron 摘要修正（v0.148.0）

### 本轮完成

- AutomationContent 频率 chips 加第 4 个「自定义」；createCron + 「Cron 表达式（分 时 日 月 周）」输入框；
  时区行覆盖 cron；校验要求 cron 非空；timing 3 → {kind:"cron",cron:{expression,time_zone}}；
  Gboard 全角 ＊ 归一化为 *；成功后清 createCron。
- DshApiClient.scheduleList 摘要修 bug：Host list 的 daily/weekly/cron 字段平铺顶层(time/timeZone/weekdays/expression)，
  原只读 nested 导致只显示「每天/每周/cron」。改为顶层优先 + nested fallback；daily 去 .000 显示时区。
- 真机 emulator-5556：自定义 → dump Cron 表达式 + 输入框 → CRON UI / 123 / 0 9 ＊ ＊ ＊ → UTC → 创建 →
  log schedule/create ok schedule-5ed63af8-… target=default tz=UTC + list total=1 → CDP list kind cron expression 0 9 * * * timeZone UTC
  scheduledAt 2026-12-20T09:00:00.000Z → 摘要修后卡片 `cron 0 9 * * * (UTC)` → 截图 chat-v133-automation-cron.png → 删 → total=0。
- 另 CDP 创建 weekly probe 验证 list 顶层 time/timeZone/weekdays 字段并清理。
- 43 单测 + assembleDebug；文档 AUTOMATION-CRON.md；README v0.148.0/code149；v0.148.0（versionCode 149）已发布：workflow run `50502070335` 成功；latest manifest 指向 0.148.0（code 149，size 11,694,986，sha256 9f865cb5…）。

### 未做 / 限制

- 只做 cron，其余 rrule/at/after 无 UI；无 cron 客户端校验；时区仍 3 选；编辑不能改频率；未验证 cron 实际触发。

## 2026-12-19 · 第 152 轮 — 全功能清单逐项走查（ACCEPT-FEATURE-152，v0.149.0，docs-only）

### 本轮完成

- 新增 docs/ACCEPT-FEATURE-152.md：按 工程与发布 / Chat / 会话工作区 / 设置 / 右栏文件终端 / 自动化 / 插件轨迹 / 动效多尺寸 8 组逐项对账；
  每项标 ✅真机验证 / 🟡部分 / ⬜未做 / 🚫Host无能力，并引用专项文档证据。
- 结论：核心主路径都有真机证据；缺口如实列出（快捷键、导入、提供商、语言、多标签、TIFF、office/pdf、附件、mention 高亮、
  终端余项、rrule/at/after、历史加载更多、插件真实动作、动效逐帧/无障碍/UI 自动化/错误态对照）。
- 无代码改动；43 单测沿用；v0.149.0（versionCode 150）已发布：workflow run `50502709838` 成功；latest manifest 指向 0.149.0（code 150，size 11,694,986，sha256 deb33e68…）。

### 未做 / 限制

- 本表是对账不是完成声明；整体目标未达成，goal 保持 active。

## 2026-12-19 · 第 153 轮 — 自动化交付历史：加载更多（before 游标，v0.150.0）

### 本轮完成

- AutomationContent：新增 historyMoreBusy/historyAtEnd/historyMoreError（点历史时重置）；初次 history 成功后 atEnd=records.isEmpty()；
  记录列表下添加「加载更早的交付记录」按钮 → scheduleHistory(historyId,20,before=last.messageId) → 追加 records，
  atEnd=空或<20；log schedule/history more ok added=N total=M；失败红字「加载失败：…」。
- 真机 emulator-5556：CDP 建 MoreProbe + schedule/run（records=1）→ 撤销后设备：详情→历史（records=1）→
  dump「加载更早的交付记录 [188,1293][479,1341]」→ 点 → log more ok added=0 total=1 → dump「没有更早的记录了」→
  截图 chat-v134-automation-history-more.png → Back → CDP 删 MoreProbe。
- 43 单测 + assembleDebug；文档 AUTOMATION-HISTORY-MORE.md；README v0.150.0/code151；v0.150.0（versionCode 151）已发布：workflow run `50503380894` 成功；latest manifest 指向 0.150.0（code 151，size 11,694,986，sha256 2df68ce0…）。

### 未做 / 限制

- 只测 added=0 路径（未造 >20 条真多页追加）；无去重/滚动位置；每页固定 20 只有按钮加载。

## 2026-12-19 · 第 154 轮 — 自动化交付历史：本地时间 + 点击跳目标会话（v0.151.0）

### 本轮完成

- AutomationContent 新增 formatHistoryTime(iso)：UTC ISO 解析 → 本地 `yyyy/M/d HH:mm:ss`（失败回退原文）；
  记录卡第一行改用它；记录卡 clickable → historyTaskId=null + log history open target session: <id> + onStateChange(state.selectSession(id))。
- 真机 emulator-5556：CDP 再建 MoreProbe（schedule-7c8393c7-…）+ run → records=1 → 设备历史显示 `2026/12/19 23:18:33`
  （原 15:18:33Z + 8）→ 点记录 → log history open target session: session-57eb… → UI 切到 Chat「OK」→ 随后 models/catalog refresh ok
  → CDP 删 MoreProbe。
- 43 单测 + assembleDebug；文档 AUTOMATION-HISTORY-JUMP.md；README v0.151.0/code152；v0.151.0（versionCode 152）已发布：workflow run `50504186410` 成功；latest manifest 指向 0.151.0（code 152，size 11,694,986，sha256 1bc619a0…）。

### 未做 / 限制

- 只支持 targetSessionId 存在时跳转；只解析毫秒 ISO Z；时区用设备默认；无跳转指示/返回栈。

## 2026-12-19 · 第 155 轮 — 自动化新建：after / at / rrule 三种更多频率（v0.152.0）

### 本轮完成

- 探明 schema：after{kind,after_seconds}；at string ISO 或 {date,time,time_zone}（time 需秒）；rrule 需 DTSTART+RRULE 两行；
  并实测报错文案与成功响应。
- AutomationContent 频率第二行 chips 之后/定点/RRULE（createEvery=4/5/6）；新增 createAfterSeconds(600)、
  createAt(now+24h ISO+offset)、createRrule(明天09:00Z DTSTART+DAILY COUNT=1) + defaultRruleText()；
  三个输入框；时区 chip 仅 1..3；创建校验含 4/5/6；timing 分支；成功重置。
- 真机 emulator-5556：之后(AF TEST) → schedule-327325c1… afterSeconds 600 + 卡片「之后 600 秒」；
  定点(ATTESTED) → schedule-2b409206… scheduledAt 2026-12-20T15:27:01.000Z；RRULE(RR TEST) →
  schedule-5f4b4bb9… rrule 两行 + scheduledAt 09:00Z；三张卡截图 chat-v135-automation-more-frequencies.png →
  CDP 全删 → auto-refresh total=0。
- 43 单测 + assembleDebug；文档 AUTOMATION-MORE-TIMINGS.md；README v0.152.0/code153；v0.152.0（versionCode 153）已发布：workflow run `50505085035` 成功；latest manifest 指向 0.152.0（code 153，size 11,711,370，sha256 d3f26d16…）。

### 未做 / 限制

- after 只填秒；at 只填 ISO 字符串（无日期选择器）；rrule 原样传 Host 无客户端校验；三者不使用时区 chip；未验证实际触发。

## 2026-12-19 · 第 156 轮 — 终端键条：更多 Ctrl 组合（v0.153.0）

### 本轮完成

- RightSidebarContent 键条在 Ctrl+C 后追加 Ctrl+D(\u0004)、Ctrl+Z(\u001a)、Ctrl+L(\u000c)、Ctrl+R(\u0012)；沿用 TerminalKeyButton/writeText 与横滚行。
- 真机 emulator-5556：右栏开始页点已有终端卡 attach → dump 7 个 Ctrl/键条项；点 Ctrl+L → log key Ctrl+L sent seq=1 chars；
  点 Ctrl+D → log key Ctrl+D sent seq=1 chars + ack sequence=2；截图 chat-v136-terminal-ctrl-keys.png。
- 43 单测 + assembleDebug；文档 TERMINAL-CTRL-KEYS.md；README v0.153.0/code154；v0.153.0（versionCode 154）已发布：workflow run `50505910257` 成功；latest manifest 指向 0.153.0（code 154，size 11,711,370，sha256 1f39a1b9…）。

### 未做 / 限制

- 只加 4 个组合（无 Ctrl+A/E/U/W、无通用 Ctrl 修饰）；未核对 shell 内实际行为；terminal watch/退出码筛选仍缺。

## 2026-12-19 · 第 157 轮 — 终端列表：退出码解析 + 运行中/已结束筛选（v0.154.0）

### 本轮完成

- DshTerminalInfo 加 exitCode:Int?=null，parseTerminalInfo 解析 exitCode（null→null）；RightSidebarContent 加 terminalFilter
  状态 + 计数 chips 全部/运行中/已结束 + 过滤 shownTerminals + 空态文案（没有运行中的终端/没有已结束的终端）+
  卡片副标题追加 `· 退出码 N`；import Arrangement。
- 真机 emulator-5556：9a9e50e5 终端 Ctrl+C 后发送 exit → log value type=state → CDP terminal/list state exited exitCode 9009；
  返回开始页 dump 全部1/运行中0/已结束1；点运行中 → 没有运行中的终端；点已结束 → exited · 9a9e50e5 · 退出码 9009；
  截图 chat-v137-terminal-exit-filter.png。
- 43 单测 + assembleDebug；文档 TERMINAL-EXIT-FILTER.md；README v0.154.0/code155；v0.154.0（versionCode 155）已发布：workflow run `50506931645` 成功；latest manifest 指向 0.154.0（code 155，size 11,711,370，sha256 ef7f1386…）。

### 未做 / 限制

- 计数来自当前 list；每筛选只前 3；无 terminal watch/轮询；无清除已结束；宽字符/通用 Ctrl 修饰仍缺。

## 2026-12-19 · 第 158 轮 — 右侧开始页：terminal/watch 实时刷新（v0.155.0）

### 本轮完成

- 新 data/DshTerminalWatch.kt：DshTerminalWatchClient(connection,sessionId) → OkHttp ws /api/remote.mux → terminal/watch stream，
  item 帧 → events.trySend(Unit)；close/finish。
- RightSidebarContent 第二 LaunchedEffect：开始页可见时 connect + log watch open → for events → terminalList 重拉 →
  runningTerminals 更新 + log terminal/watch refresh count/state/exitCode；finally close；离开开始页取消。
- 真机 emulator-5556：开始页 → watch open、count=1 9a9e50e5:exited:9009 → CDP terminal/create 433ee53d（不碰 UI）→
  refresh count=2 9a9e50e5:exited:9009,433ee53d:running:null → UI 全部2/运行中1/已结束1、两张 cmd 卡 →
  CDP terminal/close → refresh count=1 → UI 全部1/运行中0/已结束1。
- 43 单测 + assembleDebug；文档 TERMINAL-WATCH.md；README v0.155.0/code156；v0.155.0（versionCode 156）已发布：workflow run `50507683533` 成功；latest manifest 指向 0.155.0（code 156，size 11,711,370，sha256 fc47b459…）。

### 未做 / 限制

- 只开始页订阅；离开右栏/进入终端文件即关；每帧整表重拉 terminal/list（首帧重复一次）；无 toast；无清除已结束；宽字符/Ctrl 修饰仍缺。

## 2026-12-20 · 第 159 轮 — Composer 附件上传：fileUploads/upload → session/prompt file receipt（v0.156.0）

### 本轮完成

- DshApiClient：sessionPrompt 增加 attachmentReceiptIds（content = text + {type:"file",receiptId}）；新 DshUploadReceipt +
  fileUploadBase64(agentId, base64, name) → fileUploads/upload。
- ChatScreen：pendingUploads/uploadBusy/uploadNotice + rememberLauncherForActivityResult(GetContent)；「+」改开文件选择器；
  读字节 → Base64.NO_WRAP → fileUploadBase64 → PendingUploadsRow（附件 name bytes ×）+ 移除；发送允许仅附件，
  hasPendingUploads 贯穿 ChatComposer→InputBar→ComposerCard 解锁发送；sessionPrompt(…receipts) → log attachments=1 → 清 pending。
- 真机 emulator-5556：push upload-probe.txt 21B → plus → 系统 picker → 下载 → 点文件 → log fileUploads/upload ok receipt=e4c6a1e5-…
  bytes=21 → UI 附件 upload-probe.txt → 空文本点发送 → log session/prompt ok attachments=1 → 模型回复「收到文件 upload-probe.txt」；
  截图 chat-v138-attachment-upload.png。
- 43 单测 + assembleDebug；文档 ATTACHMENT-UPLOAD.md；README v0.156.0/code157；v0.156.0（versionCode 157）已发布：workflow run `50508647594` 成功；latest manifest 指向 0.156.0（code 157，size 11,711,370，sha256 17098889…）。

### 未做 / 限制

- plus 直接拉文件选择器（无 + 菜单）；@ 只能手输；单文件/次；无进度%；20MB 客户端上限；pending 仅本地状态；无预览/过期验证。

## 2026-12-20 · 第 160 轮 — Composer「+」菜单：附件 / @ 提及 / `/` 指令（v0.157.0）

### 本轮完成

- ChatScreen 新增 attachMenuOpen；onAttachClick 改为打开 Dialog「添加附件或指令」三项：
  添加附件（选择文件）→ uploadFilePicker.launch("*/*")；插入 @ 提及 → draft+"@"；插入 / 指令 → draft+"/"。
- 真机 emulator-5556：plus → dump 标题+3 项；点 插入 @ 提及 → DshMention files=20 sessions=21 + EditText @ + 文件与目录；
  重启 plus → 插入 / 指令 → DshSlash total=6 + 指令/compact；重启 plus → 添加附件 → DocumentsUI 打开（图片分类）；Back。
- 43 单测 + assembleDebug；文档 ATTACH-MENU.md；README v0.157.0/code158；v0.157.0（versionCode 158）已发布：workflow run `50509384541` 成功；latest manifest 指向 0.157.0（code 158，size 11,711,370，sha256 5a7b6bd7…）。

### 未做 / 限制

- 菜单是自定义 3 项 Dialog（居中，不贴按钮）；无更多条目/键盘导航；附件限制沿用上轮。

## 2026-12-20 · 第 161 轮 — Composer 发送 / 指令：commands/execute（v0.158.0）

### 本轮完成

- DshApiClient：DshCommandOutcome(commandId, kind, text) + commandsExecute(agentId, line, attachmentReceiptIds) →
  commands/execute args {agentId,line,submittedAttachments:[{type:"file",receiptId}]}；value null → null；解析 result.kind/text。
- ChatScreen onSend：trim 后 startsWith("/") 时先 commandsExecute；outcome != null → log DshCommands commands/execute ok
  (line,kind,commandId,text) + Toast text.take(300) + pendingUploads 清空 + refreshToken +=1 + return@launch（不调 sessionPrompt）；
  outcome null → fallthrough sessionPrompt。
- 真机 emulator-5556：plus → 插入 / 指令 → /goal → draft "/goal " → 发送 → log DshCommands ok /goal kind=success
  commandId=cmd-acbded50-2 text=No goal is currently set. + Usage 行 → 无 session/prompt、timeline 无新用户气泡、session/page 刷新。
- 43 单测 + assembleDebug；文档 COMMANDS-EXECUTE.md；README v0.158.0/code159；v0.158.0（versionCode 159）已发布：workflow run `50510113537` 成功；latest manifest 指向 0.158.0（code 159，size 11,711,370，sha256 37c1c556…）。

### 未做 / 限制

- 简单 startsWith("/")；unresolved 回退 sessionPrompt 未真测；结果仅 Toast（不持久化/不解析结构化变更）；kind:error 也只 Toast；
  无参数补全/hint；未单独处理 image 附件。

## 2026-12-20 · 第 162 轮 — Composer draft mention / slash 高亮（v0.159.0）

### 本轮完成

- ChatScreen 新 top-level MentionSession/File/Slash 三个 regex + MentionHighlightTransformation（VisualTransformation，
  buildAnnotatedString + SpanStyle(DshColors.accent) + OffsetMapping.Identity）；ComposerEditor BasicTextField 加
  visualTransformation（两处 16sp draft 输入框 replace_all）；import OffsetMapping/TransformedText/VisualTransformation。
- 真机 emulator-5556：plus → 插入 @ 提及 → 点目录 Weftrix → EditText `@Weftrix ` → 截屏 draft 蓝色 accent；
  截图 chat-v139-composer-mention-highlight.png。
- 43 单测 + assembleDebug；文档 MENTION-HIGHLIGHT.md；README v0.159.0/code160；v0.159.0（versionCode 160）已发布：workflow run `50510831152` 成功；latest manifest 指向 0.159.0（code 160，size 11,711,370，sha256 9697201d…）。

### 未做 / 限制

- 纯正则：带空格路径只高亮到空白前；只 draft，不高亮 timeline；slash 只在非字母数字边界；无 regex 单测/复杂光标组合验证。

## 2026-12-20 · 第 163 轮 — Composer 图片附件：session/prompt inline image（v0.160.0）

### 本轮完成

- DshApiClient：DshInlineImage(mediaType,data,name)；sessionPrompt/commandsExecute 新增 inlineImages → content 追加
  {type:"image",mediaType,data,name?} / submittedAttachments 同样项。
- ChatScreen：pendingImages + contentResolver.getType MIME（image/jpg→jpeg；png/jpeg/webp/gif）→ Base64.NO_WRAP →
  DshInlineImage → log DshUpload image inline staged；其他 MIME 仍 fileUpload；PendingUploadsRow 图片行/×；ChatComposer
  pendingImages; hasPendingUploads/发送条件含 images；onSend 传 images 并 log images=N；成功后清空（失败保留）。
- 真机 emulator-5556：push PNG 26437B → 选图 → log image inline staged png 26437 → 空文本发送（V4-Pro）→ 错误
  MODEL_DOES_NOT_SUPPORT_IMAGES（pending 保留）→ 切 DeepSeek-V4.1-Flash → 再发送 → session/prompt ok images=1 →
  模型回复询问要对图片做什么；截图 chat-v140-image-attachment.png。
- 43 单测 + assembleDebug；文档 IMAGE-ATTACHMENT.md；README v0.160.0/code161；v0.160.0（versionCode 161）已发布：workflow run `50511640868` 成功；latest manifest 指向 0.160.0（code 161，size 11,727,750，sha256 7fde12f7…）。

### 未做 / 限制

- 只 4 种 MIME；无预览/压缩；20MB 上限；会话模型切到 Flash 未恢复；commands/execute + image、多图/混合顺序未真测。

## 2026-12-20 · 第 164 轮 — 插件页接真实清单 pluginInventory/list（v0.161.0）

### 本轮完成

- 新 DshPluginInfo/DshPluginInventory + DshApiClient.pluginInventoryList() + localizedMetaText（zh→en→任意）；
  PluginsContent(connection) 拉 pluginInventory/list → inventory/error/loading + enabledLimit/disabledLimit=12；
  summary「本机插件 239 项 · 已启用 208 · 未启用 31」+ RealPluginSection/Row（title、desc、fiberPhase、显示更多 +40）；
  ChatScreen AppScreen.Plugins 传 connection。
- 真机 emulator-5556：sidebar 插件 → log pluginInventory/list ok entries=239 enabled=208 managementAvailable=true →
  UI 真实条目（插件管理服务/计时服务/插件热重载…）→ 滚动见 显示更多（还有 196 项）/未启用（31）/显示更多（还有 19 项）→
  点未启用显示更多 → 该项消失全展开 → 截图 chat-v141-plugins-inventory.png。
- 43 单测 + assembleDebug；文档 PLUGIN-INVENTORY.md；README v0.161.0/code162；v0.161.0（versionCode 162）已发布：workflow run `50512334261` 成功；latest manifest 指向 0.161.0（code 162，size 11,727,750，sha256 4955a921…）。

### 未做 / 限制

- 只读：无启用禁用/安装移除/bundles 29/添加/刷新；分组改为真实 已启用/未启用 平铺，旧静态区块保留未调用；
  agentPresets 按 int 得 0；无搜索/过滤。

## 2026-12-20 · 第 165 轮 — 插件页启用/禁用：pluginManager/setPluginEnabled（v0.162.0）

### 本轮完成

- DshApiClient.pluginSetEnabled(id,enabled) → DshPluginToggleResult + 解析 stage/application/warnings；
  PluginsContent pluginActionBusy/pluginActionMessage/rememberCoroutineScope + togglePlugin()（调 setPluginEnabled →
  log DshPlugins → 重新 pluginInventoryList → 更新 inventory + message）；RealPluginSection busyIds/onToggle；
  RealPluginRow 新 36×20 开关（pending “…”、应用 buttonPrimaryFill/borderL3、thumb 左右）。
- 真机 emulator-5556：滚动到未启用 → 点 插件管理工具 开关 → log setPluginEnabled ok id=include:tool-plugin-manager
  enabled=true changed=true application=applied warnings=0 → after toggle entries=239 enabled=209 → UI 未启用（30）→
  CDP 改回 false applied → 重启 UI 本机插件239/已启用208/未启用31；截图 chat-v142-plugins-toggle.png。
- 43 单测 + assembleDebug；文档 PLUGIN-TOGGLE.md；README v0.162.0/code163；v0.162.0（versionCode 163）已发布：workflow run `50513120291` 成功；latest manifest 指向 0.162.0（code 163，size 11,744,138，sha256 7271ee54…）。

### 未做 / 限制

- UI 禁用已启用插件路径未复核（只 UI 启用 + CDP 改回）；无确认弹窗；未校验 readOnlyReason；busy 只是“…”；一次一个；
  bundles/安装/移除/添加/刷新/搜索仍缺。

## 2026-12-20 · 第 166 轮 — 插件页真实插件包清单 pluginManager/listBundles（v0.163.0）

### 本轮完成

- DshPluginBundle + DshApiClient.pluginListBundles()；PluginsContent bundles/bundlesError/bundlesLimit=8 + 独立 LaunchedEffect →
  log pluginManager/listBundles ok count=29 enabled=2 installed=0；summary 插件包29/已启用2/已安装0；
  RealPluginBundleRow（包字块、name、desc、状态 已启用/未启用 · 已安装 · 可选）+ 显示更多插件包 +20；纯只读。
- 真机 emulator-5556：sidebar 插件 → log listBundles + inventory → UI dump 插件包 summary、base/web-app/inspector 条目、
  `显示更多插件包（还有 21 项）` → 点 274,2037 → 滚动见第 9 项 voice-input 等（已展开）；截图 chat-v143-plugin-bundles.png。
- 43 单测 + assembleDebug；文档 PLUGIN-BUNDLES.md；README v0.163.0/code164；v0.163.0（versionCode 164）已发布：workflow run `50513934681` 成功；latest manifest 指向 0.163.0（code 164，size 11,744,138，sha256 96174cad…）。

### 未做 / 限制

- bundles 只读（无 setBundleEnabled/install/remove 开关）；未显示 readOnlyReason/rows/availability/version；显示更多 +20；无搜索。

## 2026-12-20 · 第 167 轮 — 插件页 bundle 启用/禁用：pluginManager/setBundleEnabled（v0.164.0）

### 本轮完成

- DshApiClient.pluginSetBundleEnabled(name,enabled) → DshPluginToggleResult；PluginsContent.toggleBundle() 用 pluginActionBusy
  （key=bundle.name）→ log setBundleEnabled ok + after toggle count=29 enabled=3 → 重新 listBundles + inventory →
  message 已启用/禁用插件包（applied）；RealPluginBundleRow pending/onToggle + 36×20 开关。
- 真机 emulator-5556：插件页点 inspector-profile 开关（980,1195）→ enabled=true changed=true application=applied warnings=0
  → 插件包 29 项 已启用 3 → 同一行移 y1175 再点（980,1199）→ enabled=false applied → 已启用 2 + message 已禁用插件包 …
  → 状态回 未启用 · 可选；截图 chat-v144-plugin-bundle-toggle.png。
- 43 单测 + assembleDebug；文档 PLUGIN-BUNDLE-TOGGLE.md；README v0.164.0/code165；v0.164.0（versionCode 165）已发布：workflow run `50514692779` 成功；latest manifest 指向 0.164.0（code 165，size 11,744,138，sha256 9f4eb436…）。

### 未做 / 限制

- 只测 optional inspector-profile 开→关一次；无 readOnlyReason 保护/确认弹窗；warnings 只计数；
  installBundle/removeBundle/添加/刷新/搜索仍缺；bundle 显示 8+20。

## 2026-12-20 · 第 168 轮 — 右侧文件面板多文件标签（v0.165.0）

### 本轮完成

- RightSidebarContent：fileTabs 状态 + openFileTab；列表/搜索点文件改调 openFileTab；preview 分支传 tabs/onSelectTab/onCloseTab；
  WorkspaceFilePreview 新参数 + 34dp horizontalScroll tab 行（basename、active bgLayer2、× 关闭，关闭 active 切最后剩余或回列表）；
  返回文件列表不清 tabs。
- 真机 emulator-5556：右栏工作区→ 打开 _fix_oglocale.py → 返回 → 开 _inspect2.py → 两 tab 同屏；点第一 tab →
  标题回 _fix_oglocale.py；点第一 tab × → 只剩 _inspect2.py 并自动切到它；点最后 × → 回文件列表；截图 chat-v145-file-tabs.png。
- 43 单测 + assembleDebug；文档 FILE-TABS.md；README v0.165.0/code166；v0.165.0（versionCode 166）已发布：workflow run `50515586517` 成功；latest manifest 指向 0.165.0（code 166，size 11,744,138，sha256 d89e1f06…）。

### 未做 / 限制

- 只测 2 个 .py；图像/SVG/二进制未逐一；tab 状态只当前组合（不持久化、无上限）；切 tab 重读重 watch；切 session 不清 fileTabs。

## 2026-12-20 · 第 169 轮 — 文件预览 PDF 渲染（v0.166.0）

### 本轮完成

- FilePreviewKind 加 Pdf；filePreviewKind ext=="pdf" → Pdf；RightSidebarContent imports PdfRenderer/ParcelFileDescriptor/LocalContext/File。
- WorkspaceFilePreview：previewContext + pdfPages state；加载分支 readBytes → 写 cacheDir/dsh-pdf-<hash>.pdf → PdfRenderer →
  pageCount → 前 min(10) 页 1.5× 白底 ARGB Bitmap → asImageBitmap；imageMeta "PDF N 页 · 显示前 M 页 · bytes 字节"；
  log workspaceFiles/readBytes pdf ok bytes=589 pages=1 rendered=1；渲染分支逐页 Image(contentDescription "PDF 第 N 页") + meta。
- 真机 emulator-5556：Node 生成 1 页 589B PDF "Hello DSH PDF!" 到 host 工作区；右栏工作区文件 → 搜索 probe → 点结果 →
  日志/UI/截屏确认文字渲染；截图 chat-v146-pdf-preview.png；测试后删除 pdf-probe.pdf。
- 43 单测 + assembleDebug；文档 PDF-PREVIEW.md；README v0.166.0/code167；v0.166.0（versionCode 167）已发布：workflow run `50516424929` 成功；latest manifest 指向 0.166.0（code 167，size 11,744,138，sha256 d3bd1f05…）。

### 未做 / 限制

- 只支持 PDF；office docx/xlsx/pptx 仍为二进制不支持；PDF 只前 10 页、1.5x 固定、无缩放/翻页/文字选择；未测多页/损坏/加密。

## 2026-12-20 · 第 170 轮 — 文件预览 DOCX 文本提取（v0.167.0）

### 本轮完成

- FilePreviewKind 加 Docx + ext docx → Docx；RightSidebarContent 新 Docx 加载分支：readBytes → ZipInputStream 找
  word/document.xml（name.replace('\\','/') 兼容）→ XmlPullParser 提取 w:t/tab/br/p 换行 → loadedText；log
  workspaceFiles/docx preview ok bytes=390 chars=43；渲染分支「Word 文档 · 提取文本」+ 文本。
- FilePreviewKindTest 更新：report.xlsx 仍 Binary；新增 pdfAndDocxHaveDedicatedPreviewKinds → 44 条单测全部通过。
- 真机 emulator-5556：PowerShell ZipFile 生成 390B docx-probe.docx → 工作区搜索 docx → 点结果 → log preview ok →
  UI 三段 Hello DSH DOCX!/第二段：Word 文本提取测试。/Third line → 截图 chat-v147-docx-preview.png；删除探针。
- 44 单测 + assembleDebug；文档 DOCX-PREVIEW.md；README v0.167.0/code168；v0.167.0（versionCode 168）已发布：workflow run `50517202099` 成功；latest manifest 指向 0.167.0（code 168，size 11,744,138，sha256 309b0976…）。

### 未做 / 限制

- 只提取 word/document.xml 纯文本（无格式/图片/表格/编号/页眉页脚）；仅 .docx（非 .doc）；xlsx/pptx 等仍 Binary；
  大文档整读无分页/搜索；未测加密/损坏 docx。

## 2026-12-20 · 第 171 轮 — 文件预览 PPTX 幻灯片文本提取（v0.168.0）

### 本轮完成

- FilePreviewKind.Pptx + ext pptx；WorkspaceFilePreview 新 Pptx 分支：readBytes → ZipInputStream 收集 ppt/slides/slideN.xml
  → 按 N 排序 → XmlPullParser 提 a:t/tab/br/p 换行 + `—— 幻灯片 N ——` 前缀 → loadedText；
  log workspaceFiles/pptx preview ok bytes=748 slides=2 chars=85；渲染「PowerPoint 文档 · 提取文本」+ 文本；空 → (空演示文稿)。
- FilePreviewKindTest 追加 pptx 断言（仍 44 条）。
- 真机 emulator-5556：PowerShell ZipFile 生成 748B 2 页 pptx-probe.pptx → 工作区搜索 probe → 点结果 → UI 两页文本顺序正确 →
  截图 chat-v148-pptx-preview.png；删除探针。
- 44 单测 + assembleDebug；文档 PPTX-PREVIEW.md；README v0.168.0/code169；v0.168.0（versionCode 169）已发布：workflow run `50517944291` 成功；latest manifest 指向 0.168.0（code 169，size 11,744,138，sha256 17dc0324…）。

### 未做 / 限制

- 只抽 a:t 纯文本；无版式/表格/图片/图表/备注/母版；只 ppt/slides/slideN.xml（按 N，不读 rels 顺序）；不支持 .ppt；xlsx 仍 Binary。

## 2026-12-20 · 第 172 轮 — 文件预览 XLSX 工作簿文本提取（v0.169.0）

### 本轮完成

- FilePreviewKind.Xlsx + ext xlsx；WorkspaceFilePreview Xlsx 分支：ZipInputStream 收 sharedStrings.xml + sheets sheetN.xml →
  sharedStrings si/t 列表；每 sheet row→c→v/t；t=s 查 sharedStrings，否则 raw；非空 cell " | " 拼，row 换行；每表 200 行上限；
  `—— 工作表 sheetN ——` 前缀、表间空行；log workspaceFiles/xlsx preview ok bytes=974 sheets=2 rows=4 chars=85。
- 渲染「Excel 工作簿 · 提取文本（每表前 200 行）」+ 文本；单测 report.ods 仍 Binary + 追加 xlsx 断言（仍 44）。
- 真机 emulator-5556：PowerShell ZipFile 生成 974B 2-sheet xlsx-probe.xlsx（sharedStrings + numeric + inlineStr）→ 搜索 probe →
  点 y1490 → UI sheet1 Hello DSH XLSX!/姓名 | 分数/Alice | 42、sheet2 Second sheet 文本 → 截图 chat-v149-xlsx-preview.png；
  删除探针。
- 44 单测 + assembleDebug；文档 XLSX-PREVIEW.md；README v0.169.0/code170；v0.169.0（versionCode 170）已发布：workflow run `50518603378` 成功；latest manifest 指向 0.169.0（code 170，size 11,744,138，sha256 a06fe59d…）。

### 未做 / 限制

- 只纯文本值（无格式/合并/日期/公式表达式/图表/图片）；仅 sheetN 按 N，不读 workbook.xml 名称/隐藏；每表 200 行；xls/ods/tiff 仍 Binary。

## 2026-12-20 · 第 173 轮 — 验收：系统深色主题 3 屏走查（v0.170.0）

### 本轮完成

- cmd uimode night yes → 重启当前 HEAD APK，截图 dark/01-chat.png（深色 bg/bubble/label/行内代码/composer）、
  dark/02-sidebar.png（深色抽屉 插件/自动化会话）、dark/03-plugins.png（深色插件页 239/208/31、29/2/0、条目）；
  dump 验证页面数据正常；cmd uimode night no 恢复浅色。无代码改动。
- 文档 ACCEPT-DARK-THEME.md；README v0.170.0/code171；v0.170.0（versionCode 171）已发布：workflow run `50519440389` 成功；latest manifest 指向 0.170.0（code 171，size 11,744,138，sha256 066114b7…）。
- 插曲：试过把 tif/tiff 加入 IMAGE_EXTENSIONS + ImageDecoder fallback；BitmapFactory 和 ImageDecoder 均无法解码 TIFF
  （读取文件失败：无法解码图片），随后 git restore 两文件并删除 tiff-probe.tiff；该尝试未提交、不在此版本。

### 未做 / 限制

- 仅 chat/sidebar/plugins 3 屏；未看 settings/automation/右栏/dialog/键盘/错误态/小屏+1.3 的 dark；定性截图非像素 diff；无录屏。

## 2026-12-20 · 第 174 轮 — 文件预览 OpenDocument（ODT/ODS/ODP）文本提取（v0.171.0）

### 本轮完成

- FilePreviewKind.Odf + ODF_EXTENSIONS={odt,ods,odp}；WorkspaceFilePreview Odf 分支：readBytes → zip content.xml →
  XmlPullParser：p/h 用 depth，TEXT 事件 append(parser.text)，END p/h 加 \n（支持嵌套 text:span）；
  log workspaceFiles/odf preview ok bytes=369 chars=37；渲染「OpenDocument · 提取文本（段落）」+ 文本。
- 试了 parser.nextText() 遇 text:span 抛 END_TAG expected，改 depth 通过。
- 单测 report.ods 改 report.pages 仍 Binary + 追加 Odf 断言（44 条）。
- 真机 emulator-5556：PowerShell 生成 369B odt-probe.odt（h + p + 嵌套 span）→ 搜索 probe → 点 200,490 →
  UI ODT 标题/Hello DSH ODT!/第二段 带 span 的文本。 → 截图 chat-v150-odt-preview.png；删除探针。
- 44 单测 + assembleDebug；文档 ODF-PREVIEW.md；README v0.171.0/code172；v0.171.0（versionCode 172）已发布：workflow run `50520154421` 成功；latest manifest 指向 0.171.0（code 172，size 11,744,138，sha256 1ed27b44…）。

### 未做 / 限制

- 只 content.xml 段落文本（无样式/表格结构/图片/图表/页眉页脚）；ODS 单元格各自成行；只 odt/ods/odp；
  空白原始；未测真实导出/加密/损坏；TEXT 可能含排版空白。

## 2026-12-20 · 第 175 轮 — 插件页刷新按钮真实重新拉取（v0.172.0）

### 本轮完成

- PluginsContent 新 refreshKey；两个 LaunchedEffect(connection) → (connection, refreshKey)；PluginsHeader(onRefresh) 参数，
  刷新图标 clickable {} → clickable(onClick=onRefresh)；onRefresh refreshKey++ + pluginActionMessage=null + log
  DshPlugins refresh requested key=1。
- 真机 emulator-5556：插件页初始 inventory/bundles logs → dump 刷新 @[751,219][798,266] → 点 774,242 →
  refresh requested key=1 → pluginInventory/list ok 239 enabled=208 → listBundles count=29 enabled=2 installed=0 →
  UI 239/208/31 + 29/2/0 仍在；截图 chat-v151-plugins-refresh.png。
- 44 单测 + assembleDebug；文档 PLUGIN-REFRESH.md；README v0.172.0/code173；v0.172.0（versionCode 173）已发布：workflow run `50520793749` 成功；latest manifest 指向 0.172.0（code 173，size 11,744,138，sha256 ba437d0a…）。

### 未做 / 限制

- 刷新无专门 spinner；不重置 Show more 的 limit；无防抖/并发保护；添加/安装/移除/搜索仍有缺。

## 2026-12-20 · 第 176 轮 — 插件页搜索 / 过滤插件与插件包（v0.173.0）

### 本轮完成

- PluginsContent pluginQuery state + 38dp BasicTextField 搜索框（占位「搜索插件 / 插件包」）；
  query=lowercase trim；matchesQuery(title/description/moduleName/entryId) 过滤 enabled/disabled；bundles 按 name/desc 过滤；
  summary 追加「 · 匹配 N 项」；LaunchedEffect(query) 重置 limit；空态「没有匹配的插件或插件包」。
- 真机 emulator-5556：进入插件页 EditText bounds [85,407][995,533]；输入 session + space 提交后 text=session；
  dump 本机插件 239/208/31 + 匹配 21 项、插件包 5 项；可见 dsh-headless/sdk-minimal/session-titles/session-search；
  截图 chat-v152-plugins-search.png。
- 44 单测 + assembleDebug；文档 PLUGIN-SEARCH.md；README v0.173.0/code174；v0.173.0（versionCode 174）已发布：workflow run `50521540720` 成功；latest manifest 指向 0.173.0（code 174，size 11,744,138，sha256 a6f8176e…）。

### 未做 / 限制

- 仅 lowercase contains；无高亮/历史/防抖/清除按钮；无启用状态筛选；空态未截图；query 变更重置 Show more limit；只测 session。

## 2026-12-20 · 第 177 轮 — 终端键条再补 Ctrl+A/E/U/W（v0.174.0）

### 本轮完成

- RightSidebarContent 键条在 Ctrl+C 后加 Ctrl+A(\u0001)、Ctrl+E(\u0005)、Ctrl+U(\u0015)、Ctrl+W(\u0017)。
- 真机 emulator-5556：右栏点 新建终端 → 新终端 e432167d；dump 键条 Esc/Tab/Ctrl+C/Ctrl+A/Ctrl+E/Ctrl+U/Ctrl+W；
  依次点 507/670/831/998,2232 → log key Ctrl+A/E/U/W sent seq=1 chars；截图 chat-v153-terminal-more-ctrl-keys.png。
- 44 单测 + assembleDebug；文档 TERMINAL-CTRL-KEYS-MORE.md；README v0.174.0/code175；v0.174.0（versionCode 175）已发布：workflow run `50522301545` 成功；latest manifest 指向 0.174.0（code 175，size 11,744,138，sha256 25ec5814…）。

### 未做 / 限制

- 仍无通用 Ctrl 修饰模式、无 Ctrl+K/N 等；只验证发送日志未核对 cmd 实际编辑行为；新终端 e432167d 留在 running。

## 2026-12-20 · 第 178 轮 — 终端键条再补 Ctrl+B/F/H/J/K/N/P/Y（v0.175.0）

### 本轮完成

- RightSidebarContent 键条在 Ctrl+W 后加 Ctrl+B(\u0002)/F(\u0006)/H(\u0008)/J(\u000a)/K(\u000b)/N(\u000e)/P(\u0010)/Y(\u0019)。
- 真机 emulator-5556：右栏 start 见 exited 9a9e + running e432167d → 点 500,1660 attach；键行 swipe 1000→200,2232 →
  dump Ctrl+F/H/J/K/N/P/Y；点 64/226/550/713,2232 → log key Ctrl+F/H/K/N sent seq=1 chars；
  截图 chat-v154-terminal-more-ctrl-keys-2.png。
- 44 单测 + assembleDebug；文档 TERMINAL-CTRL-KEYS-MORE2.md；README v0.175.0/code176；v0.175.0（versionCode 176）已发布：workflow run `50522966074` 成功；latest manifest 指向 0.175.0（code 176，size 11,744,138，sha256 1e92586b…）。

### 未做 / 限制

- 仍无通用 Ctrl 修饰模式与其余组合（O/Q/S/T/V/X/Z 等）；只点验 F/H/K/N 日志；未核对 cmd 实际编辑行为；e432167d 留 running。

## 2026-12-20 · 第 179 轮 — 终端 Ctrl 粘滞修饰键 + 任意 A–Z（v0.176.0）

### 本轮完成

- TerminalPanel 新 ctrlArmed；键条最前 TerminalKeyButton label Ctrl/Ctrl• 切换（log ctrl modifier armed）；
  BasicTextField onValueChange：addition=去掉 command 前缀的新增文本；armed 且 addition 非空 → 取 trim 首字母 A–Z →
  control code 1–26 写终端 + log `ctrl modifier key Ctrl+X sent seq=1 chars` + disarm + 丢弃整段 newValue；
  非字母 fallback正常文本；sendTerminalCommand 时 disarm。
- 真机 emulator-5556：attach e432167d → Ctrl @[52,2208][106,2256] → 点 79,2232 armed=true → 点输入框 input text probe + space →
  log ctrl modifier key Ctrl+P sent seq=1 chars（EditText 仍空、label 回 Ctrl）→ 再点 Ctrl（键盘弹出 y1412）armed=true、label Ctrl•、
  截图 chat-v155-terminal-ctrl-modifier.png → 再点 armed=false。
- 44 单测 + assembleDebug；文档 TERMINAL-CTRL-MODIFIER.md；README v0.176.0/code177；v0.176.0（versionCode 177）已发布：workflow run `50523884423` 成功；latest manifest 指向 0.176.0（code 177，size 11,760,522，sha256 b9288b0e…）。

### 未做 / 限制

- 只 A–Z 控制码；armed 丢弃整个新增文本（Gboard 整词只取首字母；中文非 ASCII fallback 进文本）；无超时/失焦取消；
  只验证 Ctrl+P seq=1 日志，未核对 shell 效果；e432167d 仍 running。

## 2026-12-20 · 第 180 轮 — 终端 Ctrl 修饰键 5 秒自动取消（v0.177.0）

### 本轮完成

- TerminalPanel 新 LaunchedEffect(ctrlArmed)：armed 时 delay(5000) → 若仍 armed 则 ctrlArmed=false + log
  `DshTerminal: ctrl modifier timeout armed=false`；手动 disarm/发送会取消该 effect。
- 真机 emulator-5556：attach e432167d → 点 Ctrl 79,2232 → log armed=true（02:35:18.628）→ 等 6s →
  log ctrl modifier timeout armed=false（02:35:23.671）→ dump label 回 Ctrl @[52,2208][106,2256]。
- 44 单测 + assembleDebug；文档 TERMINAL-CTRL-MODIFIER-TIMEOUT.md；README v0.177.0/code178；v0.177.0（versionCode 178）已发布：首次 workflow 因 Maven Central 429（Too Many Requests）失败，rerun 成功；latest manifest 指向 0.177.0（code 178，size 11,760,522，sha256 8e73f1f4…）。

### 未做 / 限制

- 固定 5s 无倒计时 UI/Toast；只测静置超时；未测 5s 内输入/手动取消的 effect 取消边界；未做失焦取消。

## 2026-12-20 · 第 181 轮 — 验收：系统深色主题再 3 屏（v0.178.0）

### 本轮完成

- cmd uimode night yes → 重启 → 侧栏 自动化任务 → dark/04-automation.png；
  重启 → 右栏 → dark/05-right-sidebar.png（工作区文件/新建终端/继续已有终端2/全部2 运行中1 已结束1/两卡）；
  点工作区文件 → dark/06-files.png；cmd uimode night no 恢复。无代码改动。
- 更新 ACCEPT-DARK-THEME.md（第 181 轮补测）；README v0.178.0/code179；v0.178.0（versionCode 179）已发布：workflow run `50525623670` 成功；latest manifest 指向 0.178.0（code 179，size 11,760,522，sha256 1b6cc489…）。

### 未做 / 限制

- 仍缺 settings/terminal正文+dialogs/键盘/错误态/小屏+1.3 的 dark；目视验收，无像素 diff/录屏。

## 2026-12-20 · 第 182 轮 — 工具调用详情：类型标签与 diff 高亮（v0.179.0）

### 本轮完成

- ChatScreen 新 internal toolTypeLabel（编辑/终端/图片/搜索/读取/null）、looksLikeDiff、diffHighlighted
  （@@ accent、+ 绿 #2E9E5B、- error）；ToolCallDetailCard 名后加 badge；结果 Text 在 !isError 且 diff-like 时用 diffHighlighted。
- 新 ToolDetailFormattingTest（标签映射、diff 判定、3 个 span）→ 45 条单测通过；:app:assembleDebug 通过；已安装。
- 真机尝试打开 ToolDetailsDialog 未成功：对话的已完成摘要不响应/无含 details 的摘要；轨迹 tab 的工具调用打开的是另一个轨迹详情 dialog
  （工具: read / Call ID / 参数 JSON / 结果），非本轮改的 ToolCallDetailCard → 本轮 UI 改动未视觉截图验证。
- 文档 TOOL-DETAIL-TYPES.md；README v0.179.0/code180；v0.179.0（versionCode 180）已发布：workflow run `50526395728` 成功；latest manifest 指向 0.179.0（code 180，size 11,760,522，sha256 0a5c6e08…）。

### 未做 / 限制

- 类型判定只是工具名 contains；只做 badge + diff 结果文本高亮，非每类型独立卡；参数仍原 JSON；image 结果不渲染；
  当前对话摘要打开 ToolDetailsDialog 的正常路径未验证。

## 2026-12-20 · 第 183 轮 — 轨迹 tab 工具详情：类型 badge 与 diff 高亮（v0.180.0）

### 本轮完成

- TrajectoryDetailDialog 标题后加类型 badge（isTool → toolTypeLabel(entry.text.substringBefore(' '))）；
  正文 if (isTool && looksLikeDiff(entry.detail)) diffHighlighted(entry.detail) else AnnotatedString(entry.detail)；
  复用 182 轮 helper。
- 真机 emulator-5556：点 轨迹 tab（230,160）→ 工具调用 desc y667 → 点 60,685 → dump 工具调用详情 + 「读取」badge
  @[488,690][537,724] → 截图 chat-v156-tool-detail-type-badge.png。
- 45 单测 + assembleDebug；文档 TOOL-TRAJECTORY-TYPE.md；README v0.180.0/code181；v0.180.0（versionCode 181）已发布：workflow run `50527162865` 成功；latest manifest 指向 0.180.0（code 181，size 11,760,522，sha256 5a8e49de…）。

### 未做 / 限制

- 只真机看 read→读取 badge；其它类别仅单测；diff 高亮仅 helper 单测无真实 diff 工具视觉；仍是统一详情框非独立卡。

## 2026-12-20 · 第 184 轮 — 验收：系统深色主题再 2 屏（terminal / settings）（v0.181.0）

### 本轮完成

- cmd uimode night yes → 重启 → 右栏 attach e432167d → 截图 dark/07-terminal.png（终端正文/标题/键条/输入区深色正常）；
  重启 → 左栏 69,66 → 更多 145,2332 → 菜单出现 设置 @[64,1980][139,2033] → 点 110,2000 → dark/08-settings.png
  （设置标题/tabs/语言中文/外观三选/字号14px/会话偏好等深色可读）→ cmd uimode night no。
- 更新 ACCEPT-DARK-THEME.md（第 184 轮补测，共 8 屏）；README v0.181.0/code182；v0.181.0（versionCode 182）已发布：workflow run `50527820315` 成功；latest manifest 指向 0.181.0（code 182，size 11,760,522，sha256 0e2be8d5…）。
- 无代码改动。

### 未做 / 限制

- 仍缺 dialogs/键盘/错误态/小屏+1.3 的 dark；目视定性验收无像素 diff/录屏。

## 2026-12-20 · 第 185 轮 — 验收：系统深色 dialog 与键盘 2 屏（v0.182.0）

### 本轮完成

- cmd uimode night yes → 重启 → 轨迹 tab → 工具调用 → dark/09-trajectory-detail.png（深色 dialog、读取 badge、read 详情可读）→
  关 dialog → 对话 tab → 点 composer 400,2130 弹键盘 → dark/10-chat-keyboard.png（深色聊天+深色 Gboard，composer 上移未挡）→ cmd uimode night no。
- 更新 ACCEPT-DARK-THEME.md（第 185 轮补测，累计 10 屏）；README v0.182.0/code183；v0.182.0（versionCode 183）已发布：workflow run `50528518494` 成功；latest manifest 指向 0.182.0（code 183，size 11,760,522，sha256 1b5d2669…）。
- 无代码改动。

### 未做 / 限制

- 仍缺错误态、小屏+1.3 的 dark；目视定性验收无像素 diff/录屏。

## 2026-12-20 · 第 186 轮 — 验收：从 对话 摘要真正打开 ToolDetailsDialog（v0.183.0）

### 本轮完成

- 在测试 session composer 发送 read 请求 → 助手调用 glob + read → dump 出现
  `已搜索代码，已读取文件等 @[142,708][898,771]` + `2 项 ›`；点 (500,740) 打开 ToolDetailsDialog：
  `工具调用详情` + `2 项`；glob 卡 badge 搜索 @[290,797][339,831]、read 卡 badge 读取 @[290,1239][339,1273]；
  参数/结果/展开均存在 → 截图 chat-v157-tool-details-dialog-types.png。补验 TOOL-DETAIL-TYPES.md。
- 无代码改动；README v0.183.0/code184；v0.183.0（versionCode 184）已发布：workflow run `50529371271` 成功；latest manifest 指向 0.183.0（code 184，size 11,760,522，sha256 58c55014…）。

### 未做 / 限制

- 未点「展开」验证完整结果；两条结果非 diff（diff 高亮仍只 helper 单测）；当前测试 session 多 1 轮。

## 2026-12-20 · 第 187 轮 — ToolDetailsDialog 参数 JSON 多行缩进（v0.184.0）

### 本轮完成

- ChatScreen 新 internal prettyToolArguments 纯 Kotlin 扫描器（inString/escaped/depth；{ [ , } ] 换行缩进，: 后空格；
  非法/未闭合回退 raw）；ToolCallDetailCard 参数 Text 用它再 ifBlank (空)；新 ToolDetailFormattingTest 第 2 个测试 → 46 单测通过。
- 真机安装重启 → dump 上轮摘要 y1528/2 项 → 点 500,1560 打开 dialog → 截图 chat-v158-tool-details-pretty-args.png：
  glob 参数三行 { "pattern": "**/upload-probe.txt" }；read 参数换行缩进；badge 搜索/读取仍在。dump 不呈现多行参数文本，以截图为准。
- 文档 TOOL-ARG-PRETTY.md；README v0.184.0/code185；v0.184.0（versionCode 185）已发布：workflow run `50529910856` 成功；latest manifest 指向 0.184.0（code 185，size 11,760,522，sha256 3fb4d7a5…）。

### 未做 / 限制

- 扫描器非完整 JSON 解析器；空对象嵌套/深度过大回退原串未测；仅参数 Text 改 pretty；未验证展开后完整参数；无着色/折叠。

## 2026-12-20 · 第 188 轮 — 错误态验收尝试：airplane/wifi 离线未触发（v0.185.0）

### 本轮完成

- 尝试 cmd connectivity airplane-mode enable → 重启 → dump 仍显示 OK 对话/完整历史，无错误提示；
  svc wifi disable → 等 3s 仍显示同一对话，logcat 仅 GMS SERVICE_DISABLED，无 Dsh 连接错误。
- 判断 emulator→host 10.0.2.2:53999 走虚拟以太网，airplane/wifi 开关无法切断。恢复 wifi enable、airplane disable →
  force-stop/restart → OK 对话、10 轮12步、221.2K tok 缓存命中81%。未得到错误态截图。文档 ACCEPT-ERROR-PROBE.md。
- 无代码改动；README v0.185.0/code186；v0.185.0（versionCode 186）已发布：workflow run `50530528412` 成功；latest manifest 指向 0.185.0（code 186，size 11,760,522，sha256 ec5924b9…）。

### 未做 / 限制

- accept-screens 错误态仍 pending；未停 host / 未改 host 地址/端口/虚拟以太网；不能推断真实断线时 UI 行为。

## 2026-12-20 · 第 189 轮 — 验收：1.3 字号 + dark 组合 2 屏（v0.186.0）

### 本轮完成

- font_scale 1.3 + night yes → 重启 → dark/11-chat-1.3.png（聊天 1.3 字号深色：用户气泡、2 项摘要、已完成14秒、
  hello attachment 代码块；composer 占位截断、无重叠）→ 点 69,66 → dark/12-sidebar-1.3.png（侧栏 1.3 深色，标题 ellipsis）。
- 恢复 font_scale 1.0 + night no → 重启 → settings 输出 1.0，Night mode: no。更新 ACCEPT-DARK-THEME.md。
- 无代码改动；README v0.186.0/code187；v0.186.0（versionCode 187）已发布：首次 workflow 因 Maven Central 429 失败，rerun 成功；latest manifest 指向 0.186.0（code 187，size 11,760,522，sha256 7570ad5f…）。

### 未做 / 限制

- 只 chat/sidebar 的 1.3+dark；右栏/dialogs/terminal/plugins 的 1.3+dark 与小屏+dark 仍未测。

## 2026-12-20 · 第 190 轮 — 交接快照文档（v0.187.0）

### 本轮完成

- 新增 docs/HANDOFF-2026-12-20.md：当前 v0.186.0/code187（本轮 bump 到 0.187.0 前）、仓库/发布流程（含 429 rerun）、
  emulator 状态（font1.0/night no，e432167d running/9a9e exited）、最新完成（插件搜索、终端 Ctrl、工具详情 badge+pretty）、
  仍未完成（gap-settings/files/terminal/motion/tools/accept-screens/plugins 安装移除）、常用 UI 坐标/输入坑/验证配方。
- README 状态更新到 v0.187.0/第190轮 + HANDOFF 链接；README 测试数保持 46。
- 无代码改动；v0.187.0（versionCode 188）已发布：workflow run `50532184881` 成功；latest manifest 指向 0.187.0（code 188，size 11,760,522，sha256 e9f0a364…）。

### 未做 / 限制

- 只是交接文档，无功能/验收新增；仍缺项见 HANDOFF 与 timeline 的 8 个 pending。

## 2026-12-20 · 第 191 轮 — UI 冒烟自动化脚本（v0.188.0）

### 本轮完成

- 新 tools/ui-smoke.mjs：Node 调 adb -s emulator-5556：force-stop/start → uiautomator dump → 文本断言；
  清屏左栏/右栏入口，失败 exit 1。
- 本轮运行输出：PASS chat（对话/轨迹/OK）→ PASS left-sidebar（插件/自动化任务/新会话/工作区）→
  PASS right-sidebar-start（工作区文件/新建终端/更多工具）→ UI-SMOKE PASSED，exit=0。脚本最后重启 app 留在 chat。
- 文档 UI-SMOKE.md（用法/断言/限制）；README v0.188.0/code189 + 文档链接；v0.188.0（versionCode 189）已发布：workflow run `50532844556` 成功；latest manifest 指向 0.188.0（code 189，size 11,760,522，sha256 b6f14452…）。

### 未做 / 限制

- 只 3 屏静态文本 contains；不覆盖视觉像素/颜色/动效/更多页/键盘/错误态/无障碍；未接 CI；只运行过 1 次 PASS。

## 2026-12-20 · 第 192 轮 — UI 冒烟脚本扩到 6 屏（v0.189.0）

### 本轮完成

- tools/ui-smoke.mjs 追加 3 步：plugins（左栏→插件150,360→本机插件/插件包/已启用）、
  more-menu→settings（左栏→更多145,2332→设置110,2000→设置/通用设置/模型/Agent 预设/语言）、
  automation（左栏→200,450→自动化任务/新建/已开启/已暂停）；共 7 个断言标签（含 more-menu）。
- 本轮运行：7 个 PASS → UI-SMOKE PASSED exit0（chat、left-sidebar、right-sidebar-start、plugins、more-menu、settings、automation）。
- 更新 UI-SMOKE.md（6 入口/输出/限制）；README v0.189.0/code190；v0.189.0（versionCode 190）已发布：workflow run `50533516495` 成功；latest manifest 指向 0.189.0（code 190，size 11,760,522，sha256 6b7a6436…）。

### 未做 / 限制

- 仍只静态文本 contains；不覆盖视觉/颜色/动效、terminal/dialog/file list/键盘/错误态/无障碍；未接 CI；未做失败注入。

## 2026-12-20 · 第 193 轮 — UI 冒烟脚本再扩 files / terminal 到 8 入口 9 PASS（v0.190.0）

### 本轮完成

- tools/ui-smoke.mjs 追加：files（重启→右栏→工作区文件500,930→ 文件 / __pycache__ / 搜索文件）与
  terminal（重启→右栏→running e432167d 卡500,1660→ 终端 / Microsoft Windows / Ctrl+C / 关闭终端标签）。
- 本轮运行 9 个 PASS（chat/left-sidebar/right-sidebar-start/plugins/more-menu/settings/automation/files/terminal）→ UI-SMOKE PASSED exit0。
- 更新 UI-SMOKE.md（8 入口、步骤、输出、坐标依赖）；README v0.190.0/code191；v0.190.0（versionCode 191）已发布：workflow run `50534399377` 成功；latest manifest 指向 0.190.0（code 191，size 11,760,522，sha256 41986843…）。

### 未做 / 限制

- 仍静态文本 contains；不覆盖视觉/颜色/动效/dialog详情/键盘/错误态/无障碍；未接 CI/失败注入；
  files 依赖 __pycache__，terminal 依赖 e432167d 卡与 Microsoft Windows 文本。

## 2026-12-20 · 第 194 轮 — 动效：5x animator scale 录屏抓到开启动画 37 中间帧（v0.191.0）

### 本轮完成

- animator_duration_scale 5 → 重启 → screenrecord 360x800 1.5M 6s，睡1.2s tap(69,66) → 视频
  docs/reference/android-videos/v0.191-motion-open5x-360x800.mp4（450,110 bytes）→ 恢复 scale1 并重启。
- imageio 读 146 帧；ffmpeg showinfo 144 PTS；亮度采样 (330,400)：49–85 帧共有 11 个不同亮度（253→170→159→146→143→139→137→132→130→128→126），
  PTS 49=2.7506s → 85=3.7044s（5x 放慢下约 0.954s）；保存 9 张代表帧 docs/reference/android-screens/motion-open5x/open-*.png
  （open-060 目视半开侧栏 + 变暗 scrim）。
- 文档 MOTION-OPEN5X.md；README 加链接；v0.191.0（versionCode 192）已发布：workflow run `50535146280` 成功；latest manifest 指向 0.191.0（code 192，size 11,760,522，sha256 1250b849…）。

### 未做 / 限制

- 5x 放慢不能推断正常 300ms/easing；只侧栏开启一条；菜单 fade/tab/dialog/关闭（旧13帧）/滚动未录；帧数/PTS 差2；
  单点亮度无逐像素diff；accept-motion 仍 pending。

## 2026-12-20 · 第 195 轮 — UI 冒烟加轨迹工具详情 dialog（10 PASS，v0.192.0）

### 本轮完成

- tools/ui-smoke.mjs 追加第 9 步：重启→轨迹 tab (230,160)→等800ms→tap(60,685)→等700ms→
  check trajectory-tool-detail（工具调用详情 / 读取 / 复制 / 关闭）→ 最后重启留 chat。
- 本轮运行 10 个 PASS（前9 + trajectory-tool-detail）→ UI-SMOKE PASSED exit0；UI-SMOKE.md 更新（步骤/输出/限制）。
- README v0.192.0/code193；v0.192.0（versionCode 193）已发布：workflow run `50535880345` 成功；latest manifest 指向 0.192.0（code 193，size 11,760,522，sha256 76235cb0…）。

### 未做 / 限制

- 只加一条轨迹详情断言；仍含静态文本 contains；不覆盖对话摘要 ToolDetailsDialog、文件预览内容、输入/键盘、错误态、无障碍；未接 CI。

## 2026-12-20 · 第 196 轮 — ToolDetailsDialog 加「复制」全部详情（v0.193.0）

### 本轮完成

- ChatScreen 新 internal toolDetailsAsText(details)（name/失败/参数 pretty/结果或错误输出）；ToolDetailsDialog 用 LocalClipboardManager
  加复制/已复制 Text（accent→labelTertiary）；新单测（第3个）→ 47 条单测通过。
- 真机安装重启 → 摘要 y1528 → 点 (500,1560) 打开 dialog → dump 复制 CLICK @[706,601][809,722]、关闭 @[809..935] → 点 (755,660) →
  dump 已复制 CLICK @[682,601][809,722]；截图 chat-v159-tool-details-copy-all.png；重启留 chat。
- 文档 TOOL-COPY-ALL.md；README v0.193.0/code194（测试数 47）；v0.193.0（versionCode 194）已发布：workflow run `50536647629` 成功；latest manifest 指向 0.193.0（code 194，size 11,760,522，sha256 870d5da0…）。

### 未做 / 限制

- 未回读剪贴板实际文本（只 UI 状态 + helper 单测）；纯文本拼接非结构化 JSON；已复制无 Toast/超时；
  轨迹 dialog 的复制仍是原 entry.detail 未统一；未测系统粘贴。

## 2026-12-20 · 第 197 轮 — UI 冒烟再加对话摘要 dialog + 复制 → 13 PASS（v0.194.0）

### 本轮完成

- tools/ui-smoke.mjs 追加第 10 步：重启→等4s→断言 chat-process-summary（已搜索代码 / 2 项 ›）→tap(500,1560)→等700ms→
  断言 tool-details-dialog（工具调用详情/2 项/搜索/读取/复制/关闭）→tap(755,660)→等300ms→断言 tool-details-copied（已复制）→重启留 chat。
- 本轮 13 个 PASS → UI-SMOKE PASSED exit0；UI-SMOKE.md 更新（步骤/输出/限制标注坐标依赖）。
- README v0.194.0/code195；v0.194.0（versionCode 195）已发布：workflow run `50537415127` 成功；latest manifest 指向 0.194.0（code 195，size 11,760,522，sha256 6851c59f…）。

### 未做 / 限制

- 仍文本 contains；不覆盖视觉/颜色/动效/键盘/错误态/无障碍；未接 CI/失败注入；
  依赖重启后摘要位置 (500,1560) 与复制按钮 (755,660)，会话/文案/文案变化需改脚本。

## 2026-12-20 · 第 198 轮 — 验收：360×640dp 小屏 + dark 2 屏（v0.195.0）

### 本轮完成

- wm size 720x1280 + density 320（360×640dp）+ night yes → 重启 → dark/13-chat-small-360x640.png（720×1280）：
  chat 深色、用户气泡、2 项摘要、已完成14秒、hello attachment 代码块、composer 占位截断、底部 10 轮 12 步/221.2K tok 正常。
- tap (46,48) 小屏缩放 opener → dark/14-sidebar-small-360x640.png：deepseek/HARNESS、新会话、插件/自动化任务等深色可读。
- 恢复 wm size reset→1080x2400、wm density reset→420、night no；重启读回 Night mode: no。更新 ACCEPT-DARK-THEME.md。
- 无代码改动；README v0.195.0/code196；v0.195.0（versionCode 196）已发布：workflow run `50538007771` 成功；latest manifest 指向 0.195.0（code 196，size 11,760,522，sha256 a2694b99…）。

### 未做 / 限制

- 仅 chat/sidebar 小屏+dark；其它页小屏 dark、小屏 1.3+dark 仍未测。

## 2026-12-20 · 第 199 轮 — 验收：小屏 + dark 再 1 屏 plugins（v0.196.0）

### 本轮完成

- wm 720x1280+density320+night yes → 重启 → tap 46,48 → 插件 110,275 → 等 1.5s →
  dark/15-plugins-small-360x640.png：标题/副标题/刷新/添加/选择添加方式、搜索占位、本机 239/208/31、插件包 29/2/0、
  多个 bundle 卡与开关深色可读（desc 添加插件/刷新/选择添加方式可见）。
- 恢复 wm reset→1080x2400、density reset→420、night no、重启；输出确认。更新 ACCEPT-DARK-THEME.md（小屏第 3 屏）。
- 无代码改动；README v0.196.0/code197；v0.196.0（versionCode 197）已发布：workflow run `50538548551` 成功；latest manifest 指向 0.196.0（code 197，size 11,760,522，sha256 5f6a4681…）。

### 未做 / 限制

- 小屏 dark 仅 chat/sidebar/plugins；settings/automation/right-sidebar/files/terminal/dialog/keyboard 的小屏 dark 与小屏 1.3+dark 未测。

## 2026-12-20 · 第 200 轮 — 验收：小屏 + dark 再 2 屏 automation / settings（v0.197.0）

### 本轮完成

- wm 720x1280+density320+night yes → 重启 → 46,48 → 自动化 140,343 → dark/16-automation-small-360x640.png：
  自动化标题/新建/选择创建方式/已开启/已暂停；重启 → 46,48 → 更多111,1225 → 菜单 设置 @[48,960][106,1000] → 点 77,980 →
  dark/17-settings-small-360x640.png：设置/打开配置文件/关闭/通用设置/模型 tabs 深色可读。
- 恢复 wm reset→1080x2400、density reset→420、night no、重启；输出确认。ACCEPT-DARK-THEME.md 更新（小屏 dark 5 屏）。
- 无代码改动；README v0.197.0/code198；v0.197.0（versionCode 198）已发布：workflow run `50539214224` 成功；latest manifest 指向 0.197.0（code 198，size 11,760,522，sha256 41520b9a…）。

### 未做 / 限制

- 小屏 dark 仅 chat/sidebar/plugins/automation/settings；右栏/files/terminal/dialog/keyboard 小屏 dark 与小屏 1.3+dark 未测。

## 2026-12-20 · 第 201 轮 — 验收：小屏 + dark 再 3 屏 right-sidebar / files / terminal（v0.198.0）

### 本轮完成

- wm 720x1280+density320+night yes → 重启 → 右栏 668,50 → dark/18-right-sidebar-small-360x640.png（开始/工作区文件/新建终端/继续已有终端2）；
  tap 300,710 → dark/19-files-small-360x640.png（文件标题/路径/刷新搜索/列表）→ 重启 右栏 → tap 300,1240 running 卡 →
  dark/20-terminal-small-360x640.png（终端标题/Windows 正文/Ctrl@1134/Esc@1134）。
- 第一次点 333,620 没中，覆盖为同一张图后改正 300,710 重截。恢复 wm reset/density reset/night no、重启确认。
- ACCEPT-DARK-THEME.md 更新（小屏 dark 8 屏）；无代码改动；README v0.198.0/code199；v0.198.0（versionCode 199）已发布：workflow run `50539863488` 成功；latest manifest 指向 0.198.0（code 199，size 11,760,522，sha256 e72fc18f…）。

### 未做 / 限制

- 小屏 dark 已 chat/sidebar/plugins/automation/settings/right-sidebar/files/terminal；dialog/keyboard 小屏 dark 与小屏 1.3+dark 未测。

## 2026-12-20 · 第 202 轮 — 验收：小屏 + dark 再 2 屏 tool-details dialog / keyboard（v0.199.0）

### 本轮完成

- wm720x1280+density320+night yes → 重启 → 摘要 @[108,616] / 2项 @[581,622] → tap 350,640 → 等700ms →
  dark/21-tool-details-small-360x640.png：工具调用详情 @[68,208]、复制 @[487,184][565,276]、关闭 @[565,184][661,280]、
  搜索 @[168,301]、读取 @[168,701]。
- keyevent4 关 dialog → tap 300,1060 → 键盘弹出（EditText 1015→465）→ dark/22-chat-keyboard-small-360x640.png
  （深色聊天+小屏 Gboard，composer 上移）。
- 恢复 wm reset→1080x2400、density reset→420、night no、重启确认。ACCEPT-DARK-THEME 更新（小屏 dark 10 屏）。
- 无代码改动；README v0.199.0/code200；v0.199.0（versionCode 200）已发布：workflow run `50540432270` 成功；latest manifest 指向 0.199.0（code 200，size 11,760,522，sha256 0cab8d4c…）。

### 未做 / 限制

- 只剩小屏 1.3+dark 未测；小屏 dark 已覆盖 chat/sidebar/plugins/automation/settings/right-sidebar/files/terminal/dialog/keyboard。

## 2026-12-20 · 第 203 轮 — 验收：小屏 + 1.3 字号 + dark 极端组合 2 屏（v0.200.0）

### 本轮完成

- wm720x1280+density320+font_scale1.3+night yes → 重启 → dark/23-chat-small-1.3.png：用户气泡、摘要（已读取文件… 2 项 ›）、
  已完成14秒、分支、已读取 upload-probe.txt 全文如下（折两行）、hello attachment 代码块；composer 占位截断、底部统计截断；
  无重叠但末尾大量省略。tap46,48 → dark/24-sidebar-small-1.3.png：商标放大/新会话/插件/自动化任务等可读无重叠。
- 恢复 font1.0、wm reset→1080x2400、density reset→420、night no、重启；读回 1.0/1080x2400/420/Night mode:no。
- ACCEPT-DARK-THEME.md 更新（小屏 1.3+dark chat/sidebar）；无代码改动；README v0.200.0/code201；v0.200.0（versionCode 201）已发布：workflow run `50541085785` 成功；latest manifest 指向 0.200.0（code 201，size 11,760,522，sha256 1979e323…）。

### 未做 / 限制

- 极端组合仅 chat/sidebar；摘要/composer/统计条因字号+宽度被 ellipsis 截断（未改布局）；其它页小屏 1.3+dark 未测。

## 2026-12-20 · 第 204 轮 — 交接快照刷新到 v0.201.0（docs-only）

### 本轮完成

- 重写 docs/HANDOFF-2026-12-20.md：同步到第 203 轮最新 v0.200.0/code201（run 50541085785，sha 1979e323…）、47 单测；
  补 182-203 进展（badge/pretty/复制、UI 冒烟 13 PASS、深色 24 屏、5x 开启动画 37 帧）、常见坐标（含小屏缩略
  opener/右栏/设置/文件卡/终端卡/摘要/复制）与下一步建议。
- README v0.201.0/code202 + HANDOFF 链接标题；无代码改动；v0.201.0（versionCode 202）已发布：workflow run `50541605837` 成功；latest manifest 指向 0.201.0（code 202，size 11,760,522，sha256 c99c7512…）。

### 未做 / 限制

- docs-only 交接刷新；8 个 timeline pending 未动（见 HANDOFF）；goal 不标 complete。

## 2026-12-20 · 第 205 轮 — 验收总览文档 + 最终质量门（v0.202.0，docs-only）

### 本轮完成

- 新增 docs/ACCEPTANCE-SUMMARY.md：明确「目标未全部达成」；列当前质量门（47 单测/lint/build/发布）、已有并验证概览、
  8 个 pending 缺口逐条、建议下一步。README 加链接；无代码改动；v0.202.0（versionCode 203）已发布：workflow run `50542103415` 成功；latest manifest 指向 0.202.0（code 203，size 11,760,522，sha256 7c681ce5…）。

### 未做 / 限制

- docs-only：没有新功能；8 个 pending 保持；不标 complete。

## 2026-12-20 · 第 206 轮 — README「仍未完成」清单刷新（v0.203.0，docs-only）

### 本轮完成

- README 的「仍未完成」长行重写：按当前实际拆分（settings 4 项 / files TIFF,xls / terminal 宽字符+细节 / plugins 安装移除添加 /
  tools 独立卡+read_image / 错误态+无障碍+其它页小屏1.3dark），并明确已做项（dark24、UI 冒烟13 PASS、开启5x37帧、badge/pretty/复制）；
  旧 STATUS-137 标为较旧，最新见 ACCEPTANCE-SUMMARY/HANDOFF。
- 无代码改动；README v0.203.0/第206轮；v0.203.0（versionCode 204）已发布：workflow run `50542770731` 成功；latest manifest 指向 0.203.0（code 204，size 11,760,522，sha256 bd297d19…）。

## 2026-12-20 · 第 207 轮 — 最终回归：UI 冒烟 13 PASS + 模拟器状态确认（v0.204.0，docs-only）

### 本轮完成

- 重跑 `node tools\ui-smoke.mjs` → 13 个 PASS → UI-SMOKE PASSED，exit 0。
- 读回 emulator：font_scale 1.0 / Physical size 1080x2400 / Physical density 420 / Night mode: no。
- 47 条单测 + assembleDebug + lintDebug 在 bump 前重跑通过；无代码改动；README v0.204.0/第207轮；
  v0.204.0（versionCode 205）已发布：workflow run `50543492526` 成功；latest manifest 指向 0.204.0（code 205，size 11,760,522，sha256 66e4a554…）。

### 未做 / 限制

- 只是最终回归证据；8 个 pending 仍未完成，goal 不标 complete。

## 2026-12-20 · 第 208 轮 — 发布产物 QA：下载 v0.204.0 APK 校验哈希/签名/包版本（v0.205.0，docs-only）

### 本轮完成

- 从 latest update.json 的 apkUrl 下载 v0.204.0 APK 到 .tmp/qa-02040.apk：SHA256 66e4a554… / 11,760,522 bytes 与 manifest 完全一致。
- apksigner verify --print-certs：证书 DN CN=DSH Web Native, OU=Android, O=ctomall, L=Local, ST=Local, C=CN；
  cert SHA-256 dbcdeaef… / SHA-1 480868de… / MD5 c9ca0336…。
- aapt2 dump badging：package dev.dsh.webnative versionCode 205 versionName 0.204.0；minSdk26 targetSdk36 compileSdk36。
- 新增 docs/QA-208.md；README v0.205.0/第208轮 + QA 链接；无代码改动；v0.205.0（versionCode 206）已发布：workflow run `50544145308` 成功；latest manifest 指向 0.205.0（code 206，size 11,760,522，sha256 f7d2fafa…）。

## 2026-12-20 · 第 209 轮 — 验收总览同步到 v0.205.0（v0.206.0，docs-only）

### 本轮完成

- 更新 docs/ACCEPTANCE-SUMMARY.md 的最近发布/QA 行：v0.205.0/code206 (run 50544145308, sha f7d2fafa…)；
  补 v0.204.0 APK 独立校验（QA-208：sha/size/证书 DN/aapt2 包版本）。
- README v0.206.0/第209轮；无代码改动；v0.206.0（versionCode 207）已发布：workflow run `50544631002` 成功；latest manifest 指向 0.206.0（code 207，size 11,760,522，sha256 edf594b1…）。

### 未做 / 限制

- docs-only 同步；8 pending 未动；goal 保持 active。

### 未做 / 限制

- 未把 release APK 装到 emulator（debug 验收包不同，避免扰动）；只校验资产哈希/签名/包版本；8 pending 仍未动。

### 未做 / 限制

- docs-only；8 个 pending 未变；goal 保持 active。

## 2026-12-20 · 第 210 轮 — 交接快照再同步到 v0.206.0（v0.207.0，docs-only）

### 本轮完成

- doc 头部/仓库发布现状更新为 v0.206.0 / code 207（run 50544631002，sha edf594b1…）、前序 v0.204 APK QA 通过、
  204-210 docs-only 收口说明；其余内容沿用 204 轮全量刷新（47 单测、dark24、UI smoke13 PASS、5x 开启37帧、小屏坐标）。
- README v0.207.0/第210轮；无代码改动；v0.207.0（versionCode 208）已发布：workflow run `50545066174` 成功；latest manifest 指向 0.207.0（code 208，size 11,760,522，sha256 d084cdc6…）。

### 未做 / 限制

- docs-only 同步；8 个 pending 仍未完成；goal 保持 active。

## 2026-12-20 · 第 211 轮 — 验收总览同步到 v0.207.0（v0.208.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 最近发布行 → v0.207.0/code208（run 50545066174，sha d084cdc6…）；补 204-210 docs-only 收口/无功能代码说明。
- README v0.208.0/第211轮；无代码改动；v0.208.0（versionCode 209）已发布：workflow run `50545745909` 成功；latest manifest 指向 0.208.0（code 209，size 11,760,522，sha256 53c758c5…）。

## 2026-12-20 · 第 212 轮（goal 第 100/100 轮）— 收口文档 CLOSEOUT-100（v0.209.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-100.md：明确目标未全部达成/goal 不 complete；收口时最新 v0.208.0/code209；47 单测 + debug/lint + UI 冒烟 13 PASS；
  QA-208 下载产物校验；模拟器状态；主要成果与 8 pending 摘要；继续接手入口（HANDOFF/ACCEPTANCE-SUMMARY/timeline tree）。
- README v0.209.0/第212轮；无代码改动；v0.209.0（versionCode 210）已发布：workflow run `50546289514` 成功；latest manifest 指向 0.209.0（code 210，size 11,760,522，sha256 85aebee3…）。

### 未做 / 限制

- 本轮仅收口文档；8 个 pending 未完成；没有声称目标完成；goal 保持 active（已到 100/100 自动轮上限）。

### 未做 / 限制

- docs-only 同步；8 pending 未动；goal 保持 active。

## 2026-12-20 · 第 101/120 轮（第 213 轮）— 终端 Ctrl 粘滞修饰：输入框失焦自动取消（v0.210.0）

### 本轮完成

- RightSidebarContent 加 import onFocusChanged；终端 BasicTextField modifier 加 onFocusChanged：!isFocused && ctrlArmed →
  ctrlArmed=false + log `ctrl modifier lost focus armed=false`。
- 真机：安装重启→右栏→e432167d 卡→ Ctrl@[52,2208] → 点 79,2232 armed=true（10:20:00.723）→ 点收起右栏 1027,63 →
  lost focus armed=false（10:20:01.528），回 chat。另测点标题/点Esc/back隐藏键盘不触发失焦（仍 armed 到 5s timeout），符合 Compose。
- 文档 TERMINAL-CTRL-MODIFIER-BLUR.md；README v0.210.0/code211；v0.210.0（versionCode 211）已发布：workflow run `50569933254` 成功；latest manifest 指向 0.210.0（code 211，size 11,760,522，sha256 26d23995…）。

### 未做 / 限制

- 仅真正失焦（收起侧栏）触发；点空白/隐藏 IME 不触发；无新增单测，仅真机 log；gap-terminal 仍缺宽字符/光标覆盖等。

## 2026-12-20 · 第 102/120 轮（第 214 轮）— 动效：正常速度开启录屏捕到 1 个中间帧（v0.211.0）

### 本轮完成

- 保持 animator_duration_scale=1；screenrecord 360x800 1.5M 6s，睡1.2s tap69,66 → 视频
  docs/reference/android-videos/v0.210-motion-open-normal-360x800.mp4（202,713 bytes，33 帧/2.52s/12.32fps）。
- 亮度 (330,400)：0–23 255 → 24 196 → 25–32 126；保存 open-023/024/025.png（motion-open-normal），
  open-024 目视侧栏约半滑出+scrim 变暗。证正常速度也非瞬切，但只有1中间帧不能算时长/easing。
- 文档 MOTION-OPEN-NORMAL.md；README v0.211.0/code212；v0.211.0（versionCode 212）已发布：workflow run `50570501143` 成功；latest manifest 指向 0.211.0（code 212，size 11,760,522，sha256 afdd13a1…）。

### 未做 / 限制

- 正常速度只有 1 个中间帧（12.32fps 丢帧多）；无法量化 300ms/easing；菜单 fade/tab/dialog/滚动未录；accept-motion pending。

## 2026-12-20 · 第 103/120 轮（第 215 轮）— 验收总览同步 v0.211.0 / Ctrl 失焦 / 正常速度动效（v0.212.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第215轮；最近发布→v0.211.0/code212（run 50570501143，sha afdd13a1…）；
  补 v0.210 Ctrl 失焦取消（真机收起右栏 lost focus）与 v0.211 正常速度开启 1 中间帧 255→196→126；
  gap-terminal 未完成项去掉失焦取消（留宽字符/非字母 Ctrl）；README v0.212.0/第215轮；无代码改动；
  v0.212.0（versionCode 213）已发布：workflow run `50571069806` 成功；latest manifest 指向 0.212.0（code 213，size 11,760,522，sha256 309a73a2…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal 保持 active。

## 2026-12-20 · 第 104/120 轮（第 216 轮）— 终端 Ctrl 粘滞修饰支持非字母控制键（v0.213.0）

### 本轮完成

- RightSidebarContent 新 internal terminalCtrlCharacter（A–Z 1–26 + space/@ NUL、[ESC、\28、]29、^30、_31、?127）
  与 terminalCtrlKeyName；onValueChange 改用 helper，`addition.isNotEmpty()` 且 key=trim.firstOrNull()?:first() 支持纯空格。
- 新 TerminalCtrlKeyTest → 48 条单测通过；assembleDebug。真机 attach e432 → 点 Ctrl → 点输入框 → input text "%s" →
  log armed=true → `ctrl modifier key Ctrl+Space sent seq=1 chars`；dump label 回 Ctrl。
- 文档 TERMINAL-CTRL-NONLETTER.md；README v0.213.0/code214（测试数 48）；v0.213.0（versionCode 214）已发布：workflow run `50571634151` 成功；latest manifest 指向 0.213.0（code 214，size 11,760,522，sha256 e8651c53…）。

### 未做 / 限制

- 只有 Ctrl+Space 真机验证；其它字符仅 helper 单测；无功能键/方向 Ctrl；仍缺宽字符/光标覆盖。

## 2026-12-20 · 第 105/120 轮（第 217 轮）— 交接与验收总览同步到 v0.213.0（v0.214.0，docs-only）

### 本轮完成

- HANDOFF 头部→第217轮/v0.214.0；发布现状→v0.213.0/code214（run 50571634151，sha e8651c53…）；
  单测 47→48（+TerminalCtrlKeyTest）；终端条目补 Ctrl 失焦+非字母控制键（Ctrl+Space 真机）；gap-terminal 同步。
- ACCEPTANCE-SUMMARY 头部→第217轮；最近发布→v0.213.0/code214；单测→48。README v0.214.0/第217轮；无代码改动；
  v0.214.0（versionCode 215）已发布：workflow run `50572166429` 成功；latest manifest 指向 0.214.0（code 215，size 11,760,522，sha256 e6dd80a4…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal 保持 active。

## 2026-12-20 · 第 106/120 轮（第 218 轮）— 验收：小屏+1.3+dark 再 1 屏 settings（v0.215.0）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 46,48 → 更多110,1228 → 设置86,980 → dark/25-settings-small-1.3.png：
  设置/打开配置文件/关闭/通用设置/模型/Agent预设 tabs、外观三选、语言中文；Agent 预设 tab 右缘被屏裁切，其它可读无重叠。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。ACCEPT-DARK-THEME.md 更新。
- 无代码改动；README v0.215.0/第218轮；v0.215.0（versionCode 216）已发布：workflow run `50572796122` 成功；latest manifest 指向 0.215.0（code 216，size 11,760,522，sha256 94d3172e…）。

### 未做 / 限制

- 极端组合仅 chat/sidebar/settings；其它页未测；Agent 预设 tab 裁切未改布局。

## 2026-12-20 · 第 107/120 轮（第 219 轮）— 修复小屏+1.3 settings tabs 裁切（v0.216.0）

### 本轮完成

- 根因：SettingsTabStrip tab Box 固定 width(108/121dp)；1.3 字号 Agent 预设 icon+text 超 121dp 被 clip。改 `.width(tab.width)` →
  `.widthIn(min = tab.width)`；已有 horizontalScroll Row 可变宽横滚。
- 真机：安装后 wm720x1280+density320+font1.3+night yes → settings 初始 Agent @[530,130][720,190]，swipe 620→300 y160 后
  `Agent 预设 @[272,130][462,190]` 宽190dp + 远程连接 @[528..681]；截图 dark/26-settings-small-1.3-tabs-scrolled.png 完整；
  覆盖重截 dark/25。恢复 font1.0/wm/density/night 确认。
- 文档 SETTINGS-TABS-WIDTH.md + ACCEPT-DARK-THEME 第219轮修复；README v0.216.0/code217；v0.216.0（versionCode 217）已发布：
  workflow run `50573357255` 成功（watch 期间一次 GitHub 502，复看成功）；latest manifest 指向 0.216.0（code 217，size 11,760,522，sha256 ec057592…）；48 单测 build/lint。

### 未做 / 限制

- 只验证小屏+1.3；初始视口仍不自动滚到选中 tab；更大字号/长语言更未测；其它页极端组合仍缺。

## 2026-12-20 · 第 108/120 轮（第 220 轮）— settings tabs 宽度修复后 UI 冒烟回归 13 PASS（v0.217.0，docs-only）

### 本轮完成

- 重跑 `node tools\ui-smoke.mjs` → 13 个 PASS → UI-SMOKE PASSED exit0（chat/left/right/plugins/more/settings/automation/files/terminal/
  trajectory-tool-detail/chat-process-summary/tool-details-dialog/tool-details-copied）。
- 确认 v0.216.0 的 widthIn 改动未破坏正常字号设置页/其它入口的文本断言；app 由脚本最后重启留 chat。
- 无代码改动；README v0.217.0/第220轮；v0.217.0（versionCode 218）已发布：workflow run `50574027602` 成功；latest manifest 指向 0.217.0（code 218，size 11,760,522，sha256 5a81a3d7…）。

### 未做 / 限制

- 仅 1 次 PASS；未新增断言；其它 pending 未动；goal 保持 active。

## 2026-12-20 · 第 109/120 轮（第 221 轮）— 修复小屏+1.3 plugins header 副标题裁切（v0.218.0）

### 本轮完成

- 218/219之后补测 plugins 极端组合发现副标题「安装、启用和配置插件」被裁切：PluginsHeader Box 固定 height(80.dp)。
- 改 PluginsContent：import heightIn；Box height(80.dp) → heightIn(min=80.dp)（1.0 字号仍80dp）。
- 真机：安装 → 小屏1.3dark → 插件(120,270) → dump 副标题 @[40,229][373,256] 高27 → 修复后 @[40,229][373,282] 高53；
  本机插件 y452→478；截图 dark/27-plugins-small-1.3.png 覆盖后目视副标题完整；恢复 1.0/wm/density/night 确认。
- 文档 PLUGINS-HEADER-HEIGHT.md + ACCEPT-DARK-THEME 第221轮；README v0.218.0/code219；v0.218.0（versionCode 219）已发布：
  workflow run `50574748326` 成功；latest manifest 指向 0.218.0（code 219，size 11,760,522，sha256 82f58cff…）；48 单测 build/lint。

### 未做 / 限制

- 只验证小屏1.3dark plugins；未逐一排查其它页固定高度 header；无新增测试；其它 pending 未动。

## 2026-12-20 · 第 110/120 轮（第 222 轮）— 修复小屏+1.3 automation 筛选条「全部」裁切（v0.219.0）

### 本轮完成

- 补测 plugins 后 automation 极端组合发现旧 dark/28 「全部」只露「全」：筛选 Row 无横滚/height 固定。
- 改 AutomationContent.kt：import horizontalScroll；Row fillMaxWidth().horizontalScroll(rememberScrollState()).heightIn(min=28.dp)；
  chip .height(28.dp)→.heightIn(min=28.dp)。
- 真机：安装 → wm720x1280+density320+font1.3+night yes → 自动化(150,339) → dump 初始 全部 @[597,264][662,324]（宽65完整）；
  覆盖 dark/28；swipe 620→300 y292 后 全部 @[565..642] 仍全可见，截图 dark/29-automation-small-1.3-tabs-scrolled.png。
  恢复 font1.0/wm/density/night 确认。
- 文档 AUTOMATION-FILTER-SCROLL.md + ACCEPT-DARK-THEME；README v0.219.0/code220；v0.219.0（versionCode 220）已发布：
  workflow run `50575361345` 成功；latest manifest 指向 0.219.0（code 220，size 11,760,522，sha256 481c5606…）；48 单测 build/lint。

### 未做 / 限制

- 仅 automation 首屏极端组合；详情/创建对话框等未测；无新增测试；其它 pending 未动。

## 2026-12-20 · 第 111/120 轮（第 223 轮）— 验收：小屏+1.3+dark right-sidebar（v0.220.0，无新问题）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 右栏 opener668,50 → dark/30-right-sidebar-small-1.3.png。
- 目视/ dump：开始/工作区文件/新建终端/继续已有终端2/全部2 运行中1 已结束1 chips/卡片完整，大字号无裁切或重叠；
  底部第二张 cmd.exe 卡被屏幕边缘截但可滚。恢复 font1.0/wm/density/night 确认。
- ACCEPT-DARK-THEME.md 记录（dark 30 PNG；小屏+1.3dark 现 chat/sidebar/settings/plugins/automation/right-sidebar）；无代码改动。
- README dark 屏数 25→30；README v0.220.0/第223轮；v0.220.0（versionCode 221）已发布：workflow run `50575873959` 成功；latest manifest 指向 0.220.0（code 221，size 11,760,522，sha256 fff48f3f…）。

### 未做 / 限制

- 仅 right-sidebar 极端组合；files/terminal/dialog/keyboard 小屏1.3dark 未测；错误态/无障碍 pending。

## 2026-12-20 · 第 112/120 轮（第 224 轮）— 验收：小屏+1.3+dark files（v0.221.0，无新问题）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 右栏668,50 → 工作区文件300,705 → 等1.3s →
  dark/31-files-small-1.3.png。dump 文件@[78,14][107,63]/关闭文件标签 desc/新建标签页 desc/退出全屏/收起右栏/
  path row/刷新@[608,98]/搜索文件@[664,98]。
- 目视：文件tab/close×/长 path ellipsis/文件列表可读，未发现新问题；恢复 1.0/wm/density/night 确认。
  ACCEPT-DARK-THEME 记录；dark 31 PNG。无代码改动；README v0.221.0/第224轮；v0.221.0（versionCode 222）已发布：workflow run `50576441631` 成功；latest manifest 指向 0.221.0（code 222，size 11,760,522，sha256 0aa1de83…）。

### 未做 / 限制

- 仅 files 极端组合；terminal/dialog/keyboard 小屏1.3dark 未测；错误态/无障碍 pending。

## 2026-12-20 · 第 113/120 轮（第 225 轮）— 验收：小屏+1.3+dark terminal（v0.222.0）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 右栏668,50 → 运行中 chip250,1070 → dump cmd.exe running e432 → tap300,1160 attach →
  dark/32-terminal-small-1.3.png：终端标题/正文折行/Ctrl@[40,1129]/Esc@[146,1129]/输入占位可见；
  右侧若干键条在屏外属横滚（正常字号已验）；无重叠/异常；含 ^@ 残留。
- 恢复 font1.0/wm/density/night 确认。ACCEPT-DARK-THEME 更新（dark 32 PNG）。无代码改动；README v0.222.0/第225轮；
  v0.222.0（versionCode 223）已发布：workflow run `50576983549` 成功；latest manifest 指向 0.222.0（code 223，size 11,760,522，sha256 185f70a3…）。

### 未做 / 限制

- 小屏1.3dark 只剩 dialog/keyboard 未测；错误态/无障碍 pending；键条需横滑查看右边按键。

## 2026-12-20 · 第 114/120 轮（第 226 轮）— 小屏+1.3+dark dialog/keyboard，发现并修 composer 发送键被挤出（v0.223.0）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 摘要 [108,491]/2项 → tap350,525 → dark/33-tool-details-small-1.3.png：
  工具调用详情@[68,112]/复制[462,95]/关闭[557,95]/搜索@[189,220]/读取@[189,721] 完整无裁切。
- keyevent4 → tap composer 300,1060 → 键盘弹出；旧 dark/34 + dump 发现发送按钮被挤出（无发送消息节点）。
  修 ChatScreen ComposerCard 底 Row：Spacer(weight1f)+ModelTrigger → Box(weight1f, CenterEnd){ModelTrigger}。重装验证后 dump：
  添加文件[64,606][96,638]、访问模式[128,606][160,638]、DeepSeek-V4.1-Flash[244,596][554,649]、发送消息[610,606][642,638]；
  覆盖 dark/34。恢复正常状态；普通字号 UI 冒烟重跑 13 PASS。
- 文档 COMPOSER-SEND-BUTTON-EXTREME.md + ACCEPT-DARK-THEME 26轮；README v0.223.0/code224；v0.223.0（versionCode 224）已发布：workflow run `50577769484` 成功；latest manifest 指向 0.223.0（code 224，size 11,760,522，sha256 dfcd2c0a…）。

### 未做 / 限制

- 只验证 small+1.3dark 的 keyboard；更极端字号/更短屏未测；无新增单测；其它 pending 未动。

## 2026-12-20 · 第 115/120 轮（第 227 轮）— 验收总览/交接同步到 v0.223.0（v0.224.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第227轮；最近发布→v0.223.0/code224（run 50577769484, sha dfcd2c0a…）；48 单测（修正残留47）；
  dark 24→34 屏；补 v0.216-0.223 小屏1.3布局修复说明和 GitHub 502 注记。
- HANDOFF 头部→v0.224.0；发布现状→v0.223.0/code224；列 v0.216-0.223 布局修复。
- README v0.224.0/第227轮；无代码改动；v0.224.0（versionCode 225）已发布：workflow run `50578223859` 成功；latest manifest 指向 0.224.0（code 225，size 11,760,522，sha256 d5504637…）。

### 未做 / 限制

- docs-only 同步；8 pending 未变；goal 保持 active（115/120）。

## 2026-12-20 · 第 116/120 轮（第 228 轮）— v0.224.0 发布 APK 下载校验（v0.225.0，docs-only）

### 本轮完成

- 从 latest manifest 下载 .tmp/qa-02240.apk：SHA256 d5504637… / 11,760,522 bytes 与 manifest 一致。
- apksigner：证书 DN CN=DSH Web Native, OU=Android, O=ctomall, L=Local, ST=Local, C=CN；cert SHA256 dbcdeaef… 同 v0.204；
  aapt2：dev.dsh.webnative versionCode 225 versionName 0.224.0；minSdk26 target36 compile36。
- docs/QA-228.md；README v0.225.0/第228轮 + QA 链接；无代码改动；v0.225.0（versionCode 226）已发布：workflow run `50578754961` 成功；latest manifest 指向 0.225.0（code 226，size 11,760,522，sha256 3f02825a…）。

### 未做 / 限制

- 未安装 release APK 到 emulator（只校验下载产物）；8 pending 未动；goal 保持 active。

## 2026-12-20 · 第 117/120 轮（第 229 轮）— 验收总览同步 v0.225.0 / QA-228（v0.226.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第229轮；最近发布→v0.225.0/code226（run 50578754961，sha 3f02825a…）；
  补 v0.224.0 APK 独立校验（QA-228：sha d5504637…/size/证书/aapt2）。
- README v0.226.0/第229轮；无代码改动；v0.226.0（versionCode 227）已发布：workflow run `50579242784` 成功；latest manifest 指向 0.226.0（code 227，size 11,760,522，sha256 2bca616f…）。

### 未做 / 限制

- docs-only 同步；8 pending 未动；goal 保持 active。

## 2026-12-20 · 第 118/120 轮（第 230 轮）— 最终复验：UI 冒烟 13 PASS / git / emulator 状态（v0.227.0，docs-only）

### 本轮完成

- node tools/ui-smoke.mjs → 13 PASS/UI-SMOKE PASSED exit0；读回 font_scale1.0 / 1080x2400 / 420 / Night mode no；
  git status clean；git describe → v0.226.0；48 单测在最近 bump 通过。
- 新增 docs/FINAL-VERIFICATION.md；README v0.227.0/第230轮 + 链接；无代码改动；v0.227.0（versionCode 228）已发布：workflow run `50580024459` 成功；latest manifest 指向 0.227.0（code 228，size 11,760,522，sha256 8637a374…）。
- 目标仍未达成：8 pending 保持，goal active。

### 未做 / 限制

- docs-only 复验；未新增功能；尚余 2 个自动轮后到 120 上限。

## 2026-12-20 · 第 119/120 轮（第 231 轮）— HANDOFF 同步 v0.227.0（v0.228.0，docs-only）

### 本轮完成

- HANDOFF 头部→第231轮/v0.228.0；截至第230轮 v0.227.0/code228（run 50580024459，sha 8637a374…）；前序小屏修复/dark34/48 单测；
  最终复验已记录。README v0.228.0/第231轮 + HANDOFF 链接文本；无代码改动；v0.228.0（versionCode 229）已发布：workflow run `50580531949` 成功；latest manifest 指向 0.228.0（code 229，size 11,760,522，sha256 788e220e…）。

### 未做 / 限制

- docs-only 同步；8 pending 未动；goal active（119/120），下一轮为最后一轮自动轮。

## 2026-12-20 · 第 120/120 轮（第 232 轮）— 自动轮上限收口：目标未全达、8 pending 保留（v0.229.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-120.md：结论目标未全部达成/不算全量完成；已发布状态、48单测/UI冒烟13/dark34屏、复启后101-120轮
  实际改动（Ctrl非字母、正常速度动效、settings tabs/plugins header/automation filter/composer 发送键修复）、8 pending 清单、下一步。
- ACCEPTANCE-SUMMARY 加 CLOSEOUT-120 链接；README v0.229.0/第232轮 + 链接；无代码改动；v0.229.0（versionCode 230）已发布：
  workflow run `50580961740` 成功；latest manifest 指向 0.229.0（code 230，size 11,760,522，sha256 ae54fdf6…）。
- goal 不标 complete；roundsStarted 120 / max120 已用尽，但 objective 仍未达成。

### 未做 / 限制

- docs-only；8 个 timeline pending 未完成（settings/files/terminal/motion/tools/accept-screens/accept-motion/plugins）；需人工或新会话接手。

## 2026-12-20 · 第 121/140 轮（第 233 轮）— 插件页 installBundle API + 安装插件包对话框（v0.230.0）

### 本轮完成

- DshApiClient 加 pluginInstallBundle(spec) → rpc pluginManager/installBundle {spec, options:{}}；返回 JSONObject。
- PluginsContent：PluginsHeader(onAdd)（+ 与下拉不再 no-op）；PluginInstallDialog（输入 npm 包名/本地路径、取消/安装、busy 禁用、消息）；
  installBundle 校验空输入→「请输入包名或本地路径」；成功后关闭/清输入/pluginActionMessage/refreshKey++ 重载；异常显示安装失败。
- 真机：安装后侧栏69,66→插件150,360→dump 添加插件@[879,221][921,263]→tap900,242→dialog 标题/说明/取消/安装/EditText[194,1199][886,1325]；
  空输入 tap 安装 → 提示 @[162,1300][485,1348] 不关闭；取消回插件清单239；截图 plugin-install-dialog-1080.png；重启回 chat。
- 文档 PLUGIN-INSTALL-DIALOG.md；README v0.230.0/code231 + 链接；v0.230.0（versionCode 231）已发布：workflow run `50589846347` 成功；latest manifest 指向 0.230.0（code 231，size 11,760,522，sha256 328ccea9…）。
- **未实际调用成功安装**（避免改参考 host profile）；无 removeBundle/requestId 进度/cancel；48 单测 build 通过。

### 未做 / 限制

- 安装成功路径/返回值/15s timeout 未真机确认；gap-plugins 仍 pending（removeBundle/选项/进度等）。

## 2026-12-20 · 第 122/140 轮（第 234 轮）— 插件安装失败路径真机验证 + 修正结果判定（v0.231.0）

### 本轮完成

- 在 dialog 输入无效 spec（Gboard 把 definitelymissingplugin 拆成 `definitely missing plugin`）实际调用 installBundle；
  host 同步返回 application=failed / stage=install / changed=false / packageResult exitCode1（pnpm 非内部命令，参考 host PATH 缺 pnpm）。
- 发现首版 UI 误把 application=failed 当成功；修 PluginsContent installBundle 结果判定：failed 或 exitCode!=0 → 留在 dialog，
  addMessage=`安装失败（install / failed / exit 1）` + Log.w。修复后 dump 同文案 @[162,1300][681,1348]，dialog 不关闭。
- 截图 plugin-install-error-1080.png；重启回 chat。PLUGIN-INSTALL-DIALOG.md 补失败路径；README v0.231.0/code232；
  v0.231.0（versionCode 232）已发布：workflow run `50590695661` 首次 Maven 429，gh run rerun --failed 后成功；latest manifest 指向 0.231.0（code 232，size 11,760,522，sha256 5f29557f…）。仍无成功安装证据（host 无 pnpm）。

### 未做 / 限制

- 修复错误成功判定；removeBundle/成功安装/进度取消仍缺；48 单测/lint/build。

## 2026-12-20 · 第 123/140 轮（第 235 轮）— 验收总览/交接同步插件安装进展（v0.232.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第235轮；最近发布→v0.231.0/code232（run 50590695661，sha 5f29557f…）；记复启 max140 与
  v0.230/0.231 installBundle 对话框/失败判定进展；gap-plugins 仍缺成功安装/removeBundle 等。
- HANDOFF 头部→第235轮/v0.232.0；发布现状→v0.231.0/code232；记录插件安装进展。
- README v0.232.0/第235轮 + 仍未完成行更新（dark34、插件安装进展）；无代码改动；v0.232.0（versionCode 233）已发布：workflow run `50591611426` 成功；latest manifest 指向 0.232.0（code 233，size 11,760,522，sha256 fc78342e…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（123/140）。

## 2026-12-20 · 第 124/140 轮（第 236 轮）— 验收：小屏+1.3+dark 插件安装对话框（v0.233.0）

### 本轮完成

- 复启新功能 PluginInstallDialog 补极端组合：wm720x1280+density320+font1.3+night yes → 重启 → 46,48（首次 tap 未开）→
  重新 dump 侧栏 插件@[84,246][161,296]→tap122,270 → 添加插件 DESC @[567,168][599,200] → tap583,184 → dark/35-plugin-install-dialog-small-1.3.png。
- dump：安装插件包 @[72,418][279,479]、说明 @[72,495][648,636]、取消 @[414,789][485,842]、安装 @[549,789][620,842]；
  目视 placeholder/标题/说明/按钮完整无裁切。
- 恢复 font1.0/wm/density/night 确认。ACCEPT-DARK-THEME 更新 dark35 PNG。无代码改动；README v0.233.0/第236轮 + 屏数；
  v0.233.0（versionCode 234）已发布：workflow run `50592167557` 成功；latest manifest 指向 0.233.0（code 234，size 11,760,522，sha256 22265c57…）。

### 未做 / 限制

- 仅对话框的极端组合；无成功安装/错误态/无障碍；其它 pending 未动。

## 2026-12-20 · 第 125/140 轮（第 237 轮）— read_image 结果 schema 调查（v0.234.0，docs-only）

### 本轮完成

- 解压参考 host 会话 zstd 记录：read_image 的 tool/result message.content 有两个 part：text（<path>/<type>image/<content> 尺寸字节）
  + `{type:"image", attachment:{attachmentId:"sha256:…", mediaType:"image/png", bytes, width, height, name}}`（不是 base64）。
- 现 contentText 只拼接 type=text 文本，ToolCallDetail 无 attachment 字段 → read_image 只显示元数据，无图像预览；
  asar 方法名搜不到按 attachmentId 取 bytes 的明显 RPC；待验证 workspaceFilesReadBytes(sessionId, originalPath) 或 attachment route。
- 新增 docs/READ_IMAGE-RESEARCH.md（下一步建议）；未改代码（不猜实现）；README v0.234.0/第237轮 + 链接；
  v0.234.0（versionCode 235）已发布：workflow run `50592800472` 成功；latest manifest 指向 0.234.0（code 235，size 11,760,522，sha256 39305584…）。

### 未做 / 限制

- 仅调查；gap-tools read_image 图像预览仍未实现；48单测/lint/build。

## 2026-12-20 · 第 126/140 轮（第 238 轮）— read_image 工具结果图片预览实现（v0.235.0）

### 本轮完成

- DshModels 新 DshImageAttachment；DshHistoryMapper.contentImages 解析 image part attachment（+text 的 <path>）→ ToolCallDetail.images；
  DshApiClient.sessionReadAttachment 调 session/attachment {request:{sessionId,attachment}} base64 解码；ChatScreen 传 connection/scope
  到 dialog/card，新 ToolImagePreview BitmapFactory decode + Image 高 ≤220dp，含加载/失败文案。
- 首次直传 {sessionId,attachment} 得 gateway arguments-invalid missing request → 改 request 包裹。
- 真机：workspace 临时 home（home.png 副本）→ chat 分段输入 read image home → agent 调 read_image（4项）→ 点摘要滑到 read_image：
  log `session/attachment ok: image/png bytes=26437 decoded=true`；dump `DESC=工具图片 f1b3… @[183,1273][897,1851]`；
  截图 docs/reference/android-screens/read-image-preview.png 中真实显示终端截图。移除临时 home 并重启。
- 文档 READ_IMAGE-PREVIEW.md；README v0.235.0/第238轮 + 链接；v0.235.0（versionCode 236）已发布：workflow run `50593855410`
  首次 Maven 429，gh run rerun --failed 两次后成功；latest manifest 0.235.0（code 236，size 11,776,906，sha256 73f7b519…）。

### 未做 / 限制

- 仅单图/当前会话验证；无缩放/多图/重试展示；无新增单测；gap-tools 其它项仍 pending。

## 2026-12-20 · 第 127/140 轮（第 239 轮）— 验收总览/交接同步 v0.235.0 read_image 预览（v0.236.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第239轮；最近发布→v0.235.0/code236（run 50593855410，sha 73f7b519…，size 11,776,906）；
  记录 v0.233 小屏1.3dark 安装对话框 / v0.234 schema / v0.235 read_image 图片预览（log bytes26437 decoded=true）。
- HANDOFF 头部→第239轮/v0.236.0；发布现状→v0.235.0/code236、Maven429重跑；HANDOFF 同步 read_image 预览与 dark35。
- README v0.236.0/第239轮 + HANDOFF 链接文本；无代码改动；v0.236.0（versionCode 237）已发布：workflow run `50595225779` 成功；latest manifest 0.236.0（code 237，size 11,776,906，sha256 38f1884c…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（127/140）。

## 2026-12-20 · 第 128/140 轮（第 240 轮）— 插件安装对话框：安装后启用选项（v0.237.0）

### 本轮完成

- DshApiClient.pluginInstallBundle(spec, enabled=true) 把 options 变为 {"enabled": enabled}；
  PluginsContent addEnabled 状态（每次打开 true）、PluginInstallDialog 勾选行「安装后启用：是/否」（点击切换，busy 禁用），
  API 调用传入。
- 真机：安装 restart → 侧栏69,66→插件150,360→+900,242 → dump 安装插件包@[162,906][379,969]、
  安装后启用：是 @[230,1314][477,1367]；tap300,1340→**否** → 再 tap→**是**；截图 plugin-install-dialog-1080.png 覆盖更新；重启回 chat。
- 文档 PLUGIN-INSTALL-DIALOG.md 追加选项节；README v0.237.0/第240轮；v0.237.0（versionCode 238）已发布：workflow run `50595841379` 成功；latest manifest 0.237.0（code 238，size 11,776,906，sha256 fe958d87…）。

### 未做 / 限制

- 仅验证选项 UI 切换；无成功安装；未对 enabled=false 的失败返回做日志确认；48单测/lint/build。

## 2026-12-20 · 第 129/140 轮（第 241 轮）— 插件 removeBundle API + 移除确认框（v0.238.0，未真机验证）

### 本轮完成

- DshApiClient 新增 pluginRemoveBundle(name)。PluginsContent 新 removeTarget/removeBusy/removeMessage、removeBundle(bundle)
  （结果按 application==failed/exitCode 判失败；成功清 target+pluginActionMessage+refreshKey++ reload）；
  RealPluginBundleRow(onRemove) 仅 bundle.removable 时显示「移除」；点击出 Dialog「移除插件包？」（包名/取消/移除，确认才 RPC）。
- 真机：安装重启→侧栏→插件→dump `插件包 29 项 · 已启用 2 · 已安装 0`，无「移除」匹配0；参考 host 没有 removable bundle，
  UI 确认框/真实 removeBundle 无法触发（未造假 bundle 改 host）。重启回 chat。
- 文档 PLUGIN-REMOVE.md；README v0.238.0/第241轮 + 链接；v0.238.0（versionCode 239）已发布：workflow run `50596500586` 成功；latest manifest 0.238.0（code 239，size 11,776,906，sha256 5c5a43ac…）。

### 未做 / 限制

- removeBundle API/成功失败/确认框均未真机实测；移除按钮显示时的像素未验；install 成功仍缺；48单测/lint/build。

## 2026-12-20 · 第 130/140 轮（第 242 轮）— v0.238.0 发布 APK 下载校验（v0.239.0，docs-only）

### 本轮完成

- 下载 latest manifest 的 v0.238.0 APK → .tmp/qa-02380.apk：SHA256 5c5a43ac… / 11,776,906 bytes 与 manifest 一致。
- apksigner：DN CN=DSH Web Native…；cert SHA256 dbcdeaef… 同 v0.204.0；aapt2：dev.dsh.webnative versionCode 239 versionName 0.238.0，
  minSdk26 target36 compile36。
- 文档 QA-240.md；README v0.239.0/第242轮 + QA 链接；无代码改动；v0.239.0（versionCode 240）已发布：workflow run `50597015493` 成功；latest manifest 0.239.0（code 240，size 11,776,906，sha256 bf6a12f6…）。

### 未做 / 限制

- 仅下载产物校验（未安装 release APK 到 emulator）；removeBundle 未真机验证；48单测/lint/build。

## 2026-12-20 · 第 131/140 轮（第 243 轮）— 验收：极端组合下安装对话框的启用选项（v0.240.0）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 侧栏46,48 → 插件122,270 → 添加插件583,184 → 等0.7s：
  覆盖 dark/35-plugin-install-dialog-small-1.3.png（137280 bytes）。
- dump：安装插件包@[72,379][279,440]、说明@[72,456][648,597]、**安装后启用：是@[124,738][371,791]**、
  取消@[414,827][485,880]、安装@[549,827][620,880]；目视 checkbox 已勾选、文字/placeholder/按钮完整无裁切。
- 恢复 font1.0/wm1080x2400/density420/night no 并重启确认。ACCEPT-DARK-THEME 追加；dark 仍35张（覆盖）。
  无代码改动；README v0.240.0/第243轮；v0.240.0（versionCode 241）已发布：workflow run `50597567686` 成功；latest manifest 0.240.0（code 241，size 11,776,906，sha256 7f673ae7…）。

### 未做 / 限制

- 仅测极端组合默认「是」；极端下切换「否」未测（正常字号已验）；其它 pending 未动。

## 2026-12-20 · 第 132/140 轮（第 244 轮）— 验收总览/交接同步 v0.240.0（v0.241.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第244轮；最近发布→v0.240.0/code241（run 50597567686，sha 7f673ae7…，size 11,776,906）；
  补 v0.237 启用选项 / v0.238 removeBundle 未实测 / v0.239 QA-240 / v0.240 极端对话框复测。
- HANDOFF 头部→第244轮/v0.241.0；发布现状→v0.240.0/code241；README v0.241.0/第244轮 + HANDOFF 刷新文字；
  无代码改动；v0.241.0（versionCode 242）已发布：workflow run `50598156698` 成功；latest manifest 0.241.0（code 242，size 11,776,906，sha256 518a3467…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（132/140）。

## 2026-12-20 · 第 133/140 轮（第 245 轮）— 加固 UI 冒烟：会话变长后摘要/复制按钮按 bounds 点（v0.242.0）

### 本轮完成

- 复跑 ui-smoke 在 read image home 加了一轮后失败：旧固定 tap(500,1560) 点不到摘要 → FAIL tool-details-dialog / copied（其余 11 PASS）。
- tools/ui-smoke.mjs 加 boundsOfText(xml,text)（转义后从 text+bounds 计算中心）；第 10 段改为找 `2 项 ›` 中心 tap、
  dialog 后再找 `复制` 中心 tap，验证 `已复制`；其它步骤固定坐标不变。
- 重跑 node tools/ui-smoke.mjs → 13 PASS / UI-SMOKE PASSED exit0；UI-SMOKE.md 追加第245轮加固记录。
- README v0.242.0/第245轮；v0.242.0（versionCode 243）已发布：workflow run `50599242000` 成功；latest manifest 0.242.0（code 243，size 11,776,906，sha256 6bd2b460…）；无 app 代码改动，仅 tools+docs。

### 未做 / 限制

- 只加固摘要/复制两处漂移点击；其它固定坐标仍依赖当前 fixture；不覆盖像素/动效/错误态/无障碍；48单测/lint/build。

## 2026-12-20 · 第 134/140 轮（第 246 轮）— UI 冒烟新增 read_image 图片预览断言（v0.243.0）

### 本轮完成

- tools/ui-smoke.mjs 第11段：restart→dump 找 `4 项 ›` 中心 tap→等3s加载→dialog swipe两次滚到第4项 read_image→
  check('read-image-preview', dump(), ['read_image','工具图片','结果'])。
- 首次失败：dialog 初次只显示前3项，read_image/图片在滚动区下方（missing read_image,工具图片）；加两次滚动后通过。
- 重跑 node tools/ui-smoke.mjs → **14 PASS / UI-SMOKE PASSED exit0**；UI-SMOKE.md 追加；README 当前状态/ACC-SUMMARY 13→14；
  README v0.243.0/第246轮；v0.243.0（versionCode 244）已发布：workflow run `50600347984` 成功；latest manifest 0.243.0（code 244，size 11,776,906，sha256 723cb224…）。

### 未做 / 限制

- 第11段依赖 OK 会话已有 read_image（4项摘要），换会话需重新触发；只断言 dump 中 `工具图片` contentDescription，不验像素；
  加载等待固定3s；48单测/lint/build。

## 2026-12-20 · 第 135/140 轮（第 247 轮）— 验收总览/交接同步 v0.243.0（v0.244.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第247轮；最近发布→v0.243.0/code244（run 50600347984，sha 723cb224…，size 11,776,906）；
  补 v0.242 UI冒烟 bounds 加固、v0.243 第14项 read-image-preview →14 PASS。
- HANDOFF 头部→第247轮/v0.244.0；发布现状→v0.243.0/code244，记录 14 PASS。README v0.244.0/第247轮 + HANDOFF 刷新文字；
  无代码改动；v0.244.0（versionCode 245）已发布：workflow run `50601078657` 成功；latest manifest 0.244.0（code 245，size 11,776,906，sha256 98d1fc03…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（135/140）。

## 2026-12-20 · 第 136/140 轮（第 248 轮）— 收口前复验刷新 FINAL-VERIFICATION（v0.245.0，docs-only）

### 本轮完成

- 重跑 node tools/ui-smoke.mjs → 14 PASS / UI-SMOKE PASSED exit0（含 read-image-preview）；读回 emulator font1.0/1080x2400/420/night no；
  git status clean、git describe v0.244.0；48单测/lint/build 最近 bump 通过。
- 更新 docs/FINAL-VERIFICATION.md 到第136轮：v0.244.0/code245、14 PASS 列表、dark35、复启后 installBundle/read_image 摘要、仍 active 不标 complete。
- README v0.245.0/第248轮；无代码改动；v0.245.0（versionCode 246）已发布：workflow run `50601850235` 成功；latest manifest 0.245.0（code 246，size 11,776,906，sha256 cba0a0e2…）。

### 未做 / 限制

- docs-only 复验；8 pending 未完成；距 140 上限 4 轮。

## 2026-12-20 · 第 137/140 轮（第 249 轮）— 验收总览/交接同步 v0.245.0（v0.246.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第249轮；最近发布→v0.245.0/code246（run 50601850235，sha cba0a0e2…，size 11,776,906），
  记 FINAL-VERIFICATION 刷新/UI 冒烟 14 PASS/emulator 恢复/git v0.244.0 clean。
- HANDOFF 头部→第249轮/v0.246.0；截至第248轮 v0.245.0/code246；README v0.246.0/第249轮 + HANDOFF 刷新文字；
  无代码改动；v0.246.0（versionCode 247）已发布：workflow run `50602519819` 成功；latest manifest 0.246.0（code 247，size 11,776,906，sha256 9d719825…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（137/140）。

## 2026-12-20 · 第 138/140 轮（第 250 轮）— 新增最短接手清单 STATUS-140（v0.247.0，docs-only）

### 本轮完成

- 新增 docs/STATUS-140.md：当前发布 v0.246/code247、48单测/UI冒烟14 PASS/dark35/QA-240、复启121-138重点
  （installBundle enabled/失败判定/removeBundle、read_image 预览、ui-smoke bounds/第14项）、8 pending、host缺pnpm、
  OK会话已有 read_image fixture 的坑、每轮流程。
- README v0.247.0/第250轮 + STATUS 链接；无代码改动；v0.247.0（versionCode 248）已发布：workflow run `50603105991` 成功；latest manifest 0.247.0（code 248，size 11,776,906，sha256 e86c3523…）。

### 未做 / 限制

- docs-only；8 pending 未完成；goal active（138/140，剩2轮自动轮）。

## 2026-12-20 · 第 139/140 轮（第 251 轮）— 验收总览/交接同步 v0.247.0（v0.248.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第251轮；最近发布→v0.247.0/code248（run 50603105991，sha e86c3523…，size 11,776,906）。
- HANDOFF 头部→第251轮/v0.248.0；截至第250轮 v0.247.0/code248；STATUS-140 最新已发布→v0.247.0、goal 到此139/140；
  README v0.248.0/第251轮；无代码改动；v0.248.0（versionCode 249）已发布：workflow run `50603584521` 成功；latest manifest 0.248.0（code 249，size 11,776,906，sha256 ccdedb7d…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（139/140）；下一轮为最后一轮自动轮。

## 2026-12-20 · 第 140/140 轮（第 252 轮）— 第 140 上限收口：目标仍未全达（v0.249.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-140.md：结论目标仍未全部达成/不标 complete；最终发布/复启后功能与工具修复（installBundle/启用选项/
  失败判定/removeBundle、read_image 预览、UI冒烟14 PASS）；质量门与证据；8 pending 清单；下一步。
- ACCEPTANCE 头部→第252轮/最近发布 v0.248/code249；底部加 CLOSEOUT-140 链接；README v0.249.0/第252轮 + 链接；
  无代码改动；v0.249.0（versionCode 250）已发布：workflow run `50604156453` 成功；latest manifest 0.249.0（code 250，size 11,776,906，sha256 5a21f2af…）。
- 140 上限用尽：goal 不应标 complete，objective 仍有 8 pending。

### 未做 / 限制

- docs-only 收口；8 个 timeline pending 保持（settings/files/terminal/motion/tools/accept-screens/accept-motion/plugins）；
  需人工或新会话接手；成功安装需参考 host 有 pnpm；removeBundle 未实测。

## 2026-12-20 · 第 141/160 轮（第 253 轮）— 参考 host 注入 pnpm；真实 installBundle 探查；increase timeout 60s（v0.250.0）

### 本轮完成

- 找到 pnpm 11.25.0（codex runtime fallback）并重起隔离 host 53999 加 PATH；app OK 会话恢复。
- 真机 installBundle 探查：pluginprobe→Gboard 空格/无./ 报 spec not supported；lodash 首次 pnpm 13s 但 app 15s timeout，
  重试 exit0 但 host error.code=not-bundle；@deepseek-ai/dsh-headless enabled=false 报 incompatible dsh0.3.0-rc.4；
  left-pad（新构建）7s exit0但 not-bundle，application=failed。
- 代码：DshApiClient rpc/rpcResult 可选 readTimeoutMs=15000，pluginInstallBundle/pluginRemoveBundle 用 60000；
  PluginsContent install/remove 日志 take1200 以看到 error.code。
- 清理：删除 profile orphan node_modules（lodash/left-pad 临时产物）与 F盘 probe 目录；profile package.json/bundles 未改；重启 app OK。
- 文档 PLUGIN-INSTALL-PROBE.md；README v0.250.0/第253轮 + 链接；v0.250.0（versionCode 251）已发布：workflow run `50620427702` 成功；latest manifest 0.250.0（code 251，size 11,776,906，sha256 0714b6b1…）。

### 未做 / 限制

- 仍无成功安装证据（not-bundle / incompatible）；没有兼容版本 bundle；removeBundle 仍未实测；60s 未再遇冷超时验证。
  参考 host 现在以带 pnpm PATH 的 wrapper 在 53999 运行。48单测/lint/build 待验证。

## 2026-12-20 · 第 142/160 轮（第 254 轮）— installBundle 返回 schema / not-bundle 条件调查（v0.251.0，docs-only）

### 本轮完成

- 查 app.asar 的 installBundle result schema：changed；application failed|applied|cancelled|restart-required；stage；target；
  error.code（not-bundle/incompatible-version/unexpected-package/operation-error 等）；成功会有 bundle/version/pendingBuilds。
  文档明确「package declares no bundle → 回滚 profile files and modules 并 not-bundle」→ 解释 lodash/left-pad exit0 仍失败。
- PLUGIN-INSTALL-PROBE.md 追加 host schema 补充与下一步（确认 bundle 声明字段/兼容 catalog）；README v0.251.0/第254轮 +
  更新链接文本；无代码改动；v0.251.0（versionCode 252）已发布：workflow run `50621073212` 成功；latest manifest 0.251.0（code 252，size 11,776,906，sha256 6093a45c…）。

### 未做 / 限制

- 仅调查；仍无成功安装/remove实测/兼容 bundle；48单测/lint/build。

## 2026-12-20 · 第 143/160 轮（第 255 轮）— 插件 installBundle / removeBundle 真机成功闭环（v0.252.0）

### 本轮完成

- 从 asar 官方 dsh-base package.json 找到 bundle 声明 `"dsh":{"bundle":{"patch":"./cordis.patch.yml"}}`；建本地 test bundle
  `F:\dsh-app\dshprobe`（package.json + cordis.patch.yml `[]`；临时，已删）。
- 真机（Gboard 切英文）：插件→+/安装对话框→输入 `./dshprobe` → 安装 → logcat `stage:"enable", enabled:true, changed:true,
  application:"applied", bundle:"dshprobe", version:"1.0.0", packageResult.exitCode0, Done in476ms`；UI 安装完成：./dshprobe（applied），
  插件包 30 项已启用3已安装1，dshprobe 行 `已启用 · 已安装` + 移除 CLICK。
- 点移除→确认框截图 plugin-remove-confirm-1080.png→确认 → logcat stage remove changed true application applied exit0 Done639ms；
  UI 已移除插件包 dshprobe（applied）；listBundles 30→29 enabled3→2 installed1→0，inventory239。
- 清理：恢复 profile package.json 备份、删 node_modules/临时 pnpm-lock.yaml/local dshprobe；app 重启 OK 会话正常。
- 文档 PLUGIN-INSTALL-REMOVE-SUCCESS.md（+ 两旧文档后续注记）；ACCEPTANCE gap-plugins 更新；README v0.252.0/第255轮 + 链接；
  v0.252.0（versionCode 253）已发布：workflow run `50621926238` 成功；latest manifest 0.252.0（code 253，size 11,776,906，sha256 f23d5af9…）。

### 未做 / 限制

- 真机验证本地 bundle 安装+移除成功；仍缺 requestId 进度/取消、registry/approvedBuilds/saveExact UI、文件选择器、readOnlyReason；
  未验证 npm 包下载成功（本地 link包），60s timeout本轮未触发。48单测/lint/build。

## 2026-12-20 · 第 144/160 轮（第 256 轮）— UI 冒烟适配 host 重启后的终端/cwd（v0.253.0）

### 本轮完成

- 复跑 ui-smoke：host 重启后旧 running e432 消失 → step8 terminal 固定 tap 失败；改 step8：右栏 dump 找 cmd.exe bounds 中心 tap，
  没找到则找 `新建终端` 中心 tap 创建新终端（2.5s等待），断言改 `Microsoft Windows`/`Ctrl+C`/`关闭终端标签`（新 tab 叫 cmd.exe）。
- 再跑 files missing __pycache__ → 因 wrapper cwd=F:\dsh-app；修正 wrapper `Set-Location default-workspace` 重起 host（pnpm PATH保留）。
- 最终重跑 node tools/ui-smoke.mjs → **14 PASS / UI-SMOKE PASSED exit0**；UI-SMOKE.md 追加；README v0.253.0/第256轮；
  v0.253.0（versionCode 254）已发布：workflow run `50623623203` 成功；latest manifest 0.253.0（code 254，size 11,776,906，sha256 187513b2…）。

### 未做 / 限制

- 只修冒烟对 host 重启后无终端/cwd 的适应性；终端仍可新建，e432 已不存在；8 pending 未变；48单测/lint/build。

## 2026-12-20 · 第 145/160 轮（第 257 轮）— 验收总览/交接同步 v0.253.0（v0.254.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第257轮；最近发布→v0.253.0/code254（run 50623623203，sha 187513b2…，size 11,776,906）；
  补 v0.250 pnpm/ v0.252 成功安装移除 / v0.253 UI冒烟14 PASS。
- HANDOFF 头部→第257轮/v0.254.0；状态→v0.253.0/code254；更新成功安装已验/剩余高级选项、UI冒烟终端适配。
- README v0.254.0/第257轮；无代码改动；v0.254.0（versionCode 255）已发布：workflow run `50624231255` 成功；latest manifest 0.254.0（code 255，size 11,776,906，sha256 d3c92fe8…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（145/160）。

## 2026-12-20 · 第 146/160 轮（第 258 轮）— README 仍未完成行修正为插件的真实状态（v0.255.0，docs-only）

### 本轮完成

- README「仍未完成」行更新插件项：此前还写“参考host缺pnpm，成功安装/removeBundle仍缺”，实际 v0.250 已注入 pnpm、
  v0.252 真机 dshprobe 安装 applied/installed1→移除 applied/installed0 已成功；改为列出真正剩余的高级能力
  （requestId 进度/取消、registry/approvedBuilds/saveExact UI、本地文件选择器、readOnlyReason）。
- README v0.255.0/第258轮；无代码改动；v0.255.0（versionCode 256）已发布：workflow run `50624864670` 成功；latest manifest 0.255.0（code 256，size 11,776,906，sha256 bb9254df…）。

### 未做 / 限制

- docs-only 修正；8 pending 未完成；goal active（146/160）。

## 2026-12-20 · 第 147/160 轮（第 259 轮）— 插件安装对话框新增「保存精确版本」saveExact 选项（v0.256.0）

### 本轮完成

- DshApiClient.pluginInstallBundle 新 saveExact=false 参数，options {enabled, saveExact}；
  PluginsContent addExact 状态（打开重置 false）、PluginInstallDialog 第二勾选行「保存精确版本：是/否」。
- 真机 light/1.0：dump 安装后启用：是@[230,1276][477,1315] + 保存精确版本：否@[230,1351][513,1404]；
  tap300,1377 → dump 保存精确版本：是；截图 plugin-install-dialog-1080.png 覆盖双选项；重启回 chat（默认应回否）。
- 文档 PLUGIN-INSTALL-DIALOG.md 追加；README v0.256.0/第259轮；v0.256.0（versionCode 257）已发布：workflow run `50625645510` 成功；latest manifest 0.256.0（code 257，size 11,776,906，sha256 50047882…）。

### 未做 / 限制

- 只验证 UI 切换/options 传参；未在成功安装中验证 saveExact 持久化（dshprobe已删），未复测小屏+1.3对话框第二选项；48单测/lint/build。

## 2026-12-20 · 第 148/160 轮（第 260 轮）— 小屏+1.3+dark 复测含 saveExact 的双选项安装对话框（v0.257.0）

### 本轮完成

- wm720x1280+density320+font1.3+night yes → 重启 → 侧栏46,48 → 插件122,270 → 添加583,184 →
  dump 安装插件包@[72,345][279,406]、安装后启用：是@[124,704][371,752]、保存精确版本：否@[124,773][406,826]、
  取消@[414,862][485,915]、安装@[549,862][620,915]；截图 dark/35 覆盖（140127 bytes）目视完整无裁切。
- 恢复 font1.0/wm1080x2400/density420/night no + 重启确认。ACCEPT-DARK-THEME 追加；README v0.257.0/第260轮；
  无 app/代码改动；v0.257.0（versionCode 258）已发布：workflow run `50626426571` 成功；latest manifest 0.257.0（code 258，size 11,776,906，sha256 7fce3e3b…）。

### 未做 / 限制

- 未测极端下第二选项切换（正常字号已验 否→是）；saveExact 安装持久化仍未验；48单测/lint/build。

## 2026-12-20 · 第 149/160 轮（第 261 轮）— saveExact 改动后 UI 冒烟回归 14 PASS（v0.258.0，docs-only）

### 本轮完成

- 重跑 node tools/ui-smoke.mjs → **14 PASS / UI-SMOKE PASSED exit0**（含 read-image-preview；终端由新 cmd.exe 路径通过；
  files __pycache__ 正常）确认 saveExact 对话框改动未破坏 8 入口/轨迹/摘要/图片预览。
- README v0.258.0/第261轮；无代码改动；v0.258.0（versionCode 259）已发布：workflow run `50627410344` 成功；latest manifest 0.258.0（code 259，size 11,776,906，sha256 61750649…）。

### 未做 / 限制

- docs-only 回归；8 pending 未完成；goal active（149/160）。

## 2026-12-20 · 第 150/160 轮（第 262 轮）— 验收总览/交接同步 v0.258.0（v0.259.0，docs-only）

### 本轮完成

- ACCEPTANCE-SUMMARY 头部→第262轮；最近发布→v0.258.0/code259（run 50627410344，sha 61750649…，size 11,776,906）；
  补 v0.256 saveExact UI / v0.257 双选项小屏1.3dark / v0.258 UI冒烟14 PASS。
- HANDOFF 头部→第262轮/v0.259.0；状态→v0.258.0/code259；README v0.259.0/第262轮；无代码改动；
  v0.259.0（versionCode 260）已发布：workflow run `50628041256` 成功；latest manifest 0.259.0（code 260，size 11,776,906，sha256 e324c97c…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（150/160）。

## 2026-12-20 · 用户反馈修复（第 263 轮）— 启动不再显示 SampleChat 假停止态 + 启动动画/图标（v0.260.0）

### 本轮完成

- 根因：ChatScreen 默认 initialState=ChatUiState() 是 SampleChat（Stopped/Error + 假 goal）；session/list 成功只 copy 标题/ID
  不清旧 timeline；GoalBar/StatsDock 用 SampleChat 兜底 → 标题真实但内容假停止。
- ChatUiState.startup() 空 timeline/title + Loading + historyLoading；ChatScreen 默认/DshWebNativeApp 显式用它；
  adoptSessionList(fetched,selected) 在选中变化/未选中时清 timeline/history/projection/model/goals，相同选中刷新保留；
  session/list 失败 historyLoading=false+historyError+“点此重试”（新增 sessionListToken，重试同时 refreshToken+sessionListToken）。
- GoalBar 仅在 goalObjective != null；StatsDock 仅 projection != null 且去掉硬编码 2轮64步/7.6M/17%；catalog 加载后无模型时默认第一个模型
  （真机显示 DeepSeek-V4.1-Flash 而非请选择模型）。
- 新 StartupAnimation.kt：DSH 渐变标+脉动光环+DeepSeek Harness/正在恢复工作区+进度条+fade，约2.35s；全局 overlay semantics
  DSH 启动动画。新增 launcher adaptive/legacy icon（DSH 渐变）+ Manifest icon/roundIcon + values-v31 splash 背景/图标。
- 验证：51 单测（+3）、assembleDebug、lintDebug；真机轮询帧（系统 splash 改成 DSH 圆标→light/dark 动画帧→真实 OK 会话含模型/统计，
  无假停止）；坏连接 59999 测试显示加载失败+重试试，无假内容，备份恢复连接；ui-smoke waits4000→5500 后 **14 PASS**。
- docs/STARTUP-FIX.md + 3 张 startup 截图；README v0.260.0/第263轮；v0.260.0（versionCode 261）已发布：workflow run `50630511702` 成功；latest manifest 0.260.0（code 261，size 11,854,002，sha256 95aba0c1…）。

### 未做 / 限制

- 未点击失败态重试恢复在线；未测 release 系统 splash 外观/小屏动画；8 pending 未变。

## 2026-12-20 · 第 151/160 轮（第 264 轮）— 启动修复后验收/交接同步 v0.260.0（v0.261.0，docs-only）

### 本轮完成

- ACCEPTANCE 头部→第264轮；最近发布→v0.260.0/code261（run 50630511702，sha95aba0c1…，size11,854,002）；
  记 ChatUiState.startup/adoptSessionList/错误重试/默认模型/启动动画+launcher/splash/51单测/UI冒烟14。
- HANDOFF 头部→第264轮/v0.261.0；状态→v0.260.0/code261；README v0.261.0/第264轮；无代码改动；
  v0.261.0（versionCode 262）已发布：workflow run `50631201702` 成功；latest manifest 0.261.0（code 262，size 11,854,006，sha256 be1332aa…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（151/160）。

## 2026-12-20 · 第 152/160 轮（第 265 轮）— UI 冒烟新增启动假数据负向回归 + waitForDump（v0.262.0）

### 本轮完成

- tools/ui-smoke.mjs：新增 checkAbsent；chat 冷启动断言不含 任务已停止/第一版范围/待继续的目标/2轮64步/7.6M tok、不含请选择模型；
  新增 waitForDump：chat 等 text="OK" 最多8s、plugins 等“插件包”最多10s（修一次固定1500ms偶发 FAIL）。
- 重跑 → 输出 **16 PASS 行（14原有 + 2负向）** UI-SMOKE PASSED exit0；node --check通过；本轮未改app（51单测保持）。
- UI-SMOKE.md 追加；README v0.262.0/第265轮；v0.262.0（versionCode 263）已发布：workflow run `50632809868` 成功；latest manifest 0.262.0（code 263，size 11,854,002，sha256 eb2f5aa6…）。

### 未做 / 限制

- 新增负向断言只覆盖 OK 会话 fixture；8 pending 未完成；goal active（152/160）。

## 2026-12-20 · 第 153/160 轮（第 266 轮）— FINAL-VERIFICATION 刷新 + 验收/交接同步 v0.262.0（v0.263.0，docs-only）

### 本轮完成

- 安装最新 debug APK（0.262.0-debug / code263）并重跑 ui-smoke → UI-SMOKE PASSED exit0（16 PASS行）；emulator light/font1.0/
  1080x2400/density420/night no；git describe v0.262.0；工作树 clean。
- FINAL-VERIFICATION 刷新到第153/160轮：v0.262.0/code263 run50632809868 sha eb2f5aa6… size11,854,002；记录启动修复、
  51单测、16 PASS行、35 dark+3 startup图；旧第136轮保留为历史记录。
- ACCEPTANCE 头部→第266轮/v0.263.0；HANDOFF 状态→v0.262.0/code263并更新51单测/16 PASS行/启动修复；README v0.263.0/第266轮；
  无代码改动；v0.263.0（versionCode 264）已发布：workflow run `50633875981`（首次 Maven Central 429 失败，`gh run rerun --failed` 后成功）；
  latest manifest 0.263.0（code 264，size 11,854,002，sha256 fcd02115…）。

### 未做 / 限制

- docs-only 复验同步；8 pending 未完成；goal active（153/160）。

## 2026-12-20 · 第 154/160 轮（第 267 轮）— 新增 STATUS-160 最短接手快照（v0.264.0，docs-only）

### 本轮完成

- 新增 docs/STATUS-160.md：最新 v0.263.0/code264/run50633875981/sha fcd02115…；质量门51单测+UI冒烟16 PASS行；
  用户反馈启动假停止修复（v0.260/动画/图标/错误态）；仍缺8项；环境（host wrapper/cwd/pnpm、OK会话依赖、备份、Maven429）；
  上限提示（active 154/160 revision10）。
- README 文档列表加 STATUS-160；README v0.264.0/第267轮；无代码改动；v0.264.0（versionCode 265）已发布：workflow run `50635017342` 成功；latest manifest 0.264.0（code 265，size 11,854,002，sha256 d9bf752f…）。

### 未做 / 限制

- docs-only 接手材料；8 pending 未完成；goal active（154/160）。

## 2026-12-20 · 第 155/160 轮（第 268 轮）— 新增 CLOSEOUT-160 收口快照（v0.265.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-160.md：结论未完成/8 pending；最新 v0.264.0/code265；121–155 真进展（read_image/插件 pnpm+60s/dshprobe成功
  install/remove/saveExact/UI冒烟14→16/启动假停止修复+动画+图标+51单测）；8 pending；复验/获取/后续流程。
- README 加 CLOSEOUT-160 入口；STATUS-160 加收口链接；README v0.265.0/第268轮；无代码改动；
  v0.265.0（versionCode 266）已发布：workflow run `50635726382` 成功；latest manifest 0.265.0（code 266，size 11,854,006，sha256 ae5db51f…）。

### 未做 / 限制

- docs-only 收口；8 pending 未完成；goal active（155/160），**不标 complete**。

## 2026-12-20 · 第 156/160 轮（第 269 轮）— 独立下载校验公开 v0.265.0 APK（v0.266.0，docs-only）

### 本轮完成

- 从 GitHub release 下载 `dsh-web-native-v0.265.0.apk`（11,854,006 bytes）；SHA256 ae5db51f… 与 update.json 一致；
  aapt2：package dev.dsh.webnative, versionCode266, versionName0.265.0, targetSdk36, label DSH Web Native, MainActivity launchable；
  apksigner 有效，cert DN CN=DSH Web Native, O=ctomall…，cert SHA256 dbcdeaef…。
- 新增 docs/QA-265.md；README 文档列表加入口；README v0.266.0/第269轮；无代码改动；
  v0.266.0（versionCode 267）已发布：workflow run `50636464537` 成功；latest manifest 0.266.0（code 267，size 11,854,002，sha256 a6be596a…）。

### 未做 / 限制

- 未在 emulator 安装该签名 APK（debug 已验同代码的 0.262.0-debug）；8 pending 未完成；goal active（156/160）。

## 2026-12-20 · 第 157/160 轮（第 270 轮）— 同步 QA-265/最新发布到验收与交接（v0.267.0，docs-only）

### 本轮完成

- ACCEPTANCE 头部→第270轮/v0.267.0；最近发布→v0.266.0/code267（run50636464537，sha a6be596a…，size11854002）；
  加 v0.266 QA-265 独立 APK 校验。
- HANDOFF 头部→第270轮/v0.267.0；状态→v0.266.0/code267；列 v0.263 FINAL-VERIFICATION、v0.264 STATUS-160、v0.265 CLOSEOUT-160、
  v0.266 QA-265；README v0.267.0/第270轮；无代码改动；v0.267.0（versionCode 268）已发布：workflow run `50637051615` 成功；latest manifest 0.267.0（code 268，size 11,854,006，sha256 8f04c919…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（157/160）。

## 2026-12-20 · 第 158/160 轮（第 271 轮）— CLOSEOUT-160/STATUS-160 同步最新 v0.267.0（v0.268.0，docs-only）

### 本轮完成

- CLOSEOUT-160 标题/正文更新至第158轮；最新 v0.267.0/code268/run50637051615/sha8f04c919…/size11854006；
  复启后进度范围121–157；补 v0.263 FINAL、v0.264 STATUS、v0.265 CLOSEOUT、v0.266 QA-265、v0.267 同步；update缓存02670。
- STATUS-160 更新至第158轮，最新 v0.267.0/code268；goal revision10 roundsStarted158/max160；复验当时git describe v0.262.0。
- README v0.268.0/第271轮；无代码改动；v0.268.0（versionCode 269）已发布：workflow run `50637631716` 成功；latest manifest 0.268.0（code 269，size 11,854,006，sha256 c274d3db…）。

### 未做 / 限制

- docs-only 最新状态同步；8 pending 未完成；goal active（158/160），不标 complete。

## 2026-12-20 · 第 159/160 轮（第 272 轮）— 实测启动错误态“点此重试”在线恢复（v0.269.0，docs-only）

### 本轮完成

- 停参考 host 53999 → 同一 app 实例 cold start 显示 `加载会话失败：unexpected end of stream…` + `点此重试 CLICK @[440,512][623,638]`。
- wrapper 重启 host（pnpm PATH+cwd default-workspace）→ tap 531,575 → 约2s dump 回到真实 OK（DeepSeek-V4.1-Flash、11轮16步239tok/s、
  367.0K tok 缓存83%），无 SampleChat 假数据；随后 ui-smoke 再跑 **16 PASS 行 / UI-SMOKE PASSED exit0**（含重新创建终端）。
- 更新 STARTUP-FIX（在线重试已验/只剩小屏动画未测）、CLOSEOUT-160、STATUS-160；README v0.269.0/第272轮；无代码改动；
  v0.269.0（versionCode 270）已发布：workflow run `50638743375` 成功；latest manifest 0.269.0（code 270，size 11,854,006，sha256 29cc002c…）。

### 未做 / 限制

- docs-only 验证记录；极端小屏动画/ release splash 仍未单独复测；8 pending 未完成；goal active（159/160）。

## 2026-12-20 · 第 160/160 轮（第 273 轮）— 最终状态同步/收口（v0.270.0，docs-only）

### 本轮完成

- goal get_goal：active rev10 roundsStarted160/max160；**objective 仍有 8 pending，不标 complete**。
- CLOSEOUT-160/STATUS-160 更新为最终第160轮、最新 v0.269.0/code270/run50638743375/sha29cc002c…/size11854006；
  FINAL-VERIFICATION 注明第159轮在线重试实测与收口；ACCEPTANCE/HANDOFF 同步到 v0.269.0，注明 goal 160/160。
- README v0.270.0/第273轮；无代码改动；v0.270.0（versionCode 271）已发布：workflow run `50639474941` 成功；latest manifest 0.270.0（code 271，size 11,854,002，sha256 c80f1de0…）。

### 未做 / 限制

- docs-only 最终收口；8 pending 未完成；达到 maxGoalRounds 160 后需用户解除受阻或人工接手；不标 complete。

## 2026-12-20 · 复启后第 161/180 轮（第 274 轮）— 插件 readOnlyReason 只读支持（v0.271.0）

### 本轮完成

- 复启：用户解除 blocked round-limit → maxGoalRounds 160→180，resume active armed。
- DshPluginInfo + pluginInventoryList 解析 readOnlyReason；RealPluginRow 只读时显示「只读」+「锁」并禁用开关；
  日志加 readOnly 计数。
- 新构建安装后 logcat：pluginInventory/list ok: entries239 enabled208 managementAvailable=true **readOnly=0**；普通行回归正常
  （本机插件239/已启用208/未启用31、插件包29/已启用2/已安装0）。
- docs/PLUGIN-READONLY.md；ACCEPTANCE gap-plugins 更新；README v0.271.0/第274轮；ui-smoke 重跑 16 PASS行 exit0；
  v0.271.0（versionCode 272）已发布：workflow run `50642951412` 成功；latest manifest 0.271.0（code 272，size 11,854,002，sha256 e2c1ee47…）。

### 未做 / 限制

- 只读 UI 未真机触发（host readOnly=0），只显示只读/锁不显示原因文案；仍缺 requestId 进度/取消、registry/approvedBuilds UI、
  文件选择器；51单测未变；goal active（161/180）。

## 2026-12-20 · 第 162/180 轮（第 275 轮）— 插件安装可选 Registry 输入 + trajectory 等待加固（v0.272.0）

### 本轮完成

- DshApiClient.pluginInstallBundle 新 registry:String?=null，仅非空写 options.registry；PluginsContent addRegistry、安装对话框
  verticalScroll + 可选输入框 Registry（可选，默认用配置源），每次打开重置空。
- 真机 light：对话框新增第二个 EditText @[188,1361][892,1487]；占位文案目视/截图 plugin-install-dialog-1080.png 更新；
  取消@[655,1508][726,1561]/安装@[810,1508][881,1561]；极端 wm720x1280+density320+font1.3+night yes 截图 dark/35 完整无裁切
  （screencap目视；该次 uiautomator UiAutomation 连接超时但app未崩），恢复light/font1.0后 OK+DeepSeek-V4.1-Flash。
- ui-smoke 一轮 trajectory-tool-detail 偶发 miss→step9 加 waitForDump(OK8s) + 等待工具调用详情6s；重跑 UI-SMOKE PASSED exit0
  （16 PASS行）。文档 PLUGIN-INSTALL-DIALOG/UI-SMOKE；README v0.272.0/第275轮；v0.272.0（versionCode 273）已发布：
  workflow run `50645377330` 成功；latest manifest 0.272.0（code 273，size 11,854,002，sha256 66bfcd66…）。

### 未做 / 限制

- 未用非空 registry 实装验证 host 实际源解析；未测滚动手势本身；approvedBuilds 仍未做；goal active（162/180）。

## 2026-12-20 · 第 163/180 轮（第 276 轮）— 终端快捷键栏导航/编辑/方向 Ctrl/F1–F12（v0.273.0）

### 本轮完成

- RightSidebarContent 提取 terminalKeySequences/terminalKeySequence；保留原 Ctrl/Esc/Tab/箭头，新增 Home/End/PgUp/PgDn/Ins/Del/
  Shift+Tab、Ctrl+方向4键、Ctrl+Space、F1–F12 xterm序列；新单测 navigationEditingAndFunctionKeysUseXtermSequences → **52单测**。
- 真机：安装新构建打开已有 cmd.exe 终端，keybar 横滑4次后 dump 见 Home/End/PgUp/PgDn/Ins/Del/Shift+Tab 各 bounds；
  tap Home(219,2232) → logcat `key Home sent seq=3 chars`。UI冒烟重跑 UI-SMOKE PASSED exit0（16 PASS行）。
- 新增 docs/TERMINAL-KEYBAR.md；ACCEPTANCE gap-terminal 更新（键位已加，宽字符/光标覆盖仍未做）；
  README v0.273.0/第276轮 + 链接；v0.273.0（versionCode 274）已发布：workflow run `50646572390` 成功；
  latest manifest 0.273.0（code 274，size 11,854,006，sha256 e4b06ffb…）。

### 未做 / 限制

- 未逐键验证 F5–F12/Ctrl方向在 shell 的实际效果；Home 只确认写入seq；宽字符/光标覆盖/完整VT模型仍未做；goal active（163/180）。
## 2026-12-21 · 第 164/180 轮（第 277 轮）— 插件 approvedBuilds 可选输入 + 54 单测（v0.274.0）

### 本轮完成

- DshApiClient.pluginInstallBundle 新 approvedBuilds:List<String>；parseApprovedBuilds 逗号/换行 trim 去空去重（PluginInstallOptionsTest 2单测）；对话框 Registry 下加第三输入框，打开重置；**54 单测**。
- 真机 fresh emulator：对话框3个EditText (spec @[194,1007][886,1133]、registry @[188,1305][892,1416]、approved @[188,1416][892,1542])，取消/安装正常；plugin-install-dialog-1080.png覆盖247257 bytes。极端 dark/35 未重新截图。
- 过程中旧 emulator reboot 后 SystemUI/系统 ANR 且 uiautomator/screencap 卡死，`adb emu kill` 后重启 pocket5556，重新 `adb reverse tcp:53999 tcp:53999`；fresh boot 后前两次 ui-smoke 偶发 more-menu/settings/automation miss，第三次 **16 PASS行 / exit0**。已恢复 light/font1.0/1080x2400/420/night no。
- docs/PLUGIN-INSTALL-DIALOG 追加；README v0.274.0/第277轮；v0.274.0（versionCode 275）已发布：workflow run `50650374167` 成功；latest manifest 0.274.0（code 275，size 11,854,006，sha256 b7fe81b4…）。

### 未做 / 限制

- 未触发真实 pendingBuilds/approvedBuilds 流程；极端小屏第三字段未复测；requestId 进度/取消/文件选择器仍缺；goal active（164/180）。
## 2026-12-21 · 第 165/180 轮（第 278 轮）— 复启后 161–164 进展同步到收口/验收/交接（v0.275.0，docs-only）

### 本轮完成

- CLOSEOUT-160/STATUS-160 标注 160 轮最终并更新：最新 v0.274.0/code275/run50650374167/sha b7fe81b4…；复启后 v0.271 readOnly、v0.272 Registry、v0.273 终端键、v0.274 approvedBuilds；54 单测；goal 165/180 max180。
- ACCEPTANCE/HANDOFF 同步最新 v0.2740；README v0.275.0/第278轮；无代码改动；v0.275.0（versionCode 276）已发布：workflow run `50651041742` 成功；latest manifest 0.275.0（code 276，size 11,854,006，sha256 de7a23f2…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（165/180）。
## 2026-12-21 · 第 166/180 轮（第 279 轮）— 基础 TIFF 图片预览 + 单测（v0.276.0）

### 本轮完成

- FilePreviewKind: tif/tiff 移入 Image；新 TiffDecoder.kt 纯Kotlin基础TIFF（II/MM、8bit、未压缩、chunky、灰度/RGB 3/4samples，strips→ARGB）；RightSidebarContent 图片 BitmapFactory 失败且 tif/tiff 时用 decodeTiffArgb → Bitmap。
- TiffDecoderTest 2测试（little-endian 2x1 RGB像素、截断/压缩返回null）+ FilePreviewKindTest tiff→Image → 总 **56单测**；assembleDebug通过。
- docs/TIFF-PREVIEW.md；ACCEPTANCE gap-files 更新；README v0.276.0/第279轮 + 链接；v0.276.0（versionCode 277）已发布：workflow run `50651914265` 成功；latest manifest 0.276.0（code 277，size 11854006，sha256 6e692dfe…）。

### 未做 / 限制

- 未放真实 TIFF 到host workspace做真机预览；仅单测+编译。压缩/CMYK/浮点/tiled/planar separate/多页不支持；xls等仍未做；goal active（166/180）。
## 2026-12-21 · 第 167/180 轮（第 280 轮）— 真机验证基础 TIFF 图片预览（v0.277.0，docs+evidence）

### 本轮完成

- Pillow 生成未压缩RGB 160×96 tiffprobe.tif(46,220B) 放 host default-workspace 根；装 tiff-enabled 新debug build；右侧边栏→工作区文件→搜索 tiffprobe→打开。
- dump：DESC 图片预览：tiffprobe.tif、TEXT 46220 字节 · 160×96；screencap docs/reference/android-screens/tiff-preview-1080.png 看到橙底蓝框+DSH TIFF字样成功；随后删workspace tiffprobe.tif并重启app。
- TIFF-PREVIEW/ACCEPTANCE更新（v0.276 真机预览已验证）；README v0.277.0/第280轮；v0.277.0（versionCode 278）已发布：workflow run `50652595883` 成功；latest manifest 0.277.0（code 278，size 11854002，sha256 fa8bfc61…）；本轮未跑完整ui-smoke（56单测/lint/build保持）。

### 未做 / 限制

- 仍仅未压缩8-bit baseline；压缩/CMYK/浮点/tiled/planar/多页未做；未跑ui-smoke/未重测其他文件类型；goal active（167/180）。
## 2026-12-21 · 第 168/180 轮（第 281 轮）— 终端纯文本处理退格控制符（v0.278.0）

### 本轮完成

- terminalPlainText 对 \b 做前一个可见字符删除（不跨行/空行），其余 ANSI 清洗不变；DshTerminalTextTest 加1测试 → **57单测**；
- docs/TERMINAL-KEYBAR 补退格说明；ACCEPTANCE gap-terminal 更新；README v0.278.0/第281轮；v0.278.0（versionCode 279）已发布：workflow run `50653314875` 成功；latest manifest 0.278.0（code 279，size 11854006，sha256 220e705f…）。

### 未做 / 限制

- 仅单测+编译，未真机观察退格；宽字符/光标覆盖/完整VT模型仍未做；goal active（168/180）。
## 2026-12-21 · 第 169/180 轮（第 282 轮）— 安装 v0.278 后 UI 冒烟回归 + 最新状态同步（v0.279.0，docs-only）

### 本轮完成

- 安装 v0.278.0-debug/code279 到 emulator-5556，重跑 node tools/ui-smoke.mjs → **UI-SMOKE PASSED exit0（16 PASS行）**；57单测/lint/build通过。
- CLOSEOUT-160/STATUS-160/HANDOFF/ACCEPTANCE/FINAL-VERIFICATION 同步到最新 v0.278.0/code279/run50653314875/sha220e705f；补 v0.271 readOnly、v0.272 Registry、v0.273 keybar、v0.274 approvedBuilds、v0.276/0.277 TIFF真机、v0.278退格；54→57单测。
- README v0.279.0/第282轮；无代码改动；v0.279.0（versionCode 280）已发布：workflow run `50654235127` 成功；latest manifest 0.279.0（code 280，size 11854006，sha256 f21f4347…）。

### 未做 / 限制

- docs-only 同步+回归；8 pending 未完成；goal active（169/180）。
## 2026-12-21 · 第 170/180 轮（第 283 轮）— 独立下载校验公开 v0.279.0 APK（v0.280.0，docs-only）

### 本轮完成

- 下载最新公开 APK dsh-web-native-v0.279.0.apk（11,854,006B）→ SHA256 f21f4347… 与 update.json 一致；
  aapt2 package dev.dsh.webnative/versionCode280/versionName0.279.0/target36/DSH Web Native/MainActivity；apksigner DN/certSHA256有效。
- 新增 docs/QA-279.md；README文档列表加QA-279；README v0.280.0/第283轮；无代码改动；v0.280.0（versionCode 281）已发布：workflow run `50654904465` 成功；latest manifest 0.280.0（code 281，size 11854002，sha256 1797c138…）。

### 未做 / 限制

- 仅发布签名APK独立校验，未在emulator重装签名包；8 pending；goal active（170/180）。
## 2026-12-21 · 第 171/180 轮（第 284 轮）— 新增 STATUS-180 最短接手快照（v0.281.0，docs-only）

### 本轮完成

- 新增 docs/STATUS-180.md：最新 v0.280.0/code281/run50654904465/sha1797c138；57单测；UI冒烟16 PASS行（最近装0.278后跑）；
  复启后 161–170 新进展（readOnly/Registry/keybar/approvedBuilds/TIFF真机/退格/QA-279）；8 pending；环境事故（emulator重启+adb reverse）与上限提示。
- README 加 STATUS-180 入口；README v0.281.0/第284轮；无代码改动；v0.281.0（versionCode 282）已发布：workflow run `50655464616` 成功；latest manifest 0.281.0（code 282，size 11854002，sha256 72ee41f6…）。

### 未做 / 限制

- docs-only 接手材料；8 pending 未完成；goal active（171/180）。
## 2026-12-21 · 第 172/180 轮（第 285 轮）— 新增 CLOSEOUT-180 收口快照（v0.282.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-180.md：结论8 pending/不标complete；最新 v0.281.0/code282/run50655464616/sha72ee41f6；57单测；UI冒烟16 PASS行；
  161–171真进展（readOnly/Registry/keybar/approvedBuilds/TIFF真机/退格/QA279）；未完成清单与环境限制。
- README 加 CLOSEOUT-180 入口；README v0.282.0/第285轮；无代码改动；v0.282.0（versionCode 283）已发布：workflow run `50656056766` 成功；latest manifest 0.282.0（code 283，size 11854002，sha256 63a81e77…）。

### 未做 / 限制

- docs-only 收口；8 pending 未完成；goal active（172/180）。
## 2026-12-21 · 第 173/180 轮（第 286 轮）— STATUS-180/CLOSEOUT-180 同步最新 v0.282.0（v0.283.0，docs-only）

### 本轮完成

- STATUS-180/CLOSEOUT-180 更新到第173轮、最新 v0.282.0/code283/run50656056766/sha63a81e77；goal roundsStarted173/max180；
  CLOSEOUT v0.282 条目、update缓存02820；README v0.283.0/第286轮；无代码改动；v0.283.0（versionCode 284）已发布：workflow run `50656615300` 成功；latest manifest 0.283.0（code 284，size 11854006，sha256 4cf8099d…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（173/180）。
## 2026-12-21 · 第 174/180 轮（第 287 轮）— 同步收口/交接/验收到最新 v0.283.0（v0.284.0，docs-only）

### 本轮完成

- 修正并同步 CLOSEOUT-180/STATUS-180/HANDOFF/ACCEPTANCE 至 v0.283.0/code284/run50656615300/sha4cf8099d、size11854006；恢复最近UI冒烟确实安装的 v0.278.0-debug/code279；57单测、16 PASS行、goal174/180。
- README v0.284.0/第287轮；无代码改动；v0.284.0（versionCode 285）已发布：workflow run `50657354513` 成功；latest manifest 0.284.0（code 285，size 11854006，sha256 08a2e214…）。

### 未做 / 限制

- docs-only 同步与字段纠正；8 pending 未完成；goal active（174/180）。
## 2026-12-21 · 第 175/180 轮（第 288 轮）— 收口/交接同步到最新 v0.284.0（v0.285.0，docs-only）

### 本轮完成

- CLOSEOUT-180/STATUS-180/HANDOFF/ACCEPTANCE 更新到第175轮、最新 v0.284.0/code285/run50657354513/sha08a2e214/size11854006；goal 175/180 max180；handoff published 2026-12-20T17:36:57Z。
- README v0.285.0/第288轮；无代码改动；v0.285.0（versionCode 286）已发布：workflow run `50657918068` 成功；latest manifest 0.285.0（code 286，size 11854006，sha256 85c84c4b…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（175/180）。
## 2026-12-21 · 第 176/180 轮（第 289 轮）— 收口/交接同步到最新 v0.285.0（v0.286.0，docs-only）

### 本轮完成

- CLOSEOUT-180/STATUS-180/HANDOFF/ACCEPTANCE 更新到第176轮、最新 v0.285.0/code286/run50657918068/sha85c84c4b/size11854006；goal 176/180 max180；HANDOFF published 2026-12-20T17:43:12Z；修复STATUS/HANDOFF剩余版本行。
- README v0.286.0/第289轮；无代码改动；v0.286.0（versionCode 287）已发布：workflow run `50658566698` 成功；latest manifest 0.286.0（code 287，size 11854006，sha256 19c256f7…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（176/180）。
## 2026-12-21 · 第 177/180 轮（第 290 轮）— 收口/交接同步到最新 v0.286.0（v0.287.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE 更新到第177轮、最新 v0.286.0/code287/run50658566698/sha19c256f7/size11854006；goal177/180 max180；HANDOFF published 2026-12-20T17:49:41Z。
- README v0.287.0/第290轮；无代码改动；v0.287.0（versionCode 288）已发布：workflow run `50659262514` 成功；latest manifest 0.287.0（code 288，size 11854006，sha256 44876a33…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（177/180）。
## 2026-12-21 · 第 178/180 轮（第 291 轮）— 收口/交接同步到最新 v0.287.0（v0.288.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE 更新到第178轮、最新 v0.287.0/code288/run50659262514/sha44876a33/size11854006；goal178/180 max180；HANDOFF published 2026-12-20T17:54:51Z。
- README v0.288.0/第291轮；无代码改动；v0.288.0（versionCode 289）已发布：workflow run `50659786631` 成功；latest manifest 0.288.0（code 289，size 11854002，sha256 b3c12cff…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（178/180）。
## 2026-12-21 · 第 179/180 轮（第 292 轮）— 独立下载校验公开 v0.288.0 APK（v0.289.0，docs-only）

### 本轮完成

- 下载 v0.288.0 APK 11,854,002B → SHA256 b3c12cff… 与 update.json 一致；aapt2 code289/0.288.0/target36/DSH Web Native/MainActivity；apksigner 有效、cert SHA dbcdeaef…。
- 新增 docs/QA-288.md；README 文档列表加入口；README v0.289.0/第292轮；无代码改动；v0.289.0（versionCode 290）已发布：workflow run `50660396540` 成功；latest manifest 0.289.0（code 290，size 11854006，sha256 285f4cc7…）。

### 未做 / 限制

- 未在emulator重装签名APK；8 pending；goal active（179/180）。
## 2026-12-21 · 第 180/180 轮（第 293 轮）— 最后一轮最终状态同步/收口（v0.290.0，docs-only）

### 本轮完成

- get_goal：active rev13 roundsStarted180/max180；**8 pending，不标 complete**。
- CLOSEOUT-180/STATUS-180/HANDOFF/ACCEPTANCE 同步到最新 v0.289.0/code290/run50660396540/sha285f4cc7/size11854006/pub2026-12-20T18:07:02Z；goal180/180；README v0.290.0/第293轮；无代码改动；v0.290.0（versionCode 291）已发布：workflow run `50661107200` 成功；latest manifest 0.290.0（code 291，size 11854002，sha256 80c04417…）。

### 未做 / 限制

- docs-only 最终收口；8 pending 未完成；达到 maxGoalRounds 180 后需用户解除受阻或人工接手；不标 complete。
## 2026-12-21 · 复启后第 181/200 轮（第 294 轮）— ODS 表格预览单元格按行分列（v0.291.0）

### 本轮完成

- RightSidebarContent ODF分支：.ods 走表格解析，table:table 输出「—— 工作表 N ——」、行内 cells 以「 | 」连接、行换行、paragraph 空格；ODT/ODP 保持段落换行。
- 真机生成最小 odsprobe.ods（alpha/beta、gamma/delta）放host workspace→文件搜索打开→dump `—— 工作表 1 ——\nalpha | beta\ngamma | delta`；截图 ods-preview-1080.png；已删probe重启。
- 新增 docs/ODS-PREVIEW.md；ACCEPTANCE gap-files 更新；README v0.291.0/第294轮 + 链接；v0.291.0（versionCode 292）已发布：workflow run `50689478456` 成功；latest manifest 0.291.0（code 292，size 11854002，sha256 01c8d193…）。

### 未做 / 限制

- 未处理重复列/合并单元格 placeholder、样式/公式/图片；仅纯文本布局；57单测；未跑完整ui-smoke；goal active（181/200）。
## 2026-12-21 · 复启后第 182/200 轮（第 295 轮）— 同步 v0.291.0/200上限/ODS到收口交接（v0.292.0，docs-only）

### 本轮完成

- get_goal active rev16 roundsStarted182/max200；CLOSEOUT-180/STATUS-180/HANDOFF/ACCEPTANCE同步最新 v0.291.0/code292/run50689478456/sha01c8d193/size11854002/pub22:40:36Z；goal 182/200；保留8 pending不标complete。
- README v0.292.0/第295轮；无代码改动；v0.292.0（versionCode 293）已发布：workflow run `50690133978` 成功；latest manifest 0.292.0（code 293，size 11854002，sha256 35b2ff75…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（182/200）。
## 2026-12-21 · 复启后第 183/200 轮（第 296 轮）— 只读原因文案 + 2单测（v0.293.0）

### 本轮完成

- pluginReadOnlyLabel: management-required→只读·需管理权限、unaddressable→只读·不可寻址、未知→只读；RealPluginRow使用；PluginReadOnlyLabelTest 2 → **59单测**。
- docs/PLUGIN-READONLY 补；README v0.293.0/第296轮；v0.293.0（versionCode 294）已发布：workflow run `50690780353` 成功；latest manifest 0.293.0（code 294，size 11854006，sha256 d3a05b5a…）。

### 未做 / 限制

- host readOnly=0 未触发只读UI；未跑ui-smoke；8 pending；goal active（183/200）。
## 2026-12-21 · 复启后第 184/200 轮（第 297 轮）— TIFF Deflate/PackBits/Predictor2（v0.294.0）

### 本轮完成

- TiffDecoder 支持压缩8/32946(InflaterInputStream)与32773(PackBits)；tag317 predictor2水平差分按行还原；仍8bit chunky灰度/RGB。
- 新 TiffCompressionTest 2条（PackBits RGB、Deflate+predictor2）→ **61单测**；TIFF-PREVIEW/ACCEPTANCE 更新；README v0.294.0/第297轮；v0.294.0（versionCode 295）已发布：workflow run `50691390474` 成功；latest manifest 0.294.0（code 295，size 11854006，sha256 ed177436…）。

### 未做 / 限制

- 压缩TIFF仅单测/编译，未真机文件；仍缺LZW/JPEG/CMYK/tiled/多页；8 pending；goal active（184/200）。
## 2026-12-21 · 复启后第 185/200 轮（第 298 轮）— Deflate TIFF 真机预览验证（v0.295.0，docs+evidence）

### 本轮完成

- Pillow生成160×96 RGB tiffdeflate.tif compression8/1112B 放host workspace根；安装v0.294 debug→右侧文件搜索→打开→dump DESC图片预览：tiffdeflate.tif /1112字节·160×96；截图tiff-deflate-preview-1080.png；删probe重启。
- TIFF-PREVIEW/ACCEPTANCE 更新；README v0.295.0/第298轮；v0.295.0（versionCode 296）已发布：workflow run `50691944905` 成功；latest manifest 0.295.0（code 296，size 11854006，sha256 6540a936…）；61单测/lint/build。

### 未做 / 限制

- PackBits仅单测；LZW/JPEG/CMYK/tiled/多页未支持；未跑ui-smoke；goal active（185/200）。
## 2026-12-21 · 复启后第 186/200 轮（第 299 轮）— 独立下载校验公开 v0.295.0 APK（v0.296.0，docs-only）

### 本轮完成

- 下载 v0.295.0 APK size11,854,006 → SHA256 6540a936… 与 manifest 一致；aapt2 code296/0.295.0/target36/DSH Web Native/MainActivity；apksigner 有效、cert SHA dbcdeaef…。
- 新增 docs/QA-295.md；README 文档列表加入口；README v0.296.0/第299轮；无代码改动；v0.296.0（versionCode 297）已发布：workflow run `50692496586` 成功；latest manifest 0.296.0（code 297，size 11854006，sha256 0d2f4479…）。

### 未做 / 限制

- 未在emulator重装签名APK；8 pending；goal active（186/200）。
## 2026-12-21 · 复启后第 187/200 轮（第 300 轮）— 收口/交接/验收同步到最新 v0.296.0（v0.297.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE 更新到第187轮、最新 v0.296.0/code297/run50692496586/sha0d2f4479/size11854006/pub2026-12-20T23:09:45Z；goal187/200 max200。
- README v0.297.0/第300轮；无代码改动；v0.297.0（versionCode 298）已发布：workflow run `50693068668` 成功；latest manifest 0.297.0（code 298，size 11854006，sha256 c8644d07…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（187/200）。
## 2026-12-21 · 复启后第 188/200 轮（第 301 轮）— v0.294 debug 最终 UI 冒烟回归（v0.298.0，docs-only）

### 本轮完成

- 在已安装 v0.294.0-debug（含 readOnly原因文案/TIFF压缩/ODS等代码）重跑 node tools/ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；61单测/lint/build 保持。
- README v0.298.0/第301轮；无代码改动；v0.298.0（versionCode 299）已发布：workflow run `50693978314` 成功；latest manifest 0.298.0（code 299，size 11854006，sha256 0eedb745…）。

### 未做 / 限制

- docs-only 回归记录；8 pending 未完成；goal active（188/200）。
## 2026-12-21 · 复启后第 189/200 轮（第 302 轮）— 收口/交接/验收同步到最新 v0.298.0（v0.299.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE 更新到第189轮、最新 v0.298.0/code299/run50693978314/sha0eedb745/size11854006/pub2026-12-20T23:24:11Z；goal189/200 max200。
- README v0.299.0/第302轮；无代码改动；v0.299.0（versionCode 300）已发布：workflow run `50694571851` 成功；latest manifest 0.299.0（code 300，size 11854002，sha256 71e10526…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（189/200）。
## 2026-12-21 · 复启后第 190/200 轮（第 303 轮）— FINAL-VERIFICATION 刷新到最新（v0.300.0，docs-only）

### 本轮完成

- FINAL-VERIFICATION 顶部新增最新复验：已安装0.294.0-debug/code295；第188轮ui-smoke16 PASS行；61单测/assemble/lint；QA-295；TIFF未压缩与Deflate真机、ODS真机；当前latest0.299/code300；goal190/200、8pending不complete。
- README v0.300.0/第303轮；无代码改动；v0.300.0（versionCode 301）已发布：workflow run `50695123837` 成功；latest manifest 0.300.0（code 301，size 11854002，sha256 fb0c2e3c…）。

### 未做 / 限制

- docs-only 刷新；8 pending 未完成；goal active（190/200）。
## 2026-12-21 · 复启后第 191/200 轮（第 304 轮）— 新增 STATUS-200 最短接手快照（v0.301.0，docs-only）

### 本轮完成

- 新增 docs/STATUS-200.md：最新 v0.300/code301/run50695123837/sha fb0c2e3c；61单测；安装0.294debug/code295、ui-smoke16 PASS；180→191新增 ODS/readOnly原因/TIFF压缩真机；QA-295；8 pending/goal active191/200 max200；环境流程。
- README 加 STATUS-200 入口；README v0.301.0/第304轮；无代码改动；v0.301.0（versionCode 302）已发布：workflow run `50695716587` 成功；latest manifest 0.301.0（code 302，size 11854002，sha256 d87649e4…）。

### 未做 / 限制

- docs-only 接手材料；8 pending 未完成；goal active（191/200）。
## 2026-12-21 · 复启后第 192/200 轮（第 305 轮）— 收口/交接/验收同步到最新 v0.301.0（v0.302.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE 更新到第192轮、最新 v0.301.0/code302/run50695716587/sha d87649e4/size11854002/pub2026-12-20T23:40:30Z；goal192/200 max200。
- README v0.302.0/第305轮；无代码改动；v0.302.0（versionCode 303）已发布：workflow run `50696202292` 成功；latest manifest 0.302.0（code 303，size 11854002，sha256 91947b27…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（192/200）。
## 2026-12-21 · 复启后第 193/200 轮（第 306 轮）— 独立下载校验公开 v0.302.0 APK（v0.303.0，docs-only）

### 本轮完成

- 下载 v0.302.0 APK size11,854,002 → SHA256 91947b27… 与 manifest 一致；aapt2 code303/0.302.0/target36/DSH Web Native/MainActivity；apksigner 有效、cert SHA dbcdeaef…。
- 新增 docs/QA-302.md；README 文档列表加入口；README v0.303.0/第306轮；无代码改动；v0.303.0（versionCode 304）已发布：workflow run `50696812827` 成功；latest manifest 0.303.0（code 304，size 11854006，sha256 bd361298…）。

### 未做 / 限制

- 未在emulator重装签名APK；8 pending；goal active（193/200）。
## 2026-12-21 · 复启后第 194/200 轮（第 307 轮）— 收口/交接/验收/STATUS-200 同步到最新 v0.303.0（v0.304.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE/STATUS-200 更新到第194轮、最新 v0.303.0/code304/run50696812827/sha bd361298/size11854006/pub2026-12-20T23:51:34Z；goal194/200 max200。
- README v0.304.0/第307轮；无代码改动；v0.304.0（versionCode 305）已发布：workflow run `50697346633` 成功；latest manifest 0.304.0（code 305，size 11854006，sha256 a869194f…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（194/200）。
## 2026-12-21 · 复启后第 195/200 轮（第 308 轮）— 收口/交接/验收/STATUS-200 同步到最新 v0.304.0（v0.305.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE/STATUS-200 更新到第195轮、最新 v0.304.0/code305/run50697346633/sha a869194f/size11854006/pub2026-12-20T23:57:47Z；goal195/200 max200。
- README v0.305.0/第308轮；无代码改动；v0.305.0（versionCode 306）已发布：workflow run `50697874591` 成功；latest manifest 0.305.0（code 306，size 11854002，sha256 c5e6a8fb…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（195/200）。
## 2026-12-21 · 复启后第 196/200 轮（第 309 轮）— 新增 CLOSEOUT-200 收口快照（v0.306.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-200.md：8pending不标complete；用户解除180 blocked→max200；最新v0.305/code306/run50697874591/sha c5e6a8fb；61单测；0.294debug/code295、第188轮ui-smoke16 PASS；未压缩+Deflate TIFF真机、ODS真机；QA295/302；180→196新增；环境流程。
- README 加 CLOSEOUT-200 入口；README v0.306.0/第309轮；无代码改动；v0.306.0（versionCode 307）已发布：workflow run `50698559361` 成功；latest manifest 0.306.0（code 307，size 11854002，sha256 192da13b…）。

### 未做 / 限制

- docs-only 收口；8 pending 未完成；goal active（196/200）。
## 2026-12-21 · 复启后第 197/200 轮（第 310 轮）— 收口/交接/验收/CLOSEOUT-200 同步到最新 v0.306.0（v0.307.0，docs-only）

### 本轮完成

- CLOSEOUT-200/STATUS-200/STATUS-180/CLOSEOUT-180/HANDOFF/ACCEPTANCE 更新到第197轮、最新 v0.306.0/code307/run50698559361/sha 192da13b/size11854002/pub2026-12-21T00:09:59Z；goal197/200 max200。
- README v0.307.0/第310轮；无代码改动；v0.307.0（versionCode 308）已发布：workflow run `50699260203` 成功；latest manifest 0.307.0（code 308，size 11854006，sha256 4dc1074c…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（197/200）。
## 2026-12-21 · 复启后第 198/200 轮（第 311 轮）— 独立下载校验公开 v0.307.0 APK（v0.308.0，docs-only）

### 本轮完成

- 下载 v0.307.0 APK size11,854,006 → SHA256 4dc1074c… 与 manifest 一致；aapt2 code308/0.307.0/target36/DSH Web Native/MainActivity；apksigner 有效、cert SHA dbcdeaef…。
- 新增 docs/QA-307.md；README 文档列表加入口；README v0.308.0/第311轮；无代码改动；v0.308.0（versionCode 309）已发布：workflow run `50700003680` 成功；latest manifest 0.308.0（code 309，size 11854002，sha256 83223394…）。

### 未做 / 限制

- 未在emulator重装签名APK；8 pending；goal active（198/200）。
## 2026-12-21 · 复启后第 199/200 轮（第 312 轮）— 收口/交接/验收/CLOSEOUT-200 同步最新 v0.308.0（v0.309.0，docs-only）

### 本轮完成

- 六份收口/状态文档更新到第199轮、最新 v0.308.0/code309/run50700003680/sha 83223394/size11854002/pub2026-12-21T00:23:09Z；goal199/200 max200。
- README v0.309.0/第312轮；无代码改动；v0.309.0（versionCode 310）已发布：workflow run `50700641827` 成功；latest manifest 0.309.0（code 310，size 11854006，sha256 1c15bbd2…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（199/200）。
## 2026-12-21 · 复启后第 200/200 轮（第 313 轮）— 最后一轮最终状态同步/收口（v0.310.0，docs-only）

### 本轮完成

- get_goal active rev16 roundsStarted200/max200；**8 pending，不标 complete**。
- 六份收口/状态文档更新到第200轮、最新 v0.309.0/code310/run50700641827/sha 1c15bbd2/size11854006/pub2026-12-21T00:29:15Z；goal200/200 max200。
- README v0.310.0/第313轮；无代码改动；v0.310.0（versionCode 311）已发布：workflow run `50701296729` 成功；latest manifest 0.310.0（code 311，size 11854002，sha256 b26d7218…）。

### 未做 / 限制

- docs-only 最终收口；8 pending 未完成；达到 maxGoalRounds 200 后需用户解除或人工接手；不标 complete。
## 2026-12-21 · 第 201/300 轮（第 314 轮）— 设置快捷键只读参考 Dialog（v0.311.0）

### 本轮完成

- 解除200上限→300：get_goal rev17 blocked→edit max300(rev18)→resume rev19 active armed。
- SettingsContent：「编辑快捷键」可点开 Dialog「快捷键与输入操作」：聊天发送、终端快捷键栏、Ctrl粘滞、终端提交、插件安装说明；明确「自定义录键编辑尚未接入」；关闭按钮。ActionPreferenceRow 增 onClick。
- 真机：安装新debug→设置上滑3次→tap编辑快捷键→dump全部文案/关闭按钮→截图shortcuts-dialog-1080.png→关闭验证回设置→重启；61单测/assemble/lint。
- 新增 SHORTCUTS-HELP.md；ACCEPTANCE gap-settings 更新；README v0.311.0/第314轮 +链接；v0.311.0（versionCode 312）已发布：workflow run `50708031121` 成功；latest manifest 0.311.0（code 312，size 11854002，sha256 22e35bd6…）。

### 未做 / 限制

- **只是参考说明，不是可编辑快捷键**；仍缺自定义录键编辑、导入会话、添加提供商、语言切换；未跑完整ui-smoke；goal active（201/300）。
## 2026-12-21 · 第 202/300 轮（第 315 轮）— 快捷键只读 Dialog 后收口/交接/验收同步（v0.312.0，docs-only）

### 本轮完成

- get_goal active rev19 roundsStarted202/max300；CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新 v0.311.0/code312/run50708031121/sha22e35bd6/size11854002/pub2026-12-21T01:34:54Z；记录 v0.311只读快捷键Dialog真机证据。
- 修正文档中 active revision/max 300/用户两次解除上限；README v0.312.0/第315轮；无代码改动；v0.312.0（versionCode 313）已发布：workflow run `50708612332` 成功；latest manifest 0.312.0（code 313，size 11854002，sha256 e327a9ee…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（202/300）。
## 2026-12-21 · 第 203/300 轮（第 316 轮）— ODS 重复列支持 + 真机验证（v0.313.0）

### 本轮完成

- RightSidebarContent ODS cell读取 number-columns-repeated（raw/local name均尝试，coerce1..64），行内重复空/同值单元格；已有行分列不变。
- 真机 odsrepeat.ods(alpha+空列重复2+beta)→搜索打开→dump `—— 工作表 1 ——\nalpha |  |  | beta`；截图ods-repeated-preview-1080.png；删probe重启。
- ODS-PREVIEW/ACCEPTANCE更新；README v0.313.0/第316轮；v0.313.0（versionCode 314）已发布：workflow run `50709467928` 成功；latest manifest 0.313.0（code 314，size 11854002，sha256 aee8a5b1…）；61单测/lint/build。

### 未做 / 限制

- 不支持合并span语义/样式/公式/图片；未跑完整ui-smoke；8 pending；goal active（203/300）。
## 2026-12-21 · 第 204/300 轮（第 317 轮）— ODS 重复列进展同步到收口交接（v0.314.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新 v0.313.0/code314/run50709467928/sha aee8a5b1/size11854002/pub2026-12-20T01:49:40Z；记录 v0.313 ODS number-columns-repeated 真机 alpha |  |  | beta 证据；goal204/300。
- README v0.314.0/第317轮；无代码改动；v0.314.0（versionCode 315）已发布：workflow run `50710230185` 成功；latest manifest 0.314.0（code 315，size 11854006，sha256 09fbffcf…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（204/300）。
## 2026-12-21 · 第 205/300 轮（第 318 轮）— 终端回车覆盖当前行语义 + 单测（v0.315.0）

### 本轮完成

- terminalPlainText 改成当前行缓冲：\r 清空当前行再覆盖，\r\n/多\r+\n仍换行，\b删当前行上一字符；新增/更新断言 → **62单测**。
- TERMINAL-KEYBAR/ACCEPTANCE 更新；README v0.315.0/第318轮；v0.315.0（versionCode 316）已发布：workflow run `50710938421` 成功；latest manifest 0.315.0（code 316，size 11854006，sha256 4861ecc1…）；assemble/lint通过。

### 未做 / 限制

- 未真机验CR进度；仍无ANSI清行/光标左右/宽字符/完整VT模型；未跑完整ui-smoke；goal active（205/300）。
## 2026-12-21 · 第 206/300 轮（第 319 轮）— v0.315 debug 的 CR 改动后 UI 冒烟回归（v0.316.0，docs-only）

### 本轮完成

- 安装 v0.315.0-debug/code316 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal、terminal 工具栏关闭标签步骤）；验证 CR 行缓冲改动未破坏终端/其他UI。
- 62单测/lint/build保持；README v0.316.0/第319轮；无代码改动；v0.316.0（versionCode 317）已发布：workflow run `50711864661` 成功；latest manifest 0.316.0（code 317，size 11854002，sha256 31c530c6…）。

### 未做 / 限制

- docs-only 回归记录；未真机单独验证CR进度；8 pending；goal active（206/300）。
## 2026-12-21 · 第 207/300 轮（第 320 轮）— 终端 CSI 清行/光标水平移动（v0.317.0）

### 本轮完成

- terminalPlainText：带 cursor 的行缓冲，支持 CSI K/1K/2K 清行、G列、C/D水平移动；\r仅回列0原位覆盖，\b删前一字符；其他CSI忽略。移除旧的全局 CSI strip regex。
- DshTerminalTextTest 新增 eraseLineAndHorizontalCursorMovement（4断言）→ **63单测**；TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.317.0/第320轮；v0.317.0（versionCode 318）已发布：workflow run `50712562572` 成功；latest manifest 0.317.0（code 318，size 11854006，sha256 f4371ec8…）；assemble/lint。

### 未做 / 限制

- 未真机验ANSI光标；仍缺宽字符宽度/J清屏/上下移动/应答/完整VT；未跑完整ui-smoke；goal active（207/300）。
## 2026-12-21 · 第 208/300 轮（第 321 轮）— v0.317 debug CSI 改动后 UI 冒烟回归（v0.318.0，docs-only）

### 本轮完成

- 安装 v0.317.0-debug/code318 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal步骤）；验证 CSI cursor 改动未破坏其他UI。
- 63单测/lint/build保持；README v0.318.0/第321轮；无代码改动；v0.318.0（versionCode 319）已发布：workflow run `50713641000` 成功；latest manifest 0.318.0（code 319，size 11854006，sha256 1319122b…）。

### 未做 / 限制

- docs-only 回归记录；未真机单独验ANSI光标；8 pending；goal active（208/300）。
## 2026-12-21 · 第 209/300 轮（第 322 轮）— 终端 v0.315–v0.318 进展同步到收口交接（v0.319.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新 v0.318.0/code319/run50713641000/sha1319122b/size11854006/pub2026-12-21T02:25:28Z；记录v0.315 CR覆盖、v0.317 CSI K/G/C/D（63单测）、0.316/0.318两次16 PASS冒烟回归；goal209/300。
- README v0.319.0/第322轮；无代码改动；v0.319.0（versionCode 320）已发布：workflow run `50714370238` 成功；latest manifest 0.319.0（code 320，size 11854006，sha256 e558487e…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（209/300）。
## 2026-12-21 · 第 210/300 轮（第 323 轮）— 终端 CSI J 清屏（v0.320.0）

### 本轮完成

- terminalPlainText CSI处理新增 J：0J清当前行游标至行尾、1J清空已输出+当前前缀、2J/3J清屏并回0；线性近似屏幕。
- DshTerminalTextTest新增1（3断言）→ **64单测**；TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.320.0/第323轮；v0.320.0（versionCode 321）已发布：workflow run `50715106607` 成功；latest manifest 0.320.0（code 321，size 11854002，sha256 2173d1b5…）；assemble/lint。

### 未做 / 限制

- 未真机验CSI J；仍缺宽字/上下移动/完整VT；未跑完整ui-smoke；goal active（210/300）。
## 2026-12-21 · 第 211/300 轮（第 324 轮）— v0.320 debug CSI J 改动后 UI 冒烟回归（v0.321.0，docs-only）

### 本轮完成

- 安装 v0.320.0-debug/code321 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal步骤）；CSI J 改动后未见回归。
- 64单测/lint/build保持；README v0.321.0/第324轮；无代码改动；v0.321.0（versionCode 322）已发布：workflow run `50716129570` 成功；latest manifest 0.321.0（code 322，size 11854002，sha256 554336ef…）。

### 未做 / 限制

- docs-only 回归记录；未真机单独验CSI J；8 pending；goal active（211/300）。
## 2026-12-21 · 第 212/300 轮（第 325 轮）— 终端行列光标模型（v0.322.0）

### 本轮完成

- terminalPlainText 重写为 rows 行列缓冲：CSI A/B/E/F/H/f 上下/定位，J/K/G/C/D现有语义保留；普通字符按col补空格或覆盖，\n/ \r/ \b 行为保持；输出行join。
- DshTerminalTextTest新增1（4断言）→ **65单测**；TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.322.0/第325轮；v0.322.0（versionCode 323）已发布：workflow run `50716849192` 成功；latest manifest 0.322.0（code 323，size 11854002，sha256 1a6e9579…）；assemble/lint。

### 未做 / 限制

- 未真机验证行列光标；仍无滚屏区域/宽字符/alternate buffer/完整VT；未跑完整ui-smoke；goal active（212/300）。
## 2026-12-21 · 第 213/300 轮（第 326 轮）— v0.322 debug 行列光标改动后 UI 冒烟回归（v0.323.0，docs-only）

### 本轮完成

- 安装 v0.322.0-debug/code323 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal步骤）；2D cursor重写未见回归。
- 65单测/lint/build保持；README v0.323.0/第326轮；无代码改动；v0.323.0（versionCode 324）已发布：workflow run `50717821851` 成功；latest manifest 0.323.0（code 324，size 11854002，sha256 001558b7…）。

### 未做 / 限制

- docs-only 回归记录；未真机单独验行列移动；8 pending；goal active（213/300）。
## 2026-12-21 · 第 214/300 轮（第 327 轮）— 终端2D光标/两次UI冒烟进展同步到收口交接（v0.324.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.323.0/code324/run50717821851/sha001558b7/size11854002/pub2026-12-21T03:02:31Z；记录v0.320 CSI J、v0.322行列光标A/B/E/F/H/f（65单测）、0.321/0.323两次16 PASS冒烟回归；goal214/300。
- README v0.324.0/第327轮；无代码改动；v0.324.0（versionCode 325）已发布：workflow run `50718541954` 成功；latest manifest 0.324.0（code 325，size 11854006，sha256 29d89a72…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（214/300）。
## 2026-12-21 · 第 215/300 轮（第 328 轮）— TIFF LZW 解码 + 真机验证（v0.325.0）

### 本轮完成

- TiffDecoder: unpackTiffLzw MSB-first 9-12 bits CLEAR256 EOI257 earlychange511/1023/2047；compression5接通。
- TiffCompressionTest新增Pillow tiff_lzw 4x1 RGB fixture → **66单测**；真机Pillow 160×96 tifflzw.tif 2086B →文件搜索打开→图片预览/2086字节·160×96/截图tiff-lzw-preview-1080.png；删probe重启。
- TIFF-PREVIEW/ACCEPTANCE更新；README v0.325.0/第328轮；v0.325.0（versionCode 326）已发布：workflow run `50719464402` 成功；latest manifest 0.325.0（code 326，size 11854006，sha256 5d57c98e…）；assemble/lint。

### 未做 / 限制

- 仍缺JPEG/CMYK/tiled/多页TIFF；LZW仅真机测无predictor RGB，PackBits仅单测；未跑完整ui-smoke；goal active（215/300）。
## 2026-12-21 · 第 216/300 轮（第 329 轮）— v0.325 debug LZW 改动后 UI 冒烟回归（v0.326.0，docs-only）

### 本轮完成

- 安装 v0.325.0-debug/code326 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal）；TIFF LZW 新增后无UI回归。
- 66单测/lint/build保持；README v0.326.0/第329轮；无代码改动；v0.326.0（versionCode 327）已发布：workflow run `50720539470` 成功；latest manifest 0.326.0（code 327，size 11854006，sha256 04f45888…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（216/300）。
## 2026-12-21 · 第 217/300 轮（第 330 轮）— TIFF LZW/冒烟回归进展同步到收口交接（v0.327.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.326.0/code327/run50720539470/sha04f45888/size11854006/pub2026-12-21T03:24:34Z；记录v0.325 LZW解压+真机160×96+66单测、0.326 UI冒烟16 PASS；goal217/300。
- README v0.327.0/第330轮；无代码改动；v0.327.0（versionCode 328）已发布：workflow run `50721148386` 成功；latest manifest 0.327.0（code 328，size 11854006，sha256 7f8d6d7e…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（217/300）。
## 2026-12-21 · 用户截图反馈修复（第 331 轮，复启后第 218 轮前）— 取消异常被误显示为「加载会话失败」（v0.328.0）

### 本轮完成

- 用户截图：大会话 admin-os 显示「加载会话失败：The coroutine scope left the composition」。
- 根因：LaunchedEffect/rememberCoroutineScope 取消时抛 CancellationException，ChatScreen 历史加载等 26个catch(Throwable)+4个onFailure 把它当网络错误写入historyError。
- 修复：ChatScreen 30处先判断 CancellationException→throw；其余主源码84处catch同样 rethrow，共89处。正常失败提示不变。
- 新增 docs/CANCEL-BUGFIX.md；README 加链接；README v0.328.0/第331轮；v0.328.0（versionCode 329）已发布：workflow run `50722676759` 成功；latest manifest 0.328.0（code 329，size 11854006，sha256 86d4f095…）。
- 验证：66单测、assemble、lint；安装修复后 debug 0.328.0-debug/code329→ui-smoke 16 PASS行 exit0；lint 通过；logcat 无异味。未现场稳定重放用户大历史+取消时序。

### 未做 / 限制

- 未复现大历史竞态；8pending；goal active。
## 2026-12-21 · 第 218/300 轮（第 332 轮）— v0.328 取消异常修复同步到收口交接（v0.329.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.328.0/code329/run50722676759/sha86d4f095/size11854006/pub2026-12-21T03:44:15Z；记录用户截图取消误报修复89处 guard、CANCEL-BUGFIX、66单测与0.328 debug ui-smoke16 PASS。
- 静态审计：main源码 catch(Throwable) 85/85 与 onFailure 4/4 均有 CancellationException 守卫；README v0.329.0/第332轮；无代码改动；v0.329.0（versionCode 330）已发布：workflow run `50723421353` 成功；latest manifest 0.329.0（code 330，size 11854006，sha256 85f129a2…）。

### 未做 / 限制

- 未现场重放用户大历史+取消竞态；8 pending；goal active（218/300）。
## 2026-12-21 · 第 219/300 轮（第 333 轮）— 终端字符编辑/保存恢复光标（v0.330.0）

### 本轮完成

- terminalPlainText新增CSI X擦除、P删除、@插入空格、s保存/u恢复、d绝对行；保留已有行列/清除/水平移动。
- DshTerminalTextTest新增1（5断言）→ **67单测**；TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.330.0/第333轮；v0.330.0（versionCode 331）已发布：workflow run `50724035866` 成功；latest manifest 0.330.0（code 331，size 11854002，sha256 e386d571…）；assemble/lint。

### 未做 / 限制

- 未真机验字符编辑/保存光标；仍缺宽字符/滚屏区域/alternate buffer/完整VT；未跑完整ui-smoke；goal active（219/300）。
## 2026-12-21 · 第 220/300 轮（第 334 轮）— v0.330 debug 编辑控制后 UI 冒烟回归（v0.331.0，docs-only）

### 本轮完成

- 安装 v0.330.0-debug/code331 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal）；字符编辑/Save cursor 控制新增后无UI回归。
- 67单测/lint/build保持；README v0.331.0/第334轮；无代码改动；v0.331.0（versionCode 332）已发布：workflow run `50724854815` 成功；latest manifest 0.331.0（code 332，size 11854002，sha256 c57af7f9…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（220/300）。
## 2026-12-21 · 第 221/300 轮（第 335 轮）— v0.330终端编辑/0.331冒烟进展同步到收口交接（v0.332.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.331.0/code332/run50724854815/sha c57af7f9/size11854002/pub2026-12-21T04:03:14Z；记录v0.330终端CSI X/P/@/s/u/d、67单测、v0.331 UI冒烟16 PASS；goal221/300。
- README v0.332.0/第335轮；无代码改动；v0.332.0（versionCode 333）已发布：workflow run `50725466642` 成功；latest manifest 0.332.0（code 333，size 11854002，sha256 1de0407f…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（221/300）。
## 2026-12-21 · 第 222/300 轮（第 336 轮）— 终端 alternate screen 缓冲（v0.333.0）

### 本轮完成

- terminalPlainText处理CSI ?1049/?1047/?47 h/l：保存/恢复主rows+行列；alt空屏。DshTerminalTextTest新增1（3断言）→ **68单测**。
- TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.333.0/第336轮；v0.333.0（versionCode 334）已发布：workflow run `50726092519` 成功；latest manifest 0.333.0（code 334，size 11854002，sha256 63e67936…）；assemble/lint。

### 未做 / 限制

- 未真机验alternate screen；仍缺滚动区域/宽字符/更多VT；未跑完整ui-smoke；goal active（222/300）。
## 2026-12-21 · 第 223/300 轮（第 337 轮）— v0.333 debug alternate screen 改动后 UI 冒烟回归（v0.334.0，docs-only）

### 本轮完成

- 安装 v0.333.0-debug/code334 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal）；alternate screen 支持后无UI回归。
- 68单测/lint/build保持；README v0.334.0/第337轮；无代码改动；v0.334.0（versionCode 335）已发布：workflow run `50727098189` 成功；latest manifest 0.334.0（code 335，size 11854002，sha256 095795a0…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（223/300）。
## 2026-12-21 · 第 224/300 轮（第 338 轮）— ODS 合并 span / covered cell 支持 + 真机验证（v0.335.0）

### 本轮完成

- ODS parser读取number-columns-spanned，普通cell结束后追加值+空槽，跳过covered-table-cell防重复；继续repeat/cap64规律。
- 真机odsmerge.ods(merged span2+covered+after/next)→dump `merged |  | after\nnext`；截图ods-merged-preview-1080.png；删probe重启。
- ODS-PREVIEW/ACCEPTANCE更新；README v0.335.0/第338轮；v0.335.0（versionCode 336）已发布：workflow run `50727950662` 成功；latest manifest 0.335.0（code 336，size 11854006，sha256 8113b9fb…）；assemble/lint；68单测。

### 未做 / 限制

- 只占位列槽，不渲染真实合并视觉/边框/样式/公式/图片；未跑完整ui-smoke；goal active（224/300）。
## 2026-12-21 · 第 225/300 轮（第 339 轮）— v0.335 debug ODS span 改动后 UI 冒烟回归（v0.336.0，docs-only）

### 本轮完成

- 安装 v0.335.0-debug/code336 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；ODS span/covered cell处理未见UI回归。
- 68单测/lint/build保持；README v0.336.0/第339轮；无代码改动；v0.336.0（versionCode 337）已发布：workflow run `50728955102` 成功；latest manifest 0.336.0（code 337，size 11854002，sha256 768c5462…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（225/300）。
## 2026-12-21 · 第 226/300 轮（第 340 轮）— 终端alt screen/ODS span/0.336回归进展同步到收口交接（v0.337.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.336.0/code337/run50728955102/sha768c5462/size11854002/pub2026-12-21T04:38:31Z；记录v0.333 alt screen、v0.335 ODS span/covered（真机merged| |after/next）、v0.334/v0.336两次16 PASS回归；goal226/300。
- README v0.337.0/第340轮；无代码改动；v0.337.0（versionCode 338）已发布：workflow run `50729696858` 成功；latest manifest 0.337.0（code 338，size 11854002，sha256 13d9cee7…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（226/300）。
## 2026-12-21 · 第 227/300 轮（第 341 轮）— 终端 CSI r 滚动区域（v0.338.0）

### 本轮完成

- terminalPlainText新增scrollTop/scrollBottom与CSI r；LF到scrollBottom时区域内上滚（删top行+在bottom插空行），alt保存恢复滚动区。
- DshTerminalTextTest新增1（2断言）→ **69单测**；TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.338.0/第341轮；v0.338.0（versionCode 339）已发布：workflow run `50730478402` 成功；latest manifest 0.338.0（code 339，size 11854002，sha256 e3b5d241…）；assemble/lint。

### 未做 / 限制

- 未真机验滚动区；缺L/M滚动行、S/T、宽字符；未跑完整ui-smoke；goal active（227/300）。
## 2026-12-21 · 第 228/300 轮（第 342 轮）— v0.338 debug scroll region 改动后 UI 冒烟回归（v0.339.0，docs-only）

### 本轮完成

- 安装 v0.338.0-debug/code339 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal）；滚动区域支持后无UI回归。
- 69单测/lint/build保持；README v0.339.0/第342轮；无代码改动；v0.339.0（versionCode 340）已发布：workflow run `50731382148` 成功；latest manifest 0.339.0（code 340，size 11854002，sha256 0eb72209…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（228/300）。
## 2026-12-21 · 第 229/300 轮（第 343 轮）— 终端滚屏/插删行 CSI S,T,L,M（v0.340.0）

### 本轮完成

- terminalPlainText新增regionBounds/scrollRegionUp/Down与CSI S/T/L/M；基于滚动区域，默认当前rows。
- DshTerminalTextTest新增1（4断言）→ **70单测**；TERMINAL-KEYBAR/ACCEPTANCE更新；README v0.340.0/第343轮；v0.340.0（versionCode 341）已发布：workflow run `50732074372` 成功；latest manifest 0.340.0（code 341，size 11870386，sha256 983ccf28…）；assemble/lint。

### 未做 / 限制

- 未真机验滚屏/插删行；仍缺宽字符宽度/更多VT/真机ANSI；未跑完整ui-smoke；goal active（229/300）。
## 2026-12-21 · 第 230/300 轮（第 344 轮）— v0.340 debug 滚屏/插删行后 UI 冒烟回归（v0.341.0，docs-only）

### 本轮完成

- 安装 v0.340.0-debug/code341 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**（含 terminal）；S/T/L/M 支持后无UI回归。
- 70单测/lint/build保持；README v0.341.0/第344轮；无代码改动；v0.341.0（versionCode 342）已发布：workflow run `50733073279` 成功；latest manifest 0.341.0（code 342，size 11870386，sha256 f50b71d8…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（230/300）。
## 2026-12-21 · 第 231/300 轮（第 345 轮）— v0.338滚动区/0.340 S/T/L/M/0.341冒烟进展同步（v0.342.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.341.0/code342/run50733073279/sha f50b71d8/size11870386/pub2026-12-21T05:13:09Z；记录v0.338滚动区、v0.340 S/T/L/M插删行（70单测）、v0.339/0.341两次UI冒烟16 PASS；goal231/300。
- README v0.342.0/第345轮；无代码改动；v0.342.0（versionCode 343）已发布：workflow run `50733742957` 成功；latest manifest 0.342.0（code 343，size 11870390，sha256 f39fc671…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（231/300）。
## 2026-12-21 · 第 232/300 轮（第 346 轮）— TIFF Orientation tag274（v0.343.0）

### 本轮完成

- TiffDecoder处理orientation1..8（镜像/旋转/转置/transverse），5..8换宽高；TiffCompressionTest新增2×2 orientation6 → **71单测**。
- 真机Pillow160×96 tag274=6保存→Pillow size96×160；新debug搜索tifforient.tif打开→dump96×160/截图tiff-orient6-preview-1080.png；删probe重启。
- TIFF-PREVIEW/ACCEPTANCE更新；README v0.343.0/第346轮；v0.343.0（versionCode 344）已发布：workflow run `50734744732` 成功；latest manifest 0.343.0（code 344，size 11870390，sha256 c8a1991d…）；assemble/lint。

### 未做 / 限制

- 其它orientation未逐项真机；仍缺JPEG/CMYK/tiled/多页；未跑完整ui-smoke；goal active（232/300）。
## 2026-12-21 · 第 233/300 轮（第 347 轮）— v0.343 debug TIFF orientation 改动后 UI 冒烟回归（v0.344.0，docs-only）

### 本轮完成

- 安装 v0.343.0-debug/code344 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；TIFF orientation支持后无UI回归。
- 71单测/lint/build保持；README v0.344.0/第347轮；无代码改动；v0.344.0（versionCode 345）已发布：workflow run `50735835396` 成功；latest manifest 0.344.0（code 345，size 11870390，sha256 65bf2057…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（233/300）。
## 2026-12-21 · 第 234/300 轮（第 348 轮）— TIFF orientation / 0.344 UI冒烟进展同步到收口交接（v0.345.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.344.0/code345/run50735835396/sha65bf2057/size11870390/pub2026-12-21T05:35:24Z；记录v0.343 TIFF Orientation1..8、真机tag6 160×96→96×160+71单测、v0.344 UI冒烟16 PASS；goal234/300。
- README v0.345.0/第348轮；无代码改动；v0.345.0（versionCode 346）已发布：workflow run `50736618500` 成功；latest manifest 0.345.0（code 346，size 11870390，sha256 9500dfa7…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（234/300）。
## 2026-12-21 · 第 235/300 轮（第 349 轮）— 收口/交接/验收同步到最新 v0.345.0（v0.346.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.345.0/code346/run50736618500/sha9500dfa7/size11870390/pub2026-12-21T05:41:03Z；goal235/300。
- README v0.346.0/第349轮；无代码改动；v0.346.0（versionCode 347）已发布：workflow run `50737372802` 成功；latest manifest 0.346.0（code 347，size 11870390，sha256 ca9c1146…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（235/300）。
## 2026-12-21 · 第 236/300 轮（第 350 轮）— Agent 预设「模式说明」「如何使用」Dialog（v0.347.0）

### 本轮完成

- AgentPresetCard：模式说明/如何使用按钮接通 Dialog，显示 preset.description/id/default状态与点选卡设定默认的现有行为；关闭可回；每preset独立remember。
- 真机：设置→Agent预设→模式说明 dump含预设标识 standard·新任务默认+截图preset-mode-help-1080.png→关闭→如何使用 dump含当前状态新任务默认；重启回chat。
- 新增 PRESET-HELP.md；README v0.347.0/第350轮+链接；v0.347.0（versionCode 348）已发布：workflow run `50738155554` 成功；latest manifest 0.347.0（code 348，size 11870390，sha256 62ca27e4…）；71单测/assemble/lint；未跑完整ui-smoke。

### 未做 / 限制

- 仅展示已有预设说明/选择行为；自定义预设编辑、添加提供商、语言、导入会话等 gap-settings 仍未完成；goal active（236/300）。
## 2026-12-21 · 第 237/300 轮（第 351 轮）— v0.347 debug 预设说明Dialog后 UI 冒烟回归（v0.348.0，docs-only）

### 本轮完成

- 安装 v0.347.0-debug/code348 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；预设说明/如何使用Dialog与onClick改动后无UI回归。
- 71单测/lint/build保持；README v0.348.0/第351轮；无代码改动；v0.348.0（versionCode 349）已发布：workflow run `50739262020` 成功；latest manifest 0.348.0（code 349，size 11870390，sha256 0a7f0b5c…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（237/300）。
## 2026-12-21 · 第 238/300 轮（第 352 轮）— 模型列表折叠标题（v0.349.0）

### 本轮完成

- ProviderModelsSection「模型」标题从no-op改可折叠：expanded remember，隐藏/显示模型行+删除按钮+notice+添加模型；chevron旋转。
- 真机：设置→模型 tab初始3行；点标题→dump仅余标题；截图model-section-collapsed-1080.png；再点展开3行恢复；重启。
- 新增 MODEL-COLLAPSE.md；README v0.349.0/第352轮+链接；v0.349.0（versionCode 350）已发布：workflow run `50740190678` 成功；latest manifest 0.349.0（code 350，size 11870390，sha256 61ae12ac…）；71单测/assemble/lint。

### 未做 / 限制

- 仅本地折叠显示，不写Host配置；未跑完整ui-smoke；8pending；goal active（238/300）。
## 2026-12-21 · 第 239/300 轮（第 353 轮）— v0.349 debug 模型折叠后 UI 冒烟回归（v0.350.0，docs-only）

### 本轮完成

- 安装 v0.349.0-debug/code350 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；模型标题折叠改动后无UI回归。
- 71单测/lint/build保持；README v0.350.0/第353轮；无代码改动；v0.350.0（versionCode 351）已发布：workflow run `50741311473` 成功；latest manifest 0.350.0（code 351，size 11870386，sha256 e2f504d9…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（239/300）。
## 2026-12-21 · 第 240/300 轮（第 354 轮）— 预设说明Dialog/模型折叠/0.350回归进展同步到收口交接（v0.351.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.350.0/code351/run50741311473/sha e2f504d9/size11870386/pub2026-12-21T06:18:44Z；记录v0.347 Agent预设模式说明/如何使用Dialog真机、v0.349模型标题折叠真机、v0.348/v0.350两次16 PASS冒烟；goal240/300。
- README v0.351.0/第354轮；无代码改动；v0.351.0（versionCode 352）已发布：workflow run `50742103584` 成功；latest manifest 0.351.0（code 352，size 11870386，sha256 e1a6779d…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（240/300）。
## 2026-12-21 · 第 241/300 轮（第 355 轮）— 插件页「插件说明」Dialog（v0.352.0）

### 本轮完成

- PluginsContent：标题?按钮原no-op→helpOpen Dialog「插件说明」，说明本机插件/插件包/安装选项/刷新行为；底部关闭。
- 真机：安装新debug→左侧插件页→插件说明desc @[425,294] tap→dump文案/关闭→截图plugin-help-dialog-1080.png→关闭恢复插件页→重启。Host当时239插件/29包。
- 新增 PLUGIN-HELP.md；README v0.352.0/第355轮+链接；v0.352.0（versionCode 353）已发布：workflow run `50742931668` 成功；latest manifest 0.352.0（code 353，size 11870386，sha256 3b6e4496…）；71单测/assemble/lint。

### 未做 / 限制

- 仅说明，不改插件启停/安装；未跑完整ui-smoke；8pending；goal active（241/300）。
## 2026-12-21 · 第 242/300 轮（第 356 轮）— v0.352 debug 插件说明Dialog后 UI 冒烟回归（v0.353.0，docs-only）

### 本轮完成

- 安装 v0.352.0-debug/code353 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；插件说明Dialog与onHelp改动后无UI回归。
- 71单测/lint/build保持；README v0.353.0/第356轮；无代码改动；v0.353.0（versionCode 354）已发布：workflow run `50744027806` 成功；latest manifest 0.353.0（code 354，size 11870386，sha256 ca288a9c…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（242/300）。
## 2026-12-21 · 第 243/300 轮（第 357 轮）— 插件说明Dialog/0.353冒烟进展同步到收口交接（v0.354.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.353.0/code354/run50744027806/sha ca288a9c/size11870386/pub2026-12-21T06:37:53Z；记录v0.352插件说明Dialog真机+239插件/29包环境、v0.353 UI冒烟16 PASS；goal243/300。
- README v0.354.0/第357轮；无代码改动；v0.354.0（versionCode 355）已发布：workflow run `50744685711` 成功；latest manifest 0.354.0（code 355，size 11870390，sha256 911d3d1d…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（243/300）。
## 2026-12-21 · 第 244/300 轮（第 358 轮）— 收口/交接/验收同步到最新 v0.354.0（v0.355.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.354.0/code355/run50744685711/sha911d3d1d/size11870390/pub2026-12-21T06:43:15Z；goal244/300。
- README v0.355.0/第358轮；无代码改动；v0.355.0（versionCode 356）已发布：workflow run `50745485127` 首次 Maven 429 失败，`gh run rerun --failed` 后成功；latest manifest 0.355.0（code 356，size 11870386，sha256 53c52ab7…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（244/300）。
## 2026-12-21 · 第 245/300 轮（第 359 轮）— 「添加模型提供商」打开配置文档只读查看（v0.356.0）

### 本轮完成

- AddProviderButton原no-op→onClick传到SettingsContent.openSettingsDocument，打开既有「配置文件」Dialog（settings/describe只读当前值）。
- 真机：设置→模型→tap添加模型提供商→等2s→dump配置文件/只读；截图provider-open-config-1080.png可见llm-pi-ai.providers={}；关闭重启。
- 新增 PROVIDER-CONFIG-LINK.md；ACCEPTANCE更新说明只是只读，非新增提供商表单；README v0.356.0/第359轮+链接；v0.356.0（versionCode 357）已发布：workflow run `50747108147` 成功；latest manifest 0.356.0（code 357，size 11870390，sha256 50413887…）；71单测/assemble/lint。

### 未做 / 限制

- 不是可编辑的添加提供商向导；仍缺添加模型提供商、语言等gap-settings；未跑完整ui-smoke；goal active（245/300）。
## 2026-12-21 · 第 246/300 轮（第 360 轮）— v0.356 debug 添加提供商配置入口后 UI 冒烟回归（v0.357.0，docs-only）

### 本轮完成

- 安装 v0.356.0-debug/code357 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；AddProviderButton→配置Dialog接线无UI回归。
- 71单测/lint/build保持；README v0.357.0/第360轮；无代码改动；v0.357.0（versionCode 358）已发布：workflow run `50748331038` 成功；latest manifest 0.357.0（code 358，size 11870390，sha256 36b4c373…）。

### 未做 / 限制

- docs-only 回归记录；仍缺真正的添加提供商编辑；8 pending；goal active（246/300）。
## 2026-12-21 · 第 247/300 轮（第 361 轮）— 添加提供商配置入口/0.357冒烟进展同步到收口交接（v0.358.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.357.0/code358/run50748331038/sha36b4c373/size11870390/pub2026-12-21T07:09:55Z；记录v0.356 AddProviderButton→只读配置Dialog真机、v0.357 UI冒烟16 PASS；goal247/300。
- README v0.358.0/第361轮；无代码改动；v0.358.0（versionCode 359）已发布：workflow run `50749105220` 成功；latest manifest 0.358.0（code 359，size 11870390，sha256 49243daa…）；并修复STATUS-180/CLOSEOUT-180残留v0.354版本行至v0.357。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（247/300）。
## 2026-12-21 · 第 248/300 轮（第 362 轮）— 独立下载校验公开 v0.358.0 APK（v0.359.0，docs-only）

### 本轮完成

- 下载 v0.358.0 APK size11,870,390 → SHA256 49243daa… 与 manifest 一致；aapt2 code359/0.358.0/target36/DSH Web Native/MainActivity；apksigner 有效、cert SHA dbcdeaef…。
- 新增 docs/QA-358.md；README 文档列表加入口；README v0.359.0/第362轮；无代码改动；v0.359.0（versionCode 360）已发布：workflow run `50749954366` 成功；latest manifest 0.359.0（code 360，size 11870390，sha256 b93bd1cd…）。

### 未做 / 限制

- 未在emulator重装签名APK；8 pending；goal active（248/300）。
## 2026-12-21 · 第 249/300 轮（第 363 轮）— QA-358/最新 v0.359.0 同步到收口交接（v0.360.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.359.0/code360/run50749954366/sha b93bd1cd/size11870390/pub2026-12-21T07:21:09Z；记录QA-358独立下载校验（size/SHA/aapt2/apksigner）；goal249/300。
- README v0.360.0/第363轮；无代码改动；v0.360.0（versionCode 361）已发布：workflow run `50750697225` 成功；latest manifest 0.360.0（code 361，size 11870386，sha256 ed9bf018…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（249/300）。
## 2026-12-21 · 第 250/300 轮（第 364 轮）— 新增第250轮检查点（v0.361.0，docs-only）

### 本轮完成

- 新增 docs/CHECKPOINT-250.md：未完成8pending/active250-300；v0.360/code361/run50750697225/shaed9bf018；71单测（terminal12）；安装v0.356-debug/code357、ui-smoke16 PASS；TIFF/ODS/设置/插件/取消修复真机证据；8 gap摘要与余下流程。
- README 加入口；README v0.361.0/第364轮；无代码改动；v0.361.0（versionCode 362）已发布：workflow run `50751617675` 成功；latest manifest 0.361.0（code 362，size 11870390，sha256 f94e49a2…）。

### 未做 / 限制

- docs-only 检查点；8 pending 未完成；goal active（250/300）。
## 2026-12-21 · 第 251/300 轮（第 365 轮）— CHECKPOINT-250/最新 v0.361.0 同步到收口交接（v0.362.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.361.0/code362/run50751617675/sha f94e49a2/size11870390/pub2026-12-21T07:34:15Z；记录CHECKPOINT-250与当前质量门；goal251/300。
- README v0.362.0/第365轮；无代码改动；v0.362.0（versionCode 363）已发布：workflow run `50752726883` 成功；latest manifest 0.362.0（code 363，size 11870386，sha256 9ba2f6e7…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（251/300）。
## 2026-12-21 · 第 252/300 轮（第 366 轮）— 设置版本卡显示真实 APK 版本（v0.363.0）

### 本轮完成

- VersionCard硬编码「当前版本：0.3.0-rc.4」→BuildConfig.VERSION_NAME/VERSION_CODE，显示当前安装版本。
- 真机：安装bump前debug0.362.0-debug/363→设置通用→下滑5次→dump `当前版本：v0.362.0-debug（363）`；截图settings-version-1080.png；重启。
- 新增 VERSION-DISPLAY.md；README v0.363.0/第366轮+链接；v0.363.0（versionCode 364）已发布：workflow run `50753687842` 成功；latest manifest 0.363.0（code 364，size 11870386，sha256 1f2b1c70…）；71单测/assemble/lint。

### 未做 / 限制

- 仅版本显示真实性修复；未改更新逻辑；未跑完整ui-smoke；8pending；goal active（252/300）。
## 2026-12-21 · 第 253/300 轮（第 367 轮）— v0.363 debug 真实版本显示后 UI 冒烟回归（v0.364.0，docs-only）

### 本轮完成

- 安装 v0.363.0-debug/code364 到 emulator-5556，重跑 node tools\ui-smoke.mjs → **16 PASS行 / UI-SMOKE PASSED exit0**；VersionCard改动后无UI回归。
- 71单测/lint/build保持；README v0.364.0/第367轮；无代码改动；v0.364.0（versionCode 365）已发布：workflow run `50754868978` 成功；latest manifest 0.364.0（code 365，size 11870390，sha256 2764a385…）。

### 未做 / 限制

- docs-only 回归记录；8 pending；goal active（253/300）。
## 2026-12-21 · 第 254/300 轮（第 368 轮）— 真实版本显示/0.364 UI冒烟进展同步到收口交接（v0.365.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.364.0/code365/run50754868978/sha2764a385/size11870390/pub2026-12-21T07:56:44Z；记录v0.363 VersionCard BuildConfig真实版本真机+截图、v0.364 UI冒烟16 PASS；goal254/300。
- README v0.365.0/第368轮；无代码改动；v0.365.0（versionCode 366）已发布：workflow run `50755754646` 成功；latest manifest 0.365.0（code 366，size 11870390，sha256 d9235ccd…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（254/300）。
## 2026-12-21 · 第 255/300 轮（第 369 轮）— 收口/交接/验收同步到最新 v0.365.0（v0.366.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.365.0/code366/run50755754646/sha d9235ccd/size11870390/pub2026-12-21T08:01:43Z；goal255/300。
- README v0.366.0/第369轮；无代码改动；v0.366.0（versionCode 367）已发布：workflow run `50756546903` 成功；latest manifest 0.366.0（code 367，size 11870386，sha256 61165b07…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（255/300）。
## 2026-12-21 · 第 256/300 轮（第 370 轮）— 收口/交接/验收同步到最新 v0.366.0（v0.367.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.366.0/code367/run50756546903/sha61165b07/size11870386/pub2026-12-21T08:08:36Z；goal256/300。
- README v0.367.0/第370轮；无代码改动；v0.367.0（versionCode 368）已发布：workflow run `50757580602` 成功；latest manifest 0.367.0（code 368，size 11870390，sha256 f75f0300…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（256/300）。
## 2026-12-21 · 第 257/300 轮（第 371 轮）— DeepSeek 会话 ZIP 导入（v0.368.0）

### 本轮完成

- DshApiClient新增deepseekImportLimits（deepseekChatImport/limits）和deepseekImportArchive（Cookie POST /api/deepseek-chat-import/archive?workspaceId=… application/octet-stream，NDJSON progress/outcome，读超时600s，InputStream流式复制）；新DshDeepseekImportLimits/Outcome。
- SettingsContent：导入DeepSeek会话按钮原no-op→Dialog；打开时读limits(5,368,709,120B/1000会话/account true)+workspace/follow baseline(8个工作区，默认default-workspace，可切换)；SAF选ZIP显示名/字节数并限制大小；上传中/进度/成功摘要/错误；主线程更新progress。
- 真机：假ZIP11B→Host outcome错误"not a readable ZIP archive"；756B最小合法导出(v3/1索引/1问答)→progress1/1→成功1会话→default-workspace路径；重启侧栏出现Imported probe — native Android，点开显示Hello from imported export/Imported reply OK。截图deepseek-import-success-1080.png、deepseek-import-chat-1080.png。
- UI smoke仍16 PASS行；71单测/assemble/lint；新增DEEPSEEK-IMPORT.md；README/ACCEPTANCE修正；v0.368.0(code369) 已发布：workflow run `50759637637` 成功；latest manifest 0.368.0（code 369，size 11886774，sha256 775bd176…）。
- 限制：仅上传ZIP，无账号导入/上传字节进度/取消/自动刷新；gap-settings仍pending（其余快捷键编辑/添加提供商/语言等）。

### 未做 / 限制

- 导入了一条合成会话到reference Host default-workspace（Imported probe — native Android，756B测试），未删除；不声称账号导入完成；goal active（257/300）。
## 2026-12-21 · 第 258/300 轮（第 372 轮）— DeepSeek ZIP 导入进展同步到收口交接（v0.369.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.368.0/code369/run50759637637/sha775bd176/size11886774/pub2026-12-21T08:27:46Z；记录v0.368 ZIP导入真机成功+假ZIP错误+UI smoke16 PASS；gap-settings仍pending但注明ZIP上传已做、账号导入/取消/字节进度/自动刷新等未做；goal258/300。
- README v0.369.0/第372轮；无代码改动；v0.369.0（versionCode 370）已发布：workflow run `50760505985` 成功（首次 watch 遇 gh API EOF，重查后在跑，再 watch 成功）；latest manifest 0.369.0（code 370，size 11886774，sha256 8aab84a4…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（258/300）。
## 2026-12-21 · 第 259/300 轮（第 373 轮）— 收口/交接/验收同步到最新 v0.369.0（v0.370.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.369.0/code370/run50760505985/sha8aab84a4/size11886774/pub2026-12-21T08:34:19Z；goal259/300。
- README v0.370.0/第373轮；无代码改动；v0.370.0（versionCode 371）已发布：workflow run `50761539335` 成功；latest manifest 0.370.0（code 371，size 11886770，sha256 c3ada832…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（259/300）。
## 2026-12-21 · 第 260/300 轮（第 374 轮）— 独立下载校验公开 v0.370.0 APK（v0.371.0，docs-only）

### 本轮完成

- 下载v0.370.0 APK size11,886,770→SHA256 c3ada832…与manifest一致；aapt2 code371/0.370.0/compile36；apksigner证书dbcdeaef…；QA-370.md。
- README 加入口；README v0.371.0/第374轮；无代码改动；v0.371.0（versionCode 372）已发布：workflow run `50762555160` 成功；latest manifest 0.371.0（code 372，size 11886770，sha256 4d4bd27c…）。

### 未做 / 限制

- 未在emulator重装release APK；8 pending；goal active（260/300）。
## 2026-12-21 · 第 261/300 轮（第 375 轮）— QA-370/最新 v0.371.0 同步到收口交接（v0.372.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.371.0/code372/run50762555160/sha4d4bd27c/size11886770/pub2026-12-21T08:46:32Z；记录QA-370公开APK校验；goal261/300。
- README v0.372.0/第375轮；无代码改动；v0.372.0（versionCode 373）已发布：workflow run `50763447858` 成功；latest manifest 0.372.0（code 373，size 11886774，sha256 f5bb6854…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（261/300）。
## 2026-12-21 · 第 262/300 轮（第 376 轮）— 刷新 FINAL-VERIFICATION 到导入验证构建（v0.373.0，docs-only）

### 本轮完成

- docs/FINAL-VERIFICATION.md 顶部新复验：HEAD f20dbdd/tagv0.372.0 clean；已安装debug v0.367.0-debug/code368；导入改动后 UI smoke16 PASS；71单测；QA-370；latest0.372.0；v0.368 ZIP导入真机成功证据；TIFF/ODS/设置最新证据；8pending未完成、goal262/300。
- README v0.373.0/第376轮；无代码改动；v0.373.0（versionCode 374）已发布：workflow run `50764384386` 成功；latest manifest 0.373.0（code 374，size 11886770，sha256 8a99cad9…）。

### 未做 / 限制

- docs-only 刷新；8 pending 未完成；goal active（262/300）。
## 2026-12-21 · 第 263/300 轮（第 377 轮）— FINAL-VERIFICATION刷新/最新 v0.373.0 同步到收口交接（v0.374.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.373.0/code374/run50764384386/sha8a99cad9/size11886770/pub2026-12-21T08:58:05Z；记录FINAL-VERIFICATION刷新到导入验证构建；goal263/300。
- README v0.374.0/第377轮；无代码改动；v0.374.0（versionCode 375）已发布：workflow run `50765267456` 成功；latest manifest 0.374.0（code 375，size 11886774，sha256 436c537c…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（263/300）。
## 2026-12-21 · 第 264/300 轮（第 378 轮）— 收口/交接/验收同步到最新 v0.374.0（v0.375.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.374.0/code375/run50765267456/sha436c537c/size11886774/pub2026-12-21T09:04:33Z；goal264/300。
- README v0.375.0/第378轮；无代码改动；v0.375.0（versionCode 376）已发布：workflow run `50766307977` 成功；latest manifest 0.375.0（code 376，size 11886774，sha256 9be3dd16…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（264/300）。
## 2026-12-21 · 第 265/300 轮（第 379 轮）— 收口/交接/验收同步到最新 v0.375.0（v0.376.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.375.0/code376/run50766307977/sha9be3dd16/size11886774/pub2026-12-21T09:10:17Z；goal265/300。
- README v0.376.0/第379轮；无代码改动；v0.376.0（versionCode 377）已发布：workflow run `50767258357` 首次Maven 429失败，`gh run rerun --failed`后成功；latest manifest 0.376.0（code 377，size 11886774，sha256 aecf36c5…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（265/300）。
## 2026-12-21 · 第 266/300 轮（第 380 轮）— 收口/交接/验收同步到最新 v0.376.0（v0.377.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.376.0/code377/run50767258357/sha aecf36c5/size11886774/pub2026-12-21T09:20:36Z；记录首次Maven429后rerun成功；goal266/300。
- README v0.377.0/第380轮；无代码改动；v0.377.0（versionCode 378）已发布：workflow run `50769026466` 成功；latest manifest 0.377.0（code 378，size 11886774，sha256 80893d77…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（266/300）。
## 2026-12-21 · 第 267/300 轮（第 381 轮）— 收口/交接/验收同步到最新 v0.377.0（v0.378.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.377.0/code378/run50769026466/sha80893d77/size11886774/pub2026-12-21T09:25:10Z；goal267/300。
- README v0.378.0/第381轮；无代码改动；v0.378.0（versionCode 379）已发布：workflow run `50769850482` 成功；latest manifest 0.378.0（code 379，size 11886774，sha256 06d97243…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（267/300）。
## 2026-12-21 · 第 268/300 轮（第 382 轮）— 收口/交接/验收同步到最新 v0.378.0（v0.379.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.378.0/code379/run50769850482/sha06d97243/size11886774/pub2026-12-21T09:30:47Z；goal268/300。
- README v0.379.0/第382轮；无代码改动；v0.379.0（versionCode 380）已发布：workflow run `50770841398` 成功；latest manifest 0.379.0（code 380，size 11886774，sha256 a978c523…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（268/300）。
## 2026-12-21 · 第 269/300 轮（第 383 轮）— 收口/交接/验收同步到最新 v0.379.0（v0.380.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.379.0/code380/run50770841398/sha a978c523/size11886774/pub2026-12-21T09:36:08Z；goal269/300。
- README v0.380.0/第383轮；无代码改动；v0.380.0（versionCode 381）已发布：workflow run `50771765207` 成功；latest manifest 0.380.0（code 381，size 11886774，sha256 ef3eefbf…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（269/300）。
## 2026-12-21 · 第 270/300 轮（第 384 轮）— 收口/交接/验收同步到最新 v0.380.0（v0.381.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.380.0/code381/run50771765207/shaef3eefbf/size11886774/pub2026-12-21T09:42:22Z；goal270/300。
- README v0.381.0/第384轮；无代码改动；v0.381.0（versionCode 382）已发布：workflow run `50772842510` 成功；latest manifest 0.381.0（code 382，size 11886774，sha256 9408a5e4…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（270/300）。
## 2026-12-21 · 第 271/300 轮（第 385 轮）— 新增交接快照 FINAL-HANDOFF-2026-12-21（v0.382.0，docs-only）

### 本轮完成

- 新增 docs/FINAL-HANDOFF-2026-12-21.md：仓库/goal/timeline8pending、最新v0.381.0/code382/run50772842510/sha9408a5e4、上一条代码v0.368 ZIP导入细节、v0.363真实版本/v0.356配置入口/v0.352插件说明/v0.349模型折叠/v0.347预设帮助/v0.343 TIFF方向、质量门71单测/debug0.367/code368/ui-smoke16、QA-370、环境与每轮发布流程、8pending后续任务。
- README 文件列表与 v0.382.0/第385轮；无代码改动；v0.382.0（versionCode 383）已发布：workflow run `50773909084` 成功；latest manifest 0.382.0（code 383，size 11886774，sha256 2b616b22…）。

### 未做 / 限制

- docs-only；8 pending 未完成、goal active（271/300），不标 complete。
## 2026-12-21 · 第 272/300 轮（第 386 轮）— 交接快照/最新 v0.382.0 同步到收口交接（v0.383.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.382.0/code383/run50773909084/sha2b616b22/size11886774/pub2026-12-21T09:53:14Z；记录FINAL-HANDOFF-2026-12-21快照；goal272/300。
- README v0.383.0/第386轮；无代码改动；v0.383.0（versionCode 384）已发布：workflow run `50774697279` 成功；latest manifest 0.383.0（code 384，size 11886770，sha256 1ca9130e…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（272/300）。
## 2026-12-21 · 第 273/300 轮（第 387 轮）— 收口/交接/验收同步到最新 v0.383.0（v0.384.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.383.0/code384/run50774697279/sha1ca9130e/size11886770/pub2026-12-21T09:59:17Z；goal273/300。
- README v0.384.0/第387轮；无代码改动；v0.384.0（versionCode 385）已发布：workflow run `50775724372` 成功；latest manifest 0.384.0（code 385，size 11886774，sha256 787405fb…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（273/300）。
## 2026-12-21 · 第 274/300 轮（第 388 轮）— 收口/交接/验收同步到最新 v0.384.0（v0.385.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.384.0/code385/run50775724372/sha787405fb/size11886774/pub2026-12-21T10:05:43Z；goal274/300。
- README v0.385.0/第388轮；无代码改动；v0.385.0（versionCode 386）已发布：workflow run `50776849336` 成功；latest manifest 0.385.0（code 386，size 11886774，sha256 8e5540ef…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（274/300）。
## 2026-12-21 · 第 275/300 轮（第 389 轮）— 收口/交接/验收同步到最新 v0.385.0（v0.386.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.385.0/code386/run50776849336/sha8e5540ef/size11886774/pub2026-12-21T10:11:19Z；goal275/300。
- README v0.386.0/第389轮；无代码改动；v0.386.0（versionCode 387）已发布：workflow run `50777832338` 成功；latest manifest 0.386.0（code 387，size 11886774，sha256 bf3a02bf…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（275/300）。
## 2026-12-21 · 第 276/300 轮（第 390 轮）— 收口/交接/验收同步到最新 v0.386.0（v0.387.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.386.0/code387/run50777832338/sha bf3a02bf/size11886774/pub2026-12-21T10:17:39Z；goal276/300。
- README v0.387.0/第390轮；无代码改动；v0.387.0（versionCode 388）已发布：workflow run `50778947648` 成功；latest manifest 0.387.0（code 388，size 11886774，sha256 dc69986e…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（276/300）。
## 2026-12-21 · 第 277/300 轮（第 391 轮）— 收口/交接/验收同步到最新 v0.387.0（v0.388.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.387.0/code388/run50778947648/sha dc69986e/size11886774/pub2026-12-21T10:24:07Z；goal277/300。
- README v0.388.0/第391轮；无代码改动；v0.388.0（versionCode 389）已发布：workflow run `50780042289` 成功；latest manifest 0.388.0（code 389，size 11886774，sha256 29457417…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（277/300）。
## 2026-12-21 · 第 278/300 轮（第 392 轮）— 收口/交接/验收同步到最新 v0.388.0（v0.389.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.388.0/code389/run50780042289/sha29457417/size11886774/pub2026-12-21T10:29:47Z；goal278/300。
- README v0.389.0/第392轮；无代码改动；v0.389.0（versionCode 390）已发布：workflow run `50781003392` 成功；latest manifest 0.389.0（code 390，size 11886774，sha256 c7739973…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（278/300）。
## 2026-12-21 · 第 279/300 轮（第 393 轮）— 收口/交接/验收同步到最新 v0.389.0（v0.390.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.389.0/code390/run50781003392/sha c7739973/size11886774/pub2026-12-21T10:34:24Z；goal279/300。
- README v0.390.0/第393轮；无代码改动；v0.390.0（versionCode 391）已发布：workflow run `50781762546` 成功；latest manifest 0.390.0（code 391，size 11886774，sha256 82aa0850…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（279/300）。
## 2026-12-21 · 第 280/300 轮（第 394 轮）— 收口/交接/验收同步到最新 v0.390.0（v0.391.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.390.0/code391/run50781762546/sha82aa0850/size11886774/pub2026-12-21T10:40:44Z；goal280/300。
- README v0.391.0/第394轮；无代码改动；v0.391.0（versionCode 392）已发布：workflow run `50782842889` 成功；latest manifest 0.391.0（code 392，size 11886774，sha256 621dbd39…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（280/300）。
## 2026-12-21 · 第 281/300 轮（第 395 轮）— 收口/交接/验收同步到最新 v0.391.0（v0.392.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.391.0/code392/run50782842889/sha621dbd39/size11886774/pub2026-12-21T10:46:12Z；goal281/300。
- README v0.392.0/第395轮；无代码改动；v0.392.0（versionCode 393）已发布：workflow run `50783738926` 成功；latest manifest 0.392.0（code 393，size 11886774，sha256 312c70b1…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（281/300）。
## 2026-12-21 · 第 282/300 轮（第 396 轮）— 收口/交接/验收同步到最新 v0.392.0（v0.393.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.392.0/code393/run50783738926/sha312c70b1/size11886774/pub2026-12-21T10:51:41Z；goal282/300。
- README v0.393.0/第396轮；无代码改动；v0.393.0（versionCode 394）已发布：workflow run `50784663636` 成功；latest manifest 0.393.0（code 394，size 11886770，sha256 4d585d42…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（282/300）。
## 2026-12-21 · 第 283/300 轮（第 397 轮）— 新增第300轮收口预览 CLOSEOUT-300（v0.394.0，docs-only）

### 本轮完成

- 新增 docs/CLOSEOUT-300.md：最新v0.393.0/code394/run50784663636/sha4d585d42、最新app代码v0.368.0 ZIP导入及证据、7项近期app改动词表、8pending逐条未做/限制、接手后流程与环境入口、禁止伪称complete。
- README 文件列表与 v0.394.0/第397轮；无代码改动；v0.394.0（versionCode 395）已发布：workflow run `50785676706` 成功；latest manifest 0.394.0（code 395，size 11886774，sha256 11a96fcf…）。

### 未做 / 限制

- docs-only；8 pending 未完成、goal active（283/300），不标 complete。
## 2026-12-21 · 第 284/300 轮（第 398 轮）— CLOSEOUT-300/最新 v0.394.0 同步到收口交接（v0.395.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.394.0/code395/run50785676706/sha11a96fcf/size11886774/pub2026-12-21T11:04:32Z；记录CLOSEOUT-300收口预览；goal284/300。
- README v0.395.0/第398轮；无代码改动；v0.395.0（versionCode 396）已发布：workflow run `50786803786` 成功；latest manifest 0.395.0（code 396，size 11886774，sha256 f299e28b…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（284/300）。
## 2026-12-21 · 第 285/300 轮（第 399 轮）— 收口/交接/验收同步到最新 v0.395.0（v0.396.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.395.0/code396/run50786803786/sha f299e28b/size11886774/pub2026-12-21T11:10:01Z；goal285/300。
- README v0.396.0/第399轮；无代码改动；v0.396.0（versionCode 397）已发布：workflow run `50787748182` 成功；latest manifest 0.396.0（code 397，size 11886774，sha256 35f742bd…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（285/300）。
## 2026-12-21 · 第 286/300 轮（第 400 轮）— 收口/交接/验收同步到最新 v0.396.0（v0.397.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.396.0/code397/run50787748182/sha35f742bd/size11886774/pub2026-12-21T11:16:25Z；goal286/300。
- README v0.397.0/第400轮；无代码改动；v0.397.0（versionCode 398）已发布：workflow run `50788863373` 成功；latest manifest 0.397.0（code 398，size 11886774，sha256 66015feb…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（286/300）。
## 2026-12-21 · 第 287/300 轮（第 401 轮）— 收口/交接/验收同步到最新 v0.397.0（v0.398.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.397.0/code398/run50788863373/sha66015feb/size11886774/pub2026-12-21T11:22:32Z；goal287/300。
- README v0.398.0/第401轮；无代码改动；v0.398.0（versionCode 399）已发布：workflow run `50789923035` 成功；latest manifest 0.398.0（code 399，size 11886774，sha256 b4028160…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（287/300）。
## 2026-12-21 · 第 288/300 轮（第 402 轮）— 收口/交接/验收同步到最新 v0.398.0（v0.399.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.398.0/code399/run50789923035/shab4028160/size11886774/pub2026-12-21T11:28:08Z；goal288/300。
- README v0.399.0/第402轮；无代码改动；v0.399.0（versionCode 400）已发布：workflow run `50790865843` 成功；latest manifest 0.399.0（code 400，size 11886774，sha256 e9ed627b…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（288/300）。
## 2026-12-21 · 第 289/300 轮（第 403 轮）— 收口/交接/验收同步到最新 v0.399.0（v0.400.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.399.0/code400/run50790865843/shae9ed627b/size11886774/pub2026-12-21T11:35:03Z；goal289/300。
- README v0.400.0/第403轮；无代码改动；v0.400.0（versionCode 401）已发布：workflow run `50792033354` 成功；latest manifest 0.400.0（code 401，size 11886774，sha256 996082b0…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（289/300）。
## 2026-12-21 · 第 290/300 轮（第 404 轮）— 刷新 CLOSEOUT-300 到当前与最新 v0.400.0（v0.401.0，docs-only）

### 本轮完成

- CLOSEOUT-300顶部更新为第290–300轮预览：最新v0.400.0/code401/run50792033354/sha996082b0/size11886774；docs-only区间v0.369→v0.400；goal本轮290；8pending未完成仍保留。
- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.400.0/code401/run50792033354/sha996082b0；README v0.401.0/第404轮；无代码改动；v0.401.0（versionCode 402）已发布：workflow run `50792994550` 成功；latest manifest 0.401.0（code 402，size 11886774，sha256 900175ad…）。

### 未做 / 限制

- docs-only；8 pending 未完成；goal active（290/300），不标 complete。
## 2026-12-21 · 第 291/300 轮（第 405 轮）— 收口/交接/验收同步到最新 v0.401.0（v0.402.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.401.0/code402/run50792994550/sha900175ad/size11886774/pub2026-12-21T11:46:02Z；goal291/300。
- README v0.402.0/第405轮；无代码改动；v0.402.0（versionCode 403）已发布：workflow run `50793821026` 成功；latest manifest 0.402.0（code 403，size 11886774，sha256 6b5a0090…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（291/300）。
## 2026-12-21 · 第 292/300 轮（第 406 轮）— 收口/交接/验收同步到最新 v0.402.0（v0.403.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.402.0/code403/run50793821026/sha6b5a0090/size11886774/pub2026-12-21T11:51:59Z；goal292/300。
- README v0.403.0/第406轮；无代码改动；v0.403.0（versionCode 404）已发布：workflow run `50794768952` 成功；latest manifest 0.403.0（code 404，size 11886774，sha256 e509a8fa…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（292/300）。
## 2026-12-21 · 第 293/300 轮（第 407 轮）— 收口/交接/验收同步到最新 v0.403.0（v0.404.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.403.0/code404/run50794768952/shae509a8fa/size11886774/pub2026-12-21T11:58:19Z；goal293/300。
- README v0.404.0/第407轮；无代码改动；v0.404.0（versionCode 405）已发布：workflow run `50795797760` 成功；latest manifest 0.404.0（code 405，size 11886770，sha256 54bca741…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（293/300）。
## 2026-12-21 · 第 294/300 轮（第 408 轮）— 收口/交接/验收同步到最新 v0.404.0（v0.405.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.404.0/code405/run50795797760/sha54bca741/size11886770/pub2026-12-21T12:04:09Z；goal294/300。
- README v0.405.0/第408轮；无代码改动；v0.405.0（versionCode 406）已发布：workflow run `50796803710` 成功；latest manifest 0.405.0（code 406，size 11886774，sha256 1a957b47…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（294/300）。
## 2026-12-21 · 第 295/300 轮（第 409 轮）— 收口/交接/验收同步到最新 v0.405.0（v0.406.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.405.0/code406/run50796803710/sha1a957b47/size11886774/pub2026-12-21T12:09:11Z；goal295/300。
- README v0.406.0/第409轮；无代码改动；v0.406.0（versionCode 407）已发布：workflow run `50797645884` 成功；latest manifest 0.406.0（code 407，size 11886774，sha256 010756c4…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（295/300）。
## 2026-12-21 · 第 296/300 轮（第 410 轮）— 收口/交接/验收同步到最新 v0.406.0（v0.407.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.406.0/code407/run50797645884/sha010756c4/size11886774/pub2026-12-21T12:15:16Z；goal296/300。
- README v0.407.0/第410轮；无代码改动；v0.407.0（versionCode 408）已发布：workflow run `50798693719` 成功；latest manifest 0.407.0（code 408，size 11886774，sha256 1031cc43…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（296/300）。
## 2026-12-21 · 第 297/300 轮（第 411 轮）— 收口/交接/验收同步到最新 v0.407.0（v0.408.0，docs-only）

### 本轮完成

- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.407.0/code408/run50798693719/sha1031cc43/size11886774/pub2026-12-21T12:21:15Z；goal297/300。
- README v0.408.0/第411轮；无代码改动；v0.408.0（versionCode 409）已发布：workflow run `50799771802` 成功；latest manifest 0.408.0（code 409，size 11886774，sha256 dee4159a…）。

### 未做 / 限制

- docs-only 同步；8 pending 未完成；goal active（297/300）。
## 2026-12-21 · 第 298/300 轮（第 412 轮）— 最终刷新 CLOSEOUT-300 与最新 v0.408.0（v0.409.0，docs-only）

### 本轮完成

- CLOSEOUT-300顶部更新为第298–300轮收口预览：最新v0.408.0/code409/run50799771802/sha dee4159a/size11886774；docs-only区间v0.369→v0.408；goal本轮298；8pending未完成不标complete。
- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.408.0；README v0.409.0/第412轮；无代码改动；v0.409.0（versionCode 410）已发布：workflow run `50800843670` 成功；latest manifest 0.409.0（code 410，size 11886774，sha256 85e3bac3…）。

### 未做 / 限制

- docs-only；8 pending 未完成；goal active（298/300）。
## 2026-12-21 · 第 299/300 轮（第 413 轮）— 最终同步 CLOSEOUT-300 到 v0.409.0（v0.410.0，docs-only）

### 本轮完成

- CLOSEOUT-300更新为第299–300轮收口预览：最新v0.409.0/code410/run50800843670/sha85e3bac3/size11886774；docs-only区间v0.369→v0.409；goal本轮299；8pending未完成不标complete。
- CLOSEOUT/STATUS/HANDOFF/ACCEPTANCE同步最新v0.409.0；README v0.410.0/第413轮；无代码改动；v0.410.0（versionCode 411）已发布：workflow run `50802010050` 成功；latest manifest 0.410.0（code 411，size 11886770，sha256 1b2ed169…）。

### 未做 / 限制

- docs-only；8 pending 未完成；goal active（299/300）。到300后需用户明确解除才能继续；不要标 complete。
## 2026-12-21 · 第 300/300 轮（第 414 轮）— 最终收口：CLOSEOUT-300/FINAL-VERIFICATION 定稿（v0.411.0，docs-only）

### 本轮完成

- CLOSEOUT-300改为第300/300轮最终收口：latest v0.410.0/code411/run50802010050/sha1b2ed169/size11886770；docs-only区间v0.369→v0.410；goal roundsStarted300/max300已到上限、未标complete、未解除不再自动继续；8 pending未完成及限制保留；FINAL-HANDOFF注明最终状态看CLOSEOUT。
- FINAL-VERIFICATION顶部改为最终复验，point到latest v0.410.0/code411/sha1b2ed169、tagv0.410.0、71单测、debug0.367与UI smoke16、v0.368 ZIP导入证据；保留旧记录。
- v0.411.0（versionCode 412）已发布：workflow run `50803194323` 成功；latest manifest 0.411.0（code 412，size 11886770，sha256 fc98bd98…）；README/PROGRESS同步；71单测/assemble/lint。

### 未做 / 限制

- 原始目标仍未全部达成：8 pending；goal active但已到300/300轮上限，不标complete；需用户明确解除才能继续。
## 2026-12-21 22:42 · 用户解除轮次上限（维护记录，非新功能轮）

- 用户明确：「解除受阻的目标任务，轮数不设上限」。get_goal 读到 blocked(round-limit)/revision20/disarmed；update_goal edit 将 maxGoalRounds 300→2147483647（revision21），再 resume → phase=active、armed、revision22、roundsStarted=300。不标 complete，8 pending 原样保留。
- CLOSEOUT-300 / FINAL-VERIFICATION 的 blocked/300上限表述更新为 active/可继续；v0.412.0（versionCode 413）已发布：workflow run `50825513627` 成功；latest manifest 0.412.0（code 413，size 11886770，sha256 685ed1da…）；无代码改动；71单测/assemble/lint 通过。
## 2026-12-21 · 第 301 轮（第 415 轮）— 终端纯文本双宽字符占两列（v0.413.0）

### 本轮完成

- DshTerminalClient terminalPlainText：新 isTerminalWideChar（BMP CJK/韩文/假名/全角标点等）；宽字符输出在下一格写TERMINAL_WIDE_CONTINUATION占位并col+=2；\b遇宽字续格整对删除；输出前normalizeTerminalWideCells把孤立半格改空格并去掉占位符，防NUL泄漏；覆盖/CSI G/H/X/P等按列。
- DshTerminalTextTest加4条宽字符测试（占两列/3G/1D、覆盖两格、backspace整对、erase/delete孤立半格修复）；总单测71→75（此文件12→16）；testDebugUnitTest通过。
- 新增 docs/TERMINAL-WIDE-CHARS.md；ACCEPTANCE/README更新；v0.413.0（versionCode 414）已发布：workflow run `50827064421` 首次Maven429失败，`gh run rerun --failed`后成功；latest manifest 0.413.0（code 414，size 11886774，sha256 9a648f87…）；testDebugUnitTest(75)/assembleDebug/lintDebug通过；安装v0.413.0-debug/code414后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。限制：仍非完整VT，emoji/组合字宽/真机ANSI未验。
## 2026-12-21 · 第 302 轮（第 416 轮）— ODS number-rows-repeated 行重复预览（v0.414.0）

### 本轮完成

- RightSidebarContent ODS：table-row 读取 number-rows-repeated（coerce1..200），非空行按预算重复输出，每工作表最多200行；空白/百万空行依旧不输出。新增 OdsRowRepeat.kt 与2单测（总75→77），test/assemble通过。
- 真机 emulator-5556：Host default-workspace 放 odsrepeatprobe.ods（once1/repeat3/cap500/blank1048576），右侧搜索打开，dump 计数 once1 repeat3 cap196，总200行；截图 ods-row-repeat-1080.png；验证后删除临时ODS并重启。
- 新增 docs/ODS-ROW-REPEAT.md；ACCEPTANCE/README更新；README修正历史字面反引号n共25处；v0.414.0（versionCode 415）已发布：workflow run `50830302008` 成功；latest manifest 0.414.0（code 415，size 11886774，sha256 8fae1c7c…）；bump+CHANGELOG；安装0.413.0-debug/code414（含ODS改动）后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。
## 2026-12-21 · 第 303 轮（第 417 轮）— DeepSeek 导入成功后自动刷新会话列表（v0.415.0）

### 本轮完成

- SettingsContent import成功分支：outcome.ok→DshApiClient.listSessions()→onStateChange(state.adoptSessionList(latest,state.selectedSessionId))，保持当前选中会话；listSessions失败捕获并提示重开侧栏；成功文案改为「会话列表已自动刷新」。
- 真机：新最小导出786B（title Imported auto-refresh probe）→progress1/1→成功提示自动刷新→关闭对话框/设置返回→未重启打开侧栏，dump显示「Imported auto-refresh probe」在OK之后、旧Imported probe之前；截图deepseek-import-autorefresh-1080.png。验证后未删该合成会话。
- 更新 DEEPSEEK-IMPORT/ACCEPTANCE/README；v0.415.0（versionCode 416）已发布：workflow run `50832615440` 成功；latest manifest 0.415.0（code 416，size 11886774，sha256 0f85f34b…）；testDebugUnitTest(77)/assembleDebug/lintDebug通过；UI smoke首次因重启落到新建会话而失败，侧栏重新选中OK后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；限制：账号导入/字节进度/上传取消仍缺。
## 2026-12-21 · 第 304 轮（第 418 轮）— DeepSeek ZIP 上传字节进度（v0.416.0）

### 本轮完成

- DshApiClient.deepseekImportArchive新增onUpload(sent,total)，流式复制时累计sent，shouldReportUploadProgress节流首块/约每1MiB/末块；回调经Main→SettingsContent importUploaded。UI busy显示「正在上传 ZIP…N%（sent/total字节）」/「ZIP已上传，等待Host处理…」，开始选新文件重置。
- 新 UploadProgress.kt + UploadProgressTest 2条（总77→79）；真机安装含改动debug→设置导入选11B假ZIP→Host原错误不readable ZIP；logcat upload progress reported 11/11 bytes，确认onUpload末块触发。中途百分比未截图；验证后回OK。
- 新增 IMPORT-UPLOAD-PROGRESS.md；DEEPSEEK-IMPORT/ACCEPTANCE/README更新；v0.416.0（versionCode 417）已发布：workflow run `50837539939` 成功；latest manifest 0.416.0（code 417，size 11886770，sha256 059e5f52…）；testDebugUnitTest(79)/assembleDebug/lintDebug通过；安装0.415debug/code416含改动后ui-smoke首次more-menu失败（会话增多后固定500ms未等到菜单），手测菜单可开，改ui-smoke用waitForDump(3s)后重跑16 PASS行/exit0。
- 仍缺：上传取消、账号导入、添加工作区；gap-settings pending。
## 2026-12-21 · 第 305 轮（第 419 轮）— DeepSeek 导入上传中取消（v0.417.0）

### 本轮完成

- SettingsContent importBusy时左按钮「取消导入」/返回键onDismissRequest同取消；importJob.cancel()，importNotice="已取消导入。"，finally清busy/job。deepseekImportArchive: upload loop与NDJSON read loop ensureActive；currentCoroutineContext Job invokeOnCompletion取消时disconnect唤醒阻塞socket；catch ensureActive优先CancellationException。
- 真机：emulator Download 384MiB全零假ZIP，导入约350ms后返回键→dump已取消导入。按钮恢复关闭/导入；随后同对话框选11B假ZIP重试→Host正常not a readable ZIP，证明Host槽位释放；logcat第二次11/11、第一次取消无outcome；验证后rm大文件并切回OK。
- 新增 IMPORT-CANCEL.md；更新 DEEPSEEK-IMPORT/IMPORT-UPLOAD-PROGRESS/ACCEPTANCE/README；v0.417.0（versionCode 418）已发布：workflow run `50839899062` 成功；latest manifest 0.417.0（code 418，size 11886774，sha256 e6beb4d9…）；testDebugUnitTest(79)/assembleDebug/lintDebug通过；安装含取消改动debug后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。仍缺账号导入/添加工作区。

## 2026-12-21 · 第 306 轮（第 420 轮）— TIFF WhiteIsZero 灰度显示修正（v0.418.0）

### 本轮完成

- TiffDecoder photometric==0 原与1相同直接取样本导致灰度反相；现 255-sample 后转ARGB；新增 TiffDecoderTest.invertsWhiteIsZeroGrayscaleForDisplay（2×1 0/255→白/黑）1条，总79→80；testDebugUnitTest/assembleDebug/lintDebug通过。更新 TIFF-PREVIEW/ACCEPTANCE/README/CHANGELOG；v0.418.0（versionCode 419）已发布：workflow run `50841868876` 成功；latest manifest 0.418.0（code 419，size 11886774，sha256 d8df7832…）。仅JVM像素单测，无新真机截图；安装v0.418.0-debug/code419后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。

## 2026-12-21 · 第 307 轮（第 421 轮）— TIFF palette ColorMap 索引映射（v0.419.0）

### 本轮完成

- TiffDecoder INTERESTING_TAGS加320 ColorMap；photometric放宽0..3；photometric3要求samples1，ColorMap至少768值，按index映射RGB高8位、alpha255；新增 decodesPaletteColorMapIndices（索引0红/1绿），并修测试TIFF helper bits单样本inline写/计数避免错读。总单测80→81。
- testDebugUnitTest(81)/assembleDebug/lintDebug通过；安装v0.419.0-debug/code420后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；无新真机截图；v0.419.0（versionCode 420）已发布：workflow run `50843401402` 成功；latest manifest 0.419.0（code 420，size 11886774，sha256 7bdb3e85…）；更新TIFF-PREVIEW/ACCEPTANCE/README。
## 2026-12-21 · 第 308 轮（第 422 轮）— DeepSeek 导入进度条 UI（v0.420.0）

### 本轮完成

- SettingsContent导入Dialog：busy时用Material3 LinearProgressIndicator（上传fraction uploaded/size→Host progress done/total；track borderL3），上传文本改一位小数如9.1%；仅busy显示进度/文本，结束后不残留「正在导入1/1」。importProgress块移入busy。
- 真机384MiB零ZIP：开始上传后约120ms screencap/dump→截图deepseek-import-upload-progress-1080.png（画面1.0%，横条+文本）、dump9.1% 36765696/402653184；返回键取消→已取消导入；删大文件→切OK；ui-smoke16 PASS。
- 更新IMPORT-UPLOAD-PROGRESS/README/ACCEPTANCE/CHANGELOG；v0.420.0（versionCode 421）已发布：workflow run `50846189322` 成功；latest manifest 0.420.0（code 421，size 11886770，sha256 085ec734…）；81单测/assemble/lint通过。仍缺账号导入/添加工作区。

## 2026-12-21 · 第 309 轮（第 423 轮）— 终端 emoji 代理对占两列（v0.421.0）

### 本轮完成

- DshTerminalClient terminalPlainText：有效UTF-16代理对按两列写入高+低code unit，col+=2，i前进2；\b遇低代理且前高代理整对删除；normalize识别有效代理对，孤立代理→空格。新增surrogatePairEmoji测试（emoji1D→ X、a😀b 3G→a Xb、emoji\bX→X），总81→82。
- 更新TERMINAL-WIDE-CHARS/ACCEPTANCE/README/CHANGELOG；v0.421.0（versionCode 422）已发布：workflow run `50848124091` 成功；latest manifest 0.421.0（code 422，size 11886770，sha256 c2ecb592…）；testDebugUnitTest(82)/assembleDebug/lintDebug通过；安装v0.421.0-debug/code422后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。仍缺组合/零宽/DECAWM/完整VT/真机ANSI。
## 2026-12-22 · 第 310 轮（第 424 轮）— TIFF palette 真机补验（v0.422.0，docs-only）

### 本轮完成

- 用 bundled Python Pillow 生成 160×96 mode P TIFF tiffpaletteprobe.tif（17030B，tag262=3，258=(8,)，ColorMap768），放host default-workspace；安装v0.421.0-debug/code422后右栏搜 tiffpaletteprobe→点开→dump「图片预览：tiffpaletteprobe.tif」「17030字节·160×96」；截图 docs/reference/android-screens/tiff-palette-preview-1080.png（绿/蓝/洋红/黑四块）；读取截图确认有颜色；删除probe并重启。
- 更新 TIFF-PREVIEW 真机补验；README v0.422.0/第424轮；无代码改动；v0.422.0（versionCode 423）已发布：workflow run `50849610992` 成功；latest manifest 0.422.0（code 423，size 11886770，sha256 587dac67…）；bump+CHANGELOG。仍缺16bit palette/JPEG/CMYK/tiled/多页；8 pending。

## 2026-12-22 · 第 311 轮（第 425 轮）— Agent 预设创建入口预填草稿（v0.423.0）

### 本轮完成

- SettingsContent：PRESET_AGENT_PROMPT常量；AgentPresetsTab新增onAskAgent；底部「让Agent帮我创建预设模式」clickable{}→onStateChange(state.withDraft(prompt).openHome())，进入新任务Home并预填输入框，不自动发送不自动写入预设。
- 真机：设置→Agent预设tab→滚到底tap该按钮@[312,2250]→dump EditText完整提示（请帮我创建…非默认预设…），Home显示访问模式/发送消息；截图preset-agent-prompt-1080.png；重启后回OK且输入框空（草稿未持久）。82单测/lint通过；v0.423.0（versionCode 424）已发布：workflow run `50851863715` 成功；latest manifest 0.423.0（code 424，size 11886774，sha256 5704b046…）；安装含改动debug后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；仍无真正预设编辑器。
## 2026-12-22 · 第 312 轮（第 426 轮）— TIFF 关联 alpha 去预乘（v0.424.0）

### 本轮完成

- TiffDecoder INTERESTING_TAGS加338；extraSamples=1且a>0<255时 RGB去预乘 round(c*255/a) cap255，a0 RGB0；extraSamples=2/缺失保持原样本。像素分支r/g/b改var。
- TiffCompressionTest helper新增extraSamples inline tag338；新单测unpremultipliesAssociatedAlphaButKeepsUnassociatedSamples（(51,102,153,85)预乘(17,34,51,85)→0x55336699；unassociated保持0x55112233），总82→83；testDebugUnitTest/assembleDebug/lintDebug通过。更新TIFF-PREVIEW/ACCEPTANCE/CHANGELOG/README；v0.424.0（versionCode 425）已发布：workflow run `50852943045` 成功；latest manifest 0.424.0（code 425，size 11886774，sha256 6b3bd729…）；bump；无新真机截图。
## 2026-12-22 · 第 313 轮（第 427 轮）— 终端 DECAWM 按列宽自动换行（v0.425.0）

### 本轮完成

- terminalPlainText(raw, columns:Int=0)：columns>0&autoWrap时打印前col+charWidth>columns&&col>0则advanceLine整字换行；advanceLine复用scrollBottom滚屏或ensureRow并col=0；autoWrap默认true，CSI ?7h/l开关。
- RightSidebarContent TerminalPanel新增terminalCols state，从DshTerminalInfo.cols与state.info.cols取值，调用terminalPlainText(raw, terminalCols)。
- 新单测autowrapWrapsAtColumnsForNarrowAndWideCharsAndHonorsMode7：abcde+f→abcde\nf；ab汉字cols5→ab汉\n字；newline不空行；?7l超宽不换行，?7h恢复。总83→84；testDebugUnitTest/assembleDebug/lintDebug通过；更新TERMINAL-WIDE-CHARS/ACCEPTANCE/README/CHANGELOG；v0.425.0（versionCode 426）已发布：workflow run `50854950979` 成功；latest manifest 0.425.0（code 426，size 11886774，sha256 00307cac…）；安装v0.425.0-debug/code426后 `node tools\ui-smoke.mjs`→16 PASS行/exit0（terminal项通过）。仍缺pending-wrap精细光标语义/组合零宽/完整VT/新真机截图。
## 2026-12-22 · 第 314 轮（第 428 轮）— 终端水平 Tab 8列制表位（v0.426.0）

### 本轮完成

- terminalPlainText when新增'\t'：next=((col/8)+1)*8；columns>0取min(next,columns)，补空格到target、col=target；与DECAWM配合cols8 a\tb→a+7空格换行b，cols20 12345678\tx→8空格x。
- DshTerminalTextTest新增tabAdvancesToEightColumnStopsAndClipsAtWidth 4断言；总84→85；testDebugUnitTest(85)/assembleDebug/lintDebug通过；安装v0.426.0-debug/code427后首次ui-smoke因参考Host（53999）长时间后已停而死失败，改用 `D:\deepseek\DeepSeek Harness.exe` 的 ELECTRON_RUN_AS_NODE 运行打包CLI重启Host（旧wrapper指向已不存在的node/asar路径，已修F:\dsh-app\.tmp\refhost-start-with-pnpm.ps1）→重跑 ui-smoke 16 PASS行/exit0（terminal含换行/Tab）。更新TERMINAL-WIDE-CHARS/ACCEPTANCE/README/CHANGELOG；v0.426.0（versionCode 427）已发布：workflow run `50929465065` 成功；latest manifest 0.426.0（code 427，size 11886774，sha256 af72f02c…）；bump。仍缺自定义tabstop/HTS/TBC/组合零宽/完整VT。
## 2026-12-22 · 第 315 轮（第 429 轮）— TIFF 16-bit 灰度支持（v0.427.0）

### 本轮完成

- TiffDecoder BitsPerSample接受 samples1全16；bytesPerSample=if16 then2；16-bit仅photometric0/1、predictor须1；rowBytes=width*samples*bps；读取strip解压同旧；灰度样本按文件字节序取高8位，whiteiszero invert照常；r/g/b/a仍8位输出。
- TiffCompressionTest helper新增bitDepth（inline tags bits），新单测decodesSixteenBitLittleEndianGrayscale（2×1 0/65535→黑/白），总85→86；testDebugUnitTest(86)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/ACCEPTANCE/README/CHANGELOG；v0.427.0（versionCode 428）已发布：workflow run `50930557985` 成功；latest manifest 0.427.0（code 428，size 11886774，sha256 9471c65d…）；bump。无新真机截图/uismoke。
## 2026-12-22 · 第 316 轮（第 430 轮）— TIFF 16-bit 灰度水平预测器2（v0.428.0）

### 本轮完成

- TiffDecoder移除16-bit必须predictor1限制；predictor2在bytesPerSample2时按16-bit样本文件字节序读取cur/prev，sum and0xffff写回；每行从x1开始；8-bit byte predictor路径保留。
- 新decodesDeflateSixteenBitGrayscaleWithHorizontalPredictor（Deflate little-endian first0x0100 delta0x0100→0x0200→ARGB ff010101/ff020202）；总86→87；testDebugUnitTest(87)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/ACCEPTANCE/README/CHANGELOG；v0.428.0（versionCode 429）已发布：workflow run `50931583342` 成功；latest manifest 0.428.0（code 429，size 11886774，sha256 4bcbcbd8…）；bump。无新真机截图/uismoke。
## 2026-12-22 · 第 317 轮（第 431 轮）— TIFF 16-bit RGB/RGBA（v0.429.0）

### 本轮完成

- TiffDecoder BitsPerSample改为所有样本统一8/16即可；16-bit允许RGB samples3/RGBA samples4（alpha高8位）、灰度samples2 alpha高8位；16-bit palette拒绝。wideSample按字节序读16bit；RGB分支bps2取各通道>>8；predictor2改为逐通道(x*samples+channel)读取cur/prev重建，支持samples3/4。
- TiffCompressionTest新增decodesSixteenBitRgbWithHorizontalPredictor（Deflate RGB16两像素 ff010203/ff020304）、decodesSixteenBitRgbaSamples（0x55336699），总87→89；testDebugUnitTest(89)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/ACCEPTANCE/README/CHANGELOG；v0.429.0（versionCode 430）已发布：workflow run `50932593536` 成功；latest manifest 0.429.0（code 430，size 11886774，sha256 b86fc45d…）；bump。无新真机截图/uismoke。
## 2026-12-22 · 第 318 轮（第 432 轮）— TIFF tiled 分块预览（v0.430.0）

### 本轮完成

- TiffDecoder重构decodeChunk/undoPredictor，读取322-325 tiles；有tile走tile path，每块解压+可选predictor2按tileWidth stride→裁有效边缘→copyInto整图raw；无tile仍strip path+predictor。tile尺寸上限与count/解压短校验。
- TiffCompressionTest新增tiledGray辅助（Uncompressed little-endian 8bit gray 10entries，tag324/325 type4 arrays）及decodesTiledGrayscaleWithPartialRightAndBottomTiles（3×2/2×1 tile/4块→灰度10..60），总89→90；testDebugUnitTest(90)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/ACCEPTANCE/README/CHANGELOG；v0.430.0（versionCode 431）已发布：workflow run `50933550708` 成功；latest manifest 0.430.0（code 431，size 11903154，sha256 5e7297d6…）；bump。无新真机截图/uismoke；tile+predictor2未单独单测。
## 2026-12-22 · 第 319 轮（第 433 轮）— DeepSeek 账号导入客户端（v0.431.0）

### 本轮完成

- DshApiClient.deepseekImportAccount：POST /api/deepseek-chat-import/account JSON workspaceId+client{version=BuildConfig.VERSION_NAME,locale=languageTag,timezoneOffsetSeconds=东区正秒}；读NDJSON export/download/progress/outcome；取消invokeOnCompletion disconnect+ensureActive；DshDeepseekImportOutcome加errorReason。
- SettingsContent：limits.account时显示「从 DeepSeek 账号导入」按钮+ZIP说明；startAccountImport复用importBusy/importJob，状态请求/等待/下载字节+进度条/导入n/K、成功自动刷新、signed-out/no-chat-account/export-timeout/其他错误映射。取消复用旧机制。
- 真机：安装含改动v0.430debug/code431→设置导入→蓝色账号按钮显示；点击→红字账号未登录、登录已失效或Host未挂账号服务，按钮恢复；logcat account import start workspace=de6196f9…；account import failed: signed-out no DeepSeek account is signed in…；截图deepseek-import-account-signedout-1080.png；未登录故成功导出未验。新增DEEPSEEK-ACCOUNT-IMPORT.md；更新DEEPSEEK-IMPORT/ACCEPTANCE/README/CHANGELOG；90单测未增；ui-smoke16 PASS。 v0.431.0（versionCode 432）已发布：workflow run `50951958668` 成功；latest manifest 0.431.0（code 432，size 11903154，sha256 8b18506d…）。
## 2026-12-22 · 第 321 轮（第 434 轮）— 自动化推荐卡点击预填（v0.432.0）

### 本轮完成

- AutomationContent：AutomationRecommendationRow新增onClick参数，.clickable{}→clickable(onClick); filtered推荐卡点击设createTitle=item.title、createPrompt=item.description、createNotice=null、createOpen=true，复用新建自动化Dialog；不自动创建，频率默认保持。
- 真机：安装含改动v0.431debug/code432→左栏自动化任务→tap每日简报推荐卡→Dialog两个EditText分别为「每日简报」「汇总工作区最近的变化和待跟进的事，列出今天先做什么。」、取消/创建；截图automation-recommendation-prefill-1080.png；返回关闭重启回OK，未创建任务；ui-smoke16 PASS。新增AUTOMATION-RECOMMENDATION-PREFILL.md，README链接；90单测/lint；v0.432.0（versionCode 433）已发布：workflow run `50953465515` 成功；latest manifest 0.432.0（code 433，size 11903158，sha256 cb437c6a…）；bump。
## 2026-12-22 · 第 322 轮（第 435 轮）— 自动化推荐频率转 RRULE 预填（v0.433.0）

### 本轮完成

- 新AutomationRecommendationRule.kt：automationRecommendationRrule解析每天/工作日/周X HH:mm，下一匹配本地时刻转UTC DTSTART+RRULE（DAILY/WEEKLY BYDAY），非法null。AutomationContent推荐点击增设createEvery=6/createRrule=rule。
- 新AutomationRecommendationRuleTest 3条（工作日上海9→UTC01；每天9已过→次日；周五16→08Z、周日20→12Z；非法文本/24时），总90→93；testDebugUnitTest(93)/assembleDebug/lintDebug通过。
- 真机安装含改动debug→自动化→每日简报→EditText3=DTSTART:20261223T010000Z\nRRULE:FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR（已过9点所以12/23），截图automation-recommendation-rrule-1080.png；返回关闭重启回OK，未创建任务。未真机点创建验证Host调度；README/CHANGELOG更新，安装含改动debug后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；v0.433.0（versionCode 434）已发布：workflow run `50955015336` 成功；latest manifest 0.433.0（code 434，size 11903158，sha256 b482a0e2…）；bump。
## 2026-12-22 · 第 323 轮（第 436 轮）— 自动化推荐RRULE创建/回读/删除真机验证（v0.434.0，docs-only）

### 本轮完成

- 安装含RRULE预填debug→自动化→每日简报→预填标题/指令与RRULE→tap创建：Dialog关闭，列表显示每日简报+已开启+完整RRULE；logcat DshAutomation schedule/create ok schedule-54418fae-89d2-41e0-9ca1-0bc1f1d60f05 target=default tz=Asia/Shanghai；schedule/list ok after create total=1。证明Host接受UTC DTSTART+WEEKLY BYDAY RRULE。
- 清理：点任务卡→详情→删除→没有已开启任务；log schedule/edit delete ok schedule-54418fae…；schedule/list ok after delete total=0；重启回OK，无残留。更新AUTOMATION-RECOMMENDATION-PREFILL/README/CHANGELOG；无代码/单测仍93；v0.434.0（versionCode 435）已发布：workflow run `50956045026` 成功；latest manifest 0.434.0（code 435，size 11903158，sha256 f9d46e58…）；docs-only。
## 2026-12-22 · 第 324 轮（第 437 轮）— TIFF tiled+Predictor2 单测补验（v0.435.0）

### 本轮完成

- TiffCompressionTest.tiledGray加predictor参数，每tile每行左差分编码（padding值0也参与），插tag317；新decodesTiledGrayscaleWithHorizontalPredictorResetPerTileRow（3×2/2×1 4块，重建与未预测一致）。
- 总单测93→94；testDebugUnitTest(94)/assembleDebug/lintDebug通过；仅测试代码/文档改动，无应用代码；更新TIFF-PREVIEW/README/CHANGELOG；v0.435.0（versionCode 436）已发布：workflow run `50956949698` 成功；latest manifest 0.435.0（code 436，size 11903158，sha256 07183f3f…）；bump；无新真机/uismoke。
## 2026-12-22 · 第 325 轮（第 438 轮）— 模型提供商高级设置展开说明（v0.436.0）

### 本轮完成

- SettingsContent：ProviderCard新增onOpenConfig由ModelsSettingsTab回调传入；AdvancedSection(onOpenConfig)去no-op，点击切换expanded，chevron旋转/内容描述展开收起；展开显示deepseek-official说明+「打开配置文档」复用只读settings/describe Dialog；不是可编辑表单。
- 真机：安装含改动debug→设置→模型→高级设置@[95,1509]→dump说明全文+打开配置文档CLICK+DESC收起；tap文档链接→配置文件/settings/describe只读Dialog出现；返回截图settings-provider-advanced-1080.png（展开态），重启回OK。新PROVIDER-ADVANCED-SECTION.md；README链接；94单测/assemble/lint；ui-smoke16 PASS；v0.436.0（versionCode 437）已发布：workflow run `50958491847` 成功；latest manifest 0.436.0（code 437，size 11903158，sha256 607e57f9…）；bump。
## 2026-12-22 · 第 326 轮（第 439 轮）— 侧边栏头部添加工作区（v0.437.0）

### 本轮完成

- SidebarDrawer新增onAddWorkspace、对话框状态，WorkspaceHeader onAddWorkspaceClick接HeaderIcon；Dialog手输Host绝对路径→renameScope onAddWorkspace，busy/error。ChatScreen onAddWorkspace调workspaceCreate(path)→log→refreshWorkspaces→selectedWorkspace=title。
- 真机：建空目录default-workspace/dsh-workspace-add-probe；侧栏header添加@[653,635]→输入C:/Users/.../dsh-workspace-add-probe→添加；log workspace/create ok title=dsh-workspace-add-probe、follow baseline 8→9；sidebar首行出现。截图sidebar-workspace-add-probe-1080.png。清理：工作区菜单删除确认→workspace/delete ok 88d842be-290c-4f20-9a99-64a2bfc963ca→baseline回8；Remove-Item空目录exists_after=False；重启OK。94单测/assemble/lint通过；ui-smoke16 PASS；更新WORKSPACE-ADD-DIALOG/README/CHANGELOG；v0.437.0（versionCode 438）已发布：workflow run `50960305553` 成功；latest manifest 0.437.0（code 438，size 11903158，sha256 6794d966…）；bump。
## 2026-12-22 · 第 327 轮（第 440 轮）— 侧栏顶部更多/视图选项接通（v0.438.0）

### 本轮完成

- SidebarDrawer：NavSection新增onMoreClick，Sidebar调用传onMoreClick，顶部NavRow更多onClick=onMoreClick（与底部更多一致）。WorkspaceHeader新增showArchived/onViewOptionsClick，滑杆HeaderIcon改切换showArchived，DESC「显示/隐藏已归档会话」动态。复用现有WorkspaceAndSessions已归档区。
- 真机：安装含改动debug→侧栏顶部更多@[111,511]→设置/意见反馈/登录菜单出现；tap滑杆@[589,656]→DESC从显示已归档会话变隐藏已归档会话；滚到底未见已归档区（当前live sessions没有匹配归档项，无法验证归档行）；重启回OK。94单测/assemble/lint通过；ui-smoke16 PASS；新增SIDEBAR-TOP-MORE-VIEW.md+README链接；v0.438.0（versionCode 439）已发布：workflow run `50961861232` 成功；latest manifest 0.438.0（code 439，size 11919542，sha256 0ddc708d…）；bump。
## 2026-12-22 · 第 328 轮（第 441 轮）— 模型条目行 chevron 展开详情（v0.439.0）

### 本轮完成

- SettingsContent.ModelEntryRow外包Column+expanded remember(name)，chevron clickable{}→切换expanded/旋转/DESC展开收起模型name；展开显示「模型 ID：name · 提供商：deepseek-official · 已启用/停用」；删除按钮/onDelete不变。
- 真机：安装含改动debug→设置→模型→deepseek-flash chevron@[853,1101]→dump DESC收起模型/模型ID提供商已启用；截图settings-model-row-expanded-1080.png；再点折叠DESC展开模型且详情消失；重启回OK；ui-smoke16 PASS。94单测/assemble/lint；新增MODEL-ROW-DETAILS.md+README链接；v0.439.0（versionCode 440）已发布：workflow run `50963352309` 成功；latest manifest 0.439.0（code 440，size 11919542，sha256 c1789e9f…）；bump。
## 2026-12-22 · 第 329 轮（第 442 轮）— TIFF 16-bit palette ColorMap（v0.440.0）

### 本轮完成

- TiffDecoder移除16-bit palette拒绝；paletteEntries=16bit65536/8bit256，ColorMap需≥3*entries；索引wideSample按字节序，RGB取三区高8位。8bit原路径不变。
- 新TiffCompressionTest.decodesSixteenBitPaletteColorMapIndices（ShortArray196608，索引0/1→ffff0000/ff00ff00），总94→95；testDebugUnitTest(95)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/README/CHANGELOG；v0.440.0（versionCode 441）已发布：workflow run `50964464359` 成功；latest manifest 0.440.0（code 441，size 11919538，sha256 4c16e4f8…）；bump。无新真机截图/uismoke。
## 2026-12-22 · 第 330 轮（第 443 轮）— 收口文档同步（v0.441.0，docs-only）

### 本轮完成

- 新增 DOCS-SYNC-330.md：最新 v0.440.0/code441 run50964464359 size11919538 sha4c16e4f8…，安装debug v0.440.0-debug/code441（本轮重装确认dumpsys），95单测、assemble/lint全部绿，安装后ui-smoke16 PASS exit0；goal active revision24 roundsStarted330 max2147483647；8 pending；v0.411→v0.440主要变更摘要与仍缺项。
- CLOSEOUT-300/FINAL-VERIFICATION/FINAL-HANDOFF-2026-12-21各在标题下加最新同步指针，旧第300轮内容标历史；README加链接并更新当前版本v0.441.0/code442；CHANGELOG更新。无应用代码/单测改动（仍95）；v0.441.0（versionCode 442）已发布：workflow run `50965966737` 成功；latest manifest 0.441.0（code 442，size 11919542，sha256 d535f14a…）；docs-only bump。
## 2026-12-22 · 第 331 轮（第 444 轮）— TIFF 16-bit palette 真机补验 + ui-smoke 侧栏等待（v0.442.0）

### 本轮完成

- Python手工classic TIFF tiffpalette16probe.tif 424070B/160×96/Bits16/Photometric3/samples1/ColorMap65536×3 ushort，索引0/1/2/3四色象限。用安装的v0.440.0-debug/code441右栏搜索打开→dump 图片预览、424070 字节·160×96；截图tiff-palette16-preview-1080.png读取确认四象限红绿蓝黄；删Host probe重启回OK。
- ui-smoke本轮重跑先失败more-menu/settings（侧栏加载慢），将tap(69,66)后固定650ms改waitForDump('text="更多"',3000)再tap(145,2332)；重跑16PASS exit0。仅tools脚本等待改动；单测仍95；无应用代码改动。
- TIFF-PREVIEW/README/CHANGELOG更新，v0.442.0（versionCode 443）已发布：workflow run `50967789208` 成功；latest manifest 0.442.0（code 443，size 11919542，sha256 0f233c85…）；bump。
## 2026-12-22 · 第 332 轮（第 445 轮）— 终端组合重音/零宽字符（v0.443.0）

### 本轮完成

- DshTerminalClient清洗后Normalizer NFC；isTerminalZeroWidth：组合类/包围/间距组合记号及200B..200D/2060/FEFF/VS FE00..FE0F/E0100..E01EF；打印分支零宽跳过不推进col。首次测试因continue未i+=导致挂起，已改为i+=charCount后5秒内通过。
- DshTerminalTextTest新增combiningAccentsCompose...与variationSelectors...：éX、é\bX→X、äX；emoji+VS+X/删/emoji+ZWJ+X列正确。总95→97；testDebugUnitTest(97)/assembleDebug/lintDebug通过；更新TERMINAL-WIDE-CHARS/README/CHANGELOG；安装v0.443.0-debug/code444后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；v0.443.0（versionCode 444）已发布：workflow run `50970601447` 首轮Maven 429失败→`gh run rerun --failed`重跑成功；latest manifest 0.443.0（code 444，size 11919542，sha256 4142d5d7…）；bump。复杂ZWJ emoji簇仍按多宽字符；无新真机ANSI。
## 2026-12-22 · 第 333 轮（第 446 轮）— TIFF 32-bit float 灰度/RGB（v0.444.0）

### 本轮完成

- TiffDecoder读tag339 SampleFormat；bits32&fmt3允许float32灰度/RGB/RGBA/灰度alpha；bytesPerSample=bits/8；禁float predictor2/palette；rawView ByteBuffer.getFloat按字节序；unitByte clamp0..1 round，NaN0，WhiteIsZero float用1-v；RGB o/o+4/o+8 alpha o+12；关联alpha沿用8位去预乘。
- helper加sampleFormat tag339；新decodesThirtyTwoBitFloatGrayscaleAndRgb（小端float灰度0/1→黑/白，RGB1/0.5/0→ffff8000），总97→98；testDebugUnitTest(98)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/README/CHANGELOG；安装v0.444.0-debug/code445后 `node tools\ui-smoke.mjs`→16 PASS行/exit0；v0.444.0（versionCode 445）已发布：workflow run `50972618147` 成功；latest manifest 0.444.0（code 445，size 11919538，sha256 6be897dc…）；bump。无新真机截图/uismoke。
## 2026-12-22 · 第 334 轮（第 447 轮）— ODS 单元格值属性回退（v0.445.0）

### 本轮完成

- RightSidebarContent ODS：cellFallback记录office:string-value/value/boolean-value/date-value/time-value首个非空；cell END value=text.trim().ifEmpty{fallback}，显式text优先；covered cell不回退；原repeat/span逻辑不变。
- Python最小ODS592B（属性only数值/布尔/字符串/日期+有text的数值/常规显式text+第二行99）→右栏搜索打开→dump 工作表1、12.5|显示42|true|fallback string|2026-12-22T10:30:00|explicit text、99；截图ods-value-fallbacks-1080.png；删probe重启OK；ui-smoke16 PASS；98单测/assemble/lint；新增ODS-VALUE-FALLBACK.md+README链接；v0.445.0（versionCode 446）已发布：workflow run `50974187933` 成功；latest manifest 0.445.0（code 446，size 11919542，sha256 092cd99d…）；bump。
## 2026-12-22 · 第 335 轮（第 448 轮）— 侧栏点击工作区过滤会话（v0.446.0）

### 本轮完成

- SidebarSessionItem加cwd(null)+sameSidebarWorkspacePath/sidebarSessionsForWorkspace归一化路径匹配；ChatScreen映射cwd并传workspacePaths。SidebarDrawer workspaceFilter状态、LaunchedEffect清失效；点击WorkspaceRow切换过滤，选中背景bgLayer2；会话/置顶/归档/搜索基于过滤后集合。仅本地视图，不改新任务选择或Host。
- 新SidebarWorkspaceFilterTest2条（斜杠/大小写/尾斜杠；null/blank/无cwd不匹配），总98→100；testDebugUnitTest(100)/assembleDebug/lintDebug通过。真机安装含改动debug→侧栏点Ctomall →无会话；截图sidebar-workspace-filter-1080.png；再点恢复完整列表；default workspace显示子集；重启OK；ui-smoke16 PASS。新增SIDEBAR-WORKSPACE-FILTER.md+README链接；v0.446.0（versionCode 447）已发布：workflow run `50975891501` 成功；latest manifest 0.446.0（code 447，size 11919542，sha256 6df6e267…）；bump。
## 2026-12-22 · 第 336 轮（第 449 轮）— 点击工作区同时设为新任务目标（v0.447.0）

### 本轮完成

- SidebarDrawer新增onWorkspaceSelected参数，onWorkspaceClick启用过滤时调用；ChatScreen传ui.selectWorkspace(name)+Log。再次点同一行只清filter保留selected。新会话沿用ui.selectedWorkspace。
- 真机安装含改动debug→侧栏点Ctomall→列表空+logcat sidebar workspace selected: Ctomall；再点恢复列表；重启回默认OK。100单测/assemble/lint；ui-smoke16 PASS。未实际创建新会话验证cwd，无新单测/截图。更新SIDEBAR-WORKSPACE-FILTER/README/CHANGELOG；v0.447.0（versionCode 448）已发布：workflow run `50977499437` 成功；latest manifest 0.447.0（code 448，size 11919542，sha256 3a66994b…）；bump。
## 2026-12-22 · 第 337 轮（第 450 轮）— TIFF 16-bit+tiled+Predictor2 组合单测（v0.448.0）

### 本轮完成

- tiledGray helper新增bitDepth8/16：16-bit每tile每样本2字节小端、tileByteCounts*2、predictor2 16-bit差值mod65536编码（padding0参与）。
- 新decodesSixteenBitTiledGrayscaleWithPredictor（3×2/2×1 4块，值0x0a00..0x3c00→ARGB高8位0a..3c），总100→101；仅测试代码/文档；testDebugUnitTest(101)/assembleDebug/lintDebug通过；更新TIFF-PREVIEW/README/CHANGELOG；v0.448.0（versionCode 449）已发布：workflow run `50978319867` 成功；latest manifest 0.448.0（code 449，size 11919542，sha256 c30443d8…）；bump。无新真机/UI smoke。
## 2026-12-22 · 第 338 轮（第 451 轮）— 工作区过滤空态提示（v0.449.0）

### 本轮完成

- WorkspaceAndSessions新增workspaceFilteredEmpty；SidebarDrawer传workspaceFilter!=null && workspaceScopedRows.isEmpty() && query.isBlank；显示「该工作区内没有会话。再次点击该工作区可清除筛选。」；query不空时不误示。
- 真机安装含改动debug→侧栏点Ctomall→dump空态文本，截图sidebar-workspace-filter-empty-1080.png；再点恢复列表提示消失；重启OK；ui-smoke16 PASS。101单测/assemble/lint通过；更新SIDEBAR-WORKSPACE-FILTER/README/CHANGELOG；v0.449.0（versionCode 450）已发布：workflow run `50979964363` 成功；latest manifest 0.449.0（code 450，size 11919542，sha256 d21fd0f2…）；bump。
## 2026-12-22 · 第 339 轮（第 452 轮）— 设置语言行只读说明（v0.450.0）

### 本轮完成

- GeneralSettingsCard新增languageDialog状态，语言SettingsDropdown default no-op→onClick true；Dialog标题界面语言，正文当前仅中文/其他未接入/Host语言不改应用内置文案，知道了关闭。未实现多语言。
- 真机安装含改动debug→设置→通用→中文@[818,602]→dump标题/正文/知道了，截图settings-language-info-1080.png；点知道了关闭→重启OK；ui-smoke16 PASS。101单测/assemble/lint通过；新增LANGUAGE-SETTINGS-INFO.md+README链接；v0.450.0（versionCode 451）已发布：workflow run `50981342093` 前两轮因Gradle分发403/Maven429失败，`gh run rerun --failed`后成功；latest manifest 0.450.0（code 451，size 11919538，sha256 a93f18b2…）；bump。
## 2026-12-22 · 第 340 轮（第 453 轮）— Release workflow 瞬时403/429自动重试（v0.451.0）

### 本轮完成

- .github/workflows/release.yml Build step加set -o pipefail；for attempt1..4运行gradle testDebugUnitTest assembleRelease，输出tee gradle-build.log；失败仅当日志含429|403|Could not GET/resolve|Received status code|timed out|Server returned HTTP|Connection reset时sleep attempt*20重试；非瞬时失败立即退出；最多4次失败exit1；成功后原make-release继续。
- Git for Windows bash -n提取run block通过exit0；workflow缩进人工检查。文档RELEASE-RETRY.md+README链接。app代码未改，101单测/assemble/lint不变；发布实际采用新重试逻辑见本版本run。
- v0.451.0（versionCode 452）已发布：workflow run 50983154907 首轮成功，日志确认执行 Gradle build attempt 1/4；latest manifest 0.451.0（code 452，size 11919538，sha256 42bcb74d…）。
## 2026-12-22 · 第 341 轮（第 454 轮）— TIFF float32 真机补验（v0.452.0，docs-only）

### 本轮完成

- Python手造little-endian TIFF tifffloatprobe.tif 184466B/160×96/Bits32×3/SampleFormat3×3/Photometric2/samples3/RGB float红绿蓝黄四象限；安装内置v0.451.0-debug code452→右栏搜索打开→dump图片预览184466字节160×96；截图tiff-float32-preview-1080.png读取确认四色正确；删Host probe exists False后重启OK；ui-smoke16 PASS；101单测未变；无应用代码。
- 更新TIFF-PREVIEW/README/CHANGELOG；v0.452.0（versionCode 453）已发布：workflow run `50984674424` 成功；latest manifest 0.452.0（code 453，size 11919542，sha256 26513a05…）；docs-only bump。
## 2026-12-22 · 第 342 轮（第 455 轮）— 工作区过滤空态清除按钮（v0.453.0）

### 本轮完成

- WorkspaceAndSessions空态加accent「清除筛选」Text按钮，clickable activeWorkspace?.let(onWorkspaceClick)；仅过滤后无会话且query blank时显示，不清workspace选择。
- 真机安装含改动debug→侧栏点Ctomall→dump提示+清除筛选CLICK@[42,1563][193,1689]；tap→提示消失列表恢复OK等；截图sidebar-workspace-filter-clear-1080.png；重启OK；ui-smoke16 PASS。101单测/assemble/lint；更新SIDEBAR-WORKSPACE-FILTER/README/CHANGELOG；v0.453.0（versionCode 454）已发布：workflow run `50986155347` 成功；latest manifest 0.453.0（code 454，size 11919542，sha256 808a02f6…）；bump。
## 2026-12-22 · 第 343 轮（第 456 轮）— 插件安装/移除等待中取消（v0.454.0）

### 本轮完成

- DshApiClient：rpc/rpcResult改suspend；新增watchHttpCancellation独立IO+SupervisorJob每25ms检查job.isActive，isCancelled则disconnect；catch ensureActive。3处HTTP（archive/account/rpc）改用watcher；原import设备取消测试此前通过。
- PluginsContent：addJob/removeJob持有launch；busy时安装对话框「取消安装」可点，Dialog onDismiss busy取消并设addMessage已取消安装；移除对话框busy「取消移除」/遮罩同cancel；CancellationException原样rethrow，finally清busy/job。
- 真机：不存在包dsh-cancel-probe…→同一device shell input tap安装＋sleep0.7＋tap取消→0.45s后dump已取消安装。按钮恢复取消/安装；logcat无installBundle returned（晚到结果未处理）；截图plugin-install-cancelled-1080.png；重启OK；101单测/assemble/lint；ui-smoke16 PASS。未验证移除中途取消；不保证Host pnpm停止；新增PLUGIN-CANCEL.md+README链接；v0.454.0（versionCode 455）已发布：workflow run `50988219510` 成功；latest manifest 0.454.0（code 455，size 11919542，sha256 c8af087f…）；bump。
## 2026-12-22 · 第 344 轮（第 457 轮）— HTTP取消监控器单测（v0.455.0）

### 本轮完成

- watchHttpCancellation private→internal；新增DshHttpCancellationTest2条：active60ms不回调→cancel后withTimeout1000回调disconnect并join；normal complete后watcher结束不回调。首次JUnit initializationError：runBlocking表达式返回Unit?→显式:Unit修复。
- 总101→103；testDebugUnitTest(103)/assembleDebug/lintDebug通过；仅可见性/测试/文档，无应用行为；无新真机/UI smoke；更新PLUGIN-CANCEL/README/CHANGELOG；v0.455.0（versionCode 456）已发布：workflow run `50989413971` 成功；latest manifest 0.455.0（code 456，size 11919538，sha256 2e7b90d8…）；bump。
## 2026-12-22 · 第 345 轮（第 458 轮）— DOCX 表格行文本预览（v0.456.0）

### 本轮完成

- RightSidebarContent DOCX解析新增tableDepth/rowCells/cellText：顶层tbl>tr>tc中t/tab/br累积到cellText，单元格p结束空格分隔，tc结束trim加入行，tr结束join「 | 」并换行，tbl结束不额外空行；表格外段落原路径；嵌套表忽略。
- bundled python-docx生成36747B docxtableprobe.docx（Before段+2×2表A1/B1/A2/B2+After段）→右栏搜索打开→dump A1 | B1 / A2 | B2及前后段（初版多空行已修）→截图docx-table-preview-1080.png；删Host probe exists False重启OK；103单测/assemble/lint；ui-smoke16 PASS。新增DOCX-TABLE-PREVIEW.md+README链接；v0.456.0（versionCode 457）已发布：workflow run `50991324981` 成功；latest manifest 0.456.0（code 457，size 11919542，sha256 6babc697…）；bump。
## 2026-12-22 · 第 346 轮（第 459 轮）— PPTX 表格行文本预览（v0.457.0）

### 本轮完成

- RightSidebarContent PPTX每slide解析新增tableDepth/rowCells/cellText：a:tbl>a:tr>a:tc内a:t/tab/br累积；格内a:p结束空格；tc结束trim加入行；tr结束join「 | 」换行；tbl结束不额外空行；非表文本/标题按旧路径。
- bundled python-pptx生成28592B pptxtableprobe.pptx（标题Table Slide、Before table文本框、2×3 A1/B1/C1 A2/line1 line2/C2）→右栏打开→dump —— 幻灯片1 ——/Table Slide/Before table/A1 | B1 | C1/A2 | line1 line2 | C2；截图pptx-table-preview-1080.png；删probe exists False，重启OK；103单测/assemble/lint；ui-smoke16 PASS。新增PPTX-TABLE-PREVIEW.md+README链接；v0.457.0（versionCode 458）已发布：workflow run `50992973500` 成功；latest manifest 0.457.0（code 458，size 11919542，sha256 02138175…）；bump。
## 2026-12-22 · 第 347 轮（第 460 轮）— XLSX 空列占位对齐（v0.458.0）

### 本轮完成

- 新增SpreadsheetRef.xlsxColumnIndex internal纯函数（A→0 AA→26 AAA→702，大小写不敏感≤3字母，null/空/无字母/4字母null）；XLSX解析读<c r>列号，display非空扩展rowCells空串再按索引放入，重复替换，行结束join「 | 」；无r回退顺序；尾随空列不补。
- 新增SpreadsheetRefTest2条，总103→105（先AAA预期701误写，修正702）。真机openpyxl生成4872B xlsxcolumnprobe：A1/C1/E1、B2、D3=123→右栏打开dump「A1 |  | C1 |  | E1」「 | B2」「 |  |  | D3 | 123」；首轮安装旧APK无占位→重跑assembleDebug安装复验通过；截图xlsx-column-gaps-1080.png；删probe重启OK；105单测/assemble/lint；ui-smoke16 PASS。新增XLSX-COLUMN-ALIGNMENT.md+README链接；v0.458.0（versionCode 459）已发布：workflow run `50994924709` 成功；latest manifest 0.458.0（code 459，size 11919542，sha256 7c98754d…）；bump。
## 2026-12-22 · 第 348 轮（第 461 轮）— XLSX 布尔/共享字符串显示（v0.459.0）

### 本轮完成

- 新增SpreadsheetRef.xlsxCellDisplay(cellType,raw,sharedStrings)纯函数：s取共享字符串（越界/非数字空串），b的1/true→TRUE、0/false→FALSE，else原样（inlineStr/e/数值）。XLSX解析<c>结束改用helper，列对齐不变。
- 新1条SpreadsheetRefTest（shared/越界/bool1/false/inlineStr/number/error）总105→106；真机openpyxl生成xlsxboolprobe A1 True B1 False C1 Text→右栏打开dump「—— 工作表 sheet1 ——/TRUE | FALSE | Text」；截图xlsx-boolean-values-1080.png；删probe exists False重启OK；106单测/assemble/lint；ui-smoke16 PASS。新增XLSX-SCALAR-DISPLAY.md+README链接；v0.459.0（versionCode 460）已发布：workflow run `50996671997` 成功；latest manifest 0.459.0（code 460，size 11919542，sha256 3b121130…）；bump。
## 2026-12-22 · 第 349 轮（第 462 轮）— 工作区筛选常驻条（v0.460.0）

### 本轮完成

- SidebarDrawer WorkspaceHeader下新增 workspaceFilter!=null 时Row：labelTertiary 11sp「工作区筛选：name」maxLines1 weight1 + accent「清除」clickable设workspaceFilter=null；空态清除仍保留；不清selectedWorkspace不调Host。
- 真机装含改动debug→点default-workspace→dump筛选条@[47,713][585,744]/清除CLICK@[585,671][711,744]，下方子集；截图sidebar-workspace-filter-chip-1080.png；tap清除→条消失，会话行回到OK@[110,1651]；重启OK；106单测/assemble/lint；ui-smoke16 PASS。更新SIDEBAR-WORKSPACE-FILTER/README/CHANGELOG；v0.460.0（versionCode 461）已发布：workflow run `50998618259` 成功；latest manifest 0.460.0（code 461，size 11919538，sha256 eb9cf09a…）；bump。
## 2026-12-22 · 第 350 轮（第 463 轮）— 侧栏搜索无结果空态（v0.461.0）

### 本轮完成

- SidebarDrawer搜索状态提示后新增条件Row（searchOpen&&query非空&&!searchLoading&&shownSessions空）：「没有匹配的会话」labelTertiary11sp + accent「清除搜索」clickable query=""（保留搜索打开）。可与内容搜索不可用提示共存。
- 真机安装含改动debug→侧栏搜索icon[483,635]→输入zzzz-no-such-session-xyz等3s→dump内容搜索不可用/没有匹配的会话@[47,765][549,796]/清除搜索CLICK@[549,723][688,796]；截图sidebar-search-no-results-1080.png；tap清除→EditText空、空态消失、工作区列表恢复；重启OK；106单测/assemble/lint；ui-smoke16 PASS。新增SIDEBAR-SEARCH-EMPTY.md+README链接；v0.461.0（versionCode 462）已发布：workflow run `51000198937` 成功（watch时gh API EOF，后gh run view确认success）；latest manifest 0.461.0（code 462，size 11919542，sha256 8a9f325e…）；bump。
## 2026-12-22 · 第 351 轮（第 464 轮）— XLSX 日期/时间样式格式化（v0.462.0）

### 本轮完成

- SpreadsheetRef新增xlsxDateFormatCode/xlsxDateFormatLetters/xlsxFormatSerialDateTime：样式索引→cellXfs numFmtId→custom numFmt或内置14–22/45–47；date-only yyyy-MM-dd、time HH:mm[:ss]、mixed yyyy-MM-dd HH:mm:ss；1900日期系统、拒绝负/NaN；不处理elapsed/区域化。XLSX ZIP解析styles.xml(cellXfs/numFmts)，sheet<c>记录s，numeric日期显示替换raw；普通数值/文本/布尔不变。
- 新增2条SpreadsheetRefTest（日期样式解析/ serial格式化）总106→108；首次返回格式串而非日期值，改DateTimeFormatter后通过。openpyxl生成xlsxdateprobe：A date2024-01-01格式yyyy-mm-dd、B datetime12:34:56、C time18:00、D plain45292、E默认date→真机dump 2024-01-01 | 2024-01-01 12:34:56 | 18:00 | 45292 | 2024-01-01；截图xlsx-date-formatting-1080.png；Host曾停→重启隔离53999；删probe exists False重启OK；108单测/assemble/lint，ui-smoke16 PASS。新增XLSX-DATE-FORMATTING.md+README链接；v0.462.0（versionCode 463）已发布：workflow run `51018691934` 成功；latest manifest 0.462.0（code 463，size 11919542，sha256 63b269f9…）；bump。
## 2026-12-22 · 第 352 轮（第 465 轮）— XLSX 百分比/千分位/货币数字格式（v0.463.0）

### 本轮完成

- SpreadsheetRef新增xlsxStyleFormatCode统一格式码（自定义+日期14–22/45–47+数字内置0–4/5–10/49），xlsxDateFormatCode委托并按日期字母过滤；新增xlsxFormatStyledNumber：first section、percent×100、DecimalFormat Locale.US HALF_UP+BigDecimal(raw)缩放舍入、千分位/小数位/常见货币符号前后缀/负号；General/E/?/@/非数字null。XLSX numeric解析先日期再数字。
- 新增1单测总108→109；真机openpyxl xlsxnumprobe A1 0.25 0.00% B1 1234.5 #,##0.00 C1 12.345 $ D1 -1234.5 $ E1 0.5 0.0% F1 plain45292 G1 date→dump 25.00% | 1,234.50 | $12.35 | -$1,234.50 | 50.0% | 45292 | 2024-01-01；首次12.345设备$12.34（HALF_EVEN平台差），改BigDecimal+HALF_UP后$12.35。截图xlsx-number-formats-1080.png；删probe重启OK；109单测/assemble/lint；ui-smoke16 PASS。新增XLSX-NUMBER-FORMATS.md+README链接；v0.463.0（versionCode 464）已发布：workflow run `51025275322` 成功；latest manifest 0.463.0（code 464，size 11919542，sha256 a006b50e…）；bump。
## 2026-12-22 · 第 353 轮（第 466 轮）— ODS 时间/日期属性回退可读化（v0.464.0）

### 本轮完成

- 新增OdsTemporal.formatOdsTemporalFallback：ISO duration PnDTnHnMnS[-]→总小时HH:mm:ss保留小数秒/负号，日期T→空格去尾Z；普通字符串原样。RightSidebar ODS cellFallback仅date-value/time-value路径调用；text:p优先与string-value不变。
- 新增OdsTemporalTest2条（duration天数/超24小时/小数秒/负；ISO datetime/Z/普通字符串）总109→111。手造最小odstemporalprobe.ods一行4格time/date/time/string无text:p→真机打开dump 12:34:56 | 2024-01-01 12:34:56 | 26:05:09 | PT1H；截图ods-temporal-fallback-1080.png；删probe重启OK；111单测/assemble/lint；ui-smoke16 PASS。新增ODS-TEMPORAL-FALLBACK.md+README链接；v0.464.0（versionCode 465）已发布：workflow run `51027490784` 成功；latest manifest 0.464.0（code 465，size 11935922，sha256 b440920a…）；bump。
## 2026-12-22 · 第 354 轮（第 467 轮）— XLSX 真实工作表名（v0.465.0）

### 本轮完成

- XLSX ZIP读取workbook.xml+workbook.xml.rels；关系Id→Target归一为xl/worksheets/sheetN.xml编号，sheet name记录sheetNames[N]，输出标题真实名；元数据缺失/name空白回退sheetN。仍按sheetN编号排序。
- 真机openpyxl xlsxsheetnamesprobe：表1销售数据A1区域B1金额A2华东B2 1234.5；表2Summary A1Total B1 99→右栏dump「—— 工作表 销售数据 ——…」「—— 工作表 Summary ——/Total | 99」；截图xlsx-sheet-names-1080.png；删probe重启OK；111单测/assemble/lint；ui-smoke16 PASS。新增XLSX-SHEET-NAMES.md+README链接；v0.465.0（versionCode 466）已发布：workflow run `51029746673` 成功；latest manifest 0.465.0（code 466，size 11935926，sha256 f0653b92…）；bump。
## 2026-12-22 · 第 355 轮（第 468 轮）— XLSX 按 workbook 标签顺序输出（v0.466.0）

### 本轮完成

- workbook解析收集sheetOrder（按<sheet>声明经rels映射N）；输出用xlsxOrderedSheetNumbers(sheetOrder, sheets.keys)先声明去重再未声明升序追加distinct。新增xlsxOrderedSheetNumbers纯函数+1条SpreadsheetRefTest（乱序/重复/缺声明）总111→112。
- 真机openpyxl三表First/Second/Third再重排wb._sheets=[Third,First,Second]→xlsxsheetorderprobe右栏打开dump Third/three→First/one→Second/two；截图xlsx-sheet-order-1080.png；删probe重启OK；112单测/assemble/lint；ui-smoke16 PASS。更新XLSX-SHEET-NAMES/README/CHANGELOG；v0.466.0（versionCode 467）已发布：workflow run `51031880087` 成功；latest manifest 0.466.0（code 467，size 11935922，sha256 d8073577…）；bump。
## 2026-12-22 · 第 356 轮（第 469 轮）— PPTX 演讲者备注文本（v0.467.0）

### 本轮完成

- PPTX ZIP新增ppt/slides/_rels/slideN.xml.rels与ppt/notesSlides/notesSlide*.xml；按Relationship Type ends /notesSlide取Target归一化ppt/notesSlides路径→slideNumber→notesPath。每slide正文后输出「—— 备注 ——」+备注文本；解析仅a:t/a:br、跳过p:ph type非body（sldNum等）；无备注不输出。
- 真机python-pptx生成pptxnotesprobe：slide1 Notes Slide备注Speaker note line1\nline2，slide2 Second Slide无备注→右栏打开dump——幻灯片1——/Notes Slide/—— 备注 ——/Speaker note line1/line2/——幻灯片2——/Second Slide；截图pptx-speaker-notes-1080.png；删probe重启OK；112单测/assemble/lint；ui-smoke16 PASS。新增PPTX-SPEAKER-NOTES.md+README链接；v0.467.0（versionCode 468）已发布：workflow run `51033798517` 成功；latest manifest 0.467.0（code 468，size 11935926，sha256 c71a8a8c…）；bump。
## 2026-12-22 · 第 357 轮（第 470 轮）— XLSX 负数/零分区与会计括号（v0.468.0）

### 本轮完成

- SpreadsheetRef新增xlsxSplitFormatSections（引号/方括号感知拆正负零文本），xlsxFormatNumberSection重写：负数用第二分区/显式-或括号、零用第三分区字面量（"-"→-、"Zero"→Zero）、自动负号仅第一分区且值为负；货币索引在clean pattern定位修复括号会计后缀误判，[$$-409]前缀正常。
- 新增1条SpreadsheetRefTest（会计正/负/零，百分比负分区，Zero分区）总112→113；首轮会计负值得到(1,234.50 $)，修符号定位后($1,234.50)。真机openpyxl xlsxnegprobe六格→dump $1,234.50 | ($1,234.50) | - | -25.00% | Zero | $12.30；截图xlsx-negative-sections-1080.png；删probe重启OK；113单测/assemble/lint；ui-smoke16 PASS。更新XLSX-NUMBER-FORMATS/README/CHANGELOG；v0.468.0（versionCode 469）已发布：workflow run `51035832280` 成功；latest manifest 0.468.0（code 469，size 11935926，sha256 384cda78…）；bump。
## 2026-12-22 · 第 358 轮（第 471 轮）— 归档当前会话后自动切换（v0.469.0）

### 本轮完成

- 端到端验证工作区选新任务：新建临时dsh-target-probe dir→侧栏加workspace baseline8→9→选erp再点probe行log sidebar selected→点新会话 log session/create ok session-8d11a550… workspace=dsh-target-probe cwd=C:\…\dsh-target-probe；归档该新会话、delete workspace baseline回8、删空目录exists False。发现归档当前后selected仍归档id，重启打开空白且ui-smoke失败。
- 修复ChatUiState.afterArchivingSession(id,archivedIds)：标记running false；若选中则选下一个非归档会话selectSession，未选中保持；无候选清selected/title/timeline/history/projection/goal并openHome。ChatScreen onSetArchived改调并log archive session selection。新增2条ChatUiStateTest总113→115。
- 真机装含改动debug→选可弃空白session-64db…→归档→log archiveSession ok archived10、archive session selection:59144580… screenChat、session/page records13，标题Imported auto-refresh probe；force-stop重启仍591445…不重开归档。手动选OK重启，ui-smoke第一次插件列表瞬时未加载失败→重跑16 PASS exit0。新增ARCHIVE-ACTIVE-SESSION.md+README链接；v0.469.0（versionCode 470）已发布：workflow run `51040553724` 成功；latest manifest 0.469.0（code 470，size 11935926，sha256 17317f2c…）；bump。
## 2026-12-22 · 第 359 轮（第 472 轮）— TIFF PlanarConfiguration=2 条带分离通道（v0.470.0）

### 本轮完成

- TiffDecoder支持planar2条带：RowsPerStrip/stripsPerPlane=sample*stripsPerPlane顺序，decodeChunk（uncompressed/deflate/packbits/LZW）→undoPredictor(channels=1)按平面水平差分→按sample交错写raw；undoPredictor增channels默认samples。planar2 tiled明确unsupported，chunky路径不变。
- 新增planarRgb测试helper3×3 rowsPerStrip2三通道+2测试（无predictor跨条带；Predictor2每平面每行重置）总115→117。真机Python手造46376B160×96 planar2 predictor2 RGB四象限18条带→右栏打开dump图片预览/46376字节160×96→截图tiff-planar-rgb-predictor-1080读取四色正确；删probe重启OK；117单测/assemble/lint；ui-smoke16 PASS。更新TIFF-PREVIEW/README/CHANGELOG；v0.470.0（versionCode 471）已发布：workflow run `51042476459` 成功；latest manifest 0.470.0（code 471，size 11935926，sha256 0c49f94a…）；bump。
## 2026-12-22 · 第 360 轮（第 473 轮）— TIFF PlanarConfiguration=2 tiled（v0.471.0）

### 本轮完成

- TiffDecoder tiled分支支持planar2：每样本平面优先，index=sample*tilesPerPlane+ty*across+tx；tileRowBytes=tileWidth*bps；undoPredictor(tile,TW,TH,tileRowBytes,channels=1)；逐像素写回交错raw的sample偏移，copyWidth/copyRows截断忽略padding；planar1原copyInto路径不变，去掉planar tiled unsupported。
- 新增planarTiledRgb helper3×3/tile2×2/3平面+1测试（Predictor2/padding）总117→118。真机手造55676B160×96 tile64×32 across3×down3×3=27块 planar2 predictor2红绿蓝黄→dump预览/55676/160×96，截图tiff-planar-tiles-1080四色正确；删probe重启OK；118单测/assemble/lint，ui-smoke16 PASS。更新TIFF-PREVIEW/README/CHANGELOG；v0.471.0（versionCode 472）已发布：workflow run `51044434922` 成功；latest manifest 0.471.0（code 472，size 11935922，sha256 401c5d1c…）；bump。
## 2026-12-22 · 第 361 轮（第 474 轮）— UI smoke 插件列表加载等待（v0.472.0）

### 本轮完成

- ui-smoke插件步骤之前waitForDump('插件包')只等一个字符串，check立即要求三项同时存在，曾出现FAIL plugins missing本机插件/插件包/已启用→重跑16 PASS的竞态。新增waitForDumpAll(needles,timeout)：每500ms dump直到全部needle出现；plugins步骤用waitForDumpAll(['本机插件','插件包','已启用'],10000)后再check，其它步骤不变。
- 实跑node tools\ui-smoke.mjs→UI-SMOKE PASSED 16 PASS行exit0。app代码未改，118单测不变；未人为制造延迟。新增UI-SMOKE-PLUGIN-WAIT.md+README链接；v0.472.0（versionCode 473）已发布：workflow run `51046151428` 成功；latest manifest 0.472.0（code 473，size 11935922，sha256 3606337a…）；bump。
## 2026-12-22 · 第 362 轮（第 475 轮）— XLSX 跳过空行标记（v0.473.0）

### 本轮完成

- 新增SpreadsheetRef.xlsxSkippedRowsMarker(previous,current)：gap>0返回「…（跳过 N 个空行）…」；XLSX sheet解析记row@r或缺省last+1、lastEmittedRow，在row内容前插入标记行，rowCount/200上限仍按实际row。新1条SpreadsheetRefTest总118→119。
- 真机openpyxl xlsxrowgapprobe A1=row1/A4=row4/A7=row7→右栏打开dump「row1」「…（跳过 2 个空行）…」「row4」「…（跳过 2 个空行）…」「row7」；截图xlsx-skipped-rows-1080.png；删probe重启OK；119单测/assemble/lint；ui-smoke16 PASS。新增XLSX-ROW-GAPS.md+README链接；v0.473.0（versionCode 474）已发布：workflow run `51048409479` 成功；latest manifest 0.473.0（code 474，size 11935926，sha256 8e538b1a…）；bump。
## 2026-12-22 · 第 363 轮（第 476 轮）— 会话默认权限静态说明 Dialog（v0.474.0）

### 本轮完成

- 会话默认权限PreferenceRow原无options→SettingsDropdown默认空onClick；新增infoTitle/infoMessage无options分支Dialog，正文固定展示尚未绑定Host默认权限不可在此修改+新会话实际权限用聊天输入框权限菜单+知道了关闭。其它选项菜单不变；未实现真正默认权限编辑。
- 真机安装含改动debug→设置通用→dump会话偏好/会话默认权限@[84,1995]工作区内修改@[671,2022]→tap[780,2050]→dump标题/正文/知道了@[762,1340]；截图settings-session-default-permission-info-1080.png；点知道了重启OK；119单测/assemble/lint；ui-smoke16 PASS。新增SESSION-DEFAULT-PERMISSION-INFO.md+README链接；v0.474.0（versionCode 475）已发布：workflow run `51050582581` 成功；latest manifest 0.474.0（code 475，size 11935926，sha256 91f094ac…）；bump。
## 2026-12-22 · 第 364 轮（第 477 轮）— XLSX 文本第4分区与@格式（v0.475.0）

### 本轮完成

- 新增SpreadsheetRef.xlsxFormatTextSection(text,formatCode)：sections>=4取第4；sections==1且含@取唯一；引号内字面量输出、@替换text、去[]/_/*、反斜线转义；解析对s/inlineStr/str显示应用，numeric仍日期/数字路径。
- 新增1条SpreadsheetRefTest（N/A四分区、Text:@四分区/单分区、General null、空第四null）总119→120。首轮General预期hello误，实际null不改写修正。真机openpyxl xlsxtextfmtprobe A1四分区N/A B1单分区"Text: "@ C普通 D@→初版B仍hello，发现未支持单分区@，补后重装dump N/A | Text: hello | hello | hello；截图xlsx-text-section-formats-1080.png；删probe重启OK；120单测/assemble/lint；ui-smoke16 PASS。更新XLSX-NUMBER-FORMATS/README/CHANGELOG；v0.475.0（versionCode 476）已发布：workflow run `51052933455` 成功；latest manifest 0.475.0（code 476，size 11935926，sha256 a96e0096…）；bump。
## 2026-12-22 · 第 365 轮（第 478 轮）— 会话默认权限真正可编辑（v0.476.0）

### 本轮完成

- 读参考dsh-client-ui-permission-presets源码与Host settings/describe确认permission.defaultPreset：三内置read-only/workspace-write/danger-full-access，只影响之后创建会话。REMOTE_OPTIONS新增绑定permission.defaultPreset default workspace-write，通用设置行改用真实options+onOptionChange（复用现有settings/update乐观回滚）；移除静态info调用，v0.474只读文档标已被取代。
- 真机装含改动debug→通用设置值工作区内修改@[671,2022]→下拉仅可查看/工作区内修改/完全权限→选仅可查看 log settings/update ok permission.defaultPreset=read-only，UI更新；curl带参考Host本地cookie只读查询settings/describe→permission.value={"defaultPreset":"read-only"} rev1；截图settings-default-permission-readonly-1080.png；再选回workspace-write→Host rev2 value workspace-write（原{}隐含默认，现显式同义）。重启OK；120单测/assemble/lint；ui-smoke16 PASS。新增DEFAULT-PERMISSION-SETTING.md+README链接+旧文档superseded；v0.476.0（versionCode 477）已发布：workflow run `51055513014` 成功；latest manifest 0.476.0（code 477，size 11935926，sha256 a560557d…）；bump。
## 2026-12-22 · 第 366 轮（第 479 轮）— XLSX 科学计数格式（v0.477.0）

### 本轮完成

- XLSX内置格式新增11/48；xlsxFormatNumberSection允许E/e，numberPattern规范E+→E供DecimalFormat，格式化后正指数补E+负指数保持E-；BigDecimal/HALF_UP/分区逻辑复用；?/@仍null。
- 扩展现有测试科学计数正负并新增mapsBuiltinScientificNumberFormatIds（id11/48）总120→121；初版DecimalFormat Malformed exponent，规范E+后通过。openpyxl xlsxscientificprobe三值number_format归一为内置11→首次设备raw（缺11）→补映射重装dump 1.23E+03 | -1.23E+03 | 1.23E-03；截图xlsx-scientific-notation-1080.png；删probe重启OK；121单测/assemble/lint；ui-smoke16 PASS。更新XLSX-NUMBER-FORMATS/README/CHANGELOG；v0.477.0（versionCode 478）已发布：workflow run `51058076198` 成功；latest manifest 0.477.0（code 478，size 11935926，sha256 77edef44…）；bump。
## 2026-12-22 · 第 367 轮（第 480 轮）— PPTX 演示顺序输出（v0.478.0）

### 本轮完成

- PPTX ZIP新增presentation.xml+presentation.xml.rels；rels Type ends /slide的Id→Target映射去前缀到slideN；presentation sldId取带命名空间r:id（跳过数值id）生成slideOrder；遍历复用xlsxOrderedSheetNumbers(slideOrder,slides.keys)，标题用slideDisplayIndex顺序1..N，notesTargets仍按原number。无元数据回退旧编号升序。
- 真机python-pptx三页First/Second/Third重排_sldIdLst为Third/First/Second→初版顺序对但标题3/1/2→改顺序标题重装dump幻灯片1 Third、2 First、3 Second；截图pptx-slide-order-1080.png；删probe重启OK；121单测/assemble/lint；ui-smoke16 PASS。更新PPTX-SLIDE-ORDER/README/CHANGELOG；v0.478.0（versionCode 479）已发布：workflow run `51060096062` 成功；latest manifest 0.478.0（code 479，size 11935926，sha256 77e2ecdc…）；bump。
## 2026-12-22 · 第 368 轮（第 481 轮）— PPTX 隐藏幻灯片标记（v0.479.0）

### 本轮完成

- PPTX slide解析先定位根START_TAG读show属性，0/false/no（忽略大小写）则标题「—— 幻灯片 N（隐藏） ——」，内容照常输出；顺序/备注/表格原路径不变。
- 真机python-pptx三页Visible First/Hidden Second(set show0)/Visible Third→右栏打开dump幻灯片2（隐藏）/Hidden Second，其他无标；截图pptx-hidden-slide-1080.png；删probe重启OK；121单测/assemble/lint；ui-smoke16 PASS。更新PPTX-SLIDE-ORDER/README/CHANGELOG；v0.479.0（versionCode 480）已发布：workflow run `51061950283` 成功；latest manifest 0.479.0（code 480，size 11935926，sha256 4698ea97…）；bump。
## 2026-12-22 · 第 369 轮（第 482 轮）— Full access 风险确认（v0.480.0）

### 本轮完成

- 新增ui.common.FullAccessConfirmDialog：参考中文文案，checkbox「我已了解风险，并愿意继续」未选禁用按钮，取消/返回关闭；已选红色启用才onConfirm。
- SettingsContent默认权限选danger-full-access（非当前）先弹dialog，确认才changeOption；ChatScreen PermissionMenu选FullAccess且current非FullAccess先弹同dialog，确认才onSelect，其它直接。无新增单测总121。
- 真机装含改动debug→设置默认权限选完全权限→dialog出现无settings log；未勾选点启用仍dialog；勾选后启用→log settings/update ok permission.defaultPreset=danger-full-access，Host describe value danger-full-access rev3；再选回workspace-write→log ok workspace-write；重新开dialog截图settings-full-access-risk-dialog-1080后取消；重启OK。聊天OK访问模式点完全权限→同dialog→取消重启仍工作区内修改。121单测/assemble/lint，ui-smoke16 PASS。新增FULL-ACCESS-CONFIRM.md+README链接；v0.480.0（versionCode 481）已发布：workflow run `51064563714` 成功；latest manifest 0.480.0（code 481，size 11935922，sha256 8713ae88…）；bump。
## 2026-12-22 · 第 370 轮（第 483 轮）— 最新接手快照 docs-sync（v0.481.0）

### 本轮完成

- 新增docs/STATUS-LATEST.md：记录最新已发布v0.480.0/code481/run51064563714/sha8713ae88、121单测、ui-smoke16、emulator/参考Host环境（53999可能需重启、permission.defaultPreset已恢复workspace-write）、最近v0.465–480新增、8 pending逐项、已知残留（archive probe、当前会话权限菜单尚未接Host/permission命令、未逐一验证默认权限执行影响）。
- ACCEPTANCE-SUMMARY顶部改标旧快照并指向STATUS-LATEST；README最新接手入口与过期说明替换旧ACCEPTANCE链接。CHANGELOG/PROGRESS更新。无app代码改动、121单测；bump v0.481.0（versionCode 482）已发布：workflow run `51066130022` 成功；latest manifest 0.481.0（code 482，size 11935922，sha256 93be2b51…）；docs-only。
## 2026-12-22 · 第 371 轮（第 484 轮）— 当前会话权限真正切 Host 命令（v0.482.0）

### 本轮完成

- 参考PermissionSelect源码+本地认证curl探针确认commands/execute args{agentId,line:'/permission read-only',submittedAttachments:[]}，value.result.kind success/text。新增DshApiClient.sessionCommand：rpc commands/execute，kind非success抛IOException(text)。
- ChatScreen PermissionMenu onSelect做原乐观selectPermission后，若有connection/selectedSessionId则composerScope.launch sessionCommand('/permission '+permissionModeToWire(mode))，成功Log DshBackend commands/execute ok；失败Log+Toast权限切换失败并仅同session/同mode回滚previous；FullAccess确认仍先。permissionModeToWire internal+1条映射单测总121→122。
- 真机：装含改动debug；Host OK此前curl置read-only→App dump访问模式仅可查看；点菜单选工作区内修改→log commands/execute ok /permission workspace-write session=session-57eb…；dump当前工作区内修改；Host session/list OK projection permissions.currentValue=workspace-write asOfSeq213。重启OK；122单测/assemble/lint；ui-smoke16 PASS。新增CURRENT-PERMISSION-COMMAND.md+README链接，STATUS-LATEST更新。v0.482.0（versionCode 483）已发布：workflow run `51068497567` 成功；latest manifest 0.482.0（code 483，size 11935922，sha256 8665a995…）；bump。
## 2026-12-22 · 第 372 轮（第 485 轮）— XLSX 分数格式（v0.483.0）

### 本轮完成

- xlsxFormatNumberSection识别含/?的fraction模式；新增xlsxApproxFraction(value,pattern)分母?位数1..3循环1..maxDen最小误差近似、分子达分母进位、whole+proper或improper(?:无whole占位)输出；外层负号/分区复用，内置12/13映射；其它数字类型路径不变。
- 新增FractionTest types1条+扩展builtin映射总122→123。openpyxl xlsxfracprobe（0.5/# ?/?、1.5/# ?/?、2.25/# ??/??、0.333/# ??/??，归一内置12/13）→设备dump 1/2 | 1 1/2 | 2 1/4 | 1/3；截图xlsx-fraction-formats-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。更新XLSX-NUMBER-FORMATS/README/CHANGELOG；v0.483.0（versionCode 484）已发布：workflow run `51070988297` 成功；latest manifest 0.483.0（code 484，size 11935926，sha256 522c0def…）；bump。
## 2026-12-22 · 第 373 轮（第 486 轮）— Host 斜杠命令历史节点显示（v0.484.0）

### 本轮完成

- Host session/page检查OK历史：seq206 command/run permission read-only args、209 command/done success text preset read-only；210/213 workspace-write。DshHistoryMapper新增顶层commandLines map：run记commandId→/name+args，done成功生成ProcessDone「已执行 line · text」gap12；非success生成Error「命令失败」。回合内映射不变。
- 真机安装含改动debug重启OK→dump「已执行 /permission read-only · preset read-only @[142,1735][978,1798]」「已执行 /permission workspace-write · preset workspace-write @[142,1830][978,1893]」；截图chat-command-timeline-1080.png读图正常>_行；ui-smoke16 PASS；123单测/assemble/lint（DshHistoryMapper+JSON无新增JVM单测）。新增COMMAND-TIMELINE.md+README链接；v0.484.0（versionCode 485）已发布：workflow run `51073411584` 成功；latest manifest 0.484.0（code 485，size 11935922，sha256 492f142d…）；bump。
## 2026-12-22 · 第 374 轮（第 487 轮）— Full access 确认+Host命令端到端验证（v0.485.0 docs-only）

### 本轮完成

- OK会话已装含v0.482-484改动debug（当前workspace-write）→权限菜单→完全权限→风险Dialog勾选→启用：log commands/execute ok /permission danger-full-access session=session-57eb…；dump当前完全权限+新增已执行/permission danger-full-access行；Host session/list投影danger-full-access asOfSeq219；截图chat-full-access-mode-1080.png。再选工作区内修改无需确认→log commands/execute ok workspace-write，dump当前工作区内修改+新增命令历史行，Host workspace-write asOfSeq225恢复。ui-smoke16 PASS；123单测/assemble/lint不变；docs-only bump v0.485.0（versionCode 486）已发布：workflow run `51075562352` 成功；latest manifest 0.485.0（code 486，size 11935926，sha256 db0f8c7a…）；docs-only。
## 2026-12-22 · 第 375 轮（第 488 轮）— DOCX 批注文本预览（v0.486.0）

### 本轮完成

- RightSidebar DOCX ZIP不再早break：收集word/document.xml+可选word/comments.xml；正文表格解析后新增commentsParser读comment（前缀属性author匹配）及w:t/tab/br/段落。每个comment作者：文本追加正文后「—— 批注 ——」区；正文先trimEnd再两份换行避免多余空行；无comments不变。
- 真机python-docx1.2 add_comment生成docxcommentsprobe：Reviewed sentence/Alice Check this wording、Second paragraph/Bob Second note→首版author缺失→改前缀属性遍历+去多余空行重装dump正文+批注Alice/Bob正确；截图docx-comments-preview-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。新增DOCX-COMMENTS-PREVIEW.md+README链接；v0.486.0（versionCode 487）已发布：workflow run `51078093098` 成功；latest manifest 0.486.0（code 487，size 11952310，sha256 5dd2964d…）；bump。
## 2026-12-22 · 第 376 轮（第 489 轮）— DOCX 脚注/尾注文本预览（v0.487.0）

### 本轮完成

- DOCX ZIP收集footnotes.xml/endnotes.xml可选bytes；新增本地appendNoteSection(title,bytes,tag)：解析footnote/endnote id/type，跳过type非normal，读w:t/tab/br/p，非空条目按原id文本追加「—— 脚注 ——/—— 尾注 ——」区，畸形part局部catch不影响正文。
- 真机python-docx正文Main body with note markers.+手工ZIP追加footnotes(separator -1 skip + id1 First footnote text.)/endnotes(continuationSeparator0 skip + id2 Final endnote.)→右栏打开dump正文/脚注1/尾注2，separator文字未出现；截图docx-footnotes-preview-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。新增DOCX-NOTES-PREVIEW.md+README链接；v0.487.0（versionCode 488）已发布：workflow run `51080704162` 成功；latest manifest 0.487.0（code 488，size 11952310，sha256 1e033b27…）；bump。
## 2026-12-22 · 第 377 轮（第 490 轮）— DOCX 正文内脚注/尾注引用标记（v0.488.0）

### 本轮完成

- DOCX主文档START映射加footnoteReference/endnoteReference：遍历前缀id属性，向正文/表格cell追加[id]，对应文末原始ids；其它路径不变。
- 真机python-docx加OxmlElement footnoteReference1/endnoteReference2（Body with footnote/ and endnote/.）并ZIP追加notes parts→右栏dump正文带[1][2]+脚注1 Inline footnote text.+尾注2 Inline endnote text.；截图docx-inline-note-refs-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。更新DOCX-NOTES-PREVIEW/README/CHANGELOG；v0.488.0（versionCode 489）已发布：workflow run `51083210641` 成功；latest manifest 0.488.0（code 489，size 11952310，sha256 7892620d…）；bump。
## 2026-12-22 · 第 378 轮（第 491 轮）— DOCX 批注正文锚点 [批注id]（v0.489.0）

### 本轮完成

- DOCX主文档START映射加commentReference取id→正文/表格cell追加[批注id]；commentsParser同时读取comment w:id（author/id不提前break），文末每条前缀[批注id]与正文对应。
- 真机python-docx add_comment两条→install重启→右栏打开docxcommentrefsprobe.docx dump Reviewed sentence.[批注0]/Second paragraph.[批注1]/——批注——/[批注0] Alice：Check this wording/[批注1] Bob：Second note；截图docx-comment-anchors-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。更新DOCX-COMMENTS-PREVIEW/README/CHANGELOG；v0.489.0（versionCode 490）已发布：workflow run `51085422740` 成功；latest manifest 0.489.0（code 490，size 11952310，sha256 6b648e56…）；bump。
## 2026-12-22 · 第 379 轮（第 492 轮）— 权限切换成功后 Host projection 对账（v0.490.0）

### 本轮完成

- ChatScreen权限命令成功后独立try sessionProjections(sessionId)，permissionModeFromWire(actual) log "permission projection after command: ReadOnly/WorkspaceWrite/FullAccess"；若ui仍同session同mode且actual!=mode则selectPermission(actual)对账；projection异常只log不误报command失败。
- 真机OK workspace-write→菜单仅可查看→log command ok read-only+permission projection ReadOnly，dump当前仅可查看+新增已执行历史；再选工作区内修改→log command ok+projection WorkspaceWrite，dump当前工作区内修改；重启OK；ui-smoke16 PASS；123单测/assemble/lint；更新CURRENT-PERMISSION-COMMAND/README/CHANGELOG；v0.490.0（versionCode 491）已发布：workflow run `51087796473` 成功；latest manifest 0.490.0（code 491，size 11952306，sha256 5166d0e0…）；bump。
## 2026-12-22 · 第 380 轮（第 493 轮）— Host command/run pending 行与 done 原地替换（v0.491.0）

### 本轮完成

- DshHistoryMapper：command/run记录line后若无同id行追加ProcessDone「正在执行 line…」id=history-command-commandId gap12；command/done itemId优先commandId（空回退seq），indexOfFirst同id有则替换为成功「已执行…·text」或Error「命令失败」，否则append。防止同一次重建重复。无新动画/spinner。
- 真机安装含改动debug重启OK→dump六条已完成/permission各一条无pending无重复；ui-smoke16 PASS；123单测/assemble/lint。未能捕获真机瞬时pending（命令快无慢命令）。更新COMMAND-TIMELINE/README/CHANGELOG；v0.491.0（versionCode 492）已发布：workflow run `51089981820` 成功；latest manifest 0.491.0（code 492，size 11952310，sha256 2313a204…）；bump。
## 2026-12-22 · 第 381 轮（第 494 轮）— 最新暗色走查 + UI smoke automation 竞态修复（v0.492.0）

### 本轮完成

- cmd uimode night yes：首次dark启动慢，初截图深色空屏15KB→等6s后dump OK+6条已执行/permission+当前工作区内修改，重截dark-chat-command-timeline-1080(328448B)。设置dark-settings-permission-row-1080(171568B)显示默认权限行；默认权限下拉→完全权限→dark-full-access-risk-dialog-1080(232295B) dump title/正文/已了解风险/按钮，未勾选取消未写Host。night no重启14s OK工作区内修改。
- 恢复后ui-smoke连续两次FAIL automation missing新建/已开启/已暂停，其它PASS；手动重放dump侧栏仍开，补tap220450进入自动化页正常。修改tools/ui-smoke.mjs automation：sleep650→900；waitForDumpAll4needles5000；缺新建重tap200450一次再等10000；之后check。连续两次完整16 PASS/exit0；123单测/assemble/lint不变。
- 新增DARK-ACCEPTANCE-2026-12-22-LATEST.md+README链接；UI-SMOKE-PLUGIN-WAIT.md追加；v0.492.0（versionCode 493）已发布：workflow run `51095423383` 成功；latest manifest 0.492.0（code 493，size 11952310，sha256 c3fd1450…）；bump。
## 2026-12-22 · 第 382 轮（第 495 轮）— DOCX 页眉/页脚文本预览（v0.493.0）

### 本轮完成

- DOCX ZIP扫描新增headerParts/footerParts收集word/headerN.xml、footerN.xml；编号排序修复removePrefix；本地appendHeaderFooter解析w:t/tab/br/cr/p，保留多段，trim空跳过，畸形part catch；正文/批注后脚注前追加——页眉——/——页脚——。
- 真机python-docx设置header Quarterly report header/footer Confidential footer+正文→右栏打开dump正文+页眉区+页脚区；截图docx-header-footer-preview-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。新增DOCX-HEADER-FOOTER-PREVIEW.md+README链接；v0.493.0（versionCode 494）已发布：workflow run `51097943446` 成功；latest manifest 0.493.0（code 494，size 11952310，sha256 42ec6b5b…）；bump。
## 2026-12-22 · 第 383 轮（第 496 轮）— XLSX 单元格批注预览（v0.494.0）

### 本轮完成

- XLSX ZIP收集xl/comments开头的xml（openpyxl实际xl/comments/comment1.xml）；新增commentParser读authors（TEXT事件），comment ref/authorId及text/t/tab/br，追加「—— 单元格批注 ——」A1（Alice）：…/B2（Bob）：…；畸形局部catch；空文本跳过；多part排序汇总。
- 真机openpyxl Comment(A1 Alice text, B2 Bob含换行)→首版作者未知→补inAuthors TEXT事件重装→dump工作表Alpha/ |42+批注Alice/Bob正确；截图xlsx-cell-comments-1080.png；删probe重启OK；123单测/assemble/lint；ui-smoke16 PASS。新增XLSX-CELL-COMMENTS.md+README链接；v0.494.0（versionCode 495）已发布：首轮 workflow run `51100701969` 在 Build,test and sign 步挂起约13分钟后超时失败；rerun（attempt 2）成功；latest manifest 0.494.0（code 495，size 11952310，sha256 dc1abdc9…）；bump。
## 2026-12-23 · 第 384 轮（第 497 轮）— XLSX 1904 日期系统（v0.495.0）

### 本轮完成

- xlsxFormatSerialDateTime新增可选date1904=false，true时serial+1462后按原1900基底；时间格式仅取time保持。workbook.xml读workbookPr/@date1904 1/true→xlsxDate1904，XLSX日期格式传flag。新增Mac1904测试1条总123→124（serial0/1、2024日期/含时间、纯时间、false对照）。
- openpyxl epoch=CALENDAR_MAC_1904生成MacDates A1 datetime2024-01-01(s43830) fmt日期、B1含12:34:56 fmt混合、C1 time12(s0.5) fmth:mm:ss；XML确认date1904=1→右栏dump2024-01-01 | 2024-01-01 12:34:56 | 12:00:00；截图xlsx-1904-date-system-1080.png；删probe重启OK；124单测/assemble/lint；ui-smoke16 PASS。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.495.0（versionCode 496）已发布：workflow run `51106523600` 成功；latest manifest 0.495.0（code 496，size 11952310，sha256 209c1e49…）；bump。

- 发布后核对发现 README cutoff 自v0.489起替换pattern失配仍停v0.488；本次连同XLSX-DATE说明修复为v0.495.0/versionCode496（v0.495.0及以前均已发布）。无代码变更，dirty恢复0。
## 2026-12-23 · 第 385 轮（第 498 轮）— XLSX 累计时长 [h]/[m]/[s]（v0.496.0）

### 本轮完成

- xlsxFormatSerialDateTime在日期/1904前识别[bracket h/m/s]→xlsxFormatElapsedSerial：totalSeconds round serial*86400，[h]总小时:mm[:ss]、[m]总分钟[:ss]、[s]总秒；hasSeconds取xlsxDateFormatLetters。xlsxDateFormatCode加elapsed token matcher避免[s]被过滤raw。新增累计时长测试1条+code断言总124→125。
- openpyxl Durations A1 1.5 [h]:mm:ss(builtin46), B1 1.5208333333 [h]:mm, C1 .0625 [m]:ss, D1 .0625 [s]→首轮D raw0.0625；修dateCode后重装dump36:00:00 | 36:30 | 90:00 | 5400；截图xlsx-elapsed-durations-1080.png；删probe重启OK；125单测/lint，ui-smoke16；v0.496.0（versionCode 497）已发布：workflow run `51109403205` 成功；latest manifest 0.496.0（code 497，size 11952310，sha256 18cd5108…）；bump。
## 2026-12-23 · 第 386 轮（第 499 轮）— Full access 确认框无障碍语义（v0.497.0）

### 本轮完成

- FullAccessConfirmDialog：风险行clickable→toggleable(value, Role.Checkbox)，取消/启用clickable role Button，确认enabled=false/unchecked。
- 真机dump：未勾选可点击节点bounds[162,1241][918,1367] checkable=true checked=false enabled=true；确认按钮[642,1360][918,1486] enabled=false；取消enabledtrue。tap450,1300→checked=true/确认enabled=true；截图settings-full-access-acknowledged-1080.png；tap558,1423取消未确认，重启OK；125单测/assemble/lint；ui-smoke16 PASS。更新FULL-ACCESS-CONFIRM/README/CHANGELOG；v0.497.0（versionCode 498）已发布：首轮 workflow run `51111597083` 在 Build,test and sign 步挂起约11分钟，手动 cancel 后 rerun attempt 2 成功；latest manifest 0.497.0（code 498，size 11952310，sha256 99879015…）；bump。
## 2026-12-23 · 第 387 轮（第 500 轮）— XLSX AM/PM 12小时制（v0.498.0）

### 本轮完成

- xlsxFormatSerialDateTime time分支检测code AM/PM不区分大小写：小时h，若contains hh则hh；:mm[:ss] a，DateTimeFormatter.ofPattern(pattern, Locale.US)。普通24h/日期/1904/累计时长路径不变。新增TwelveHourAmPm测试7断言总125→126。
- 真机openpyxl TimeStyles五格（00:00 h:mm AM/PM、06:00、18:00 hh:mm AM/PM、15:04:05 h:mm:ss AM/PM、2024-01-01 15:04:05混合）→dump12:00 AM | 6:00 AM | 06:00 PM | 3:04:05 PM | 2024-01-01 3:04:05 PM；截图xlsx-ampm-time-styles-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.498.0（versionCode 499）已发布：workflow run `51116612155` 成功；latest manifest 0.498.0（code 499，size 11952310，sha256 7774e58a…）；bump。
## 2026-12-23 · 第 388 轮（第 501 轮）— XLSX sharedStrings 跳过 rPh 注音（v0.499.0）

### 本轮完成

- sharedStrings解析新增phoneticDepth：START si重置0，START rPh+1 END rPh-1，t仅depth0 append；普通富文本runs保留。
- XlsxWriter生成Phonetic A1東京/A2大阪/B1Tokyo sharedStrings注入rPhトウキョウ→安装含改动debug右栏dump 工作表Phonetic 東京|Tokyo 大阪，无读音；截图xlsx-phonetic-runs-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。新增XLSX-PHONETIC-RUNS.md+README链接；v0.499.0（versionCode 500）已发布：workflow run `51119174805` 成功；latest manifest 0.499.0（code 500，size 11952310，sha256 855105a9…）；bump。
## 2026-12-23 · 第 389 轮（第 502 轮）— XLSX inlineStr 内联注音跳过（v0.500.0）

### 本轮完成

- 工作表解析新增cellPhoneticDepth（每c重置0），START rPh+1 ENDrPh-1，t仅depth0 append；sharedStrings保留旧fix；富文本普通run不变。
- openpyxl InlinePhonetic Tokyo/東京/大阪生成inlineStr（无sharedStrings），向sheet1.xml A1 is注入rPhトウキョウ→安装含改动debug右栏dump 東京|Tokyo/大阪，无注音；截图xlsx-inline-phonetic-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新XLSX-PHONETIC-RUNS/README/CHANGELOG；v0.500.0（versionCode 501）已发布：workflow run `51121640137` 成功；latest manifest 0.500.0（code 501，size 11952306，sha256 55ce5f12…）；bump。
## 2026-12-23 · 第 390 轮（第 503 轮）— 权限API复用 + UI smoke 历史增长稳定化（v0.501.0）

### 本轮完成

- DshApiClient早有commandsExecute；删除v0.482冗余sessionCommand，ChatScreen权限菜单调用commandsExecute(sid,permissionLine)，null→IllegalStateException，kind !=success→text错误，成功log带kind/text，随后原projection对账。真机read-only/workspace-write日志kind=success text=preset…+projection ReadOnly/WorkspaceWrite，dump正确；未改协议。
- OK历史增加命令行使可见摘要变4项，旧smoke固定2项+固定sleep5500早触tap失败。UI smoke新增restartReady（waitForDump OK20000+sleep1200）替换10处restart+sleep5500及末轮；chat-process-summary等待已搜索代码并动态取可见N项，dialog断言动态N+搜索/复制/关闭。连续两次16 PASS行/exit0；126单测/assemble/lint。更新CURRENT-PERMISSION-COMMAND/UI-SMOKE-PLUGIN-WAIT/README/CHANGELOG；v0.501.0（versionCode 502）已发布：workflow run `51130029261` 成功；latest manifest 0.501.0（code 502，size 11952306，sha256 b462354b…）；bump。
## 2026-12-23 · 第 391 轮（第 504 轮）— 聊天权限菜单单选无障碍语义（v0.502.0）

### 本轮完成

- ChatScreen PermissionMenu三行clickable→selectable(selected=mode==current,Role.RadioButton)，FullAccess风险确认分支保留；加selectable/Role imports。
- 真机装含改动debug重启OK workspace-write→权限菜单dump仅可查看checkable=true checked=false、工作区内修改checkable=true checked=true、完全权限checked=false（bounds 179..）；截图chat-permission-radio-semantics-1080.png；重启OK工作区内修改不变；ui-smoke16 PASS；126单测/assemble/lint。新增PERMISSION-MENU-A11Y.md+README链接；v0.502.0（versionCode 503）已发布：workflow run `51132623749` 成功；latest manifest 0.502.0（code 503，size 11952306，sha256 d4bc249d…）；bump。
## 2026-12-23 · 第 392 轮（第 505 轮）— 聊天模型菜单单选无障碍语义（v0.503.0）

### 本轮完成

- ChatScreen ModelMenu非空模型行clickable→selectable(selected=model==current,Role.RadioButton)，空模型提示保持不可点，onSelect/布局不变。
- 真机含改动debug重启OK→tap650,2260开模型菜单，dump DeepSeek-V4.1-Flash [197,1993][805,2082] checkable=true checked=true enabled=true，DeepSeek-V4-Pro [197,2082][805,2208] checked=false；未切换模型；截图chat-model-radio-semantics-1080.png；重启模型不变；ui-smoke16 PASS；126单测/assemble/lint。新增MODEL-MENU-A11Y.md+README链接；v0.503.0（versionCode 504）已发布：workflow run `51134843425` 成功；latest manifest 0.503.0（code 504，size 11952310，sha256 c98586fa…）；bump。
## 2026-12-23 · 第 393 轮（第 506 轮）— 工作区/模式菜单RadioButton语义（v0.504.0）

### 本轮完成

- WorkspaceMenu行clickable→selectable(name==current,Role.RadioButton)，ModeMenu HOME_MODES行clickable→selectable(option.title==current,Role.RadioButton)，保留回调/布局。
- 126单测/assemble/lint；安装含改动debug后尝试侧栏新会话，dump只有新会话标题+composer无Home工作区/模式入口（出现多个新会话空项）；未取得这两菜单a11y直接dump。侧栏点OK恢复原会话（OK/4项摘要/工作区内修改）后ui-smoke16 PASS。更新MODEL-MENU-A11Y/README/CHANGELOG；v0.504.0（versionCode 505）已发布：workflow run `51137305400` 成功；latest manifest 0.504.0（code 505，size 11952310，sha256 3adc6a70…）；bump。
## 2026-12-23 · 第 394 轮（第 507 轮）— XLSX 外部超链接目标预览（v0.505.0）

### 本轮完成

- XLSX ZIP新增sheetRels收集；每个sheet解析rels Relationship Type ends /hyperlink Id→Target；主parser START hyperlink读ref+带前缀r:id映射sheetHyperlinks，在sheet行后追加——超链接——A1：target。rels畸形catch，无links不变。
- openpyxl Links A1 Example site hyperlink https://example.com/docs、A2 Mail mailto:test@example.com、B1 Plain→install含改动debug右栏dump工作表行+超链接A1/A2正确；截图xlsx-hyperlinks-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。新增XLSX-HYPERLINKS.md+README链接；v0.505.0（versionCode 506）已发布：workflow run `51139662585` 成功；latest manifest 0.505.0（code 506，size 11952310，sha256 c0d8eb09…）；bump。
## 2026-12-23 · 第 395 轮（第 508 轮）— STATUS-LATEST 刷新到 v0.505 基线 docs-sync（v0.506.0）

### 本轮完成

- 重写docs/STATUS-LATEST.md：清除大量尾部空行，更新v0.480–505权限/命令时间线/XLSX（分数、批注、1904、累计时长、AMPM、rPh、超链接）/DOCX/PPTX/TIFF/无障碍/暗色与UI smoke稳定性；emulator/Host状态、8pending真实剩余、残留（空白新会话、Home入口未见、auto、命令pending非专用卡、发布Actions挂起重试经验）。
- README最新接手入口由v0.484/123改为v0.505基线/126/ui-smoke16/8pending；CHANGELOG/PROGRESS。无app代码；126单测/assemble/lint；bump v0.506.0（versionCode 507）已发布：workflow run `51141110038` 成功；latest manifest 0.506.0（code 507，size 11952306，sha256 5d0dd5c3…）；docs-only。
## 2026-12-23 · 第 396 轮（第 509 轮）— XLSX 超链接 display 标签（v0.507.0）

### 本轮完成

- XLSX sheetHyperlinks Triple(ref,target,display)，START hyperlink读display；区块行A1：target若非空加（显示：label），无display原输出不变。
- openpyxl DisplayLinks A1 hyperlink后手工删cell文本并添display Guide link→装含改动debug右栏dump 工作表行 | Plain + A1：https://example.org/guide（显示：Guide link）；截图xlsx-hyperlink-display-label-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新XLSX-HYPERLINKS/README/CHANGELOG；v0.507.0（versionCode 508）已发布：workflow run `51143445610` 成功；latest manifest 0.507.0（code 508，size 11952306，sha256 744b2707…）；bump。
## 2026-12-23 · 第 397 轮（第 510 轮）— 设置外观/下拉无障碍语义（v0.508.0）

### 本轮完成

- SettingsContent加selectable/Role imports；AppearanceOption外层clickable→selectable(selected,Role.RadioButton)，SettingsDropdown.clickable加Role.DropdownList（布局/回调不变）。
- 真机含改动debug重启→设置通用dump：浅色[84,844][996,1065] checkable=true checked=false；深色[84,1086][996,1307] false；跟随系统[84,1328][996,1549] checked=true（当前）；会话默认权限仍工作区内修改；截图settings-appearance-radio-semantics-1080.png。DropdownList角色uiautomator无单独可证状态。重启后ui-smoke16 PASS；126单测/assemble/lint。新增SETTINGS-A11Y.md+README链接；v0.508.0（versionCode 509）已发布：workflow run `51145827015` 成功；latest manifest 0.508.0（code 509，size 11952310，sha256 dd994d34…）；bump。
## 2026-12-23 · 第 398 轮（第 511 轮）— XLSX 批注归属工作表（v0.509.0）

### 本轮完成

- 复用sheetRels解析：Relationship Type ends /comments Target /xl/comments/comment1.xml或相对，规范化xl路径→commentSheetLabels；commentParts循环保留commentPath，entries前缀工作表 sheetName / ，无映射旧格式。
- openpyxl First/Second两表分别Alice Alpha note/Bob Beta note→安装含改动debug右栏dump 工作表First/One、Second跳过1空行/ |22、单元格批注 工作表First /A1（Alice）…、工作表Second /B2（Bob）…；截图xlsx-comments-by-sheet-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新XLSX-CELL-COMMENTS/README/CHANGELOG；v0.509.0（versionCode 510）已发布：workflow run `51148366353` 成功；latest manifest 0.509.0（code 510，size 11952310，sha256 62a79bf3…）；bump。
## 2026-12-23 · 第 399 轮（第 512 轮）— DOCX 批注 initials/date 元数据（v0.510.0）

### 本轮完成

- commentsParser START comment新增commentInitials/commentDate读取（带前缀/无前缀）；输出作者+（initials，date）+：文本，无元数据旧格式。正文锚点[批注id]保持。
- python-docx add_comment Alice initials AL date2026-12-22T19:28:33Z→含改动debug右栏dump hello[批注0]+——批注——+[批注0] Alice（AL，2026-…Z）：note；截图docx-comment-metadata-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新DOCX-COMMENTS-PREVIEW/README/CHANGELOG；v0.510.0（versionCode 511）已发布：workflow run `51150635026` 成功；latest manifest 0.510.0（code 511，size 11952306，sha256 7552b995…）；bump。
## 2026-12-23 · 第 400 轮（第 513 轮）— 设置下拉当前选项语义（v0.511.0）

### 本轮完成

- SettingsContent DropdownMenuItem加modifier=Modifier.semantics{selected=choice.label==value}; import semantics/selected。onClick不变。
- 真机含改动debug重启→设置通用→点默认权限下拉→dump仅可查看parent checkable=true checked=false、工作区内修改checked=true、完全权限checked=false；截图settings-dropdown-checked-semantics-1080.png；Back关闭未选未写Host；重启OK；ui-smoke16 PASS；126单测/assemble/lint。更新SETTINGS-A11Y/README/CHANGELOG；v0.511.0（versionCode 512）已发布：workflow run `51153081739` 成功；latest manifest 0.511.0（code 512，size 11952306，sha256 cb8a0b02…）；bump。
## 2026-12-23 · 第 401 轮（第 514 轮）— XLSX 内部超链接 location 回退（v0.512.0）

### 本轮完成

- XLSX hyperlink target=relId→rels target ?: location（无#补#）再display。真机openpyxl两表Start/Target生成后手工删r:id并加location 'Target'!B2 display Jump to target→含改动debug右栏dump Start表Jump/超链接A1：#'Target'!B2（显示：Jump to target）/Target表Land；截图xlsx-internal-hyperlink-location-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新XLSX-HYPERLINKS/README/CHANGELOG；v0.512.0（versionCode 513）已发布：workflow run `51155463367` 成功；latest manifest 0.512.0（code 513，size 11952306，sha256 7778feb5…）；bump。
## 2026-12-23 · 第 402 轮（第 515 轮）— XLSX 隐藏工作表标记（v0.513.0）

### 本轮完成

- workbook sheet解析加hiddenSheets，state hidden/veryHidden（忽略大小写）→标题——工作表 name（隐藏）——，文本仍输出；其它解析不变。
- openpyxl Visible/Secret hidden→XML state=hidden确认→安装含改动debug右栏dump Visible Shown + Secret（隐藏） Hidden value；截图xlsx-hidden-sheet-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。新增XLSX-HIDDEN-SHEETS.md+README链接；v0.513.0（versionCode 514）已发布：workflow run `51157970741` 成功；latest manifest 0.513.0（code 514，size 11952306，sha256 221e6a85…）；bump。
## 2026-12-23 · 第 403 轮（第 516 轮）— DOCX 超链接目标预览（v0.514.0）

### 本轮完成

- DOCX ZIP收集word/_rels/document.xml.rels，/hyperlink Id→Target；主parser hyperlink START取r:id+anchor并记hyperlinkText跟随t/tab/br，END映射target/回退#anchor加入documentHyperlinks，正文后追加——超链接——文本：target；无链接不变；异常rels忽略。
- python-docx/ OxmlElement+part.relate_to构造Example docs外链与Jump to section anchor bookmark1→安装含改动debug右栏dump正文+——超链接——两行正确；截图docx-hyperlinks-preview-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。新增DOCX-HYPERLINKS.md+README链接；v0.514.0（versionCode 515）已发布：workflow run `51160356796` 成功；latest manifest 0.514.0（code 515，size 11952310，sha256 c20457e3…）；bump。
## 2026-12-23 · 第 404 轮（第 517 轮）— 设置开关 toggle 语义（v0.515.0）

### 本轮完成

- SettingsContent import toggleable；SettingsSwitch clickable→toggleable(value=checked,Role.Switch){onClick()}，颜色/滑块/回调不变。
- 真机含改动debug重启→设置通用→上滑dump checkable nodes：个性化推荐[886,1531][1012,1657] checked=true；显示代码工作视图[886,1777][1012,1903] true；启用新版文件预览[886,2171][1012,2297] false；截图settings-switch-toggle-semantics-1080.png；未点击不改Host；重启OK；126单测/assemble/lint；ui-smoke16 PASS。更新SETTINGS-A11Y/README/CHANGELOG；v0.515.0（versionCode 516）已发布：首轮 workflow run `51162395086` Build,test and sign 挂起约9分钟，cancel 后 rerun attempt 2 成功；latest manifest 0.515.0（code 516，size 11952306，sha256 299db422…）；bump。
## 2026-12-23 · 第 405 轮（第 518 轮）— PPTX 文本 run 超链接目标（v0.516.0）

### 本轮完成

- slideNotesRels解析新增slideHyperlinkTargets Type /hyperlink Id→Target；slide主parser新增inRun/runText/runHyperlinkId，START r重置、hlinkClick取r:id、t/br同时写runText，END r匹配target→slideHyperlinks；每slide正文后notes前追加——超链接——text：target。
- python-pptx run Example PPT link hyperlink.address https://example.org/slides +Normal text→安装含改动debug右栏dump幻灯片1正文+——超链接——Example PPT link：https://example.org/slides；截图pptx-hyperlinks-preview-1080.png；删probe重启OK；126单测/assemble/lint；ui-smoke16 PASS。新增PPTX-HYPERLINKS.md+README链接；v0.516.0（versionCode 517）已发布：workflow run `51166996052` 成功；latest manifest 0.516.0（code 517，size 11952306，sha256 a2642903…）；bump。
## 2026-12-23 · 第 406 轮（第 519 轮）— XLSX 英文缩写月名日期（v0.517.0）

### 本轮完成

- xlsxFormatSerialDateTime新增monthNamePattern精确匹配三个内置code→Java d-MMM-yy/d-MMM/MMM-yy Locale.ENGLISH；其它不变。新增BuiltinAbbreviatedMonthNames测试3断言总126→127。
- openpyxl MonthNames三个2024-01-01 numFmtId15/16/17→安装含改动debug右栏dump 1-Jan-24 | 1-Jan | Jan-24；截图xlsx-month-name-dates-1080.png；删probe重启OK；127单测/assemble/lint；ui-smoke16 PASS。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.517.0（versionCode 518）已发布：workflow run `51169461014` 成功；latest manifest 0.517.0（code 518，size 11952306，sha256 263455ed…）；bump。
## 2026-12-23 · 第 407 轮（第 520 轮）— ODS 真实工作表名（v0.518.0）

### 本轮完成

- ODS分支START table读table:name（及name回退），有值→——工作表 销售数据——否则旧序号；其它解析不变。
- 手工最小ODS（mimetype+content.xml）销售数据表甲/Summary表Total→安装含改动debug右栏dump两真实表名+文本；截图ods-sheet-names-1080.png；删probe重启OK；127单测/assemble/lint；ui-smoke16 PASS。新增ODS-SHEET-NAMES.md+README链接；v0.518.0（versionCode 519）已发布：workflow run `51172061233` 成功；latest manifest 0.518.0（code 519，size 11952306，sha256 19dbf8da…）；bump。
## 2026-12-23 · 第 408 轮（第 521 轮）— 设置 Tab selected 语义（v0.519.0）

### 本轮完成

- SettingsTabStrip Box clickable→selectable(selected=index==selectedIndex,Role.Tab)，背景/回调/布局不变。
- 真机设置通用：selected=true节点bounds[42,147][326,273]子文本通用设置；点480,210→selected=true [337,147][621,273]子文本模型；点180,210回通用+截图settings-tab-selected-semantics-1080.png；重启OK；ui-smoke16 PASS；127单测/assemble/lint。更新SETTINGS-A11Y/README/CHANGELOG；v0.519.0（versionCode 520）已发布：workflow run `51174283201` 成功；latest manifest 0.519.0（code 520，size 11952306，sha256 d96bd547…）；bump。
## 2026-12-23 · 第 409 轮（第 522 轮）— 会话页顶部 Tab selected 语义（v0.520.0）

### 本轮完成

- ChatScreen ChatTab Box clickable→selectable(selected=active,Role.Tab,onClick)。真机OK聊天初始selected=true [24,88][150,200]子文本对话；tap230,160→selected=true[177,88][303,214]子文本轨迹；tap85,160回对话+截图chat-top-tab-selected-semantics-1080.png；重启OK；ui-smoke16 PASS；127单测/assemble/lint。新增CHAT-TABS-A11Y.md+README链接；v0.520.0（versionCode 521）已发布：workflow run `51176639909` 成功；latest manifest 0.520.0（code 521，size 11952306，sha256 8f9b0bec…）；bump。
## 2026-12-23 · 第 410 轮（第 523 轮）— ODS 隐藏工作表标记（v0.521.0）

### 本轮完成

- ODS table START新增tableHidden读table:display/display=false忽略大小写，标题追（隐藏），文本仍输出。
- 手工最小ODS Visible Shown/ Secret display=false Hidden value→安装含改动debug右栏dump两标题+值正确；截图ods-hidden-sheet-1080.png；删probe重启OK；127单测/assemble/lint；ui-smoke16 PASS。新增ODS-HIDDEN-SHEETS.md+README链接；v0.521.0（versionCode 522）已发布：workflow run `51178793014` 成功；latest manifest 0.521.0（code 522，size 11952310，sha256 5e6fb4b2…）；bump。
## 2026-12-23 · 第 411 轮（第 524 轮）— ODS 文本超链接目标预览（v0.522.0）

### 本轮完成

- ODS新增currentSheetLabel/odsHyperlinks/odsLinkHref/odsLinkText；START a读xlink:href/href，TEXT同时写cell与链接文字，END a收集Triple(sheet,text,href)；全部sheet后追加——超链接——工作表name / text：href。
- 手工ODS Links表 A1 Visit <text:a xlink:href = https://example.org/ods>Example ODS</text:a> end→install含改动debug右栏dump正文Visit Example ODS end+超链接区；截图ods-hyperlinks-preview-1080.png；删probe重启OK；127单测/assemble/lint；ui-smoke16 PASS。新增ODS-HYPERLINKS.md+README链接；v0.522.0（versionCode 523）已发布：workflow run `51180999940` 成功；latest manifest 0.522.0（code 523，size 11952306，sha256 d4439cb4…）；bump。
## 2026-12-23 · 第 412 轮（第 525 轮）— 终端水平光标宽度/空格填充（v0.523.0）

### 本轮完成

- terminalPlainText：CSI C上限从line.length改columns-1（columns>0，否则2000）；G/H/f列clamp0..columns-1或2000。写字符补空格路径沿用。新增HorizontalCursorMovesPadBlanksAndClampToTerminalWidth测试3断言总127→128。
- 安装含改动debug后ui-smoke16 PASS（terminal步骤Microsoft Windows/Ctrl+C/关闭终端标签）；128单测/assemble/lint。未真机注入ANSI单独核屏；新增TERMINAL-CURSOR-WIDTH.md+README链接；v0.523.0（versionCode 524）已发布：workflow run `51183323574` 成功；latest manifest 0.523.0（code 524，size 11952310，sha256 7b9e44f3…）；bump。
## 2026-12-23 · 第 413 轮（第 526 轮）— 设置开关整行可点扩大触控目标（v0.524.0）

### 本轮完成

- SwitchPreferenceRow整行fillMaxWidth.toggleable(checked,Role.Switch){onClick()}.padding；SettingsSwitch改纯视觉无clickable/toggleable/onClick；避免嵌套。
- 真机设置通用上滑dump个性化推荐节点[42,1570][1038,1813]等整行；tap300,1670→log settings/update ok action-cards.enabled=false，checked true→false；再tap→enabled=true restored checked true；截图settings-switch-whole-row-toggle-1080.png；重启OK ui-smoke16 PASS；128单测/assemble/lint。更新SETTINGS-A11Y/README/CHANGELOG；v0.524.0（versionCode 525）已发布：首轮 workflow run `51185712106` Build,test and sign 挂起约9分钟，cancel 后 rerun attempt 2 成功；latest manifest 0.524.0（code 525，size 11952310，sha256 27fcca41…）；bump。
## 2026-12-23 · 第 414 轮（第 527 轮）— ODT/ODP 文本超链接目标预览（v0.525.0）

### 本轮完成

- ODF非spreadsheet分支新增odfHyperlinks/odfLinkHref/odfLinkText；START a读xlink:href，TEXT同步链接文字，END a收集，段落后追加——超链接——Example ODT：https://example.org/odt。
- 手工最小ODT Visit <text:a xlink:href = https://example.org/odt>Example ODT</text:a> end. +Normal line.→install含改动debug右栏dump正文+超链接目标；截图odt-hyperlinks-preview-1080.png；删probe重启OK；128单测/assemble/lint；ui-smoke16 PASS。新增ODT-HYPERLINKS.md+README链接；v0.525.0（versionCode 526）已发布：workflow run `51189855462` 成功；latest manifest 0.525.0（code 526，size 11952306，sha256 034cd19a…）；bump。
## 2026-12-23 · 第 415 轮（第 528 轮）— STATUS-LATEST范围刷新至v0.525（v0.526.0 docs-only）

### 本轮完成

- STATUS-LATEST标题/范围改v0.480–v0.525，新增终端v0.523 CSI宽度与无障碍v0.497–524概要；README接手入口标注v0.505→v0.525基线/128单测/docs-sync；CHANGELOG/PROGRESS。v0.526.0（versionCode 527）已发布：workflow run `51190989701` 成功；latest manifest 0.526.0（code 527，size 11952310，sha256 084c7918…）；无app代码，128单测/assemble/lint。
## 2026-12-23 · 第 416 轮（第 529 轮）— 终端 ESC7/ESC8 DECSC/DECRC（v0.527.0）

### 本轮完成

- terminalPlainText在ESC分支前处理ESC7保存row/col，ESC8恢复+ensureRow，0..2000；共用savedRow/Col槽，不改CSI s/u/alt主屏槽。
- 新增decSaveAndRestoreCursorEsc7Esc8测试2断言 total128→129：ab ESC7 cd ESC8 X→abXd；ab ESC7\ncd ESC8 X→abX\ncd。装含改动debug ui-smoke16 PASS（terminal步骤）；129单测/assemble/lint。未真机ANSI注入；新增TERMINAL-CURSOR-SAVE.md+README链接；v0.527.0（versionCode 528）已发布：workflow run `51192900017` 成功；latest manifest 0.527.0（code 528，size 11952306，sha256 c891880a…）；bump。
## 2026-12-23 · 第 417 轮（第 530 轮）— 终端 ESC D/ESC E IND/NEL（v0.528.0）

### 本轮完成

- terminalPlainText非CSI ESC新增D/E：D存旧列→advanceLine→恢复旧列coerceAtMost(columns-1或2000)；E直接advanceLine列0。新增escIndexAndNextLineMoveDownWithColumnRules 3断言 total129→130：ab ESC D X→ab\n  X；ab ESC E X→ab\nX；ab ESC D ESC E X→ab\n\nX。装含改动debug ui-smoke16 PASS；130单测/assemble/lint；未真机ANSI。新增TERMINAL-ESC-INDEX.md+README链接；v0.528.0（versionCode 529）已发布：workflow run `51194880266` 成功；latest manifest 0.528.0（code 529，size 11952310，sha256 13da45b8…）；bump。
## 2026-12-23 · 第 418 轮（第 531 轮）— 终端 ESC M reverse index（v0.529.0）

### 本轮完成

- terminalPlainText非CSI ESC条件加M：row<=scrollTop→scrollRegionDown(1);row=top；否则row--；列不变。新增escReverseIndexMovesUpOrScrollsDownAtTopMargin 2断言 total130→131：ab ESC M X→  X；abc\nxyz ESC M X→abcX\nxyz。装含改动debug ui-smoke16 PASS；131单测/assemble/lint；未真机ANSI。更新TERMINAL-ESC-INDEX/README/CHANGELOG；v0.529.0（versionCode 530）已发布：workflow run `51196776603` 成功；latest manifest 0.529.0（code 530，size 11952310，sha256 51f251a6…）；bump。
## 2026-12-23 · 第 419 轮（第 532 轮）— ODS 类型化回退布尔/百分比（v0.530.0）

### 本轮完成

- ODS cellFallback记录valueType；boolean-value true/false→TRUE/FALSE；value-type percentage数值→BigDecimal*100 setScale6 HALF_UP stripZeros→25.5%/100%/0%；新增formatOdsPercentageFallback及测试formatsOdsPercentageFallbackWithoutLosingWholePercents 4断言 total131→132。
- 手工ODS Typed一行无text:p boolean true/false percentage0.255 float1.5→install含改动debug右栏dump TRUE | FALSE | 25.5% | 1.5；截图ods-typed-fallback-1080.png；删probe重启OK；132单测/assemble/lint；ui-smoke16 PASS。新增ODS-TYPED-FALLBACK.md+README链接；v0.530.0（versionCode 531）已发布：workflow run `51198936267` 成功；latest manifest 0.530.0（code 531，size 11952306，sha256 9b4ca6aa…）；bump。
## 2026-12-23 · 第 420 轮（第 533 轮）— 终端 ESC c RIS 全重置（v0.531.0）

### 本轮完成

- terminalPlainText ESC c：清rows→单个空行，row/col/saved=0，alt=false+savedMainRows.clear+savedMain*复位，scrollTop0/scrollBottomnull/autoWraptrue。新增escFullResetClearsTextModesAndAlternateScreen3断言 total132→133：abc\nxyz ESCc X→X；abcde ESC[?7l ESCc ABCDEF width5→ABCDE\nF；main alt ALT ESCc X→X。
- 模拟器uiautomator反复Timeout connecting，logcat SystemUI ANR/高负载→adb reboot、重设reverse/anim scale、等稳定并临时disable非必要Google包后恢复，最终装含改动debug ui-smoke16 PASS；133单测/assemble/lint。新增TERMINAL-RIS.md+README链接；v0.531.0（versionCode 532）已发布：workflow run `51206242410` 成功；latest manifest 0.531.0（code 532，size 11952306，sha256 208bafdc…）；bump。
## 2026-12-23 · 第 421 轮（第 534 轮）— ui-smoke UiAutomation 瞬态重试（v0.532.0）

### 本轮完成

- tools/ui-smoke.mjs新增sleepSync；dump()改为最多3次尝试：首错未设DSH_SMOKE_NO_UIAUTO_HEAL=1则adb shell am force-stop com.android.systemui并同步等12s；第二错等2.4s；三错再throw。正常路径无额外等待/16断言不变。
- node --check exit0；稳定模拟器运行ui-smoke→16 PASS行/exit0；133单测/assemble/lint本轮未变更。未故意模拟失败验证heal分支。新增UI-SMOKE-RETRY.md+README链接；v0.532.0（versionCode 533）已发布：workflow run `51207763558` 成功；latest manifest 0.532.0（code 533，size 11952310，sha256 ef76a92e…）；bump。
## 2026-12-23 · 第 422 轮（第 535 轮）— DOCX 图片替代文字预览（v0.533.0）

### 本轮完成

- DOCX主parser新增documentImageDescriptions；START docPr取descr空白回退title；正文/超链接后追加——图片说明——逐行，后接原批注/页眉/脚注。
- Pillow24x24 PNG+python-docx add_picture docPr.set descr Example image description→install含改动debug右栏dump Image below./After image./——图片说明——Example image description；截图docx-image-descriptions-1080.png；删probe/临时png重启OK；ui-smoke16 PASS；133单测/assemble/lint。新增DOCX-IMAGE-DESCRIPTIONS.md+README链接；v0.533.0（versionCode 534）已发布：workflow run `51209766825` 成功；latest manifest 0.533.0（code 534，size 11952310，sha256 e4c443a5…）；bump。
## 2026-12-23 · 第 423 轮（第 536 轮）— PPTX 图片替代文字预览（v0.534.0）

### 本轮完成

- PPTX slide parser新增slideImageDescriptions/pictureDepth；start pic++，depth>0的cNvPr取descr空白回退title，end pic--；正文/超链接后notes前追加——图片说明——每条。Pillow PNG+python-pptx add_picture set descr Example slide image→install含改动debug右栏dump Text+——图片说明——；截图pptx-image-descriptions-1080.png；删probe/临时png重启OK；ui-smoke16 PASS；133单测/assemble/lint。新增PPTX-IMAGE-DESCRIPTIONS.md+README链接；v0.534.0（versionCode 535）已发布：workflow run `51211719752` 成功；latest manifest 0.534.0（code 535，size 11952310，sha256 4c6ac782…）；bump。
## 2026-12-23 · 第 424 轮（第 537 轮）— ODT/ODP 图片替代文字预览（v0.535.0）

### 本轮完成

- ODF非spreadsheet分支新增frameDepth/frameTitle/frameDescription/altText；START frame清状态，frame内title/desc TEXT收集，END保存，END frame desc优先title空回退并加入odfImageDescriptions；超链接后追加——图片说明——。
- 手工最小ODT Image below./After image.+两个frame（desc+title、仅title）→install含改动debug右栏dump正文+两条说明（Example ODF image description、Fallback only title）；截图odt-image-descriptions-1080.png；删probe重启OK；133单测/assemble/lint；ui-smoke16 PASS。新增ODT-IMAGE-DESCRIPTIONS.md+README链接；v0.535.0（versionCode 536）已发布：workflow run `51213485926` 成功；latest manifest 0.535.0（code 536，size 11952306，sha256 d1dbf425…）；bump。
## 2026-12-23 · 第 425 轮（第 538 轮）— 旧式 .xls XML Spreadsheet 2003 预览与 BIFF 回退（v0.536.0）

### 本轮完成

- FilePreviewKind加Xls并把ext xls路由Xls；FilePreviewKindTest.pdfAndDocxHaveDedicatedPreviewKinds加legacy.xls/LEGACY.XLS断言（测试函数总数133）。
- RightSidebarContent Xls分支读bytes：OLE头D0CF11E0→提示旧式二进制不支持；非XML→不是XML Spreadsheet2003；XML解析Worksheet ss:Name、Table/Row/Cell/Data、ss:Index补空列≤64、行「 | 」、每表200非空行；UI head Excel2003 XML。
- 真机手工XML .xls Legacy( Name|Value, Alpha|12, ss:Index3 C3 )+Summary Total|42→右栏dump两表行正确；截图xls-spreadsheetml-preview-1080.png；40字节OLE probe→提示旧式二进制暂不支持无崩溃；删两probe重启OK；133单测/assemble/lint；ui-smoke16 PASS。新增XLS-SPREADSHEETML.md+README链接；v0.536.0（versionCode 537）已发布：workflow run `51215746103` 成功；latest manifest 0.536.0（code 537，size 11952310，sha256 85475003…）；bump。
## 2026-12-23 · 第 426 轮（第 539 轮）— STATUS-LATEST刷新至v0.536（v0.537.0 docs-only）

### 本轮完成

- STATUS标题范围v0.480–v0.536；补DOCX/PPTX/ODT图片说明、ODS typed fallback、旧式.xls XML Spreadsheet2003/OLE回退提示、终端ESC控制与ui-smoke重试概要；README接手入口标v0.536基线/docs-sync；CHANGELOG/PROGRESS。v0.537.0（versionCode 538）已发布：workflow run `51216839256` 成功；latest manifest 0.537.0（code 538，size 11952306，sha256 e5738b0e…）；无app代码，133单测/assemble/lint。
## 2026-12-23 · 第 427 轮（第 540 轮）— 真机终端 ANSI 屏幕验收（v0.538.0 docs/evidence-only）

### 本轮完成

- emulator终端附参考Host cmd，app输入框跑临时PS脚本，[Console]::Write: BEFORE ESCc RISOK→只显示RISOK；NELab ESC E X→下一行X；ANSIPROBEabc ESC[5C XEND→5空格；ESC7ab ESC7 cd ESC8 X→ESC7abXd；INDEXab ESC D X→下一行7空格X；READY。dump与真机截图terminal-ansi-real-device-1080.png一致。
- 输入注意adb% s空格、长命令被输入法截断改a.ps1、ExecutionPolicy Bypass；脚本全删、旧终端标签关闭；重建后ui-smoke16 PASS（Microsoft Windows等）。无app代码；133单测/assemble/lint。新增TERMINAL-REAL-ANSI.md+README链接；v0.538.0（versionCode 539）已发布：workflow run `51218876999` 成功；latest manifest 0.538.0（code 539，size 11952310，sha256 b3dcabb8…）；无app代码，133单测/assemble/lint。
## 2026-12-23 · 第 428 轮（第 541 轮）— 终端 ESC M 顶行 RI 修正+真机复核（v0.539.0）

### 本轮完成

- terminalPlainText ESC M：row<=top且scrollBottom==null&&top==0→rows.add(0,StringBuilder()) row=0保留旧行；有显式滚动区仍scrollRegionDown。单测ab ESC M X→  X\nab、TOP/R0/R1/R2不变。
- 真机脚本（临时m.ps1已删）清屏R0/R1/R2→home→ESC MTOP→CSI5;1H MREADY→dump TOP/R0/R1/R2/MREADY+截图terminal-ansi-reverse-index-1080。误发CSI M曾TOP/R2，经DshTerminalRaw诊断日志确认后纠正并回滚日志(grep0)；关闭旧终端后最终build ui-smoke16 PASS；133单测/assemble/lint。新增TERMINAL-REVERSE-INDEX.md+README链接；v0.539.0（versionCode 540）已发布：workflow run `51221811231` 成功；latest manifest 0.539.0（code 540，size 11952310，sha256 2a7e76c6…）；bump。
## 2026-12-23 · 第 429 轮（第 542 轮）— ODS 图片替代文字预览（v0.540.0）

### 本轮完成

- ODS分支新增odsImageDescriptions/frameDepth/frameTitle/frameDescription/altKind/altText；frame内title/desc收集，TEXT在altKind!=null时只写altText不写cell/link，END frame desc优先title回退；links后追加——图片说明——。
- 手工ODS Drawings A1 text:p Image below.+frame(desc+title)+text:p After frame.→install含改动debug右栏dump工作表Drawings Image below. After frame.+图片说明Example ODS image description（无Fallback title混入）；截图ods-image-descriptions-1080.png；删probe重启OK；133单测/assemble/lint；ui-smoke16 PASS。新增ODS-IMAGE-DESCRIPTIONS.md+README链接；v0.540.0（versionCode 541）已发布：workflow run `51223647817` 成功；latest manifest 0.540.0（code 541，size 11952306，sha256 15e76c55…）；bump。
## 2026-12-23 · 第 430 轮（第 543 轮）— XLSX 内置斜杠日期 m/d/yy(时间)（v0.541.0）

### 本轮完成

- xlsxFormatSerialDateTime monthNamePattern新增精确m/d/yy→M/d/yy、m/d/yy h:mm→M/d/yy日期；内置14/22及同串custom。新增formatsBuiltinSlashDateAndDateTime 2断言 total133→134。
- openpyxl Dates A1 date m/d/yy→自定义numFmtId165、B1 2024-01-01 15:04 m/d/yy h:mm→numFmtId22→install含改动debug右栏dump 1/1/24 | 1/1/24 15:04；截图xlsx-slash-dates-1080.png；删probe重启OK；首次ui-smoke left-sidebar transient失败重跑全16 PASS；134单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.541.0（versionCode 542）已发布：workflow run `51226248462` 成功；latest manifest 0.541.0（code 542，size 11952310，sha256 3626aa12…）；bump。
## 2026-12-23 · 第 431 轮（第 544 轮）— 文件预览复制文本动作（v0.542.0）

### 本轮完成

- WorkspaceFilePreview顶栏新增复制文本按钮（条件!loading/error==null/loadedText非空）；ClipboardManager.setPrimaryClip(ClipData.newPlainText("dsh-file-preview",loadedText))+Toast已复制文件文本；clickable(role=Button)；新增ClipData/ClipboardManager/Context/Toast/Role imports。
- 真机临时copypreviewprobe.txt两行→右栏预览按钮bounds[554,26][683,74]+截图file-preview-copy-text-1080.png；点击618,50后重启→终端输入框PASTE→EditText读回COPY PREVIEW ALPHA\n第二行 content（保留换行）；删probe/重启ui-smoke16 PASS；134单测/assemble/lint。新增FILE-PREVIEW-COPY.md+README链接；v0.542.0（versionCode 543）已发布：workflow run `51228289959` 成功；latest manifest 0.542.0（code 543，size 11952310，sha256 d6b5a5ea…）；bump。
## 2026-12-23 · 第 432 轮（第 545 轮）— XLSX 图片替代文字预览（v0.543.0）

### 本轮完成

- XLSX ZIP新增drawingParts收集xl/drawings/drawing*.xml；逐个XmlPullParser，pic深度内cNvPr取descr空白回退title；坏drawing局部catch；批注后loadedText前追加——图片说明——。
- 真机openpyxl图片到Drawings A3/A1 text → drawing1 default ns cNvPr descr Picture，重写zip改Example XLSX image→install含改动debug右栏dump工作表Drawings Picture below.+——图片说明——Example XLSX image，复制文本按钮仍在；截图xlsx-image-descriptions-1080.png；删probe/临时png重启OK；134单测/assemble/lint；ui-smoke16 PASS。新增XLSX-IMAGE-DESCRIPTIONS.md+README链接；v0.543.0（versionCode 544）已发布：workflow run `51230029989` 成功；latest manifest 0.543.0（code 544，size 11952310，sha256 cbc507c9…）；bump。
## 2026-12-23 · 第 433 轮（第 546 轮）— 离线会话错误态与重试恢复验收（v0.544.0）

### 本轮完成

- remove adb reverse tcp:53999→force-stop重启debug15s→dump加载会话失败：Failed to connect to /127.0.0.1:53999；点此重试矩形[440,512][623,638] clickable=true enabled=true；未崩溃；截图offline-session-error-retry-1080.png。
- ChatScreen history error态点此重试Text clickable新增role=Role.Button（回调/视觉不变）；重建安装后再次离线dump节点clickable true；恢复reverse tap531,575→5s dump OK/错误消失；ui-smoke16 PASS；134单测/assemble/lint。新增OFFLINE-ERROR-RECOVERY.md+README链接；v0.544.0（versionCode 545）已发布：workflow run `51232028309` 成功；latest manifest 0.544.0（code 545，size 11952310，sha256 a24ac201…）；bump。
## 2026-12-23 · 第 434 轮（第 547 轮）— 文件预览错误重试（v0.545.0）

### 本轮完成

- WorkspaceFilePreview error态改居中Column+点此重试Text clickable(role=Button){watchReload+=1}；有效连接时 LaunchedEffect 开头 loading=true/error=null（未连接分支直接error）。
- 真机搜索临时previewretryprobe.txt→Host删文件→点开→error node读取文件失败 DSH workspace-file/not-found JSON，重试[449,1319][632,1445] clickable；截图file-preview-error-retry-1080.png；重建同内容文件点540,1382→4s dump PREVIEW RETRY CONTENT+复制文本，错误消失；删probe重启OK；ui-smoke16 PASS；134单测/assemble/lint。新增FILE-PREVIEW-RETRY.md+README链接；v0.545.0（versionCode 546）已发布：workflow run `51234333755` 成功；latest manifest 0.545.0（code 546，size 11968694，sha256 768627c6…）；bump。
## 2026-12-23 · 第 435 轮（第 548 轮）— 文件预览错误文案友好化（v0.546.0）

### 本轮完成

- 新增FilePreviewErrors.kt describeFilePreviewError：message.replace("\\/","/").lowercase；not-found→文件不存在或已被移动，failed connect/timeout→无法连接DSH请检查连接后重试，workspace-file+permission→没有读取该文件权限，其它原文。RightSidebarContent error Text用error.orEmpty()映射。
- 首次真机仍旧JSON，因为测试用未转义slash，修正normalization并改escaped slash断言；新增FilePreviewErrorsTest 4断言总134→135。
- 真机重复删文件流程：dump读取文件失败：文件不存在或已被移动 bounds[240,1227][840,1280]+重试[449,1266][639? actual1392]；截图file-preview-friendly-error-1080.png；重建文件点540,1329→4s PREVIEW RETRY CONTENT+复制文本；删probe重启ui-smoke16 PASS；135单测/assemble/lint。更新FILE-PREVIEW-RETRY/README/CHANGELOG；v0.546.0（versionCode 547）已发布：workflow run `51236187168` 成功；latest manifest 0.546.0（code 547，size 11968694，sha256 1bcfba70…）；bump。
## 2026-12-23 · 第 436 轮（第 549 轮）— XLSX 简单纯日期自定义格式通用翻译（v0.547.0）

### 本轮完成

- 新增xlsxSimpleDatePattern(code)仅允许 yYmMdD/.-空格，y→y m→M d→d，hasTime=false时通用；m/d/yy h:mm保留精确；之前月名/斜杠结果不变。新增formatsSimpleDateOnlyPatternsThroughTranslatedJavaPattern 4断言 total135→136。
- openpyxl DatePatterns自定义165 d/m/yyyy、166 yyyy/m/d、167 dd.mm.yy、168 dd-mmm-yyyy→install含改动debug右栏dump 1/1/2024 | 2024/1/1 | 01.01.24 | 01-Jan-2024；截图xlsx-date-only-patterns-1080.png；删probe重启OK；ui-smoke16 PASS；136单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.547.0（versionCode 548）已发布：workflow run `51237977455` 成功；latest manifest 0.547.0（code 548，size 11968690，sha256 cd739dfc…）；bump。
## 2026-12-23 · 第 437 轮（第 550 轮）— XLSX 简单日期+时间通用日期部分（v0.548.0）

### 本轮完成

- xlsxFormatSerialDateTime 取Regex h/H/s/S|AM/PM最早index前trim交xlsxSimpleDatePattern；hasTime的日期部分支持d/m/yyyy h:mm等；时间原规则；带引号/标记回退ISO。新增formatsSimpleDateWithTimePatterns 3断言 total136→137。
- openpyxl DateTimes(2024-01-01 15:04:05) custom165 d/m/yyyy h:mm、166 dd.mm.yy hh:mm:ss、167 d/m/yyyy h:mm AM/PM→install含改动debug右栏dump 1/1/2024 15:04 | 01.01.24 15:04:05 | 1/1/2024 3:04 PM；截图xlsx-date-time-patterns-1080.png；删probe重启OK；ui-smoke16 PASS；137单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.548.0（versionCode 549）已发布：workflow run `51240174466` 成功；latest manifest 0.548.0（code 549，size 11968694，sha256 2adf9e2e…）；bump。
## 2026-12-23 · 第 438 轮（第 551 轮）— 权限 auto 的 Host catalog 能力核对（v0.549.0 docs-only）

### 本轮完成

- 只读保存连接信息（cookie未输出）用curl POST /api/permissionPresets/catalog args{}；HTTP200 ok，options/defaultOptions仅read-only/workspace-write/danger-full-access，defaultPreset workspace-write，无auto。错method/多_request的错误响应也记录。
- 对照参考client源码AUTO_REVIEW_PRESET有EXP/risk confirm，但需Host catalog提供；当前Host此配置不提供，故不硬加按钮、不调用/permission auto；不改app/settings；137单测不变。临时rpc文件删除。新增PERMISSION-AUTO-CAPABILITY.md+README链接、STATUS gap-settings注明；v0.549.0（versionCode 550）已发布：workflow run `51241399469` 成功；latest manifest 0.549.0（code 550，size 11968694，sha256 50c4418c…）；docs-only，137单测/assemble/lint。
## 2026-12-23 · 第 439 轮（第 552 轮）— 会话连接错误文案友好化（v0.550.0）

### 本轮完成

- ChatScreen import describeFilePreviewError；historyError Text改加载会话失败：${describeFilePreviewError(ui.historyError.orEmpty())}，不匹配错误原样；连接失败映射为无法连接 DSH，请检查连接后重试。
- remove adb reverse→install/重启15s→dump友好错误[116,410][947,468]+点此重试[440,454][623,580] clickable true enabled；截图offline-session-error-friendly-1080.png；恢复reverse tap531,517→5s TEXT=OK错误消失；ui-smoke16 PASS；137单测/assemble/lint。更新OFFLINE-ERROR-RECOVERY/README/CHANGELOG；v0.550.0（versionCode 551）已发布：workflow run `51243471767` 成功；latest manifest 0.550.0（code 551，size 11968690，sha256 32f37080…）；bump。
## 2026-12-23 · 第 440 轮（第 553 轮）— 文件列表错误重试（v0.551.0）

### 本轮完成

- WorkspaceSidebarContent列表error态改居中Column：加载文件失败：describeFilePreviewError(error.orEmpty())+点此重试Text clickable(role=Button){refreshKey+=1}；头部刷新不变。
- 真机Host建retrydirprobe/inside.txt→右栏搜索进入→Host删目录→tap刷新948,150→dump加载文件失败：文件不存在或已被移动[240,1231][840,1284]+点此重试[449,1270][632,1396] clickable+截图file-list-error-retry-1080.png；重建目录点540,1333→3s inside.txt回来；删目录重启OK；ui-smoke16 PASS；137单测/assemble/lint。新增FILE-LIST-RETRY.md+README链接；v0.551.0（versionCode 552）已发布：workflow run `51245627131` 成功；latest manifest 0.551.0（code 552，size 11968690，sha256 350e7c19…）；bump。
## 2026-12-23 · 第 441 轮（第 554 轮）— 搜索错误重试+离线无效重试守卫（v0.552.0）

### 本轮完成

- 搜索错误分支改Column：搜索失败：describeFilePreviewError(searchError.orEmpty())+有效连接时点此重试Role.Button{refreshKey+=1}；列表、搜索、预览的retry均新增if(connection!=null && !scopeId.isNullOrBlank())守卫，未连接仅说明。
- 真机离线remove reverse重启15s：右栏文件→加载文件失败：未连接 DSH[324,1274][756,1327]无重试；搜索retry→搜索失败：未连接 DSH[359,915][721,968]无重试。恢复reverse重启ui-smoke首次多项时序失败重跑16 PASS；137单测/assemble/lint。未取得connected搜索RPC失败/恢复真机路径。更新FILE-LIST-RETRY/README/CHANGELOG；v0.552.0（versionCode 553）已发布：workflow run `51248641524` 成功；latest manifest 0.552.0（code 553，size 11968690，sha256 b294f455…）；bump。
## 2026-12-23 · 第 442 轮（第 555 轮）— STATUS-LATEST刷新至v0.552（v0.553.0 docs-only）

### 本轮完成

- STATUS标题范围v0.480–v0.552；补文件预览体验(复制文本/错误文案/有效连接重试守卫)、终端实屏ANSI(v0.538–539)、权限auto能力v0.549；修复历史literal `n与重复bullet；README接手入口标v0.552基线/v0.553 docs-sync；CHANGELOG/PROGRESS。v0.553.0（versionCode 554）已发布：workflow run `51249722591` 成功；latest manifest 0.553.0（code 554，size 11968694，sha256 844dc7f7…）；无app代码，137单测/assemble/lint。
## 2026-12-23 · 第 443 轮（第 556 轮）— 网络/鉴权错误文案扩展（v0.554.0）

### 本轮完成

- FilePreviewErrors helper新增HTTP401/unauthorized/invalid token→连接凭证无效或已过期，请重新连接 DSH；Unable resolve host/connection refused/network unreachable→无法连接DSH，请检查连接后重试；原not-found/permission保留。
- ChatScreen connectionStatusText Failed和ConnectionDialog error都经helper；FilePreviewErrorsTest同函数加3断言，测试函数数137不变。
- 真机离线回归dump友好文本[116,410][947,468]+点此重试[440,454][623,580]；恢复reverse tap531,517→5s OK；ui-smoke16 PASS；137单测/assemble/lint。新增CONNECTION-ERROR-MESSAGES.md+README链接；v0.554.0（versionCode 555）已发布：workflow run `51251323883` 成功；latest manifest 0.554.0（code 555，size 11968694，sha256 6007ffb7…）；bump。
## 2026-12-23 · 第 444 轮（第 557 轮）— XLSX 带颜色/区域标记的日期、完整月名/周几（v0.555.0）

### 本轮完成

- xlsxSimpleDatePattern strip所有[...]再trim，允许逗号；d-run3→EEE、4+→EEEE（修复Too many pattern letters:d），1/2仍d/dd；m→M保留位数、y保留。新增formatsColorAndLocaleBracketedDatePatterns4断言 total137→138。
- openpyxl LocalizedDates custom165 [Red]d/m/yyyy、166 [Red]d/m/yyyy h:mm、167 [$-409]mmmm d, yyyy、168 [$-409]ddd, mmm d, yyyy→install含改动debug右栏dump 1/1/2024 | 1/1/2024 15:04 | January 1, 2024 | Mon, Jan 1, 2024；截图xlsx-localized-date-patterns-1080.png；删probe重启OK；ui-smoke16 PASS；138单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.555.0（versionCode 556）已发布：workflow run `51253096142` 成功；latest manifest 0.555.0（code 556，size 11968690，sha256 b2d43255…）；bump。
## 2026-12-23 · 第 445 轮（第 558 轮）— XLSX 日期格式双引号字面量（v0.556.0）

### 本轮完成

- xlsxSimpleDatePattern重写循环解析双引号字面量→Java单引号（内部单引号双写），未闭合/未知字符/无token回null；ymd转换、ddd→EEE同前。新增formatsQuotedDateLiteralsIncludingCjkAndLetters 4断言 total138→139。
- openpyxl QuotedDates custom165 yyyy"年"m"月"d"日"、166 "日期："yyyy-mm-dd、167 "Day "dd、168 yyyy"年"m"月"d"日" h:mm→install含改动debug右栏dump 2024年1月1日 | 日期：2024-01-01 | Day 01 | 2024年1月1日 15:04；截图xlsx-quoted-date-patterns-1080.png；删probe重启OK；ui-smoke16 PASS；139单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.556.0（versionCode 557）已发布：workflow run `51255023932` 成功；latest manifest 0.556.0（code 557，size 11968690，sha256 2adf6305…）；bump。
## 2026-12-23 · 第 446 轮（第 559 轮）— XLSX 反斜杠/填充字面量与时间标记扫描（v0.557.0）

### 本轮完成

- xlsxSimpleDatePattern支持\x literal、_x/*x跳过；新增appendXlsxDateLiteral统一单引号双写；新增xlsxTimeMarkerIndex跳过引号/转义/方括号定位时间标记，时间字面量中s不再误判。
- 新增formatsEscapedDateLiteralsAndIgnoresQuotedTimeLetters 3断言 total139→140。真机openpyxl EscapedDates三格custom165 yyyy\\-mm\\-dd、166 yyyy-mm-dd_(、167 "Date's "yyyy-mm-dd h:mm→dump 2024-01-01 | 2024-01-01 | Date's 2024-01-01 15:04+截图xlsx-escaped-date-literals-1080；删probe重启ui-smoke16 PASS；140单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.557.0（versionCode 558）已发布：workflow run `51256923342` 成功；latest manifest 0.557.0（code 558，size 11968690，sha256 f520b457…）；bump。
## 2026-12-23 · 第 447 轮（第 560 轮）— 大文本预览部分复制文案透明化（v0.558.0）

### 本轮完成

- WorkspaceFilePreview复制按钮/Toast按eof区分：eof true复制文本/已复制文件文本；eof false复制已加载/已复制已加载文本（还有更多未加载）。真机250行临时bigcopypreviewprobe首屏200行，dump按钮文本复制已加载+截图file-preview-copy-partial-1080.png；删probe重启；ui-smoke中间多次断言时序失败（read-image、left/right等），force-stop SystemUI等20s后最终16 PASS；140单测/assemble/lint。未在250行用例重复粘贴clipboard验证。更新FILE-PREVIEW-COPY/README/CHANGELOG；v0.558.0（versionCode 559）已发布：workflow run `51263904375` 成功；latest manifest 0.558.0（code 559，size 11968694，sha256 a293095a…）；bump。
## 2026-12-23 · 第 448 轮（第 561 轮）— ui-smoke restartReady 击稳（v0.559.0）

### 本轮完成

- tools/ui-smoke.mjs restart() force-stop后sleepSync500再am start -W；restartReady首次OK20s后sleep500+第二次OK10s+sleep1500（原1200），避免快速重启旧task/首帧未稳吞tap；dump自愈和16断言/坐标不变。
- node --check exit0；稳定模拟器运行完整ui-smoke→16 PASS行/exit0；140单测/assemble/lint无app代码变化。更新UI-SMOKE-RETRY/README/CHANGELOG；v0.559.0（versionCode 560）已发布：workflow run `51266260660` 成功；latest manifest 0.559.0（code 560，size 11968690，sha256 a33381e8…）；bump。
## 2026-12-23 · 第 449 轮（第 562 轮）— 连续两次ui-smoke通过验证记录（v0.560.0 docs-only）

### 本轮完成

- v0.559.0 restartReady击稳构建上不改代码/不重启SystemUI连续运行两次node tools\ui-smoke.mjs，均16 PASS行/exit0（第一次v0.559轮，本轮第二次完整通过）；记录在UI-SMOKE-RETRY.md。无app代码，140单测/assemble/lint。README/CHANGELOG；v0.560.0（versionCode 561）已发布：workflow run `51268500563` 成功；latest manifest 0.560.0（code 561，size 11968690，sha256 99c4951e…）；docs-only，140单测/assemble/lint。
## 2026-12-23 · 第 450 轮（第 563 轮）— XLSX 时间格式字面量/中文时分秒（v0.561.0）

### 本轮完成

- 新增xlsxSimpleTimePattern：时间片段含双引号或反斜杠literal时解析h/H/hh、m/M、s/S、AM/PM、literal/转义/_*/分隔符；未识别/未闭合回退既有简单时间。hasDate=false纯时间带前缀literal改取完整code，避免丢前缀。
- 新增formatsTimePatternLiteralsAndHourTokens 4断言 total140→141。真机openpyxl TimeLiterals四格→dump 时间 15:04 | 15时04分05秒 | 15:04 hours | 3 o'clock 04 PM+截图xlsx-time-pattern-literals-1080；删probe重启ui-smoke16 PASS；141单测/assemble/lint。更新XLSX-DATE-FORMATTING/README/CHANGELOG；v0.561.0（versionCode 562）已发布：workflow run `51271757217` 成功；latest manifest 0.561.0（code 562，size 11968694，sha256 3b2b3f76…）；bump。
## 2026-12-23 · 第 451 轮（第 564 轮）— 权限预设按Host catalog显示+auto确认UI（v0.562.0）

### 本轮完成

- DshApiClient.permissionPresetValues()读permissionPresets/catalog options.value；ChatScreen permissionChoices默认三项，会话列表fetch后catalog映射distinct，失败保留并日志；PermissionMenu接modes。
- PermissionMode.AutoReview(自动审查)映射auto；新增AutoReviewConfirmDialog(参考实验风险文案/checkbox/启用自动审查未勾选禁用)；menu auto EXP小字/专用确认；图标复用fullAccessMedium。
- ChatUiStateTest同函数加auto toWire/fromWire等断言总141。真机logcat catalog ok read-only,workspace-write,danger-full-access visible3项；权限菜单dump仅3项无auto/EXP，截图permission-catalog-gated-three-1080；ui-smoke16 PASS；141单测/assemble/lint。auto显示/确认/permission auto成功未真机验（Host不提供auto）。新增PERMISSION-AUTO-GATED.md+README链接；v0.562.0（versionCode 563）已发布：workflow run `51274570517` 成功；latest manifest 0.562.0（code 563，size 11968690，sha256 705c472a…）；bump。
## 2026-12-23 · 第 452 轮（第 565 轮）— auto专用图标+临时强制菜单真机UI/失败回滚验收（v0.563.0）

### 本轮完成

- DshPermissionIcons.autoReviewMedium按参考AutoReviewArtwork移16x16 1.3stroke；permissionIconFor AutoReview改此图标（regular变体仍未移植）。
- 只在测试机临时permissionChoices=PermissionMode.entries构建debug（未提交）：四菜单+EXP截图permission-auto-menu-forced-debug-1080；点auto→确认对话框完整参考文案+未勾选确认仍停留(disabled true via dialog_still)+勾选✓，截图unacked/checked-forced-debug；确认→Host unknown preset "auto"(available3)命令失败→dump访问模式工作区内修改回滚。已还原真实catalog过滤并重新构建安装。
- 最终build141单测/assemble/lint；ui-smoke第一次settings/automation时序失败重跑16 PASS。新增强制debug截图3；更新PERMISSION-AUTO-GATED/README/CHANGELOG；v0.563.0（versionCode 564）已发布：workflow run `51278982439` 成功；latest manifest 0.563.0（code 564，size 11968694，sha256 5a944d4b…）；bump。
## 2026-12-23 · 第 453 轮（第 566 轮）— 权限auto的Host配置只读核对（v0.564.0 docs-only）

### 本轮完成

- 只读隔离参考Host profile cordis.patch.yml：dsh-permission-presets config.presets仅read-only(sandbox read-only/approval ask)、workspace-write(workspace-write/ask)、danger-full-access(danger-full-access/never)，defaultPreset workspace-write，无auto。和v0.549 RPC catalog3项/v0.562日志visible3一一对应，确认非app漏显。未改Host/未猜schema/未读credentials。无app代码，141单测/assemble/lint；README/CHANGELOG；v0.564.0（versionCode 565）已发布：workflow run `51280163634` 成功；latest manifest 0.564.0（code 565，size 11968694，sha256 1e98b28d…）；docs-only，141单测/assemble/lint。
## 2026-12-23 · 第 454 轮（第 567 轮）— 真auto端到端成功验收并恢复Host基线（v0.565.0 docs-only）

### 本轮完成

- 只读asar清单/auto-review README确认实验bundle默认关闭、需插件页启用。用App插件页点右侧动作启用@deepseek-ai/dsh-experimental-auto-review：bundle29 enabled3 installed0，显示已启用可选；未编辑Host文件。
- 重启App日志permissionPresets/catalog ok read-only,workspace-write,danger-full-access,auto visible4；真实菜单4项+EXP截图permission-auto-real-menu-1080；点auto→真实风险Dialog(real-confirm)→勾选确认→logcat commands/execute ok /permission auto kind success text preset auto→projection AutoReview→UI访问模式自动审查；截图real-enabled/real-selected。
- 菜单切回工作区内修改→logcat success+projection WorkspaceWrite→UI确认；App插件页禁用bundle→snackbar已禁用applied/bundle enabled2→状态未启用可选；重启log catalog回3项/projection workspace-write/ui-smoke16 PASS。无app代码，141单测/assemble/lint。更新PERMISSION-AUTO-GATED/README/CHANGELOG；v0.565.0（versionCode 566）已发布：workflow run `51283014363` 成功；latest manifest 0.565.0（code 566，size 11968690，sha256 ff6bd984…）；docs-only，141单测/assemble/lint。未在auto下跑工具，未验review allow/deny/token。
## 2026-12-23 · 第 455 轮（第 568 轮）— 权限菜单打开时刷新Host catalog（v0.566.0）

### 本轮完成

- ChatScreen加LaunchedEffect(ui.permissionMenuOpen,connection)：菜单打开且connection非空时重新DshApiClient.permissionPresetValues；成功映射distinct更新permissionChoices，失败保留旧列表并日志；不常驻监听catalog-changed。
- 真机不重启进程：初始重启日志catalog3；插件页启用auto bundle(enabled2→3)后返回聊天打开菜单→log refresh on open含auto visible4→dump四项+EXP；插件页禁用applied/enabled2后返回聊天打开菜单→log refresh on open3→dump3项无auto。恢复后重启ui-smoke16 PASS；141单测/assemble/lint。更新PERMISSION-AUTO-GATED/README/CHANGELOG；v0.566.0（versionCode 567）已发布：workflow run `51285673296` 成功；latest manifest 0.566.0（code 567，size 11968690，sha256 83231cf2…）；bump。
## 2026-12-23 · 第 456 轮（第 569 轮）— 权限菜单 regular(1px)图标保真（v0.567.0）

### 本轮完成

- 参考PermissionSelect menu用Regular/trigger用Medium；DshPermissionIcons新增readOnly/workspaceWrite/fullAccess/autoReview四个regular（路径同参考，stroke1由artwork.ts常数确认）；medium保留1.3。ChatScreen permissionIconFor新增regular参数，PermissionMenu传regular=true，PermissionTrigger保持medium。
- 真机baseline3项（Host auto bundle禁用）安装build→打开权限菜单dump3项正常+read_image截图permission-menu-regular-icons-1080确认图标绘制；重启ui-smoke16 PASS；141单测/assemble/lint。auto regular仅编译未真机显示。更新PERMISSION-AUTO-GATED/README/CHANGELOG；v0.567.0（versionCode 568）已发布：workflow run `51288466252` 成功；latest manifest 0.567.0（code 568，size 11968694，sha256 1d050d6e…）；bump。
## 2026-12-23 · 第 457 轮（第 570 轮）— Auto review 拒绝的结构化本地化（v0.568.0）

### 本轮完成

- 参考tool.ts确认durable tool/result error在record.data.error {name:AutoReviewDeniedError,code:AUTO_REVIEW_DENIED,reason?}，非message.error。ToolCallDetail新增autoReviewDenied/autoReviewReason；DshHistoryMapper用isAutoReviewDenied(name,code)并as?String reason；ChatScreen normalizeAutoReviewReason（trim、CR/LF/U+2028/U+2029→space、空白回退）和autoReviewDenialOutput中文文案；toolDetailsAsText与ToolCallDetailCard替换失败徽标/结果标签/输出，普通isError保持。
- 新增AutoReviewDenialTest 2测试函数（总141→143）。首版JSON记录测试因Android org.json JVM stub失败，改纯helper+synthetic ToolCallDetail测试无依赖。143单测/assemble/lint通过。
- Harness重启后emulator-5556消失，重启pocket AVD -port5556 -no-snapshot-save并恢复adb reverse、安装debug→ui-smoke16 PASS。Host auto bundle仍禁用；未制造真实denial记录/截图；PTC inner拒绝未映射。新增AUTO-REVIEW-DENIAL.md+README链接；v0.568.0（versionCode 569）已发布：workflow run `51291654439` 成功；latest manifest 0.568.0（code 569，size 11968694，sha256 5f138244…）；bump。
## 2026-12-23 · 第 458 轮（第 571 轮）— PTC inner tool/ptc-dispatch 详情/拒绝映射（v0.569.0）

### 本轮完成

- 参考tool.ts childResult确认tool/ptc-dispatch字段subCallId/parentCallId/name/arguments/content/isError/error/meta。DshHistoryMapper新增分支：subCallId/name非空登记到当前turn tools map，arguments String或toString，contentText/contentImages，isError+data.error经isAutoReviewDenied/reason as?String，从而inner拒绝在详情本地化。不处理dispatch-start/无父子树/扁平。
- 无新增测试总143；143单测/assemble/lint；安装debug重启ui-smoke16 PASS。参考会话扫描ptc-dispatch0条，未重新启用Host auto-review，inner结果/拒绝未真机触发。更新AUTO-REVIEW-DENIAL/README/CHANGELOG；v0.569.0（versionCode 570）已发布：workflow run `51293931098` 成功；latest manifest 0.569.0（code 570，size 11968694，sha256 bf3b3b05…）；bump。
## 2026-12-23 · 第 459 轮（第 572 轮）— 修复默认权限菜单fallback误含auto（v0.570.0）

### 本轮完成

- 复查enum扩展：permissionChoices初值PermissionMode.entries.toList()含AutoReview，首次catalog前/失败fallback错误泄露auto。ChatUiState新增defaultPermissionModes明确三内置项；ChatScreen初始值改它；只有Host catalog成功返回且含auto才加入。
- mapsPermissionModes测试函数加defaultPermissionModes三内置断言，函数数143不变。143单测/assemble/lint；安装重启ui-smoke16 PASS。当前Host auto禁用3项，projection workspace-write。更新PERMISSION-AUTO-GATED/README/CHANGELOG；v0.570.0（versionCode 571）已发布：workflow run `51295947944` 成功；latest manifest 0.570.0（code 571，size 11968690，sha256 8abc4b9b…）；bump。
## 2026-12-23 · 第 460 轮（第 573 轮）— 聊天页交互控件补 Button 语义（v0.571.0）

### 本轮完成

- ChatScreen 7个.clickable(onClick=onClick)统一改clickable(role=Role.Button,onClick=onClick)：HeroSelect/HeaderAction/SidebarOpener/PermissionTrigger/ModelTrigger/MoreMenuRow/AccountMenuRow；ToolCallDetailCard展开/收起补Role.Button；行为/坐标/视觉不变。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS；dump确认访问模式/右侧边栏content-desc父节点clickable=true（bounds…），uiautomator未暴露Role枚举，未TalkBack验证。新增CHAT-BUTTON-SEMANTICS.md+README链接；v0.571.0（versionCode 572）已发布：workflow run `51298017028` 成功；latest manifest 0.571.0（code 572，size 11968694，sha256 ef511d9d…）；bump。
## 2026-12-23 · 第 461 轮（第 574 轮）— 右侧边栏全部clickable补角色语义（v0.572.0）

### 本轮完成

- RightSidebarContent所有22个非import clickable都有role：终端状态筛选/文件预览标签Role.Tab；其余包含MoreToolsRow/WorkspaceFileIcon/WorkspaceEntryRow/RightTopButton/RightToolCard、文件tab关闭新建/路径面包屑/搜索清空/返回/关闭tab/加载更多/终端tab关闭新建/TerminalKeyButton/终端发送等Role.Button。仅语义不改行为坐标视觉。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS。uiautomator不暴露Role，未TalkBack。新增RIGHT-SIDEBAR-SEMANTICS.md+README链接；v0.572.0（versionCode 573）已发布：workflow run `51300103029` 成功；latest manifest 0.572.0（code 573，size 11968694，sha256 2fdb7e60…）；bump。
## 2026-12-23 · 第 462 轮（第 575 轮）— 设置页主要操作补 Button 语义（v0.573.0）

### 本轮完成

- SettingsContent 33个clickable中28个带Role.Button，新增覆盖配置打开关闭、账号/ZIP导入确认取消切换、字体加减、ActionPreferenceRow、模型添加关闭确认、提供商移除取消保存、模型展开添加删除、高级区展开配置、AddProviderButton、连接地址复制、Agent预设协助/选择/页脚等；4个遮罩close +1个无动作装饰.clickable{}刻意无role。仅语义不改行为。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS。uiautomator不暴露Role，未TalkBack。新增SETTINGS-BUTTON-SEMANTICS.md+README链接；v0.573.0（versionCode 574）已发布：workflow run `51302231188` 成功；latest manifest 0.573.0（code 574，size 11968694，sha256 11dccbce…）；bump。
## 2026-12-23 · 第 463 轮（第 576 轮）— 左侧抽屉交互控件补Button语义（v0.574.0）

### 本轮完成

- SidebarDrawer 26个非import clickable中25个补Role.Button：清空筛选/搜索、重命名归档删除添加工作区取消确认、新会话/关闭/导航/header icon、工作区切换/归档展开、WorkspaceRow与菜单、SessionRow与菜单、BottomMoreRow等；仅抽屉背景swallowInteraction无role。首次编译缺Role import已补。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS；uiautomator不暴露Role，未TalkBack。新增SIDEBAR-DRAWER-SEMANTICS.md+README链接；v0.574.0（versionCode 575）已发布：workflow run `51304209292` 成功；latest manifest 0.574.0（code 575，size 11968694，sha256 0c38e381…）；bump。
## 2026-12-23 · 第 464 轮（第 577 轮）— 自动化任务页补角色语义（v0.575.0）

### 本轮完成

- AutomationContent全部22个非import clickable：filter标签1个Role.Tab；其余21个Role.Button覆盖新建/任务卡/推荐卡/任务操作与菜单/跳转会话/历史加载更多关闭/新建编辑取消保存/频率时区等。新增Role import。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS（automation断言）。uiautomator不暴露Role，未TalkBack。新增AUTOMATION-SEMANTICS.md+README链接；v0.575.0（versionCode 576）已发布：workflow run `51306216894` 成功；latest manifest 0.575.0（code 576，size 11968690，sha256 dcd61d90…）；bump。
## 2026-12-23 · 第 465 轮（第 578 轮）— 插件页全部clickable补Button语义（v0.576.0）

### 本轮完成

- PluginsContent所有18个非import clickable改成Role.Button，新增Role import：帮助关闭/加载更多/移除取消确认/安装取消安装/包启用停用与saveExact开关/顶栏帮助刷新添加/卸载/toggle/示例更多等；仅语义不改行为。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS（plugins断言）。uiautomator不暴露Role，未TalkBack。新增PLUGINS-SEMANTICS.md+README链接；v0.576.0（versionCode 577）已发布：workflow run `51308064114` 成功；latest manifest 0.576.0（code 577，size 11968694，sha256 05ad5279…）；bump。
## 2026-12-23 · 第 466 轮（第 579 轮）— 轨迹页 clickable 补 Button 语义（v0.577.0）

### 本轮完成

- TrajectoryContent全部4个非import clickable改Role.Button；新增Role import：toolsOnly筛选、轨迹行onClick、复制detail、关闭detail；仅语义不改行为。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS（轨迹/详情断言）。uiautomator不暴露Role，未TalkBack。新增TRAJECTORY-SEMANTICS.md+README链接；v0.577.0（versionCode 578）已发布：workflow run `51309818258` 成功；latest manifest 0.577.0（code 578，size 11968690，sha256 40f93971…）；bump。
## 2026-12-23 · 第 467 轮（第 580 轮）— ChatScreen余下操作补Button语义（v0.578.0）

### 本轮完成

- ChatScreen原37行非import clickable仅9带role，本轮给28个真正操作补Role.Button。最终35/37带role；保留2个弹层scrim无role（1366 scrimInteraction、1493弹层菜单遮罩）。覆盖加载更早/附件菜单/打开右侧栏/@插入/消息复制/发送/附件/待发移除/slash和@候选/GoalAction/编辑目标与清目标Dialog/ConnectionDialog/ProcessSummary展开/分支/详情复制关闭/添加工作区取消确认等。
- 143单测/assemble/lint；安装debug重启ui-smoke16 PASS；uiautomator不暴露Role未TalkBack。更新CHAT-BUTTON-SEMANTICS/README/CHANGELOG；v0.578.0（versionCode 579）已发布：workflow run `51311651641` 成功；latest manifest 0.578.0（code 579，size 11968694，sha256 26e812db…）；bump。
## 2026-12-23 · 第 468 轮（第 581 轮）— Clickable role源码审计守卫（v0.579.0）

### 本轮完成

- 新增tools/clickable-roles-audit.mjs：扫ui/**/*.kt所有.clickable（非import）看6行窗口是否Role.；明确允许8个scrim/noop（Chat2 scrim、Sidebar swallow、Settings4遮罩close+1.noop）。实际输出CLICKABLE-ROLES total=166 withRole=158 intentional=8 PASSED exit0。
- 加入.github/workflows/release.yml在tag check后/JDK前运行node audit；本次tag发布CI验证该步骤。无app代码/UI行为变化；143单测/assemble/lint。更新CLICKABLE-ROLES-AUDIT/README/CHANGELOG；v0.579.0（versionCode 580）已发布：workflow run `51312742771` 成功，新增 `Audit clickable role semantics` 步骤 conclusion=success（Build/test/sign、Publish 均 success）；latest manifest 0.579.0（code 580，size 11968694，sha256 c612cd9b…）；bump。
## 2026-12-23 · 第 469 轮（第 582 轮）— Role审计扩到 selectable/toggleable/combinedClickable（v0.580.0）

### 本轮完成

- tools/clickable-roles-audit.mjs regex扩为clickable|selectable|toggleable|combinedClickable，输出ROLE-AUDIT；实跑total176 withRole168 intentional8 PASSED exit0（新增10个手势全部有Role：7 selectable+3 toggleable）。workflow step改名Audit interactive role semantics；无新增违规，8允许项同前。
- 纯工具/CI/文档，无app代码；143单测/assemble/lint。更新CLICKABLE-ROLES-AUDIT/README/CHANGELOG；v0.580.0（versionCode 581）已发布：workflow run `51314097048` 成功；新步骤 `Audit interactive role semantics => success`，Build/test/sign与Publish均success；latest manifest 0.580.0（code 581，size 11968690，sha256 c7f0aafa…）；bump。
## 2026-12-23 · 第 470 轮（第 583 轮）— STATUS/README文档同步（v0.581.0 docs-only）

### 本轮完成

- STATUS范围改v0.480–v0.580；新增无障碍角色与ROLE-AUDIT守卫摘要（各屏clickable/Role数、176 total/168 withRole/8 intentional、release.yml step success、未TalkBack）；README测试数48→143。v0.581.0（versionCode 582）已发布：workflow run `51315228159` 成功；latest manifest 0.581.0（code 582，size 11968694，sha256 42bfe74b…）；docs-only，143单测/assemble/lint。
## 2026-12-23 · 第 471 轮（第 584 轮）— 真实JVM org.json补structured denial/PTC mapper单测（v0.582.0）

### 本轮完成

- app build.gradle.kts testImplementation("org.json:json:20231013")（仅JVM测试，不进APK）；AutoReviewDenialTest新增3测试函数总143→146：root tool/result message isError+data.error reason换行/raw不泄漏、错code与number42 reason降级、PTC tool/ptc-dispatch inner args/content/error映射及root/inner顺序。Gradle解析依赖成功，mvn真实JSON无stub异常。
- 仅测试依赖/测试代码；146单测/assemble/lint。Host auto bundle仍禁用，无真实denial/截图。更新AUTO-REVIEW-DENIAL/README/CHANGELOG；v0.582.0（versionCode 583）已发布：workflow run `51316498011` 成功；latest manifest 0.582.0（code 583，size 11968694，sha256 5c14d1d5…）；bump。
## 2026-12-23 · 第 472 轮（第 585 轮）— 插件开关/勾选改toggleable+checked状态（v0.583.0）

### 本轮完成

- PluginsContent新增import selection.toggleable；5处switch/checkbox点击改toggleable：安装dialog enabled/saveExact→value+Role.Checkbox，RealPluginBundleRow bundle.enabled/RealPluginRow info.enabled/示例PluginRow isOn→value+Role.Switch；回调/禁用/视觉保持原逻辑。
- 真机插件页dump出现8个checkable=true节点（bundle2个true，其余false，clickable=true，bounds见文档）；未实际toggle。146单测/assemble/lint；ROLE-AUDIT 176/168/8 PASSED；安装重启ui-smoke16 PASS。更新PLUGINS-SEMANTICS/README/CHANGELOG；v0.583.0（versionCode 584）已发布：workflow run `51318255291` 在 gh watch 初次查询遇到 API unexpected EOF，随后 `gh run view` 确认 status=completed conclusion=success attempt1；latest manifest 0.583.0（code 584，size 11968694，sha256 b5dfc00b…）；bump。
## 2026-12-24 · 第 473 轮（第 586 轮）— 选择/勾选控件补selected/checked状态（v0.584.0）

### 本轮完成

- Automation筛选/RightSidebar终端筛选/文件预览tab改selectable(selected=…,Role.Tab)；Trajectory只看工具改toggleable(value=toolsOnly,Role.Checkbox)；新增selectable/toggleable import。仅状态语义不改行为。
- 真机dump：automation selected=true节点bounds[53,321][217,447]；trajectory checkable=true clickable=true checked=false bounds[42,279][236,405]。146单测/assemble/lint；ROLE-AUDIT PASSED。隔夜Host53999消失导致EOF/smoke失败，重启隔离Host(DSH_HOME ref-home,web --no-open --port53999,pid36988)+force-stop app后ui-smoke16 PASS。新增SELECTED-STATE-SEMANTICS.md+README链接；v0.584.0（versionCode 585）已发布：workflow run `51466127454` 成功；latest manifest 0.584.0（code 585，size 11968694，sha256 f4a32a5c…）；bump。
## 2026-12-24 · 第 474 轮（第 587 轮）— STATUS/README同步到v0.584（v0.585.0 docs-only）

### 本轮完成

- STATUS范围v0.480–v0.584，新增状态语义/JSON测试摘要：v0.582 real org.json mapper +3 tests总146；v0.583 Plugins toggleable真机checkable8；v0.584 Automation/终端/文件tab selectable selected + Trajectory toolsOnly toggleable checkable；ROLE-AUDIT 176/168/8；当前无pointerInput/draggable未审计手势。v0.585.0（versionCode 586）已发布：workflow run `51467107094` 成功；latest manifest 0.585.0（code 586，size 11968690，sha256 6311eb3e…）；docs-only，146单测/assemble/lint。
## 2026-12-24 · 第 475 轮（第 588 轮）— AutoReview拒绝识别补isError gate（v0.586.0）

### 本轮完成

- 参考deriveAutoReviewDenial要求block.isError；修DshHistoryMapper root tool/result与PTC dispatch：isError=message/data.optBoolean并令autoReviewDenied=isError&&isAutoReviewDenied。正常isError=false带同名error不会误判。
- AutoReviewDenialTest新增1真JSON测试requiresIsErrorFlagBeforeLocalizingStructuredDenial总146→147（root/PTC各验证）。147单测/assemble/lint；ROLE-AUDIT PASSED；安装debug重启ui-smoke16 PASS。Host auto bundle仍禁/无真实denial截图。更新AUTO-REVIEW-DENIAL/README/CHANGELOG；v0.586.0（versionCode 587）已发布：workflow run `51468790707` 成功；latest manifest 0.586.0（code 587，size 11968694，sha256 d5fec03a…）；bump。
## 2026-12-24 · 第 476 轮（第 589 轮）— 实切验证selected/checked动态更新（v0.587.0 docs-only）

### 本轮完成

- 真机Host在线：自动化筛选默认selected=true节点[53,321][217,447]（已开启）；点已暂停331,384后selected节点移[249,321][413,437]覆盖已暂停，证动态selected。轨迹页checkbox[42,279][236,387] checked false→点130,340→checked=true，再点恢复false，重启后ui-smoke16 PASS。
- 147单测/assemble/lint不变，ROLE-AUDIT PASS；无app代码。更新SELECTED-STATE-SEMANTICS/README/CHANGELOG；v0.587.0（versionCode 588）已发布：workflow run `51470441839` 成功；latest manifest 0.587.0（code 588，size 11968694，sha256 0485d574…）；docs-only，147单测/assemble/lint。
## 2026-12-24 · 第 477 轮（第 590 轮）— 显式contentDescription拆节点实验与回滚（v0.588.0 docs-only）

### 本轮完成

- 尝试给 Automation/RightSidebar selectable tab 和 Trajectory toggleable 追加semantics{contentDescription=label}；先后尝试selectable→semantics与semantics→selectable两顺序，编译安装dump发现selected=true父desc为空，且新增独立desc View selected=false clickable=false（未合并）。未发布；git checkout回滚3文件dirty0，重编译安装ui-smoke16 PASS。147单测/assemble/lint。记录SELECTED-STATE-SEMANTICS/README/CHANGELOG；v0.588.0（versionCode 589）已发布：workflow run `51472251303` 成功；latest manifest 0.588.0（code 589，size 11968694，sha256 a8d7ae94…）；docs-only，147单测/assemble/lint。
## 2026-12-24 · 第 478 轮（第 591 轮）— 右栏终端筛选selected实切验收（v0.589.0 docs-only）

### 本轮完成

- Host在线重启app→右栏默认selected=true[74,1330][200,1443]覆盖全部1；点已结束0(466,1390)→selected移[388,1330][544,1443]覆盖已结束文本[409,1372][523,1414]；恢复全部点137,1390→force-stop重启ui-smoke16 PASS。147单测/assemble/lint；ROLE-AUDIT PASS；无app代码。文件预览多tab与TalkBack仍未验证。更新SELECTED-STATE-SEMANTICS/README/CHANGELOG；v0.589.0（versionCode 590）已发布：workflow run `51473856903` 成功；latest manifest 0.589.0（code 590，size 11968694，sha256 7a3b4dc0…）；docs-only，147单测/assemble/lint。
## 2026-12-24 · 第 479 轮（第 592 轮）— 文件预览多tab selected实切验收（v0.590.0 docs-only）

### 本轮完成

- Host建tabprobe-a/b；右栏列表滚动t段点A→正文TAB ALPHA，selected=true[16,82][322,192]覆盖A tab；返回文件列表保留tabs，滚到B打开→TAB BETA，selected移[333,82][639,192]覆盖B，A/B两tab都在；点A(130,145)→TAB ALPHA，selected回[16,82][322,192]。
- 清理probe probes_exist=False；重启ui-smoke16 PASS；147单测/assemble/lint；ROLE-AUDIT PASS；无app代码。更新SELECTED-STATE-SEMANTICS/README/CHANGELOG；v0.590.0（versionCode 591）已发布：workflow run `51475994583` 成功；latest manifest 0.590.0（code 591，size 11968690，sha256 a58b22c8…）；docs-only，147单测/assemble/lint。
## 2026-12-24 · 第 480 轮（第 593 轮）— 自动化新建表单频率/时区/目标改RadioButton选中态（v0.591.0）

### 本轮完成

- AutomationContent 4组12项选项从Role.Button clickable改为selectable(selected=…,enabled=!createBusy,Role.RadioButton)：createEvery预设4项+扩展3项、createTimeZone3项、createToCurrent2项。
- 真机新建表单：默认每小时checked=true[162,1248][311,1374]；点daily中心430,1310→checked移[327,1169][536,1295]；时区默认上海true，点东京354,1480→Tokyo true[291,1423][417,1549]；目标新会话true。强制force-stop放弃Dialog未提交；重启ui-smoke16 PASS；147单测/assemble/lint；ROLE-AUDIT PASS。更新AUTOMATION-SEMANTICS/README/CHANGELOG；v0.591.0（versionCode 592）已发布：workflow run `51477540526` 成功；latest manifest 0.591.0（code 592，size 11968690，sha256 071034a4…）；bump。
## 2026-12-24 · 第 481 轮（第 594 轮）— STATUS同步到v0.591（v0.592.0 docs-only）

### 本轮完成

- STATUS范围v0.480–v0.591，新增状态实切/映射修正摘要：v0.586 isError gate+总147测试；v0.587自动筛选selected+轨迹checkbox；v0.588显式contentDesc拆节点实验回滚未发布；v0.589终端filter selected；v0.590文件多tab selected移动；v0.591自动化新建RadioButton checked移动。无app代码，147单测/assemble/lint；README/CHANGELOG；v0.592.0（versionCode 593）已发布：workflow run `51478538664` 成功；latest manifest 0.592.0（code 593，size 11968694，sha256 cb75ea92…）；docs-only，147单测/assemble/lint。
## 2026-12-24 · 第 482 轮（第 595 轮）— TIFF多页计数与仅首屏提示（v0.593.0）

### 本轮完成

- TiffImage.pageCount默认1；parseTiff遍历next IFD链（范围/seen/1000上限）只计目录不解后续像素；RightSidebar TIFF branch捕获pageCount，多页imageMeta追加「共N页（仅显示第1页）」；单页不变。
- TiffCompressionTest新增多页fixture测试（copy IFD block至尾部+patch next pointer）总147→148；真机Pillow 2×1 raw red/green两页TIFF 320B打开显示「320 字节 · 2×1 · 共2页（仅显示第1页）」，截图docs/reference/android-screens/tiff-multipage-note-1080.png sha e83d6b79…；删除probe/临时脚本后重启ui-smoke16 PASS。148单测/assemble/lint；ROLE-AUDIT PASS。新增TIFF-MULTIPAGE.md+README链接；v0.593.0（versionCode 594）已发布：workflow run `51480289450` status=completed conclusion=success attempt1（本机 gh/Invoke-WebRequest 在发布后 TLS handshake EOF，改用 GitHub API web_fetch 复核）；GitHub Release API latest：tag v0.593.0，APK asset size 11968694、digest sha256 36f14bb2f459098011ec6ce80830cf8d8d4d50a7da6e1459486b48c334db223b、update.json asset size1046；相对 v0.592 含app代码；148单测/assemble/lint；release说明versionCode594。仍不实现多页翻页。
## 2026-12-24 · 第 483 轮（第 596 轮）— TIFF IFD环/越界next pointer页数回归测试（v0.594.0）

### 本轮完成

- TiffCompressionTest新增stopsCountingAtCyclicOrOutOfRangeNextDirectory总148→149：next pointer patch自环回8、Int.MAX_VALUE越界→decodeTiffArgb pageCount=1，不挂；越界结果pixels仍same。仅测试/文档，无app代码。149单测/assemble/lint；ROLE-AUDIT PASS；ui-smoke16 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG；v0.594.0（versionCode 595）已发布：workflow run `51481988274` 成功；latest manifest 0.594.0（code 595，size 11968694，sha256 954ce1d1…）；bump。
## 2026-12-24 · 第 484 轮（第 597 轮）— TIFF多页真正可翻页（v0.595.0）

### 本轮完成

- TiffDecoder decodeTiffArgb新增pageIndex默认0：收集directories有界环检测列表，pageCount=size，选第n IFD解码；越界error wrapper null。RightSidebar增 tiffPageIndex/tiffPageCount remember state+LaunchedEffect key include index；多页meta改为共N页·第X/N页；图片下增上一页/第X/N页/下一页Role.Button，边界disabled。
- 新JVM测试decodesRequestedTiffPageAndRejectsOutOfRangeIndex总149→150：合并红RGB页+白灰度页patch next/strip offset；page0红两像素/page1白一像素/pageCount2/page2 null。真机64×32 12576B两页TIFF：第1/2红图→下一页460,380→第2/2绿图且上页高亮；末页再点仍2/2；上一页115,380→1/2红图；截图tiff-pager-page1/2-1080.png。删probe/脚本后重启ui-smoke16 PASS；150单测/assemble/lint；ROLE-AUDIT PASS。更新TIFF-MULTIPAGE/README/CHANGELOG；v0.595.0（versionCode 596）已发布：workflow run `51483633673` 成功；latest manifest 0.595.0（code 596，size 11968690，sha256 1200a09e…）；bump。
## 2026-12-24 · 第 485 轮（第 598 轮）— TIFF多页图片无障碍描述（v0.596.0）

### 本轮完成

- RightSidebar图片Image.contentDescription多页TIFF追加「，第X/N页」，单页/普通图不变；真机64×32两页TIFF红/绿12576B：page1 dump图片描述第1/2页→点下一页→第2/2页同步，与meta一致。150单测/assemble/lint；ROLE-AUDIT现178/170/8 PASSED；删probe重启ui-smoke16 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.596.0（versionCode 597）已发布：workflow run `51485246955` 成功；latest manifest 0.596.0（code 597，size 11968694，sha256 b8e2eb2a…）；bump。
## 2026-12-24 · 第 486 轮（第 599 轮）— TIFF pager边界enabled语义复核（v0.597.0 docs-only）

### 本轮完成

- 回读tp1/tp2真机dump：第1/2页上一页enabled=false、下一页true；第2/2页反过来，clickable=true bounds[42,317][191,443]/[386,317][535,443]；首屏按钮disabled语义正确翻转且末页再点不动。无app代码；150单测/assemble/lint；ROLE-AUDIT178/170/8 PASSED。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.597.0（versionCode 598）已发布：workflow run `51486164896` 成功；latest manifest 0.597.0（code 598，size 11968694，sha256 0a36bfb4…）；docs-only，150单测/assemble/lint。
## 2026-12-24 · 第 487 轮（第 600 轮）— TIFF负pageIndex防护测试/KDoc（v0.598.0）

### 本轮完成

- TiffCompressionTest.rejectsNegativeTiffPageIndex总150→151：pageIndex=-1 decodeTiffArgb=null；默认无参仍解出首像素0xff0a141e；TiffDecoder KDoc说明多页按请求页解码（无运行行为改动）。151单测/assemble/lint；ROLE-AUDIT178/170/8；ui-smoke16 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.598.0（versionCode 599）已发布：workflow run `51487684900` 成功；latest manifest 0.598.0（code 599，size 11968694，sha256 2bf49a22…）；bump。
## 2026-12-24 · 第 488 轮（第 601 轮）— TIFF翻页同路径复用bytes缓存（v0.599.0）

### 本轮完成

- RightSidebar WorkspaceFilePreview增 tiffBytes/tiffTotalBytes/tiffCacheReload remember(path)；index>0且cache匹配watchReload时复用bytes解码，不调用readBytes；首屏/重试/失效/path重置仍fetch并填cache；日志追加cachedTiffPage。其它preview不变。
- 真机12576B 64×32红/绿两页TIFF清logcat：第1页fetch1条；下一页meta/desc第2/2且新增cachedTiffPage1条，all_log_lines2/network_fetches1/cached_pages1；probe删重启ui-smoke16 PASS；151单测/assemble/lint；ROLE-AUDIT178/170/8 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.599.0（versionCode 600）已发布：workflow run `51489120411` 成功；latest manifest 0.599.0（code 600，size 11968694，sha256 8dbab1ae…）；bump。
## 2026-12-24 · 第 489 轮（第 602 轮）— TIFF缓存/页码状态按scopeId+path隔离（v0.600.0）

### 本轮完成

- TIFF五state tiffPageIndex/tiffPageCount/tiffBytes/tiffTotalBytes/tiffCacheReload改remember(scopeId,path)，防同path跨scope命中旧bytes；scope/path变重初始并从第1页重取。真机scope probe同scope翻页仍all2/network1/cached1 meta2/2；151单测/assemble/lint；ROLE-AUDIT178/170/8；安装重启ui-smoke16 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.600.0（versionCode 601）已发布：workflow run `51490733076` 成功；latest manifest 0.600.0（code 601，size 11968690，sha256 648c3454…）；bump。
## 2026-12-24 · 第 490 轮（第 603 轮）— TIFF三页IFD链/回边检测回归（v0.601.0）

### 本轮完成

- TiffCompressionTest.countsThreePageChainAndStopsAtBackEdge总151→152：复制IFD block两次到尾部patch next成3页链→pageCount3/pageIndex2返回3；third next回second back-edge→仍3不挂且pixels同single。仅测试/文档，无app代码；152单测/assemble/lint；ROLE-AUDIT PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.601.0（versionCode 602）已发布：workflow run `51491663851` 成功；latest manifest 0.601.0（code 602，size 11968690，sha256 efcb3027…）；bump。
## 2026-12-24 · 第 491 轮（第 604 轮）— TIFF按文件tab记住页码（v0.602.0）

### 本轮完成

- WorkspaceFilesPanel增fileTiffPages remember(scopeId) Map；WorkspaceFilePreview增initialTiffPageIndex/onTiffPageIndexChange，内部state取initial，LaunchedEffect同步父级，onCloseTab删key，scope变清空。字节缓存仍当前preview生命周期。
- 真机两页TIFF A红/绿 B蓝/黄12576B：A→next→page2/2；返回文件列表开B→1/2；点A tab130,145→恢复2/2 desc/meta/按钮；logcat A all3 network2 cached1证字节不跨tab但页码保留。probe删重启ui-smoke16 PASS；152单测/assemble/lint；ROLE-AUDIT178/170/8 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.602.0（versionCode 603）已发布：workflow run `51493162019` 成功；latest manifest 0.602.0（code 603，size 11968694，sha256 142f69c1…）；bump。
## 2026-12-24 · 第 492 轮（第 605 轮）— TIFF文件变少时记住页自动回退（v0.603.0）

### 本轮完成

- RightSidebar：useCachedTiff去掉index>0限制；解码当前TIFF页null且index>0再解first，仅first.pageCount<=index则index=0并显示first，损坏但页数足仍报错；非TIFF/SVG不变。
- 真机：A两页红/绿→翻2/2；B单页黄打开；在B时把A替换为单页蓝6284B；点A tab180,145→3s desc无第2/2、meta6284字节·64×32无pager无错误（fallback成功），截图tiff-shrink-fallback-1080.png 40166B；删probe重启ui-smoke16 PASS；152单测/assemble/lint；ROLE-AUDIT178/170/8 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.603.0（versionCode 604）已发布：workflow run `51494788017` 成功；latest manifest 0.603.0（code 604，size 11968694，sha256 6c79414c…）；bump。
## 2026-12-24 · 第 493 轮（第 606 轮）— TIFF回退helper/单测增补（v0.604.0）

### 本轮完成

- TiffDecoder增TiffPageResult+internal decodeTiffPageOrFirst：有效页返回image+index；越界回first+0；页数足损坏null；负index null。RightSidebar图片分支改用helper并按result.pageIndex同步state（行为同v0.603）。
- 扩展红/白两页测试helper valid1/fallback2/negative；新增pageOrFirstHelperFallsBackForMissingRetainedPage总152→153。真机重构复测A两页2/2→替换单页蓝6284→回tab desc无第2后缀/meta6284字节·64×32无pager/error；清理probe重启ui-smoke16 PASS；153单测/assemble/lint；ROLE-AUDIT178/170/8 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.604.0（versionCode 605）已发布：workflow run `51496347302` 成功；latest manifest 0.604.0（code 605，size 11968694，sha256 699c33b8…）；bump。
## 2026-12-24 · 第 494 轮（第 607 轮）— TIFF页存在但损坏不回首页断言（v0.605.0）

### 本轮完成

- 扩展decodesRequestedTiffPageAndRejectsOutOfRangeIndex：第二页IFD tag259 compression改99；decodeTiffArgb(1) null、decodeTiffPageOrFirst(1) null（count2未越界不回退）、decodeTiffArgb(0).pageCount2且红像素正常。仅测试/文档无app；153单测/assemble/lint；ROLE-AUDIT PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.605.0（versionCode 606）已发布：workflow run `51497305291` 成功；latest manifest 0.605.0（code 606，size 11968694，sha256 31614002…）；bump。
## 2026-12-24 · 第 495 轮（第 608 轮）— TIFF损坏页可回第1页（v0.606.0）

### 本轮完成

- RightSidebar预览error分支（读取失败）在tiffPageIndex>0时显示返回第1页Role.Button，点击index=0复用缓存；不静默回退，保留重试。真机raw两页TIFF第二IFD tag259 compression改99：page1正常2页第1/2→next→error「读取文件失败：无法解码图片」+重试+返回第1页（截图tiff-corrupt-page-recovery-1080.png）→tap540,1370→第1/2 desc/meta/按钮恢复；logcat all3/network1/cached2。probe清理重启ui-smoke16 PASS；153单测/assemble/lint；ROLE-AUDIT179/171/8 PASS。更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.606.0（versionCode 607）已发布：workflow run `51499023237` 成功；latest manifest 0.606.0（code 607，size 11968690，sha256 fe42c839…）；bump。
## 2026-12-24 · 第 496 轮（第 609 轮）— 终端CSI REP重复前一可打印字符（v0.607.0）

### 本轮完成

- DshTerminalClient抽出局部emitPrinted并新增CSI b REP arg默认1 clamp1..10000；lastPrinted仅成功非zero-width打印更新。普通分支复用emitter处理宽字/代理对/autoWrap；zero-width逻辑保持。新增terminal REP test总153→154（aaaa、参数省略xx、SGR后aaa、emoji×3、汉cols5换行、无前字符空）。154单测/assemble/lint；ROLE-AUDIT179/171/8；装新build重启ui-smoke16 PASS。新增TERMINAL-REP.md+README链接；v0.607.0（versionCode 608）已发布：本地 gh watch 再遇 EOF，经 GitHub API web_fetch 复核 run `51500454320` status=completed conclusion=success attempt1 headSha685dd7…；GitHub Release API tag v0.607.0，APK asset size 11985074、digest sha256 17996248f55fec94b866955120d2a96a8b19798d7ce992be79ef6faf1794882d、update.json asset size934；无真实PTY截图。
## 2026-12-24 · 第 497 轮（第 610 轮）— 终端8-bit C1控制形式兼容（v0.608.0）

### 本轮完成

- terminalPlainText预处理将U+009B CSI→ESC[、U+009D OSC→ESC]、U+009C ST→ESC\、U+0084 IND→ESC D、U+0085 NEL→ESC E、U+008D RI→ESC M后走原状态机。新增C1测试总154→155：SGR red、OSC title+ST→ok、IND ab84X→ab\n  X、NEL→ab\nX、RI→两空格X\nab。155单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。新增TERMINAL-C1-CONTROLS.md+README链接；v0.608.0（versionCode 609）已发布：workflow run `51502596367` 成功；latest manifest 0.608.0（code 609，size 11985074，sha256 547dcb1c…）；仅JVM验证。
## 2026-12-24 · 第 498 轮（第 611 轮）— 终端CSI I/Z前后Tab stop（v0.609.0）

### 本轮完成

- terminalPlainText增CSI I CHT/CSI Z CBT：固定8列，arg默认1 clamp1..1000；CHT target=((col/8)+count)*8按columns夹取并补空格；CBT targetIndex=((col-1)/8-(count-1)).coerceAtLeast0。新增forwardAndBackwardTabCommandsUseEightColumnStops总155→156含autoWrap/cols clip/back覆盖/col0边界。156单测/assemble/lint；ROLE-AUDIT179/171/8；装新build重启ui-smoke16 PASS。新增TERMINAL-TAB-STOPS.md+README链接；v0.609.0（versionCode 610）已发布：workflow run `51503798017` 成功；latest manifest 0.609.0（code 610，size 11985074，sha256 d01fa2b3…）；无真实PTY。
## 2026-12-24 · 第 499 轮（第 612 轮）— TIFF关tab重置页码实机验收（v0.610.0 docs-only）

### 本轮完成

- 两页TIFF probe红/绿12576B打开翻2/2；关闭tab clickable[385,83][511,192]中心448,137→列表；重开250,618→第1/2 desc/meta/按钮，证fileTiffPages-closing生效。清理probe脚本重启ui-smoke16 PASS；156单测/assemble/lint；ROLE-AUDIT179/171/8。无app代码；更新TIFF-MULTIPAGE/README/CHANGELOG/STATUS；v0.610.0（versionCode 611）已发布：workflow run `51505271208` 成功；latest manifest 0.610.0（code 611，size 11985074，sha256 2a0593db…）；docs-only，156单测/assemble/lint。
## 2026-12-24 · 第 500 轮（第 613 轮）— CHECKPOINT-500总检查点（v0.611.0 docs-only）

### 本轮完成

- 新增docs/CHECKPOINT-500.md：当前v0.610/611+sha size、156单测/ROLE-AUDIT179/171/8/ui-smoke16；v0.582–0.610汇总（AutoReview、无障碍state、TIFF全流程、终端REP/C1/CHT-CBT）；8pending未变；环境发布备忘/TLS降级web_fetch/500task上限。README索引+STATUS；docs-only无app代码156单测/assemble/lint；v0.611.0（versionCode 612）已发布：workflow run `51506324183` 成功；latest manifest 0.611.0（code 612，size 11985074，sha256 fddc9f93…）；docs-only，156单测/assemble/lint。
## 2026-12-24 · 第 501 轮（第 614 轮）— clean构建复核（v0.612.0 docs-only）

### 本轮完成

- `gradlew clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` BUILD SUCCESSFUL4s，54 tasks/26 executed/28 cache，tests=156；安装重建debug APK→重启→ui-smoke16 PASS/exit0。无app代码/新断言/截图。CHECKPOINT-500追加；README/CHANGELOG/STATUS；v0.612.0（versionCode 613）已发布：workflow run `51507678841` 成功；latest manifest 0.612.0（code 613，size 11985074，sha256 6a6898dd…）；docs-only，156单测/assemble/lint。
## 2026-12-24 · 第 502 轮（第 615 轮）— 终端DCS/SOS/PM/APC控制字符串清除（v0.613.0）

### 本轮完成

- DshTerminalClient新增TERMINAL_STRING_CONTROL regex 清ESC P/X/^/_…BEL/ST；C1 maps0x90/98/9E/9F→ESC P/X/^/_。新增stripsDcsApcPmAndSosControlStrings总156→157五断言（DCS带+q544e、APC/PM/SOS、C1 DCS data C1ST）。157单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。新增TERMINAL-STRING-CONTROLS.md+README链接；v0.613.0（versionCode 614）已发布：workflow run `51508939683` 成功；latest manifest 0.613.0（code 614，size 11985074，sha256 2bc26d31…）；未终止序列未处理/无真实PTY。
## 2026-12-24 · 第 503 轮（第 616 轮）— 未终止DCS等吞到输入末尾（v0.614.0）

### 本轮完成

- TERMINAL_STRING_CONTROL regex终止分支增\z；未终止DCS/SOS/PM/APC也非贪婪到输入末尾。新增unterminatedControlStringsAreDiscardedThroughEndOfInput总157→158：DCS payload、APC跨换行、PM、SOS、C1 DCS未终止→before。158单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-STRING-CONTROLS/README/CHANGELOG/STATUS；v0.614.0（versionCode 615）已发布：workflow run `51510226123` 成功；latest manifest 0.614.0（code 615，size 11985074，sha256 f73bdc07…）；bump。
## 2026-12-24 · 第 504 轮（第 617 轮）— OSC非贪婪/未终止处理（v0.615.0）

### 本轮完成

- TERMINAL_OSC改为非贪婪正则，从ESC]匹配任意字符直到BEL、ESC反斜杠或输入结束\z，首个终止符即停，未终止丢到输入末尾；C1 OSC先映射。新oscStopsAtFirstTerminatorAndDiscardsUnterminatedTail总158→159（连续OSC abc、含换行、未终止ASCII/C1）。159单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-STRING-CONTROLS/README/CHANGELOG/STATUS；v0.615.0（versionCode 616）已发布：workflow run `51511651454` 成功；latest manifest 0.615.0（code 616，size 11985078，sha256 2aeddc17…）；bump。
## 2026-12-24 · 第 505 轮（第 618 轮）— STATUS滞后事实纠正（v0.616.0 docs-only）

### 本轮完成

- STATUS gap-files去掉过时TIFF多页缺（基础翻页/缓存/回退v0.593–610已做，复杂压缩多页仍缺）；gap-terminal追加v0.607 REP/608 C1/609 CHT-CBT/613–615 DCS等与OSC加固；known limitation过时「只3预置无auto」改为Host catalog动态+auto真机切换/读回、仍未auto下实测review。无app代码159单测/assemble/lint。README/CHANGELOG/STATUS；v0.616.0（versionCode 617）已发布：workflow run `51512597599` 成功；latest manifest 0.616.0（code 617，size 11985074，sha256 3a631311…）；docs-only，159单测/assemble/lint。
## 2026-12-24 · 第 506 轮（第 619 轮）— 孤立ST标记清理（v0.617.0）

### 本轮完成

- terminalPlainText清理链charset后加.replace(ESC反斜杠,"")移除孤立ST（含C1映射0x9C）。新standaloneStringTerminatorsAreIgnored总159→160 ASCII/C1/混合→ab/ab/abc。160单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-STRING-CONTROLS/README/CHANGELOG/STATUS；v0.617.0（versionCode 618）已发布：workflow run `51514021579` 成功；latest manifest 0.617.0（code 618，size 11985074，sha256 b8a45b78…）；bump。
## 2026-12-24 · 第 507 轮（第 620 轮）— 终端NUL/DEL填充忽略（v0.618.0）

### 本轮完成

- terminalPlainText raw预处理C1映射后去U+0000与U+007F；内部宽字continuation在解析期产生不受影响。新ignoresNulAndDeletePaddingCharacters总160→161（aNULb→ab、aDELb→ab、混合→ab）。161单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。新增TERMINAL-C0-PADDING.md+README链接；v0.618.0（versionCode 619）已发布：workflow run `51515349329` 成功；latest manifest 0.618.0（code 619，size 11985078，sha256 f4dd91d9…）；仅JVM。
## 2026-12-24 · 508 轮（第 621 轮）— 剩余ISO控制码不显示（v0.619.0）

### 本轮完成

- terminalPlainText正常打印分支zero-width后加Character.isISOControl跳过未处理C0/未映射C1。新ignoresRemainingUnhandledIsoControlCharacters总161→162：a SOH b STX SO SI 0x81 c→abc；NUL BEL ok US→ok；ETX EOT 0x82→空。162单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-C0-PADDING/README/CHANGELOG/STATUS；v0.619.0（versionCode 620）已发布：workflow run `51516800694` 成功；latest manifest 0.619.0（code 620，size 11985074，sha256 27166936…）；bump。
## 2026-12-24 · 第 509 轮（第 622 轮）— 修RIS后REP记忆旧字符（v0.620.0）

### 本轮完成

- ESC c分支补lastPrinted=null修复v0.607 REP跨RIS泄漏；新fullResetClearsTheRepetitionTarget总162→163（a ESCc ESC[2b→空；a ESCc X ESC[2b→XXX）。163单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-REP/README/CHANGELOG/STATUS；v0.620.0（versionCode 621）已发布：workflow run `51518056768` 成功；latest manifest 0.620.0（code 621，size 11985074，sha256 6f8f362d…）；bump。
## 2026-12-24 · 第 510 轮（第 623 轮）— 终端最新改动/检查点同步（v0.621.0 docs-only）

### 本轮完成

- STATUS gap-terminal追加v0.617孤立ST/v0.618 NUL-DEL/v0.619 ISO controls/v0.620 RIS清lastPrinted（总163）；CHECKPOINT-500补第510轮v0.620/code621/sha现状。无app代码；163单测/assemble/lint。README/CHANGELOG/STATUS；v0.621.0（versionCode 622）已发布：workflow run `51518823300` 成功；latest manifest 0.621.0（code 622，size 11985078，sha256 4891152c…）；docs-only，163单测/assemble/lint。
## 2026-12-24 · 第 511 轮（第 624 轮）— 真实PTY验证的ADB输入环境阻碍记录（v0.622.0 docs-only）

### 本轮完成

- 打开右栏附着现有cmd终端，输入EditText[58,2272][864,2398]聚焦；adb input text echo%shi后text为空，Gboard唯一IME/mInputShown=true；未发送命令，force-stop重启恢复。CHECKPOINT-500记录不能归因app、真实PTY REP/C1等仍仅JVM；后续ADBKeyboard/instrumentation/Host RPC。无app代码163单测/assemble/lint；README/CHANGELOG/STATUS；v0.622.0（versionCode 623）已发布：workflow run `51519684350` 成功；latest manifest 0.622.0（code 623，size 11985074，sha256 99bce464…）；docs-only，163单测/assemble/lint。
## 2026-12-24 · 第 512 轮（第 625 轮）— 终端改动后clean复核（v0.623.0 docs-only）

### 本轮完成

- gradlew clean testDebugUnitTest assembleDebug lintDebug BUILD SUCCESSFUL5s，54tasks/26exec/28cache，tests=163；安装clean APK重启ui-smoke16 PASS。CHECKPOINT-500补记；README/CHANGELOG/STATUS；v0.623.0（versionCode 624）已发布：workflow run `51521006341` 成功；latest manifest 0.623.0（code 624，size 11985078，sha256 5b5d565e…）；docs-only，163单测/assemble/lint。
## 2026-12-24 · 第 513 轮（第 626 轮）— 终端支持矩阵文档（v0.624.0 docs-only）

### 本轮完成

- 新增docs/TERMINAL-VT-MATRIX.md：汇总基础/C1/CSI/ESC/OSC-DCS/REP/CHT-CBT及明确未支持项/真实PTY限制；README链接；无app代码163单测/assemble/lint；v0.624.0（versionCode 625）已发布：workflow run `51521887514` 成功；latest manifest 0.624.0（code 625，size 11985078，sha256 c91c0a83…）；docs-only，163单测/assemble/lint。
## 2026-12-24 · 第 514 轮（第 627 轮）— 未知ESC序列消费不泄漏final字节（v0.625.0）

### 本轮完成

- DshTerminalClient在CSI分支后、when(ch)前加通用ESC回退，跳过intermediate0x20–2F及final0x30–7E并消费；未知ESC H/Z/#8不再泄漏。新unknownEscapeSequencesAreConsumedWithoutLeakingFinalByte总163→164（Z/H/#8/末尾孤立ESC→abcd/abcd/abcd/ab）。164单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。新增TERMINAL-UNKNOWN-ESC.md+README链接；v0.625.0（versionCode 626）：workflow run `51523264527` attempt1 的 Build,test and sign 挂起>10min → cancel → rerun attempt2，`gh run watch` success（completed/headSha d39afe6b…）。latest manifest 0.625.0（code 626，size 11985078，sha256 396ffb3c…）；仅JVM无PTY。
## 2026-12-24 · 第 515 轮（第 628 轮）— 截断ESC/CSI不泄漏尾字节（v0.626.0）

### 本轮完成

- 通用ESC fallback收紧：末尾ESC只消费；ESC[无合法CSIfinal吞到输入末；中间字节到尾部也吞完。原unknownEscape测试增ESC#/ESC[12→ab两断言，总测试164。164单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-UNKNOWN-ESC/README/CHANGELOG/STATUS；v0.626.0（versionCode 627）已发布：workflow run `51526396486` 成功；latest manifest 0.626.0（code 627，size 11985074，sha256 1f9a88cc…）；bump。
## 2026-12-24 · 第 516 轮（第 629 轮）— 终端VT矩阵同步v0.626（v0.627.0 docs-only）

### 本轮完成

- TERMINAL-VT-MATRIX标题改截至v0.626/164测试，补v0.617孤立ST、0.618 NUL/DEL、0.619 ISO controls、0.620 RIS清lastPrinted、0.625未知ESC、0.626截断ESC/CSI。无app代码164单测/assemble/lint。README/CHANGELOG/STATUS；v0.627.0（versionCode 628）已发布：workflow run `51527458159` 成功；latest manifest 0.627.0（code 628，size 11985078，sha256 83900e67…）；docs-only，164单测/assemble/lint。
## 2026-12-24 · 第 517 轮（第 630 轮）— CHECKPOINT滚到v0.627（v0.628.0 docs-only）

### 本轮完成

- CHECKPOINT-500补第517轮：最近v0.627/code628/sha83900e67 size11985078、164测试/ROLE-AUDIT179-171-8/ui-smoke16、v0.625-626终端回归/VT矩阵。无app代码164单测/assemble/lint。README/CHANGELOG/STATUS；v0.628.0（versionCode 629）已发布：workflow run `51528501032` 成功；latest manifest 0.628.0（code 629，size 11985078，sha256 0f12b154…）；docs-only，164单测/assemble/lint。
## 2026-12-24 · 第 518 轮（第 631 轮）— 终端HTS/TBC自定义tab stops（v0.629.0）

### 本轮完成

- terminalPlainText增defaultTabStops/customTabStops/clearedDefaultTabStops及next/previous helpers；ESC H HTS添加或恢复；CSI g TBC clear current/all；RIS重置sets/default；\t/CHT/CBT改用helpers保留columns clip及CBT col0 fallback。新htsAndTbcCustomizeTabStopsAndRisRestoresDefaults总164→165：custom6、清8→16、全清不动覆盖、RIS恢复default、HTS恢复默认stop等六断言，原CHT/CBT测试仍通过。165单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。更新TERMINAL-TAB-STOPS/VT-MATRIX/README/CHANGELOG/STATUS；v0.629.0（versionCode 630）已发布：workflow run `51529921460` 成功；latest manifest 0.629.0（code 630，size 11985078，sha256 ff50a0c5…）；bump。
## 2026-12-24 · 第 519 轮（第 632 轮）— 自定义tab stop后clean复核（v0.630.0 docs-only）

### 本轮完成

- clean :app:testDebugUnitTest :app:assembleDebug :app:lintDebug BUILD SUCCESSFUL5s/54tasks/26exec/28cache/tests165；clean APK重装重启ui-smoke16 PASS。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.630.0（versionCode 631）已发布：workflow run `51531285204` 成功；latest manifest 0.630.0（code 631，size 11985074，sha256 168043cc…）；docs-only，165单测/assemble/lint。
## 2026-12-24 · 第 520 轮（第 633 轮）— HTS/TBC补CHT/清custom断言（v0.631.0）

### 本轮完成

- htsAndTbc...测试增2断言总165不变：custom6后CSI2I双跳命中6→8得012345__X；custom6处CSI g只在col6清custom，回0tab落默认8同结果。仅测试/文档无app；165单测/assemble/lint，ROLE-AUDIT PASSED。更新TERMINAL-TAB-STOPS/README/CHANGELOG/STATUS；v0.631.0（versionCode 632）已发布：本地 gh watch 遇 API unexpected EOF，GitHub API web_fetch 复核 run `51532332652` status=completed conclusion=success attempt1 headSha d1dddede…；latest manifest 0.631.0（code 632，size 11985074，sha256 f431d2cb…）。
## 2026-12-24 · 第 521 轮（第 634 轮）— 交接同步到v0.631（v0.632.0 docs-only）

### 本轮完成

- CHECKPOINT-500补v0.631.0/code632/sha f431d2cb size11985074/165测试/ROLE-AUDIT179-171-8/ui-smoke16；VT矩阵更新至v0.631并注明CHT/CBT custom stop断言。无app代码165单测/assemble/lint。README/CHANGELOG/STATUS；v0.632.0（versionCode 633）已发布：workflow run `51533488712` 成功；latest manifest 0.632.0（code 633，size 11985074，sha256 0c2c50fd…）；docs-only，165单测/assemble/lint。
## 2026-12-24 · 第 522 轮（第 635 轮）— HTS/TBC边界补断言（v0.633.0）

### 本轮完成

- htsAndTbc...测试增2断言总165：CSI1g在custom6忽略→012345X；col0 ESC H忽略，a\tX默认8→a__X。仅测试/文档，无app代码165单测/assemble/lint，ROLE-AUDIT PASSED。更新TERMINAL-TAB-STOPS/README/CHANGELOG/STATUS；v0.633.0（versionCode 634）已发布：workflow run `51534605780` 成功；latest manifest 0.633.0（code 634，size 11985074，sha256 29cac5f3…）；bump。
## 2026-12-24 · 第 523 轮（第 636 轮）— 真实PTY REP/HTS+CHT验收成功（v0.634.0 docs-only+截图）

### 本轮完成

- .tmp ADBKeyboard临时安装测IME，真实cmd PTY经PowerShell encoded command Clear-Host后输出 a ESC[3b→aaaa|REP；012345 ESC H ESC[1G ESC[I X→012345X|HTS+CHT。uiautomator+截图terminal-rep-hts-real-1080.png sha86f80b89 size67397验证。C1 char155 Windows控制台为?未真机验证仍JVM。恢复Gboard/卸载ADBKeyboard/删tmp APK；旧清屏终端缺banner使smoke fail，关终端后smoke新建再16 PASS。165单测/assemble/lint。更新TERMINAL-REP/TAB-STOPS/VT-MATRIX/CHECKPOINT/README/CHANGELOG/STATUS；v0.634.0（versionCode 635）已发布：workflow run `51572049377` 成功；latest manifest 0.634.0（code 635，size 11985078，sha256 95318180…）；docs-only+截图，165单测/assemble/lint。
## 2026-12-24 · 第 524 轮（第 637 轮）— 真实PTY再验证OSC/DCS/默认CHT/CBT（v0.635.0 docs-only+截图）

### 本轮完成

- 临时ADBKeyboard→PowerShell encoded→cmd PTY，Clear-Host后uiautomator：OSC:XY、DCS:AB、01234567X9|CHT、01234567X9abcdefgh|CBT；截图terminal-osc-dcs-cht-cbt-real-1080.png size84120 sha c68ab49a…。C1普通char155/raw0x9B仍Windows控制台?未验证。Gboard恢复、卸载ADBKeyboard、删tmpAPK；关闭清屏旧终端重跑ui-smoke16 PASS。165单测/assemble/lint。更新TERMINAL-STRING-CONTROLS/TAB-STOPS/VT-MATRIX/CHECKPOINT/README/CHANGELOG/STATUS；v0.635.0（versionCode 636）已发布：workflow run `51573875394` 成功；latest manifest 0.635.0（code 636，size 11985078，sha256 76c3c6ae…）；docs-only+截图，165单测/assemble/lint。
## 2026-12-24 · 第 525 轮（第 638 轮）— 真实PTY TBC清默认/RIS恢复tab（v0.636.0 docs-only+截图）

### 本轮完成

- 临时ADBKeyboard→PowerShell encoded→cmd PTY：TBC col8清默认后CHT跳16得12345678________X|TBC；RIS后a\tX→a_______X|RIS。截图2张 sha db990c61/79a4c9b8。Gboard恢复、卸载ADBKeyboard、删APK、关闭清屏终端→ui-smoke16 PASS。165单测/assemble/lint。更新TAB-STOPS/VT-MATRIX/CHECKPOINT/README/CHANGELOG/STATUS；v0.636.0（versionCode 637）已发布：workflow run `51575499469` 成功；latest manifest 0.636.0（code 637，size 11985078，sha256 93f9792c…）；docs-only+截图，165单测/assemble/lint。
## 2026-12-24 · 第 526 轮（第 639 轮）— 固化真实PTY验收方法（v0.637.0 docs-only）

### 本轮完成

- 新增docs/REAL-PTY-VERIFICATION.md：ADBKeyboard安装/切换/ADB_INPUT_B64/encoded PowerShell步骤；截图输出；C1限制；清理清单。README链接/CHECKPOINT补记。无app代码165单测/assemble/lint；v0.637.0（versionCode 638）已发布：workflow run `51576551090` 成功；latest manifest 0.637.0（code 638，size 11985078，sha256 3677e91c…）；docs-only，165单测/assemble/lint。
## 2026-12-24 · 第 527 轮（第 640 轮）— 真机PTY TBC3/HTS-after-clear（v0.638.0 docs-only+截图）

### 本轮完成

- ADBKeyboard→PowerShell→cmd PTY：CSI3g all clear后tab无动作X覆盖a→Xbc|TBC3；随后HTS col6加custom，CHT命中→012345X|HTS-after-TBC3。截图terminal-tbc3-clear-all-real-1080.png 64486 sha03e4fd6c、terminal-hts-after-tbc3-real-1080.png 67922 shafcf3024d。Gboard恢复/卸载ADBKeyboard/删tmpAPK/关清屏终端→ui-smoke16 PASS。165单测/assemble/lint；更新TAB-STOPS/VT-MATRIX/CHECKPOINT/README/CHANGELOG/STATUS；v0.638.0（versionCode 639）已发布：workflow run `51578080525` 成功；latest manifest 0.638.0（code 639，size 11985078，sha256 851ea1d5…）；docs-only+截图，165单测/assemble/lint。
## 2026-12-24 · 第 528 轮（第 641 轮）— ui-smoke兼容Clear-Host后终端（v0.639.0）

### 本轮完成

- tools/ui-smoke.mjs terminal检查读terminalXml；有banner走原3断言，无banner走terminal-cleared四断言（终端/Ctrl+C/关闭终端标签/&gt;）。node --check exit0；真实旧Clear-Host dump ex1.xml四条件true/bannerfalse；当前banner终端ui-smoke PASS。新增UI-SMOKE-CLEARED-TERMINAL.md+README链接；无app代码165单测/assemble/lint；v0.639.0（versionCode 640）已发布：workflow run `51579408919` 成功；latest manifest 0.639.0（code 640，size 11985078，sha256 bc8f2482…）；测试工具+docs，165单测/assemble/lint。
## 2026-12-24 · 第 529 轮（第 642 轮）— 实测清屏终端terminal-cleared分支（v0.640.0 docs-only）

### 本轮完成

- 临时ADBKeyboard→tap terminal input→先Clear-Host(cmd不识)→cls成功清banner；dump banner=false/&gt;=true/chrome=true。原状态完整ui-smoke：PASS terminal-cleared，16 PASS exit0；恢复Gboard/卸载ADBKeyboard/删APK再跑仍16 PASS。无app代码165单测/assemble/lint；更新UI-SMOKE-CLEARED-TERMINAL/README/CHANGELOG/STATUS；v0.640.0（versionCode 641）已发布：workflow run `51581293676` 成功（push初遇TLS失败，后台重试成功）；latest manifest 0.640.0（code 641，size 11985074，sha256 81e22543…）；docs-only，165单测/assemble/lint。
## 2026-12-24 · 第 530 轮（第 643 轮）— Timeline验收notes滚到v0.640（v0.641.0 docs-only）

### 本轮完成

- 更新Timeline gap-terminal-vt-remaining/gap-terminal/accept-screens notes：真实PTY范围+6截图+ui-smoke清屏fallback实测；CHECKPOINT补记。无app代码165单测/assemble/lint；README/CHANGELOG/STATUS；v0.641.0（versionCode 642）已发布：workflow run `51582286227` 成功；latest manifest 0.641.0（code 642，size 11985074，sha256 3b1291cb…）；docs-only，165单测/assemble/lint。
## 2026-12-24 · 第 531 轮（第 644 轮）— 终端CSI a/e相对光标移动HPR/VPR（v0.642.0）

### 本轮完成

- terminalPlainText新增CSI a(HPR同C)与CSI e(VPR同B保留列)，默认1，HPR受columns-1/2000上限，VPR row<=2000 ensureRow。新hprAndVprAliasesMoveRelativeToCursor总165→166：abc ESC[2a X→abc__X；abc ESC[a X→abc_X；a\nb\nc ESC[2e X→a\nb\nc\n\n_X；a\nb ESC[e X→a\nb\n_X。166单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS(terminal-cleared)。新增TERMINAL-HPR-VPR.md+README链接；VT矩阵改166并去旧真机缺口行；v0.642.0（versionCode 643）已发布：workflow run `51583732372` 成功；latest manifest 0.642.0（code 643，size 11985074，sha256 6380ca36…）；166单测/assemble/lint。
## 2026-12-24 · 第 532 轮（第 645 轮）— 终端CSI反引号HPA定位别名（v0.643.0）

### 本轮完成

- terminalPlainText添加工号反引号HPA，同G默认1/columns clamp。新hpaBacktickAliasSetsAbsoluteColumn总166→167：abXdef/Xbcdef/abc X。167单测/assemble/lint，ROLE-AUDIT179/171/8，安装重启ui-smoke16 PASS。更新TERMINAL-HPR-VPR/VT-MATRIX/README/CHANGELOG/STATUS；v0.643.0（versionCode 644）已发布：workflow run `51585191170` 成功；latest manifest 0.643.0（code 644，size 11985078，sha256 6020beb3…）；167单测/assemble/lint。
## 2026-12-24 · 第 533 轮（第 646 轮）— HPR/HPA/VPR真实PTY验证（v0.644.0 docs-only+截图）

### 本轮完成

- 临时ADBKeyboard→encoded PowerShell→cmd PTY：abc 2a→abc__X|HPR；abcdef 3`→abXdef|HPA；a\nb\nc 2e→a\nb\nc\n\n_X|VPR。截图2张 sha5c942d1e/1f2f4262。恢复Gboard/ADBKeyboard卸载/APK删；清屏终端ui-smoke16 PASS。167单测/assemble/lint。更新HPR-VPR/VT-MATRIX/REAL-PTY-VERIFICATION/CHECKPOINT/README/CHANGELOG/STATUS；v0.644.0（versionCode 645）已发布：workflow run `51586755415` 成功；latest manifest 0.644.0（code 645，size 11985078，sha256 796322bd…）；docs-only+截图，167单测/assemble/lint。
## 2026-12-24 · 第 534 轮（第 647 轮）— HPR/VPR/HPA后clean复核（v0.645.0 docs-only）

### 本轮完成

- clean首次失败:app:clean IOException app/build lint-cache RuntimeIssueRegistry jar被Gradle daemon占用；gradlew --stop停1daemon后clean test assemble lint成功18s/54tasks/167tests；安装clean APK重启ui-smoke16 PASS(terminal-cleared)。无app代码。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.645.0（versionCode 646）已发布：workflow run `51588391085` 成功；latest manifest 0.645.0（code 646，size 11985078，sha256 656de9da…）；docs-only，167单测/assemble/lint。
## 2026-12-24 · 第 535 轮（第 648 轮）— Timeline notes滚到v0.645（v0.646.0 docs-only）

### 本轮完成

- Timeline 3個缺口leaf notes更新到v0.645/167 tests、HPR/HPA/VPR真实PTY與8張截圖、terminal-cleared/clean回归；CHECKPOINT补记。无app代码167单测/assemble/lint；README/CHANGELOG/STATUS；v0.646.0（versionCode 647）已发布：workflow run `51589552283` 成功；latest manifest 0.646.0（code 647，size 11985078，sha256 30921bf3…）；docs-only，167单测/assemble/lint。
## 2026-12-24 · 第 536 轮（第 649 轮）— 终端CSI 4h/4l IRM插入模式（v0.647.0）

### 本轮完成

- terminalPlainText增insertMode state；CSI 4h/l开关；emitPrinted在auto-wrap与padding后按width插入空格并columns截尾，宽字/代理对/continuation保持，RIS reset false。新insertModeShiftsRightAndReplaceModeRestoresOverwrite总167→168（六断言）。168单测/assemble/lint；ROLE-AUDIT179/171/8；安装重启ui-smoke16 PASS。新增TERMINAL-INSERT-MODE.md+README链接；VT矩阵168/mode4；v0.647.0（versionCode 648）已发布：workflow run `51591073643` 成功；latest manifest 0.647.0（code 648，size 11985078，sha256 55165698…）；168单测/assemble/lint。
## 2026-12-24 · 第 537 轮（第 650 轮）— IRM插入/替换真实PTY验证（v0.648.0 docs-only+截图）

### 本轮完成

- ADBKeyboard→PowerShell→cmd PTY：4h插入X→aXbcdef|IRM；4l后替换Y→aYcdef|REPLACE。截图terminal-irm-real-1080.png 70150B sha7b1c178f…。恢复Gboard/卸载ADBKeyboard/APK删；清屏终端ui-smoke16 PASS。168单测/assemble/lint。更新INSERT-MODE/VT-MATRIX/REAL-PTY-VERIFICATION/CHECKPOINT/README/CHANGELOG/STATUS；v0.648.0（versionCode 649）已发布：workflow run `51592663418` 成功；latest manifest 0.648.0（code 649，size 11985078，sha256 b4b1c101…）；docs-only+截图，168单测/assemble/lint。
## 2026-12-24 · 第 538 轮（第 651 轮）— Timeline notes滚到v0.648（v0.649.0 docs-only）

### 本轮完成

- Timeline 3个leaf notes滚到v0.648/168tests：新增HPR/VPR/HPA/IRM与9张真实PTY截图；CHECKPOINT补记。无app代码168单测/assemble/lint；README/CHANGELOG/STATUS；v0.649.0（versionCode 650）已发布：workflow run `51593849653` 成功；latest manifest 0.649.0（code 650，size 11985078，sha256 b4db28dc…）；docs-only，168单测/assemble/lint。
## 2026-12-24 · 第 539 轮（第 652 轮）— 终端输出搜索高亮（v0.650.0）

### 本轮完成

- TerminalPanel新增searchOpen/searchQuery状态、标题放大镜Role.Button、底部搜索Row（BasicTextField占位、N处/无匹配、清空Role.Button）、AnnotatedString SpanStyle高亮；Regex.escape+IGNORE_CASE全文匹配。真机ADBKeyboard输入IRM→1处截图terminal-search-irm-1080.png 77033B sha61340af2…；clear按钮清空、lowercase replace→1处、zzz→无匹配、关闭再打开无field/query且内容保留。恢复Gboard/卸载ADBKeyboard/APK删；ui-smoke16 PASS(terminal-cleared)，ROLE-AUDIT181/173/8，168单测/assemble/lint。新增TERMINAL-SEARCH.md+README链接/CLICKABLE-ROLES note；v0.650.0（versionCode 651）已发布：workflow run `51596150531` 成功；latest manifest 0.650.0（code 651，size 11985074，sha256 7b5d66ef…）；168单测/assemble/lint。限制无下一处跳转/自动滚动/正则开关。
## 2026-12-24 · 第 540 轮（第 653 轮）— 终端搜索开关进ui-smoke（v0.651.0）

### 本轮完成

- tools/ui-smoke.mjs在terminal后新增tap437,50→terminal-search-open检查关闭终端搜索→再tap→terminal-search-closed检查搜索终端。实跑18 PASS行/exit0(原16)。不依赖键盘输入；输入/高亮/计数/清空/无匹配仍v0.650手动真机。168单测/assemble/lint；ROLE-AUDIT181/173/8。更新TERMINAL-SEARCH/UI-SMOKE/README/CHANGELOG/STATUS；v0.651.0（versionCode 652）已发布：workflow run `51597629502` 成功；latest manifest 0.651.0（code 652，size 11985074，sha256 e3421d86…）；168单测/assemble/lint。
## 2026-12-24 · 第 541 轮（第 654 轮）— gap-tools终端搜索进度与baseline（v0.652.0 docs-only）

### 本轮完成

- Timeline gap-tools note更新至v0.651（终端搜索实现、真实截图、smoke18；仍缺导航/正则开关/独立卡）；CHECKPOINT补最新v0.651/code652/sha e3421d86/168测试/181-173-8/ui18。无app代码168单测/assemble/lint；README/CHANGELOG/STATUS；v0.652.0（versionCode 653）已发布：workflow run `51598536854` 成功；latest manifest 0.652.0（code 653，size 11985078，sha256 059c216b…）；docs-only，168单测/assemble/lint。
## 2026-12-24 · 第 542 轮（第 655 轮）— Timeline accept-screens/gap-tools同步18 PASS（v0.653.0 docs-only）

### 本轮完成

- Timeline gap-tools与accept-screens notes滚到v0.652/18 PASS，记录terminal-search截图与自动toggle；CHECKPOINT补记。无app代码168单测/assemble/lint；README/CHANGELOG/STATUS；v0.653.0（versionCode 654）已发布：workflow run `51599499375` 成功；latest manifest 0.653.0（code 654，size 11985078，sha256 4105c388…）；docs-only，168单测/assemble/lint。
## 2026-12-24 · 第 543 轮（第 656 轮）— 终端搜索上一处/下一处与当前高亮（v0.654.0）

### 本轮完成

- TerminalPanel搜索增searchMatchIndex/terminalViewportPx；计数1/2等；上/下箭头Role.Button实际换索引模循环，contentDesc上一处匹配/下一处匹配；current高亮α.68其他α.32；按键估行自动滚动视口中线并暂停搜索时滚底。真机ADBKeyboard cdef→1/2，点下一处2/2截图terminal-search-next-2of2-1080.png78703B sha45c183f2…；下一处→1/2，上一处→2/2。恢复Gboard/卸载ADBKeyboard/APK删；ui-smoke18 PASS；ROLE-AUDIT183/175/8；168单测/assemble/lint。未单独验远距滚动/折行精度。更新TERMINAL-SEARCH/README/CHANGELOG/STATUS。
- 发布回填：v0.654.0（versionCode 655）已发布：workflow run `51601745481` 成功；latest manifest 0.654.0（code 655，size 11985078，sha256 7e8cac0d…）；168单测/assemble/lint。
## 2026-12-24 · 第 544 轮（第 657 轮）— 终端搜索远距自动滚动实测（v0.655.0 docs-only+截图）

### 本轮完成

- 临时ADBKeyboard真实cmd生成LINE1…120；搜索LINE42→1/1，截图terminal-search-autoscroll-line42-1080.png121651B sha0f3d0f00…显示LINE20–57 LINE42居中高亮，补v0.654未验滚动；恢复Gboard/ADBKeyboard卸载/APK删→ui-smoke18 PASS；无app代码168单测/assemble/lint；ROLE-AUDIT183/175/8。更新TERMINAL-SEARCH/CHECKPOINT/README/CHANGELOG/STATUS；v0.655.0（versionCode 656）已发布：workflow run `51603286516` 成功；latest manifest 0.655.0（code 656，size 11985078，sha256 fc784c76…）；docs-only+截图，168单测/assemble/lint。
## 2026-12-24 · 第 545 轮（第 658 轮）— 终端搜索Aa大小写/.*正则开关（v0.656.0）

### 本轮完成

- TerminalPanel增searchCaseSensitive/searchUseRegex状态、Aa/.* Role.Button带开/关contentDescription；searchCalculation Result支持Regex.escape或正则、忽略大小写可选；无效正则表达式提示且禁箭头/高亮。真机临时ADBKeyboard：line42→1/1；Aa开后无匹配；LINE42大小写开→1/1；.*开LINE4[0-2]→1/3截图terminal-search-regex-1080.png124837B sha4fc27388…；[→表达式无效无崩溃。恢复Gboard/ADBKeyboard卸载/APK删→ui-smoke18 PASS。168单测/assemble/lint；ROLE-AUDIT185/177/8；更新TERMINAL-SEARCH/CLICKABLE/README/CHANGELOG/STATUS；v0.656.0（versionCode 657）已发布：workflow run `51605579021` 成功；latest manifest 0.656.0（code 657，size 11985078，sha256 2a1ef7f6…）；168单测/assemble/lint。
## 2026-12-24 · 第 546 轮（第 659 轮）— ui-smoke断言Aa/.*默认标签（v0.657.0）

### 本轮完成

- ui-smoke terminal-search-open needles扩为关闭终端搜索/区分大小写：关/正则表达式：关，实跑18 PASS行/exit0；未自动点击选项。168单测/assemble/lint；ROLE-AUDIT185/177/8。更新TERMINAL-SEARCH/UI-SMOKE/README/CHANGELOG/STATUS；v0.657.0（versionCode 658）已发布：workflow run `51607060072` 成功；latest manifest 0.657.0（code 658，size 11985078，sha256 9dc98838…）；168单测/assemble/lint。
## 2026-12-24 · 第 547 轮（第 660 轮）— ui-smoke自动点按Aa/.*开关往返（v0.658.0）

### 本轮完成

- ui-smoke新增boundsOfDesc helper；terminal-search-open后用desc定位按钮→PASS case-on(区分大小写：开)→case-off(关,正则关)→regex-on(正则：开)→options-restored(关,关)→搜索关闭。完整22 PASS行/exit0（原18）。不依赖IME；query/无效表达式仍手动。168单测/assemble/lint；ROLE-AUDIT185/177/8。更新TERMINAL-SEARCH/UI-SMOKE/README/CHANGELOG/STATUS；v0.658.0（versionCode 659）已发布：workflow run `51608741303` 成功；latest manifest 0.658.0（code 659，size 11985078，sha256 29a0e2d1…）；168单测/assemble/lint。
## 2026-12-24 · 第 548 轮（第 661 轮）— 搜索选项后clean复核（v0.659.0 docs-only）

### 本轮完成

- --stop1daemon后clean test assemble lint成功19s/54tasks/26exec/28cache/tests168；安装clean APK重启ui-smoke22 PASS/exit0（terminal-search-open及case/regex开关5项）。无app代码；ROLE-AUDIT185/177/8。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.659.0（versionCode 660）已发布：workflow run `51610612792` 成功；latest manifest 0.659.0（code 660，size 11985078，sha256 e2b3fbd6…）；docs-only，168单测/assemble/lint。
## 2026-12-24 · 第 549 轮（第 662 轮）— XLSX内置会计numFmtId37–40（v0.660.0）

### 本轮完成

- SpreadsheetRef.XLSX_BUILTIN_NUMBER_FORMATS新增37–40会计格式码（万元千分位/两位小数、括号负数、Red忽略）；新mapsBuiltinAccountingNumberFormatIds总168→169覆盖style code与正负渲染1,234/(1,234)/1,234.50/(1,234.50)。169单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.660.0（versionCode 661）已发布：workflow run `51612515513` 成功；latest manifest 0.660.0（code 661，size 11985074，sha256 dc94b007…）；169单测/assemble/lint。仅JVM映射无新真机XLSX截图；41–44仍缺。
## 2026-12-24 · 第 550 轮（第 663 轮）— XLSX内置会计41–44文本映射（v0.661.0）

### 本轮完成

- XLSX_BUILTIN_NUMBER_FORMATS增41–44简化等价分区码（#,##0/$#,##0 两位小数版本、负数括号、零“-”、第四@文本分区；不模拟填充）。mapsBuiltinAccountingNumberFormatIds增code与正负零断言仍169测试；169单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.661.0（versionCode 662）已发布：workflow run `51614184891` 成功；latest manifest 0.661.0（code 662，size 11985074，sha256 21859047…）；169单测/assemble/lint。仅JVM。
## 2026-12-24 · 第 551 轮（第 664 轮）— XLSX数字格式反斜杠转义字面量（v0.662.0）

### 本轮完成

- 尝试修复xlsxCleanNumberPattern；首次patch误中日期字母清洗function，编译报section/out unresolved，已恢复该函数并只改数字清洗器。反斜杠保留下一字符字面量，_/*继续跳过。新formatsEscapedLiteralParenthesesInCustomNumberPattern总169→170：普通/带[Red]负括号格式→(1,234.50)、正→1,234.50。170单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.662.0（versionCode 663）已发布：workflow run `51615968314` 成功；latest manifest 0.662.0（code 663，size 11985078，sha256 8d1b9f5a…）；170单测/assemble/lint。仅JVM。
## 2026-12-24 · 第 552 轮（第 665 轮）— XLSX内置货币5–8负括号分区（v0.663.0）

### 本轮完成

- XLSX_BUILTIN_NUMBER_FORMATS ID5–8从简化$码改为两分区括号负数（6/8带[Red]忽略）；依赖v0.662字面量修复。新mapsBuiltinCurrencyNumberFormatsWithParenthesizedNegatives总170→171断言code与正负括号渲染。171单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.663.0（versionCode 664）已发布：workflow run `51617584965` 成功；latest manifest 0.663.0（code 664，size 11985078，sha256 f17497f3…）；171单测/assemble/lint。仅JVM无新截图。
## 2026-12-24 · 第 553 轮（第 666 轮）— XLSX修复后clean复核（v0.664.0 docs-only）

### 本轮完成

- 停1daemon→clean test assemble lint成功19s/54tasks/26exec/28cache/tests171；clean APK重启ui-smoke22 PASS/exit0。无app代码；ROLE-AUDIT185/177/8。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.664.0（versionCode 665）已发布：workflow run `51619379057` 成功；latest manifest 0.664.0（code 665，size 11985078，sha256 f99b0ece…）；docs-only，171单测/assemble/lint。
## 2026-12-24 · 第 554 轮（第 667 轮）— XLSX数字格式引号字面量前后缀（v0.665.0）

### 本轮完成

- 新增xlsxQuotedNumberLiterals按占位符前/后分prefix/suffix、过滤货币字符避免重复；xlsxFormatNumberSection在body外拼字面量再包负数。新formatsQuotedLiteralPrefixAndSuffixInNumberPatterns总171→172：0.00" kg"→1234.50 kg、"USD "0.00→USD 1234.50、"$"#,##0.00→$1,234.50、±负分区kg。172单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.665.0（versionCode 666）已发布：workflow run `51621022796` 成功；latest manifest 0.665.0（code 666，size 11985078，sha256 298e979b…）；172单测/assemble/lint。仅JVM。
## 2026-12-24 · 第 555 轮（第 668 轮）— XLSX转义字面量不当数字控制符（v0.666.0）

### 本轮完成

- v0.662通用反斜杠保留有回归风险：改回cleaner只跳过转义；xlsxQuotedNumberLiterals同时捕获反斜杠下一字符作前后缀（过滤货币），转义括号仍有效、\%不缩放、\0不占位、\-非负号。新escapedPercentAndZeroAreLiteralsNotNumericControls总172→173。173单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.666.0（versionCode 667）已发布：workflow run `51622804627` 成功；latest manifest 0.666.0（code 667，size 11985074，sha256 1236c3e3…）；173单测/assemble/lint。仅JVM。
## 2026-12-24 · 第 556 轮（第 669 轮）— XLSX字面量重构后clean复核（v0.667.0 docs-only）

### 本轮完成

- 停1daemon→clean test assemble lint成功15s/54tasks/26exec/28cache/tests173；clean APK重启ui-smoke22 PASS/exit0。无app代码；ROLE-AUDIT185/177/8。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.667.0（versionCode 668）已发布：workflow run `51624592631` 成功；latest manifest 0.667.0（code 668，size 11985078，sha256 4716afa2…）；docs-only，173单测/assemble/lint。
## 2026-12-24 · 第 557 轮（第 670 轮）— 真机XLSX格式探针验证（v0.668.0 docs-only+截图）

### 本轮完成

- openpyxl生成numfmt-probe.xlsx（内置ID5/7/37/39/41/42/44+custom164–168）；app文件列表滚动打开，uiautomator读取预览逐项符合预期（$1,234/($1,234)、1,234/(1,234)、1,234.50/(1,234.50)、零-、$1,234.50/($1,234.50)、escapedneg(1,234.50)、1234.50 kg、USD 1234.50、0.3%、1.20），截图xlsx-accounting-formats-real-1080.png178031B shacf6cdf90…。删除probe；ui-smoke22 PASS；无app代码173单测/assemble/lint；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/CHECKPOINT/README/CHANGELOG/STATUS；v0.668.0（versionCode 669）已发布：workflow run `51626426295` 成功；latest manifest 0.668.0（code 669，size 11985078，sha256 793e75d0…）；docs-only+截图，173单测/assemble/lint。
## 2026-12-25 · 第 558 轮（第 671 轮）— CHECKPOINT滚到v0.668真机XLSX探针（v0.669.0 docs-only）

### 本轮完成

- CHECKPOINT补最新v0.668/code669/sha793e75d0…/173测试/185-177-8/ui22与真机XLSX探针截图、probe已删除。无app代码173单测/assemble/lint；README/CHANGELOG/STATUS；v0.669.0（versionCode 670）已发布：workflow run `51627575464` 成功；latest manifest 0.669.0（code 670，size 11985078，sha256 d912a180…）；docs-only，173单测/assemble/lint。
## 2026-12-25 · 第 559 轮（第 672 轮）— XLSX更多货币与引号/转义货币位置（v0.670.0）

### 本轮完成

- 新增XLSX_CURRENCY_CHARS扩展符号；xlsxCurrencySymbol扫描排除quoted/escaped；quoted/escaped货币不做自动货币而进前后缀保持位置。中间section.indexOf(symbol)改动致4测试失败，改回pattern并排除检测后通过。新recognizesAdditionalCommonCurrencySymbolsWithoutDuplicatingQuotedOnes总173→174（₫前缀、฿后缀、₱、quoted₫前缀、quoted₴后缀）。174单测/assemble/lint；ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.670.0（versionCode 671）已发布：workflow run `51629433210` 成功；latest manifest 0.670.0（code 671，size 11985078，sha256 a86c4ddb…）；174单测/assemble/lint。仅JVM。
## 2026-12-25 · 第 560 轮（第 673 轮）— 货币符号重构后clean复核（v0.671.0 docs-only）

### 本轮完成

- 停1daemon→clean test assemble lint成功15s/54tasks/26exec/28cache/tests174；clean APK重启ui-smoke22 PASS/exit0。无app代码；ROLE-AUDIT185/177/8。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.671.0（versionCode 672）已发布：workflow run `51631209494` 成功；latest manifest 0.671.0（code 672，size 11985078，sha256 c97dff93…）；docs-only，174单测/assemble/lint。
## 2026-12-25 · 第 561 轮（第 674 轮）— 真机XLSX新货币/引号转义货币验证（v0.672.0 docs-only+截图）

### 本轮完成

- openpyxl生成numfmt-probe2.xlsx；真机预览uiautomator：dongPrefix₫1,234.50、bahtSuffix1,234.50 ฿、pesoPrefix₱1,234、quotedDongPrefix₫1,234.50、quotedHryvniaSuffix1234.50 ₴、escapedDollarPrefix$1,234、dollarParenNeg($1,234.50)。截图xlsx-currency-symbols-real-1080.png115099B sha9a2bdb22…。删除probe；ui-smoke22 PASS；无app代码174单测/assemble/lint；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/CHECKPOINT/README/CHANGELOG/STATUS；v0.672.0（versionCode 673）已发布：workflow run `51632766443` 成功；latest manifest 0.672.0（code 673，size 11985078，sha256 fc4fca48…）；docs-only+截图，174单测/assemble/lint。
## 2026-12-25 · 第 562 轮（第 675 轮）— CHECKPOINT回填v0.672与无probe复核（v0.673.0 docs-only）

### 本轮完成

- 核对git main干净、workspace根无numfmt-probe*.xlsx残留；CHECKPOINT补v0.672/code673/sha fc4fca48/174测试/185-177-8/ui22及两张XLSX探针截图。无app代码174单测/assemble/lint；README/CHANGELOG/STATUS；v0.673.0（versionCode 674）已发布：workflow run `51633881183` 成功；latest manifest 0.673.0（code 674，size 11985078，sha256 9177497a…）；docs-only，174单测/assemble/lint。
## 2026-12-25 · 第 563 轮（第 676 轮）— XLSX引号字面量双引号转义（v0.674.0）

### 本轮完成

- xlsxQuotedNumberLiterals改循环解析quoted，连续""追加一个引号，单个引号关闭；formatsQuotedLiteralPrefixAndSuffixInNumberPatterns增0.00" in """→1234.50 in "断言，总测试仍174。174单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.674.0（versionCode 675）已发布：workflow run `51635444607` 成功；latest manifest 0.674.0（code 675，size 11985078，sha256 f2c3a2da…）；174单测/assemble/lint。仅JVM。
## 2026-12-25 · 第 564 轮（第 677 轮）— XLSX双引号字面量解析后clean复核（v0.675.0 docs-only）

### 本轮完成

- 停1daemon→clean test assemble lint成功15s/54tasks/26exec/28cache/tests174；clean APK重启ui-smoke22 PASS/exit0。无app代码；ROLE-AUDIT185/177/8。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.675.0（versionCode 676）已发布：workflow run `51637134392` 成功；latest manifest 0.675.0（code 676，size 11985078，sha256 c630fb54…）；docs-only，174单测/assemble/lint。
## 2026-12-25 · 第 565 轮（第 678 轮）— XLSX escaped currency JVM断言（v0.676.0）

### 本轮完成

- recognizesAdditionalCommonCurrencySymbolsWithoutDuplicatingQuotedOnes增2断言：\$#,##0→$1,234；\₫#,##0.00→₫1,234.50；总测试仍174。仅测试/文档无app代码；174单测/assemble/lint；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.676.0（versionCode 677）已发布：workflow run `51638110835` 成功；latest manifest 0.676.0（code 677，size 11985074，sha256 ecb60c03…）；174单测/assemble/lint；ui-smoke22沿用未变app基线。
## 2026-12-25 · 第 566 轮（第 679 轮）— 清理重复死分支+隔夜重启设备（v0.677.0）

### 本轮完成

- 删除xlsxCleanNumberPattern冗余不可达if（行为不变）；emulator/Host隔夜退出，重启emulator25s、adb reverse、确认Host401、install APK后ui-smoke22 PASS/exit0（这次banner terminal分支不是cleared）。174单测/assemble/lint；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.677.0（versionCode 678）已发布：workflow run `51689303382` 成功；latest manifest 0.677.0（code 678，size 11985074，sha256 c4045431…）；174单测/assemble/lint。
## 2026-12-25 · 第 567 轮（第 680 轮）— XLSX locale括号货币符号解析（v0.678.0）

### 本轮完成

- xlsxCurrencySymbol增[$...]解析：[$开头收集到-或]为symbol，不再被占位$误命中；无$括号仍跳过。新readsCurrencySymbolFromLocaleBracketInsteadOfPlaceholderDollar总174→175：€/¥/USD/$前缀渲染。测试模板字符串$USD/$$编译错后改转义通过。175单测/assemble/lint；安装重启ui-smoke22 PASS；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/README/CHANGELOG/STATUS；v0.678.0（versionCode 679）已发布：workflow run `51690451049` 成功；latest manifest 0.678.0（code 679，size 11985078，sha256 e9501ca5…）；175单测/assemble/lint。仅JVM。
## 2026-12-25 · 第 568 轮（第 681 轮）— XLSX locale括号货币解析后clean复核（v0.679.0 docs-only）

### 本轮完成

- 停1daemon→clean test assemble lint成功19s/54tasks/26exec/28cache/tests175；clean APK重启ui-smoke22 PASS/exit0。无app代码；ROLE-AUDIT185/177/8。CHECKPOINT补记；README/CHANGELOG/STATUS；v0.679.0（versionCode 680）已发布：workflow run `51691792792` 成功；latest manifest 0.679.0（code 680，size 11985078，sha256 e2fd8f2b…）；docs-only，175单测/assemble/lint。
## 2026-12-25 · 第 569 轮（第 682 轮）— 真机XLSX locale bracket货币验证（v0.680.0 docs-only+截图）

### 本轮完成

- 重启emulator20s、Host401、reverse；旧会话404致ui-smoke部分失败（terminal/search等过，history相关内容未过；不记PASS）。文件列表可用，openpyxl numfmt-probe3.xlsx真机LocaleCurrency显示€1,234.50/¥1,234/USD1,234/$1,234/($1,234.50)全部符合；截图xlsx-locale-currency-real-1080.png90157B sha150b02da…。probe删除；175单测/assemble/lint；ROLE-AUDIT185/177/8。更新XLSX-NUMBER-FORMATS/CHECKPOINT/README/CHANGELOG/STATUS；v0.680.0（versionCode 681）已发布：workflow run `51754680474` 成功；latest manifest 0.680.0（code 681，size 11985078，sha256 98d37411…）；docs-only+截图，175单测/assemble/lint；待环境恢复复跑smoke。
