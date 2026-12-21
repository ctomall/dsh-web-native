# 200 轮收口快照（第 266/300 轮，2026-12-21）

## 结论

**原始 objective 仍有 8 个 timeline pending，未全部达成，goal 不标 complete。** 用户在第 180 轮 blocked round-limit 后说
「解除受阻的目标任务」；`get_goal` 得 revision14 blocked → `update_goal edit maxGoalRounds=200` → `resume`，当前 active、revision19、armed；用户其后再次解除至300。
截至本文件写入时 goal roundsStarted266、maxGoalRounds300。用完自动轮后如被置 blocked round-limit，用户说解除时同样先 get_goal，
再 edit 提高 max 后 resume；仍不能标 complete。

- **最新已发布：v0.376.0 / versionCode 377**（docs sync after Maven rerun；tag `v0.376.0`；run `50767258357` 成功；
  latest manifest 0.376.0 / code377 / size 11,886,774 / sha256 `aecf36c5…`）。
- 最近 app 代码：v0.294 TIFF Deflate/PackBits/Predictor2、v0.293 只读原因文案、v0.291 ODS 同行分列、v0.278 终端退格、
  v0.276 TIFF 未压缩、v0.274 approvedBuilds、v0.273 终端 keybar、v0.272 Registry、v0.271 readOnlyReason。
- 最短接手：[`STATUS-200.md`](STATUS-200.md)；历史 [`CLOSEOUT-180.md`](CLOSEOUT-180.md) / [`STATUS-180.md`](STATUS-180.md)；
  验收 [`ACCEPTANCE-SUMMARY.md`](ACCEPTANCE-SUMMARY.md)；证据 [`FINAL-VERIFICATION.md`](FINAL-VERIFICATION.md)；发布流程 [`HANDOFF-2026-12-20.md`](HANDOFF-2026-12-20.md)。

## 质量门（当前证据）

- **61 条 JVM 单测**（57 + readOnlyLabel 2 + TIFF 压缩 2），`:app:testDebugUnitTest`、`:app:assembleDebug`、`:app:lintDebug` 通过（v0.305 bump 后重跑）。
- 已安装 emulator-5556 debug：**v0.294.0-debug / code295**。第188轮在该构建重跑 `node tools\ui-smoke.mjs` →
  **16 PASS 行 / UI-SMOKE PASSED exit0**（14 功能段 + 2 启动负向断言，末项 read-image-preview）。
- 真机新增：未压缩 TIFF 160×96（`tiff-preview-1080.png`）、Deflate TIFF 160×96 RGB/1112B compression8
  （`tiff-deflate-preview-1080.png`，第185轮）、ODS 两行 `alpha | beta` / `gamma | delta`（`ods-preview-1080.png`，第181轮）。
- QA-295（v0.295.0：size 11,854,006 / sha `6540a936…` / aapt2 code296/0.295.0 / apksigner 有效）；QA-302（v0.302.0）等独立下载校验；
  FINAL-VERIFICATION 第190轮刷新。
- UI 冒烟未重装签名包；真机验证使用的是 debug 构建，不能等同发布签名包的设备安装验证。

## 180→196 的新增（已上线）

- **ODS**：`.ods` 表格解析同行 ` | ` 连接、行结束换行、工作表标题；真机两行 probe 验证（临时文件已删）。
- **只读原因文案**：`pluginReadOnlyLabel` 映射 management-required/unaddressable，未知→只读；2 单测；host readOnly=0 未真机触发。
- **TIFF 压缩**：compression 8/32946 Deflate（InflaterInputStream）、32773 PackBits；Predictor2 水平差分；Deflate 真机预览成功，
  PackBits 仅单测；仍缺 LZW/JPEG/CMYK/tiled/多页。
- 文档发布：STATUS-200、CLOSEOUT-200（本文件）、QA-295/QA-302、FINAL 刷新；v0.295/v0.298 证据/回归、v0.296/v0.303 QA。

## 仍未完成（8 个 pending）

1. gap-settings：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。
2. gap-files：xls；office 无格式/图片/表格结构；TIFF 仍缺 LZW/JPEG/CMYK/tiled/多页，PackBits 仅单测。
3. gap-terminal：宽字符/光标覆盖、完整 VT 模型、逐键 shell 实际效果。
4. gap-motion：动效/多尺寸/无障碍长期矩阵。
5. gap-tools：每类型独立工具卡、终端/搜索专用视图。
6. accept-screens：更多错误态/无障碍/大字号/横屏等。
7. accept-motion：正常时长/easing、菜单 fade/tab/dialog/滚动未测。
8. gap-plugins：requestId 进度/取消、本地文件选择器、只读受限条目实测等；Registry/approvedBuilds/saveExact 非空与真实批准流程未实测。

## 环境 / 发布

- 参考 host 53999 由 `.tmp\refhost-start-with-pnpm.ps1`（pnpm PATH + cwd default-workspace）运行；重启 adb/emulator 后
  `adb -s emulator-5556 reverse tcp:53999 tcp:53999`；OK 测试会话不要清空/切走。
- 发布：gradle test/assemble/lint → PROGRESS/CHANGELOG/README → `node tools\bump-version.mjs minor` → commit/tag/push →
  gh run watch（Maven 429 可 rerun --failed）→ latest update.json 校验 → release docs commit → timeline → 中文总结。
- 200 轮之后若 blocked round-limit：用户说解除才 edit/resume；不得标 goal complete，除非全量达成证据。
