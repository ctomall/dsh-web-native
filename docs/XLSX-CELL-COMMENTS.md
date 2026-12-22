# XLSX 单元格批注预览（v0.494.0，第 383/496 轮）

- 之前 XLSX 只显示单元格值和数字/日期等格式，`xl/comments*/…xml`（旧式单元格批注/notes）完全忽略。openpyxl 写入路径为 `xl/comments/comment1.xml`（注意中间有目录，不是旧 Excel 常见 `xl/comments1.xml`）。
- `RightSidebarContent` XLSX ZIP 扫描新增 commentParts：所有以 `xl/comments` 开头且以 `.xml` 结尾的 entry 都收集。工作表全部输出后追加：
  ```
  —— 单元格批注 ——
  A1（Alice）：Check this label
  B2（Bob）：Verify total second line
  ```
- 批注解析 XmlPullParser：
  - `<authors><author>` 内文字是直接 TEXT 事件（不是 `w:t` 子节点）；需在 `XmlPullParser.TEXT` 且 `inAuthors` 时 append `authorText`，否则作者列表全为空、最后显示未知作者。
  - `<comment ref authorId>` 取 cell ref 和 authorId；`<text>` 内的 `t`（普通/富文本 run）append，tab/br 保留；新行在最终条目转空格。`authorId` 越界/空作者回退「未知作者」。
  - 空评论文本跳过；畸形 comment part 局部 catch 不影响单元格值。多份 comments part 按文件名排序后汇入同一区，不输出具体是哪个工作表文件的批注。
- 真机：openpyxl 1.x `Comment('Check this label','Alice')` on A1、`Comment('Verify total\nsecond line','Bob')` on B2、Scores 表 A1=Alpha/B2=42 →右栏打开 dump：
  `—— 工作表 Scores ——\nAlpha\n | 42\n\n—— 单元格批注 ——\nA1（Alice）：Check this label\nB2（Bob）：Verify total second line`
  首版 dump 作者为「未知作者」；补 TEXT 事件后重装复验 Alice/Bob 正确。截图 `docs/reference/android-screens/xlsx-cell-comments-1080.png`；删 Host probe（exists_after=False）重启后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 123 单测不变、assembleDebug/lintDebug通过。
- 限制：仅旧式批注（comments parts）；现代 threaded comments/person 未解析；不内联显示红色三角/悬停、不显示日期、不计入单元格文本长度/布局；多工作表时批注不按 sheet 分组，只给 cell ref；comments 文本若含格式化字体/超链接只提取文字。
