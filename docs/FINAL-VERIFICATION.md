# 最终复验（第 230 轮，2026-12-20）

收口前在最新已发布状态重跑一次 UI 冒烟与设备状态确认。

- 最近已发布：v0.226.0 / versionCode 227（run `50579242784`，sha256 `2bca616f…`；docs-only 验收总览同步）。
- `node tools\ui-smoke.mjs`（emulator-5556，light/font1.0）→ **13 PASS / UI-SMOKE PASSED exit0**：
  chat / left-sidebar / right-sidebar-start / plugins / more-menu / settings / automation / files / terminal /
  trajectory-tool-detail / chat-process-summary / tool-details-dialog / tool-details-copied。
- 读回 emulator：font_scale 1.0、Physical size 1080x2400、Physical density 420、Night mode: no。
- `git describe --tags --abbrev=0` → v0.226.0；工作树 clean。
- 最近 bump 时 48 条单测 / assembleDebug / lintDebug 通过；截图 dark 34 屏；v0.204.0/v0.224.0 发布 APK 下载校验见 QA-208/QA-228。
- **目标仍未全部达成**：`docs/ACCEPTANCE-SUMMARY.md` 的 8 个 pending 项仍在（gap-settings、gap-files、gap-terminal、
  gap-motion/accept-motion、gap-tools、accept-screens、gap-plugins）。goal 仍 active，不标 complete。
