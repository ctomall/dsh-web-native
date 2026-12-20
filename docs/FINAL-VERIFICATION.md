# 最新复验（第 188–190/200 轮，2026-12-21，验证构建 v0.294.0-debug code295）

- 验证时仓库 HEAD tag v0.299.0（docs-only 发布链）；已安装到 emulator-5556 的 debug 为 **versionName 0.294.0-debug / versionCode 295**
  （`dumpsys package dev.dsh.webnative.debug`），包含最近的 readOnly 原因文案、ODS 行分列、TIFF Deflate/PackBits 解码代码。
- `node tools\ui-smoke.mjs`（第188轮）→ **16 PASS 行 / UI-SMOKE PASSED exit0**（14 个功能段 + 2 条启动负向断言，末项 read-image-preview）。
- 质量门：**61 条 JVM 单测**、`:app:testDebugUnitTest`、`:app:assembleDebug`、`:app:lintDebug` 通过（v0.299.0 bump 后重跑）。
- 最新公开包独立校验：QA-295（v0.295.0：size 11,854,006 / sha 6540a936… / aapt2 code296/0.295.0 / apksigner 有效）。
  当前 latest update.json 为 0.299.0 / code300 / size 11,854,002 / sha256 `71e10526…`（workflow `50694571851` 成功）。
- 真机功能证据：v0.276/0.277 未压缩 TIFF 160×96、第185轮 Deflate 压缩 TIFF 160×96 均通过文件搜索打开图片预览
  （`tiff-preview-1080.png`、`tiff-deflate-preview-1080.png`）；v0.291 ODS 2 行 alpha/beta、gamma/delta 显示
  `alpha | beta` / `gamma | delta`（`ods-preview-1080.png`）。
- **目标仍未全部达成**：8 个 timeline pending 保持（gap-settings/files/terminal/motion/tools/accept-screens/accept-motion/plugins）；
  goal active（190/200，max200）不标 complete。历史第 153/160 轮复验详情保留如下。

---

# 最终复验（第 153/160 轮执行，收口至第160轮；2026-12-20，验证时 v0.262.0）

验证时已发布 **v0.262.0 / versionCode 263**（workflow `50632809868`，sha256 `eb2f5aa6…`，size 11,854,002）。
后续最新 **v0.278.0 / versionCode 279**（workflow `50653314875`，sha256 `220e705f…`，size 11,854,006；安装后 ui-smoke 16 PASS行；57单测；
第159轮在线重试实测后再 ui-smoke 16 PASS行；app 代码仍与验证时相同）。

- 安装最新 debug APK 到 emulator-5556 并确认 `versionName=0.262.0-debug / versionCode=263`；系统配置 font_scale 1.0、
  1080x2400、density 420、Night mode: no。
- `node tools\ui-smoke.mjs` → **16 个 PASS 行 / UI-SMOKE PASSED exit0**：原 14 个功能段 + 新增 `chat-no-sample-stop`、
  `chat-model-selected` 启动负向断言（不含 SampleChat 停止/占位答案/假目标/假统计/请选择模型）；`waitForDump` 等 chat OK 与
  plugins 插件包。dark 截图体系仍为 35 屏 + 3 张 startup 图（system splash/light 动画/dark 动画）。
- `git describe --tags --abbrev=0` → v0.262.0；工作树 clean（验收后再次确认）。
- 最近 bump 质量门：**51 单测**（原 48 + 启动态 3 条）、assembleDebug、lintDebug 通过。
- v0.260.0 真机启动修复：ChatUiState.startup + adoptSessionList 清 SampleChat；加载失败真实错误+重试；
  GoalBar/StatsDock 无假兜底；默认模型 `DeepSeek-V4.1-Flash`；DSH 启动动画约2.35s + 图标/系统 splash；离线59999测试无假数据。
- **目标仍未全部达成**：8 个 timeline pending 保持（settings/files/terminal/motion/tools/accept-screens/accept-motion/plugins）；
  详见 `docs/ACCEPTANCE-SUMMARY.md`。验证时 goal active（153/160）；收口时 roundsStarted160/160，仍不标 complete。

---

## 历史记录：第 136/140 轮（2026-12-20，v0.244.0）

在最新已发布文档状态重跑 UI 冒烟并确认设备/仓库状态（收口前复验）。

- 当时最新已发布：v0.244.0 / versionCode 245（run `50601078657`，sha256 `98d1fc03…`；docs-only 验收总览同步）。
- `node tools\ui-smoke.mjs`（emulator-5556，light/font1.0/1080x2400/420）→ **14 PASS / UI-SMOKE PASSED exit0**：
  chat / left-sidebar / right-sidebar-start / plugins / more-menu / settings / automation / files / terminal /
  trajectory-tool-detail / chat-process-summary / tool-details-dialog / tool-details-copied / read-image-preview。
  第 14 项在 dialog 内两次 swipe 到 read_image 卡，断言 `read_image`、`工具图片`、`结果`。
- 读回 emulator：font_scale 1.0、Physical size 1080x2400、Physical density 420、Night mode: no；app 留在重启后的 chat。
- `git describe --tags --abbrev=0` → v0.244.0；工作树 clean。
- 最近 bump 时 48 条单测 / assembleDebug / lintDebug 通过；截图 dark **35** 屏；发布 APK 下载校验见 QA-240（v0.238.0）
  和 QA-228/208（历史）。
- 复启后（120→140）新增：installBundle API + 安装对话框/启用选项/失败判定/removeBundle（未实测）；
  read_image 图片预览真机验证（session/attachment bytes26437 decoded=true）＋ UI 冒烟第 14 项。
- **目标仍未全部达成**：`docs/ACCEPTANCE-SUMMARY.md` 的 8 个 pending 项仍在（gap-settings、gap-files、gap-terminal、
  gap-motion、gap-tools、accept-screens、accept-motion、gap-plugins）。goal 仍 active（136/140），不标 complete。
