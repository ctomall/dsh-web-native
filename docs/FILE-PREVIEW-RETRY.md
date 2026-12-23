# 文件预览读取失败错误态与「点此重试」（v0.545.0，第 434/547 轮）

- 之前 `WorkspaceFilePreview` 读取失败时只显示「读取文件失败：$error」纯文字，用户只能关闭重开。本轮：
  - retry：error态改成 Column（居中），显示错误文本 + `点此重试` Text，`.clickable(role=Role.Button) { watchReload += 1 }`，每点一次触发既有 `LaunchedEffect(scopeId,path,watchReload)` 重新读文件；
  - reload 起始：连接/scope 有效时设 `loading = true; error = null`（此前重试时旧错误可能残留；现在立即转「正在读取文件…」，失败/成功再更新）；未连接分支仍直接 terminal error，不进入读请求分支。
  - 保留 v0.542「复制文本」、v0.543 XLSX图片说明等逻辑不变。
- 真机造错误：Connected 状态右栏搜索临时 `previewretryprobe.txt` 并看到列表结果，然后在 Host 删除该文件后点开它。uiautomator dump 错误 node：
  `读取文件失败：DSH error: {"code":"workspace-file/not-found","message":"no entry at \"previewretryprobe.txt\"","details":{"path":"previewretryprobe.txt"}}`
  重试 node `点此重试` bounds `[449,1319][632,1445]` clickable true。截图 `docs/reference/android-screens/file-preview-error-retry-1080.png`。
  注：先尝试移除 adb reverse 后再打开文件，因已有连接 keep-alive 仍读到了内容，未用于证明错误态；改用删除文件触发 `workspace-file/not-found`。
- 恢复：重新在 Host 创建同内容 `PREVIEW RETRY CONTENT` 文件→点 540,1382→4s 后 dump 出现 `PREVIEW RETRY CONTENT`、`复制文本`，错误/重试消失。
- 删除 Host probe（exists_after=False）重启；`node tools\ui-smoke.mjs`→**16 PASS行/exit0**；134 单测、assembleDebug/lintDebug通过。
- 限制：仅验证 `workspace-file/not-found` 错误和“文件恢复后重试成功”；未覆盖网络断开、权限拒绝、二进制损坏解码失败的统一重试；错误文字为原始 DSH JSON，比较长；重试无取消/进度细节；截图为 light。
## v0.546.0 第 435 轮：把原始 DSH JSON 错误显示成简短可行动文案

- 新增 `FilePreviewErrors.kt` 的 `describeFilePreviewError(message)`：
  - 先把 JSON 转义的 `\/` 还原为 `/`，再 lowercase 匹配；
  - `workspace-file/not-found` → `文件不存在或已被移动`；
  - `failed to connect` / `connect timed out` / `timeout` / `timed out` → `无法连接 DSH，请检查连接后重试`；
  - `workspace-file` + `permission` → `没有读取该文件的权限`；
  - 其它原文返回；`RightSidebarContent` error Text 改为 `读取文件失败：${describeFilePreviewError(error.orEmpty())}`。
  - 首版测试漏了真实 JSON 的 `workspace-file\/not-found` 转义导致真机仍旧原文；已加入 normalization 与 escaped-slash 单测（首失败修正后通过）。
- 单测新增 `FilePreviewErrorsTest.describesNotFoundAndTransportFailuresConcisely`（4断言），**总135**。
- 真机重复 v0.545 的删除文件流程：错误 node 变 `读取文件失败：文件不存在或已被移动` bounds `[240,1227][840,1280]`，重试 `[449,1266][632,1392]`；截图 `docs/reference/android-screens/file-preview-friendly-error-1080.png`。重建同内容文件→点 540,1329→4s dump `PREVIEW RETRY CONTENT`、`复制文本`回来；删 probe 重启；`node tools\\ui-smoke.mjs`→16 PASS行/exit0；135单测/assembleDebug/lintDebug通过。
- 限制：只映射这三类常见错误，其它仍原样（可能长）；映射基于字符串包含而非结构化错误码；文案只在文件预览错误态；没有重试 cancel/进度。
