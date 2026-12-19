# 自动化新建：时区选择（daily/weekly 的 time_zone）（v0.147.0，第 150 轮）

## 之前

- `schedule/create` 的 daily/weekly timing 里硬编码 `time_zone: "Asia/Shanghai"`，不能选其它时区。

## 实现（AutomationContent.kt）

- 新 state `createTimeZone`（默认 `Asia/Shanghai`）。
- 新建 dialog 在「频率」chip 行之后：仅当 `createEvery != 0`（选了每天/每周）显示「时区」行：
  3 个 chip `上海 → Asia/Shanghai`、`东京 → Asia/Tokyo`、`UTC → UTC`（30dp 高、选中 accent 底白字）。
- `timing` 的 daily / weekly JSON 改用 `createTimeZone` 代替硬编码；
- 成功后重置 `createTimeZone = "Asia/Shanghai"`；log 加 `tz=<createTimeZone>`（例如 `tz=UTC`）。
- 「每小时」every 分支不需要时区，保持原样。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 自动化 → 新建 → 点 `每天 09:00` → dump：`时区 @[162,1339][227,1375]`、`上海 [188,1414][253,1462]`、
   `东京 [321,1414][386,1462]`、`UTC [454,1414][517,1462]`；下方目标会话 chips 仍在。
2. 点 UTC → 输入标题 TZTEST（Gboard 打成 `TZ TEST`）、指令 123 → 创建：
   log `DshAutomation: schedule/create ok: schedule-e7e8ef30-0892-4341-861d-127eb02f4369 target=default tz=UTC` +
   `schedule/list ok after create: total=1`。
3. CDP schedule/list 读回：`kind:"daily", title:"TZ TEST", prompt:"123", time:"09:00:00.000", timeZone:"UTC"`。
4. 重新打开新建 dialog → 点每天 → 截图 `chat-v132-automation-timezone.png`（时区三 chips；标题/指令空，故「创建」不可用呈淡色）。
   Back 取消 → CDP 删任务 → 10s 后 log `auto-refresh: total=0`。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只有上海 / 东京 / UTC 3 个时区，没有任意 IANA 输入；只对 daily/weekly 生效（every 不需要）。
- 只新建时可选：编辑 dialog 仍只改 title/prompt，不能改时区/频率；
- 未验证 Host 对不同时区触发时间的实际投递（只看 timeZone 字段被接受并写回）。
