# 工作区文件列表加载失败：友好文案 +「点此重试」（v0.551.0，第 440/553 轮）

- 之前文件列表 `error != null` 只显示 `加载文件失败：$error` 纯文字，刷新只能靠右上刷新图标。本轮 `WorkspaceSidebarContent`：
  - 列表 error 分支改成居中 Column：`加载文件失败：${describeFilePreviewError(error.orEmpty())}` + `点此重试` Text，`.clickable(role=Role.Button) { refreshKey += 1 }`，复用已有列表重取；header 刷新图标不变。
  - `workspace-file/not-found` 等经既有 helper 显示为「文件不存在或已被移动」，不再直接塞原始 DSH JSON。
- 真机：Host 创建临时目录 `retrydirprobe` + `inside.txt`；Connected 右栏搜索→点目录进入（dump见 inside.txt）。然后在 Host 删除该目录→点 header 刷新（948,150）→dump：
  - `加载文件失败：文件不存在或已被移动` bounds `[240,1231][840,1284]`
  - `点此重试` bounds `[449,1270][632,1396]` clickable true enabled true
  - 截图 `docs/reference/android-screens/file-list-error-retry-1080.png`。
- 恢复：重新创建 `retrydirprobe/inside.txt`→点 `540,1333`→3s 后 dump 出现 `inside.txt`，错误/重试消失。
- 删除 Host probe 目录（dir_exists_after=False）、重启；`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**；137 单测、assembleDebug/lintDebug通过。
- 限制：仅验证目录不存在 not-found 的列表错误；未覆盖权限拒绝/网络断线/搜索错误态；搜索错误尚未加同样重试；错误文案基于字符串映射；截图为 light。
## v0.552.0 第 441 轮：搜索错误态同样友好+重试；未连接时不显示无效重试

- 搜索错误分支（`searchOpen && searchQuery.isNotBlank() && searchError != null`）从单行 `搜索失败：$searchError` 改为居中 Column：
  - `搜索失败：${describeFilePreviewError(searchError.orEmpty())}`；
  - 有有效连接时显示 `点此重试` Text + `.clickable(role=Role.Button){ refreshKey += 1 }`，复用既有 search effect key（会先 delay250 再查）。
- 发现并修复上一轮重试入口的无效场景：文件列表/搜索/文件预览的 `点此重试` 现在仅在 `connection != null && !scopeId.isNullOrBlank()` 时显示；若处于「未连接 DSH」，只显示错误说明，不提供点了也没用的重试（应由会话错误态的重试/重新连接先恢复连接）。
- 真机离线（remove adb reverse + restart15s）打开右栏→工作区文件：dump 只显示 `加载文件失败：未连接 DSH` `[324,1274][756,1327]`，无「点此重试」；点搜索图标输入 retry→dump 只显示 `搜索失败：未连接 DSH` `[359,915][721,968]`，无「点此重试」。恢复 reverse/重启后 `node tools\\ui-smoke.mjs`→首次遇到一次多项时序失败，立即重跑得到 **16 PASS行/exit0**。137 单测、assembleDebug/lintDebug通过。
- 限制：搜索错误仅在 disconnected 分支真机验证了文案+隐藏重试；连接有效但搜索 RPC 失败的路径未取得真机错误（代码复用刚验证过的 refreshKey 重试机制），恢复点击未独立真机验证；错误映射仍基于字符串。
