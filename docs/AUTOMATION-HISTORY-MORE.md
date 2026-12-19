# 自动化交付历史：加载更多（before 游标）（v0.150.0，第 153 轮）

## 之前

- 交付历史 Dialog 只拉 `scheduleHistory(id, 20)` 第一页；`DshApiClient.scheduleHistory` 虽已有 `before` 参数但 UI 没接，
  超过 20 条的更早记录看不到。

## 实现（AutomationContent.kt）

- 新 state：`historyMoreBusy`、`historyAtEnd`、`historyMoreError`；每次点「历史」重置（moreBusy=false / atEnd=false / error=null）。
- 初次 `scheduleHistory(id,20)` 成功：`historyAtEnd = history.records.isEmpty()`。
- 记录列表下方（有记录、无 error、非 loading）：
  - 正常 → 描边按钮「加载更早的交付记录」；busy →「加载更多…」；error → 红字「加载失败：…」；atEnd →「没有更早的记录了」。
- 点击：`last = historyRecords.lastOrNull()?.messageId` → `DshApiClient(conn).scheduleHistory(historyId, 20, before = last)`
  → 非空：`historyRecords += more.records`，`historyAtEnd = more.records.size < 20`；空：`historyAtEnd = true`；
  log `DshAutomation: schedule/history more ok: <id> added=N total=M`；异常 → `historyMoreError = "加载失败：…"` + log.w。

## 真机验证（emulator-5556，参考 host）

1. CDP 创建 `MoreProbe`（schedule-e9e36697-…，every 3600，target session 57eb）+ `schedule/run` → 1.5s 后 history records=1。
2. 安装重启 → 自动化页 total=1 → 点任务 → 详情 → 点「历史」→ log
   `schedule/history ok: … records=1 pruned=false unavailable=false retention=30d/200`；
   UI dump：`Reply OK`、`加载更早的交付记录 @[188,1293][479,1341]`、`保留 30 天 / 200 条`。
3. 点「加载更早的交付记录」→ log `schedule/history more ok: schedule-e9e36697-… added=0 total=1`；
   UI dump `没有更早的记录了 @[162,1295][396,1337]`（按钮换成结束文案）；截图 `chat-v134-automation-history-more.png`。
4. Back 关 Dialog → CDP 删 MoreProbe（deleted:true）。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只测了「1 条记录 → 加载更多 → added=0」这条路径；没有真的造出 >20 条记录验证追加/排序（按 API newest-first 直接 append）；
- 没有去重；没有滚动位置保持；`earlierRecordsUnavailable/Pruned` 只显示 note。
- 每页固定 20 条，不能调；没有基于 cursor 的无限滚动（只有点击按钮）。
