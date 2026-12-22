# 会话页顶部 Tab 选中语义（v0.520.0，第 409/522 轮）

- `ChatScreen.ChatTab`（对话/轨迹）此前是普通 clickable；选中状态只靠 accent 文字与下划线，屏幕阅读器不知道当前 tab。本轮：
  - `ChatTab` Box `.clickable(onClick=onClick)` → `.selectable(selected=active, role=Role.Tab, onClick=onClick)`；
  - `active` 由 selectedView==0/1 决定，与颜色/下划线保持一致；不改点击回调。
- 真机（含改动 debug，OK 会话）：初始 uiautomator dump `selected=true` 节点 `[24,88][150,200]` 子文本 `对话`；点 `230,160` 切轨迹 → `selected=true [177,88][303,214]` 子文本 `轨迹`；再点 `85,160` 回对话，截图 `docs/reference/android-screens/chat-top-tab-selected-semantics-1080.png`。
- 重启回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0（原 trajectory 测试仍通过）；127 单测、assembleDebug、lintDebug通过。
- 限制：Compose Tab 的 selected 语义在 uiautomator 中 selected=true；未做 TalkBack 按键 Tab 导航；“更多会话视图”省略号入口仍是 Box（无 Role），未审计其菜单项；仅对话/轨迹两个 ChatTab。
