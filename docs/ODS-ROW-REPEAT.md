# ODS 预览：number-rows-repeated（v0.414.0，第 302 轮）

- ODS `content.xml` 解析原忽略 `table:number-rows-repeated`（行重复）；现在在 `table-row` 读取属性并按上限重复输出非空行：
  - 每工作表最多 200 行（`ODS_PREVIEW_MAX_ROWS`）；空行/巨大空行重复仍不输出，避免 1,048,576 空行占据预览。
  - `OdsRowRepeat.kt` 的 `odsRepeatedRowCount(requested, alreadyEmitted)` 负责预算；每新工作表重置 `rowsEmitted`。
  - `table:number-rows-repeated="0"`/非法→1；超大重复→本表最多200行。
- 真机 emulator-5556：生成 `odsrepeatprobe.ods` 放 Host default-workspace，右栏搜索并打开，dump 统计：
  - **repeat-once ×1**、**row-repeat | yes ×3**（原 `number-rows-repeated=3`）、
    **cap-row ×196**（原 `number-rows-repeated=500`，与之前 4 行合计封顶200）；
  - `number-rows-repeated=1048576` 的空行没有膨胀输出。
  - 截图 `docs/reference/android-screens/ods-row-repeat-1080.png`；验证后删除 Host 临时 `odsrepeatprobe.ods`。
- 单测新增 `OdsRowRepeatTest` 2条（总 **75→77**）；assemble/lint 保持。
- 限制：仍缺 xls、ODS 合并视觉/样式/公式/图片；行重复只做文本预览，不含隐藏行列语义。

同时修复 README 文档列表里历史误写成字面「`n」的 25 处换行（统一还原为真正的多行链接）。
