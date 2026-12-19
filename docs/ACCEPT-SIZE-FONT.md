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

