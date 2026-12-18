# 原生「连接 DSH」界面 + token 换 cookie（v0.12.0）

日期：2026-12-18 · goal round 12

## 用户路径

1. 打开侧边栏，点最底部「更多」行（`onMoreClick`）→ 出现原生模态 `ConnectionDialog`（不再只是 debug extras）。
2. 粘贴 `dsh web` 输出的入口链接，例：`http://127.0.0.1:53999/?token=…`。
3. 点「连接」→ `DshAuthClient.exchangeEntryUrl()` 执行 token 换票：
   - `GET` 入口 URL，**不跟随重定向**（instanceFollowRedirects=false）；
   - DSH token auth 的响应是 `303 See Other`、`Location: ./`、`Set-Cookie: dsh-auth-…`（已在 `dsh-host-authentication-token/src/browser-auth.ts` 的 `authorizeIndex → exchange` 核实）；
   - 取 `Set-Cookie` 中 `dsh-auth-*` 的第一段（去掉 `; Path…`），baseUrl 用 `scheme://authority`；
   - 成功后先用 `DshApiClient(conn).listSessions()` 验真，失败则不保存并把错误显示在对话框红字里。
4. 成功 → `DshConnectionStore.save()` 写 SharedPreferences → 提升的 `connection` state 变化 → `LaunchedEffect(connection)` 重新拉 `session/list` → 侧栏真实 8 条出现。
5. 再次打开对话框会看到状态：`已连接 · 8 个会话` / `正在连接…` / `连接失败：…` / `尚未连接 DSH`。

## 改动

- 新增 `data/DshAuthClient.kt`（见上）。
- `ChatUiState.connectionDialogOpen`；`ChatScreen` 的 `connection` 从 `val remember` 改成 `var ... by remember { mutableStateOf(...) }`；BackHandler 优先关闭对话框；对话框由 `ConnectionDialog`（Dialog + usePlatformDefaultWidth=false，342px 宽）实现；`SidebarDrawer` 新增 `onMoreClick`。
- `AndroidManifest.xml`：主 manifest 设 `android:usesCleartextTraffic="true"`（DSH 本地 host 常是 http://192.168.x.x:53999，需放行；走 HTTPS 远程入口也兼容）。安全提示：DSH 自身有 token/cookie 认证；若用户连公网地址应优先 HTTPS。
- 相关现有：`ChatUiState.connectionDialogOpen` 触发 BackHandler 第一分支；`DshConnectionStore` 只存 app 私有 prefs，不写日志。

## 验证

- 重启隔离参考 DSH host（same DSH_HOME，port 53999）拿新 token URL；`curl -D -` 确认 `303 + location: ./ + set-cookie: dsh-auth-*`（旧 cookie 随之失效）。
- 模拟器：打开「更多」→ 截图 `chat-v12-connect-dialog.png`；点输入框，`adb shell input text <tokenURL>` 后 uiautomator 读回字段完全等于 URL → `chat-v12-connect-dialog-filled.png`。
- 第一次直接点原按钮坐标被软键盘顶掉（对话框被点外关掉）；验证流程改为先 `input keyevent 4` 收键盘，再用 uiautomator 重新取「连接」按钮 bounds → tap 949.5,1564。
- Logcat：`I DshBackend: session/list ok: 8 sessions`（新 token 换票成功的直接证据）。
- 正常 force-stop 后**不带 extras** 重启：再次 `session/list ok: 8 sessions` → 新 cookie 已持久化。
- 截图：`chat-v12-connect-after-login.png`、`chat-v12-connect-persisted.png`（均为真实 8 会话的侧栏 / 回到旧的 sidebar 状态）。
- 新增单测 `DshAuthClientTest`：用本地 ServerSocket 假服务验证 `303 + Set-Cookie → DshConnection(base,cookie)` 与错误 token 401 → 异常。单测总数 **14** 条，全过。
- v0.12.0（versionCode 13）bump + CHANGELOG，待发版。

## 仍未完成

- 会话消息没接（`session/page` 已调研：POST args `{request:{address:{kind:"session",sessionId}}}` 返回 336 条 records / hasMore true 1.1MB；下一步写 parser 替换 SampleChat timeline）。
- 接 session 点击仅改 selectedSessionId；切换会话不换内容。
- 对话框无「断开/清除连接」、「在浏览器中登录」按钮；「更多」在 web 里本来是账号菜单，这里暂被改为连接入口。
- 没有状态 toast；连上后的状态只显示在对话框和 logcat。
