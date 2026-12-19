# 全功能清单逐项走查（截止 v0.148.0 / 第 151 轮，第 152 轮整理）

方法：以 README 功能清单 / docs/REQUIREMENTS-95.md / STATUS-137.md 为底，逐项引用已落盘的专项文档与真机证据
（真机=emulator-5556；日志 tag 见各文档）；本轮不重跑上一轮的自动化测试，只做证据对账。状态：✅ 真机验证；🟡 实现但验证有限/部分；
⬜ 未做；🚫 Host 无对应能力（已记录，不作缺口）。

## 1. 工程与发布

| 项 | 状态 | 证据 |
|---|---|---|
| 独立 Kotlin + Jetpack Compose 原生 App，非 WebView | ✅ | 工程 `dsh-web-android`；compileSdk 36 / minSdk 26；README |
| 一步一版本、GitHub Actions 构建签名 APK + update.json | ✅ | 每轮 v0.x.0 / versionCode+1；`docs/RELEASE.md` |
| app 内检查更新 / 下载 / 系统安装器 | ✅ | README 发布行；v0.92 QA 核对 size/sha（docs/QA-92.md） |
| 43 条 JVM 单测 + assembleDebug + lint | ✅ | 每轮构建日志（第 151 轮通过） |
| 隔离参考 host（53999）做真机接口与截图对照 | ✅ | README 参考环境；PROGRESS 各轮 |

## 2. Chat 会话页（核心）

| 项 | 状态 | 证据 |
|---|---|---|
| session/list → projections → page 历史分页 / 加载更早 | ✅ | BACKEND-*，LOAD-EARLIER.md |
| Markdown 渲染 / 用户气泡 / 完成行 / 分支 / 复制 | ✅ | MARKDOWN.md、FORK-AT-SEQ.md、CHAT-MORE-INVENTORY.md |
| 错误块、Stopped、任务停止说明 | ✅ | ChatUiState/ChatScreen；PROGRESS 早期轮 |
| 工具调用「N 项 ›」→ 详情 Dialog（参数/结果/isError/展开收起） | ✅ | TOOL-DETAILS.md |
| GoalBar（goals/get、pause/resume、maxGoalRounds 编辑、pending 守卫） | ✅ | GOAL-ACTIONS.md |
| StatsDock（轮/步、tok/s、tok、缓存命中、%） | ✅ | 各截图（1.3 下 ellipsis 已记录） |
| Composer 发送 / Stop / 草稿 / 复制 | ✅ | BACKEND-SEND.md、BACKEND-CANCEL.md |
| Composer @ mention picker（文件/会话） | ✅ | MENTION-PICKER.md（files=20 sessions=21） |
| Composer `/` 指令选择器（commands/list 6 条） | ✅ | SLASH-COMMANDS.md |
| 附件上传 / mention 高亮 / 完整 + 菜单 | ⬜ | gap-composer（「+」只插 @） |
| 权限菜单 / 模型菜单（catalog → fallback llm-deepseek） | ✅ | MODEL-MENU-FALLBACK.md |
| 更多菜单：Markdown 复制 / Session ID 复制 / 日志导出 / fork / 反馈 | ✅ | CHAT-COPY-FEEDBACK.md、SESSION-LOG-EXPORT.md、FEEDBACK-ACTION.md |
| session/follow WS 实时事件 + 退避重连 + 断网重连重同步 | ✅ | BACKEND-REALTIME.md、RECONNECT-DRILL.md |
| Home 新会话发送 / 模式→agentPreset / 恢复本地选择 | ✅ | HOME-SEND.md、AGENT-PRESET-DEFAULT.md、SESSION-RESTORE.md |
| 真实模型链路（2 模型、流式 text-delta、切换模型） | ✅ | REAL-MODEL-VERIFICATION.md |

## 3. 会话管理 / 工作区 / 左侧栏

| 项 | 状态 | 证据 |
|---|---|---|
| 侧栏会话行 … 菜单：置顶/取消置顶、重命名、归档/取消归档、确认 | ✅ | SESSION-MANAGE.md、SESSION-RENAME.md、SIDEBAR-INVENTORY.md |
| 已归档区可展开（N） | ✅ | SESSION-MANAGE.md |
| 会话搜索 | ✅ | SIDEBAR-SEARCH.md、SESSION-SEARCH.md |
| 会话删除 | 🚫 | SESSION-DELETE-TRIAGE.md（sessionController 20 方法无 delete，/api/session/delete 404）→ retire |
| workspace/follow 真实 baseline + 持续增量 | ✅ | WORKSPACES-REAL.md、WORKSPACE-FOLLOW-LIVE.md |
| 工作区 重命名 / 同名冲突 / 删除确认 / 上下移 | ✅ | WORKSPACE-MENU.md、WORKSPACE-CONFLICT.md、WORKSPACE-ORDER.md |
| 添加工作区 dialog / 在…中新建会话 | ✅ | WORKSPACE-ADD-DIALOG.md、WORKSPACE-NEWCHAT.md |

## 4. 设置

| 项 | 状态 | 证据 |
|---|---|---|
| settings/describe 回填开关/下拉；ui-theme 浅/深/跟随系统 + fontSize | ✅ | THEME.md、CODE-FONTSIZE.md、SETTINGS-ACTIONS.md |
| API 密钥 credentials/describe·set·unset | ✅ | SETTINGS-ACTIONS.md |
| Agent 预设 tab 读 agentPresets/list；「新任务默认」写 selectedDefault | ✅ | AGENT-PRESET-DEFAULT.md |
| 打开配置文件 → settings/describe 只读 JSON dialog | ✅ | SETTINGS-DOCUMENT.md |
| 模型 tab 读 llm-deepseek.models；删除 / 添加（id/name） | ✅ | MODELS-DELETE.md、MODELS-ADD.md |
| 远程连接设备管理 → deviceHub/list 真实设备行 | ✅ | REMOTE-DEVICES.md（currentDeviceId=null 无当前设备徽标） |
| 快捷键编辑 | ⬜ | 无快捷键页 |
| 导入 DeepSeek 会话 | ⬜ | deepseekChatImport/limits 存在，未接导入流程 |
| 添加模型提供商 / 高级设置 / 模型行 chevron / 语言切换 | ⬜ | 仍静态/仅「中文」 |
| 远程连接 配对/地址/警告卡片 | ⬜ | 仍静态视觉 |

## 5. 右侧边栏（文件 / 终端）

| 项 | 状态 | 证据 |
|---|---|---|
| 工作区文件浏览 / 搜索 / 文件分页 | ✅ | WORKSPACE-FILES-INVENTORY.md、FILE-SEARCH-TRUNCATION.md |
| workspaceFiles/changes watch（目录 refreshKey、文件 reload） | ✅ | FILES-WATCH.md |
| 文本分页 / 更多 | ✅ | WORKSPACE-FILES-INVENTORY.md |
| 图片预览 png/jpg/gif/webp/bmp（readBytes → BitmapFactory + 宽高/字节） | ✅ | FILE-BYTES-PREVIEW.md |
| SVG 预览（AndroidSVG 1.4） | ✅ | SVG-PREVIEW.md（200×120、263B） |
| HEIC/HEIF/AVIF（系统 BitmapFactory） | ✅ | HEIC-AVIF-PREVIEW.md（AVIF 160×100、HEIC 150×90） |
| 二进制容器「暂不支持预览」占位 | ✅ | FILE-BYTES-PREVIEW.md（tiff/tif 仍 Binary） |
| 多标签窗口 / TIFF / office-pdf 渲染 | ⬜ | gap-files |
| terminal/create·attach、IME 发送、idle snapshot 刷新、terminal/close | ✅ | RIGHT-SIDEBAR-TERMINAL.md、TERMINAL-LIST-RESUME.md |
| terminal/list「继续已有终端」→ 重新 attach、新建标签回开始 | ✅ | TERMINAL-LIST-RESUME.md、RIGHT-SIDEBAR-NEW-TAB.md |
| xterm 风格键条 Esc/Tab/Ctrl+C/←↑↓→ | ✅ | TERMINAL-KEYS.md |
| 终端宽字符/光标覆盖、其它 Ctrl 组合、terminal watch、退出码筛选 | ⬜ | gap-terminal |

## 6. 自动化任务

| 项 | 状态 | 证据 |
|---|---|---|
| schedule/list 真实列表 + 状态过滤（active/paused/ended/全部）+ 搜索 + 任务卡 | ✅ | AUTOMATION-LIST.md |
| 详情 dialog：立即运行/编辑/删除 | ✅ | AUTOMATION-ACTIONS.md、AUTOMATION-EDIT.md |
| 新建 dialog：标题/prompt/3 预设频率 → schedule/create | ✅ | AUTOMATION-CREATE.md |
| 新建 target：当前会话 / 默认新会话 | ✅ | AUTOMATION-TARGET.md（CDP target + involvedSessionIds 验证） |
| 新建时区：daily/weekly 3 选（上海/东京/UTC） | ✅ | AUTOMATION-TIMEZONE.md（timeZone UTC 写回） |
| 自定义 Cron 频率（cron expression + 时区） | ✅ | AUTOMATION-CRON.md（CDP expression/timeZone/scheduledAt） |
| schedule/list 摘要（daily/weekly/cron 顶层字段） | ✅ | 第 151 轮修复；卡片 `cron 0 9 * * * (UTC)` |
| 交付历史 schedule/history + retention | ✅ | AUTOMATION-HISTORY.md（records=1，保留 30 天/200 条） |
| 10s 轮询自动刷新 | ✅ | AUTOMATION-REFRESH.md（CDP 建/删 → total=1/0） |
| rrule/at/after 频率 UI、历史加载更多 before 游标、时间本地化、点击记录跳转 | ⬜ | gap-automation |

## 7. 插件 / 轨迹 / 其它

| 项 | 状态 | 证据 |
|---|---|---|
| 插件页静态视觉（内置插件配置 + 实验性插件 + 添加插件按钮） | 🟡 | PLUGINS-INVENTORY.md；按钮/开关无真实动作（gap-plugins） |
| 轨迹详情 dialog + 复制 | ✅ | TRAJECTORY-DETAIL.md、TRAJECTORY-INVENTORY.md |
| 侧栏账号菜单 / 设置入口 | ✅ | 多次真机走查截图 |

## 8. 动效 / 多尺寸 / 无障碍

| 项 | 状态 | 证据 |
|---|---|---|
| 360×640dp 小屏 6 页 | ✅ | ACCEPT-SIZE-FONT.md 第一轮 |
| font_scale 1.3 修复 5 项（行高/按钮宽/下拉/stepper/模型名） | ✅ | ACCEPT-SIZE-FONT.md 第二轮 |
| 360×640dp + 1.3 组合 10 页（chat/sidebar/设置 3 tab/automation/plugins/右栏文件/终端） | ✅ | ACCEPT-SIZE-FONT.md 第三轮；small-font130/01–10 |
| 关闭过渡 13 帧中间亮度；录屏解码链 | 🟡 | MOTION.md / MOTION-RECORDING.md（screenrecord ~13fps，打开/菜单 fade 未采到） |
| 无障碍 / Compose UI 自动化 / 错误态与键盘弹出全量对照 | ⬜ | gap-motion、accept-screens、accept-motion |

## 结论

- 聊天、会话/工作区、设置主路径、文件预览、终端基础、自动化主路径都有真机证据（详见各专项文档）。
- 未完成缺口（已列在 README「仍未完成」）：快捷键编辑、导入 DeepSeek 会话、添加模型提供商/高级设置/语言；
  文件多标签/TIFF/office-pdf；附件上传、mention 高亮、`/` 指令执行；终端宽字符/其它 Ctrl/terminal watch/退出码筛选；
  rrule/at/after、历史加载更多；插件页真实动作；动效逐帧/无障碍/UI 自动化/错误态对照。
- 所以整体「全部页面 1:1 + 功能全量」**未达成**，goal 保持 active；本表只是把「已做/未做」对账清楚。
