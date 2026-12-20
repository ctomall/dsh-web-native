# 继续接手快照（第 138/140 轮，2026-12-20）

> 本文件是接近自动轮上限时的最短接手清单。主进度看 `PROGRESS.md`，发布/环境看 `HANDOFF-2026-12-20.md`，缺口看 `ACCEPTANCE-SUMMARY.md`。

## 当前状态

- 仓库：`C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`（main），工作树 clean。
- 最新已发布：**v0.246.0 / versionCode 247**（docs-only；tag `v0.246.0`；run `50602519819` 成功；
  latest manifest 0.246.0 / code 247 / size 11,776,906 / sha256 `9d719825…` / 2026-12-20T08:38:03Z）。
- 最近带 app 功能代码的发布：v0.237.0 安装后启用选项、v0.238.0 removeBundle API+确认框（未真机验证）。
- 最近带工具/验收代码的发布：v0.242.0 UI 冒烟 bounds 点击加固、v0.243.0 UI 冒烟第 14 项 read-image-preview。
- goal：`goal-6616c633-f33d-46c6-9282-cd02a78449bc`，active（120 上限已解除 → 140；到此 138/140）。
  **objective 未达成，不标 complete。**

## 质量门（最近验证）

- 48 条 JVM 单测、`:app:assembleDebug`、`:app:lintDebug` 通过。
- `node tools\ui-smoke.mjs` → **14 PASS / UI-SMOKE PASSED exit0**；light/font1.0/1080x2400/density420/night no。
  - 第 10 段按 dump bounds 找 `2 项 ›` 和 `复制`，不再用固定 y1560。
  - 第 11 段依赖当前 OK 会话里已有 read_image 的 `4 项 ›` 摘要（我们触发过 `read image home`）；
    打开 dialog 后需 swipe 两次再到 read_image 卡，断言 `read_image`/`工具图片`/`结果`。
- dark 35 屏（`docs/reference/android-screens/dark/01..35*.png`，含小屏+1.3 极端组合与安装对话框）。
- v0.238.0 APK 下载校验通过：QA-240（SHA256 `5c5a43ac…` / 11,776,906 bytes、CN=DSH Web Native、aapt2 239/0.238.0）。
- read_image 真实预览证据：`docs/reference/android-screens/read-image-preview.png`，log `session/attachment ok: image/png bytes=26437 decoded=true`。

## 复启后（121-138）新增重点

- v0.230.0 `pluginInstallBundle(spec, enabled=true)`；PluginInstallDialog（安装后启用选项、空输入/取消/失败处理）；
  v0.231.0 无效 spec 真调得 `application=failed`（参考 host 缺 pnpm）并改为显示安装失败；v0.238.0 `pluginRemoveBundle` + 确认框。
- v0.235.0 read_image 图片预览：`DshModels.DshImageAttachment`、`DshHistoryMapper.contentImages`、
  `DshApiClient.sessionReadAttachment`（POST `session/attachment`，参数需 **`{request:{sessionId,attachment}}`**）、
  `ChatScreen.ToolImagePreview`（BitmapFactory + Image ≤220dp）。
- v0.242.0/v0.243.0 UI 冒烟改 bounds 点击、新增 `read-image-preview` →14 PASS。
- v0.239-0.246 多为 QA/总览同步 docs-only。

## 仍未完成（timeline 8 pending）

`gap-settings`（快捷键/导入会话/模型提供商/语言）· `gap-files`（TIFF/xls 等）· `gap-terminal`（宽字符/光标覆盖等）·
`gap-motion` · `gap-tools`（每类型独立卡、终端/搜索专用视图；read_image 已做）· `accept-screens`（错误态/无障碍/更多自动化）·
`accept-motion` · `gap-plugins`（成功安装请先修参考 host 的 pnpm；removeBundle 未实测）。

## 坑 / 注意

- 参考 host `http://127.0.0.1:53999`，隔离 home `.tmp\dsh-web-ref-home`。host PATH 无 pnpm：
  installBundle 会同步返回 application=failed（exitCode1）；removeBundle 需要 bundled 实际 installed/removable，目前列表 installed0。
- 测试会话标题 `OK` 已增加 `read image home` + 回复（含 4 项工具详情 + image attachment）供 UI 冒烟第 11 段使用；
  不要清空/切换该会话后直接跑 ui-smoke。
- 每轮流程不变：改代码→testDebugUnitTest/assembleDebug/lintDebug→docs/PROGRESS|CHANGELOG|README→bump minor→commit/tag/push→
  workflow watch→latest update.json 校验→release docs commit→timeline→中文总结。Maven 429 用 `gh run rerun <id> --failed`。
