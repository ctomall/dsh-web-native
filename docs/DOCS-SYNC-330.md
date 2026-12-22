# 收口文档同步（第 330 轮，v0.441.0，2026-12-22）

## 最新事实（以本节为准）

- 仓库 main；最新已发布 **v0.440.0 / versionCode 441**：workflow `50964464359` 成功，size **11,919,538**，sha256 `4c16e4f8d6c33c083a866cf3e37cac243fffdc8312f8ae856c7601d424c2ab68`。本同步随 **v0.441.0 / versionCode 442**（docs-only）发布。
- 最新 app 代码为 **v0.440.0**（TIFF 16-bit palette 等）；已安装 emulator-5556 debug **v0.440.0-debug / versionCode 441**。
- 质量门：**95 条 JVM 单测**、`:app:testDebugUnitTest`、`:app:assembleDebug`、`:app:lintDebug` 通过；安装上述 debug 后 `node tools\ui-smoke.mjs` → **16 PASS 行 / UI-SMOKE PASSED / exit0**。
- goal `goal-6616c633-f33d-46c6-9282-cd02a78449bc`：active、armed、revision 24、roundsStarted 330、maxGoalRounds 2147483647。
- 原始目标**仍未达成**；timeline `tree-23fda552dba66d60` 仍 **8 pending**：gap-settings / gap-files / gap-terminal / gap-motion / gap-tools / accept-screens / accept-motion / gap-plugins。不要标 complete。
- 旧文件 CLOSEOUT-300.md / FINAL-VERIFICATION.md / FINAL-HANDOFF-2026-12-21.md 的旧版本号是第 300 轮写稿时历史；各文件顶部已加最新同步指针。逐轮详细记录与证据以 `docs/PROGRESS.md` 末尾为准。

## 第 300 轮以后主要 app 变更（v0.411 → v0.440）

- **终端纯文本**：v0.413 常见 BMP CJK/全角双宽两列与编辑半格修复；v0.421 UTF-16 代理对 emoji 占两列/半格修复；v0.425 DECAWM 按 Host cols 自动换行 + `CSI ?7 h/l`；v0.426 水平 Tab 到 8 列制表位并按列宽截断。文档 `TERMINAL-WIDE-CHARS.md`。
- **ODS**：v0.414 `number-rows-repeated` 每表封顶 200 行、重复行与百万空行不膨胀（真机截图）。文档 `ODS-ROW-REPEAT.md`。
- **DeepSeek ZIP 导入**：v0.415 成功后 listSessions+adoptSessionList 自动刷新；v0.416 onUpload 字节进度（首块/每 MiB/末块）；v0.417 上传中取消（按钮/返回键、job.cancel+disconnect，384MiB 真机取消后 Host 槽位释放）；v0.420 LinearProgressIndicator 进度条+一位小数百分比；另有 ZIP 字节进度真机截图。文档 `DEEPSEEK-IMPORT.md` / `IMPORT-UPLOAD-PROGRESS.md` / `IMPORT-CANCEL.md`。
- **DeepSeek 账号导入**：v0.431 接入 POST `/api/deepseek-chat-import/account` 客户端、NDJSON export/download/progress/outcome、进度与错误；参考 Host 无登录账号，仅真机验证 `signed-out` 中文提示。成功导出/登录 UI/账号卡片仍未验未做。文档 `DEEPSEEK-ACCOUNT-IMPORT.md`。
- **设置/工作区/自动化交互**：v0.423 预设创建按钮预填新任务草稿；v0.436 提供商「高级设置」可展开说明+打开只读配置文档；v0.437 侧栏头部「添加工作区」手输 Host 绝对路径→workspaceCreate→刷新并选中（真机新建/删除清理）；v0.438 侧栏顶部「更多」=账号菜单、滑杆切换显示已归档（当前数据未验证归档行出现）；v0.439 模型条目 chevron 展开只读 ID/提供商/启用状态；v0.432–0.434 自动化推荐卡预填标题/指令/按频率生成 UTC DTSTART+RRULE，真机点创建成功回读并删除清理。文档见 README 文档列表。
- **TIFF 预览**：v0.418 修 WhiteIsZero 灰度反相；v0.419 palette ColorMap 且 v0.422 真机 160×96 调色板截图；v0.424 ExtraSamples=1 关联 alpha 去预乘；v0.427–0.429 16-bit 灰度/RGB/RGBA 与 predictor2；v0.430 tiled 分块/边缘裁剪；v0.435 tiled+predictor2 单测；v0.440 16-bit palette。大部分 16-bit/tiled 只 JVM 单测，无真机截图。文档 `TIFF-PREVIEW.md`。

## 仍待处理的主缺口

- **gap-settings**：快捷键编辑、DeepSeek 账号成功导出/登录 UI/账号卡片、可编辑模型提供商/高级设置、语言切换、预设编辑器、Host 目录选择器与完整回滚。
- **gap-files**：xls、Office 样式/图片/复杂表格、ODS 公式/图片、TIFF float/JPEG/CMYK/多页、部分 16-bit/tiled 真机。
- **gap-terminal**：组合/零宽字宽、pending-wrap 精细光标语义、设备应答、完整 VT、真机 ANSI。
- **gap-motion / accept-screens / accept-motion**：错误态/无障碍/更多 UI 自动化与动效录屏剩余项。
- **gap-tools / gap-plugins**：每类型独立工具卡、终端/搜索专用视图，以及插件进度取消等深水区。
