# 自动化任务页（已开启 · 空状态）v1（v0.18.0）

- 参考：`docs/reference/screens/17-automation-dark.png`（live `.tmp/.../automation-now.png`）
- 实测：`docs/reference/measurements/automation-metrics.json`（`probe-automation.mjs`）
- 实现：`ui/automation/AutomationContent.kt`；入口：侧栏「自动化任务」→ `AppScreen.Automation` / `openAutomation()`；返回键回聊天页（修了 BackHandler.enabled 漏 Automation 的 bug）。
- 安卓截图：`docs/reference/android-screens/automation-v1.png`
- 对照：`docs/reference/compare/automation-v1-side.png` → **mean abs 6.95 / 5.3% 像素 >24**（参考图左上带一个 CDP hover 产生的「打开侧边栏」tooltip）

## 布局（390×844）

- 页面 section 从 y=48 开始（顶部 48 是 AppFrame 顶区）；宽 390、高 796，背景 #151517；滚动容器 content 宽 381（右 scrollbar gutter 9），padding 左右 20 / bottom48。
- 页面标题行：pageContent padding-top 28 → 标题行 y76..108。
  - h1「自动化任务」x20 y78，20/28 weight500。
  - 右侧「新建」组合按钮 x259 y76 102×32：主按钮 70×32（bg #F9FAFB = buttonPrimaryFill，文字 #0F1115，13/20，+ 16 icon，padding 0 12，radius 12 左），右侧 32×32 chevron-down 选择创建方式（radius 右侧 12）。
- 筛选 tabs（y132 高28；margin-bottom14）：`已开启 / 已暂停 / 已结束 / 全部`，14/22；每项 padding 横10、radius8，gap12；active bg white .08 文字 labelPrimary，非 active 文字 labelTertiary；宽度 62/62/62/48。
- 搜索框 [20,174,341,36]：1px 白16% 边、radius12、横 padding10、gap6；search icon16 + placeholder「搜索自动化任务」16/22 labelTertiary。输入可筛推荐列表。
- 列表区 y226 起，空状态（当前 已开启）：
  - container 宽341、padding 横20 竖48；110×110 的空状态插画（y274）、12 gap；「没有已开启的自动化任务」14/22.4 labelTertiary；8 gap；16 margin + 36 高「新建自动化任务」按钮（radius12、1px border、横 padding14、14/22）→ 底部 48 padding。结束 y≈526。
  - 插画为自绘 Canvas 近似（叠放灰卡片 + 列表线条 + 时钟圆环 + 小十字星 + 底部椭圆）；不是线上 SVG 原图。
- 推荐区：y534.4 起「推荐」13/20 weight500 labelTertiary、padding 横12、margin-bottom6 → list 560.4。
  - 8 个推荐项各 **341×114**，竖直 gap4，radius16、padding12，Row gap14：左 40×40 icon tile（radius12，bgLayer2，accent 图标）→ 右列宽263：
    - title 14/22 weight500 labelPrimary
    - +2 → description 13/20 labelSecondary（最多2行）
    - +6 → 行内 clock-14 + gap6 + schedule 13/20 labelTertiary
  - 文案依次：每日简报（工作日 9:00） / 每周回顾（周五 16:00） / Issue 扫描（工作日 10:00） / 插件兼容检查（每天 10:00） / 主题和论文追踪（每天 9:00） / 分支和 worktree 清理（周五 17:00） / 天气和出行（每天 7:30） / 一周运动计划（周日 20:00）；描述按实测全文。
  - 图标用 material-icons-extended 近似：WbSunny / DateRange / TrackChanges / Extension / MenuBook / AccountTree / Cloud / FitnessCenter。
- 左上角 28×28 @12,11 的共享 `SidebarOpener`（现在 internal 供 automation 复用）。

## 交互 / 状态

- 侧栏「自动化任务」→ 打开此页（`openAutomation()` 会关侧栏/菜单）；页面左上角仍可开侧栏。
- BackHandler：Automation → chat；enabled 已包含 Automation（修 bug）。
- tabs：点击切换 active（文字会换成对应「没有已暂停/已结束…」的空状态标题；这是合理推断，非实测原文）。
- 搜索：输入实时过滤推荐（例如 `issue` 只剩 Issue 扫描；uiautomator 验证）。
- 新建/推荐项点击目前空实现（尚无创建自动化任务/运行任务的 API 接入）。
- 未做：`/api/schedule/catalog` 的真任务列表/状态/运行；tab 切换对任务列表的筛选（无任务数据）；创建向导；动效。

## 本轮其他改动

- `AppScreen` 加 `Automation`；`ChatScreen` 根用 when(screen) 路由三屏；`openAutomation` / sidebar `onAutomationClick`；`SidebarDrawer` NavRow 支持 onClick。
- 新增单测 `automationOpensFromSidebarAndClosesOverlays`（总 **18** 条全过）。
- 工作流加上 Gradle cache（上一轮 v0.17.0 起）。

## 已知差异

- 插画为 Canvas 近似（形状/明暗略不同）；icons 是 material 近似；新按钮、推荐卡 hover/pressed、滚动条未还原。
- 参考图有 hover tooltip，会贡献部分 diff。
- 页面文案未知（tab空状态/搜索无结果等）按直觉填。
