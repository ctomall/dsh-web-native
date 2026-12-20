# 第 140 轮上限收口快照（2026-12-20）

## 结论（重要）

**目标仍未全部达成，goal 不标 complete。** 140 个自动轮用尽（120 上限曾解除 → 140），README/PROGRESS 与
`docs/ACCEPTANCE-SUMMARY.md` / timeline 的 8 个 pending 仍是真实缺口。此文件不是“全量完成”的证明。

## 最终已发布状态

- 本轮（第 140 轮）：docs-only 收口 **v0.249.0 / versionCode 250**；tag `v0.249.0`；workflow run `50604156453` 成功；
  latest manifest 0.249.0 / size 11,776,906 / sha256 `5a21f2af…`。
- 上一轮（139）发布：v0.248.0 / code 249（docs-only；run `50603584521`，sha256 `ccdedb7d…`，size 11,776,906）。
- 复启后 app 功能代码发布：v0.230-0.231 installBundle API + 安装对话框 + 失败判定（参考 host 缺 pnpm）；
  v0.235 read_image 图片预览（session/attachment，真机 log bytes26437 decoded=true，read-image-preview.png）；
  v0.237 安装后启用选项；v0.238 removeBundle API + 移除确认框（host 无 removable，未真机实测）。
- 工具/验收代码：v0.242 UI 冒烟摘要/复制改按 dump bounds；v0.243 第 14 项 read-image-preview；**UI 冒烟 14 PASS**。
- 发布链：每轮 SemVer minor + versionCode、GitHub Actions 自动签名 APK + update.json、app 内更新。
- 发布产物下载校验：v0.238.0 APK（QA-240）SHA256 `5c5a43ac…` / 11,776,906 bytes / CN=DSH Web Native / aapt2 239/0.238.0；
  历史 QA-208、QA-228 见 docs。

## 质量门 / 证据

- 48 条 JVM 单测（含 ToolDetailFormattingTest 3 + TerminalCtrlKeyTest 1）· `:app:assembleDebug` · `:app:lintDebug` 通过。
- `node tools\ui-smoke.mjs` → **14 PASS / UI-SMOKE PASSED exit0**（light/font1.0/1080x2400/420/night no）；
  第 14 项需要测试会话 `OK` 中已有 read_image（`4 项 ›` 摘要，dialog 内滚两次可见图片）。
- dark **35 屏**（`docs/reference/android-screens/dark/01..35*.png`），含小屏+1.3 极端组合/安装对话框；
  正常/5x/关闭动效证据见 MOTION-*.md 与 android-videos。
- 最终复验：`docs/FINAL-VERIFICATION.md`（第136轮刷新）；接手最短清单：`docs/STATUS-140.md`；主进度：`docs/PROGRESS.md`；
  交接：`docs/HANDOFF-2026-12-20.md`。

## 仍未完成（timeline 8 pending，保持 pending）

1. `gap-settings`：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。
2. `gap-files`：TIFF、xls；office 无格式/图片/表格结构、ODS 单元格各自成行。
3. `gap-terminal`：宽字符/光标覆盖、功能键/方向/数字 Ctrl、shell 实际效果；终端仍为去 ANSI 纯文本。
4. `gap-motion`：多尺寸/无障碍/UI 自动化组合等长期缺口。
5. `gap-tools`：每类型独立卡、终端/搜索专用视图；diff 高亮仅 helper 单测（read_image 已做）。
6. `accept-screens`：错误态未触发、无障碍、更大字号/横屏、更多键盘 UI 自动化。
7. `accept-motion`：正常 300ms/easing 精确测量、菜单 fade/tab/dialog/滚动等。
8. `gap-plugins`：成功安装（先修参考 host pnpm）、removeBundle 实测、requestId 进度/取消、registry/approvedBuilds/文件选择器、readOnlyReason。

## 下一步建议

- 用 `docs/STATUS-140.md` 接手；优先真实功能大缺口（plugin 成功安装需 host pnpm、terminal emulator、settings providers）。
- 每条改动维持质量门与发布流程：test/lint → docs → PROGRESS/CHANGELOG/README → bump → commit/tag/push → workflow watch →
  latest update.json 校验 → release docs commit → timeline → 中文总结。
- **goal 仍 active /（到 140 上限后由系统停轮）；不得标 complete 或 false-claim 全量可用。**
