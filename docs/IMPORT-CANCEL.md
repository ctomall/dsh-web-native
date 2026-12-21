# DeepSeek 导入：上传中取消（v0.417.0，第 305 轮）

- 导入对话框在 `importBusy` 时左侧按钮从「关闭」变为「取消导入」；Android 返回键/点击遮罩触发的
  `Dialog.onDismissRequest` 也走同一取消逻辑（设置 `importNotice="已取消导入。"` 并 `job.cancel()`）。
- `SettingsContent` 持有 `importJob`；导入结束 finally 里 `importBusy=false; importJob=null`。
- `deepseekImportArchive`：
  - 上传循环每块前 `currentCoroutineContext().ensureActive()`，NDJSON 读取循环每次也检查；
  - 通过 `Job.invokeOnCompletion` 在协程取消时 `HttpURLConnection.disconnect()` 以唤醒阻塞的 socket 读写；
  - catch 中若已取消用 `ensureActive()` 抛出 CancellationException（压过 socket IOException），finally dispose 回调并断开连接。
- 真机验证：在 emulator Download 生成 384MiB 全零假 ZIP；导入开始约 350ms 后发 `adb shell input keyevent 4`（对话框返回键取消）：
  - dump 显示「已取消导入。」，按钮已回到「关闭」/「导入」（不再 busy）；
  - 随后同一对话框选 11B 假 ZIP 再次导入，Host 正常返回 `not a readable ZIP archive`（说明取消释放了 Host 单导入槽位）；
  - logcat 第一次取消无 outcome，第二次有 upload progress 11/11 与原错误。验证后删除 384MiB 临时文件并切回 OK 会话。
  - 未在取消瞬间截屏（当时只 dump 到取消后的状态）；UI 文案的中段 `正在上传…` 在 384MiB 上传期间存在但未截到。
- 单测总数保持 **79**（取消逻辑是 HTTP/socket 与协程集成路径，本次用真机验证；`UploadProgressTest` 仍覆盖节流）。
- 仍缺：DeepSeek 账号导入、添加工作区（及“上传后 Host 处理中取消”的语义只依赖 socket 断开/协程取消，未必能中止 Host 已开始写入的会话；本次只验证上传阶段取消且 Host 槽位释放）。`gap-settings` 仍 pending。
