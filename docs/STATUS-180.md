# 继续接手快照（第 173/180 轮，2026-12-21）

> 最短接手清单。主进度 `PROGRESS.md`；发布/环境 `HANDOFF-2026-12-20.md`；缺口 `ACCEPTANCE-SUMMARY.md`；
> 复启后 161–170 新增说明见本文件；启动反馈 `STARTUP-FIX.md`；最终复验 `FINAL-VERIFICATION.md`。

## 当前状态

- 仓库：`C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`（main），工作树 clean。
- **最新已发布：v0.282.0 / versionCode 283**（docs-only CLOSEOUT-180；tag `v0.282.0`；run `50656056766` 成功；
  latest manifest 0.280.0 / code 281 / size 11,854,002 / sha256 `1797c138…`）。
- 最近含 app 代码的发布：**v0.278.0** 终端纯文本退格；**v0.276.0** 基础 TIFF；v0.274.0 approvedBuilds；v0.273.0 终端 keybar；
  v0.272.0 Registry；v0.271.0 readOnlyReason；v0.260.0 启动假停止修复+启动动画/图标。
- goal `goal-6616c633-f33d-46c6-9282-cd02a78449bc`：active，revision 13，roundsStarted 173，maxGoalRounds 180，armed。
  **objective 未达成，8 个 pending，不能标 complete。**

## 质量门

- **57 条 JVM 单测**：v0.260 启动态 3、v0.273 终端键 1、v0.274 approvedBuilds 2、v0.276 TIFF 2、v0.278 退格 1 等。
- `node tools\ui-smoke.mjs` → **16 PASS 行 / UI-SMOKE PASSED exit0**（14 原有功能段 + 2 启动负向断言）；
  最近安装 v0.278.0-debug/code279 后跑过；emulator-5556 当前 light/font1.0/1080x2400/420/night no。
- `:app:assembleDebug` / `:app:lintDebug` 通过；dark 35 屏 + startup 3 张 + plugin-remove-confirm + tiff-preview 截图。
- 公开 APK QA：QA-279（v0.279.0：size 11,854,006 / sha f21f4347… / aapt2 code280/0.279.0 / apksigner 有效）；QA-265 历史。

## 复启后 161–170 新增（相对 STATUS-160）

- v0.271 `readOnlyReason`：`DshPluginInfo.readOnlyReason` + `RealPluginRow` 只读/锁禁用开关；host readOnly=0 未触发只读 UI。
- v0.272 Registry 可选输入（空省略），极端小屏双选项/Registry 曾截图；UI 冒烟 trajectory 步骤 `waitForDump`，16 PASS行。
- v0.273 终端 keybar：Home/End/PgUp/PgDn/Ins/Del/Shift+Tab、Ctrl方向4键、Ctrl+Space、F1–F12；真机滑到新键并点 Home
  logcat `key Home sent seq=3 chars`。
- v0.274 `approvedBuilds` 可选输入（逗号/换行 trim 去重，2单测）；fresh emulator 3 个 EditText 真机确认；未触发 pendingBuilds。
- v0.276/0.277 基础 TIFF：`TiffDecoder.kt` 未压缩 8bit chunky 灰度/RGB little/big endian strips→ARGB；真机放 160×96
  `tiffprobe.tif` 到 host workspace，搜索打开 `图片预览：tiffprobe.tif` / `46220 字节 · 160×96`，截图 `tiff-preview-1080.png`；probe 已删。
- v0.278 `terminalPlainText` 处理 `\b` 删除前一可见字符（不跨行）；57 单测；未真机观察退格。
- v0.280 QA-279：公开 APK size/SHA256/version/cert 校验自洽。
- 环境事故记录：旧 emulator reboot 后 SystemUI/ANR 且 uiautomator/screencap 卡死 → `adb emu kill` 重启 `pocket`；之后使用
  `adb reverse tcp:53999 tcp:53999` 恢复连接；fresh boot 后前几次 ui-smoke 偶发页面超时，第三次通过。

## 仍未完成（timeline 8 pending）

1. gap-settings：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。
2. gap-files：xls；office 无格式/图片/表格结构、ODS 单元格各自成行；TIFF 仅基础未压缩。
3. gap-terminal：宽字符/光标覆盖、完整 VT 模型、逐键 shell 实际效果（退格/键盘导航已加）。
4. gap-motion：动效/多尺寸/无障碍长期矩阵。
5. gap-tools：每类型独立卡、终端/搜索专用视图。
6. accept-screens：更多错误态/无障碍/大字号/横屏等（dark35、启动错误态、UI冒烟16 PASS行已做）。
7. accept-motion：启动动画帧已验证；旧正常300ms/easing、菜单 fade/tab/dialog/滚动未测。
8. gap-plugins：requestId 进度/取消、本地文件选择器、只读受限条目实测等；Registry/approvedBuilds/saveExact UI 已有但未真实验证
   非空值/真实 pendingBuilds。

## 环境

- 参考 host 53999：`.tmp\refhost-start-with-pnpm.ps1`（pnpm 11.25.0 PATH + cwd default-workspace）；重启 adb/emulator 后需重新
  `adb -s emulator-5556 reverse tcp:53999 tcp:53999`。host 当前 pid 39536（若会话重启以实际端口为准）。
- OK 会话 fixture 不要清空/切走；ui-smoke 依赖 2项/4项摘要。emulator pocket port5556 当前 background job 为新启动。
- 发布流程：gradle test/assemble/lint → PROGRESS/CHANGELOG/README → bump → commit/tag/push → gh run watch →
  latest update.json 校验 → release docs commit → timeline → 中文总结。Maven 429 用 `gh run rerun <id> --failed`。
- 达到 180 后若 blocked round-limit，用户说解除时先 get_goal，再 update_goal edit 提高 max_goal_rounds 后 resume；不能标 complete。
