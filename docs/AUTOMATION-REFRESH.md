# 自动化任务页：10 秒轮询自动刷新（v0.145.0，第 148 轮）

## 之前

- `AutomationContent` 的 `LaunchedEffect(connection)` 只在进入页面时 `scheduleList()` 一次。
  别处（CDP / 另一设备 / Host 自行变化）新增/删除任务后，本页不会更新，必须离开页面重进。

## 实现（AutomationContent.kt）

- 新增 `import kotlinx.coroutines.delay`。
- 在初次加载的 LaunchedEffect 后面新增第二个 `LaunchedEffect(connection)`：

  ```kotlin
  while (true) {
      delay(10_000)
      val list = DshApiClient(conn).scheduleList()
      if (list != tasks) {
          tasks = list
          tasksError = null
          Log.i("DshAutomation", "schedule/list auto-refresh: total=${list.size}")
      }
  }
  ```

  - 每 10 秒轮询；只有列表真的变化才写 state + 打 log（数据类列表相等比较）；
  - 离开页面/切换 connection 时 LaunchedEffect 被取消；
  - 轮询异常只 log.w，不覆盖旧 tasks/tasksError；
  - 只替换 `tasks`，已有的 filterIndex/query 过滤自动对新列表生效；不关闭已打开 dialog。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 侧栏 → 自动化 → log `schedule/list ok: total=0 statuses={}`。
2. 不碰界面，CDP `schedule/create` 建 `AutoRefreshProbe`（id schedule-8cc85310-…，every 3600s，target session 57eb）。
   ~10s 后 log `schedule/list auto-refresh: total=1`；UI dump 出现卡片 `AutoRefreshProbe @[90,632][878,690]`（没点刷新/没重进）。
3. 不碰界面，CDP `schedule/edit delete` 删掉该任务 → ~10s 后 log `schedule/list auto-refresh: total=0`；
   UI dump「没有已开启的自动化任务」。测试任务已清理。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 固定 10 秒间隔，不是推送（schedule 没有可用的 follow stream）；没有手动刷新按钮；
- 只在自动化页处于组合时轮询（其他页/后台不轮）；历史 dialog 不自动刷新；
- 轮询没有「正在刷新」指示或新任务提示 toast。
