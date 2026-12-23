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
