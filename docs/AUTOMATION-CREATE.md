# 自动化任务：新建 dialog 接通 schedule/create（v0.131.0，第 134 轮）

## 之前

- v0.129 列表/过滤、v0.130 详情+立即运行/删除都已接；但「新建」/「新建自动化任务」按钮一直是 no-op。
- `schedule/create {request:{title,prompt,timing,target?}}` 的 schema 从 app.asar 的 remote 描述符确认：
  timing 是 oneOf（every/daily/weekly/cron/rrule/after/at）；target 省略时 Host 默认「首次投递新建一个 Session 并复用」。

## 实现

- `DshApiClient.scheduleCreate(title, prompt, timing): String` → `schedule/create {request:{title,prompt,timing}}` → 返回新 id。
- `AutomationContent` 新增 `createOpen/createTitle/createPrompt/createEvery/createNotice/createBusy` 状态；
  `NewAutomationActions(onNew)` 接到「新建」与 chevron 两个 clickable；空状态的「新建自动化任务」也打开 dialog。
- 新建 Dialog（340dp）：标题（单行 EditText）、指令（多行 prompt）、频率三选一 chips：
  「每小时」→ timing `{kind:"every",every_seconds:3600}`；
  「每天 09:00」→ `{kind:"daily",daily:{time:"09:00:00",time_zone:"Asia/Shanghai"}}`；
  「每周一 09:00」→ `{kind:"weekly",weekly:{time:"09:00:00",time_zone:"Asia/Shanghai",weekdays:[1]}}`；
  取消 / 创建（title 与 prompt 都非空且不 busy 才可点）。
- 创建成功：log `DshAutomation: schedule/create ok: <id>` → 关闭 dialog 清空输入 → 重新 `scheduleList()` →
  log `schedule/list ok after create: total=1` → 列表出现新任务。失败：红字「创建失败：…」+ log。

## 真机验证（emulator-5556，参考 host）

1. 打开自动化页（空状态）→ 点右上「新建」→ dialog：dump 有 新建自动化任务 / 标题 / 指令（发送给会话的 prompt）/ 频率 /
   每小时 / 每天 09:00 / 每周一 09:00 / 取消 / 创建；截图 `chat-v123-automation-create-dialog.png`。
2. 点标题输入 `TEST123`、指令输入 `12345` → 点「创建」：
   log `schedule/create ok: schedule-d06c0f66-1c93-427c-99ba-fcb5071c804f` → `schedule/list ok after create: total=1`；
   UI 出现 `TEST123` / `12345` / `每 1 小时` 卡片。
3. 再点「新建」重开 dialog 截图，然后取消；点任务卡 → 详情 dialog → 删除 →
   log `schedule/edit delete ok: schedule-d06c0f66…` → `schedule/list ok after delete: total=0` → UI 回空状态；
   CDP 查 schedule/list items=[]。
4. 42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只有 3 个预设频率；不支持自定义 cron/rrule/at/after、不能选时区（固定 Asia/Shanghai）、没有 target 选择（默认 Host 首次投递新建会话）。
- 标题长度客户端不校验 ≤120（Host 会拒绝并在 dialog 红字显示）；没有编辑已有任务（edit update）UI。
- 新建后没有自动把用户带到新任务详情；列表刷新是 create 成功后的重拉，没有 watch/轮询。
