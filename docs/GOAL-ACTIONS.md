# GoalBar 目标操作 v1（v0.105.0）

- 之前 GoalBar 的编辑/清除/恢复三个 icon 都是 clickable{} 占位。
- DshProjectionSummary 新增 goalId / goalRevision / goalPhase / goalMaxRounds / goalRoundsStarted（默认值放末尾）；sessionProjections 解析 values.goal.goal.{id,revision,phase,maxGoalRounds} 与 values.goal.roundsStarted。
- ChatUiState 新增同名字段；selectSession(changed) 清为 null/0；Home/侧栏新会话 copy 也清；projection load 写入真实值。
- DshApiClient：goalsEdit(agentId,goalId,revision,objective) / goalsClear(agentId,goalId,revision) / goalsResume(agentId,goalId,revision) → RPC `goals/edit|clear|resume` args {agentId, ref:{id,revision}, request:{objective}}（clear/resume 无 request）。全部 withContext(IO)。
- GoalBar 接收 onEdit(objective)/onClear/onResume 回调；ChatComposer 透传；ChatScreen 调用 API，成功 log `DshGoal: goals/edit|clear|resume ok` 并 refreshToken++ 重新拉 projections，失败 Toast。
- UI：GoalBar 增加 EditGoalDialog（预填 objective，调用 onEdit；空文本保存禁用）与 ConfirmGoalClearDialog（取消/清除红按钮；不直接清）。
- 真机（session 73391 的目标 goal-b3b4…，revision 1）：
  - 打开编辑 dialog：EditText 文本121字、以「新建独立的 Kotlin + Jetpack Compose…」开头；按 Back 取消，goal revision 仍1。
  - 打开清除确认框：显示「确认清除当前目标？此操作会保留历史墓碑。」；按 Back 取消，未清除。
  - 编辑 dialog 不改文本直接点保存 → log `goals/edit ok: goal-b3b4… rev=1` → session/projections 刷新（turns8 steps70）。
  - 点「恢复目标」→ log `goals/resume ok: goal-b3b4… rev=2`。
- 30 单测 + assembleDebug 通过。
- 限制：goals/clear 真机未确认执行（避免破坏参考目标；只验证确认框）；edit 以相同文本验证 RPC，未验证修改文本/冲突 revision 错误；没有 busy/防连点、maxGoalRounds 编辑、goal phase 标签变化；模型/权限目标状态仍在 host 宿主侧。

## v0.106.0：goals/clear 真机验证 + 清除后 GoalBar 及时消失
- 在 smoke 测试会话（session-6322cb72…，原无 goal）用 goals/create 建了临时目标 goal-682b0703…（objective「临时目标验证 clear」maxGoalRounds3），切换 prefs last_session 到 smoke 后 GoalBar 显示临时目标。
- 点清除 → 确认 dialog → 点「清除」 → log `DshGoal: goals/clear ok: goal-682b0703… rev=1`（成功）；之后发现 UI 仍显示旧目标：projection load 的 `goalObjective = projection.goalObjective ?: ui.goalObjective` 在 goalId 变为 null 时保留了旧 objective。
- 修：`goalObjective = projection.goalObjective ?: if (projection.goalId == null) null else ui.goalObjective`；rebuild/install 重启 smoke 会话后 uiautomator 不再有「待继续的目标」(但 history 中可能出现旧目标文本)。
- 30 单测 + assembleDebug 通过。
- 限制：clear 后仅观察到 GoalBar 消失；临时目标未再重建；goals/clear wipe 不可撤销（有历史墓碑）；没有 busy/防连点。
