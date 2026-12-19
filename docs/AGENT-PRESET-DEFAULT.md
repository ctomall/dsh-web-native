# Agent 预设「新任务默认」接真实数据（v0.120.0，第 123 轮）

## 之前

- 设置 → Agent 预设 tab 是纯静态：`AGENT_PRESETS` 5 张内置卡（standard / chat / ptc / minimal / cordis），
  `selectedPreset` 是 `remember { mutableStateOf("standard") }`，点击只在本地换高亮，不读也不写 Host。
- 参考实现（dsh-client-ui-agent-preset「settings-store.ts」）：**新任务默认**是设置字段
  `agent-preset-registry.selectedDefault`；`agentPresets/list` 返回 `{presets:[{id,order,isDefault}]}`。
  另有 `agentPresets/select(agentId, agentPreset)` 用于空白会话，已开始的会话会返回
  `agent-preset/locked: This session has already started`（CDP 实测），所以设置页只应改「新任务默认」。

## 实现

- `DshApiClient.agentPresetsList(): List<DshAgentPresetRow>` → `agentPresets/list`
  （`DshAgentPresetRow(id, order, isDefault)`，新增 data class）。
- `SettingsContent.kt`：`AgentPresetsTab(connection: DshConnection?)`（调用点 `2 -> AgentPresetsTab(connection)`）：
  - `LaunchedEffect(connection)` → `agentPresetsList()` → `presetIds = sortedBy(order).map(id)`；
    `selectedPreset = isDefault 的 id ?: 第一个`；log `DshSettings: agentPresets/list ok: standard|chat|ptc|minimal|cordis default=standard`；
    失败 `presetNotice = 读取 Agent 预设失败：…`。
  - `shownPresets`：有 roster 就按 roster 顺序用 `AGENT_PRESETS` 查本地 title/description（查不到用 id）；无 roster 仍用静态 5 卡（sample 态）。
  - 点卡片：若 connection 非空 → `settingsUpdate("agent-preset-registry", {"selectedDefault": id})` → log
    `settings/update ok: agent-preset-registry.selectedDefault=<id>` → 重新 `agentPresetsList()` 确认 isDefault → 高亮/「新任务默认」徽标跟着真实值；
    失败在页面顶部红字 `presetNotice`。connection 为空时仍本地切换。
  - `presetSaving` 防连点。

## 真机验证（emulator-5556，参考 host）

1. 侧栏 → 账号菜单 → 设置 → 点「Agent 预设」tab：log `agentPresets/list ok: standard|chat|ptc|minimal|cordis default=standard`；
   UI 显示 5 卡，标准模式旁有「新任务默认」徽标。
2. 点「聊天模式」：log `settings/update ok: agent-preset-registry.selectedDefault=chat`；
   刷新后「新任务默认」徽标移动到聊天模式；截图 `chat-v116-agent-preset-default.png`。
3. 点回「标准模式」：log `…selectedDefault=standard`；徽标回到标准模式；CDP 查 `agentPresets/list` → standard isDefault=true。
4. 42 单测 + assembleDebug 通过。

## 未做 / 限制

- 只改「新任务默认」；未接 `agentPresets/select`（仅对空白会话有效，已开始会话锁定）。
- 预设的 title/description 不来自 Host（list 只返回 id/order/isDefault），仍用本地 `AGENT_PRESETS` 文案。
- 「让 Agent 帮我创建预设模式」按钮 / 模式说明 / 如何使用 / 减号按钮仍占位。
