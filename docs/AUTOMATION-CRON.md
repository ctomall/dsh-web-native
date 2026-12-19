# 自动化新建：自定义 Cron 频率 + daily/weekly/cron 列表摘要修正（v0.148.0，第 151 轮）

## 之前

- 新建 dialog 只有 `每小时 / 每天 09:00 / 每周一 09:00` 3 个预设，无法输入自定义 cron。
- 另发现：`scheduleList()` 只读 nested `o.optJSONObject("daily"/"weekly"/"cron")`，但 Host schedule/list 实际把字段
  **平铺在顶层**（`time/timeZone/weekdays/expression`），导致卡片摘要只剩「每天」「每周」「cron」。

## API 实测（CDP）

`schedule/create {request:{title,prompt,timing:{kind:"cron",cron:{expression:"0 9 * * *", time_zone:"UTC"}}}}` →
返回 `kind:"cron", expression:"0 9 * * *", timeZone:"UTC", scheduledAt:"2026-12-20T09:00:00.000Z"`。
周任务 `{kind:"weekly", weekly:{time:"09:00:00", time_zone:"UTC", weekdays:[1]}}` → list item 顶层
`time:"09:00:00.000", timeZone:"UTC", weekdays:[1], scheduledAt:"2026-12-21T09:00:00.000Z"`。

## 实现

- `AutomationContent` 新建 dialog 频率 chips 增加第 4 个「自定义」（`createEvery == 3`）；新增 `createCron` state。
- 选「自定义」→ 显示 `Cron 表达式（分 时 日 月 周）` 单行输入框；时区行（createEvery != 0）也覆盖 cron。
- 创建按钮可用条件新增 `(createEvery != 3 || createCron.isNotBlank())`。
- timing 分支 3：`{kind:"cron", cron:{expression: createCron.trim().replace('＊','*'), time_zone: createTimeZone}}`
  （Gboard 中文输入把 `*` 打成全角 `＊`，这里归一化）。
- 成功后 `createCron = ""`（并照旧重置 title/prompt/every/timezone/target）。
- `DshApiClient.scheduleList()` 摘要修正：daily/weekly/cron 先取顶层 `o`（nested 为 fallback）：
  - daily → `每天 09:00:00 (UTC)`（去掉 `.000`，有 timeZone 才加括号）
  - weekly → `每周 1 09:00:00 (UTC)`
  - cron → `cron 0 9 * * * (UTC)`

## 真机验证（emulator-5556，参考 host）

1. 新建 dialog：频率 chips 出现 `自定义 @[835,1319][892,1398]` → 点它 → dump `Cron 表达式（分 时 日 月 周） @[162,1252][1300]`、
   输入框 `[188,1296][892,1422]`；时区 上海/东京/UTC 行仍在。
2. 输入标题 CRONUI（Gboard → `CRON UI`）、指令 123、cron `0 9 ＊ ＊ ＊`（Gboard 全角星号）；点 UTC → 创建：
   log `schedule/create ok: schedule-5ed63af8-b4eb-4fa4-aaa5-bccc8b8cb10f target=default tz=UTC` + `list total=1`。
3. CDP list：`kind:"cron", title:"CRON UI", prompt:"123", expression:"0 9 * * *", timeZone:"UTC", scheduledAt:"2026-12-20T09:00:00.000Z"`。
4. 修摘要前卡片显示 `cron`；修后 dump `cron 0 9 * * * (UTC) @[90,759][402,812]`，截图 `chat-v133-automation-cron.png`。
5. CDP 删除 → 10s 后 `schedule/list auto-refresh: total=0` → 「没有已开启的自动化任务」。
6. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只做了 cron（+ 原有每时/每天/每周）；没有 `rrule`/`at`/`after` 的 UI；
- cron 表达式不做客户端校验/语法提示，写错由 Host 返回错误显示「创建失败：…」；
- 时区仍只有 上海/东京/UTC 3 个 chip；编辑 dialog 不能改频率/表达式；
- 未等 Host 实际按 cron 时间触发投递。
