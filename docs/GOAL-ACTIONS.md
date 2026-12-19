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

## v0.109.0（第 112 轮）：GoalBar 状态对齐 + 防连点 + maxGoalRounds 编辑

- 对齐参考 `dsh-client-ui-goal` 的 phase + activation 模型：投影只有持久 phase，`armed/disarmed` 是进程内状态，需额外 RPC `goals/get`（args `{agentId}`，返回 GoalView，含 `activation`）。`session/projections` 之后按 `projection.goalId != null` 调一次；失败仅警告（active 目标的切换按钮会保持 disabled，与参考一致）。
- `ChatUiState.goalActivation`；`selectSession`（changed）与新会话创建都清 null；投影加载时写入 `liveGoal?.activation`。
- `goalStripLabel(phase, activation)`：active+armed=进行中的目标，active+disarmed=待继续的目标，paused=已暂停的目标，blocked=受阻的目标；`complete` 不显示 GoalBar；phase 为 null 的样例态保持「待继续的目标」。
- `goalShowsResume`：active+armed 显示 暂停目标（新 `DshIcons.pauseOutlineRegular`，路径取自参考 pause-outline SVG：外圆 + 两条竖线），active+disarmed / paused / blocked 显示 恢复目标；`goalToggleEnabled` 在 pending 或 active 但 activation 未知时禁用。
- `DshApiClient.goalsPause`（`goals/pause`）、`goalGet` + `DshGoalView`/`parseGoalView`；`goalsEdit` 增可选 `maxGoalRounds`（`request.maxGoalRounds`，null 不传）。
- 防连点：ChatScreen 新增 `goalActionPending`，四个目标动作（edit/clear/resume/pause）入口检查并置位，协程 finally 复位；GoalBar 的图标与保存/清除按钮禁用减少误触。
- 编辑 dialog 新增「最大轮次」数字输入（过滤非数字、最多6位，正整数；留空=保持上限），校验失败红色提示并禁用保存；保存同时传 objective 与 maxGoalRounds。
- 真机（隔离的第二台模拟器 emulator-5556，AVD pocket，390×844，避免干扰另一会话正在用的 emulator-5554；参考 host 副本会话 session-2c6bc2d8…）：
  - 初始 goals/get ok phase=active activation=disarmed → UI「待继续的目标」+「恢复目标」。
  - 点恢复 → `goals/resume ok … rev=1` → goals/get phase=active activation=armed rounds=1/40 → UI「进行中的目标」+「暂停目标」。
  - 点暂停 → `goals/pause ok … rev=2` → goals/get phase=paused activation=disarmed → UI「已暂停的目标」+「恢复目标」；截图 `chat-v108-goal-paused.png`。
  - 编辑 dialog 最大轮次 40→45（同 objective）→ `goals/edit ok … rev=3 max=45` → goals/get rounds=1/45。
- 33 单测（+3：label 映射、toggle 映射/pending、切换会话清 activation）+ assembleDebug 通过。
- 限制：activation 只在每次 projections 加载时读一次，未订阅 `goal/activation-changed` 推送；resume 后参考 host 立刻进入 1/45 轮（观察到 roundsStarted 1→ 说明 armed 后确实自动续轮）；未做冲突 revision 的专门 UI 提示。
