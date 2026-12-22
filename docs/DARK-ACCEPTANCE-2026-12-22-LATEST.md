# 暗色主题最新页面走查（v0.492.0，第 381/494 轮）

- 旧 ACCEPT-DARK-THEME 的 dark 截图早于 v0.470–491 新页面；本轮仅系统 dark + 真机截图走查，不改 app UI，并顺手修复走查中暴露的 UI smoke automation 导航断言竞态。

## 暗色走查步骤与证据

1. `adb shell cmd uimode night yes`（输出 `Night mode: yes`）→ force-stop/start。系统切暗后首次启动明显更慢：第一次截图是深色空屏（15,583B，仅 bg #151517），等启动加载完毕重截才覆盖为有效画面；等待约额外 6 秒后 dump 正常包含 `OK`、6 条历史「已执行 /permission …」与当前工作区内修改。
2. 聊天 OK 底部命令时间线：`docs/reference/android-screens/dark-chat-command-timeline-1080.png`（328,448B）：深色 bg/bubble、浅色命令行、composer、状态统计可读；正常页没有假停止/占位文本。
3. 侧栏→设置→通用（无系统暗模式强制修改 App light token，App 跟随系统）：`docs/reference/android-screens/dark-settings-permission-row-1080.png`（171,568B），dump 显示 `会话默认权限` 行值 `工作区内修改`。
4. 点默认权限下拉→完全权限→确认框：`docs/reference/android-screens/dark-full-access-risk-dialog-1080.png`（232,295B）：暗色 dialog title/风险正文/checkbox/取消/灰色禁用确认按钮均可见；dump `确认启用完全权限？`、`我已了解风险，并愿意继续`、`启用完全权限`。未勾选未确认，直接取消（未写入 Host）。
5. `cmd uimode night no`（输出 `Night mode: no`）→ force-stop/start，等待14s 后 dump `OK` 且访问模式仍 `工作区内修改`；浅色恢复。

## 走查中发现的 UI smoke 竞态与修复

- 恢复浅色后 `node tools\ui-smoke.mjs` 连续两次 `FAIL automation: missing "text=\"新建\"", "text=\"已开启\"", "text=\"已暂停\""`；其它步骤（files/terminal/tools）PASS。手动按 smoke 时序重放，dump 显示侧栏仍停在页面（有「自动化任务」pinned 项与 OK），随后补 tap `220,450` 成功进入自动化任务页（出现 `新建`、`已开启`、`已暂停`、`没有已开启的自动化任务`）。
- 判断为重启/侧栏入场动画期间首次 tap 被吞（或页面切换晚于原固定 sleep1000+dump），不是页面功能回归；此前 v0.472 已给插件页加 `waitForDumpAll`，automation 仍用固定 sleep。
- `tools/ui-smoke.mjs` 修复：侧栏 tap 后 sleep 650→900ms；automation 改为 `waitForDumpAll([自动化任务, 新建, 已开启, 已暂停],5000)`，若仍无 `新建`（侧栏未跳转）则再 tap 一次 `200,450` 并最多等10s，然后才 check。保留其他断言不变。
- 修复后完整 `node tools\ui-smoke.mjs` **连续两次 16 PASS 行 / exit0**；123 单测、assembleDebug、lintDebug通过（未改 app 代码）。
- 仍缺：dark 小屏/font1.3 新页面矩阵、无障碍/错误态、录屏；本轮仅 3 张 dark 截图与一次手动时序诊断，非像素 diff。
