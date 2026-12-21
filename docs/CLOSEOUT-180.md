# 180 轮收口快照（原 180 轮收口；复启后更新至第 284/300 轮）

## 结论

**原始 objective 仍有 8 个 timeline pending，未全部达成，goal 不标 complete。** 用户两次解除上限，当前 maxGoalRounds=300；
截至本次更新 goal active（284/300）。用完自动轮后如被置 blocked round-limit，用户说「解除受阻的目标任务」时先 `get_goal`，
再 `update_goal action=edit` 提高 `max_goal_rounds` 后 resume；仍不能标 complete，除非有全量达成证据。

- 最新已发布：**v0.394.0 / versionCode 395**（tag `v0.394.0`；run `50785676706` 成功；
  latest manifest 0.394.0 / code 395 / size 11,886,774 / sha256 `11a96fcf…` / 2026-12-21T03:44:15Z）。
- 最近 app 代码：v0.278.0 终端退格、v0.276.0 基础 TIFF、v0.274.0 approvedBuilds、v0.273.0 终端快捷键、v0.272.0 Registry、
  v0.271.0 readOnlyReason、v0.260.0 启动假停止修复+启动动画/图标。
- 最短接手：[`STATUS-180.md`](STATUS-180.md)；历史 [`CLOSEOUT-160.md`](CLOSEOUT-160.md)；环境/发布 [`HANDOFF-2026-12-20.md`](HANDOFF-2026-12-20.md)；
  缺口 [`ACCEPTANCE-SUMMARY.md`](ACCEPTANCE-SUMMARY.md)；启动 [`STARTUP-FIX.md`](STARTUP-FIX.md)。

## 质 量 门（最近）

- **57 条 JVM 单测**，`:app:assembleDebug`、`:app:lintDebug` 通过。
- 安装 v0.278.0-debug/code279 后重跑 `node tools\ui-smoke.mjs` → **16 个 PASS 行 / UI-SMOKE PASSED exit0**
  （14 个功能段 + `chat-no-sample-stop` / `chat-model-selected` 2 条启动负向断言，最后含 `read-image-preview`）。
- 57 单测/16 PASS行/截图：dark 35 屏 + 3 张 startup 图 + tiff-preview + plugin-remove-confirm + read-image-preview。
- 公开 APK 独立校验：QA-279（v0.279.0：size 11,854,006 / sha f21f4347… / aapt2 0.279.0 code280 / apksigner 有效）；
  QA-265（v0.265.0 历史）。release workflow 偶发 Maven 429，用 `gh run rerun <id> --failed`。

## 复启后 161–171 真进展（在前 160 轮基础上）

- v0.271：`pluginInventory/list` entry 的 `readOnlyReason` → `DshPluginInfo`；`RealPluginRow` 只读/锁 + 开关禁用；
  参考 host `readOnly=0`，只读 UI 未真机触发。
- v0.272：安装对话框 `Registry（可选，默认用配置源）`，空则省略 options.registry；normal + 极端 screenshot；
  UI 冒烟 trajectory 步骤加 `waitForDump` 后 16 PASS行。
- v0.273：终端 keybar 扩展 `Home/End/PgUp/PgDn/Ins/Del/Shift+Tab`、`Ctrl+方向4键`、`Ctrl+Space`、`F1–F12`（xterm 序列）；
  真机横滑看到新键并点 Home → `key Home sent seq=3 chars`。
- v0.274：安装对话框 `approvedBuilds` 可选输入（逗号/换行 trim 去空去重单测）；fresh emulator 3 EditText 真机确认；
  未触发 host 的真实 pendingBuilds 构建批准。
- v0.276/0.277：基础 TIFF 图片预览（`TiffDecoder.kt`：未压缩 8bit chunky 灰度/RGB little/big endian strips→ARGB）；
  `tif/tiff`→Image；真机放 160×96 `tiffprobe.tif`（46,220B）到 host workspace → 搜索打开 →
  `图片预览：tiffprobe.tif` / `46220 字节 · 160×96`，截图 `docs/reference/android-screens/tiff-preview-1080.png`；probe 已删。
- v0.278：`terminalPlainText` 处理 `\b` 退格（删前一可见字符，不跨行）；DshTerminalTextTest 1 新测。
- v0.280：QA-279 独立下载校验公开 v0.279.0 签名 APK；v0.281：STATUS-180 接手快照；v0.282：CLOSEOUT-180 收口快照。
- 环境事故：旧 emulator reboot 后 SystemUI/系统 ANR，uiautomator/screencap 卡死 → `adb emu kill` 后重新启动 pocket 5556，
  重新 `adb reverse tcp:53999 tcp:53999`；fresh boot 前两次 ui-smoke 偶发超时，第三次通过（16 PASS行）。

## 尚未完成（诚实，timeline 8 pending）

1. gap-settings：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。
2. gap-files：xls；office 无格式/图片/表格结构；ODS 单元格逐行；TIFF 仅未压缩 baseline（压缩/CMYK/tiled/多页未做）。
3. gap-terminal：宽字符/光标覆盖、完整 VT 模型、逐键 shell 实际效果（keybar/退格已有单测）。
4. gap-motion：动效/多尺寸/无障碍长期矩阵。
5. gap-tools：每类型独立工具卡、终端/搜索专用视图（badge/pretty/复制/read_image 已有）。
6. accept-screens：更多错误态/无障碍/大字号/横屏等。
7. accept-motion：启动动画帧已验；正常300ms/easing、菜单 fade/tab/dialog/滚动未测。
8. gap-plugins：requestId 进度/取消、本地文件选择器、只读受限条目实测等；Registry/approvedBuilds/saveExact 非空/真实
   pendingBuilds 流程未实测。

## 重要限制

- goal 未完成，不标 complete。现有 quality gate 不等于全页面/全功能 1:1。
- 参考 host 53999 由 `.tmp\refhost-start-with-pnpm.ps1`（pnpm PATH + cwd default-workspace）运行；重启 adb/emulator 后
  需重现 `adb -s emulator-5556 reverse tcp:53999 tcp:53999`；OK 测试会话不要清空/切走。
- 最新 manifest 缓存 `.tmp/update-public-02820.json`（v0.282.0）；后续发布按 PROGRESS 每轮流程。
