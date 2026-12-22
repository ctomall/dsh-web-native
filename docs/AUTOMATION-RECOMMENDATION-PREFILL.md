# 自动化推荐卡：点击预填新建任务对话框（v0.432.0，第 321/434 轮）

- 之前 `AutomationRecommendationRow` 的 `.clickable {}` 是 no-op；现在接收 `onClick`，点击「每日简报」「每周回顾」等推荐卡：
  - `createTitle = item.title`（如「每日简报」）
  - `createPrompt = item.description`（如「汇总工作区最近的变化和待跟进的事，列出今天先做什么。」）
  - `createNotice = null; createOpen = true` → 打开现有「新建自动化任务」Dialog，标题/指令已填。
  - **不自动创建任务、不自动改频率**：保留 Dialog 默认频率（默认 RRULE 每日一次未改），用户确认频率与内容后点「创建」才会调用 Host；没有发送任何网络请求直到创建。
- 真机：安装含改动 debug→左栏自动化任务→点「每日简报」推荐卡→dump `新建自动化任务`、两个 EditText 文本「每日简报」「汇总工作区最近的变化和待跟进的事，列出今天先做什么。」、`取消`/`创建`；截图 `docs/reference/android-screens/automation-recommendation-prefill-1080.png`；按返回关闭且重启回 `OK`，未创建任务。
- `node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；单测仍 90（纯 UI 交互改动，无新增单测）。
- 未做：推荐卡对应频率（工作日9:00 等）的自动 RRULE 预填/时区换算；推荐列表可编辑；创建后回读验证沿用 AUTOMATION-CREATE.md。
## v0.433.0 第 322 轮：推荐频率自动转 RRULE 预填

- 新增纯函数 `automationRecommendationRrule(schedule, now=ZonedDateTime.now())`（`ui/automation/AutomationRecommendationRule.kt`）：
  - 解析「每天 HH:mm」「工作日 HH:mm」「周X HH:mm」；每天→`FREQ=DAILY`，工作日→`FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR`，周日等单星期→对应BYDAY。
  - 从 now 起找下一个严格晚于当前的本地匹配时刻；转 UTC 写 `DTSTART:yyyyMMdd'T'HHmmss'Z'`，接 `RRULE:...`，无需 TZID。无效文本/24时返回 null。
- 点击推荐卡现在同时设 `createEvery=6`、`createRrule=rule`（此前仍为默认频率），标题/指令预填保留；仍不自动创建。
- 新 `AutomationRecommendationRuleTest` 3 条（工作日上海9:00→UTC01；每天9点已过顺延次日+周五16/周日20找下一星期；无效文本/24时拒绝），总单测 **90→93**。
- 真机：安装含改动debug→自动化→每日简报→Dialog第3个EditText为 `DTSTART:20261223T010000Z&#10;RRULE:FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR`（当时上海已过9:00，故下一个工作日12/23），RRULE频率选中；截图 `automation-recommendation-rrule-1080.png`；返回关闭并重启回OK，未创建任务。
- 未验证：点击「创建」让Host实际接受该RRULE并触发一次调度；未做自定义时区UI（使用设备当前时区）；其他推荐卡仅单测逻辑覆盖。
## v0.434.0 第 323 轮：预填 RRULE 真机创建→回读→删除验证（docs-only）

- 接上轮未验证的点击「创建」：自动化→每日简报→预填标题/指令/RRULE（当时上海已过9点，DTSTART=20261223T010000Z，RRULE=FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR）→点「创建」。
- 真机结果：Dialog关闭；自动化页列表显示卡片「每日简报」+状态「已开启」+完整RRULE；logcat `DshAutomation: schedule/create ok: schedule-54418fae-89d2-41e0-9ca1-0bc1f1d60f05 target=default tz=Asia/Shanghai`，
  `schedule/list ok after create: total=1`。Host确实接受预填RRULE并创建成功（未等待调度触发点，仅验证创建/调度寄存成功）。
- 清理验证：点任务卡→详情→删除→列表回到「没有已开启的自动化任务」；logcat
  `schedule/edit delete ok: schedule-54418fae-…`、`schedule/list ok after delete: total=0`；重启app回OK。未留下测试自动化任务。
- 无代码/单测改动（仍93）；更新本验证记录与README/CHANGELOG；版本v0.434.0（versionCode 435）docs-only。
