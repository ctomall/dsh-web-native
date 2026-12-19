# 轨迹行详情弹层 v1（v0.57.0）

- 目的：修补轨迹 v1 只有单行摘要、没有详情查看的问题。
- `TrajectoryEntry` 新增 `detail: String = text`：
  - reasoning 行 detail=完整 compact 后的 reasoning 文本；
  - tool/call 行 detail 由真实记录拼成：
    `工具：<name>\nCall ID：<callId>\n\n参数：\n<pretty arguments>\n\n结果：<完整 result 或 (暂无结果)>`
  - arguments 用 `runCatching { JSONObject(raw).toString(2) }.getOrDefault(raw)` 尝试缩进; result 来自同 callId 的 `tool/result.content[].text` 全量 compact 文本（行摘要原来只取前160）。
- `TrajectoryRow` 现在整行 `.clickable`（clip Rounded10 + padding）；
- `TrajectoryDetailDialog`（Compose Dialog，宽 fillMaxWidth、maxHeight 560dp、bgLayer1、radius18、0.5 borderL3、padding16）：
  - 标题行：工具/推理 icon + 「工具调用详情」/「推理详情」+ 右侧「关闭」；
  - 正文：detail 文本，verticalScroll；tool 12/18，reasoning 13/20，labelSecondary。
- 真机：打开当前会话 → 点「轨迹」tab → 点 `pwsh {"description": "Check workspace...` 行（bounds [120,753][1101,801]）→ Dialog 出现，uiautomator 文本含
  「工具调用详情」「关闭」「工具：pwsh」「Call ID：call_01_…」「参数：」「{ \"description\": ... }」；截图 `docs/reference/android-screens/chat-v57-trajectory-detail.png`。
- 点「关闭」后 dialog 消失（uiautomator 不再含「工具调用详情」）。23 单测 + assembleDebug 通过。
- 未做：没有网页轨迹详情视觉对照（自定义 dialog）；没有复制参数/结果、复制 tool call id 按钮；reasoning detail 未单独验证；长 JSON 的代码高亮/折叠、完整 tool error 结构未做；轨迹图表/筛选 dropdown 仍未做。
