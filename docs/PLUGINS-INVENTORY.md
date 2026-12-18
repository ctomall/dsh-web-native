# 插件页 v1（v0.19.0）

- 参考：`docs/reference/screens/18-plugins-dark.png`（live `.tmp/.../plugins-now.png`）
- 实测：`docs/reference/measurements/plugins-metrics.json`（`probe-plugins.mjs`）
- 实现：`ui/plugins/PluginsContent.kt`；入口：侧栏「插件」→ `AppScreen.Plugins` / `openPlugins()`；返回键 → Chat（已验证）。
- 安卓截图：`docs/reference/android-screens/plugins-v1.png`
- 对照：`docs/reference/compare/plugins-v1-side.png` → **mean abs 9.97 / 7.9%**（参考左上有一个 hover tooltip）

## 布局（390×844，页面 section y48 h796）

- 顶部 Header 高 80，padding 横 20，`padding-top 28`：
  - h1「插件」x20 y76，20/28，weight500；
  - 副标题「安装、启用和配置插件」y108 13/20 labelSecondary + 4 gap + 20×20 info 按钮（question 图标 14，labelCaption）。
  - 右：刷新 32×32 @258,76（radius12，1px borderL3，refresh icon 18）；gap16；添加插件组 @306,76 64×32（背景 buttonPrimaryFill，左/右各 32：plus 16 / chevronDown 16，中间 0.5px 黑 14% 分隔）。
- 主内容：从 y160 开始 x20 宽350；内置/实验两组 vertical gap32。
- 内置插件配置（h3 14/22 500，y160；gap8 → list y190）：5 行，每行 **66 高**，gap2（总338）。行布局：icon 框 50×50（radius16、border 1 white16%）→ gap14 → 文字列（title 14/20 500 labelPrimary；4 gap；desc 13/18 labelTertiary，单行 ellipsis）→ 尾部：
  - 普通行尾部 spacer14（文字列宽272）；
  - 有开关的行（仅「自动电脑操作」）：gap36 + switch 36×20（文字列宽214）。
  - switch：radius999、padding2、knob 16；on bg #F9FAFB + knob #0F1115（在右）；off bg white16% + knob #CFD3D6（在左）。
- 实验性插件（section y560）：
  - 头部高28：h3「实验性插件」14/22 500 + 右侧「更多」14/22 labelSecondary + 4 gap + chevron 14（rotate -90）；「更多」有 8px 水平 padding、radius8。
  - gap8 → list y596：**6 行**、各行66、gap2。每行 title 后 8 gap 有「实验性」badge（高18，radius999，padding 横7，背景 accent 10%，字 10/10 500 accent），尾部都有 switch（默认 off，除内置「自动电脑操作」默认 on）。
  - 6 条文案与完整描述（语音输入 / 语音朗读 / 自定义插件索引 / 自动授权审查 / 变更请求与工作树 / 连接器）按 body text 全文录入；描述单行 ellipsis。
- 滚动容器底部 padding 48。

## 图标

- 内置：用 DshIcons line 版本近似（agentsOutline、searchOutline、sparkle、terminalOutline、cursorOutline）；原图是彩色/gradient 的自定义 SVG。
- 实验：material-icons-extended 近似（GraphicEq / VolumeUp / Apps / VerifiedUser / AccountTree / Extension）。
- 刷新 Icons.Outlined.Refresh；说明问号用 DshIcons.questionOutlineRegular。

## 交互 / 状态

- 开关只改本 composable 内 `switches: Set<String>` 的本地 state（默认只有自动电脑操作 on）；不落盘、不调后端。
- 刷新/添加插件/添加方式菜单/更多/行标题查看均为 clickable 空实现（占位）；未接 `pluginInventory/list` / 插件配置 API。
- 返回键从插件返回聊天（已用 uiautomator 确认 chat text）。

## 已知差异 / 下一步

- 图标是近似（彩色图标变单色 line），会贡献多数 pixel diff。
- 没有 sticky header（我们的 header 会随 scroll 走）；未做行 pressed/hover、分组 more 菜单、页面上下渐隐等。
- 插件具体配置详情页/市场/发现标签未做；需要接 `/api/pluginInventory/list` 等真数据。
- 未做 Android 多尺寸/明暗主题。
