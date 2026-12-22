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
## v0.491.0 第 380 轮：进行中的 command/run 显示「正在执行」并原地替换

- v0.484 对 `command/run` 只存 `commandLines`，运行中的命令在时间线上不可见；done 才新建 ProcessDone/Error，且 id 用 seq。本轮：
  - `command/run` 记下 line 后，若尚无相同 id，追加 `ProcessDone(id="history-command-<commandId>", label="正在执行 /permission ……", gapBefore=12.dp)` 作为 pending 行。
  - `command/done` 的 item id 改为优先 `history-command-<commandId>`（缺失回退 seq）；若 result 已有该 id 的 pending 行则**原地替换**为成功「已执行 … · text」或 Error「命令失败」，不再重复；无 pending（分页缺失 run）才 append。
  - 同一次 history 重建中 run+done 仍只得到一条最终成功/错误行，不重复；状态文字使用现有的 ProcessDone 行风格（没有新动画/spinner）。
- 真机（装含改动 debug，重启后 OK 历史含 6 条已完成 /permission 命令）dump 仍各只有 1 条「已执行 …」行（read-only/workspace-write/full/…，无 pending、无重复），`node tools\ui-smoke.mjs`→16 PASS行/exit0；123 单测、assembleDebug、lintDebug通过。
- 限制：未能在真机捕获进行中数百毫秒的 pending 行（/permission 完成很快，无专门慢命令）；pending 只是文字行、无 spinner/禁用交互；run 与 done 跨页且旧 page 不含 run 时仍回退「命令」无 pending；错误行同样优先替换 pending；commandLines 仍是 build 内局部映射。
