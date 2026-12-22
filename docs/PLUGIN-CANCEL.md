# 插件安装/移除等待中取消（v0.454.0，第 343/456 轮）

## 改动

- `DshApiClient.rpc` / `rpcResult` 改为 suspend（调用都在 `withContext(Dispatchers.IO)` 内，无需改调用方）；新增 `watchHttpCancellation(job, disconnect)`：
  - 在独立 `CoroutineScope(Dispatchers.IO + SupervisorJob())` 每 25ms 查看调用 Job 的 `isActive`；Job 进入取消（isActive=false 且 isCancelled=true）立即 `HttpURLConnection.disconnect()`，唤醒阻塞读/写；正常完成则只取消 watcher。
  - rpcResult catch 里 `currentCoroutineContext().ensureActive()`，取消时抛 CancellationException 压过断连 IOException；finally 取消 watcher 并 disconnect。
  - DeepSeek ZIP 上传/账号导入的两个 HTTP 方法也改用同一 watcher（替代原只等最终 completion 的 invokeOnCompletion；原上传循环 ensureActive 仍保留）。
- `PluginsContent`：新增 `addJob`/`removeJob` 持有 `pluginScope.launch`；
  - 安装对话框 busy 时左侧按钮文字「取消安装」且可点击；Dialog 返回键/遮罩也走 onDismiss → 若 busy 则 `addMessage="已取消安装。"` + `addJob?.cancel()`，否则关闭。移除对话框 busy 时按钮「取消移除」，返回/遮罩同样取消 `removeJob`。
  - 现有 catch 对 CancellationException 直接 rethrow（不会改成「安装失败」），finally 清 busy/job，对话框保留并显示已取消提示；成功后仍走原 install/remove 逻辑。
- 限制：取消是针对本机等待/HTTP连接的取消，并丢弃晚到响应；**不保证 Host 的 pnpm 子进程已终止或回滚**。安装若在取消前已完成，Host 可能已写入 profile（本次不存在包失败无副作用）。

## 真机验证

- 安装含改动 debug（当时 v0.453.0/code454 构建）→插件页→添加插件→输入不存在包名 `dsh-cancel-probe-does-not-exist-xyz`→在同一条 device shell `input tap` 中先点安装、`sleep 0.7`、再点 busy 对话框的取消安装。
- 约 0.45s 后 dump：`已取消安装。`，按钮已恢复为「取消 / 安装」（busy已清）；logcat 没有 `installBundle returned` 行（该结果未被处理，RPC阻塞被断开后走取消）。截图 `docs/reference/android-screens/plugin-install-cancelled-1080.png`。
- 重启回 OK；`node tools\ui-smoke.mjs` →16 PASS行/exit0；101单测、assembleDebug、lintDebug通过（无新增单测，纯 socket/协程集成用真机验证）。
- 未验证移除中途取消的同样时序（UI/缓存路径复用安装 Job 模式）；未重测本次 watcher 改动后的 ZIP/账号导入取消（此前 v0.417 已用旧机制真机验证上传取消）。
## v0.455.0 第 344 轮：取消监控器单元测试

- `watchHttpCancellation` 从 private 改 internal（仅测试可见）；新增 `DshHttpCancellationTest`（JUnit4，方法显式 `: Unit` 避免 Kotlin `runBlocking` 表达式返回类型不是 void 导致 initializationError）：
  1. `watcherDisconnectsPromptlyWhenTheCallingJobIsCancelled`：Job 先保持 active 60ms 时未回调；cancel 后 `withTimeout(1000)` 等待 disconnect 回调并 join watcher 成功；验证取消状态（isActive false）即触发、不是最终 completion 才触发。
  2. `watcherDoesNotDisconnectAfterNormalCompletion`：Job.complete() 后 watcher结束且等待60ms回调计数仍0。
- 总单测 **101→103**；首次运行因测试方法返回 Unit? 初始化失败，显式声明返回类型后通过。testDebugUnitTest(103)/assembleDebug/lintDebug通过；无应用行为改动/无新真机截图（上轮 watcher 在 v0.454.0 构建中已真机验证安装途中取消）。
