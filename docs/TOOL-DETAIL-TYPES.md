# 工具调用详情：类型标签与 diff 行高亮（v0.179.0，第 182 轮）

## 之前

- 第 117 轮已有 ToolDetailsDialog（工具名 + 参数/结果文字、失败标记、展开/收起），但所有工具类型同样显示，无类型区分；
  gap-tools「按工具类型专用卡（diff/终端/搜索/read_image）」未做。

## 实现（ChatScreen.kt）

- 新 `internal fun toolTypeLabel(name)`：小写包含 → `编辑`（diff/patch/edit/write）、`终端`（bash/pwsh/shell/terminal/command）、
  `图片`（read_image/image）、`搜索`（search/grep/glob/find）、`读取`（read/view）；都不匹配 → null。
- 新 `internal fun looksLikeDiff(text)`：有 `@@` 开头的行，或有 `+` 开头（非 `+++`）或 `-` 开头（非 `---`）的行 → true。
- 新 `internal fun diffHighlighted(text)`：buildAnnotatedString append 原文，再按行 addStyle：`@@` → DshColors.accent，
  `+…`（非 +++) → Color(0xFF2E9E5B)，`-…`（非 ---）→ DshColors.error；offset 按 line.length+1 前进。
- `ToolCallDetailCard`：工具名后加小圆角 badge 显示类型 label（bgLayer3、labelSecondary、9sp），`失败`徽标仍在其后。
  结果文本：`!isError && looksLikeDiff(resultText)` 时用 `diffHighlighted(resultText)` 的 AnnotatedString，
  否则沿用原 `detail.resultText` 显示（字号/行高/等宽/展开收起 maxLines 相同）。
- 新 JVM 单测 `ToolDetailFormattingTest`：read→读取、read_image→图片、bash/run_command→终端、grep/web_search→搜索、
  edit_file/apply_patch/write_file→编辑、mystery→null；looksLikeDiff 正反例；diffHighlighted 的 spanStyles.size == 3。
  单测 44 → 45 条。

## 验证 / 未验证

- `:app:testDebugUnitTest`（45 条通过，含新 ToolDetailFormattingTest）与 `:app:assembleDebug` 通过；已装到 emulator build。
- 真机尝试：当前 对话 tab 的已完成摘要（y2298 附近）没有打开这个 ToolDetailsDialog；点 对话 没找到含 details 的摘要行。
  点 轨迹 tab 的「工具调用」行打开的是另一个轨迹详情 dialog（显示 工具: read、Call ID、参数 JSON、结果），不是本轮改的
  ToolCallDetailCard。**新增的 badge 与 diff 高亮没有真机截图/视觉验证**，只有 helper 单测 + 编译通过。
- 本轮未改参数显示（仍是原始 JSON）、未做 read_image base64 图像渲染、未做终端专用 tab/搜索高亮专用卡。

## 未做 / 限制

- 类型判定只是工具名字符串 contains，不解析 schema；
- diff 高亮只在结果文本、且 `!isError`、且 looksLikeDiff 时启用；不处理 args 中的 diff；颜色固定（绿色 #2E9E5B）；
- 不是每种类型一个独立卡，只是同类 Card 上加 badge + diff 文本样式；image 结果二进制仍不显示；
- ToolDetailsDialog 从当前 对话 摘要打开的正常路径本轮未真机验证。

## 第 186 轮补验（v0.183.0）：真的从 对话 摘要打开了 ToolDetailsDialog

- 在测试 session 的 composer 发消息（Gboard 输入 → dump 最终文本 `read upload－probe。`），助手回复并产生
  `已搜索代码，已读取文件等 @[142,708][898,771]` + `2 项 › @[898,716][978,764]`。
- 点该行 (500,740) → dialog 打开：dump `工具调用详情 @[157,674][417,737]`、`2 项 @[433,682][493,730]`；
  第一张卡 `glob` 旁 badge **搜索** @[290,797][339,831]；第二张卡 `read` 旁 badge **读取** @[290,1239][339,1273]；
  两张卡有 参数（glob `{"pattern": "**/upload-probe.txt"}`，read file_path）与 结果文本、展开 CLICK。
- 截图 `chat-v157-tool-details-dialog-types.png`。→ 182 轮加的 Card badge 在真实摘要路径可见，之前的未验证项已补上。
- 未验证：点击「展开」后的完整结果 / diff 行高亮（本轮两条结果都非 diff）；只看到搜索/读取两个 badge。
- 该消息让当前测试 session 增加 1 轮（10 轮 12 步，221.2K tok 缓存 58% 左右），未删除/回滚。
