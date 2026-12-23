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
