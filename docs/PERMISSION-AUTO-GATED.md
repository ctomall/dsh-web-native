# 权限预设改由 Host catalog 决定显示；auto 的支持已就位但仍由 Host 开关控制（v0.562.0，第 451/564 轮）

- 背景：v0.549 只读核对参考 Host `permissionPresets/catalog` 仅返回3内置项、无 auto，因此当时未硬加第四按钮。本轮把这层读出来真正接到 UI，未来 Host 启用 auto 时无需改 app 即可显示。
- `DshApiClient.permissionPresetValues()`：`POST /api/permissionPresets/catalog`，发送空 args；解析 `value.options[].value`，保持 Host 顺序。失败向上传播，调用侧 `runCatching` 只记录日志并保留已有菜单，不阻塞会话加载。
- ChatScreen：
  - `permissionChoices` 默认仍为内置三项，获取 catalog 后映射为 `PermissionMode` 列表并 distinct；成功日志 `permissionPresets/catalog ok: read-only,workspace-write,danger-full-access visible=ReadOnly,WorkspaceWrite,FullAccess`。
  - `PermissionMenu(modes = permissionChoices)` 只显示 Host 返回并认识的预设（未知值忽略）；不会再固定 `entries`。Host 只返回3时 UI 仍然3项（本轮真机截图）。
  - 新增 `PermissionMode.AutoReview("自动审查")`，wire `"auto"`；`permissionModeToWire`/`permissionModeFromWire` 映射；图标暂时复用 fullAccessMedium（现有 DshPermissionIcons 没有 auto 专用 glyph，参考有 PermissionIconAutoReview*，留作后续图标资产）。
  - `AutoReviewConfirmDialog`（`ui/common/AutoReviewConfirmDialog.kt`）：标题「确认启用自动审查（实验）？」、参考说明（无沙箱/每次原生工具调用和 PTC 内层调用前由同模型审查/可被拒绝/实验性/额外 token）、勾选「我已了解这些风险，并愿意继续」、确认「启用自动审查」；未勾选确认禁用，取消/点击外关闭。仅在菜单点 `AutoReview` 且当前不是 auto 时打开。
  - `PermissionMenu` 在 auto 行显示 EXP 小字（DshColors.accent）；当前项仍显示勾；选择后走既有 `onSelect`→乐观权限→Host `/permission auto`→projection 对账/失败回滚逻辑（该过程当前因 Host 不提供 auto 而不能真机跑通）。
- 单测：`ChatUiStateTest.mapsPermissionModesToHostCommandArgumentValues` 增加 auto 的 toWire/fromWire、四个已知 wire、未知 preset→null 断言（同一函数，测试函数总数仍141）；编译通过。
- 真机（当前参考 Host 只3项）：安装 debug→logcat `DshBackend:I` 实际出现上面 catalog ok 日志；点聊天底部访问模式打开权限菜单→dump 仅 `仅可查看 [258,1951][514,2004]`、`工作区内修改 [258,2040][477,2093]`、`完全权限 [258,2129][514,2182]`，无 `自动审查`/`EXP`。截图 `docs/reference/android-screens/permission-catalog-gated-three-1080.png`。
- 重启后 `node tools\\ui-smoke.mjs`→**16 PASS行/exit0**；141单测、assembleDebug/lintDebug通过。
- 限制：当前 Host/此配置不返回 auto，因此 auto 的菜单显示、EXP 行、风险确认框、`/permission auto` 成功、projection=auto 都未能真机触发验证；只有数据映射、菜单过滤的三项真机负向、编译与单测。专用 auto 图标/`EXP` 精确样式仍为近似。同步失败/目录变化后的刷新仅随会话列表刷新周期，不监听 permission-presets/catalog-changed。未知 preset 会被忽略；当前会话 projection 若为未知值会保留先前权限状态。

## v0.563.0 第 452 轮：移植 auto 专用图标 + 临时强制菜单的真机 UI/失败回滚验收

- `DshPermissionIcons.autoReviewMedium` 按参考 `PermissionIcon.tsx` 的 AutoReviewArtwork 逐路径移植（16×16，1.3 stroke）：
  - 盾形主路径 `M6.59624 2.14853C7.50155 ... 6.59624 2.14853Z`；
  - 字母 A/横线 `M5.75 10.15L8 4.95L10.25 10.15M6.5 8.5H9.5`（StrokeCap.Round、StrokeJoin.Round）；
  - `permissionIconFor(AutoReview)` 改用它，不再复用 fullAccessMedium。参考的 regular/trigger 双变体我们仍只用 medium trigger 一个（菜单行与 trigger 同用；参考 regular 的1px菜单变体未单独移植，是剩余近似）。
- 由于当前 Host catalog 只有3项，auto UI 不出现；为了验收已写好的 auto 分支，**只在测试机上临时把 `permissionChoices` 强制为 `PermissionMode.entries` 构建 debug**（强制改动未提交、未发布；验证后已还原 `permissionChoices = modes` 并重新编译安装最终 build）：
  - 菜单 dump 四项：`仅可查看`、`工作区内修改`、`完全权限`、`自动审查` + `EXP`；截图 `docs/reference/android-screens/permission-auto-menu-forced-debug-1080.png`。
  - 点 auto→Dialog dump 标题 `确认启用自动审查（实验）？`、完整参考风险说明、勾选文案、取消/启用自动审查；未勾选时点确认仍停留 Dialog（`dialog_still_after_disabled_confirm=True`）；勾选后出现 ✓，确认可点。截图 `permission-auto-confirm-unacked-forced-debug-1080.png`、`permission-auto-confirm-checked-forced-debug-1080.png`（均为强制 UI 的 debug 证据，不是 Host 真实提供 auto）。
  - 勾选确认→既有乐观/命令路径发出 `/permission auto`→Host 返回失败：logcat `commands/execute failed: /permission auto session=... unknown preset "auto" (available: read-only, workspace-write, danger-full-access)`；随后 dump `访问模式，当前：工作区内修改`，确认失败回滚未留下 auto。
- 还原强制改动后：141单测、assembleDebug/lintDebug通过；安装最终 build，ui-smoke 第一次出现 settings/automation 两项瞬时时序失败，立即重跑→**16 PASS行/exit0**。最终真实代码仍按 Host catalog 过滤（三项目前）。
- 限制：参考 regular 1px auto 图标未单独移植；forced-debug 截图只证明 UI/失败回滚，不等于 Host 支持 auto；Host 接受 `/permission auto` 的成功切换/projection=auto/实际自动审查行为仍未验收；catalog-changed 监听、未知项策略同前。

## v0.564.0 第 453 轮：只读核对参考 Host 配置，确认缺 auto 是 Host 配置未提供而非 app 漏显

- 读取隔离参考 Host profile 的 `cordis.patch.yml`（不含凭据，只读）：插件 `@deepseek-ai/dsh-permission-presets` 的 `config.presets` 实际只配置了：
  - `read-only`: sandbox `read-only`, approval `ask`
  - `workspace-write`: sandbox `workspace-write`, approval `ask`
  - `danger-full-access`: sandbox `danger-full-access`, approval `never`
  - `defaultPreset: workspace-write`
- 与 v0.549 RPC catalog 只返回这3项、v0.562 日志 visible3 对应；配置里没有 auto preset，所以 app 不显示 auto/EXP 是预期的 Host-gated 行为，不是菜单过滤误杀。app 的 Dynamic catalog 后续若 Host 配置新增 auto 且 catalog 返回，会自动显示。
- 未修改参考 Host 配置（未尝试猜 approval/autoReview 字段来强行打开 auto）；未读 `.credentials.yaml`。无 app 代码变更；141单测/assembleDebug/lintDebug仍通过。
- 限制：这是隔离参考 Host 的 profile patch；别的 Host 可能用 bundle 默认/别的实验配置提供 auto；不证明 auto preset 的 schema 应如何书写，也不验证启用后的端到端成功路径。

## v0.565.0 第 454 轮：启用随附但默认关闭的实验 bundle 后，auto 真机端到端成功验收（随后已恢复 Host 基线）

- 从已安装 DSH 的只读 asar 清单/README 确认：实验层 `@deepseek-ai/dsh-experimental-auto-review` 已随 DSH 分发但默认关闭；其 `cordis.patch.yml` 是在 profile 插入 id `auto-review` 的这个 bundle。README 明确「在 Web 侧栏插件页开启…默认 Web 保持三种权限模式」，并说明 Auto 才由该层贡献，之前 `cordis.patch.yml` 只配三个普通 preset 不是漏 app UI。
- **只在隔离参考 Host 上用 App 自己的插件页临时开启**：进入插件 → 插件包列表展开显示更多 → 找到 `@deepseek-ai/dsh-experimental-auto-review`（未启用·可选）→ 点右侧动作；页面随后显示该 bundle `已启用 · 可选`，顶部 `插件包 29 项 · 已启用 3 · 已安装 0`。未编辑 Host 文件、未运行额外 CLI。
- 重启 App 后 `DshBackend:I`：
  `permissionPresets/catalog ok: read-only,workspace-write,danger-full-access,auto visible=ReadOnly,WorkspaceWrite,FullAccess,AutoReview`
  → 打开真实聊天底部权限菜单 dump：`仅可查看`、`工作区内修改`、`完全权限`、`自动审查` + `EXP`（坐标/文本同 forced 证据）；截图 `docs/reference/android-screens/permission-auto-real-menu-1080.png`。
- 点真实自动审查 → Dialog（完整参考文案）截图 `permission-auto-real-confirm-1080.png`；勾选风险框→点启用→约5s 后：
  - logcat `commands/execute ok: /permission auto kind=success text=preset auto session=session-57eb4fe0...`
  - logcat `permission projection after command: AutoReview`
  - UI 的 content-desc `访问模式，当前：自动审查`。
  截图 `permission-auto-real-enabled-1080.png`；再打开菜单截图 `permission-auto-real-selected-1080.png`。
- 菜单点回「工作区内修改」→ logcat `commands/execute ok: /permission workspace-write kind=success text=preset workspace-write` + `permission projection after command: WorkspaceWrite` → dump `访问模式，当前：工作区内修改`。先切回再禁插件，避免插件卸载把存活 Auto Session 迁移到 Full access。
- 再从 App 插件页点该 bundle 动作禁用：页面 snackbar `已禁用插件包 @deepseek-ai/dsh-experimental-auto-review（applied）`；顶部 `插件包 29 项 · 已启用 2 · 已安装 0`，该项 `未启用 · 可选`。重启 App 后日志回到 `permissionPresets/catalog ok: read-only,workspace-write,danger-full-access visible=ReadOnly,WorkspaceWrite,FullAccess`，projection 仍 workspace-write；`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**。
- 本轮无 app 代码改动（v0.564 docs baseline），141单测/assembleDebug/lintDebug仍通过；新增4张 real 截图；Host 实验 bundle 已恢复未启用，原会话权限恢复 workspace-write，无 auto 存活 Session。
- 仍未验证：真正让 auto 审查一次原生/PTC 工具调用的 allow/deny/审批行为与 token 消耗（本轮只切换模式/读回 projection，未在 auto 下执行工具）；卸载/重载时 Auto→FullAccess 迁移行为未主动触发（已先切回）；自动审查专用 regular(1px)图标未移植。

## v0.566.0 第 455 轮：打开权限菜单时刷新 Host catalog——插件页启停 auto 无需重启 app

- 之前 `permissionChoices` 只在会话列表加载时读取一次；在 App 插件页启用/禁用 experimental-auto-review 后需重启 App 才反映到权限菜单。本轮在 ChatScreen 增加 `LaunchedEffect(ui.permissionMenuOpen, connection)`：
  - 仅当 `permissionMenuOpen == true` 且 connection 非空时调用 `DshApiClient.permissionPresetValues()`；
  - 成功时映射已知模式并 distinct，非空则更新 `permissionChoices`；失败只记录日志保留旧菜单，不阻塞打开；
  - 起始/重启的会话列表加载仍原有读取一次；打开时刷新只是补充，避免监听 catalog-changed 的常驻连接和频繁请求。
- 真机（App 本身不重启，Host 保持运行）：
  1. 重启新 build 后初始日志仍 `catalog ok: read-only,workspace-write,danger-full-access visible=...3`；
  2. 插件页点 `dsh-experimental-auto-review`（未启用·可选）→`插件包 29 项 · 已启用 3`；按系统返回键回聊天（未重启进程），打开权限菜单→日志 `permissionPresets/catalog refresh on open: read-only,workspace-write,danger-full-access,auto visible=ReadOnly,WorkspaceWrite,FullAccess,AutoReview`，dump 真实显示 `自动审查`+`EXP` 共4项；
  3. 再进插件页点同一 action→snackbar `已禁用插件包 ...（applied）`、`已启用 2`；返回聊天（仍未重启进程）打开菜单→日志 `refresh on open: read-only,workspace-write,danger-full-access visible=ReadOnly,WorkspaceWrite,FullAccess`，dump 仅3项、无 auto/EXP（坐标因界面状态为仅可查看 y1951/工作区 y2040/完全 y2129）。
  4. 恢复后重启 App、`node tools\\ui-smoke.mjs`→16 PASS行/exit0；Host catalog 回3项、projection仍workspace-write，bundle enabled2。
- 141单测、assembleDebug/lintDebug通过；本轮只改 ChatScreen 刷新逻辑，无新增截图（真实 auto 菜单截图沿用 v0.565 的 permission-auto-real-*）。
- 限制：只在下一次打开权限菜单时刷新，菜单已打开时插件变化不会即时更新；没有常驻监听 catalog-changed；失败保留旧列表；不在 auto 下触发工具审查/allow-deny/token 验证。

## v0.567.0 第 456 轮：权限菜单图标改回参考 regular(1px)，trigger 保持 medium(1.3px)

- 核对参考 `PermissionSelect.tsx`：菜单项用 `PermissionIcon*Regular`，trigger 用 `PermissionIcon*Medium`；之前原生菜单复用 trigger 的1.3px图标，是近似。
- `DshPermissionIcons` 新增四个 regular 变体（与参考同路径、strokeWidth=1，字面值由参考 `ICON_REGULAR_STROKE=1` 确认）：`readOnlyRegular`、`workspaceWriteRegular`、`fullAccessRegular`、`autoReviewRegular`；medium 四个保留1.3，trigger 继续 medium。
- `ChatScreen.permissionIconFor(mode, regular: Boolean = false)` 按 `regular` 选1px/1.3px；PermissionTrigger 不传(medium不变)，PermissionMenu 行改传 `regular=true`。所有四种模式（包含 auto）都有 regular 变体，路径与参考 AutoReviewArtwork 相同，只是描边减细。
- 真机（Host auto bundle 已禁用回到3项）安装 build→重启→点底部访问模式→dump `仅可查看 [258,1951][514,2004]`、`工作区内修改 [258,2040][477,2093]`、`完全权限 [258,2129][514,2182]`；read_image 查看截图确认三行菜单的盾/勾/笔形图标正常绘制：`docs/reference/android-screens/permission-menu-regular-icons-1080.png`。截图里仍可见之前 auto 测试在对话时间线留下的 Host 失败/成功记录，是历史会话内容，非当前 projection。
- 重启后 `node tools\\ui-smoke.mjs`→16 PASS行/exit0；141单测、assembleDebug/lintDebug通过。无新增单测。
- 限制：auto regular 与 auto medium 图标只编译通过；本轮 Host auto bundle 禁用，未再次真机显示 auto 行；之前 v0.565 real auto 截图是旧 medium 菜单图标，后续若再启用 auto 会使用 regular。描边按参考路径，但原生 Compose 与网页 SVG 渲染抗锯齿可能略有差别。

## v0.570.0 第 459 轮：修复 enum 扩展后默认菜单误含 auto 的回退漏洞

- 发现：v0.562 添加 `PermissionMode.AutoReview` 后 `permissionChoices` 初值仍是 `PermissionMode.entries.toList()`，于是首次加载完成前 / catalog 读取失败的 fallback 会含 AutoReview，尽管 Host 未提供 auto。正常真机加载后 catalog 更新为3项掩盖了该窗口。
- 修复：`ChatUiState.kt` 新增 `defaultPermissionModes = listOf(ReadOnly, WorkspaceWrite, FullAccess)`（明确三内置项）；ChatScreen 的 `permissionChoices` 初始值改为它。只有 Host catalog 成功返回并含 auto 才映射加入 AutoReview；失败保留三内置项，不再信任 `enum entries`。
- 单测：在 `mapsPermissionModesToHostCommandArgumentValues` 中增加 `defaultPermissionModes == 三内置项` 断言（测试函数总数仍143）；编译通过。
- 真机回归：安装新 build→重启→`node tools/ui-smoke.mjs`→16 PASS行/exit0；当前 Host auto bundle 禁用，catalog 仍3项，projection workspace-write。未故意延迟/破坏 catalog 来抓开菜单窗口（该窗口由代码初值+单测覆盖）。
- 限制：加载期间菜单仍先显示明确的三内置项、随后 catalog 返回才可能增加 auto；若 Host 默认包含 auto，菜单会在 fetch 完成后出现，而非初始即时显示。catalog 失败时只降级三内置项，不含 auto。
