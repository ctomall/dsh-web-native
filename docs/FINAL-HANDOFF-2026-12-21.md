# 交接快照（2026-12-21，第 271/300 轮写稿；最终状态见 CLOSEOUT-300）

> **最新同步（第 330 轮，v0.441.0 docs-only）：** 最新已发布 **v0.440.0 / versionCode 441**（workflow `50964464359`，size 11,919,538，sha256 `4c16e4f8…`）；最新 app 代码 v0.440.0，emulator-5556 安装 **v0.440.0-debug / code441**；**95 JVM 单测**、assemble/lint 绿，`node tools\ui-smoke.mjs` → **16 PASS 行 / exit0**。goal active revision 24、roundsStarted 330、maxGoalRounds 2147483647；**原始目标未达成，仍 8 pending，勿标 complete**。以下第 300 轮内容为历史写稿；最新变更摘要见 `docs/DOCS-SYNC-330.md`，逐轮记录见 `docs/PROGRESS.md` 末尾。

> 本文件按当前进度编写，顶部版本为写稿时最新；截止轮次与发布号以 git/最新 release 为准。

## 仓库 / goal / 时间线

- 仓库：`C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`（main）。
- 会话 cwd：`F:\dsh-app`。目标：独立 Kotlin + Jetpack Compose 原生 Android 复刻 DSH Web 手机版，逐屏扩展、截图/录屏验收、每版 GitHub 在线升级。
- goal id：`goal-6616c633-f33d-46c6-9282-cd02a78449bc`，active，maxGoalRounds **300**，当前轮 **271**。
- timeline tree：`tree-23fda552dba66d60`，**8 个 pending**：`gap-settings`、`gap-files`、
  `gap-terminal`、`gap-motion`、`gap-tools`、`accept-screens`、`accept-motion`、`gap-plugins`。
  **原始目标未达成，不要 update_goal complete。** 到 300 若 blocked round-limit，只有用户解除后才 edit max / resume。
- 写稿时最新发布：**v0.381.0 / versionCode 382**（docs-only；run `50772842510`；size 11,886,774；
  sha256 `9408a5e4…`）。上一条 app 代码发布：**v0.368.0 / code369**（DeepSeek ZIP 导入；run `50759637637`；
  sha256 `775bd176…`；size 11,886,774）。
- 质量门：**71 条 JVM 单测**；`testDebugUnitTest` / `assembleDebug` / `lintDebug` 每轮绿化。
  emulator-5556 最近安装 debug：**v0.367.0-debug / code368**（含 v0.368 app 代码，bump 在验证后）；
  `node tools\ui-smoke.mjs` 导入改动后仍 **16 PASS 行 / exit0**（末项 read-image-preview）。
- 公开包校验：`QA-370.md`（v0.370.0 APK size11,886,770 / sha c3ada832… / aapt2 code371/0.370.0 / apksigner dbcdeaef…）。

## 最近真正落地的 app 改动（v0.330 以后）

- **v0.368.0 DeepSeek ZIP 上传导入**（重大）：
  - `DshApiClient.deepseekImportLimits()` 调 `deepseekChatImport/limits`；
    `deepseekImportArchive(workspaceId, InputStream, contentLength, onProgress)` 以 Cookie + `application/octet-stream`
    流式 POST `/api/deepseek-chat-import/archive?workspaceId=…`，解析 NDJSON `progress {done,total}` / `outcome`。
  - 设置→通用→数据管理→「导入 DeepSeek 会话」→ Dialog：读 limits（真机 5,368,709,120B / 1000 会话 / account=true）、
    `workspace/follow` baseline 取工作区（8个，默认 default-workspace，可切换）、SAF `OpenDocument` 选 ZIP、大小上限、
    进度、成功/失败摘要。
  - 真机：11B 假 ZIP → Host outcome 错误 `not a readable ZIP archive`；756B 最小合法导出（manifest v3 / index / 1 USER REQUEST + 1 ASSISTANT RESPONSE）
    → `正在导入 1/1` → 成功 1 个会话 → 重启侧栏出现 `Imported probe — native Android`，聊天显示 `Hello from imported export` / `Imported reply OK`。
  - 截图：`docs/reference/android-screens/deepseek-import-success-1080.png`、`deepseek-import-chat-1080.png`。
    文档 `docs/DEEPSEEK-IMPORT.md`。reference Host default-workspace 留下该合成会话，未删除。
  - 未做：账号导入（account=true 但未实现 OAuth/导出轮询）、上传字节进度/取消（上传中按钮禁用）、添加工作区、成功后自动刷新会话列表。
- v0.363.0：设置版本卡从硬编码 0.3.0-rc.4 → `BuildConfig.VERSION_NAME/VERSION_CODE`，真机截图 `settings-version-1080.png`，`docs/VERSION-DISPLAY.md`。
- v0.356.0：「添加模型提供商」no-op → 打开只读 `settings/describe` 配置 Dialog（`docs/PROVIDER-CONFIG-LINK.md`；不是可编辑添加提供商表单）。
- v0.352.0：插件页「? 插件说明」no-op → Dialog（`docs/PLUGIN-HELP.md`，截图 `plugin-help-dialog-1080.png`；当时 Host 239插件/29包）。
- v0.349.0：「模型」标题可折叠模型行/删除/添加/notice（`docs/MODEL-COLLAPSE.md`，截图 `model-section-collapsed-1080.png`）。
- v0.347.0：Agent 预设「模式说明」「如何使用」Dialog（`docs/PRESET-HELP.md`，截图 `preset-mode-help-1080.png`）。
- v0.343.0：TIFF Orientation tag 1..8；orientation6 真机 160×96→显示96×160（`tiff-orient6-preview-1080.png`）。
- 更早：TIFF LZW/Deflate、ODS 同行分列/repeated/合并槽位、终端 rows/alt screen/scroll等 12 单测；快捷键只读Dialog；
  CancellationException 误报修复（89处守卫，`docs/CANCEL-BUGFIX.md`）。
- 文档-only 发布 v0.369→v0.381：每版把收口/交接/验收/READM/PROGRESS/CHANGELOG 同步；
  第250轮 `CHECKPOINT-250.md`；第262轮刷新 `FINAL-VERIFICATION.md` 顶部；第260轮 QA-370。

## 环境 / 发布流程（每轮）

1. 修改后 `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --console=plain`。
   debug 安装：`adb -s emulator-5556 install -r app\build\outputs\apk\debug\app-debug.apk`。
   模拟器正常时 UI 冒烟前切回 OK 会话（当前可 `am start` → 等9s → tap69,66 → tap(300,1498) → 等2s → dump验证 `OK`）。
2. 文档：`docs/PROGRESS.md` 追加轮节；`CHANGELOG.md` 顶部加版本段；README `## 当前状态（vX，第N轮）`、
   当前/已发布版本、docs 链接；CLOSEOUT/STATUS-180/200、HANDOFF、ACCEPTANCE 的“最新已发布”行同步（替换前先 `Select-String` 看实际旧值，过去替换漏过旧版本）。
3. `node tools\bump-version.mjs minor` → commit → `git push origin main` → `git tag -a vX -m …` → `git push origin vX`。
4. `Start-Sleep 5; gh run list --repo ctomall/dsh-web-native --limit 1 --json databaseId --jq '.[0].databaseId'` → `gh run watch <id> … --exit-status --interval 6`。
   若 Maven 429 或失败：`gh run rerun <id> --failed` 再 watch；若 gh API EOF，先 `gh run view <id>` 再 watch。
5. 下载 `https://github.com/ctomall/dsh-web-native/releases/latest/download/update.json` 到
   `C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\.tmp\update-public-0XXXX.json`，核对 versionName/code/size/sha。
6. 把 PROGRESS «待发版» 行改已发布 + workflow run/sha8；README 当前版本括号改已发布截止；commit/push。
7. `timeline_tasks` 在该 tree 的 acceptance/gaps 下加 done 任务（中文 note≤400字），必要时更新 gap note。
8. 最终中文总结：版本/run/sha、改动与验证、限制、timeline，不改 goal。

- `$env:ANDROID_HOME=E:\dev\android-sdk`；adb `…\platform-tools\adb.exe`；aapt2/apksigner `…\build-tools\36.0.0\`。
- bundled python（Pillow/fixtures） `C:\Users\sdkmgj\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe`。
- 临时 UI dumps `F:\dsh-app\.tmp\emu2\*.xml`，`ui-text.mjs` / `ui-edittext.mjs`；临时 probe 文件尽量不留 default-workspace 根。
- 参考 host 通常 `http://127.0.0.1:53999`（wrapper `F:\dsh-app\.tmp\refhost-start-with-pnpm.ps1`）；若停重起后
  `adb -s emulator-5556 reverse tcp:53999 tcp:53999`。emulator-5556 AVD `pocket`；其它端口别动。设备 light/font1.0/1080x2400/density420/night no。
- DSH asar：`D:\deepseek\resources\app.asar`；可写小 Node 脚本解析 header 提取文件到 `.tmp`。DeepSeek 导入 Host 源码已在 `.tmp`（README.zh.md、dsi-types.ts 等）。

## 仍要做什么（从 8 pending 里挑可验证小步）

1. `gap-settings`：自定义快捷键编辑；可编辑添加模型提供商/高级设置；语言切换；DeepSeek 账号导入/上传取消/自动刷新。
2. `gap-files`：xls；Office样式/图片/表格结构；ODS 合并视觉/样式/公式/图片；TIFF JPEG/CMYK/tiled/多页；PackBits仅单测。
3. `gap-terminal`：宽字符宽度、完整VT、更多控制、真机 ANSI 实测；已有 CR/CSI/2D/alt/scroll/L/M等12项单测。
4. `gap-motion`：时长/easing/菜单fade/tab/dialog/滚动录屏；多尺寸/无障碍长期矩阵。
5. `gap-tools`：每类型独立工具卡、终端/搜索专用视图。
6. `accept-screens`：更多错误态/无障碍/大字号/横屏。
7. `accept-motion`：正常时长/easing/菜单/tab/dialog/scroll。
8. `gap-plugins`：requestId进度/取消、本地文件选择器、只读受限条目实测、非空 Registry/approvedBuilds/pendingBuilds 真实流程。
