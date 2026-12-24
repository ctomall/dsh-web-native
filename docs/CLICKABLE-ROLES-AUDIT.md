# Clickable role 源码审计守卫（v0.579.0，第 468/581 轮）

- 新增 `tools/clickable-roles-audit.mjs`：扫描 `app/src/main/java/dev/dsh/webnative/ui/**/*.kt` 每一行 `.clickable`（排除 import），读取该行后最多6行窗口，要求窗口含 `Role.`；否则只允许明确列出的8个非按钮表面。
- 当前输出：**CLICKABLE-ROLES total=166 withRole=158 intentional=8 / PASSED**（exit0）。允许的8处：
  - ChatScreen 两处弹层 scrim（含 `interactionSource = scrimInteraction`；其中一个是多行 `.clickable(`）；
  - SidebarDrawer 抽屉吞点击背景（`swallowInteraction`）；
  - SettingsContent 4个遮罩关闭（shortcutsDialogOpen / languageDialog / infoOpen / helpDialog=null）和1个无动作装饰 `.clickable {}`。
- 该脚本加入 `.github/workflows/release.yml` 的 tag 检查之后、JDK/Gradle 之前的 `Audit clickable role semantics` 步骤；若未来新增未加 role 的真实 clickable，PR/tag 构建会失败并打印 file:line。此次发布工作流实际运行该步骤成功。
- 仅工具/CI/文档，无 app 代码或 UI 行为变化；143单测、assembleDebug/lintDebug不变。未新增截图/单测。
- 限制：是轻量字符串审计，不解析 Compose AST；只看 `.clickable` 不会检查 `toggleable/selectable/combinedClickable` 或自定义 pointerInput；`Role.` 只证明有角色，不证明 role 类型合适/有 selected/checked/stateDescription，也不能替代 TalkBack；允许列表用文件名+相邻代码窗口判断，未来重构可能需同步。

## v0.580.0 第 469 轮：扩展到 selectable / toggleable / combinedClickable

- `tools/clickable-roles-audit.mjs` 的源码扫描 regex 扩展为 `.clickable|.selectable|.toggleable|.combinedClickable`（排除 import，仍看当前行+后最多6行窗口）；输出前缀改为 `ROLE-AUDIT`；说明注释同步。
- 新增覆盖的10个手势修饰符全部已有 Role：7个 selectable（Chat权限/模型/模式/工作区菜单与设置顶tab等带 `selected` + Role.Tab/RadioButton）、3个 toggleable（两个确认框检查 Role.Checkbox、设置开关 Role.Switch）；未发现新增违规。
- 实跑输出：`ROLE-AUDIT total=176 withRole=168 intentional=8`，8个允许项与上一轮完全相同（2个ChatScreen scrim、1 SidebarDrawer背景、4 Settings遮罩+1 no-op）；`ROLE-AUDIT PASSED` exit0。
- `.github/workflows/release.yml` 的 step 名改为 `Audit interactive role semantics`（仍执行同一脚本）；下一步 tag workflow 将实跑确认该名称。
- 纯工具/CI/文档；143单测、assembleDebug/lintDebug不变。未新增截图/单测。
- 限制：仍只字符串扫描，不解析 Compose AST，不覆盖 `pointerInput`（可能拖拽等不是按钮）；有 Role 不代表 role 合适或具备 checked/selected/stateDescription；未来若改用其它手势 API 或角色拆行，需扩展审计。

- v0.650.0 当前：终端搜索栏新增2个 Role.Button（标题放大镜「搜索终端/关闭终端搜索」、清空「清空终端搜索」），ROLE-AUDIT total=181 withRole=173 intentional=8 PASSED（exit0），8个 intentional 不变。

- v0.654.0 当前：终端搜索新增「上一处匹配」「下一处匹配」两个 Role.Button，ROLE-AUDIT total=183 withRole=175 intentional=8 PASSED（exit0），8个 intentional 不变。

- v0.656.0 当前：终端搜索新增「区分大小写：开/关」「正则表达式：开/关」两个 Role.Button，ROLE-AUDIT total=185 withRole=177 intentional=8 PASSED（exit0）。

