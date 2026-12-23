# Clickable role 源码审计守卫（v0.579.0，第 468/581 轮）

- 新增 `tools/clickable-roles-audit.mjs`：扫描 `app/src/main/java/dev/dsh/webnative/ui/**/*.kt` 每一行 `.clickable`（排除 import），读取该行后最多6行窗口，要求窗口含 `Role.`；否则只允许明确列出的8个非按钮表面。
- 当前输出：**CLICKABLE-ROLES total=166 withRole=158 intentional=8 / PASSED**（exit0）。允许的8处：
  - ChatScreen 两处弹层 scrim（含 `interactionSource = scrimInteraction`；其中一个是多行 `.clickable(`）；
  - SidebarDrawer 抽屉吞点击背景（`swallowInteraction`）；
  - SettingsContent 4个遮罩关闭（shortcutsDialogOpen / languageDialog / infoOpen / helpDialog=null）和1个无动作装饰 `.clickable {}`。
- 该脚本加入 `.github/workflows/release.yml` 的 tag 检查之后、JDK/Gradle 之前的 `Audit clickable role semantics` 步骤；若未来新增未加 role 的真实 clickable，PR/tag 构建会失败并打印 file:line。此次发布工作流实际运行该步骤成功。
- 仅工具/CI/文档，无 app 代码或 UI 行为变化；143单测、assembleDebug/lintDebug不变。未新增截图/单测。
- 限制：是轻量字符串审计，不解析 Compose AST；只看 `.clickable` 不会检查 `toggleable/selectable/combinedClickable` 或自定义 pointerInput；`Role.` 只证明有角色，不证明 role 类型合适/有 selected/checked/stateDescription，也不能替代 TalkBack；允许列表用文件名+相邻代码窗口判断，未来重构可能需同步。
