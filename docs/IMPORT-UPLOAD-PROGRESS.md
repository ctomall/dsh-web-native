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

- 上传取消仍未做（上传中关闭按钮禁用），没有可中止的 `HttpURLConnection.disconnect` 取消路径；
- 账号导入、添加工作区、导入完成后的历史式字节进度条（目前文本百分比）仍未做。
