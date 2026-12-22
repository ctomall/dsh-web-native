# DOCX 批注文本预览（v0.486.0，第 375/488 轮）

- 之前 DOCX 只读 `word/document.xml`（且在 Zip 扫描找到它后立即 break），`word/comments.xml` 的批注完全忽略。
- `RightSidebarContent` DOCX 路径：
  - ZIP 扫描不再 break，继续读完整包；收集 `word/document.xml` 和可选 `word/comments.xml`；缺少 document.xml 仍报错。
  - 正文提取（段落/表格行）后，解析 comments.xml 的 `<w:comment w:author="...">` 及其中 `w:t`、`w:tab`、`w:br`：每个 comment 的段落以空格连接，输出到正文后：
    `—— 批注 ——` 换行 + 每行 `作者：评论文本`；空评论文本跳过；无 comments.xml 时输出与之前完全一致。
  - 名称空间关闭模式下属性名可能带前缀 `w:author`：遍历属性名匹配 `author` 或以 `:author` 结尾，而非直接 `getAttributeValue(null,"author")`。
  - 批注区前正文归一为 trimEnd('\n') + `\n\n`，避免上次实现多出的连续空行。
- 真机：bundled python-docx 1.2 `Document.add_comment(run, text, author)` 生成 `docxcommentsprobe.docx`（Reviewed sentence. Alice：Check this wording；Second paragraph. Bob：Second note）→右栏搜索打开→dump：
  `Reviewed sentence.\nSecond paragraph.\n\n—— 批注 ——\nAlice：Check this wording\nBob：Second note`
  首版 author 字段为空（带前缀属性名未匹配），修正属性遍历及批注前空行后重装复验。截图 `docs/reference/android-screens/docx-comments-preview-1080.png`；删 Host probe（exists_after=False）重启OK。
- 123 单测不变（XML集成无新增 JVM 单测）、assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：批注追加到末尾按文件 XML 顺序，不嵌入评论锚点行内；不显示解决状态/日期/回复线程/作者缩写/批注编号；`w:commentReference` 文本仍不显示编号；脚注/尾注仍未支持。
