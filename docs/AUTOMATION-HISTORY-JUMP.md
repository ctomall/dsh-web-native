# 自动化交付历史：本地时间显示 + 点击记录跳到目标会话（v0.151.0，第 154 轮）

## 之前

- 交付历史记录第一行直接显示 `deliveredAt` 的原始 ISO UTC（`2026-12-19T14:22:42.841Z`）。
- 记录卡片不可点击，不能从历史跳到 `targetSessionId` 对应的会话。

## 实现（AutomationContent.kt）

- 新 helper `formatHistoryTime(iso)`：`SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", US)`（timeZone=UTC）解析 →
  用默认 locale/timeZone 输出 `yyyy/M/d HH:mm:ss`；空串返回「—」，解析异常回退原 ISO。
- 记录卡第一行改为 `formatHistoryTime(rec.deliveredAt.ifBlank { rec.scheduledAt })`。
- 记录卡 Column 加 `clickable(enabled = jumpTo.isNotBlank())`（jumpTo = rec.targetSessionId）：
  点击 → `historyTaskId = null` → log `DshAutomation: history open target session: <id>` → `onStateChange(state.selectSession(jumpTo))`
  （selectSession 会切 screen=Chat 并加载该会话）。

## 真机验证（emulator-5556，参考 host）

1. CDP 再建 MoreProbe（schedule-7c8393c7-…，target session-57eb…）+ schedule/run → history records=1。
2. 安装重启 → 自动化 → 详情 → 历史：dump 时间变成 `2026/12/19 23:18:33`（记录 15:18:33Z + 8 小时本地）；
   仍显示 Reply OK / → session-57eb… / 消息 426c4f3b-…。
3. 点记录卡（400,1100）→ log `DshAutomation: history open target session: session-57eb4fe0-4b00-49a2-97c4-68f220559daf`；
   紧接着 `DshBackend: models/catalog refresh ok: 2 models`；UI dump 顶部变成 `OK` / `对话` / `轨迹`（Chat 页，已离开自动化）。
4. CDP 删除 MoreProbe（deleted:true）。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只跳 targetSessionId 存在的会话；目标会话不存在时 selectSession 后的加载失败按 Chat 里既有错误处理（未专门测试）。
- 时间只支持 `yyyy-MM-dd'T'HH:mm:ss.SSS'Z'` 格式（其他 ISO 变体回退原文）；时区用设备默认（本机 +8）。
- 点击没有任何「正在跳转」指示；没有单独的会话打开新页/返回栈。
