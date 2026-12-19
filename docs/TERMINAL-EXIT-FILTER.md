# 终端列表：退出码解析 + 运行中/已结束筛选（v0.154.0，第 157 轮）

## 之前

- `terminal/list` 的 item 有 `state` 和 `exitCode`（CDP 实测：running/exitCode:null；退出后 exited/exitCode:9009），
  但 `DshTerminalInfo` 没解析 exitCode；右侧开始页「继续已有终端（N）」把所有终端混在一起，无筛选、看不到退出码。

## 实现

- `DshApiClient.DshTerminalInfo` 加 `exitCode: Int? = null`；`parseTerminalInfo`：
  `exitCode = if (t.isNull("exitCode")) null else t.optInt("exitCode")`。
- `RightSidebarContent` 新增 `terminalFilter` state（0 全部 / 1 运行中 / 2 已结束）。
  开始页 `继续已有终端（N）` 下方新增计数 chips：`全部 ${size}`、`运行中 $runningCount`、`已结束 $endedCount`
  （ended = state != "running"）；选中 accent 底白字。
- `shownTerminals = runningTerminals.filter { filter==1 → state=="running"; filter==2 → state!="running"; else true }`；
  列表按 shownTerminals.take(3) 渲染；空时显示 `没有运行中的终端`（filter==1）或 `没有已结束的终端`。
- 卡片副标题追加退出码：`"${term.state} · ${term.id.take(8)}" + (term.exitCode?.let { " · 退出码 $it" } ?: "")`。
- import `androidx.compose.foundation.layout.Arrangement`。

## 真机验证（emulator-5556，参考 host）

1. 已有 running 终端 9a9e50e5-…；attach 后在输入框输入 `exit`（先 Ctrl+C 清掉之前 Ctrl+L/D 留下的 ^L^D 行）→ 发送：
   log `write command chars=4` → `value type=state sequence=-1` → ws re-open snapshot；
   CDP terminal/list → `state:"exited", exitCode:9009`。
2. 点「新建标签页」回开始页 → dump：`全部 1`、`运行中 0`、`已结束 1`、`exited · 9a9e50e5 · 退出码 9009 @[206,1526][640,1567]`。
3. 点「运行中」→ dump `没有运行中的终端 @[74,1443][1006,1491]`（不再显示错误文案）；
   点「已结束」→ 显示 exited 卡 + 退出码，截图 `chat-v137-terminal-exit-filter.png`。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 退出码 9009 是这次 cmd 的结果（之前 ^L^D 字符使命令失败），不是成功退出码示例；
- 计数来自当前 terminal/list（不是 Host 统计）；每筛选只看前 3 条；
- 无 terminal watch/轮询：列表只在进入/返回开始页时拉一次；无「清除已结束」；
- 宽字符/光标覆盖、通用 Ctrl 修饰键仍未做。
