# 自动化新建：after / at / rrule 三种更多频率（v0.152.0，第 155 轮）

## 之前

- 新建 dialog 频率只有 `每小时 / 每天 09:00 / 每周一 09:00 / 自定义(cron)`；Host 支持的 `after / at / rrule` 没有 UI。

## API 实测（app.asar schema + CDP）

- `after`: `{kind:"after", after_seconds:600}` → ok，响应 `afterSeconds:600, scheduledAt:+600s`。
- `at`: `{kind:"at", at: string | {date,time,time_zone}}`；`at` 用字符串时必须是含时区 ISO（对象形式要求 time 带秒）。
  第一次 `{date:"2026-12-21", time:"09:00", time_zone:"UTC"}` 被拒：`Local at requires date YYYY-MM-DD and time HH:mm:ss with optional one-to-three digit milliseconds`；
  `at:{kind:"at", at:{date:"2026-12-21", time:"09:00:00", time_zone:"UTC"}}` ok → scheduledAt `2026-12-21T09:00:00.000Z`。
- `rrule`: `{kind:"rrule", rrule:string}`；必须一行 DTSTART + 一行 RRULE。`FREQ=DAILY;COUNT=1` 被拒：
  `rrule must contain one DTSTART line followed by one RRULE line`；
  `"DTSTART:20261221T090000Z\nRRULE:FREQ=DAILY;COUNT=1"` ok → `scheduledAt 2026-12-21T09:00:00.000Z, rrule:…`。

## 实现（AutomationContent.kt）

- 频率区新增第二行 chip：`之后 → createEvery=4`、`定点 → 5`、`RRULE → 6`。
- 新 state：
  - `createAfterSeconds` 默认 `"600"`；
  - `createAt` 默认 `OffsetDateTime.now().plusHours(24).withNano(0)` 的 ISO_OFFSET_DATE_TIME（如 `2026-12-20T23:27:01+08:00`）；
  - `createRrule` 默认 `defaultRruleText()` = 明天 09:00Z 的 `DTSTART:yyyyMMddT090000Z` + `RRULE:FREQ=DAILY;COUNT=1`。
- 选 4/5/6 时分别显示：
  - 「延迟秒数（正安全整数）」36dp 输入框；
  - 「指定时刻（ISO 8601，含时区）」36dp 输入框；
  - 「RRULE（DTSTART 一行 + RRULE 一行）」86dp 多行输入框。
- 时区 chip 行改为只在 `createEvery in 1..3`（daily/weekly/cron）显示。
- 创建按钮可用条件增加：after 秒数 `toLongOrNull() > 0`、at 非空、rrule 非空。
- timing 分支：
  - 4 → `{kind:"after", after_seconds:…}`
  - 5 → `{kind:"at", at:createAt.trim()}`
  - 6 → `{kind:"rrule", rrule:createRrule.trim()}`
- 成功创建后重置 createAfterSeconds/createAt/createRrule 为默认。

## 真机验证（emulator-5556，参考 host）

1. 新建 dialog：第二行出现 `之后 / 定点 / RRULE`；对话框仍在屏内（创建按钮 [815,1654] 等）。
2. 选「之后」→ dump `延迟秒数（正安全整数）` + EditText 600 → 标题 AF TEST / 指令 123 → 创建 →
   log `schedule/create ok: schedule-327325c1-… target=default tz=Asia/Shanghai` + list total=1；
   CDP list `kind:"after", afterSeconds:600, scheduledAt …15:37:01Z`；卡片摘要 `之后 600 秒`。
3. 选「定点」→ EditText 预填 `2026-12-20T23:27:01+08:00` → 标题 ATTEST（Gboard 自动纠正成 ATTESTED）/123 → 创建 →
   log ok `schedule-2b409206-…` → CDP list `kind:"at", scheduledAt:"2026-12-20T15:27:01.000Z"`（本地+8 → UTC 正确）。
4. 选「RRULE」→ 多行 EditText 预填 `DTSTART:20261220T090000Z\nRRULE:FREQ=DAILY;COUNT=1` → 标题 RR TEST / 123 → 创建 →
   log ok `schedule-5f4b4bb9-…` → CDP list `kind:"rrule", rrule:"DTSTART:20261220T090000Z\nRRULE:FREQ=DAILY;COUNT=1", scheduledAt 2026-12-20T09:00:00.000Z`。
5. 此时三张任务卡同屏：AF TEST `之后 600 秒`、RR TEST 原始 rrule 两行、ATTESTED `一次性 2026-12-20T15:27:01.000Z`；
   截图 `chat-v135-automation-more-frequencies.png`。
6. 用 CDP 逐个删除 3 个探针任务（deleted:true）→ 10s auto-refresh total=0。
7. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- after 只输入秒数（无分钟/小时帮助 UI，无上限校验）；at 只接受 ISO 字符串（没有日期/时间选择器，默认 now+24h），带秒；
- rrule 文本原样传 Host，没有客户端解析/校验；默认模板写死明天 09:00Z 的 DTSTART；
- 三者的时区不用时区 chip（at 的偏移在 ISO 串里；rrule 的 DTSTART 用 Z）；未验证这些任务的真实触发投递。
