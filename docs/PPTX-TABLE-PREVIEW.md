# PPTX 表格行文本预览（v0.457.0，第 346/459 轮）

- 之前 PPTX 幻灯片文本提取用 `a:t`/`a:tab`/`a:br` 并在每个 `a:p` 后换行；表格单元格内多个段落被拆成多行，无法分辨 PowerPoint 表格行。
- 现在 PPTX 每张 slide 的解析同样增加 `tableDepth` / `rowCells` / `cellText`：
  - `a:tbl → a:tr → a:tc` 时单元格内 `a:t`/`a:tab`/`a:br` 累积到 `cellText`；单元格内 `a:p` 结束以空格分隔（同一格多个段落合并在同一格）。
  - `a:tc` 结束 trim 后加入当前行；`a:tr` 结束以 ` | ` 连接 append `\n`；`a:tbl` 结束不额外加空行。嵌套表仍按外层单元格文字处理，未做嵌套行列。
  - 非表格的文本/标题/文本框仍按原 ``—— 幻灯片 N ——`` 输出方式。
- 真机：bundled python-pptx 生成 `pptxtableprobe.pptx`（28,592B；1 张幻灯片：标题 Table Slide、Before table 文本框、2×3 表格 A1/B1/C1、A2/多段落 line1 line2/C2）→右栏搜索打开→dump：
  `—— 幻灯片 1 ——\nTable Slide\nBefore table\nA1 | B1 | C1\nA2 | line1 line2 | C2`
  截图 `docs/reference/android-screens/pptx-table-preview-1080.png`；删除 Host probe（exists_after=False）重启回 OK。
- `node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；103 单测、assembleDebug、lintDebug 通过（纯解析 UI改动，无新增单测）。
- 限制：仅顶层表格；合并单元格结构、样式、图片、图表、动画、备注/母版文本仍未做。
