# 继续接手快照（第 191/200 轮，2026-12-21）

> 最短接手清单（200 轮预算版）。主进度 `PROGRESS.md`；发布/环境 `HANDOFF-2026-12-20.md`；缺口 `ACCEPTANCE-SUMMARY.md`；
> 复验 `FINAL-VERIFICATION.md`；原 180 收口 `CLOSEOUT-180.md` / `STATUS-180.md`。

## 当前状态

- 仓库：`C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`（main）。
- **最新已发布：v0.300.0 / versionCode 301**（docs-only FINAL-VERIFICATION 刷新；tag `v0.300.0`；workflow `50695123837` 成功；
  latest manifest 0.300.0 / code301 / size 11,854,002 / sha256 `fb0c2e3c…`）。
- 最近 app 代码：**v0.294.0**（TIFF Deflate/PackBits/Predictor2）；**v0.293.0**（只读原因文案）；**v0.291.0**（ODS 行分列）；
  v0.278 终端退格；v0.276 TIFF 未压缩；v0.274 approvedBuilds；v0.273 终端 keybar；v0.272 Registry；v0.271 readOnlyReason。
- goal `goal-6616c633-f33d-46c6-9282-cd02a78449bc`：用户第 180 轮后说「解除受阻的目标任务」→ maxGoalRounds 180→200、resume；
  当前 active、revision 16、roundsStarted 191、maxGoalRounds 200、armed。**8 个 pending 仍未完成，不标 complete。**

## 质量门（当前证据）

- **61 条 JVM 单测**（57 + readOnlyLabel 2 + TIFF压缩 2）；`:app:testDebugUnitTest`、`:app:assembleDebug`、`:app:lintDebug` 通过。
- 已安装到 emulator-5556 的 debug：**v0.294.0-debug / code295**（`dumpsys package dev.dsh.webnative.debug`）。
- 第 188 轮在已安装 v0.294 debug 上跑 `node tools\ui-smoke.mjs` → **16 PASS 行 / UI-SMOKE PASSED exit0**。
- 真机新证据：未压缩 TIFF 160×96（`tiff-preview-1080.png`）；Deflate TIFF 160×96 rgb/1112B
  （`tiff-deflate-preview-1080.png`，第185轮）；ODS 2 行 `alpha | beta` / `gamma | delta`（`ods-preview-1080.png`，第181轮）。
- 公开包 QA：QA-295（v0.295.0：size 11,854,006 / sha `6540a936…` / aapt2 code296/0.295.0 / apksigner 有效）；QA-288、QA-279 历史。
- FINAL-VERIFICATION 顶部第 190 轮刷新（安装 debug 版本、冒烟、单测、QA、TIFF/ODS 证据、限制）。

## 180→191 新增进展（相对 STATUS-180）

- **v0.291.0 ODS**：`.ods` 走表格解析；`table:table` → `—— 工作表 N ——`；同行 cells 用 ` | ` 连接、行结束换行；paragraph 用空格。
  host 放最小 `odsprobe.ods` 两行 alpha/beta、gamma/delta → 文件搜索打开 dump 验证；probe 后删、app重启。限制：无重复列/合并占位/样式/公式/图片。
- **v0.293.0 readOnly 原因文案**：`pluginReadOnlyLabel` 映射 `management-required`→「只读 · 需管理权限」、
  `unaddressable`→「只读 · 不可寻址」、未知/null→「只读」；`RealPluginRow` 使用；2 单测。host readOnly=0 仍未真机触发。
- **v0.294.0 TIFF 压缩**：`TiffDecoder.kt` 加 compression 8/32946 Deflate（InflaterInputStream）、32773 PackBits；
  Predictor tag317 `2` 水平差分按行/通道累加。仍 8-bit chunky 灰度/RGB；TiffCompressionTest 2 单测。
  第185轮另做 Deflate TIFF 真机预览验证（Pillow 160×96 RGB，compression8，1112B，tag317 默认无）。
- v0.292/0.297/0.299/0.300：收口/交接/验收/FINAL 文档同步与 QA-295；v0.295/0.298：证据/冒烟回归。
- 180 轮达到上限后用户解除：`get_goal` 读 rev14 blocked round-limit → `update_goal edit` max200（rev15）→ `resume`（rev16 active armed）。

## 仍未完成（8 个 timeline pending）

1. gap-settings：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。
2. gap-files：xls；office 无格式/图片/表格结构；TIFF 仍缺 LZW/JPEG/CMYK/tiled/多页（PackBits 仅单测）。
3. gap-terminal：宽字符/光标覆盖、完整 VT 模型、逐键 shell 实际效果（keybar/退格已做）。
4. gap-motion：动效/多尺寸/无障碍长期矩阵。
5. gap-tools：每类型独立工具卡、终端/搜索专用视图。
6. accept-screens：更多错误态/无障碍/大字号/横屏等。
7. accept-motion：正常时长/easing、菜单 fade/tab/dialog/滚动未测（启动动画帧已验）。
8. gap-plugins：requestId 进度/取消、本地文件选择器、只读受限条目实测等；approvedBuilds/Registry/saveExact UI 已有但未真实验证非空/批准流程。

## 环境 / 流程

- 参考 host 53999（`.tmp\refhost-start-with-pnpm.ps1`：pnpm PATH 11.25.0 + cwd default-workspace）；adb/emulator 重启后
  `adb -s emulator-5556 reverse tcp:53999 tcp:53999`。OK 会话 fixture 不要清空/切走，ui-smoke 依赖其摘要。
- emulator-5556 当前已 boot；历史事故：旧 emulator reboot 后 uiautomator/screencap 卡死 → `adb emu kill` 后重启 pocket；
  fresh boot 前 1–2 次 ui-smoke 可能超时，第三次通过。
- 发布流程：gradle test/assemble/lint → PROGRESS/CHANGELOG/README → `node tools\bump-version.mjs minor` → commit/tag/push →
  `gh run watch`（Maven 429 时 gh run rerun --failed）→ 下载 latest update.json 校验 → release docs commit/push → timeline → 中文总结。
- 到达 200 上限后如果 blocked round-limit，用户说解除：先 get_goal → `update_goal action=edit` 提高 max → `resume`；不能标 complete。
