# 最终复验（第 136/140 轮，2026-12-20）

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
