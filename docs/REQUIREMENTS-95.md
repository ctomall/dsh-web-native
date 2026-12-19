# 目标要求对照（第 95 轮 / v0.95.0）

结论：**部分达成，整体未完成**。以下逐条列证据与缺口，不把部分实现说成全量。

| 要求 | 状态 | 证据 / 缺口 |
|---|---|---|
| 新建独立 Kotlin + Jetpack Compose 原生 Android 工程 | 达成 | 独立 Gradle 工程；AGP 8.7.3 / Kotlin 2.0.21 / Compose；非 WebView；包 dev.dsh.webnative.debug |
| 先完成聊天会话页 | 大部分达成 | 真实时间线、Markdown、错误块、GoalBar/StatsDock、权限/模型、输入/发送/Stop、copy、更多菜单、WS/follow、history page、fork；仍有工具卡细节/成功回答缺口 |
| 再逐屏扩展 | 部分达成 | 侧栏、Home、设置4 tab、右侧开始/文件/终端、轨迹、自动化、插件有实现；自动化/插件、设置多 tab 仍静态为主 |
| 全部页面、视觉 UI 1:1 | 未达成 | 有 390×844 截图对照与浅色多屏走查；自动化/插件/多设置 tab 未全量对照；部分是近似实现；多尺寸/字体/动效未系统验证 |
| 交互动效 1:1 | 部分达成 | 侧栏动画、菜单 Fade、页面切换等已有部分；未系统对照网页全部动效、时长、缓动；chat-motion 仍 pending |
| 功能全量可用 | 未达成 | 见 docs/STATUS-90.md 与 STATUS-80.md 缺口：成功回答/API key、模型目录、部分设置、workspace 增量、文件图片/watch、xterm、attachments 等 |
| 模拟器截图/录屏持续验收 | 达成（持续过程） | docs/reference/android-screens 多轮截图；v0.65-smoke.mp4 45s 录屏；各轮 uiautomator/logcat 真机验证记入 PROGRESS |
| 一步一版本发布 | 达成 | 每轮 bump versionCode/versionName → commit/tag → GitHub Actions release.yml → 签名 APK + update.json；v0.94.0/code95 已发布；有 Maven 429 rerun 记录 |
| GitHub 在线一键升级 | 达成（基础链路） | update.json 检查/下载/系统安装器流程已通；v0.92 QA 实际下载公开 APK，size/sha256 与 manifest 一致；仍无增量差分，更新依赖用户确认安装 |
| 全部完成后才标记 goal complete | 未满足，故保持 active | get_goal phase active; 未调用 update_goal complete |

## 最近关键证据

- 28 条 JVM 单测：DshRealtimeBackoffTest/DshTerminalTextTest 等；`assembleDebug` 成功。
- QA-92.md：公开 APK bytes 11,465,318；sha256 与 update.json 一致。
- STATUS-90.md：v0.81–v0.89 新增与剩余清单。
- HANDOFF-94.md：环境/流程/未做项/快速回归。
- PROGRESS.md 按轮记录所有版本、run id、未做/限制。
