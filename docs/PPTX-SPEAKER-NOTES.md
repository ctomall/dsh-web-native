# PPTX 演讲者备注文本预览（v0.467.0，第 356/469 轮）

- 之前 PPTX 提取只读 `ppt/slides/slideN.xml` 的标题/文本框/表格文本，忽略演讲者备注（notes slides）。
- PPTX ZIP 解析新增：
  - `ppt/slides/_rels/slideN.xml.rels` 关系 → 找 `Type` 以 `/notesSlide` 结尾的目标 `Target`；
  - `ppt/notesSlides/notesSlide*.xml` 存入 map；Target 归一化去掉 `../`、确保 `ppt/` 前缀并与实际 entry 匹配，得到 slideNumber→notesPath。
- 对每个有备注的 slide，在幻灯片正文与空行后输出：
  `—— 备注 ——` 换行 + notes 文本。
  - 只提取备注 shape 中的 `a:t` / `a:br`，多个段落/形状以换行分隔；跳过 `p:ph type` 非 `body` 的占位符（如 `sldNum` 页码、header/footer/日期），因此不会混入备注页码；没有备注的幻灯片不输出备注区。
- 真机：python-pptx 生成 `pptxnotesprobe.pptx`：slide1 标题 Notes Slide，备注两行 `Speaker note line1` / `line2`；slide2 标题 Second Slide 无备注。右栏搜索打开→dump：
  `—— 幻灯片 1 ——\nNotes Slide\n\n—— 备注 ——\nSpeaker note line1\nline2\n—— 幻灯片 2 ——\nSecond Slide`
  截图 `docs/reference/android-screens/pptx-speaker-notes-1080.png`；删 Host probe（exists_after=False）重启OK。
- 总单测保持112（XML关系/备注UI集成无新增纯函数单测）；assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只支持标准 notesSlide rel 关系，不支持备注母版/页眉页脚/批注；非 body 的额外文本形状可能被过滤或包含；不保留字体/富文本样式，全部纯文本。
