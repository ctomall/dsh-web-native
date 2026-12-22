# DOCX 表格行文本预览（v0.456.0，第 345/458 轮）

- 之前 DOCX (`word/document.xml`) 提取只按 `w:t`/`w:tab`/`w:br` 输出并在每个 `w:p` 结束换行；一行的多个 `w:tc` 单元格被拆成多行，看不出表格行结构。
- 现在 DOCX 解析增加 `tableDepth` / `rowCells` / `cellText`：
  - 顶层 `w:tbl`→`w:tr`→`w:tc` 时单元格内 `w:t`/`w:tab`/`w:br` 累积到 `cellText`；单元格内段落结束用空格分隔多个段落，单元格结束 trim 后加入行。
  - `w:tr` 结束将单元格用 ` | ` 连接成一行 append `\n`（尾部空格/竖线去除）；`w:tbl` 结束不再额外加空行，后面普通段落紧跟。
  - 表格外的 `w:p` 仍照旧换行；嵌套表格的 `w:tr/w:tc` 不另开行列，其文本继续作为外层单元格文本（未做嵌套表结构）。
- 新增 `docs/DOCX-TABLE-PREVIEW.md`；无新增单测（纯 UI XML解析）。
- 真机：bundled python-docx 生成 `docxtableprobe.docx`（36,747B，两段夹2×2表 A1/B1/A2/B2）放 Host default-workspace→右栏搜索打开→dump 预览文本 `Before table paragraph.\nA1 | B1\nA2 | B2\nAfter table paragraph.`（初次多一空行，移除 `w:tbl` END额外换行后复验无空行）；截图 `docs/reference/android-screens/docx-table-preview-1080.png`。删 Host probe（exists_after=False）重启回 OK。
- `node tools\ui-smoke.mjs` → 16 PASS行/exit0；103 单测、assembleDebug、lintDebug通过。
- 限制：仅顶层表格行列；合并单元格仍按 Word XML 中重复/空单元格原样输出，未做 colspan/rowspan；样式、图片、列表编号/超链接关系、页眉页脚等仍未做。
