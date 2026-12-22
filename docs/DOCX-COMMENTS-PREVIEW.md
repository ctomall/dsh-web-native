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
## v0.489.0 第 378 轮：批注正文锚点 [批注id]

- v0.486 批注仅在文末列作者+文本，正文的 `w:commentReference` 被忽略，无法对应哪句。本轮主文档 START_TAG 新增 `commentReference`：读 `w:id`，在当前正文或表格单元后追加 `[批注<id>]`（`commentRangeStart/End` 不输出，避免重复）。
- comments.xml 解析同时读取 `w:comment w:id`（不再在找到 author 后提前 break，id/author 均按带前缀属性匹配），文末每条改为：`[批注0] Alice：…`，与正文标记用同一原始 id。
- 真机：python-docx `add_comment` 生成两条批注 `docxcommentrefsprobe.docx` →右栏打开 dump：
  `Reviewed sentence.[批注0]\nSecond paragraph.[批注1]\n\n—— 批注 ——\n[批注0] Alice：Check this wording\n[批注1] Bob：Second note`
  截图 `docs/reference/android-screens/docx-comment-anchors-1080.png`；删 Host probe（exists_after=False）重启OK。
- 123 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：标记为纯文本非上标/可点击；只有 commentReference 位置有标记，不显示覆盖范围；原 id 编号，不重排/不简化解决状态；无批注的 DOCX 输出不变；若评论参考位于正文外（例如页眉/页脚）仍不解析。
## v0.510.0 第 399 轮：批注 initials / date 元数据

- v0.486 起批注行只有 `[批注id] 作者：文本`；Word comments.xml 的 `w:initials`、`w:date` 被忽略。本轮 commentsParser 在 START comment 同时读取 `initials` 与 `date`（与 author/id 一样兼容带前缀属性名）；输出作者后如元数据非空追加 `（initials，date）`，再 `：` 文本。两项均无时保持旧格式。
- 真机：python-docx `add_comment(run,text='note',author='Alice',initials='AL')` 生成 `w:comment w:id="0" w:author="Alice" w:initials="AL" w:date="2026-12-22T19:28:33Z"` →安装 build →右栏打开 docxcommentattrs-probe.docx dump：
  `hello[批注0]\n\n—— 批注 ——\n[批注0] Alice（AL，2026-12-22T19:28:33Z）：note`
  截图 `docs/reference/android-screens/docx-comment-metadata-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：直接显示原始 ISO UTC 时间，不做本地时区/相对时间/日期格式翻译；仅 initials/date；不显示 resolved 状态/回复线程/点赞等扩展属性；只列文本批注，仍不嵌入正文锚点之外的位置（正文锚点见 v0.489）。
