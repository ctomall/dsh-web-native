# 原生接入进度 #1 — 真实 `session/list` 已进入侧栏（v0.11.0）

日期：2026-12-18 · goal round 11

这是用户追问「什么时候正式接入 DSH」后的第一段落地代码；此前（≤ v0.10.0）全部是静态样例。

## 新增 / 改动

| 文件 | 作用 |
| --- | --- |
| `app/.../data/DshApiClient.kt` | `suspend fun listSessions()`：`POST {base}/api/session/list`，JSON-RPC 信封；解析 `projections.values` 到 `DshSessionSummary` |
| `app/.../data/DshModels.kt` | `DshSessionSummary`（sessionId/title/cwd/updatedAt/running/blank/agentPreset/goalObjective/token 计数）；`displayTitle`：真实 title → blank 的「新会话」→「未命名会话」；`BackendStatus`（NotConfigured/Loading/Ready(count)/Failed(message)） |
| `app/.../data/DshConnection.kt` | `DshConnection(baseUrl, cookie)` + `DshConnectionStore`（SharedPreferences：`dsh_connection` / `base_url` / `cookie`） |
| `app/.../MainActivity.kt` | **仅 debug**：`intent` 的 `dsh_base` / `dsh_cookie` extras 会写入 connection store，作为登录 UI 出现前的本地测试入口 |
| `ui/chat/ChatUiState.kt` | 新字段 `sessions`、`selectedSessionId`、`backendStatus`；`selectSession(id)` |
| `ui/chat/ChatScreen.kt` | `LocalContext` 读 connection；`LaunchedEffect(connection)` → `DshApiClient.listSessions()`；成功写 sessions / 自动选当前标题对应 session；Logcat tag `DshBackend`；侧栏传真实列表 |
| `ui/sidebar/SidebarDrawer.kt` | 新增 `SidebarSessionItem(id, title)`；`sessions` / `selectedSessionId` 参数；传入真实列表后不再显示写死的 5 条样例；为空时仍回退旧样例以保证离线/未连接视觉基线 |

未提交任何 cookie / token：connection 只存在模拟器 app 的私有 SharedPreferences。

## 端到端验证（模拟器 debug）

1. `adb reverse tcp:53999 tcp:53999` → 模拟器 `127.0.0.1:53999` 到宿主隔离参考 DSH Web host。
2. 从本机 Chrome（已登录参考 host）CDP 拿 `dsh-auth-*` cookie（HttpOnly），用 adb `am start ... --es dsh_base http://127.0.0.1:53999 --es dsh_cookie ...` 只对调试 app 注入。cookie 不进仓库。
3. 启动后 Logcat：
   ```
   I DshBackend: session/list ok: 8 sessions
   I DshBackend:   session-704f6344… title=null blank=true goal=null
   I DshBackend:   session-73391e98… title=用安卓原生复刻 dsh 手机端 blank=false goal=新建独立的 Kotlin + Jetpack C…
   I DshBackend:   session-96e0512b… title=null blank=true
   I DshBackend:   session-986fa3cd… title=WhatsApp伴侣正式版开发与在线升级
   I DshBackend:   session-8888407e… title=聊城市竖屏唯美宣传片
   I DshBackend:   session-cbcfea69… title=图片剪辑30秒竖屏英文视频，增加高级运镜
   I DshBackend:   session-1e0a9319… title=湿巾工厂竖屏英文宣传片
   I DshBackend:   ecc09436… title=null blank=false
   ```
4. 打开侧栏：新增 3 个真实「新会话」（blank true）、原 5 个真实标题、末尾 1 个「未命名会话」；当前「用安卓原生复刻 dsh 手机端」高亮。截图 `docs/reference/android-screens/chat-v11-backend-sessions.png`。
5. 正常重启（**不带 extras**）→ 仍 `session/list ok: 8 sessions`（SharedPreferences 持久化成功）；侧栏仍显示真实列表。
6. 单测 13 条全过：新增 `selectSession` 状态测试 + `DshModelsTest.displayTitle` 回退。

## 已知限制 / 下一步

- **没有登录 UI**：release 版目前无法配置 DSH（debug 用 adb extras）。下一轮做「连接 DSH」: 输入 host / 从带 token 的入口 URL 登录（WebView 取 HttpOnly cookie）并保存；或提供分享连接参数。
- 仅 `session/list` 真数据：sidebar 列表是真会话，但选中别的 session 后聊天内容、标题、GoalBar 仍是静态样例 `ChatUiState.title/timeline`（`selectSession` 只改 selectedSessionId）。
- GoalBar 还没换成 `sessions[i].goalObjective` / `goals/get`；模型目录 / 工作区列表 / 消息与流式事件未接。
- `BackendStatus` 已存到 state 但 UI 上还没有提示（未连接/失败/已连接）；会在连接流程里一起做。
- 侧栏 scroll 中真实 8 条会话比样例会多出滚动；底部「更多」固定不受影响。
- 没有把 `api/session/list` 的 `_request` 结构换成真实分页参数（当前与抓包一致：空对象）。
