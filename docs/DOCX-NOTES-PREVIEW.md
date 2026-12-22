# DOCX 脚注 / 尾注文本预览（v0.487.0，第 376/489 轮）

- 继 v0.486 批注后，DOCX 可选 `word/footnotes.xml` / `word/endnotes.xml` 仍被忽略。本轮在 DOCX ZIP 扫描收集这两个可选 entry，正文/表格/批注后追加脚注与尾注文本区。
- `RightSidebarContent` DOCX 分支新增本地 `appendNoteSection(title, bytes, tag)`：
  - XmlPullParser 遍历 `<w:footnote>` / `<w:endnote>`：读取属性 `id`（可带前缀）、`type`；跳过 `type` 存在且不是 `normal` 的条目（separator / continuationSeparator；不会把分隔符文字混入笔记）。
  - 记录条目内 `w:t`、`w:tab`、`w:br`；段落结束加空格、最终 trim 并合并换行；条目文本为空则跳过。
  - 追加格式：`—— 脚注 ——` 换行 `1. First footnote text.`；`—— 尾注 ——` 换行 `2. Final endnote.`（用原始 id 做编号，不重排）。只有真正有内容时才追加，不改变无 notes 文件的预览。
  - 畸形可选 notes part 解析异常被局部捕获，不影响正文/批注显示。
- 真机：python-docx 生成含 `Main body with note markers.` 的 .docx，并向 ZIP 手工追加可选 `word/footnotes.xml`（separator id=-1 + 正常 footnote id=1 `First footnote text.`）与 `word/endnotes.xml`（continuationSeparator id=0 + 正常 endnote id=2 `Final endnote.`）→右栏打开→dump：
  `Main body with note markers.\n\n—— 脚注 ——\n1. First footnote text.\n\n—— 尾注 ——\n2. Final endnote.`
  separator 文本 `separator should skip` / `skip end separator` 均未出现。截图 `docs/reference/android-screens/docx-footnotes-preview-1080.png`；删 Host probe（exists_after=False）重启OK。
- 123 单测不变（XML集成无新 JVM 单测）、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：文本追加在正文/批注末尾，不内嵌到正文引用位置、不做脚注超链接/返回符号/编号格式；continuationNotice 等被跳过；fixture 为手工添加可选 part（未改 [Content_Types]/rels），解析器按 ZIP entry 读取所以真机可验，但该 docx 不一定被 Word 视作完整脚注包；脚注内表格/图片/样式未解析。
## v0.488.0 第 377 轮：正文内脚注/尾注引用标记

- v0.487 只在文末追加脚注/尾注，正文 `<w:footnoteReference>` / `<w:endnoteReference>` 被跳过，读者无法知道注释对应哪句。本轮在 DOCX 主文档 START_TAG 映射加入这两个标签：遍历属性取 `w:id`（`id` 或以 `:id` 结尾），向当前正文/表格单元格追加 `[<id>]`，与文末 `1. …` / `2. …` 的原始 id 编号对应；其它提取路径、notes 解析与 separator 跳过不变。
- 真机：python-docx 生成段落正文，并用 OxmlElement 在 “Body with footnote” 后插入 `w:footnoteReference w:id=1`、在 “ and endnote” 后插入 `w:endnoteReference w:id=2`，末尾 “.”；ZIP 追加含 `Inline footnote text.` / `Inline endnote text.` 的 notes parts →右栏打开 dump：
  `Body with footnote[1] and endnote[2].\n\n—— 脚注 ——\n1. Inline footnote text.\n\n—— 尾注 ——\n2. Inline endnote text.`
  截图 `docs/reference/android-screens/docx-inline-note-refs-1080.png`；删 Host probe（exists_after=False）重启OK。
- 123 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：标记用 `[id]` 文本，不是上标/可点击/可回跳；多引用顺序仍由 XML 遍历；正文表格单元格内标记会参与表格 ` | ` 行；引用与文末条目按原始 id，不重排；批注锚点仍未内联；脚注内的 footnoteRef 占位不输出（正确忽略）。
