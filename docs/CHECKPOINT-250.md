# 第 250/300 轮检查点（2026-12-21）

## 结论

原始 objective **未全部达成**：timeline 仍有 8 个 pending。goal active，roundsStarted 250（本轮），maxGoalRounds 300。
本轮只是检查点/文档更新，不标 complete。

## 当前版本 / 质量门

- 检查点前最新发布：**v0.360.0 / versionCode 361**（docs-only QA-358 sync；run `50750697225`；size 11,870,386；
  sha256 `ed9bf018…`）；上一条 app 代码：v0.356.0。
- **71 条 JVM 单测**（最新增量：terminal CR/CSI/alternate/scroll/line-edit 12；TIFF LZW、orientation；readOnly 文案；等）。
  `testDebugUnitTest` / `assembleDebug` / `lintDebug` 通过。
- 已安装 emulator-5556 的 debug 最近验证：v0.356.0-debug / code357（含加提供商配置入口），
  第246轮 `node tools\ui-smoke.mjs` → **16 PASS行 / UI-SMOKE PASSED exit0**。
- 公开包独立校验：QA-358（v0.358.0 APK size 11,870,390 / sha 49243daa… / aapt2 code359/0.358.0 / apksigner 有效）。

## 关键真机证据（累计）

- 未压缩 TIFF 160×96：`tiff-preview-1080.png`；Deflate TIFF：`tiff-deflate-preview-1080.png`；
  LZW TIFF（2,086B）：`tiff-lzw-preview-1080.png`；orientation6（160×96→96×160）：`tiff-orient6-preview-1080.png`。
- ODS 2行 `alpha | beta`/`gamma | delta`：`ods-preview-1080.png`；repeated 空列 `alpha |  |  | beta`：
  `ods-repeated-preview-1080.png`；spanned/covered `merged |  | after`/`next`：`ods-merged-preview-1080.png`。
- 设置：快捷键参考Dialog `shortcuts-dialog-1080.png`；Agent预设模式说明 `preset-mode-help-1080.png`；
  模型列表折叠 `model-section-collapsed-1080.png`；添加提供商→只读配置文档 `provider-open-config-1080.png`。
- 插件说明Dialog `plugin-help-dialog-1080.png`；取消异常误报修复记录 `CANCEL-BUGFIX.md`。
- 最近多次 UI 冒烟 16 PASS 行（v0.294→v0.356 debug），logcat 未再出现取消异常 banner；用户大历史竞态未稳定重放。

## 本轮（v0.360 之后仍未完成）的 8 个 pending

1. `gap-settings`：自定义快捷键编辑、导入DeepSeek会话、可编辑添加模型提供商/高级设置、语言切换仍缺。
   （已做：只读快捷键Dialog、预设帮助、模型折叠、添加提供商→只读配置、模型增删/API密钥等）
2. `gap-files`：xls；office 样式/图片/表格合并视觉；TIFF JPEG/CMYK/tiled/多页仍不支持；PackBits仅单测。
3. `gap-terminal`：宽字符宽度、完整VT/鼠标/应答/滚屏边界等；已逐步实现 CR/CSI K/J/G/C/D、行列、X/P/@/s/u/d、
   alternate screen、滚动区 r+S/T/L/M，均有单测但多数未真机ANSI验证。
4. `gap-motion`：动效/多尺寸/无障碍长期矩阵。
5. `gap-tools`：每类型独立工具卡、终端/搜索专用视图。
6. `accept-screens`：错误态/无障碍/大字号/横屏更多覆盖。
7. `accept-motion`：正常时长/easing/菜单fade/tab/dialog/滚动。
8. `gap-plugins`：requestId进度/取消、文件选择器、真实非空 Registry/approvedBuilds/pendingBuilds、完整只读实测。

## 接下来（至 300）

- 不冒称目标完成；优先对余下显著 gap 做小而可验证的改进，或继续收口/证据同步。
- 每步：改代码 → gradle test/assemble/lint → docs/bump/commit/tag/push → watch（429 rerun）→ latest manifest 校验
  → release docs commit → timeline done → 中文总结。
- 到 300 若 blocked round-limit：用户解除后才能 edit max/resume；否则仅报告剩余与接手文档。
