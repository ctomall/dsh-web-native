# 自动化新建：目标会话选择（target = 当前会话 / 默认新会话）（v0.146.0，第 149 轮）

## 之前

- 新建 dialog 只有 标题 / 指令 / 频率 3 个预设 → `schedule/create` 不带 target，Host 默认 `new_once`（首次投递新建一个 Session 再复用）。
- 无法选择把任务投递到当前聊天的会话（缺口「target 选择」）。

## API

`schedule/create {request:{title,prompt,timing,target?}}`：`target` 缺省为 `new_once`；可传 `{kind:"session", sessionId}` 投到已有会话
（CDP 之前已实测过 session target）。这次在 App 里做 UI 选择并用 `schedule/list` 校验写回。

## 实现

- `DshApiClient.scheduleCreate(title, prompt, timing, target: JSONObject? = null)`：target 非 null 时 `request.put("target", target)`，
  null 时不传（保持既有 new_once 行为）。
- `AutomationContent` 新增 `createToCurrent` state；新建 dialog 在「频率」之后、notice 之前：若 `state.selectedSessionId` 非空，显示
  「目标会话」两个 chip：`新会话（默认）` / `当前会话`（等高 30dp、选中 accent 底白字）；
  选「当前会话」时下面显示 `→ <sessionId>`（单行省略）。
- 创建时：`createToCurrent == true` → `JSONObject {kind:"session", sessionId: state.selectedSessionId}`，否则 null；
  log 改为 `DshAutomation: schedule/create ok: <id> target=<sessionId|default>`；成功后 `createToCurrent = false`。

## 真机验证（emulator-5556，参考 host，当前会话 session-57eb4fe0-…）

1. 安装重启 → 自动化 → 新建 → dump：`目标会话`、`新会话（默认） @[188,1494][414,1542]`、`当前会话 @[482,1494][611,1542]`。
2. 标题输入 TGTEST（Gboard 打成 `TG TEST`）、指令 12345；点「当前会话」→ dump `→ session-57eb4fe0-4b00-49a2-97c4-68f220559daf`。
3. 点「创建」→ log `schedule/create ok: schedule-4fa236e8-0a7d-4049-a035-794868b0dac1 target=session-57eb4fe0-…` +
   `schedule/list ok after create: total=1`；CDP `schedule/list` 的该项 `target:{kind:"session",sessionId:"session-57eb4fe0-…"}`，
   `involvedSessionIds:["session-57eb4fe0-…"]`；UI 卡片 `TG TEST / 12345 / 每 1 小时`。
4. 重开新建 dialog 截 `chat-v131-automation-target.png`（目标会话两个 chip 可见）；取消；CDP 删除 → 10s 轮询后
   `schedule/list auto-refresh: total=0` → 空状态。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只有两种 target：默认新会话 / 当前会话；没有任意 session 选择、没有显式 new_once/new 切换。
- 没有实际等该任务投递来验证 target 会话收到消息（target 字段已由 schedule/list 确认）。
- 编辑 dialog 不能改 target（仍只改 title/prompt）；没有时区选择/自定义频率。
