# DSH Web Native（Android）

用 Kotlin + Jetpack Compose 原生复刻 DSH 网页手机版（基准版本 0.3.0-rc.4）的全部页面、视觉与交互动效。
不是 WebView 套壳；不改动 `dsh-mobile-src`（Whaleness）与 DSH 安装目录。

## 当前状态（v0.680.0，第 569 轮）

- 独立 Kotlin + Jetpack Compose 原生工程（AGP 8.7.3 / Kotlin 2.0.21 / Compose BOM 2024.12.01 / compileSdk 36 / minSdk 26），不是 WebView；不改 DSH 安装目录或 dsh-mobile-src。
- 已实现：Chat 真实时间线（session/list→projections→page 分页、手动加载更早）、Markdown、错误块、工具调用详情卡（过程摘要「N 项 ›」→ dialog 看参数/结果/失败，可展开收起）、GoalBar/StatsDock（phase+activation 标签、暂停/恢复、编辑含 maxGoalRounds、清除、防连点）、Composer（发送/Stop/草稿/复制、@ 提及选择器：fileReferences/list + sessionReferenceResolver/candidates、/ 指令选择器 commands/list、附件上传 fileUploads/upload → session/prompt file receipt（图片走 inline image）、commands/execute 发送 / 指令、draft mention/slash 高亮）、权限与模型菜单、更多菜单（Markdown/Session ID 复制、Session 日志导出、fork 分支会话（含完成行「分支」atSeq 精确裁切）、反馈）、session/follow WS 实时事件 + 退避重连、Home 新会话发送、模式→agentPreset、真实工作区 baseline + workspace/follow 持续增量（置顶/归档外部变更实时）与 cwd 选择、本地会话/模式/工作区恢复。
- 设置：settings/describe 回填通用开关/下拉、ui-theme 真实浅/深主题与 fontSize 缩放、API key credentials 保存/移除；Agent 预设 tab 读 agentPresets/list，「新任务默认」写 settings/update agent-preset-registry.selectedDefault；「打开配置文件」Dialog 展示 settings/describe 只读 JSON；模型 tab 列表读 llm-deepseek.models，可添加（id/name）与删除（settings/update）；远程连接「设备管理」读 deviceHub/list 真实设备行；模型菜单在 catalog 为空时用 llm-deepseek 设置模型 fallback（无路由时提示配置 API key）。
- 右侧边栏：工作区文件浏览/搜索、目录与当前预览文件 `workspaceFiles/changes` watch 自动刷新、文本预览分页、图片预览（multipart `workspaceFiles/readBytes` → BitmapFactory，显示宽高/字节；SVG 走 AndroidSVG → Bitmap；HEIC/HEIF/AVIF 交系统 BitmapFactory）与已知二进制容器的「暂不支持预览」占位、新建终端（terminalCreate/attach、IME 发送、xterm 风格键条 Esc/Tab/Ctrl+C/方向键、idle snapshot 刷新、terminal/close）、开始页 terminal/list「继续已有终端」列表→重新 attach、新建标签页回开始。
- 轨迹：详情 dialog + 复制。
- 会话管理：侧栏会话行 … 菜单（置顶/取消置顶、重命名、归档/取消归档），置顶排前带 pin 标记，已归档收进可展开的「已归档（N）」区，归档前确认。
- 工作区：侧栏改用真实 workspace/follow baseline 列表；每行 … 菜单可「重命名工作区 / 删除工作区」（确认框参考文案）；默认工作区行的「在…中新建会话」图标用该工作区 path 作为 cwd 新建会话；菜单还可上移/下移（insertBefore）。
- 发布：每步一版本，GitHub Actions 自动构建签名 APK 与 update.json；当前 v0.680.0 / versionCode 681（v0.680.0 及以前均已发布）。app 内可检查更新、下载、调用系统安装器。
- 测试：175 条 JVM 单测；`assembleDebug` 通过；各轮截图/录屏在 docs/reference/，逐轮记录在 docs/PROGRESS.md。v0.92 QA：公开 v0.91 APK 下载 size 11,465,318 与 sha256 均与 update.json 一致（docs/QA-92.md）。
- 真实模型链路已验证（隔离参考 host 设置 DEEPSEEK_API_KEY）：models/catalog 2 模型、成功回答、7 段 text-delta 流、切到 DeepSeek-V4-Pro 后回复 OK；见 [docs/REAL-MODEL-VERIFICATION.md](docs/REAL-MODEL-VERIFICATION.md)。
- **仍未完成**：设置快捷键编辑 / DeepSeek 账号导入（v0.368 已支持上传 ZIP；v0.415 自动刷新；v0.416 字节进度；v0.417 上传可取消；v0.431 账号导入客户端接入但未登录只验 signed-out，成功路径/登录UI未做）/ 添加模型提供商 / 语言切换；文件 TIFF、xls 等（PDF/DOCX/PPTX/XLSX/ODF 文本与多标签已做）；终端复杂grapheme簇/完整VT/真机ANSI核对（v0.413常见BMP宽字、v0.421代理emoji两列、v0.425自动换行与?7h/l、v0.426水平Tab制表位、v0.443 NFC组合重音+组合记号/变体选择符/ZWJ零宽）；固定 Ctrl + 粘滞 A–Z/Space 等 + 5s 超时 + 失焦取消、exitCode 筛选、terminal/watch 已做；插件高级能力（v0.252.0 本地 dshprobe bundle 真机成功安装 applied/installed1→移除 confirmed→removeBundle applied/installed0 已做；仍缺 requestId 进度/取消、registry/approvedBuilds/saveExact UI、本地文件选择器、readOnlyReason）；工具每类型独立卡（read_image 图像预览 v0.235.0 已做；badge、diff helper、pretty 参数、复制已做）；错误态/无障碍（dark 35 屏含小屏+1.3 极端矩阵与安装对话框、UI 冒烟 14 PASS、正常速度开启 1 中间帧已做）。最新诚实清单见 [docs/ACCEPTANCE-SUMMARY.md](docs/ACCEPTANCE-SUMMARY.md)、[docs/HANDOFF-2026-12-20.md](docs/HANDOFF-2026-12-20.md)；STATUS-137 较旧；session 删除 remote 缺口 retire 见 [docs/SESSION-DELETE-TRIAGE.md](docs/SESSION-DELETE-TRIAGE.md)。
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
- `docs/PLUGIN-INVENTORY.md`：插件页接真实 pluginInventory/list 清单（v0.161.0）
- `docs/PLUGIN-TOGGLE.md`：插件页启用/禁用 pluginManager/setPluginEnabled（v0.162.0）
- `docs/PLUGIN-BUNDLES.md`：插件页真实插件包清单 pluginManager/listBundles（v0.163.0）
- `docs/PLUGIN-BUNDLE-TOGGLE.md`：插件页 bundle 启用/禁用 setBundleEnabled（v0.164.0）
- `docs/PLUGIN-REFRESH.md`：插件页刷新按钮真实重新拉取（v0.172.0）
- `docs/PLUGIN-SEARCH.md`：插件页搜索 / 过滤插件与插件包（v0.173.0）
- `docs/FILE-TABS.md`：右侧文件面板多文件标签（v0.165.0）
- `docs/PDF-PREVIEW.md`：文件预览 PDF 渲染（v0.166.0）
- `docs/DOCX-PREVIEW.md`：文件预览 DOCX 文本提取（v0.167.0）
- `docs/DOCX-TABLE-PREVIEW.md`：DOCX顶层表格按行输出单元格以「|」连接（v0.456.0 真机2×2表 A1/B1/A2/B2+截图）
- `docs/DOCX-COMMENTS-PREVIEW.md`：DOCX word/comments.xml 解析作者/initials/date+文本，commentReference 原位 [批注id]（v0.486/v0.489/v0.510 真机+截图）
- `docs/DOCX-NOTES-PREVIEW.md`：DOCX footnotes/endnotes.xml 可选part提取脚注/尾注文本、跳过separator，正文 footnoteReference/endnoteReference 显示 [id]（v0.487–488 真机+截图）
- `docs/DOCX-HYPERLINKS.md`：DOCX 主文档 hyperlink r:id→document rels Target / w:anchor，#anchor 回退，追加文本「—— 超链接 ——」区（v0.514.0 真机+截图）
- `docs/DOCX-IMAGE-DESCRIPTIONS.md`：DOCX 主文档 wp:docPr descr/title 图片替代文字追加「—— 图片说明 ——」区（v0.533.0 真机+截图）
- `docs/DOCX-HEADER-FOOTER-PREVIEW.md`：DOCX headerN/footerN 可选part按编号提取页眉/页脚文本追加对应区（v0.493.0 真机+截图）
- `docs/XLSX-CELL-COMMENTS.md`：XLSX xl/comments*/comment*.xml 旧式单元格批注按 cell ref+作者+文本追加「—— 单元格批注 ——」，并按 sheet rels 标出归属工作表（v0.494/v0.509 真机+截图）
- `docs/XLSX-PHONETIC-RUNS.md`：XLSX sharedStrings 与 inlineStr 均跳过 rPh 注音 run，富文本普通 t 保留（v0.499/v0.500 真机東京/大阪/Tokyo+截图）
- `docs/XLSX-HYPERLINKS.md`：XLSX sheet rels hyperlink 目标按单元格引用追加「—— 超链接 ——」区，支持display显示标签和不带关系的内部 location（v0.505/v0.507/v0.512 真机+截图）
- `docs/XLSX-HIDDEN-SHEETS.md`：XLSX workbook sheet/@state hidden/veryHidden 时标题追「（隐藏）」仍输出文本（v0.513.0 真机+截图）
- `docs/XLSX-IMAGE-DESCRIPTIONS.md`：XLSX drawing 内 pic/cNvPr descr/title 图片替代文字追加「—— 图片说明 ——」区（v0.543.0 真机+截图）
- `docs/ODS-SHEET-NAMES.md`：ODS table/@table:name 输出真实工作表名（销售数据/Summary），缺失回退序号（v0.518.0 真机+截图）
- `docs/ODS-HIDDEN-SHEETS.md`：ODS table:display=false 标题追「（隐藏）」仍输出文本（v0.521.0 真机+截图）
- `docs/ODS-HYPERLINKS.md`：ODS text:a xlink:href 目标按表名+链接文字追加「—— 超链接 ——」区（v0.522.0 真机+截图）
- `docs/ODT-HYPERLINKS.md`：ODT/ODP 段落 text:a xlink:href 目标追加文本「—— 超链接 ——」区（v0.525.0 真机ODT+截图）
- `docs/ODT-IMAGE-DESCRIPTIONS.md`：ODT/ODP draw:frame 内 svg:desc/title 图片替代文字追加「—— 图片说明 ——」区（v0.535.0 真机ODT+截图）
- `docs/XLS-SPREADSHEETML.md`：旧式 .xls 若为 XML Spreadsheet 2003 则按工作表/行解析（ss:Index补空列，每表200非空行）；OLE/BIFF 二进制诚实回退提示（v0.536.0 真机XML+二进制回退+截图，仍不支持BIFF）
- `docs/ODS-TYPED-FALLBACK.md`：ODS 无 text:p 时 boolean→TRUE/FALSE、percentage→25.5%，新增4断言单测（v0.530.0 真机+截图）
- `docs/ODS-IMAGE-DESCRIPTIONS.md`：ODS 表格 draw:frame 内 svg:desc/title 图片替代文字，alt 不混入单元格，追加「—— 图片说明 ——」区（v0.540.0 真机+截图）
- `docs/TERMINAL-CURSOR-WIDTH.md`：终端CSI C/G/H/f在columns>0时按宽度截断，前移/绝对列会补空格（v0.523.0 3单测+ui-smoke terminal回归）
- `docs/TERMINAL-CURSOR-SAVE.md`：终端 ESC 7/ESC 8（DECSC/DECRC）保存恢复行列，与CSI s/u共用槽（v0.527.0 2断言单测+terminal回归）
- `docs/TERMINAL-ESC-INDEX.md`：终端 ESC D（IND下移保留列）/ ESC E（NEL下移归零）/ ESC M（RI上移或顶行向下滚屏），3+2断言单测（v0.528–529 terminal回归）
- `docs/TERMINAL-RIS.md`：终端 ESC c（RIS）清屏/行列归零/恢复autoWrap/退出alt屏，3断言单测（v0.531.0 16 PASS回归）
- `docs/TERMINAL-REAL-ANSI.md`：真机终端 PowerShell 输出 ESC c/NEL/CUF/DECSC-DECRC/IND 实屏验证+截图（v0.538.0）
- `docs/TERMINAL-REP.md`：终端 CSI `b` 重复前一可打印字符（默认1/计数/SGR后/宽字换行/代理对/无前字符），抽emitPrinted，154单测（v0.607.0）
- `docs/TERMINAL-C1-CONTROLS.md`：终端 8-bit C1 CSI/OSC/ST/IND/NEL/RI 先映射为 ESC 形式，复用现有状态机（155单测；v0.608.0）
- `docs/TERMINAL-TAB-STOPS.md`：终端 CSI I/Z 前后跳Tab，支持 ESC H(HTS)/CSI g(TBC) 自定义清默认、RIS恢复默认；165单测（v0.629.0）
- `docs/TERMINAL-STRING-CONTROLS.md`：终端 DCS/SOS/PM/APC 控制字符串（ESC P/X/^/_ … BEL或ST）及 C1 0x90/98/9E/9F 映射后清除，157单测（v0.613.0）
- `docs/TERMINAL-C0-PADDING.md`：终端 raw NUL/DEL 填充忽略（161单测；不影响内部宽字占位U+0000；v0.618.0）
- `docs/TERMINAL-VT-MATRIX.md`：截至v0.623 terminalPlainText支持矩阵（基础、C1、CSI、ESC/OSC/DCS、REP/CHT-CBT、明确未支持项与真实PTY限制；163单测）
- `docs/TERMINAL-HPR-VPR.md`：CSI a HPR、CSI e VPR、CSI ` HPA 光标定位别名，默认1/宽度约束；总测试165→167（v0.643.0）
- `docs/TERMINAL-INSERT-MODE.md`：CSI 4h/4l ANSI IRM 插入/替换模式，宽字右移/RIS复位；总测试167→168（v0.647.0）
- `docs/TERMINAL-SEARCH.md`：终端搜索高亮、上一处/下一处与当前项、近似自动滚动、Aa区分大小写、.*正则(无效表达式提示)；真机LINE42远距滚动/正则3匹配等；ROLE-AUDIT185/177/8（v0.656.0）
- `docs/REAL-PTY-VERIFICATION.md`：真实 PTY 验收复现法（临时 ADBKeyboard、encoded PowerShell、输出/截图哈希、C1 限制、测后清理）
- `docs/UI-SMOKE-CLEARED-TERMINAL.md`：ui-smoke terminal断言兼容Clear-Host后无banner终端（终端+Ctrl+C+关闭终端标签+提示符>），修复真实PTY验收后误报（v0.639.0）
- `docs/TERMINAL-UNKNOWN-ESC.md`：未知 ESC 序列（含中间0x20–2F/final0x30–7E如ESC H/ESC#8）通用消费，不让final字节泄漏成文字；164单测（v0.625.0）
- `docs/TERMINAL-REVERSE-INDEX.md`：ESC M 顶行 RI 改为插入空行保留旧内容（非显式滚动区），真机实屏 TOP/R0/R1/R2/MREADY+截图校验（v0.539.0）
- `docs/UI-SMOKE-RETRY.md`：tools/ui-smoke.mjs dump()最多3次尝试，首错自动重启SystemUI+等待，DSH_SMOKE_NO_UIAUTO_HEAL可禁用（v0.532.0 正常路径16 PASS）；v0.559 restart等待500ms、两次OK稳定+1500ms再tap
- `docs/FILE-PREVIEW-COPY.md`：文件预览顶栏「复制文本」按钮，复制已加载loadedText到Android剪贴板（终端粘贴实测两行），截图+16 PASS（v0.542.0）；v0.558 未加载完时按钮/Toast标「复制已加载/还有更多未加载」+截图
- `docs/OFFLINE-ERROR-RECOVERY.md`：断开adb reverse后重启真机 dump 加载会话失败+点此重试，恢复reverse点击重试→OK；重试链接加Role.Button；v0.550 将连接失败映射为简短中文提示并真机验证恢复（截图+16 PASS）
- `docs/PERMISSION-AUTO-CAPABILITY.md`：只读RPC permissionPresets/catalog 返回仅read-only/workspace-write/danger-full-access，无auto；当前Host不提供auto，暂不硬加（v0.549.0）
- `docs/PERMISSION-AUTO-GATED.md`：权限菜单改按Host catalog显示；AutoReview(auto)映射/EXP确认框已实现，但当前Host仍只3项，真机日志catalog ok3+dump3按钮无auto（v0.562.0 截图+16 PASS）；v0.563 移植auto专用medium图标，临时强制debug验EXP四菜单/风险确认/未勾选禁用/确认后Host拒绝并回滚（强制改动未发布）
- `docs/AUTO-REVIEW-DENIAL.md`：AutoReviewDeniedError/AUTO_REVIEW_DENIED 结构化拒绝在工具详情/导出文本中本地化为「Auto review 已拒绝」+「工具未执行。原因：…」（reason换行归一/缺失回退），普通错误不变；新增2测试总143；未制造真机denial记录（v0.568.0）
- `docs/CHAT-BUTTON-SEMANTICS.md`：ChatScreen 权限/导航/菜单触发和工具详情展开/收起补Role.Button（v0.571.0）；v0.578 余下可点击操作也补齐，最终35/37行带Role.Button，仅2个弹层scrim无role（143单测/ui-smoke16）
- `docs/RIGHT-SIDEBAR-SEMANTICS.md`：RightSidebarContent 全部22个clickable补角色（终端筛选/文件tab用Role.Tab，其余按钮Role.Button，含文件tab/终端的关闭新建、搜索清空、加载更多、终端键/发送等）；行为坐标视觉不变（v0.572.0 143单测/ui-smoke16）
- `docs/SETTINGS-BUTTON-SEMANTICS.md`：SettingsContent 33个clickable中28个带Role.Button（配置/关闭/字体步进/模型提供商操作/展开删除/复制连接/预设选择等）；5个遮罩/无动作装饰刻意不加，行为视觉不变（v0.573.0 143单测/ui-smoke16）
- `docs/SIDEBAR-DRAWER-SEMANTICS.md`：SidebarDrawer 26个clickable中25个带Role.Button（新建/导航/搜索清空/重命名/归档/删除/工作区/会话行及菜单/底部更多等）；仅抽屉吞点击背景保留无role，行为视觉不变（v0.574.0 143单测/ui-smoke16）
- `docs/AUTOMATION-SEMANTICS.md`：AutomationContent 全部22个clickable补角色（筛选标签Role.Tab；新建/任务操作/历史/编辑/频率等21个Role.Button），行为视觉不变（v0.575.0 143单测/ui-smoke16）
- `docs/PLUGINS-SEMANTICS.md`：PluginsContent 全部18个clickable补Role.Button（帮助/加载更多/安装取消确认/包启用切换/刷新添加/移除/示例行等）；新增Role import，行为视觉不变（v0.576.0 143单测/ui-smoke16）
- `docs/TRAJECTORY-SEMANTICS.md`：TrajectoryContent 全部4个clickable补Role.Button（只看工具筛选/轨迹行/复制detail/关闭detail），行为视觉不变（v0.577.0 143单测/ui-smoke16）
- `docs/CLICKABLE-ROLES-AUDIT.md`：tools/clickable-roles-audit.mjs扫描ui所有clickable/selectable/toggleable/combinedClickable，要求Role或明确8个非按钮例外；当前185个/177带role/8 intentional通过，并加入release.yml交互role语义审计（v0.580.0）
- `docs/SELECTED-STATE-SEMANTICS.md`：自动化筛选/右栏终端筛选/文件预览tab改selectable(selected,…Role.Tab)，轨迹「只看工具」改toggleable(value,Role.Checkbox)；真机dump selected=true、checkable=true；146单测/ui-smoke16（v0.584.0；隔夜Host停掉已重启恢复）
- `docs/TIFF-MULTIPAGE.md`：TIFF IFD 目录 pageCount；多页「共N页 · 第X/N页」+ 真正上一页/下一页（边界 disabled，越界 null；真机红/绿两页切换截图 tiff-pager-page1/2-1080.png；150单测）
- `docs/FILE-PREVIEW-RETRY.md`：文件预览读取失败显示错误+点此重试 Role.Button，watchReload重读并先重置loading/error；真机删除文件触发not-found→恢复文件点重试→正文/复制按钮回来；v0.546 将 not-found/连接超时/权限错误映射成简短中文文案（135单测）
- `docs/CONNECTION-ERROR-MESSAGES.md`：错误文案映射加401/凭证无效、DNS/拒绝连接/网络不可达；聊天连接失败状态和ConnectionDialog错误也复用映射（v0.554.0 单测/离线回归16 PASS）
- `docs/FILE-LIST-RETRY.md`：文件列表加载失败也用简短错误文案 + 点此重试 Role.Button{refreshKey++}；真机删目录→刷新→错误→重建目录点重试→inside.txt回来（v0.551.0 截图+16 PASS）；v0.552 搜索错误也映射+有连接才显示重试，离线时不显示无效重试
- `docs/PPTX-PREVIEW.md`：文件预览 PPTX 幻灯片文本提取（v0.168.0）
- `docs/PPTX-TABLE-PREVIEW.md`：PPTX顶层表格按行输出单元格以「|」连接、单元格多段落空格合并（v0.457.0 真机2×3表+截图）
- `docs/PPTX-SPEAKER-NOTES.md`：PPTX经slide rels提取notesSlide文本，body之外的页码占位跳过（v0.467.0 真机两行备注+截图）
- `docs/PPTX-SLIDE-ORDER.md`：PPTX按presentation.xml的sldIdLst顺序输出、标题用演示序号并标注隐藏页（v0.478.0/v0.479.0 真机+截图）
- `docs/PPTX-HYPERLINKS.md`：PPTX文本run的a:hlinkClick→slide rels Target 按幻灯片追加「—— 超链接 ——」区（v0.516.0 真机+截图）
- `docs/PPTX-IMAGE-DESCRIPTIONS.md`：PPTX p:pic 的 cNvPr descr/title 按幻灯片追加「—— 图片说明 ——」区（v0.534.0 真机+截图）
- `docs/XLSX-PREVIEW.md`：文件预览 XLSX 工作簿文本提取（v0.169.0）
- `docs/XLSX-COLUMN-ALIGNMENT.md`：XLSX按单元格r属性保留空列占位对齐（v0.458.0 真机A1| |C1| |E1+截图，2单测）
- `docs/XLSX-SCALAR-DISPLAY.md`：XLSX布尔1/0显示TRUE/FALSE、共享字符串/内联/错误值helper+真机（v0.459.0）
- `docs/XLSX-DATE-FORMATTING.md`：XLSX按cellXfs numFmt识别日期/时间并格式化serial，支持workbookPr date1904+1462天、[h]/[m]/[s]累计时长、英缩月名、m/d/yy(时间)与颜色/区域标记、完整月名/周几、日期/时间双引号/反斜杠字面量、中文时分秒、12/24小时token通用翻译（v0.462–561 真机+截图，12单测）
- `docs/XLSX-NUMBER-FORMATS.md`：XLSX百分比/千分位/货币/负数括号会计/零分区/文本第4分区/科学计数/分数格式、内置会计格式ID37–44、货币ID5–8负括号、转义/引号前后缀字面量且不误作数字控制符（v0.670.0，174测试）
- `docs/XLSX-SHEET-NAMES.md`：XLSX从workbook+rels取真实工作表名并按标签顺序输出（v0.465.0/v0.466.0 真机+截图）
- `docs/XLSX-ROW-GAPS.md`：XLSX缺失空行在预览输出「跳过 N 个空行」标记（v0.473.0 真机A1/A4/A7+截图，1单测总119）
- `docs/ODF-PREVIEW.md`：文件预览 OpenDocument（ODT/ODS/ODP）文本提取（v0.171.0）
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
- `docs/QA-92.md`：v0.92 公开 APK/哈希自洽 QA 快照
- `docs/HANDOFF-94.md`：第 94 轮交接文档（环境/已验能力/未做项/快速回归）
- `docs/SESSION-MODEL-RESET.md`：切换会话重置 selectedModel 显示（v0.97.0）
- `docs/STATUS-99.md`：第 99 轮最终状态快照
- `docs/FILE-SEARCH-TRUNCATION.md`：工作区文件搜索截断/不完整提示（v0.98.0）
- `docs/WORKSPACE-ADD-DIALOG.md`：Home/侧栏添加工作区对话框（v0.100.0；v0.437.0 侧栏头部+真机新工作区）
- `docs/SIDEBAR-TOP-MORE-VIEW.md`：侧栏顶部更多=账号菜单、滑杆=显示/隐藏已归档（v0.438.0 真机；归档行未验）
- `docs/RELEASE-RETRY.md`：Release workflow Gradle瞬时403/429自动退避重试（v0.451.0，最多4次，bash -n 通过）
- `docs/SIDEBAR-WORKSPACE-FILTER.md`：侧栏点击工作区按cwd过滤会话、再点清除，并设为新任务工作区（v0.446.0/v0.447.0）
- `docs/SIDEBAR-SEARCH-EMPTY.md`：侧栏搜索无结果提示「没有匹配的会话」+可点「清除搜索」（v0.461.0 真机）
- `docs/TERMINAL-FONTSIZE.md`：终端应用 ui-theme.terminalFontSize（v0.101.0）
- `docs/TERMINAL-WIDE-CHARS.md`：终端纯文本双宽字符占两列+编辑修复（v0.413.0 单测，尚未真机 ANSI）
- `docs/TERMINAL-KEYBAR.md`：终端 keybar 新增 Home/End/PgUp/PgDn/Ins/Del/Shift+Tab、Ctrl+方向、F1–F12（v0.273.0）
- `docs/CODE-FONTSIZE.md`：Markdown 代码应用 ui-theme.codeFontSize（v0.102.0）
- `docs/MODEL-PROJECTION.md`：从 projections.modelSelection 恢复已选模型显示（v0.103.0）
- `docs/GOAL-ACTIONS.md`：GoalBar 目标操作 v1（v0.105.0）
- `docs/STATUS-110.md`：第 110 轮里程碑状态（v0.98–v0.106 新增/未完成）
- `docs/PROVIDER-CONFIG-LINK.md`：「添加模型提供商」打开只读配置文档（v0.356.0 真机验证；不是新增向导）
- `docs/PROVIDER-ADVANCED-SECTION.md`：提供商卡「高级设置」展开说明+打开只读配置文档（v0.436.0 真机；仍非可编辑表单）
- `docs/LANGUAGE-SETTINGS-INFO.md`：设置「语言：中文」点开只读说明Dialog（v0.450.0 真机；未实现多语言）
- `docs/SESSION-DEFAULT-PERMISSION-INFO.md`：设置「会话默认权限」静态行点开只读说明（v0.474.0 真机；未实现默认权限编辑）
- `docs/DEFAULT-PERMISSION-SETTING.md`：会话默认权限真正可编辑 permission.defaultPreset（read-only/workspace-write/danger-full-access，v0.476.0 真机 Host读写回）+v0.474只读说明已被取代
- `docs/FULL-ACCESS-CONFIRM.md`：设置默认权限与聊天权限菜单选Full access先弹风险确认（须勾选才启用，v0.480.0 真机两入口+截图）
- `docs/PERMISSION-MENU-A11Y.md`：聊天权限菜单三行使用Role.RadioButton+selected/checked语义（v0.502.0 真机checkable/checked dump+截图）
- `docs/MODEL-MENU-A11Y.md`：聊天模型菜单行 Role.RadioButton+selected/checked（v0.503 真机）；工作区/模式Home行同语义（v0.504 编译/回归，无该入口真机dump）
- `docs/SETTINGS-A11Y.md`：设置外观 Role.RadioButton、下拉触发器 Role.DropdownList、下拉项 selected、开关 Role.Switch+toggle、Tab selected（v0.508–519 真机+截图）
- `docs/CHAT-TABS-A11Y.md`：聊天页顶部对话/轨迹 ChatTab Role.Tab+selected（v0.520.0 真机selected切换dump+截图）
- `docs/CURRENT-PERMISSION-COMMAND.md`：聊天权限菜单真正调用 Host commands/execute /permission <preset>，失败回滚，成功后读回 projection 对账（v0.482/v0.490）
- `docs/COMMAND-TIMELINE.md`：Host command/run+command/done 顶层事件映射为时间线「正在执行/已执行 /permission …」行或错误行，done 原地替换 pending（v0.484/v0.491）
- `docs/DARK-ACCEPTANCE-2026-12-22-LATEST.md`：最新dark走查3屏（命令行/设置权限行/Full access确认框）+ui-smoke automation动画竞态wait/retry修复（v0.492.0 连续两次16 PASS）
- `docs/PLUGIN-HELP.md`：插件页「插件说明」Dialog（v0.352.0 真机验证）
- `docs/MODEL-COLLAPSE.md`：设置→模型→DeepSeek API 的模型列表标题可折叠（v0.349.0 真机验证）
- `docs/PRESET-HELP.md`：Agent 预设卡「模式说明」「如何使用」Dialog（v0.347.0 真机验证）
- `docs/CANCEL-BUGFIX.md`：修复用户截图「加载会话失败：The coroutine scope left the composition」（协程取消被误显示为网络错误，v0.328.0）
- `docs/SHORTCUTS-HELP.md`：设置「编辑快捷键」只读快捷键/输入操作参考 Dialog（v0.311.0 真机验证；自定义录键编辑仍未接入）
- `docs/CLOSEOUT-200.md`：200 轮收口快照（8 pending不标complete、61单测、0.294debug ui-smoke16 PASS、TIFF/ODS真机、QA295/302、max200）
- `docs/STATUS-200.md`：第191/200轮最短接手快照（最新v0.300.0、61单测、0.294 debug UI冒烟、ODS/readOnly/TIFF压缩进展、8 pending）
- `docs/CLOSEOUT-180.md`：180 轮收口快照（不标complete/8pending、161–171真进展、57单测、16PASS行、TIFF真机、环境坑）
- `docs/STATUS-180.md`：第171/180轮最短接手快照（v0.280.0、57单测、v0.271–v0.280新增、TIFF真机、环境坑、8 pending）
- `docs/STATUS-160.md`：第 154/160 轮最短接手清单（v0.263.0 最新、51 单测、UI 冒烟16 PASS行、启动修复、8 pending/环境坑）
- `docs/LINT-FIXES.md`：lint 首次通过 + API27 主题/签名 flags 修复（v0.108.0）
- `docs/SESSION-MANAGE.md`：会话置顶/取消置顶、归档/取消归档 + 侧栏行菜单（v0.110.0）
- `docs/ARCHIVE-ACTIVE-SESSION.md`：归档当前选中会话后自动切下一个活跃会话/无活跃回Home，重启不再打开归档空白（v0.469.0 真机+2单测总115）
- `docs/FILE-BYTES-PREVIEW.md`：multipart readBytes、图片预览与二进制占位（v0.111.0）
- `docs/WORKSPACE-FOLLOW-LIVE.md`：workspace/follow 持续增量：置顶/归档实时、重连退避（v0.112.0）
- `docs/REAL-MODEL-VERIFICATION.md`：真实模型成功回答、text-delta 流、模型切换验证（v0.113.0）
- `docs/TOOL-DETAILS.md`：工具调用详情卡：过程摘要「N 项 ›」→ 参数/结果 dialog（v0.114.0）
- `docs/FORK-AT-SEQ.md`：完成行「分支」按钮 + session/fork atSeq 精确前缀裁切（v0.115.0）
- `docs/WORKSPACE-MENU.md`：侧栏真实工作区列表、重命名/删除工作区菜单（v0.116.0）
- `docs/WORKSPACE-NEWCHAT.md`：在指定工作区中新建会话（默认行 new-chat 图标，v0.117.0）
- `docs/WORKSPACE-ORDER.md`：工作区上移/下移（workspace/insertBefore，v0.118.0）
- `docs/RECONNECT-DRILL.md`：iptables 断网演练、退避重连、重连后重载 history/projections（v0.119.0）
- `docs/AGENT-PRESET-DEFAULT.md`：Agent 预设新任务默认接 agentPresets/list + settings/update（v0.120.0）
- `docs/FILES-WATCH.md`：workspaceFiles/changes 目录/文件 watch → 列表与预览自动刷新（v0.121.0）
- `docs/TERMINAL-LIST-RESUME.md`：右侧开始页 terminal/list「继续已有终端」→ attach（v0.122.0）
- `docs/ACCEPT-SIZE-FONT.md`：360×640dp 小屏 + 1.3 字体缩放 + 组合配置三轮验收与裁切修复（v0.123.0 / v0.124.0 / v0.142.0）
- `docs/ACCEPT-DARK-THEME.md`：系统深色主题 35 屏走查（含 1.3字号、小屏、小屏+1.3 极端组合与修复验证；v0.170.0 起至 v0.233.0）
- `docs/ACCEPT-ERROR-PROBE.md`：错误态验收尝试（airplane/wifi 未切断 emulator→host，v0.185.0）
- `docs/HANDOFF-2026-12-20.md`：交接快照：环境/发布流程/验收配方/剩余 8 个 pending（v0.259.0 刷新）
- `docs/STATUS-140.md`：接近自动轮上限时的最短接手清单：现状 / 质量门 / 注意点（v0.247.0）
- **最新接手入口：`docs/STATUS-LATEST.md`（v0.680.0 / 175 单测 / ui-smoke待环境复跑 / 8 pending 当前事实）**
- `docs/ACCEPTANCE-SUMMARY.md`：旧验收总览（v0.410旧快照，顶部已标过期并指向STATUS-LATEST）
- `docs/FINAL-VERIFICATION.md`：收口前复验 UI 冒烟 14 PASS / emulator 状态 / git 干净（v0.245.0 刷新）
- `docs/CLOSEOUT-120.md`：第 120 轮自动轮上限收口快照：目标未全达 / 8 pending 保留（v0.229.0）
- `docs/CLOSEOUT-140.md`：第 140 轮自动轮上限收口快照：目标仍未全部达成 / 8 pending 保持 / 复启后功能与质量门（v0.249.0）
- `docs/SETTINGS-TABS-WIDTH.md`：设置 tabs 小屏+1.3 宽度自适应修复（v0.216.0）
- `docs/PLUGINS-HEADER-HEIGHT.md`：插件页 header 小屏+1.3 高度自适应修复（v0.218.0）
- `docs/AUTOMATION-FILTER-SCROLL.md`：自动化任务筛选条小屏+1.3 横滚/自适应高度修复（v0.219.0）
- `docs/COMPOSER-SEND-BUTTON-EXTREME.md`：composer 小屏+1.3 发送按钮被挤出修复（v0.223.0）
- `docs/PLUGIN-INSTALL-DIALOG.md`：插件页 installBundle API + 安装插件包对话框（v0.230.0，未实际安装成功）
- `docs/PLUGIN-INSTALL-PROBE.md`：参考 host 注入 pnpm 后的真实 installBundle 探查、not-bundle/incompatible/timeout 与 60s readTimeout（v0.250.0）
- `docs/PLUGIN-REMOVE.md`：插件页 removeBundle API + 移除确认框（v0.238.0，未真机实测；v0.252.0 已补成功实测）
- `docs/PLUGIN-INSTALL-REMOVE-SUCCESS.md`：本地 dshprobe bundle 真机 install applied→installed1→移除→removeBundle applied→installed0（v0.252.0）
- `docs/PLUGIN-CANCEL.md`：插件安装/移除等待中取消（v0.454.0，rpc suspend+25ms watcher disconnect；真机安装途中取消提示已取消安装，不保证Host pnpm停止）
- `docs/STARTUP-FIX.md`：修复启动显示 SampleChat 假停止态；真实启动初值/adoptSessionList/错误重试/默认模型 + DSH 启动动画/图标（v0.260.0）
- `docs/CLOSEOUT-160.md`：160 轮收口快照：结论未完成/8 pending、121–155 真进展、51 单测、UI冒烟16 PASS行、启动修复与交接入口
- `docs/ODS-PREVIEW.md`：ODS 表格预览同行「 | 」分隔、repeated 空列、spanned/covered 合并槽位（v0.335.0 真机 merged |  | after）
- `docs/ODS-ROW-REPEAT.md`：ODS 预览 number-rows-repeated（每表封顶200行，v0.414.0 真机 repeat3/cap196；空行重复不膨胀）
- `docs/ODS-VALUE-FALLBACK.md`：ODS 单元格无显示文本时回退 office:string/value/boolean/date/time 属性（v0.445.0 真机）
- `docs/ODS-TEMPORAL-FALLBACK.md`：ODS date/time 属性回退可读化 PT时长→HH:mm:ss、日期T→空格（v0.464.0 真机+截图，2单测总111）
- `docs/IMPORT-UPLOAD-PROGRESS.md`：DeepSeek ZIP 上传字节进度+进度条（v0.416.0/0.420.0；取消见 IMPORT-CANCEL.md）
- `docs/IMPORT-CANCEL.md`：DeepSeek 导入上传中取消（v0.417.0，取消按钮/返回键、job.cancel+disconnect，384MiB 真机验证）
- `docs/DEEPSEEK-ACCOUNT-IMPORT.md`：DeepSeek 账号导入客户端（v0.431.0，POST account/NDJSON export-download-progress-outcome；参考Host未登录只验 signed-out）
- `docs/TIFF-PREVIEW.md`：基础 TIFF 未压缩/8-bit/灰度RGB 图片预览 + 56单测 + 第167轮真机预览成功（tiff-preview-1080.png）
- `docs/DEEPSEEK-IMPORT.md`：设置→通用→导入 DeepSeek 会话（v0.368.0 ZIP 上传真机成功导入；v0.415.0 成功后自动刷新会话列表；v0.416.0 上传字节进度；v0.417.0 上传中可取消；v0.431.0 账号导入客户端与 signed-out 真机；成功导出未验）
- `docs/VERSION-DISPLAY.md`：设置版本卡显示真实 BuildConfig 版本而非硬编码 0.3.0-rc.4（v0.363.0 真机验证）
- `docs/CLOSEOUT-300.md`：第283/300轮收口预览（最新发布、app变更证据表、8 pending未做、接手流程）
- `docs/DOCS-SYNC-330.md`：第330轮收口文档同步（最新 v0.440.0/code441、95单测、ui-smoke16；v0.411→v0.440变更摘要与仍缺项）
- `docs/FINAL-HANDOFF-2026-12-21.md`：交接快照（当前发布/环境/发布流程/8 pending下一步、v0.368 导入详情）
- `docs/CHECKPOINT-250.md`：第250/300轮检查点（8pending、71单测、最新证据、余下流程）
- `docs/CHECKPOINT-500.md`：第500/614轮检查点（8pending、156单测、v0.582–0.610 AutoReview/状态语义/TIFF翻页缓存恢复/终端REP C1 CHT-CBT、环境发布备忘、未完成项）
- `docs/QA-370.md`：v0.370.0 公开 APK 独立下载校验（size 11,886,770 / sha c3ada832… / code371 / 签名一致）
- `docs/QA-358.md`：v0.358.0 公开 APK 独立下载校验（size 11,870,390 / sha 49243daa… / code359 / 签名有效）
- `docs/QA-307.md`：v0.307.0 公开 APK 独立下载校验（size 11,854,006 / sha 4dc1074c… / code308 / 签名有效）
- `docs/QA-302.md`：v0.302.0 公开 APK 独立下载校验（size 11,854,002 / sha 91947b27… / code303 / 签名有效）
- `docs/QA-295.md`：v0.295.0 公开 APK 独立下载校验（size 11,854,006 / sha 6540a936… / code296 / 签名有效）
- `docs/QA-288.md`：v0.288.0 公开 APK 独立下载校验（size 11,854,002 / sha b3c12cff… / code289 / 签名有效）
- `docs/QA-279.md`：v0.279.0 公开 APK 独立下载校验（size 11,854,006 / sha f21f4347… / code280 / 签名有效）
- `docs/QA-265.md`：v0.265.0 公开 APK 独立下载校验：size 11,854,006 / SHA256 ae5db51f… / code266 / 签名证书通过（第156轮）
- `docs/PLUGIN-READONLY.md`：插件 inventory 的 readOnlyReason 解析与「只读/锁」禁用开关（v0.271.0；参考host readOnly=0 未触发只读UI）
- `docs/READ_IMAGE-RESEARCH.md`：read_image 结果 schema 调查（text + image attachment；v0.234.0）
- `docs/READ_IMAGE-PREVIEW.md`：read_image 工具结果图片预览实现（session/attachment + Image，真机截图；v0.235.0）
- `docs/QA-208.md`：v0.204.0 发布 APK 下载校验（SHA256/签名/aapt2 包版本，v0.205.0）
- `docs/QA-228.md`：v0.224.0 发布 APK 下载校验（SHA256/签名/aapt2 包版本，v0.225.0）
- `docs/QA-240.md`：v0.238.0 发布 APK 下载校验（SHA256 5c5a43ac… / 11,776,906 bytes / 签名 / aapt2 239/0.238.0；v0.239.0）
- `docs/CLOSEOUT-100.md`：第 100/100 轮收口：结论未全部达成 / 当前状态 / 8 pending / 继续接手入口（v0.209.0）
- `docs/UI-SMOKE.md`：adb/uiautomator UI 冒烟自动化脚本 tools/ui-smoke.mjs：8 入口 + 轨迹 dialog + 对话摘要 dialog/复制 + read_image 预览 **14 PASS**（v0.243.0；13 PASS 为 v0.194.0）
- `docs/UI-SMOKE-PLUGIN-WAIT.md`：UI smoke 插件步骤等全部三项加载文本到齐再断言（v0.472.0，修间歇性快照竞态）
- `docs/TOOL-DETAIL-TYPES.md`：工具调用详情 类型标签 + diff 行高亮（v0.179.0）
- `docs/TOOL-ARG-PRETTY.md`：ToolDetailsDialog 参数 JSON 多行缩进（v0.184.0）
- `docs/TOOL-COPY-ALL.md`：ToolDetailsDialog 复制全部工具详情（v0.193.0）
- `docs/TOOL-TRAJECTORY-TYPE.md`：轨迹 tab 工具详情 类型 badge + diff 高亮（v0.180.0）
- `docs/MOTION-RECORDING.md`：动效录屏解码打通 + 关闭过渡 13 帧分析（v0.125.0）
- `docs/MOTION-OPEN5X.md`：5x animator scale 录屏开启动画 37 中间帧（v0.191.0）
- `docs/MOTION-OPEN-NORMAL.md`：正常速度开启录屏捕到 1 个中间帧 255→196→126（v0.211.0）
- `docs/WORKSPACE-CONFLICT.md`：工作区重命名同名冲突真机验证 + 诊断日志（v0.126.0）
- `docs/SETTINGS-DOCUMENT.md`：设置「打开配置文件」只读 settings/describe JSON 对话框（v0.127.0）
- `docs/TERMINAL-KEYS.md`：终端 xterm 风格键条 Esc/Tab/Ctrl+C/方向键（v0.128.0）
- `docs/TERMINAL-CTRL-KEYS.md`：终端键条增加 Ctrl+D/Z/L/R 组合（v0.153.0）
- `docs/TERMINAL-CTRL-KEYS-MORE.md`：终端键条再补 Ctrl+A/E/U/W（v0.174.0）
- `docs/TERMINAL-CTRL-KEYS-MORE2.md`：终端键条再补 Ctrl+B/F/H/J/K/N/P/Y（v0.175.0）
- `docs/TERMINAL-CTRL-MODIFIER.md`：终端输入 Ctrl 粘滞修饰键 + 任意 A–Z（v0.176.0）
- `docs/TERMINAL-CTRL-MODIFIER-TIMEOUT.md`：终端 Ctrl 修饰键 5 秒自动取消（v0.177.0）
- `docs/TERMINAL-CTRL-MODIFIER-BLUR.md`：终端 Ctrl 粘滞修饰输入框失焦自动取消（v0.210.0）
- `docs/TERMINAL-CTRL-NONLETTER.md`：终端 Ctrl 粘滞修饰非字母控制键 Ctrl+Space 等（v0.213.0）
- `docs/TERMINAL-EXIT-FILTER.md`：终端列表退出码解析 + 运行中/已结束筛选（v0.154.0）
- `docs/TERMINAL-WATCH.md`：右侧开始页 terminal/watch 实时刷新终端列表（v0.155.0）
- `docs/AUTOMATION-LIST.md`：自动化任务页接真实 schedule/list、状态过滤与任务卡（v0.129.0）
- `docs/AUTOMATION-ACTIONS.md`：自动化任务详情 dialog 立即运行 / 删除（v0.130.0）
- `docs/AUTOMATION-CREATE.md`：自动化新建任务 dialog → schedule/create（标题/prompt/频率三选一，v0.131.0）
- `docs/AUTOMATION-RECOMMENDATION-PREFILL.md`：自动化推荐卡点击→预填标题/指令并转RRULE预填频率（v0.432.0/0.433.0 真机；v0.434.0 创建/回读/删除成功）
- `docs/AUTOMATION-EDIT.md`：自动化任务编辑（标题/prompt）→ schedule/edit update（v0.132.0）
- `docs/AUTOMATION-HISTORY.md`：自动化交付历史 Dialog → schedule/history（records/retention，v0.144.0）
- `docs/AUTOMATION-HISTORY-MORE.md`：自动化交付历史 加载更多（before 游标，v0.150.0）
- `docs/AUTOMATION-HISTORY-JUMP.md`：自动化交付历史 本地时间 + 点击记录跳目标会话（v0.151.0）
- `docs/AUTOMATION-REFRESH.md`：自动化任务页 10 秒轮询自动刷新（v0.145.0）
- `docs/AUTOMATION-TARGET.md`：自动化新建 目标会话选择（新会话默认 / 当前会话，v0.146.0）
- `docs/AUTOMATION-TIMEZONE.md`：自动化新建 daily/weekly 时区选择（上海/东京/UTC，v0.147.0）
- `docs/AUTOMATION-CRON.md`：自动化新建 自定义 Cron 频率 + daily/weekly/cron 列表摘要修正（v0.148.0）
- `docs/AUTOMATION-MORE-TIMINGS.md`：自动化新建 after / at / rrule 三种更多频率（v0.152.0）
- `docs/SVG-PREVIEW.md`：文件预览支持静态 SVG（AndroidSVG 1.4，v0.133.0）
- `docs/MODELS-DELETE.md`：设置→模型 真实模型列表 + 删除模型（settings/update models，v0.134.0）
- `docs/MODELS-ADD.md`：设置→模型 添加模型 dialog（id/name，v0.135.0）
- `docs/MODEL-ROW-DETAILS.md`：模型条目 chevron 展开只读模型 ID/提供商/启用状态（v0.439.0 真机）
- `docs/REMOTE-DEVICES.md`：设置→远程连接 设备管理接真实 deviceHub/list（v0.136.0）
- `docs/HEIC-AVIF-PREVIEW.md`：文件预览 HEIC/HEIF/AVIF → 系统 BitmapFactory（v0.137.0）
- `docs/STATUS-137.md`：第 140 轮状态快照（已实现摘要 + 诚实未完成清单，v0.137.0）
- `docs/ACCEPT-FEATURE-152.md`：全功能清单逐项走查（8 组 ✅🟡⬜🚫 + 证据引用，v0.149.0）
- `docs/MENTION-PICKER.md`：Composer @ 提及选择器（fileReferences/list + sessionReferenceResolver/candidates，v0.139.0）
- `docs/ATTACHMENT-UPLOAD.md`：Composer 附件上传 fileUploads/upload → session/prompt receipt（v0.156.0）
- `docs/ATTACH-MENU.md`：Composer「+」菜单 附件 / @ 提及 / / 指令（v0.157.0）
- `docs/COMMANDS-EXECUTE.md`：Composer 发送 / 指令 commands/execute（v0.158.0）
- `docs/MENTION-HIGHLIGHT.md`：Composer draft mention / slash 高亮（v0.159.0）
- `docs/IMAGE-ATTACHMENT.md`：Composer 图片附件 session/prompt inline image（v0.160.0）
- `docs/SLASH-COMMANDS.md`：Composer / 指令选择器（commands/list → 6 条指令，v0.141.0）
- `docs/SESSION-DELETE-TRIAGE.md`：「会话删除」缺口复核（Host 无 session 删除 remote → retire）
- `docs/REQUIREMENTS-95.md`：第 95 轮目标要求逐条对照（部分达成，整体未完成）
- `docs/RELEASE.md`：一步一版本发布与在线升级
- `docs/MOTION.md`：线上过渡规则与安卓落实记录
- `docs/PROGRESS.md`：逐轮进度与下一步