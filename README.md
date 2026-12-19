# DSH Web Native（Android）

用 Kotlin + Jetpack Compose 原生复刻 DSH 网页手机版（基准版本 0.3.0-rc.4）的全部页面、视觉与交互动效。
不是 WebView 套壳；不改动 `dsh-mobile-src`（Whaleness）与 DSH 安装目录。

## 当前状态

- 独立工程已建立并构建通过（AGP 8.7.3 / Kotlin 2.0.21 / Compose BOM 2024.12.01 / compileSdk 36 / minSdk 26）。
- 已安装到 `emulator-5554`（设为 1170×2532 / 480dpi = 390×844dp）并逐屏截图对照。
- **聊天会话页 v1 已落地**：深色真实 token、顶部栏 + 标签、消息区（用户气泡 / 停止行 / 过程摘要 / 错误块 / 目标条）、输入区（卡片、权限、模型、发送、统计 dock）；图标由线上 SVG sprite 转成 Compose `ImageVector`。
- 对照结果：390×844 下与 `07-chat-dark.png` 平均绝对差 12.47 / 9.6% 像素 >24。整体几何与颜色对齐，仍存在字体度量、个别行 1–4dp 的纵向偏差。
- **交互 v2 已接**：`ChatUiState` 状态模型 + 可编辑输入框（ImeAction.Send）、发送按钮启用态；权限菜单（3 项，选项切换、对勾）；模型菜单（暂无可用模型，触发按钮蓝描边）；复制按钮写剪贴板；无模型提交→打开模型菜单。6 条单测通过。
- 轨迹页、动效、Markdown/工具卡、真实 DSH 数据接入仍未完成。
- 本轮产物：`docs/CHAT-INVENTORY.md`、`docs/reference/android-screens/chat-v2*.png`、`docs/reference/screens/08..11-*.png`、`docs/reference/compare/chat-v1-*.png`。
- **发布与在线升级**：公共仓库 <https://github.com/ctomall/dsh-web-native>；v0.4.0 / v0.4.1 已通过 GitHub Actions 发布，应用内「发现新版本 → 一键升级 → 系统安装器」实测走通。发版/升级说明见 `docs/RELEASE.md`、CHANGELOG.md。

## 参考环境（只在本地用于对照）

DSH Web GUI 需要启动 token。为了避免干扰用户正在使用的 Desktop host，参考截图使用**隔离的 DSH_HOME** 起了一个参考 `dsh web`：

- 隔离 home：`.tmp/dsh-ref-home`
- 端口：`http://127.0.0.1:53999`
- 启动方式（在 workspace 根目录）：
  `DSH_HOME=.tmp\dsh-ref-home DSH_NODE_EXECUTABLE="D:\deepseek\DeepSeek Harness.exe" ELECTRON_RUN_AS_NODE=1 <dsh>/lib/bin.js web --no-open --port 53999`
  （在 PowerShell 中设置 `$env:DSH_HOME`、`$env:ELECTRON_RUN_AS_NODE='1'` 后调用。）
- 参考数据：复制了用户 `~/.dsh` 中若干近期会话、`storages/workspace.json` 与 projection cache 到隔离 home；没有复制真实 profile 之外的凭据。
- 参考浏览器：headless Chrome，CDP 端口 `9333`，Chrome profile 在 `.tmp/dsh-web-ref/chrome-profile`。
- 移动视口：390×844 CSS px，DPR 3，Android Chrome UA；`Emulation.setDeviceMetricsOverride` + touch。
- 注意：DevTools 连接关闭后 emulation 会被重置，每一步都要重新 `setMobile(390, 844, 3)`。

### 源码参考

从安装 asar 导出到 `.tmp/dsh-web-ref/packages`（只读参考）：
- 74 个 `dsh-client-ui-*` 包（约 1546 个源文件、24.6 万行，含 CSS）
- `dsh-web-app` / `dsh-web-frontend` / `dsh-host-authentication-token` / `dsh-host-authentication-desktop` / `dsh-host-webserver` / `dsh-api-remote-access` / `dsh-web`
- 主题 token：`dsh-client-ui-theme/src/styles/design-platform.css`（暗/亮两套 CSS 变量）
- 手机断点：大量 `@media (max-width: 767px)`；另有 720 / 600 / 480 / 760px 的局部断点

### 截图工具

`.tmp/dsh-web-ref/tools/`（已归档一份到 `docs/reference/capture-tools/`）：
- `cdp.mjs`：最小 CDP 封装（connect / send / evaluate / screenshot / setMobile）。
- `init-ref.mjs`：首次带 token 打开参考页。
- `step-reload.mjs`：重载并截图。
- `step-explore-home.mjs`：关闭弹窗、截空首页、打开侧边栏。
- `step-sidebar2.mjs`：重载后关弹窗、开侧边栏。
- `step-open-session.mjs <会话标题> <输出名>`：从展开的侧边栏点击会话并截图。
- `eval-ref.mjs <表达式文件> [截图名]`：执行一段 DOM 表达式并可选截图。
- `measure-chat.mjs chat`、`probe-chat.mjs`、`probe-chat2.mjs`：抓 DOM 几何 / 计算样式 / 主题变量。
- `collect-icons.mjs` + `gen-icons.mjs`：抽取线上 SVG sprite 并生成 `DshIcons.kt`。

测量数据在 `docs/reference/measurements/`：`chat-metrics.json`、`chat-probe*.json`、`chat-dom.html`、`icons-used.json`。

基准截图在 `docs/reference/screens/`（均为 390×844 @3x）：

| 文件 | 画面 |
| --- | --- |
| `01-preview-notice-dark.png` | 预览版说明弹窗 |
| `02-onboarding-modal-dark.png` | 「开始使用」弹窗 |
| `03-home-empty-dark.png` | 手机空首页（新会话） |
| `04-sidebar-first-dark.png` | 侧边栏（初始） |
| `05-workspace-list-dark.png` | 侧边栏（工作区列表） |
| `06-workspace-expanded-dark.png` | 展开「默认工作区」后的会话列表 |
| `07-chat-dark.png` | 聊天会话页（含消息、目标条、输入区、统计条） |

## 构建 / 运行

```powershell
cd dsh-web-android
.\gradlew.bat :app:assembleDebug --console=plain
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n dev.dsh.webnative.debug/dev.dsh.webnative.MainActivity
```

一步构建 + 安装 + 截图（自动把模拟器设为 390×844dp）：

```powershell
.\tools\screenshot.ps1 -Name chat
```

对照（需要带 Pillow、numpy 的 Python）：

```powershell
python .\tools\compare_screens.py `
  docs\reference\screens\07-chat-dark.png `
  docs\reference\android-screens\chat-v1.png `
  .tmp\chat-compare
```

> debug 构建会隐藏系统栏（状态栏 / 导航栏），以便与无系统栏的 390×844 网页视口逐像素对照；
> release 构建没有隐藏。对比前先确认模拟器已设 `wm size 1170x2532`、`wm density 480`。
> 首次进入全屏会有 Android “Viewing full screen” 确认条；模拟器上已设
> `settings put secure immersive_mode_confirmations confirmed` 并点过 Got it。

模拟器：AVD `pocket2`（Pixel 6，1080×2400，420 dpi，Android 16 / API 36），headless 启动。
截图请用 `adb shell screencap -p /sdcard/x.png` + `adb pull`，不要把 `adb exec-out` 重定向进 PowerShell 文本管道（会损坏 PNG）。

## 工程结构

- `app/src/main/java/dev/dsh/webnative/MainActivity.kt`：edge-to-edge Activity
- `app/src/main/java/dev/dsh/webnative/ui/theme/Theme.kt`：暗色真实 alias token（`DshColors`）
- `app/src/main/java/dev/dsh/webnative/ui/chat/ChatScreen.kt`：聊天会话页 v1（静态样例）
- `app/src/main/java/dev/dsh/webnative/ui/icons/DshIcons.kt`：44 个线上 sprite 图标（自动生成）
- `app/src/main/java/dev/dsh/webnative/ui/icons/DshPermissionIcons.kt`：权限图标（源自 PermissionIcon.tsx）
- `app/src/main/java/dev/dsh/webnative/ui/sidebar/SidebarDrawer.kt`：手机端侧边栏抽屉 v1（280px，实测布局）
- `app/src/main/java/dev/dsh/webnative/ui/icons/DshBrand.kt`：官方鲸鱼标（线上 SVG 生成）
- `app/src/main/java/dev/dsh/webnative/update/UpdateController.kt`、`UpdateDialog.kt`：GitHub 在线升级
- `tools/screenshot.ps1`、`tools/compare_screens.py`：构建/截图/对照工具
- `docs/CHAT-INVENTORY.md`：聊天页拆解与当前差距
- `docs/SIDEBAR-INVENTORY.md`：侧边栏拆解
- `docs/HOME-INVENTORY.md`：首页空态拆解
- `docs/CHAT-MORE-INVENTORY.md`：聊天页「更多操作」菜单拆解
- `docs/BACKEND-RESEARCH.md`：DSH Web RPC / 认证 / session/list 实测（接入起点）
- `docs/BACKEND-INTEGRATION.md`：真实 session/list 接入记录（v0.11.0）
- `docs/BACKEND-CONNECT-UI.md`：原生连接 DSH 对话框与 token→cookie 换票（v0.12.0）
- `docs/BACKEND-PROJECTIONS.md`：真实 projections → GoalBar / stats / 标题 / 权限（v0.13.0）
- `docs/BACKEND-TIMELINE.md`：真实 session/page → 时间线映射（v0.14.0）
- `docs/BACKEND-SESSION-SWITCH.md`：切换会话重载 + 动态标题 / GoalBar 显隐（v0.15.0）
- `docs/MARKDOWN.md`：真实消息 Markdown 渲染（v0.16.0）
- `docs/BACKEND-SEND.md`：真实发送 session/prompt 与轮询刷新（v0.17.0）
- `docs/AUTOMATION-INVENTORY.md`：自动化任务页（空状态）v1（v0.18.0）
- `docs/PLUGINS-INVENTORY.md`：插件页 v1（v0.19.0）
- `docs/SETTINGS-INVENTORY.md`：账号菜单 + 设置页 v1（通用设置上半部，v0.20.0）
- `docs/SETTINGS-INVENTORY.md`：设置页通用设置全部补齐（v0.21.0 补充节）
- `docs/SETTINGS-INVENTORY.md`：设置「模型」tab v1 + tab 切换（v0.22.0 补充节）
- `docs/SETTINGS-INVENTORY.md`：设置「远程连接」tab v1（v0.23.0 补充节）
- `docs/SETTINGS-INVENTORY.md`：设置「Agent 预设」tab v1（v0.24.0 补充节）
- `docs/BACKEND-LOADING.md`：会话历史加载/失败状态（v0.25.0）
- `docs/BACKEND-CREATE.md`：真实「新会话」创建（v0.26.0）
- `docs/BACKEND-CANCEL.md`：发送中 Stop / 取消生成（v0.27.0）
- `docs/BACKEND-MODELS.md`：真实模型目录 + session/selectModel（v0.29.0）
- `docs/SIDEBAR-SEARCH.md`：侧栏会话搜索 + 打开刷新 + 真实 Session ID 复制（v0.30.0）
- `docs/TRAJECTORY-INVENTORY.md`：聊天页「轨迹」tab v1（v0.31.0）
- `docs/RIGHT-SIDEBAR-INVENTORY.md`：右侧边栏「开始」页 v1（v0.33.0）
- `docs/SMOKE-v0.35.md`：v0.35.0 真机全流程冒烟 + 屏幕录制
- `docs/WORKSPACE-FILES-INVENTORY.md`：右侧边栏「工作区文件」浏览器 v1（v0.37.0）
- `docs/FINAL-STATUS-40.md`：40 轮结束时的真实状态与未完成清单（v0.40.0）
- `docs/BACKEND-REALTIME.md`：WebSocket 实时事件接入 v1（v0.41.0）
- `docs/SMOKE-v0.46.md`：工作区文件预览「加载更多」真机验收（v0.46.0）
- `docs/RIGHT-SIDEBAR-TERMINAL.md`：右侧边栏「新建终端」v1（v0.47.0）
- `docs/SESSION-SEARCH.md`：侧栏会话搜索（标题 + session/search 内容命中）v1（v0.49.0）
- `docs/SESSION-RENAME.md`：会话重命名 v1（v0.50.0）
- `docs/SETTINGS-ACTIONS.md`：通用设置真实读写 v1（v0.51.0）
- `docs/TRAJECTORY-DETAIL.md`：轨迹行详情弹层 v1（v0.57.0）
- `docs/HOME-SEND.md`：Home 首屏输入发送到真实新会话（v0.59.0）
- `docs/SESSION-LOG-EXPORT.md`：Chat 更多菜单下载 Session 日志 JSON（v0.64.0）
- `docs/SMOKE-v0.65.md`：45 秒真机录屏冒烟（v0.65.0）
- `docs/THEME.md`：真实明暗主题 v1（v0.68.0）
- `docs/SESSION-FORK.md`：Chat 更多菜单创建分支会话（v0.71.0）
- `docs/SESSION-RESTORE.md`：启动恢复上次选中会话（v0.73.0）
- `docs/CHAT-COPY-FEEDBACK.md`：Chat 更多菜单复制反馈（v0.75.0）
- `docs/HOME-RIGHT-SIDEBAR.md`：Home 顶部右侧边栏按钮（v0.77.0）
- `docs/RIGHT-SIDEBAR-NEW-TAB.md`：右栏新建标签页 + 按钮（v0.78.0）
- `docs/COMPOSER-ATTACH-BUTTON.md`：Composer ＋ 插入 @ v1（v0.79.0）
- `docs/STATUS-80.md`：v0.80 里程碑状态与剩余缺口
- `docs/MODEL-MENU-FALLBACK.md`：模型菜单设置 fallback（v0.81.0）
- `docs/LOAD-EARLIER.md`：Chat 手动加载更早消息（v0.83.0）
- `docs/WORKSPACES-REAL.md`：Home 工作区选择器接真实 baseline（v0.86.0）
- `docs/FEEDBACK-ACTION.md`：Chat 更多菜单反馈动作（v0.88.0）
- `docs/STATUS-90.md`：v0.90 里程碑状态与剩余缺口
- `docs/RELEASE.md`：一步一版本发布与在线升级
- `docs/MOTION.md`：线上过渡规则与安卓落实记录
- `docs/PROGRESS.md`：逐轮进度与下一步
