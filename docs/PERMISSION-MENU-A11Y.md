# 聊天权限菜单的单选语义（v0.502.0，第 391/504 轮）

- v0.497 只给 Full access 确认框补了 checkbox/button 语义；聊天输入框的权限菜单三行仍是普通 clickable，屏幕阅读器不知道当前选中的是哪一项。本轮给权限行加单选语义：
  - `ChatScreen` 的 `PermissionMenu` Row 从 `.clickable { ... }` 改为 `.selectable(selected = mode == current, role = Role.RadioButton) { ... }`；保留原 FullAccess 风险确认分支和其它模式直接 onSelect。
  - 导入 foundation.selection.selectable / ui.semantics.Role（不新增行为/文案/布局）。
- 真机（含改动 debug，OK 当前 workspace-write，light）点输入框旁权限按钮→uiautomator dump 可点击节点：
  - `仅可查看` `[179,1915][535,2004]` `checkable=true checked=false enabled=true`
  - `工作区内修改` `[179,2004][535,2093]` `checkable=true checked=true enabled=true`
  - `完全权限` `[179,2093][535,2219]` `checkable=true checked=false enabled=true`
  Compose 的 RadioButton 语义在 uiautomator 里体现为 checkable/checked（selected=false 但选中项 checked=true），当前模式正确标记。截图 `docs/reference/android-screens/chat-permission-radio-semantics-1080.png`。
- 重启后 OK/工作区内修改不变；`node tools\ui-smoke.mjs`→16 PASS行/exit0；126 单测、assembleDebug、lintDebug通过。
- 限制：只改用单选语义；未做 TalkBack 朗读顺序/焦点恢复/其它菜单（模型菜单/设置下拉/预设等）的完整无障碍审计；uiautomator 对 RadioButton 显示 checked 而不是 selected，不能当作原生 RadioGroup 焦点管理。
