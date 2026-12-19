# 第 140 轮状态快照（v0.137.0 / versionCode 138）

- 工程：`dsh-web-android`，Kotlin + Jetpack Compose 原生 Android，不是 WebView；compileSdk 36 / minSdk 26。
- 最新已发布：**v0.137.0 / versionCode 138**；workflow `50493232928` 成功；latest update.json size 11,678,602，
  sha256 `1f35b558…`；43 条 JVM 单测全过，`assembleDebug` 成功。
- 证据入口：`docs/PROGRESS.md`（每轮）+ `docs/reference/android-screens/`（截图）+ `docs/reference/android-videos/`（录屏）。

## 已实现并真机验证（摘要）

- Chat：真实时间线（session/list→projections→page 分页/加载更早）、Markdown、错误块、工具调用详情 dialog（「N 项 ›」→ 参数/结果/isError）、
  GoalBar（goals/get、pause/resume、maxGoalRounds 编辑、pending 保护）、StatsDock、composer 发送/Stop/草稿/复制、权限/模型/更多菜单、
  Markdown/Session ID 复制、Session 日志导出、反馈、fork（完成行「分支」+ atSeq 精确前缀）、session/follow WS 实时事件 + 退避重连 +
  重连后 reload history/projections、Home 新会话发送、模式→agentPreset、真实工作区列表/cwd、本地恢复。
- 会话：置顶/取消置顶、重命名、归档/取消归档、已归档区、归档前确认；工作区：真实 baseline + follow 增量、重命名/删除、上移/下移
  （workspace/insertBefore、order 帧）、「在…中新建会话」、同名冲突错误验证。
- 设置：settings/describe 回填开关/下拉、ui-theme 浅/深/跟随系统 + fontSize、API key credentials 保存/移除、Agent 预设 roster +
  「新任务默认」settings/update、打开配置文件只读 JSON dialog、模型列表（llm-deepseek.models）真实化 + 添加(id/name)/删除模型、
  远程连接设备管理（deviceHub/list 真实设备行/状态徽标/最近登录）。
- 右侧边栏：工作区文件浏览/搜索、workspaceFiles/changes watch 自动刷新、文本分页、图片（BitmapFactory）、SVG（AndroidSVG）、
  HEIC/HEIF/AVIF（系统 BitmapFactory）、二进制占位、终端（terminalCreate/attach、IME Send、xterm 风格键条 Esc/Tab/Ctrl+C/方向键、
  idle snapshot、terminal/close）、开始页 terminal/list 继续已有终端→attach。
- 自动化任务：schedule/list 真实列表 + 状态 tab/搜索过滤 + 任务卡；详情 dialog（立即运行 schedule/run、删除 schedule/edit delete）；
  新建 dialog（title/prompt/3 预设频率 every/daily/weekly → schedule/create）；编辑 dialog（title/prompt → schedule/edit update）。
- 动效/验收：360×640dp 小屏 6 页；font_scale 1.3 两批裁切修复（完成行高度、打开配置文件宽、下拉、字号 stepper、模型名）；
  imageio-ffmpeg 解码 screenrecord，侧栏关闭过渡 13 帧中间亮度。
- 真实模型：隔离 ref host 设置 DEEPSEEK_API_KEY，catalog 2 模型、真实回答/7 段 text-delta、模型切换验证（docs/REAL-MODEL-VERIFICATION.md）。

## 仍未完成 / 已知缺口（诚实）

- 会话删除未做（无 sessionDelete API/UI）。
- 设置：快捷键编辑（快捷键速查/录键 UI 未做）；导入 DeepSeek 会话（Host 有 deepseekChatImport/limits，但未接上传导入流程）；
  添加模型提供商/高级设置/模型行 chevron 仍 no-op；语言下拉「中文」静态。
- 文件：多标签（右栏同时多 tab 未做）；TIFF 仍 Binary；office/pdf 文档渲染未做。
- 终端：宽字符/光标覆盖、其它 Ctrl 组合、terminal/watch 实时状态、退出码/已结束终端筛选未做。
- 自动化：「立即运行」只确认 API ok 未验证投递；交付历史 schedule/history 未接；无自动刷新/轮询；新建只 3 个预设频率、无时区/target 选择；
  title ≤120 客户端未校验。
- 附件 / @mention picker 缺失：composer「+」只是插入 `@`（没有引用/附件选择 UI）。
- 插件页仍是静态视觉；模型选择菜单/catalog 未在删除/添加模型后验证。
- 动效：启动/打开等中间帧未采到（screenrecord 约 13fps、PTS 不规整），无法逐帧核对 300ms/easing；菜单 fade 等未录。
- 多尺寸只抽了 360×640dp + 1.3 字号两批；未全页面×多配置逐张对照；无障碍/Compose UI 自动化未做。
- 生命周期细节：window 重建/进程被杀恢复、通知/后台等未系统验收；remote 连接 tab 的配对/地址/警告卡片仍静态。
- 因此整体目标「全部页面 1:1 + 功能全量」**未达成**；goal 保持 active。
