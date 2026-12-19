# 自动化任务：交付历史（schedule/history，v0.144.0，第 147 轮）

## 之前

- 自动化任务详情只有 立即运行 / 编辑 / 删除 / 关闭；`schedule/history` 之前用 `{request:{}}` 被 boundary validation 拒绝，schema 没探明。

## Host API（app.asar 描述符 + CDP 实测）

`schedule/history {request:{id, limit, before?}}`：

- `id`：任务 id；`limit`：必填，1–100；`before`：可选，上一页最旧一条的 messageId（exclusive cursor）。
- 返回 `{id, records:[{scheduledAt, deliveredAt, messageId, targetSessionId, prompt}], earlierRecordsUnavailable, earlierRecordsPruned,
  retention:{days, records}}`。
- 实测（HistProbe `schedule-6745081d-…`，先 `schedule/run`）：1 秒后 records 有 1 条
  `scheduledAt 2026-12-19T14:22:42.790Z / deliveredAt …841Z / messageId 10438ab5-… / targetSessionId session-57eb… / prompt Reply OK`，
  retention `{days:30, records:200}`，earlierRecordsUnavailable=false、earlierRecordsPruned=false。→「立即运行」确实产生了投递记录。

## 实现

- `DshApiClient`：data class `DshScheduleHistoryRecord(scheduledAt, deliveredAt, messageId, targetSessionId, prompt)`、
  `DshScheduleHistory(records, earlierRecordsUnavailable, earlierRecordsPruned, retentionDays, retentionRecords)`；
  `scheduleHistory(id, limit=20, before=null)` → 解析 `records` 与 retention。
- `AutomationContent` 新增 `historyTaskId/historyTaskTitle/historyRecords/historyError/historyLoading/historyNote`。
  详情按钮行改为「立即运行 / 历史 / 编辑 / 删除 / 关闭」；点 历史 → 记 id/title，关闭详情，置 loading，协程拉 scheduleHistory(id,20)；
  log `DshAutomation: schedule/history ok: <id> records=1 pruned=false unavailable=false retention=30d/200`；失败 →「读取历史失败：…」。
- 新 Dialog「交付历史」：标题、任务名、加载中/错误/「暂无交付记录」；每条记录卡片：deliveredAt（空则 scheduledAt）、prompt（最多 2 行省略）、
  `→ <targetSessionId>`、`消息 <messageId>`；底部 note「保留 30 天 / 200 条」或 `更早记录不可用/已清理` 标记；右下「关闭」。
- 修按钮裁切：加入第 5 个按钮时「关闭」被挤成竖排两行（dump bounds [852,1325][886,1409]）；把 5 个按钮水平 padding 从 12dp 调到 8dp 后
  dump：立即运行 [183,1343][324,1392]、历史 [382..453]、编辑 [511..582]、删除 [640..711]、关闭 [826,1343][897,1392] 全部完整。

## 真机验证（emulator-5556，参考 host）

1. CDP 建 HistProbe（schedule-6745081d-…，每 1 小时，target=session 57eb）→ `schedule/run` → history records=1（见上）。
2. 安装重启 → 自动化页 log `schedule/list ok: total=1 statuses={active=1}`；点卡片 → 详情 5 个按钮。
3. 点 历史 → log `schedule/history ok: … records=1 pruned=false unavailable=false retention=30d/200`；UI：
   `交付历史`、`HistProbe`、`2026-12-19T14:22:42.841Z`、`Reply OK`、`→ session-57eb4fe0-…`、`消息 10438ab5-…`、`保留 30 天 / 200 条`；
   截图 `chat-v130-automation-history.png`。
4. 关闭 → 重新打开详情（按钮已不换行）截图 `chat-v130-automation-detail-history.png`。
5. 点 删除 → log `schedule/edit delete ok` + `schedule/list ok after delete: total=0` → 空状态。
6. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只取 limit=20 第一页（before 游标已封装但未做「加载更多」）；未测更早记录 unavailable/pruned 分支。
- 时间显示原始 ISO 字符串；未做本地时区格式化；点击记录不能跳到目标会话；
- 没有「历史」自动刷新/轮询；更多自定义频率、时区/target 选择仍缺。
