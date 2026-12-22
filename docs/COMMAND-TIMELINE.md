# Host 斜杠命令历史节点显示（v0.484.0，第 373/486 轮）

- v0.482 的 `/permission` 已实际执行，但 `buildTimelineFromHistory` 只认 `turn/start` 包住的 `user/message`、`assistant/message`、`tool/*`，顶层 `command/run` / `command/done` 被跳过；真机 Host 历史已有 seq206 `/permission read-only` command/run、207 permission/preset、209 command/done，但 App 不显示这次命令结果。参考 `commands` 客户端说明 Host 会持久记录 command lifecycle 并在流程渲染节点。
- `DshHistoryMapper.kt`：
  - `buildTimelineFromHistory` 维护 `commandLines: commandId → "/name args"`；遍历顶层事件时 `command/run` 记录 `data.commandId/name/args`；
  - `command/done`：取回命令行（缺失回退「命令」），若 `data.kind == "success"` 生成现有 `ChatTimelineItem.ProcessDone(id="history-command-<seq>", label="已执行 <line> · <text>", gapBefore=12.dp)`；否则生成 `ChatTimelineItem.Error(title="命令失败", message=text 或 "<line> 执行失败")`。成功保持 Host 返回的 `text`（例如 `preset workspace-write`）。
  - 不改变回合内现有消息/工具/问题/错误映射；命令不在 turn 中，所以不会被吞进 ProcessSummary。
- 真机（OK 会话 Host 历史含上面 read-only→workspace-write 两条 `/permission` 命令；Build v0.483.0 临时构建）→安装重启后 dump：
  `已执行 /permission read-only · preset read-only @[142,1735][978,1798]`
  `已执行 /permission workspace-write · preset workspace-write @[142,1830][978,1893]`
  行显示为 ProcessDone 样式（`>_` 图标行）；第二行文本因宽度截断省略号。截图 `docs/reference/android-screens/chat-command-timeline-1080.png`。
  `node tools\ui-smoke.mjs` →16 PASS行/exit0；123 单测、assembleDebug、lintDebug通过（无新增 JVM JSON 单测）。
- 限制：进行中的 `command/run` 暂不显示 pending 行，只记录到内存映射直到同页 `command/done`；若 run/done 分属不同页且 run 未被拉取则回退「命令」。命令错误只走通用 Error 样式，未独立 icon/badge；未处理嵌套命令/未知 commandId 关联；命令生命周期已进入 historyRecords/导出复制，不影响时间线条数上限。
