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

## v0.578.0 第 467 轮：ChatScreen 余下可点击操作全部补 Button 语义

- 再次审计 `ChatScreen.kt`：37 行非 import `.clickable` 中，原只有9行带 Role，28行未带。本轮对其中真实操作补齐 **Role.Button**：
  - 加载更早消息；附件菜单行（添加附件/@/指令）；主页打开右侧边栏；主输入框的 @ 插入；消息复制；发送按钮；附件按钮；待发送文件/图片的移除；Slash 指令选择、@ 文件候选、会话 mention 选择；
  - GoalAction、编辑目标 Dialog 的取消/保存、清除目标确认框取消/确认；
  - ConnectionDialog 的取消/登录提交；ProcessSummaryRow 展开详情与从该轮分支；ToolDetailsDialog 复制/关闭；Composer attach；WorkspaceMenu 添加工作区；AddWorkspaceDialog 取消/确认。
- 最终 **35/37 行带 Role.Button**；仅2处保留无按钮角色：
  - 主界面弹层菜单 scrim（`clickable(interactionSource = scrimInteraction, indication = null) { ui = ui.dismissMenus() }`）；
  - composer 弹层菜单 scrim（多行 `.clickable(interactionSource = scrimInteraction...`）。
  这两处是遮罩关闭/拦截点击，不是按钮。
- 仅补角色语义；未改布局、坐标、视觉、click/业务逻辑。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role；未 TalkBack/AccessibilityScanner；两个 scrim 无 role/关闭说明；某些开关/筛选仍是 Button 而非带 checked 状态的 Switch / 无 selected 的 Tab；本轮只覆盖 ChatScreen，不表示全 app 完整无障碍合规。
