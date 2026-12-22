# Full access 权限风险确认（v0.480.0，第 369/482 轮）

- 参考 `dsh-client-ui-permission-presets` README/locales：可见的 Full access 选择需要独立风险确认；此前本 App 的聊天输入框权限菜单直接选择，v0.476 新增的通用设置默认权限下拉也能一键设 `danger-full-access`，缺少确认。
- 新增共享 `ui/common/FullAccessConfirmDialog.kt`：
  - 标题「确认启用完全权限？」；正文复制参考中文内置提示「启用完全权限后，新会话将减少确认步骤，并且可以直接执行更多操作，包括敏感操作、文件修改或外部命令。仅建议在你信任后续任务时使用。」；
  - 未勾选「我已了解风险，并愿意继续」前按钮禁用（背景 bgLayer3/文字 labelTertiary），点击不关闭；点复选框可切换 ✓；「取消」/返回关闭不执行；勾选后红色「启用完全权限」才确认并关闭。
- 绑定两处入口：
  - 通用设置「会话默认权限」：选择 `danger-full-access` 且不是当前值时先弹确认，确认才走原 `changeOption`→`settings/update` 乐观更新；普通选项/取消不改。
  - 聊天输入框旁权限菜单 `PermissionMenu`：选择 `FullAccess` 且当前非 FullAccess 时先弹同一确认；确认才原 `onSelect`。当前已 FullAccess 再点不重复弹；其它模式直接。
- 真机（v0.479.0 临时构建）：
  - 设置→通用→默认权限下拉→选「完全权限」→弹 dialog dump 标题/正文/我已了解风险/取消与启用按钮；logcat 无 settings/update；
  - 未勾选直接点「启用完全权限」@[780,1422]→dialog 仍在；点勾选行→红色启用→log `settings/update ok: permission.defaultPreset=danger-full-access`，UI 显示「完全权限」；直接 Host `settings/describe` 读回 `{"defaultPreset":"danger-full-access"} revision=3`。
  - 再选回「工作区内修改」→log `settings/update ok: permission.defaultPreset=workspace-write`；重新点完全权限打开 dialog 截图 `docs/reference/android-screens/settings-full-access-risk-dialog-1080.png` 后取消、不写入；重启回 OK。
  - 聊天 OK 会话→点访问模式→点「完全权限」@[330,2155]→同样出现「确认启用完全权限？」dialog；点取消→重启后访问模式仍 `工作区内修改`（未确认不切换）。
  - `node tools\ui-smoke.mjs`→16 PASS行/exit0；121单测、assembleDebug、lintDebug通过（纯 UI 确认，无新增单测）。
- 限制：仅 Full access 确认；auto 实验模式本 App 未支持；确认后是否立即修改会话由原权限菜单逻辑决定（未新增 Host 权限协议）；未保存「本次不再提醒」。
## v0.485.0 第 374 轮：确认后实际切换 Host `danger-full-access` 端到端验证（docs-only）

- v0.480 真机验证了风险确认 UI 与设置默认权限写入，v0.482 接了聊天权限菜单到 `commands/execute`；本轮补验证两者组合：在 OK 会话（Host 当前 workspace-write）点权限菜单→完全权限→确认 Dialog 勾选风险→启用。
- 结果：
  - logcat `DshBackend: commands/execute ok: /permission danger-full-access session=session-57eb4fe0-4b00-49a2-97c4-68f220559daf`；
  - dump 访问模式 `当前：完全权限`，时间线新增 `已执行 /permission danger-full-access · preset danger-full-access @[142,1830][978,1893]`；截图 `docs/reference/android-screens/chat-full-access-mode-1080.png`；
  - 直接只读查询 Host `session/list`：OK `permissions.currentValue=danger-full-access`、`asOfSeq=219`（确认不是本地假状态）。
  - 再次从权限菜单选「工作区内修改」（无需风险确认）→ log `commands/execute ok: /permission workspace-write session=session-57eb4fe0-…`；dump 当前工作区内修改并出现新命令历史行；Host 读回 `permissions.currentValue=workspace-write`、`asOfSeq=225`，已恢复非高风险权限。
- `node tools\ui-smoke.mjs`→16 PASS行/exit0；123 单测、app 代码未改（docs-only，versionCode 486）。
## v0.497.0 第 386 轮：Full access 确认框的无障碍语义

- v0.480 的确认行只是普通 `clickable` 文本，uiautomator/屏幕阅读器只看到可点击，不知道是复选框；禁用按钮也只有文字变灰。本轮给 `FullAccessConfirmDialog` 加显式语义：
  - 风险确认行用 `Modifier.toggleable(value=acknowledged, role=Role.Checkbox)` 替换普通 clickable，暴露 checkable/checked 状态并支持点击切换；
  - 「取消」与「启用完全权限」用 `clickable(role=Role.Button)`；确认按钮仍用 enabled=acknowledged，未勾选时语义 enabled=false（不只是视觉灰）。
- 真机（装含改动 debug，light，OK workspace-write）设置→通用→默认权限下拉→完全权限打开 dialog，原始 uiautomator dump：
  - 未勾选：可点击节点 `[162,1241][918,1367]` 有 `checkable="true" checked="false" enabled="true"`；确认按钮 `[642,1360][918,1486]` `enabled="false"`；取消 `[491,1360][626,1486]` enabled=true。
  - 点风险行 `450,1300` 后：checkable 节点 `checked="true"`，确认按钮 `enabled="true"`；截图 `docs/reference/android-screens/settings-full-access-acknowledged-1080.png`。
  - 点取消 `558,1423`，未确认、不写 Host；重启回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；125 单测、assembleDebug、lintDebug通过（无新增 JVM 单测）。
- 限制：只补了该共享 dialog 的 checkbox/button 角色与 enabled/checked；未做 TalkBack 全流程朗读、焦点陷阱/初始焦点、其它 dialog/菜单的完整无障碍审计。
