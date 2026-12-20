# 验收：系统深色主题 3 屏走查（v0.170.0，第 173 轮）

## 目的

- `accept-screens` 三批小屏/字号之外还缺 dark theme 组合。本轮不写功能，只做系统深色走查并留截图证据。

## 方法

1. emulator-5556 默认 1080×2400@420dpi、font_scale 1.0；已安装当前 HEAD（v0.169.0）的 debug APK（TIFF 尝试已回滚，未提交）。
2. `adb shell cmd uimode night yes` → `am force-stop` + `am start -W …MainActivity`；`cmd uimode night` 输出 `Night mode: yes`。
   Host `ui-theme.preference` 为 system（Theme.kt：dark = isSystemInDarkTheme()）。
3. 截图：
   - `dark/01-chat.png`：chat 会话（OK / model changed / 图片回答，深色 bgBase #151517、bubble #2C2C2E、浅色 label 文本、
     行内代码深灰底、composer 深灰气泡、发送按钮 accent 蓝）。
   - `dark/02-sidebar.png`：点左上栏（69,66）打开侧栏抽屉（深色抽屉 + 插件/自动化任务/会话列表；dump 有插件/自动化条目）。
   - `dark/03-plugins.png`：从侧栏点「插件」→ 深色插件页（标题 插件/安装、启用和配置插件；本机插件 239 项 · 已启用 208 · 未启用 31；
     插件包 29 项 · 已启用 2 · 已安装 0；真实条目与开关仍可读）。
4. 走查后 `cmd uimode night no` 恢复系统浅色（输出 `Night mode: no`），未留 dark 设置。

## 结果

- 3 屏均能切到 dark palette：无白块/崩（聊天正文、气泡、输入框、侧栏抽屉、插件页真实数据、开关可见），没有改代码。
- 截图保存在 `docs/reference/android-screens/dark/`。
- 44 条单测仍通过（本轮未动代码）。

## 仍未覆盖 / 限制

- 只看了 3 屏（chat / sidebar / plugins）；settings、automation、右栏文件/终端、dialogs、键盘、错误态、loading、
  360×640+1.3 组合下的 dark 未逐一走查。
- 是截图目视 + dump 的定性验收，不做像素/diff 数值比较；没有录屏。
- 系统 night 切换时 host 的 ui-theme.preference 仍是 system；没测 settings 里「深色」preference 与 system dark 的组合。

## 第 181 轮补测（v0.178.0，再 3 屏）

- `cmd uimode night yes` → 重启 → 侧栏点 自动化任务（200,450）→ `dark/04-automation.png`：自动化标题/新建/已开启/已暂停/已结束/全部 tabs 深色正常。
- 重启 → 右栏（1011,66）→ `dark/05-right-sidebar.png`：开始页 工作区文件/新建终端/继续已有终端（2）/
  `全部 2 / 运行中 1 / 已结束 1` chips / exited 9a9e50e5 退出码 9009 + running e432167d 两张卡/更多工具；深色。
- 点 工作区文件（500,930）→ `dark/06-files.png`：深色文件列表正常显示。
- `cmd uimode night no` 恢复（Night mode: no）。
- 仍缺：settings、terminal 深色正文/键条、dialogs、键盘、错误态、小屏+1.3 的 dark；仍是目视验收，无像素 diff/录屏。

## 第 184 轮补测（v0.181.0，再 2 屏：terminal / settings）

- `cmd uimode night yes` → 重启 → 右栏 attach running e432167d → `dark/07-terminal.png`：terminal 标题/关闭/新建标签、
  深色终端正文（cmd.exe 输出，含 ^K^N 残留）、键条/输入区深色都正常；dump 首行 `终端 @[100,26][210,75]`，
  正文 `Microsoft Windows [版本 10.0.26300.10251]…`。
- 重启 → 左栏（69,66）→ 最底「更多」（145,2332）展开菜单出现 `设置 @[64,1980][139,2033]` → 点 110,2000 →
  `dark/08-settings.png`：设置标题/打开配置文件/关闭、通用设置/模型/Agent 预设 tabs、语言「中文」dropdown、
  外观三选（浅色/深色/跟随系统，深色选项文案与卡片可读）、字号大小 14 px、会话偏好（会话默认权限/工作步骤展示）等均为深色。
- `cmd uimode night no` 恢复（Night mode: no）。
- 至此系统 dark 已走查 8 屏：chat/sidebar/plugins/automation/right-sidebar/files/terminal/settings。
  仍缺：dialogs、键盘、错误态、小屏+1.3 的 dark；仍为目视定性验收，无像素 diff / 录屏。

## 第 185 轮补测（v0.182.0，再 2 屏：dialog / 键盘）

- `cmd uimode night yes` → 重启 → `轨迹`（230,160）→ 点工具调用 (60,685) 打开 dialog →
  `dark/09-trajectory-detail.png`：深色面板（bgLayer1）、标题 工具调用详情 + 「读取」badge @[488,690][537,724]、
  复制/关闭、工具: read、Call ID、参数 JSON、结果 全为深色可读。
- 关闭 dialog（865,707）→ 点 对话（85,160）→ 点 composer（400,2130）弹出键盘 →
  `dark/10-chat-keyboard.png`：深色聊天 + 深色 Gboard（qwerty、拼音空格、发送键），composer 上移到键盘上方，占位仍正常；
  scroll 到最后一条消息，输入框未遮挡。
- `cmd uimode night no` 恢复（Night mode: no）。
- 累计 dark 10 屏：chat/sidebar/plugins/automation/right-sidebar/files/terminal/settings/trajectory-detail/chat-keyboard。
  仍缺：错误态、小屏+1.3 的 dark；仍为目视定性验收，无像素 diff / 录屏。

## 第 189 轮补测（v0.186.0）：1.3 字号 + dark 组合 2 屏

- `settings put system font_scale 1.3` + `cmd uimode night yes` → 重启 →
  `dark/11-chat-1.3.png`：聊天文字放大（用户气泡、`已搜索代码，已读取文件等 2 项 ›`、已完成 14秒、
  `已读取 upload-probe.txt，全文如下：` + hello attachment 代码块），composer 占位被截成 `发消息或创建任务，/ 调用指令，@ 文件…`，
  底部 10 轮 12 步/221.2K tok 也随字号放大；文字未截断重叠。
- 点 (69,66) → `dark/12-sidebar-1.3.png`：侧栏 1.3 字号深色：商标、新会话、插件/自动化任务/更多、工作区列表、
  当前 OK 高亮、多会话标题、底部更多均可读；侧栏过宽标题自动 ellipsis。
- 恢复 `settings put system font_scale 1.0` + `cmd uimode night no` → 重启 → 读到 `1.0` / `Night mode: no`。
- 只补了 chat/sidebar 的 1.3+dark 组合；dialogs、右栏、terminal、plugins 等的 1.3+dark 仍未测；
  小屏（360×640dp）+dark 组合仍未测。

## 第 198 轮补测（v0.195.0）：360×640dp 小屏 + dark 2 屏

- `wm size 720x1280` + `wm density 320`（360×640dp）+ `cmd uimode night yes` → 重启 →
  `dark/13-chat-small-360x640.png`（720×1280 PNG）：OK 标题/对话轨迹 tabs、用户气泡 `read upload－probe。`、
  `已搜索代码，已读取文件等 2 项 ›`、`已完成，用时 14秒`、`已读取 upload-probe.txt，全文如下：` + hello attachment 代码块；
  composer 占位截断为 `发消息或创建任务，/ 调用指令，@ 文件或…`，底部 10 轮 12 步/221.2K tok 仍在；文字无重叠，深色正常。
- 小屏 tap (46,48)（缩放后的侧栏 opener）→ `dark/14-sidebar-small-360x640.png`：deepseek/HARNESS 商标、收起侧边栏 desc、
  新会话、插件/自动化任务等；截图从 dump 看第一屏是插件入口等已展开；可读、深色。
- 恢复：`wm size reset` → 1080x2400，`wm density reset` → 420，`cmd uimode night no`；重启 app 后读回 `Night mode: no`。
- 只补了 chat/sidebar 的小屏+dark；plugins/settings/automation/right-sidebar/files/terminal/dialog/keyboard 的小屏+dark 仍未测；
  小屏 1.3+dark 仍未测。

## 第 199 轮补测（v0.196.0）：小屏 + dark 再 1 屏 plugins

- 再次 wm 720x1280 + density 320 + night yes → 重启 → tap (46,48) 开侧栏 → tap 插件 (110,275) → 等 1.5s →
  `dark/15-plugins-small-360x640.png`（720×1280）：插件标题/副标题「安装、启用和配置插件」、刷新/添加/选择添加方式按钮
  （desc 分别 @[469,166]、[567,168]、[632,168]）、搜索框占位「搜索插件 / 插件包」、「本机插件 239 项 · 已启用 208 · 未启用 31」、
  「插件包 29 项 · 已启用 2 · 已安装 0」、多行 bundle 卡（@deepseek-ai/dsh-base 已启用、dsh-web-app、dsh-acp-app 未启用、
  experimental…未启用·可选、dsh-headless 未启用、底部 dsh-sdk-app 部分可见）及开关、描述 ellipsis 均深色可读。
- 恢复：wm size reset→1080x2400、wm density reset→420、night no、重启 app；输出确认 1080x2400/420/Night mode: no。
- 仍只有 chat/sidebar/plugins 的小屏+dark；settings/automation/right-sidebar/files/terminal/dialog/keyboard 小屏 dark 与小屏 1.3+dark 未测。

## 第 200 轮补测（v0.197.0）：小屏 + dark 再 2 屏 automation / settings

- wm 720x1280 + density 320 + night yes → 重启 → tap (46,48) → tap 自动化任务 (140,343) → 等 1s →
  `dark/16-automation-small-360x640.png`：自动化任务标题 @[40,155]、新建 @[520,164]、选择创建方式 desc、
  已开启 @[60,270]、已暂停 @[211,270] 等小屏深色可读。
- 重启 → 侧栏 (46,48) → 更多 (111,1225) → 菜单 设置 @[48,960][106,1000] → 点 (77,980) → 等 1s →
  `dark/17-settings-small-360x640.png`：设置 @[32,44][98,92]、打开配置文件 @[446,50][596,86]、关闭 desc、
  通用设置 @[106,138][222,182]、模型 @[359,138][417,182] 等小屏深色可读。
- 恢复 wm size reset→1080x2400、wm density reset→420、night no、重启 app；输出确认 1080x2400/420/Night mode: no。
- 小屏 dark 已 5 屏（chat/sidebar/plugins/automation/settings）；right-sidebar/files/terminal/dialog/keyboard 小屏 dark 与小屏 1.3+dark 仍未测。

## 第 201 轮补测（v0.198.0）：小屏 + dark 再 3 屏 right-sidebar / files / terminal

- wm 720x1280 + density 320 + night yes → 重启 → tap 右栏打开 (668,50) → 等 1.2s →
  `dark/18-right-sidebar-small-360x640.png`：开始 @[62,20]（退出全屏/收起右栏 desc 可见）、
  工作区文件 @[156,689][301,729]、新建终端 @[156,853][272,893]、继续已有终端（2）@[56,986][664,1022]、
  exited 9a9e50e5 退出码 9009、cmd.exe 行等深色可读。
- tap 工作区文件卡 (300,710) → 等 1.3s → `dark/19-files-small-360x640.png`：文件 @[78,20]、关闭文件标签/新建标签页 desc、
  workspace 路径行、刷新/搜索文件 desc、条目列表均深色。第一次误点 (333,620) 没切换（仍同一张图），后改 300,710 生效。
- 重启 → 右栏 (668,50) → running e432167d 卡 (300,1240) → 等 1.4s → `dark/20-terminal-small-360x640.png`：
  终端 @[76,20]、关闭终端标签/新建标签页 desc、cmd.exe Microsoft Windows 正文、键条 Ctrl @[40,1134]、Esc @[134,1134] 深色可读。
- 恢复 wm size reset→1080x2400、wm density reset→420、night no、重启；输出确认 1080x2400/420/Night mode: no。
- 小屏 dark 已 8 屏（chat/sidebar/plugins/automation/settings/right-sidebar/files/terminal）；
  dialog/keyboard 小屏 dark 与小屏 1.3+dark 仍未测。

## 第 202 轮补测（v0.199.0）：小屏 + dark 再 2 屏 tool-details dialog / keyboard

- wm 720x1280 + density 320 + night yes → 重启 → dump `已搜索代码，已读取文件等 @[108,616][581,664]` / `2 项 › @[581,622][642,658]`；
  tap (350,640) 打开 dialog → `dark/21-tool-details-small-360x640.png`：dump `工具调用详情 @[68,208][266,256]`、
  `复制 CLICK @[487,184][565,276]`、`关闭 CLICK @[565,184][661,280]`、`搜索 @[168,301][206,327]`、`读取 @[168,701][206,727]`。
- keyevent 4 关 dialog → tap composer (300,1060) → 键盘弹出（EditText 从 [60,1015][658,1111] 上移到 [60,465][658,561]）→
  `dark/22-chat-keyboard-small-360x640.png`：深色聊天 + 小屏 Gboard 键盘，composer 上移未遮挡。
- 恢复 wm size reset→1080x2400、wm density reset→420、night no、重启；输出确认 1080x2400/420/Night mode: no。
- 小屏 dark 已 10 屏（chat/sidebar/plugins/automation/settings/right-sidebar/files/terminal/tool-details-dialog/chat-keyboard）；
  小屏 1.3+dark 仍未测。

## 第 203 轮补测（v0.200.0）：小屏 360×640dp + 1.3 字号 + dark 组合 2 屏

- `wm size 720x1280` + `wm density 320` + `settings put system font_scale 1.3` + `cmd uimode night yes` → 重启 →
  `dark/23-chat-small-1.3.png`：最严组合。用户气泡 `read upload－probe。`、`已搜索代码，已读取文件… 2 项 ›`
  （标题 ellipsis 截断但保留 2 项 ›）、`已完成，用时 14秒`、分支、`已读取 upload-probe.txt，全文如下：`（折两行）、
  hello attachment 代码块；composer 占位 `发消息或创建任务，/ 调用指令，…` 被截断；底部 `10 轮 12…` / `221.2K tok…` 被截断；
  无重叠/越界，但尾部信息大量省略。
- tap (46,48) → `dark/24-sidebar-small-1.3.png`：深色侧栏 1.3 字号：deepseek @[90,48][298,96]、HARNESS @[316,59][419,85]、
  收起侧边栏 desc、新会话 @[245,140][360,200]、插件 @[84,246][161,296]、自动化任务 @[84,314][276,364]、pin desc 可读；
  文字放大后更宽，仍无重叠。
- 恢复：font_scale 1.0 + wm size reset→1080x2400 + wm density reset→420 + night no + 重启；读回 1.0 / 1080x2400 / 420 / Night mode: no。
- 小屏+1.3+dark 的 chat/sidebar 已补（极端组合 2 屏）；其它页的 1.3+dark 小屏组合仍未测。

## 第 218 轮补测（v0.215.0）：小屏 + 1.3 + dark 再 1 屏 settings

- 再次 wm 720x1280 + density 320 + font_scale 1.3 + night yes → 重启 → tap (46,48) → dump 更多 @[82,1201][159,1255] →
  tap (110,1228) → 菜单 设置 @[48,953][125,1007] → tap (86,980) → 等 1s →
  `dark/25-settings-small-1.3.png`（720×1280）。
- 目视：设置 @[32,44][115,96]、打开配置文件 @[402,45][596,92]、关闭 desc、通用设置 @[88,130][241,190]、模型 @[350,130][427,190]、
  Agent 预设 @[530,130][720,190]；外观三选（浅色/深色/跟随系统）大字；语言 中文 下拉。**Agent 预设 tab 文本右侧被屏幕裁切**（仍在横向 tab 行内），
  其它可见文字可读、无重叠；深色正常。
- 恢复 font_scale 1.0 + wm size reset→1080x2400 + wm density reset→420 + night no + 重启；读回 1.0/1080x2400/420/Night mode: no。
- 小屏+1.3+dark 覆盖 chat/sidebar/settings；其它页极端组合未测（plugins/automation/right-sidebar/files/terminal/dialog/keyboard）。

## 第 219 轮修复（v0.216.0）：小屏+1.3 下 settings tabs 文本裁切

- 第 218 轮发现：settings tab 是固定宽度 Box（通用/模型 108dp, Agent 预设 121dp）；font_scale 1.3 时
  Agent 预设 的 icon+文字超出 121dp 被 clip（截图旧 25）。
- 改 `SettingsContent.kt` 的 SettingsTabStrip：Box `.width(tab.width)` → `.widthIn(min = tab.width)`（import 已有）；
  Row 本来就有 `.horizontalScroll(scrollState)`，因此过长 tab 可以伸出并在 tab 行内横滑查看。
- 重建安装 → wm 720x1280 + density320 + font1.3 + night yes → 重启 → 进入 settings：
  uiautomator 初始 `Agent 预设 @[530,130][720,190]`（视口边缘），swipe (620,160)→(300,160) 后 dump：
  `模型 @[92,130][169,190]`、**`Agent 预设 @[272,130][462,190]`（宽 190dp）**、`远程连接 @[528,130][681,190]`；
  截图 `dark/26-settings-small-1.3-tabs-scrolled.png` 目视完整「Agent 预设」+ 远程连接，无裁切。
- 初始截图 `dark/25-settings-small-1.3.png` 已用修复后构建覆盖（初始 viewport 仍只露部分 tab，是横滚正常行为）。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启并确认。仍只有部分页极端组合 tested。

## 第 221 轮修复（v0.218.0）：小屏+1.3 下 plugins header 副标题裁切

- 218/219之后补测 plugins 极端组合发现：`安装、启用和配置插件` 副标题被裁切（旧 `dark/27` 只露上半），
  根因是 `PluginsHeader` Box 固定 `height(80.dp)`，1.3 字号的 lineHeight 超 52dp 可用高度。
- 改 `PluginsContent.kt`：import heightIn；`Box(...height(80.dp))` → **`heightIn(min = 80.dp)`**（1.0 字号时内容恰好 80dp，不改变）。
- 真机：wm720x1280+density320+font1.3+night yes → 插件 (120,270)：dump 旧副标题 @[40,229][373,256] 高27（裁切）→
  修复后 `@[40,229][373,282]` 高53 完整；`本机插件…` 从 y452 下移到 y478；截图 `dark/27-plugins-small-1.3.png` 覆盖，
  目视副标题完整、搜索/计数/列表/开关正常。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。详见 PLUGINS-HEADER-HEIGHT.md。

## 第 222 轮修复（v0.219.0）：小屏+1.3 下 automation 筛选条「全部」被裁

- 补测 360×640dp+1.3+dark automation：旧 `dark/28` 筛选行「全部」只显示「全」（Row 没有横滚，被约束截断）。
- 改 `AutomationContent.kt`：import horizontalScroll；筛选 Row modifier
  `fillMaxWidth().horizontalScroll(rememberScrollState()).heightIn(min=28.dp)`；chip `.height(28.dp)` → `.heightIn(min=28.dp)`。
- 真机：安装 → 同极端组合 → 自动化：初始 dump `已开启 @[60,264][175,324]`、`已暂停 @[239..354]`、`已结束 @[418..533]`、
  **`全部 @[597,264][662,324]`（宽65完整）**；初始截图 dark/28 覆盖后目视完整；
  swipe (620,292)→(300,292) 后 `全部 @[565,264][642,324]` 仍全可见，截图 `dark/29-automation-small-1.3-tabs-scrolled.png`。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。详见 AUTOMATION-FILTER-SCROLL.md。

## 第 223 轮补测（v0.220.0）：小屏 + 1.3 + dark 再 1 屏 right-sidebar（无新问题）

- 同样 wm720x1280 + density320 + font1.3 + night yes → 重启 → 右栏 opener (668,50) → 等1.2s →
  `dark/30-right-sidebar-small-1.3.png`。
- dump：开始 @[62,14][133,63]、退出全屏/收起右栏 desc、工作区文件 @[156,678][348,732]、浏览…@[156,738]、
  新建终端 @[156,842][309,896]、在会话工作区运行命令 @[156,902]、继续已有终端（2）@[56,986][664,1033]、
  全部2 @[72,1050]、运行中1 @[200,1050]、已结束1 @[358,1050] 等。
- 目视：大字号下 header/cards/chips 完整可读、无裁切/重叠；底部 cmd.exe 第二张卡被屏幕边缘截属滚动内容（可滚）。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
- dark 目录现有 **30** 个 PNG；小屏+1.3+dark 覆盖 chat/sidebar/settings/plugins/automation/right-sidebar。
  其它页（files/terminal/dialog/keyboard）的极端组合仍未测；错误态、无障碍仍 pending。

## 第 224 轮补测（v0.221.0）：小屏 + 1.3 + dark 再 1 屏 files（无新问题）

- wm720x1280 + density320 + font1.3 + night yes → 重启 → 右栏 (668,50) → 工作区文件 (300,705) → 等 1.3s →
  `dark/31-files-small-1.3.png`。
- dump：文件 @[78,14][107,63]、关闭文件标签 desc、新建标签页 desc、退出全屏/收起右栏 desc、
  path 行 CLICK @[32,67][576,134]、刷新 @[608,98][632,130]、搜索文件 @[664,98][696,130]。
- 目视：文件 tab（橙图标 + 文件 close 小×）完整、长 workspace path 显示为 …ocuments\deepseek-harness\defa… 省略（可点路径行），
  列表从 __pycache__ / _aec-tools / _deploy45 / _fix_oglocale.py 等到下方条目纵向可滚；大字号无重叠。未发现新问题。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
- dark PNG 现 **31**；小屏+1.3+dark 覆盖 chat/sidebar/settings/plugins/automation/right-sidebar/files。
  terminal/dialog/keyboard 的极端组合仍未测。

## 第 225 轮补测（v0.222.0）：小屏 + 1.3 + dark 再 1 屏 terminal

- wm720x1280 + density320 + font1.3 + night yes → 重启 → 右栏 (668,50) → tap 运行中 chip (250,1070) → dump 筛出
  `cmd.exe @[156,1115][305,1168]` / `running · e432167d @[156,1174][419,1215]` → tap (300,1160) attach。
- `dark/32-terminal-small-1.3.png`：终端 @[76,14][160,63]、关闭终端标签/新建标签页/退出全屏/收起右栏 desc、
  Microsoft Windows 正文大字折行（含之前的 ^@ 残留）、键条 Ctrl@[40,1129][94,1176]、Esc@[146,1129]；
  Ctrl 后面若干键/发送键在屏右缘外，属 .horizontalScroll 键条可横滑（此前正常字号已验横滑）；输入占位「输入命令…」可见。
- 目视无文字重叠/裁切异常；恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
- dark PNG 现 **32**；小屏+1.3+dark 覆盖 chat/sidebar/settings/plugins/automation/right-sidebar/files/terminal。
  dialog/keyboard 的极端组合仍未测（dialog 可用轨迹/摘要路径复测，keyboard 以真实 Gboard 为准）。

## 第 226 轮补测 + 修复（v0.223.0）：小屏+1.3+dark dialog / keyboard，发现并修发送按钮被挤出

- wm720x1280 + density320 + font1.3 + night yes → 重启 → dump 摘要 `已搜索代码，已读取文件等 @[108,491][562,556]` /
  `2 项 › @[562,500][642,547]` → tap (350,525) → `dark/33-tool-details-small-1.3.png`：
  `工具调用详情 @[68,112][316,173]`、`复制 CLICK @[462,95][557,191]`、`关闭 CLICK @[557,95][653,191]`、
  `搜索 @[189,220][238,254]`、`读取 @[189,721][238,755]`；dialog 完整显示，无裁切。
- keyevent 4 关 dialog → tap composer (300,1060) → 键盘弹出，EditText 上移到 [60,470][658,566]。
  **旧截图（dark/34）发现发送按钮消失**：当时 dump 无 `发送消息` 节点。→ 属极端字号 composer 布局 bug。
- 修 `ChatScreen.kt` ComposerCard 底 Row：`Spacer(weight(1f)) + ModelTrigger` → `Box(weight(1f), CenterEnd){ ModelTrigger }`，
  让模型标签在剩余宽内 ellipsis，尾部 32dp 发送按钮不再被挤出（docs/COMPOSER-SEND-BUTTON-EXTREME.md）。
- 修复后 dump：`添加文件或调用指令 @[64,606][96,638]`、`访问模式…@[128,606][160,638]`、
  `DeepSeek-V4.1-Flash @[244,596][554,649]`、**`发送消息 @[610,606][642,638]`**；覆盖 dark/34 截图后目视右侧蓝色发送键回归。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
- dark PNG 现 **34**；小屏+1.3+dark 覆盖 chat/sidebar/settings/plugins/automation/right-sidebar/files/terminal/dialog/keyboard
  （整张矩阵完成）。错误态/无障碍仍 pending。

## 第 236 轮补测（v0.233.0）：小屏+1.3+dark 的 plugin install 对话框

- 复启新功能（v0.230.0 PluginInstallDialog）补极端组合：wm720x1280 + density320 + font1.3 + night yes → 重启 →
  侧栏 (46,48) → 插件 (122,270)（首次 tap 失败；重开侧栏 dump 插件 @[84,246][161,296] 后成功）→
  `添加插件 DESC @[567,168][599,200]` → tap (583,184) → 等 0.7s → `dark/35-plugin-install-dialog-small-1.3.png`。
- dump：`安装插件包 @[72,418][279,479]`；说明 @[72,495][648,636]（三行）；
  `取消 @[414,789][485,842]`、`安装 @[549,789][620,842]`。目视输入框 placeholder「包名或本地路径」、标题/说明/按钮完整，
  无裁切/重叠；背景插件页被 dim。截图是 dialog 可读。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
- dark PNG 现 **35**；极端组合新增 PluginInstallDialog 覆盖；仍无真实成功安装、错误态/无障碍仍 pending。

## 第 243 轮复测（v0.240.0）：极端组合的安装对话框加「安装后启用」选项

- 更新 v0.237.0 新勾选行后的 UI：wm720x1280 + density320 + font1.3 + night yes → 重启 → 侧栏 (46,48) → 插件 (122,270)
  → 添加插件(583,184) → 等0.7s → `dark/35-plugin-install-dialog-small-1.3.png` 覆盖（137280 bytes）。
- dump：`安装插件包 @[72,379][279,440]`、说明 @[72,456][648,597]、
  **`安装后启用：是 @[124,738][371,791]`**、取消 @[414,827][485,880]、安装 @[549,827][620,880]。
- 目视：checkbox（已勾选）与「安装后启用：是」完整，input placeholder/说明/按钮无裁切；对话框整体上移后仍完整。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。dark 仍 35 张（覆盖旧图）。
- 限制：只测了默认「是」的显示；极端组合切换「否」未测（正常字号已验是→否→是）。

## 第 260 轮复测（v0.257.0）：极端组合下安装对话框加入第二个选项 saveExact

- wm720x1280 + density320 + font1.3 + night yes → 重启 → 46,48 → 插件122,270 → 添加583,184 → dialog dump：
  `安装插件包 @[72,345][279,406]`、`安装后启用：是 @[124,704][371,752]`、
  **`保存精确版本：否 @[124,773][406,826]`**、取消 @[414,862][485,915]、安装 @[549,862][620,915]。
- 截图 `dark/35-plugin-install-dialog-small-1.3.png` 覆盖（140127 bytes）：两行 checkbox+文字、输入框 placeholder、说明、取消/安装
  完整可见，未裁切/重叠（dialog 仍 fit 屏幕）。
- 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
- 未测极端下第二项切换；正常字号已验 保存精确版本 否→是，第一项此前已验 是→否→是。
