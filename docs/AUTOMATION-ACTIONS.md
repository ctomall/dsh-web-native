# 自动化任务详情 dialog：立即运行 / 删除（v0.130.0，第 133 轮）

## 之前

- 上轮（v0.129.0）把自动化页接上 `schedule/list` 并画了真实任务卡，但卡片点击没反应；「新建」按钮仍 no-op。
- Host 有 `schedule/run {request:{id}}`、`schedule/edit {request:{id,action:"delete"}}`（从 app.asar 的 remote 描述符确认）。

## 实现

- `DshApiClient.scheduleRun(id)` → `schedule/run {request:{id}}`（返回 JSONObject）；
  `DshApiClient.scheduleDelete(id)` → `schedule/edit {request:{id,action:"delete"}}`（返回 `deleted`）。
- `AutomationContent` 新增 `selectedTask` / `taskNotice` / `taskBusy` / `taskScope`；`AutomationTaskCard(item, onClick)` 可点击。
- 点卡片 → `Dialog`（340dp，圆角18）：标题+状态、「prompt」、schedule摘要、id（等宽）、操作结果提示、按钮
  「立即运行」「删除」「关闭」（busy 时禁点；onDismiss 在 busy 时忽略）。
  - 立即运行 → `scheduleRun` → 提示「已触发运行」+ log `DshAutomation: schedule/run ok: <id>`；失败红字「运行失败：…」+ log。
  - 删除 → `scheduleDelete` → log `schedule/edit delete ok: <id>` → 重新 `scheduleList()` → 写回 tasks →
    log `schedule/list ok after delete: total=0` → 关 dialog → 页面回空状态；失败红字「删除失败：…」。

## 真机验证（emulator-5556，参考 host）

1. 用 CDP 再建 Runtime Probe（`schedule-83c49bf4-…`，every 3600s，session 57eb）。打开自动化页：log total=1 statuses={active=1}。
2. 点任务卡 → dialog 字段可见：Runtime Probe / 已开启 / Reply OK / 每 1 小时 / schedule-83c49bf4-…；
   按钮 立即运行 / 删除 / 关闭。截图 `chat-v122-automation-task-dialog.png`。
3. 点「立即运行」→ log `schedule/run ok: schedule-83c49bf4-ecef-40b8-aa14-293125016e6c`；dialog 出现「已触发运行」。
4. 点「删除」→ log `schedule/edit delete ok: schedule-83c49bf4-…` → `schedule/list ok after delete: total=0`；
   dialog 关闭，页面回「没有已开启的自动化任务」。CDP 再查 schedule/list 也是 items=[]。
5. 42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 「立即运行」只确认 API ok；没有对投递给会话的消息/模型回答做逐项验证（schedule/history 请求结构未接）。
- 删除无二次确认；没有编辑任务（edit update）/新建 UI（新建按钮仍 no-op）；dialog 只展示已有摘要字段。
- 列表不 watch/轮询刷新（只在进入页面、删除成功后重拉）。
