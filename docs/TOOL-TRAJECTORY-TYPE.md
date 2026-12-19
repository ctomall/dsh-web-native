# 轨迹 tab 工具详情：类型 badge 与 diff 高亮（v0.180.0，第 183 轮）

## 之前

- 第 182 轮在 Chat 的 `ToolCallDetailCard` 加了 `toolTypeLabel` badge 与 `diffHighlighted`；但当时真机可打开的
  「轨迹 tab → 工具调用」打开的是另一个 `TrajectoryDetailDialog`，没有 badge；且该 dialog 是当时唯一可真实打开的详情框。
- 由此上一轮无法真机视觉验证 badge，只做了 helper 单测。

## 实现（TrajectoryContent.kt / TrajectoryDetailDialog）

- 顶部 Row 标题「工具调用详情/推理详情」后：若 `isTool`，`detailTypeLabel = toolTypeLabel(entry.text.substringBefore(' '))`；
  非空则加小圆角 badge（bgLayer3、labelSecondary、9sp/12sp、水平5dp 垂直1dp）。例如 entry.text = `read {...}` → 读取。
- 详情正文 Text：`if (isTool && looksLikeDiff(entry.detail)) diffHighlighted(entry.detail) else AnnotatedString(entry.detail)`。
  （复用 ChatScreen.kt 里 internal 的 helper：@@ accent、+ 绿 0xFF2E9E5B、- error）
- 不改 detail 文本内容（工具: read / Call ID / 参数 / 结果），不改变复制逻辑；复制仍 `clipboard.setText(AnnotatedString(entry.detail))` 原文本。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 点顶部 `轨迹` tab（230,160）→ dump `DESC=工具调用 @[42,667][81,703]`（2 行推理之间）。
2. 点 (60,685) 打开 dialog → dump：`工具调用详情 @[220,678][462,736]`、`读取 @[488,690][537,724]`（紧跟标题的 badge）；
   下方仍显示 工具: read / Call ID … / 参数 / 结果（原内容）。
3. 截图 `chat-v156-tool-detail-type-badge.png`。
4. 45 条单测（含 helper 的 ToolDetailFormattingTest）+ assembleDebug 通过。

## 未做 / 限制

- 当前只打开了 read 工具：验证了「读取」badge；其它类别 badge 仅单测映射验证。
- 没有拿来一个 diff 工具的真实轨迹作视觉验证；diff 高亮仅 helper 单测（3 spans）通过。
- 仍是统一详情 dialog + badge，不是独立工具卡；未做参数 JSON 折叠、read_image 图像结果渲染、终端/搜索专用 tab。
