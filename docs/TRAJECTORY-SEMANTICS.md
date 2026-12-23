# 轨迹页 clickable 补 Button 语义（v0.577.0，第 466/579 轮）

- `TrajectoryContent.kt` 全部 4 行非 import `.clickable` 改为 `Role.Button`（新增 `import androidx.compose.ui.semantics.Role`）：
  - 「只看工具」筛选开关（`toolsOnly = !toolsOnly`；当前按 Button 标注，未做 Switch）；
  - 轨迹行点击回调 `onClick`；
  - detail 的复制按钮（`clipboard.setText(AnnotatedString(entry.detail))`）；
  - detail 弹层「关闭」按钮 `onDismiss`。
- 仅修改角色语义，不改布局、坐标、视觉、点击逻辑。`toolsOnly` 未新增 checked/stateDescription。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（轨迹工具详情/摘要等断言通过）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role；未 TalkBack/AccessibilityScanner；筛选按钮没有 checked/state 语义，也不是 RadioButton；尚未覆盖其它 ChatScreen 剩余 clickable。
