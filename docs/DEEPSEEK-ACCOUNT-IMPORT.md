# DeepSeek 导入：从账号导入客户端（v0.431.0，第 319 轮）

## 已实现

- `DshApiClient.deepseekImportAccount(workspaceId, onExportState, onDownload, onProgress)`：
  - `POST {base}/api/deepseek-chat-import/account`，`Content-Type: application/json`，`Accept: application/x-ndjson`，携带同一 Host Cookie。
  - body：`{ workspaceId, client: { version: BuildConfig.VERSION_NAME, locale: Locale.getDefault().toLanguageTag(), timezoneOffsetSeconds: TimeZone.getDefault().getOffset(now)/1000 } }`（正数表示东区，与 DSH 客户端 `-getTimezoneOffset()*60` 一致）。
  - 逐行读取 NDJSON：`export`（`requesting`/`waiting`）、`download`（`received`、可空 `total`）、`progress`（`done`/`total`）、`outcome`（成功/失败及 error.reason/message）。
  - 沿用 `Job.invokeOnCompletion` 取消时 `HttpURLConnection.disconnect()`、读取循环 `ensureActive()`；outcome 失败返回 `errorReason`（archive 失败也顺带保留 reason）。
- `SettingsContent` 导入对话框：`importLimits.account == true` 时在 ZIP 文件选择上方显示主按钮「从 DeepSeek 账号导入」与说明「或上传从 DeepSeek 官网导出的 ZIP 文件」。
  - 点击后复用 `importBusy/importJob`：显示请求导出 / 等待 DeepSeek 生成导出 ZIP / 下载字节进度与进度条 / 导入 n/K。
  - 成功走 `listSessions()`+`adoptSessionList` 自动刷新；错误按 reason 映射：`signed-out`、`no-chat-account`、`export-timeout`，其余用 Host message。
  - 取消按钮/返回键仍调用 `importJob.cancel()`；账号导入的取消路径复用同一断开机制，未单独真机测。
- `DshDeepseekImportOutcome` 新增 `errorReason: String?`，仅客户端展示用，不影响原有 ZIP 导入。

## 真机验证（参考 Host 未登录 DeepSeek 账号）

- 安装含改动 debug（当时 v0.430.0-debug / code431）；设置→通用设置→导入 DeepSeek 会话：对话框显示蓝色「从 DeepSeek 账号导入」+ 文件来源说明。
- 点击按钮中心后：对话框出现红色中文「DeepSeek 账号未登录、登录已失效，或 Host 未挂载账号服务。请先在 Host 的账号设置中登录后重试。」；按钮恢复可点击、未崩溃。
- logcat：
  - `DshImport: account import start workspace=de6196f9-…`
  - `DshImport: account import failed: signed-out no DeepSeek account is signed in, or the sign-in changed during the import`
- 截图：`docs/reference/android-screens/deepseek-import-account-signedout-1080.png`。
- `node tools\ui-smoke.mjs` → **16 PASS 行 / exit0**（已另按原 ZIP 路径多次真机成功导入，见 DEEPSEEK-IMPORT.md）。
- JVM 单测仍 **90**（账号 HTTP 客户端没有新增 MockWebServer 单测；真机验证了 endpoint/JSON/NDJSON error 路径）。

## 仍未完成 / 限制

- **未验证成功导出/导入**：参考 Host 当前没有已登录的 DeepSeek 账号，只验证了真实路由返回 `signed-out`；需要登录账号后复测 export→download→import 全流程。
- 未实现账号登录 UI/账号卡片/退出登录：界面仅提示去 Host 的账号设置登录，不能像网页版一样弹出登录或显示头像/邮箱。
- `limits.account` 只说明 Host 有账号服务，不代表已登录；按钮在未登录时仍显示并给出错误，与网页版隐藏/引导登录略有差异。
- `gap-settings` 仍 pending；ZIP 全流程仍是已完整真机验收的导入路径。
