# DSH Web Native v0.80.0 里程碑状态（第 80 轮）

## 工程与发布

- 独立 Kotlin + Jetpack Compose 工程；包名 dev.dsh.webnative（debug 后缀 .debug）。
- 一步一版本：version.properties → bump-version → commit/tag → GitHub Actions release.yml → 签名 APK + update.json；app 内可检查更新/下载/安装。
- 截至 v0.79.0：versionCode 80，latest update.json 指向 0.79.0，size 11,448,934。28 条 JVM 单测全过，`assembleDebug` 通过。
- 仓库 https://github.com/ctomall/dsh-web-native ，文档与截图在 docs/、docs/reference/android-screens/。

## 已完成（概述）

- Chat：真实会话时间线（session/list → projections → page 全部加载，按seq合并），Markdown、错误块、用户气泡、过程/工具/推理摘要、GoalBar、StatsDock、空/加载/错误态；权限/模式/模型菜单；Composer 草稿、发送、Stop/取消、多行；消息复制；更多操作：复制 Markdown/Session ID（Toast）、Session 日志 JSON 导出、fork 分支会话、在应用中打开/反馈仍是占位。
- 实时：session/follow WS，持久化事件合并，turn/start、turn/end、assistant-stream text-delta 临时气泡；重连指数退避（2/4/8/16/30s；仅单测覆盖退避）；HTTP 轮询兜底。成功回答仍无法真机验证（host 无 API key）。
- Home：Hero/Composer、新会话发送（session/create + session/prompt，实际进入 Chat）、模式→agentPreset 映射、选中模式本地持久化、右上右侧边栏按钮接通；工作区菜单为静态，Composer ＋ 只插入 @ 提示。
- 侧栏：实时 session/list 刷新、标题搜索 + session/search（host 禁用时提示）、重命名、新建会话；会话行操作菜单/删除/置顶未做。
- 设置：settings/describe 回填通用开关/下拉、ui-theme 明暗（真实切换）、fontSize 实际缩放 Chat、API key credentials describe/set/unset；模型目录刷新；Agent 预设/远程等仍多数静态；打开配置文件/语言/其他模型操作未接。
- 右侧边栏：开始页、工作区文件浏览/搜索/文本预览分页加载更多、新建终端（terminalCreate/attach、输入/IME发送、idle 刷新 snapshot、关闭 terminal/close）、plus 回开始页；终端纯文本 ANSI scrub，无 xterm；文件无图片/二进制/watch。
- 主题：DshColors 动态 getter（浅/深 alias tokens 来自 design-platform.css）；DshThemePreference; 主要屏浅色走查截图（设置、Chat、侧栏、右栏、轨迹详情、插件、自动化、文件、终端）。
- 持久化：last_session_id 启动恢复上次会话；selected_mode 本地恢复。
- 轨迹：详情 dialog + 复制；filter 仅展示静态标题。
- 其他：自动更新检查、连接入口 token 登录、轨迹 tab、自动化/插件页（大多静态视觉）。

## 主要剩余缺口（诚实清单）

1. 成功 assistant text-delta/完成回答、真实模型调用：host 无 API key（只有 accepted 后 no API key 错误）。
2. 会话：加载更早消息（目前一次最多20页全加载）、消息级 fork/atSeq、删除/置顶/归档、更多菜单 placeholder。
3. 设置：语言、模型增删、提供方高级设置、Agent 预设实际切换、远程设备真实数据、快捷键编辑、导入。
4. 主题：浅色下少量固定深色插画/徽标/warning、文件预览/搜索等未逐屏浅色走查；code/terminal font family/size 未接。
5. 终端：非 xterm（无 DSR/光标移动/宽字符/键盘映射）；无多终端标签栈/terminal watch。
6. 文件：图片/二进制预览、自动 refresh/watch、新建标签只是回开始。
7. Home：工作区静态、缺少真实文件 attach/mention picker、＋/添加工作区等仍是简化。
8. 自动化/插件页/设置多 tab 多为静态视觉；多尺寸/无障碍/完整动效/UI 自动化未系统验收。
9. 续：WS snapshot 初始化/断网真实演练/重放；侧栏缓存等。
