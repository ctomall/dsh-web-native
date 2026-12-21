# 修复「加载会话失败：The coroutine scope left the composition」（v0.328.0）

## 用户反馈

Avatars/截图：在大会话（标题 `admin-os`，统计约 387 轮 12199 步）中，聊天页显示
`加载会话失败：The coroutine scope left the composition` 和「点此重试」。

## 根因

`LaunchedEffect` / `rememberCoroutineScope` 在离开组合或切换 key 时会取消协程并抛出
`kotlinx.coroutines.CancellationException`（Compose 的 message 可以是 "The coroutine scope left the composition"）。
`ChatScreen` 的历史加载、`session/list`、模型、事件流等大量 `catch (t: Throwable)` 以及 4 个
`runCatching.onFailure` 把取消也当普通网络失败：写 `historyError`/`BackendStatus.Failed`，然后错误页显示取消消息。
切会话/离开页面时还在加载大的历史时最容易出现。

## 修复

- `ChatScreen.kt`：26 个 `catch (t: Throwable)` 入口统一先
  `if (t is kotlinx.coroutines.CancellationException) throw t`；4 个 `runCatching.onFailure` 同样先 rethrow。
  真失败（IOException/DSH error/超时等）仍走原错误提示与重试；取消不再落地成错误。
- 同时应用到所有主源码的其它 `Throwable` 捕获（AutomationContent 9、RightSidebarContent 17、PluginsContent 6、
  SettingsContent 16、SidebarDrawer 6、底层 client/watch 5）共 **89 处** CancellationException rethrow，避免别的页面
  在离开组合/切换时把取消显示成错误。
- 未改变网络请求、重试、超时或正常错误文案逻辑。

## 验证

- `:app:testDebugUnitTest` → **66 单测通过**；`:app:assembleDebug`、`:app:lintDebug` 通过。
- 安装含修复的最终 debug（0.328.0-debug/code329，含 lint 格式化修正）到 emulator-5556；`node tools\ui-smoke.mjs` → **16 PASS 行 /
  UI-SMOKE PASSED exit0**；随后 logcat 末 2000 行无 `coroutine scope left` / `selected session load failed` 日志。
- 限制：用户截图的大会话+取消时序**没有在现场稳定复现重放**（本地模拟器 host 很快）；修复依据为错误消息/协程取消语义与全代码站点审计。
  回归覆盖的是常规 chat/session 加载正常路径。
