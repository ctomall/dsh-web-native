# 自动化任务页：接真实 schedule/list（v0.129.0，第 132 轮）

## 之前

- `AutomationContent` 完全是静态：永远显示「没有已开启的自动化任务」插画 + 推荐列表；过滤 tab 只切换空状态文案，不读 Host。
- Host 其实有 `schedule/*` remote：`list` / `create` / `edit` / `run` / `view` / `history` / `catalog` / `deliveryLimits` / `deleteInactive`。
  - `schedule/list {request:{}}` → `{items:[…],shown,total,limit,offset}`；item 里有
    `id,kind,title,prompt,everySeconds|rrule|daily|weekly|cron…,scheduledAt,target(status),involvedSessionIds,status,createdAt,updatedAt`。
  - `schedule/create {request:{title,prompt,timing,target}}`（timing 例：`{kind:"every",every_seconds:3600}`，target：`{kind:"session",sessionId}`）。
  - `schedule/edit {request:{id,action:"delete"}}` 可删任务。

## 实现

- `DshApiClient.scheduleList(): List<DshScheduleItem>`（新 data class：id/title/prompt/status/kind/schedule）→ `schedule/list {request:{}}`；
  `schedule` 字段按 kind 生成摘要：every→「每 1 小时」（整除小时/分钟否则秒）、daily/time、weekly/weekdays、cron.expression、rrule、
  after 秒、at scheduledAt。
- `AutomationContent(state, connection, onStateChange)`（ChatScreen 调用点补 `connection = connection`）：
  `LaunchedEffect(connection)` → scheduleList → log `DshAutomation: schedule/list ok: total=1 statuses={active=1}`；
  `shownTasks` 按 filterIndex（0 active / 1 paused / 2 其它 / 3 全部）+ query（title/prompt contains）过滤；
  `shownTasks.isNotEmpty()` 时显示 `AutomationTaskCard` 列表（title + 已开启/已暂停/已结束 + prompt 一行省略 + schedule），
  否则沿用原有空插画/文案/新建按钮；`tasksError` 显示「读取失败：…」；推荐区保留在下面。
- 新 composable `AutomationTaskCard(item)`（16dp 圆角边框卡）。

## 真机验证（emulator-5556，参考 host）

1. CDP `schedule/create` 建测试任务：title Runtime Probe / prompt Reply OK / every_seconds 3600 / target session 57eb → 返回
   `id=schedule-d6de8861… status:"active"`。
2. 打开自动化页：log `DshAutomation: schedule/list ok: total=1 statuses={active=1}`；UI dump：
   `Runtime Probe`、`已开启`、`Reply OK`、`每 1 小时`；截图 `chat-v121-automation-list.png`。
3. 点「已暂停」→ dump 出现「没有已暂停的自动化任务」；点「全部」→ Runtime Probe 又出现（过滤生效）。
4. CDP `schedule/edit {request:{id,action:"delete"}}` → `{deleted:true}`，`schedule/list` items=[]；
   返回聊天 → 再进自动化：log `total=0 statuses={}` → UI 回到「没有已开启的自动化任务」。
5. 42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只做列表读取+过滤展示；「新建 / 新建自动化任务」按钮仍是 no-op（没有创建向导/编辑/运行/删除 UI，也没有 history）。
- 每周的星期数字未本地化为「周一」等；没有下次运行倒计时；没有点开任务详情。
- 只在进入页面时加载一次，无 watch/轮询自动刷新。
