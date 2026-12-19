# 工具详情 dialog：参数 JSON 多行缩进（v0.184.0，第 187 轮）

## 之前

- Chat 的 `ToolCallDetailCard` 参数仍显示一行原始 JSON（3 行截断）；轨迹 tab 的 TrajectoryDetailDialog 已用 `JSONObject(raw).toString(2)` 缩进。
- 用户要求 1:1 工具详情可读性；187 轮把 对话 摘要打开的 ToolDetailsDialog 参数也格式化。

## 实现（ChatScreen.kt）

- 新 `internal fun prettyToolArguments(raw: String): String`，纯 Kotlin 扫描器（第一版用 org.json.JSONObject.toString(2)，结果本地 JVM 单测里 org.json stub 返回原串导致断言失败，改成自实现）：
  - blank 原样；trim 后 `{}`/`[]` 原样；首字符不是 `{`/`[` 原样；
  - 状态 inString/escaped/depth；字符串内原样复制（处理 `\"` 与 `\\`）；字符串外跳过空格/tab/换行；
  - `{`/`[` 后 `\n` + 2*depth 缩进；`,` 后 `\n` + 2*depth 缩进；`:` 后加空格；`}`/`]` 前 `\n` + 2*depth 缩进；
  - depth<0 或结束时 depth!=0 / inString / escaped → 原样返回 raw（容错）。
- `ToolCallDetailCard` 参数 Text 改为 `prettyToolArguments(detail.arguments).ifBlank { "(空)" }`；仍 11sp/16sp Monospace、展开前 maxLines 3、展开后不限。
- `ToolDetailFormattingTest` 新增第 2 个测试 `prettyToolArgumentsFormatsJsonOrKeepsRaw`：`{\"a\":1}` → 三行带 2 空格缩进；`not json` 原样；空串空。总单测 45 → 46 条。

## 真机验证（emulator-5556，参考 host）

1. `testDebugUnitTest`（46 条）与 `assembleDebug` 通过；安装重启。
2. 启动后 dump 看见上一轮生成的 `已搜索代码，已读取文件等 @[142,1528][898,1591]` / `2 项 › @[898,1536][978,1584]`；点 (500,1560) 打开。
3. dialog dump：`工具调用详情 @[157,632][417,695]`、`搜索 @[290,755][339,789]`、`读取 @[290,1281][339,1315]`；
   参数/结果标签均在。uiautomator XML 不呈现多行参数文本（参数与结果标签之间没有参数文本节点），以截图为准。
4. 截图 `chat-v158-tool-details-pretty-args.png`：glob 参数显示 3 行 `{\n  "pattern": "**/upload-probe.txt"\n}`；
   read 参数显示 `{\n  "file_path": "C:\\Users\\…` 缩进换行（3 行截断处仍 …，点展开可看全）。两张卡 badge 搜索/读取仍显示。
5. 未点「展开」后验证完整参数是否全显示（仍用原 expanded 逻辑，可见性不变）。

## 未做 / 限制

- 缩进扫描器非完整 JSON 解析器：不校验键顺序/数字格式；空对象内嵌时不删除空行；深度过大或非法输入回退原串；
- 仅参数 Text 改 pretty；结果文本/轨迹 dialog 不变；无语法着色、折叠、复制参数按钮；
- 展开前仍 3 行截断；未真机验证展开后的全部参数（按原逻辑 maxLines=MAX_VALUE）。
