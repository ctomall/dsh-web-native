# 聊天页交互控件补齐 Button 语义（v0.571.0，第 460/573 轮）

- `ChatScreen.kt` 中将 7 个 `.clickable(onClick = onClick)` 控件改为 `.clickable(role = Role.Button, onClick = onClick)`，涵盖：
  - HeroSelect（主界面选择触发）
  - HeaderAction（顶部图标动作）
  - PermissionTrigger（底部访问模式触发；其内部 DshIcon 已有 `访问模式，当前：…`）
  - ModelTrigger（模型触发）
  - SidebarOpener（打开侧栏）
  - MoreMenuRow（更多菜单行）
  - AccountMenuRow（账号菜单行）。
- ToolCallDetailCard 的「展开/收起」Text 的 `Modifier.clickable { expanded = !expanded }` 改为 `Modifier.clickable(role = Role.Button) { ... }`，使工具详情每张卡的折叠动作被读屏识别为按钮。
- 这些控件原本已有可点击节点与（多数）contentDescription，本轮只是补角色语义；未改变布局、坐标、点击行为或视觉。
- 验证：143单测、assembleDebug、lintDebug 通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**。uiautomator dump 确认访问模式/右侧边栏等内部 content-desc 的父节点 clickable=true（权限触发 bounds `[168,2196][299,2322]`，右侧边栏父节点 `[948,3][1074,129]`）；uiautomator 没有直接展示 Compose Role 的 class/role 字段，因此 Role.Button 本身只通过编译和 Compose 代码核对，未做 TalkBack 真机朗读验证。
- 限制：不是全 app 全量无障碍审计；其它页面仍可能有同类未加 role 的 clickable；没有用 AccessibilityScanner/TalkBack 检查 hint/stateDescription；只覆盖 ChatScreen 该 7 个 onClick 控件和工具详情展开/收起。
