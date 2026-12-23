# 自动化任务页补角色语义（v0.575.0，第 464/577 轮）

- `AutomationContent.kt` 全部 22 行非 import `.clickable`：
  - **1行 `Role.Tab`**：顶部筛选标签（`filterIndex = index`）；
  - **21行 `Role.Button`**：新建自动化、任务卡 / 推荐卡、暂停/恢复/运行/交付等任务操作与菜单、跳转会话、历史加载更多、关闭历史、新建/编辑的取消/保存、频率/时区/切回当前等表单按钮、历史/编辑/新建入口；
  - 新增 `import androidx.compose.ui.semantics.Role`（首次编译缺少 import，已补）。
- 仅修改语义，不改布局、坐标、视觉或点击/业务逻辑；没有给「频率/时区」等单选项额外做 RadioButton selected 状态（当前统一 Button）。
- 验证：143单测、assembleDebug、lintDebug通过；安装 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（automation 断言 `自动化任务`/`新建`/`已开启`/`已暂停` 通过）。未新增截图。
- 限制：uiautomator 不直接展示 Compose Role；未做 TalkBack/AccessibilityScanner 朗读；筛选仅 Role.Tab 无 selected；表单内选择项没有 specialized RadioButton；本轮只覆盖 AutomationContent，其它未覆盖文件另列。
