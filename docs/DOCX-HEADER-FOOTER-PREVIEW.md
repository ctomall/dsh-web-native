# DOCX 页眉 / 页脚文本预览（v0.493.0，第 382/495 轮）

- 之前 DOCX ZIP 只读 document/comments/footnotes/endnotes，`word/headerN.xml` / `word/footerN.xml` 完全忽略；很多文档标题、日期、页码/保密标识在页眉页脚中。
- `RightSidebarContent` DOCX ZIP 扫描新增 `headerParts` / `footerParts`，收集 `word/header<数字>.xml`、`word/footer<数字>.xml`（不读取 rels，全量可选 entry）。编号排序用文件名去掉 header/footer 前缀与 .xml 后转 Int（1,2,10 正确顺序，异常回退 MAX）。
- 本地 `appendHeaderFooter(title, parts)`：XmlPullParser 读 `w:t`、`w:tab`、`w:br`/`w:cr`，段落结束换行；同 part 多段保留行；trim 后空 part 跳过；畸形 part 单独 catch 不影响正文。输出在正文/批注之后、脚注/尾注之前：
  ```
  —— 页眉 ——
  Quarterly report header

  —— 页脚 ——
  Confidential footer
  ```
  无页眉/页脚或空文字时不追加任何区。
- 真机：python-docx `Document` 默认 section → `section.header.paragraphs[0].text = 'Quarterly report header'`、footer `'Confidential footer'`，正文 `Body text for header footer probe.` →右栏打开 dump：
  `Body text for header footer probe.\n\n—— 页眉 ——\nQuarterly report header\n\n—— 页脚 ——\nConfidential footer`
  截图 `docs/reference/android-screens/docx-header-footer-preview-1080.png`；删 Host probe（exists_after=False）重启后 `node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 123 单测不变（XML集成无新增 JVM 单测）、assembleDebug/lintDebug通过。
- 限制：不解析 `w:instrText` 字段（PAGE、NUMPAGES、日期域可能缺失）；仅 text/tab/br，页眉内表格/图片/形状未支持；不区分首页/奇偶页/链接前一节，会按 entry 全部列出；顺序按文件编号非文档节引用顺序；不输出页眉页脚与正文的版面关系，只在末尾文本区显示。
