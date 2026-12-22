# DeepSeek 会话 ZIP 导入（v0.368.0，第 257/300 轮）

## 已做

- 设置 → 通用设置 → 数据管理 → 「导入 DeepSeek 会话」的「导入」按钮（原来 no-op）现在打开原生导入 Dialog：
  - 打开时调用 Host `deepseekChatImport/limits`（真机返回 maxUploadBytes 5,368,709,120、maxSessions 1000、
    account true）并用 `workspace/follow` baseline 读取工作区列表；实机显示 default-workspace 和「切换」。
  - 通过 Android Storage Access Framework 选 ZIP（`OpenDocument`），显示文件名/字节数；超过 Host 上限时不上传。
  - 点击「导入」以 `application/octet-stream` 流式 POST 到
    `api/deepseek-chat-import/archive?workspaceId=…`（同 Cookie，NDJSON）：读取 `progress {done,total}` 显示「正在导入 n/K」，
    读取 `outcome {ok,value|error}` 显示成功摘要（会话数/总数/超上限/跳过/workspacePath）或错误。
  - 实现位置：`DshApiClient.deepseekImportLimits()` / `deepseekImportArchive(...)`；`SettingsContent` 的 import dialog。`n  - v0.415.0：outcome.ok 后调用 `DshApiClient.listSessions()` + `state.adoptSessionList(latest, state.selectedSessionId)` 自动刷新会话列表；失败则仍提示重开侧栏。
- 真机验证（emulator-5556，reference Host）：
  1. 11 字节假 ZIP → Host `outcome.ok=false` → Dialog「导入失败：the uploaded file is not a readable ZIP archive」。
  2. 756 字节最小合法导出（manifest export_format_version=3、一条索引、一条 USER REQUEST + ASSISTANT RESPONSE）→
     「正在导入 1/1」→「导入完成：1 个会话（共 1 个）→ C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace」。
  3. 重启 app 后在侧栏看到新会话 **Imported probe — native Android**；点开可见原提问
     `Hello from imported export` 和回答 `Imported reply OK`。
- 截图：`docs/reference/android-screens/deepseek-import-success-1080.png`、
  `docs/reference/android-screens/deepseek-import-chat-1080.png`。
- UI smoke 在导入改动后仍 **16 PASS 行 / UI-SMOKE PASSED exit0**；71 单测/assemble/lint 通过。

## 仍未做 / 限制

- v0.431.0：已接入「从 DeepSeek 账号导入」客户端（POST /api/deepseek-chat-import/account，export/download/progress/outcome，进度条、错误映射、取消复用），详见 DEEPSEEK-ACCOUNT-IMPORT.md。参考Host无登录账号只验证 signed-out；未实现账号登录UI/账号卡片、未验证成功导出；「添加工作区…」未做。
- v0.416.0：上传阶段有字节进度文本（首块/约每1MiB/末块回调；`UploadProgress.kt`+2单测，总79）；`progress` 仅统计已写入会话数。v0.417.0 上传中可取消（按钮「取消导入」/返回键→job.cancel+disconnect，真机384MB取消后Host槽位释放可重试，详见 IMPORT-CANCEL.md）。
- v0.415.0 已做成功后自动刷新（见上）；保留的限制：账号导入成功路径未验证（客户端+错误路径已做）、添加工作区。真机无重启打开侧栏即见新导入的 `Imported auto-refresh probe`（截图 deepseek-import-autorefresh-1080.png）。
- 文件选择器允许任意 MIME；非 ZIP 由 Host 拒绝并显示错误。未做浏览器版拖放或“重新选择”文件校验细节。
- 这是 gap-settings 的部分完成，仍保留 pending（快捷键编辑、可编辑添加提供商/高级设置、语言切换、账号登录UI及成功导出验证等）。
