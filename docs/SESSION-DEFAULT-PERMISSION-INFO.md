# 会话默认权限静态行说明 Dialog（v0.474.0，第 363/476 轮）

> 已被 v0.476.0 `DEFAULT-PERMISSION-SETTING.md` 取代：该行现在真正可编辑 `permission.defaultPreset`。本文件仅保留 v0.474 只读过渡的历史记录。

- 发现：设置→会话偏好「会话默认权限 / 选择新会话的默认权限模式 / 工作区内修改」的 `PreferenceRow` 没有 options/onOptionSelect，走 `SettingsDropdown(value,width)` 默认空 onClick；有下拉箭头但点击无反馈，且该值文档中已标明只是静态展示（未绑定 Host default permission）。
- 本轮不改写 Host 权限/不伪装可编辑，改为只读说明：
  - `PreferenceRow` 新增 `infoTitle` / `infoMessage` 可选参数；无 options 分支可 `remember infoOpen`，点击值打开 Dialog，标题「会话默认权限」，正文：
    「这一行目前是固定展示，尚未绑定 Host 的默认权限设置，不能在这个下拉框中修改。新建会话的实际权限请在聊天输入框旁的权限菜单选择。」
    「知道了」关闭；点击遮罩/返回也关闭。
  - 静态权限行传入上述 title/message；其它设置选项的 DropdownMenu 行为不变。
- 真机：安装含改动 debug→侧栏更多→设置→通用设置→dump 可见「会话偏好 @[42,1869][1038,1927]」「会话默认权限 @[84,1995][308,2053]」「工作区内修改 @[671,2022][895,2080]」→点值 @[780,2050]→dump标题/正文/「知道了 @[762,1340][868,1389]」；截图 `docs/reference/android-screens/settings-session-default-permission-info-1080.png`；点知道了关闭→重启回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 119单测、assembleDebug、lintDebug通过（纯 UI提示，无新增单测）；仍没有真正编辑会话默认权限/Host权限字段，新会话权限继续由聊天输入框旁权限菜单按会话选择。
