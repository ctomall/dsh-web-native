# 多尺寸 / 大字号验收（第一轮，v0.123.0，第 126 轮）

## 配置

- 默认：`1080x2400 @420dpi`（约 411×914dp）。
- 小屏：`adb shell wm size 720x1280` + `wm density 320` → 360×640dp。
- 大字号：默认尺寸 + `adb shell settings put system font_scale 1.3`。
- 结束后已恢复：`wm size reset`、`wm density reset`、`font_scale 1.0`（读回 1080x2400 / 420 / 1.0）。

## 小屏 360×640dp（截图 docs/reference/android-screens/small-360x640/）

| 截图 | 页面 | 结果 |
|---|---|---|
| 01-start.png | 聊天时间线（Reply OK2/OK3 会话） | 正常：用户气泡换行/时间/完成行/分支/composer 三行都可见 |
| 02-sidebar.png | 左侧边栏 | 正常：真实 8 个工作区 + 会话「OK」＋底部账号菜单可见 |
| 03-settings.png | 设置 → 通用设置 | 正常：tab 条横向滚动（前三个可见，远程连接被裁切属既有设计）；外观三张 84dp 卡片竖排 |
| 04-settings-agent-preset.png | Agent 预设 | 正常：roster 与「新任务默认」徽标；卡片文案换行/2行省略 |
| 05-settings-models.png | 模型 | 正常：DeepSeek API blocks 换行，模型行 + 添加模型 + 高级设置 |
| 06-automation.png | 自动化任务 | 正常：标题/新建/4 个过滤 tab/搜索/空状态/推荐卡 |

- 启动：来回切换尺寸后 `am force-stop` + `am start` 每次都正常进入聊天页；无崩溃。

## 1.3 字体缩放（截图 docs/reference/android-screens/large-font-130/）

发现并修复：

1. **完成行文字上下被裁切**（01-chat.png）。`ProcessSummaryRow` 的 Row 固定 `.height(24.dp)`，1.3 倍下 14sp/lineHeight24→31px 放不下。
   改为 `.heightIn(min = 24.dp)`（正常字号仍是 24dp，不变）。重装后 02-chat-after-row-minheight.png：「已完成，用时 2秒」完整可读，
   UI dump bounds 从 24dp 高变大（`[142,546][824,631]` 等）。
2. **设置页「打开配置文件」被裁成「打开配置文」**（03-settings.png）。该按钮固定 `.width(94.dp)`。
   改为 `.widthIn(min = 94.dp)` + 内容 `.padding(horizontal = 10.dp)`（正常字号文字宽≈72+20≤94，仍是 94dp）。
   重装后 04-settings-after-open-config-width.png / dump：`打开配置文件 @[667,59][917,121]` 完整显示。

尚未修复（记录在案，后续字号适配轮处理）：

- 语言下拉 `中文` 被裁成 `中`（SettingsDropdown 固定 width 82dp，文字 14sp）。
- 字号 stepper 数字被裁（固定 72dp，数字 Text 固定 width 20dp）。
- 设置 tab 条在 1.3 下第 4 个 tab 完全在屏幕外（可横向滚动，但一屏只看到「远程…」前缀）。
- composer 的模型名固定 95dp → `DeepSeek-V4` 被裁成 `DeepSeek`（TextOverflow.Clip，无省略号）；底部统计 dock 文本 ellipsis。
- 这不是完整 accept-screens：仍是抽样页面 + 两种配置，尚未做全页面 × 多配置的逐张对照。

42 单测 + assembleDebug 通过。配置文件末尾已恢复正常显示配置（1080x2400 @420dpi、font_scale 1.0）。

## 第二轮（v0.124.0，第 127 轮）：固定宽度控件改为 min 宽度

- `SettingsDropdown`：`.width(width)` → `.widthIn(min = width)`，Text 去掉 `weight(1f)`（wrap content）→ 1.3 字号下
  「中文」完整（dump `中文 @[805,626][906,704]`）、「工作区内修改」完整（`@[602,2167][906,2245]`）。
- `FontSizeStepper`：Box `.width(72.dp)` → `.widthIn(min = 72.dp)`；数字 Text `.width(20.dp)` → `.widthIn(min = 20.dp)`
  → 1.3 字号下显示完整 `14`（06-settings-after-responsive-widths.png），不再只露出 `1`。
- `ModelTrigger`：`.width(95.dp)` → `.widthIn(min = 95.dp)`、overflow `Clip` → `Ellipsis` →
  1.3 字号下 composer 显示完整 `DeepSeek-V4-Pro`（05-chat-after-model-width.png / dump 有 `DeepSeek-V4-Pro`）。
- 已把 `font_scale` 恢复 1.0 并重启：1080x2400 聊天页正常（首屏 对话/轨迹 等与之前一致）。

仍留：

- 设置 tab 条第 4 个在 1.3 下完全在屏外（可横向滚动，既有设计；截图里只露 `远…` 前缀）。
- 底部统计 dock `3 轮 3 步 · …`、`49.3K tok · 缓存…` 仍是 ellipsis（宽度所限，可接受）。
- 说明文字在 1.3 下会换行把行撑高（流式，正常）；更长的选项值若超过屏幕约束仍会挤压，需要大字号全页走查时继续看。

## 第三轮（v0.142.0，第 145 轮）：360×640dp + font_scale 1.3 组合

配置：`wm size 720x1280` + `wm density 320`（360×640dp）+ `settings put system font_scale 1.3`，重启 App 后截图。
截图目录：`docs/reference/android-screens/small-font130/`（720×1280 px）。

| 截图 | 页面 | 结果 |
|---|---|---|
| 01-chat.png | 聊天（OK 会话） | 用户长消息换行正常；完成行「已完成，用时 2秒」完整；分支/复制/时间完整；模型名 `DeepSeek-V4-Pro` 完整；占位符「发消息或创建任务, / 调用指令, …」省略（预期）；统计 dock `4 轮 4 …` / `66.2K tok · …` 仍 ellipsis（既有）。 |
| 02-sidebar.png | 左侧边栏 | 8 个工作区名称（含 `llama · /home/llama/erp` 等）与 3 个小图标都在；会话行 2 行省略正常；滚动到底看到「未命名会话」+「更多」账号菜单。 |
| 03-settings.png | 设置→通用设置 | 打开配置文件 `[402,45][596,92]` 完整；语言「中文」完整；外观三张卡改竖排（1.3 下自动换列），跟随系统完整；tab 条第 3 个「Agent 预设」右侧被裁一半（仍可横向滚动，与第二轮记录一致）。 |
| 04-automation.png | 自动化任务 | 标题/新建/4 个状态 tab 全部在一行（已开启/已暂停/已结束/全部）；空状态「没有已开启的自动化任务」、新建按钮、推荐卡描述换行正常。 |
| 05-plugins.png | 插件 | 标题/副标题/刷新/添加插件按钮完整；`内置插件配置` 与 子智能体/网页搜索与获取/Agent 循环/终端 的标题&描述完整，描述换行正常。 |

- 全程无崩溃；截图后已恢复 `wm size reset` / `wm density reset` / `font_scale 1.0` 并重启（读回 1080×2400 / 420 / 1.0）。
### 第三轮补充：同配置补齐设置其余 tab 与右栏（同日）

| 截图 | 页面 | 结果 |
|---|---|---|
| 06-settings-models.png | 设置→模型 | 标题/说明换行正常；DeepSeek API + deepseek-official、API 密钥标题、两行模型（deepseek-flash / deepseek-v4-pro，右侧 chevron + 删除）、添加模型按钮完整。API 密钥输入框的占位提示在 1.3 下只显示「留空使用环境认证」（原文含 `DEEPSEEK_API_KEY`，被单行截短；可接受）。 |
| 07-settings-agent-preset.png | 设置→Agent 预设 | 标题/说明换行；「内置」「标准模式 新任务默认 standard」一行完整；描述换行；模式说明 / 如何使用 两个按钮在；下方聊天模式行正常。 |
| 08-settings-remote.png | 设置→远程连接 | 顶部横幅警告文字换行正常；1./2. 两条说明换行；访问地址行 `http://127.0.0.1:53999/?token=…` 省略号完整。设备管理在下方（需滚动）。 |
| 09-right-files.png | 右侧边栏→工作区文件 | 文件 tab 头（关闭/新建标签/退出全屏/收起）、路径行（省略号）、刷新/搜索图标、长文件列表（_p10b-append-docs.py 等单行）完整。 |
| 10-right-terminal.png | 右侧边栏→新建终端 | cmd.exe 标题+关闭终端标签/新建标签；终端正文（Windows 版本 banner）正常；xterm 键条在 1.3 下显示 Esc / Tab / Ctrl+C / ← / ↑ / ↓（→ 需横向滚动，可滚）。 |

- 已覆盖组合配置下的主要页面 10 张（01–10）。
- 仍未覆盖（accept-screens 未关闭）：错误态/键盘弹出时的布局未逐张对照；无障碍/UI 自动化未做；dark theme 未在本组合配置截图。
- 本轮新建的终端标签已关闭；恢复默认 1080×2400@420dpi + font_scale 1.0 并重启。

