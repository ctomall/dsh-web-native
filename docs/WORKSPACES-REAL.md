# Home 工作区选择器接入真实 workspace/follow baseline（v0.86.0）

- 之前 Home 的 `HOME_WORKSPACES` 是 8 个静态字符串，选择只改 label；sendFromHome 的 cwd 不看 selectedWorkspace。
- 新增 `DshWorkspaceClient`（data/DshWorkspaceClient.kt）：对 `/api/remote.mux` 发 `{type:open, endpoint:"workspace/follow", payload:{args:{}}}`，读取首个 `value.type=="baseline"` 的 `value.items`，转发 baseline 后关闭。
- ChatScreen `LaunchedEffect(connection)`：
  - 收集 items → title/path；写入 workspaceTitles/workspacePaths；
  - 若当前 selectedWorkspace 不在真实 titles 中（初始「默认工作区」不在），改成 `default-workspace` 或第一个；
  - log `DshWorkspace: workspace/follow baseline ok: 8 workspaces titles=erp|…|default-workspace`。
- HomeContent/HeroWorkspaceRow/WorkspaceMenu 增 workspaces 列表参数；加载前/失败 fallback HOME_WORKSPACES；菜单过滤真实 titles。
- sendFromHome 与侧栏 newChat 的 cwd 选择：优先 `workspacePaths[ui.selectedWorkspace]`，否则旧 fallback（当前会话 cwd / 第一个有 cwd 的会话）。
- 真机：
  - 启动 log baseline ok 8 workspaces；Home 显示 `default-workspace`（真实名）不是静态「默认工作区」。
  - 打开菜单看到真实项；选 `erp` → Home header 变 erp；点发送（draft 帮我创建一个 DSH 插件）→ log session/create ok session-2c9e8179…。
  - 用 host session/list 查该 id：`cwd="F:\\erp"`，证明选中工作区真的进入新会话 cwd；prompt accepted 后仍 no API key 错误。
  - 截图 `chat-v86-home-workspace-erp.png`。
- 28 单测 + assembleDebug 通过。

## 未做 / 限制

- 只用 workspace/follow 的首个 baseline；未持续 follow 后续 rename/create/delete/pin/archive 增量和重连。
- 选择 workspace 只在内存，不持久化；「添加工作区…」仍 no-op。
- baseline 失败时退回静态 HOME_WORKSPACES；baseline 前用户可能短暂看到「默认工作区」；cwd 旧 fallback 仍保留。

## v0.87.0：所选工作区本地持久化
- SharedPreferences dsh_ui_prefs 新 key selected_workspace；同 selected_mode 用 workspaceRestored 门控：
  - LaunchedEffect(Unit) 读 saved → 非空 ui.copy(selectedWorkspace=saved) → workspaceRestored=true；
  - LaunchedEffect(ui.selectedWorkspace, workspaceRestored) 在 restored 后写回。
- 与 baseline 交互：启动 saved=erp 时 baseline titles 含 erp → 保留；saved 无效时 baseline 的 fallback 逻辑会切到 default-workspace 并写回新值。
- 真机：首次启动保存 selected_workspace=default-workspace；Home 选 erp → prefs=erp；force-stop/start 后 prefs 仍 erp，再进 Home uiautomator 显示「erp | 标准模式」。
- 28 单测 + assembleDebug 通过。
- 限制：仅本地 title，不跨设备；baseline 更换 title/删除 workspace 时回退 default；「添加工作区」仍占位、follow 增量仍未接。

## v0.89.0：workspace/follow 首 baseline 后真正关闭 WebSocket
- DshWorkspaceClient.onMessage 收 baseline 后之前调 finish()，但 finish() 只关闭 channel/shutdown，不调用 socket.close；ChatScreen 的 finally client.close() 又因 finished==true 直接 return → WebSocket 实际未关闭，host 会保留订阅 socket。
- 现在 onMessage baseline trySend 后调用 close()（socket.close(1000,"baseline received") + 关闭 channel + shutdown）；onFailure/onClosed 仍走 finish()。
- 编译后安装真机启动：log baseline ok 8 workspaces，pid 仍在、无崩溃；28 单测 + assembleDebug。
- 限制：仍未做 follow 增量/重连（现在是一次性 baseline 后断开）。

## v0.99.0：打开 Home 工作区菜单时重新读取真实 baseline
- 把 ChatScreen 的 baseline 抓取代码提为本地 suspend fun refreshWorkspaces(conn)。
- 原 LaunchedEffect(connection) 启动时仍抓一次；新增 LaunchedEffect(connection, ui.workspaceMenuOpen)：!workspaceMenuOpen 直接 return，打开菜单时重新抓一次 baseline 并更新 titles/paths（workspace 改名/新增无需重启 app 才看见）。
- 真机：启动 log baseline ok（15:51:28.644）；右栏→更多工具→创建你的插件→Home 点 erp 打开菜单后 log 15:51:37.867 再次 baseline ok → 菜单可显示刷新列表。
- 29 单测 + assembleDebug 通过。
- 限制：仍然是一次性 baseline 后关闭；未持续接收 upsert/replace/remove 增量；菜单打开期间才刷新，其它屏幕不会实时更新。
