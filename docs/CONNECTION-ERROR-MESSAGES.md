# 连接/鉴权错误文案扩展与连接对话框复用（v0.554.0，第 443/556 轮）

- `describeFilePreviewError`（现已由文件预览、文件列表、搜索、聊天历史、连接对话框共用）的映射扩展：
  - `unauthorized` / `HTTP 401` / `invalid token` → `连接凭证无效或已过期，请重新连接 DSH`；
  - `failed to connect` / `connect timed out` / `timeout` / `timed out` / `unable to resolve host` / `connection refused` / `network is unreachable` → `无法连接 DSH，请检查连接后重试`；
  - 原有 workspace-file/not-found→文件不存在或已被移动、workspace-file+permission→没有读取该文件权限、未知原文返回均保留。匹配前仍 `\/`→`/` 并 lowercase。
- `ChatScreen`：
  - `connectionStatusText` 的 `BackendStatus.Failed` 改为 `连接失败：${describeFilePreviewError(status.message)}`；
  - `ConnectionDialog` 的 `error` 显示也经同一映射（例如用户粘贴 token 校验失败或登录 RPC 鉴权失败时不直接显示长原文）。
- 单测 `FilePreviewErrorsTest` 同函数内增加 Unable to resolve host、HTTP401 unauthorized、Invalid token 断言（测试函数总数仍137；本轮未新增文件）。
- 真机回归：安装含改动 debug→`adb reverse --remove tcp:53999`→重启15s→dump 仍 `加载会话失败：无法连接 DSH，请检查连接后重试` `[116,410][947,468]`、`点此重试` `[440,454][623,580]`；恢复 reverse 点531,517→5s后 `TEXT=OK`。随后 `node tools\\ui-smoke.mjs`→**16 PASS行/exit0**；137单测、assembleDebug/lintDebug通过。
- 限制：新扩展的 401/解析/拒绝连接映射只有 JVM 断言；未在设备上构造错误 token 的 ConnectionDialog 屏幕验证；字符串包含映射可能把含关键词的其它错误归入这些文案；非匹配错误仍原样。
