# 修复“一打开就是已停止的假会话”+ 启动动画（v0.260.0）

## 用户反馈 / 复现根因

用户截图：打开 app 后标题是真实 WhatsApp 会话，但正文是 `第一版范围 / 全部页面与功能一步到位…`、`任务已停止 DSH 进程在本轮完成前退出…`、
底部假 `待继续的目标` 和 `请选择模型`、`2 轮 64 步… 7.6M tok`。

根因不是 host 会话，而是 **SampleChat 设计稿数据被当成了生产初始状态**：

1. `ChatScreen` 默认 `initialState = ChatUiState()`，其默认值是 `SampleChat.timeline`（含 Stopped/Error）和 SampleChat 标题/goal。
   `DshWebNativeApp` 调 `ChatScreen()`，所以首帧就显示设计稿里的“已停止”。
2. `LaunchedEffect(connection)` 拿到 session/list 后只用 `ui.copy(selectedSessionId=..., title=...)`，没有清掉旧 SampleChat timeline/projection/goal；
   历史加载失败时又保留旧 timeline，于是真实标题 + 假停止内容长期存在。
3. `GoalBar` 在 `sessions.isEmpty()` 时兜底显示 `SampleChat.GOAL_OBJECTIVE`；`StatsDock` 在 `projection==null` 时显示硬编码
   `2 轮 64 步 · 289 tok/s` / `7.6M tok · 缓存命中 98%` / `17%`。
4. 底部模型标签在 catalog 已加载但 selectedModel 仍 null 时显示“请选择模型”。

## 修复（app 代码）

- `ChatUiState.startup()`：真实启动态——`title=""`, `timeline=[]`, `historyRecords=[]`, `BackendStatus.Loading`, `historyLoading=true`；
  不再使用 SampleChat 作为生产初值。`DshWebNativeApp` 显式传 `remember { ChatUiState.startup() }`，`ChatScreen` 默认参数也改为 startup。
- `ChatUiState.adoptSessionList(fetched, selectedId)`：会话列表加载后采用新列表；选中变化或未选中时清空 timeline/history/projection/
  selectedModel/goals/historyError，按需设 historyLoading；相同选中刷新则保留已有内容。`ChatScreen` 的 session/list 成功路径改用它。
- 会话列表失败：`historyLoading=false`、`historyError=错误`，界面显示“加载会话失败：…”+“点此重试”；新增 `sessionListToken`，
  重试同时递增 refreshToken + sessionListToken 重新拉列表；无连接时清掉 loading。
- `GoalBar` 仅在真实 `goalObjective != null` 时显示（不再因 sessions 为空兜底设计稿目标）。
- `StatsDock` 仅在 `projection != null` 时渲染，去掉全部硬编码假统计。
- 模型默认：models catalog / settings fallback 加载后，若 selectedModel 仍 null 则选第一个 displayName；projection 的 selectedModelId
  仍优先。真实会话加载后底部显示 `DeepSeek-V4.1-Flash` 而非“请选择模型”。

## 启动动画 + launcher/splash

- 新增 `ui/StartupAnimation.kt`：`DshStartupOverlay`（semantics `DSH 启动动画`）：渐入放大的蓝紫渐变 DSH 圆角标 + 脉动光环、
  `DeepSeek Harness` / `正在恢复工作区`、进度条 0→1、最后 320ms fade；约 2.35s，覆盖 ChatScreen 首帧，不阻塞 host 加载。
- `DshWebNativeApp` 用 `rememberSaveable { mutableStateOf(true) }` 控制 overlay，`onFinished` 后显示真实 ChatScreen。
- 新增 DSH launcher icon：`res/drawable-nodpi/ic_launcher_foreground.png`（432² 渐变+白 DSH）+ `mipmap-anydpi-v26` adaptive xml +
  legacy mipmap mdpi..xxxhdpi；`AndroidManifest` 设 `android:icon` / `android:roundIcon`（替换系统默认绿色机器人）。
- 新增 `values-v31/themes.xml`：`windowSplashScreenBackground=@color/dsh_splash_background`（light #FFFFFF / night #151517）、
  `windowSplashScreenAnimatedIcon=@mipmap/ic_launcher`，系统 splash 显示 DSH 圆形标。
- 截图：`docs/reference/android-screens/startup-system-splash-1080.png`、`startup-animation-light-1080.png`、`startup-animation-dark-1080.png`。

## 验证（emulator-5556）

- **51 单测**（原 48 + ChatUiStateTest 3：startup 无假数据；adopt 首个会话清掉 SampleChat；adopt 空列表不残留 loading/goal），
  assembleDebug + lintDebug 通过。
- 冷启动轮询 10 帧：系统 splash 已是 DSH 圆形标 → Compose 动画帧（light/dark 目视 DSH 标、标题、进度）→ 自动淡出后展示真实 `OK`
  会话（`DeepSeek-V4.1-Flash`、`11 轮 16 步 · 239 tok/s`、`367.0K tok · 缓存命中 83%`）；dump 不再出现“任务已停止/第一版范围/待继续的目标”。
- 离线启动测试：用 debug intent `--es dsh_base http://127.0.0.1:59999 --es dsh_cookie test` 写入坏连接后重启：
  dump 仅 `加载会话失败：Failed to connect to /127.0.0.1:59999` + `点此重试`，无 SampleChat timeline/goal/假统计；
  之后从 `run-as ... shared_prefs` 备份恢复原连接，重启回正常 OK 会话。
- **第 159 轮补验在线重试**：停掉参考 host 53999 → 同 app 实例显示 `加载会话失败：unexpected end of stream…` + `点此重试`；
  用 wrapper 重启 host 后点 (531,575) 重试 → 约 2s 后 dump 回到真实 `OK` 会话（`DeepSeek-V4.1-Flash`、`11 轮 16 步 · 239 tok/s`、
  `367.0K tok · 缓存命中 83%`），无 SampleChat 假数据；host 新 pid 39536。随后 `ui-smoke` 再跑 16 PASS 行 / exit0（包括重新创建终端）。
- `tools/ui-smoke.mjs`：launch 等待因 2.35s 动画从 4000→5500ms；重跑 **14 PASS / UI-SMOKE PASSED exit0**。
- 测试后 emulator 恢复 light/font1.0/1080x2400/density420；连接原样恢复。

## 未做 / 限制

- 启动动画是 Compose overlay + Android 系统 splash 静态图标，不是原生 AnimatedVector/SplashScreen API 的自绘动画；
  极低端机若首帧更慢，仍先显示系统 splash 再进入 Compose 动画。
- 动画只按 API26+ Compose 实现；未测 release 签包升级安装后的系统 splash 外观（debug 已验证）。
- 极端小屏动画未单独复测；UI 冒烟不含启动动画像素断言。
