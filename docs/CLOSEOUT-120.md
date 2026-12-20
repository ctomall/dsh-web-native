# 第 120 轮上限收口快照（2026-12-20）

## 结论（重要）

**目标没有全部达成，goal 不标 complete。** 120 个自动轮用尽后，工程仍是可运行、可持续发布的版本；
`docs/ACCEPTANCE-SUMMARY.md` / timeline 的 8 个 pending 缺口依旧真实存在。不能把此文件当作“全量完成”证明。

## 到本轮为止的已发布状态

- 倒数第二轮后的已发布版本：**v0.228.0 / versionCode 229**；tag `v0.228.0`；run `50580531949` 成功；
  latest manifest：0.228.0 / code 229 / size 11,760,522 / sha256 `788e220e…`（第 119 轮 docs-only）。
- 本轮（第 120 轮）：docs-only 收口 `v0.229.0 / versionCode 230`，run `50580961740` 成功；
  latest manifest sha256 `ae54fdf6…`、size 11,760,522（发布记录见 PROGRESS 末尾 / `.tmp/update-public-02290.json`）。
- 工程：独立 Kotlin + Jetpack Compose 原生 Android 工程 `dsh-web-android`（包 `dev.dsh.webnative`，minSdk 26 / target 36）。
- 发布链：每轮一个 SemVer minor + versionCode，GitHub Actions 签名 APK + update.json，App 内更新器可检查/下载/安装。
- 公开 APK 独立校验：v0.204.0（QA-208）与 v0.224.0（QA-228）的 SHA256/size 与 manifest 一致、apksigner 证书 CN=DSH Web Native、aapt2 包版本匹配。

## 最新质量门与证据

- **48 条 JVM 单测**（ToolDetailFormattingTest 3 + TerminalCtrlKeyTest 1 等）、`:app:assembleDebug`、`:app:lintDebug` 通过。
- **UI 冒烟 13 PASS**（`node tools\ui-smoke.mjs`，最终复验 exit0）；light / font1.0 / 1080x2400 / density420 / night no。
- **深色 34 屏**：`docs/reference/android-screens/dark/01..34*.png`，含 1.3 字号、小屏、小屏+1.3 极端组合。
- 动效证据：关闭过渡 13 帧、5x 开启 37 帧/11 个亮度、正常速度重录 33 帧仅 1 中间帧（255→196→126）；
  视频在 `docs/reference/android-videos/`，文档 MOTION-*.md。
- 最终复验：`docs/FINAL-VERIFICATION.md`；QA：`docs/QA-208.md`、`docs/QA-228.md`。
- 主进度（每轮）：`docs/PROGRESS.md`；交接入口：`docs/HANDOFF-2026-12-20.md`。

## 本轮自动轮（第 101-120 轮复启后）实际推进

- 终端 Ctrl 粘滞：失焦取消（v0.210.0）、非字母控制键 Ctrl+Space 等 + TerminalCtrlKeyTest（v0.213.0，48 单测），真机 log 验证。
- 动效：正常速度开启重录 1 中间帧 + 文档（v0.211.0）。
- 小屏 360×640dp + 1.3 字号 + dark 验收补齐到 dialog/keyboard（dark 25→34），发现并修复：
  - settings tabs 固定宽裁切 → `.widthIn(min = tab.width)` + 横滚（v0.216.0）；
  - plugins header 固定高裁切副标题 → `heightIn(min = 80.dp)`（v0.218.0）；
  - automation 筛选「全部」被裁 → 筛选行 `horizontalScroll` + `heightIn`（v0.219.0）；
  - composer 极端字号下发送按钮被挤出 → ModelTrigger 放入 `Box(weight(1f), CenterEnd)`（v0.223.0，发送消息 @[610,606] 回归）。
- 验收/交接总览多次同步（v0.214/0.217/0.224/0.225/0.226/0.227/0.228），并每次重跑单测/lint/冒烟 + workflow watch + latest manifest 校验。

## 仍未完成（8 个 timeline pending）

1. `gap-settings`：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。
2. `gap-files`：TIFF、xls；office 无格式/图片/表格结构、ODS 单元格各自成行。
3. `gap-terminal`：宽字符/光标覆盖、功能键/方向/数字 Ctrl、shell 实际效果；终端至今是纯文本去 ANSI。
4. `gap-motion`：多尺寸/无障碍/UI 自动化组合等长期缺口。
5. `gap-tools`：每类型独立卡、read_image 图像结果、终端/搜索专用视图；diff 高亮仅 helper 单测。
6. `accept-screens`：错误态未触发；无障碍；键盘/其它页专项 UI 自动化；更大字号/横屏未测。
7. `accept-motion`：正常 300ms/easing 精确测量、菜单 fade/tab/dialog/滚动等其它动效。
8. `gap-plugins`：installBundle / removeBundle / 添加插件 / readOnlyReason。

## 下一步建议

- 以 `docs/ACCEPTANCE-SUMMARY.md` 的 8 项为清单，优先大功能缺口（settings providers / plugins install / terminal emulator），
  不要重复已完成的极端字号修补或 docs-only 版本凑数。
- 每条新改动维持：单测/lint → 新 docs → PROGRESS 追加 → CHANGELOG/README → bump → commit/tag/push →
  watch workflow → 下载 latest update.json 校验 → 记录发布 → timeline → 中文总结。
- goal 保持 active；本轮上限已到，后续由人工/新会话决定是否继续（不标 complete，不 false-claim 全量）。
