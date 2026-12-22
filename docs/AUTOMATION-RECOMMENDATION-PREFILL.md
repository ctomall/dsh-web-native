# 自动化推荐卡：点击预填新建任务对话框（v0.432.0，第 321/434 轮）

- 之前 `AutomationRecommendationRow` 的 `.clickable {}` 是 no-op；现在接收 `onClick`，点击「每日简报」「每周回顾」等推荐卡：
  - `createTitle = item.title`（如「每日简报」）
  - `createPrompt = item.description`（如「汇总工作区最近的变化和待跟进的事，列出今天先做什么。」）
  - `createNotice = null; createOpen = true` → 打开现有「新建自动化任务」Dialog，标题/指令已填。
  - **不自动创建任务、不自动改频率**：保留 Dialog 默认频率（默认 RRULE 每日一次未改），用户确认频率与内容后点「创建」才会调用 Host；没有发送任何网络请求直到创建。
- 真机：安装含改动 debug→左栏自动化任务→点「每日简报」推荐卡→dump `新建自动化任务`、两个 EditText 文本「每日简报」「汇总工作区最近的变化和待跟进的事，列出今天先做什么。」、`取消`/`创建`；截图 `docs/reference/android-screens/automation-recommendation-prefill-1080.png`；按返回关闭且重启回 `OK`，未创建任务。
- `node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；单测仍 90（纯 UI 交互改动，无新增单测）。
- 未做：推荐卡对应频率（工作日9:00 等）的自动 RRULE 预填/时区换算；推荐列表可编辑；创建后回读验证沿用 AUTOMATION-CREATE.md。
