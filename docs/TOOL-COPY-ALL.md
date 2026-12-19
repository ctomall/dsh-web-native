# ToolDetailsDialog：复制全部工具详情（v0.193.0，第 196 轮）

## 之前

- 轨迹 tab 的 TrajectoryDetailDialog 顶部已有「复制」；但 对话 摘要打开的主 ToolDetailsDialog 只有「关闭」。
- 187 轮把参数 JSON 多行缩进后，本轮再加复制全部详情，方便把参数/结果一起带走。

## 实现（ChatScreen.kt）

- 新 `internal fun toolDetailsAsText(details: List<ToolCallDetail>): String`：
  `details.joinToString("\n\n")`，每个 detail：
  `name.ifBlank { "工具" } + if (isError) "（失败）" else ""`、`参数：`、`prettyToolArguments(arguments).ifBlank { "(空)" }`；
  若 `resultText != null`：`结果：`（isError 时 `错误输出：`）+ `resultText.ifEmpty { "(空)" }`；每段 `trimEnd()`。
- `ToolDetailsDialog` 加 `val clipboard = LocalClipboardManager.current`、`var copied by remember(details) { mutableStateOf(false) }`；
  header 在 Spacer(weight) 之后、关闭之前加 Text：`if (copied) "已复制" else "复制"`（copied → labelTertiary，否则 accent，13sp/20sp），
  clickable → `clipboard.setText(AnnotatedString(toolDetailsAsText(details)))`、`copied = true`；padding 水平 6dp 垂直 4dp。关闭按钮仍在最后。
- `ToolDetailFormattingTest` 加第 3 个测试 `toolDetailsAsTextJoinsPrettyArgumentsAndResults`：两个 detail（glob 带结果 + read 失败无结果）→
  断言 pretty JSON/结果/（失败）/错误输出标题拼接；总单测 46 → **47 条**。

## 真机验证（emulator-5556，参考 host）

1. 重建安装 → force-stop/start → dump `已搜索代码，已读取文件等 @[142,1528][898,1591]` / `2 项 › @[898,1536][978,1584]`；
   点 (500,1560) 打开 dialog。
2. dialog dump：`工具调用详情 @[157,632][417,695]`、**`复制 CLICK @[706,601][809,722]`**、`关闭 CLICK @[809,601][935,727]`、
   badge 搜索 @[290,755][339,789] / 读取 @[290,1281][339,1315]。
3. 点 复制 (755,660) → dump：**`已复制 CLICK @[682,601][809,722]`**、关闭仍 @[809,601][935,727]；tool 文本已设置到剪贴板
   （未回读剪贴板内容，仅验证 UI 状态与 helper 单测）。
4. 截图 `chat-v159-tool-details-copy-all.png`。
5. 47 条单测 + assembleDebug：通过。

## 未做 / 限制

- 只回读 UI「已复制」状态；没有读 clipboard 实际文本（Android 限制，未 root）。
- 复制是拼接纯文本（参数 JSON pretty + 结果），不是结构化 JSON；`已复制` 在 dialog 打开期间一直显示，再次点会重设同一文本，
  无 Toast/超时；关闭后重开由 remember(details) 重建回「复制」。
- 轨迹 dialog 的复制仍是原 `entry.detail`（未统一成 toolDetailsAsText）；未测对话框外/系统剪贴板粘贴。
