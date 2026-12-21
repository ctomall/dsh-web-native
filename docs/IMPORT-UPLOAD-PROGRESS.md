# DeepSeek 导入：上传字节进度（v0.416.0，第 304 轮）

- `DshApiClient.deepseekImportArchive(...)` 新增 `onUpload: (sent, total)`；流式复制 ZIP 时累计字节，按
  `shouldReportUploadProgress(sent, lastReported, total, chunk)` 节流：首块、约每 1 MiB、以及 `sent==total` 最后一块回调；
  回调经 `Dispatchers.Main` 更新 UI（`importUploaded`）。
- `SettingsContent` 导入对话框在上传/导入期间显示：
  - `正在上传 ZIP… N%（sent/total 字节）`；
  - sent 达 total 后 `ZIP 已上传，等待 Host 处理…`；
  - 大小未知时显示已发送字节。
  - 开始上传重置 `importUploaded=0`；选新文件/打开对话框也重置。
- 新 `UploadProgress.kt` + `UploadProgressTest` 2 条单测（总 **77→79**）：首块/末块/约每 MiB 节流。
- 真机：安装含改动 debug→设置导入选 11B 假 ZIP→Host 返回原错误 `the uploaded file is not a readable ZIP archive`；
  logcat `DshImport: upload progress reported 11/11 bytes`，确认 onUpload 回调触发；未新增会话（假 ZIP）。
  中途百分比窗口太短未截图；通过节流单测与最终字节回调验证。验证后返回 `OK` 会话。

## 仍缺

- 上传取消已在 v0.417.0 实现（详见 IMPORT-CANCEL.md）；
- 账号导入、添加工作区、导入完成后的历史式字节进度条（目前文本百分比）仍未做。
## v0.420.0 第 308 轮：进度条与状态收尾

- 导入对话框 `importBusy` 时新增 Material3 `LinearProgressIndicator`（trackColor=DshColors.borderL3）：
  - 上传阶段 fraction=importUploaded/importFileSize，文本改一位小数 `正在上传 ZIP… 9.1%（…/… 字节）`；
  - 收到 Host `progress` 后文本改 `正在导入 n/K`，fraction=done/total；
  - `importBusy=false` 后不再显示旧的「正在导入」行/进度条，只保留成功/失败/取消提示。
- 真机：emu-5556 生成 384MiB 全零假 ZIP→导入中约120ms捕获截图与dump：`正在上传 ZIP… 9.1%（36765696/402653184 字节）`、`取消导入`；
  截图 `docs/reference/android-screens/deepseek-import-upload-progress-1080.png`（画面约1.0%时捕获；有横条进度+一位小数文本）。
  返回键取消→「已取消导入。」→删除大文件→切回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 单测总数仍81（UI进度条无新增单测）；仍缺账号导入、添加工作区、导入写入阶段的可靠取消/host回滚语义；`gap-settings` pending。
