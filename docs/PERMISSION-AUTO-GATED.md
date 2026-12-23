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
