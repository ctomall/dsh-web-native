# 自动化任务：编辑已有任务（schedule/edit update，v0.132.0，第 135 轮）

## 之前

- 详情 dialog 只有 立即运行 / 删除。Host `schedule/edit {request:{id,action:"update",patch:{title?,prompt?,timing?}}}` 可改任务；
  patch 里 timing 可省略（只改标题/指令）。

## 实现

- `DshApiClient.scheduleUpdate(id, title, prompt)` → `schedule/edit {request:{id,action:"update",patch:{title,prompt}}}`
  （不传 timing，频率保持不变）。
- `AutomationContent` 新增 `editTask/editTitle/editPrompt/editNotice/editBusy` 状态；详情 dialog 的按钮行变成
  「立即运行 / 编辑 / 删除 / 关闭」；点「编辑」→ 关闭详情、预填 `editTitle=task.title`、`editPrompt=task.prompt` → 新 Dialog。
- 编辑 Dialog（340dp）：「编辑自动化任务」、标题 EditText（预填）、指令多行 EditText（预填）、
  提示「频率不变（此 dialog 只改标题与指令）」、取消 / 保存（都非空且不 busy 才可点）。
  保存 → `scheduleUpdate` → log `DshAutomation: schedule/edit update ok: <id>` → 重新 `scheduleList()` →
  log `schedule/list ok after edit: total=1` → 写回 tasks → 关 dialog；失败红字「保存失败：…」+ log。

## 真机验证（emulator-5556，参考 host）

1. CDP `schedule/create` 建 `OLD123` / prompt `12345` / every 3600s / session 57eb → `schedule-8cb7553b-…`。
2. 自动化页 log `schedule/list ok: total=1 statuses={active=1}`；点卡片 → 详情 dialog 有 立即运行/编辑/删除/关闭（编辑在 [415,1343][486,1392]）。
3. 点「编辑」→ dialog 出现：编辑自动化任务；两个 EditText 预填 `OLD123`、`12345`；取消/保存；频率说明。
4. 点标题框 → MOVE_END → 6 次 DEL → 输入 `NEW123` → 字段显示 `NEW123`；点「保存」：
   log `schedule/edit update ok: schedule-8cb7553b-6b1a-4539-bfb4-55c44827fff9` →
   `schedule/list ok after edit: total=1` → 列表卡片变成 `NEW123`。
5. 截图 `chat-v124-automation-detail-edit.png`（编辑后的详情 dialog，有 编辑 按钮）；随后 删除 →
   `schedule/edit delete ok: schedule-8cb7553b-…` → `schedule/list ok after delete: total=0` → 空状态；CDP list []。
6. 42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只改标题与 prompt；不能改 timing/频率（要改频率需新建）；不能改 target。
- 编辑表单不校验标题长度；编辑入口只在详情 dialog 内；没有修改记录/撤销。
