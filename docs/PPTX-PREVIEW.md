# 文件预览：PPTX 幻灯片文本提取（v0.168.0，第 171 轮）

## 之前

- PDF 已用 PdfRenderer；DOCX 已抽 word/document.xml 文本；`.pptx` 仍在 UNVIEWABLE_BINARY_EXTENSIONS → 二进制不支持。

## 实现

- `FilePreviewKind` 新增 `Pptx`；`ext == "pptx" -> FilePreviewKind.Pptx`（在 binary 名单之前）。
- `WorkspaceFilePreview` LaunchedEffect 新 Pptx 分支：
  - `workspaceFilesReadBytes(scopeId,path)` → ZipInputStream 里遍历 `ppt/slides/slideN.xml`（name 先 replace('\\','/')），
    用 `slideN` 的整数 N 放 map；空 → error `PPTX 缺少幻灯片`；
  - 按 `slides.toSortedMap()` 顺序：先 `—— 幻灯片 N ——\n`，每张 slide XML 用 `Xml.newPullParser()`（namespaces 关）：
    START_TAG localName `t` → `parser.nextText()` append；`tab` → `\t`；`br` → `\n`；END_TAG localName `p` → `\n`；每页末尾再 `\n`；
  - `loadedText = trimEnd('\n')`；eof=true；log
    `DshFiles: workspaceFiles/pptx preview ok: <path> bytes=… slides=2 chars=85`；异常 → `读取 PowerPoint 文档失败：…`。
- 渲染分支（Docx 后、Binary 前）：小字 `PowerPoint 文档 · 提取文本` + 提取的 loadedText（空 → `(空演示文稿)`）。
- `FilePreviewKindTest.pdfAndDocxHaveDedicatedPreviewKinds()` 追加 Pptx 断言（talk.pptx/A.PPTX）→ 仍 44 条单测全过。

## 真机验证（emulator-5556，参考 host）

1. PowerShell 写 `ppt/slides/slide1.xml`（2 段：Hello DSH PPTX! / 第一页第二段：PowerPoint 文本提取。）与
   `slide2.xml`（第二张幻灯片 Slide 2 text.），`ZipFile.CreateFromDirectory` → 748 字节 `pptx-probe.pptx` 到 host 工作区根。
2. 安装重启 → 右栏 → 工作区文件 → 搜索框（Gboard 中文把 `pptx` 变成 品牌同学，清空后改搜 `probe`）→ 结果列表见
   `pptx-probe.pptx @[105,470][361,510]` → 点 200,490。
3. log `DshFiles: workspaceFiles/pptx preview ok: pptx-probe.pptx bytes=748 slides=2 chars=85`。
4. UI dump：文件名 `pptx-probe.pptx`、tab、`PowerPoint 文档 · 提取文本 @[42,224][407,266]`；
   正文 `—— 幻灯片 1 ——\nHello DSH PPTX!\n第一页第二段：PowerPoint 文本提取。\n\n—— 幻灯片 2 ——\n第二张幻灯片 Slide 2 text.`
   （逐页顺序、段落换行正确）。
5. 截图 `chat-v148-pptx-preview.png`。测试后删除 host 工作区的 `pptx-probe.pptx`。
6. 44 条单测 + assembleDebug 通过（断言追加，不新增测试数）。

## 未做 / 限制

- 只抽 `<a:t>` 纯文本 + 段落换行：无版式、占位符、表格、图片、图表、演讲者备注（ppt/notesSlides）、母版；
- 只读 `ppt/slides/slideN.xml`（不读 rels/presentation 顺序；按 N 数字排序）；不支持 .ppt；xlsx 仍是 Binary；
- 整 pptx 读入内存，所有 slide 文本拼成一个字符串，无分页/搜索/复制；未测真实 PowerPoint 导出的复杂文件或加密文件。
