# 文件预览：DOCX 文本提取（v0.167.0，第 170 轮）

## 之前

- 第 169 轮只加了 PDF；`docx` 还在 UNVIEWABLE_BINARY_EXTENSIONS → 「该文件为二进制格式，暂不支持预览」。
  gap-files 的 office 文档渲染只剩这一步的起点。

## 实现

- `FilePreviewKind` 新增 `Docx`；`ext == "docx" -> FilePreviewKind.Docx`（在 binary 名单之前）。
  其它 office（xlsx/pptx/odt/ods/odp/doc/xls/ppt 等）仍 Binary unsupported。
- `RightSidebarContent` imports：`android.util.Xml`、`java.io.ByteArrayInputStream`、`java.util.zip.ZipInputStream`、
  `org.xmlpull.v1.XmlPullParser`。
- WorkspaceFilePreview LaunchedEffect 新 `Docx` 分支：
  - `workspaceFilesReadBytes(scopeId,path)` → `ZipInputStream` 找 entry（`name.replace('\\','/') == "word/document.xml"`，
    兼容 Windows 创建 zip 的反斜杠；由 PowerShell Compress-Archive 生成的探针 zip 证实是 `word\document.xml`）；
  - `Xml.newPullParser()` 关 namespaces，逐事件：START_TAG localName `t` → append `parser.nextText()`；`tab` → `\t`；
    `br`/`cr` → `\n`；END_TAG `p` → `\n`；最后 `trimEnd('\n')`；`loadedText` 设提取文本，`eof=true`，`nextOffset=1`；
  - log `DshFiles: workspaceFiles/docx preview ok: <path> bytes=390 chars=43`；缺 document.xml/异常 → error（读取 Word 文档失败：…）。
  - 渲染分支（Binary 分支之前）：小字 `Word 文档 · 提取文本` + 提取的 `loadedText`（空 → `(空文档)`，12sp/18sp labelSecondary）。
- 单测 `FilePreviewKindTest`：把 report.docx 例改为 report.xlsx（仍 Binary）；新增 `pdfAndDocxHaveDedicatedPreviewKinds`
  （guide.pdf/A.PDF → Pdf，report.docx/A.DOCX → Docx）→ 43 条变 44 条，全部通过。

## 真机验证（emulator-5556，参考 host）

1. PowerShell `System.IO.Compression.ZipFile.CreateFromDirectory` 生成 390 字节探针 `docx-probe.docx`（仅 `word/document.xml`：
   3 个 w:p：Hello DSH DOCX! / 第二段：Word 文本提取测试。/ Third + line）→ 写 host 工作区根。
2. 安装重启 → 右栏 → 工作区文件 → 搜索图标 → 输入 docx（空格提交）→ 结果 `docx-probe.docx @[105,316][375,356]` → 点 200,336。
3. log `DshFiles: workspaceFiles/docx preview ok: docx-probe.docx bytes=390 chars=43`。
4. UI dump：标题 `docx-probe.docx @[794,26][1064,74]`、tab `docx-probe.docx`、`Word 文档 · 提取文本 @[42,224][321,266]`、
   正文 `Hello DSH DOCX!\n第二段：Word 文本提取测试。\nThird line @[42,287][485,431]`（三段换行、两 run 拼成 Third line）。
5. 截图 `chat-v147-docx-preview.png`。测试后删除 host 工作区的 `docx-probe.docx`。
6. 44 条单测 + assembleDebug 通过（新增 1 条 FilePreviewKind 单测）。

## 未做 / 限制

- 只抽 `word/document.xml` 的纯文本：**没有**保留加粗/字号/颜色/表格结构、图片、超链接、编号、批注、页眉页脚等；
  只提取 `w:t` 文本与 tab/br/p 换行。
- 只支持 .docx（不是 .doc）；xlsx / pptx / odt 等仍是不支持二进制；无密码/损坏 docx 的专门处理。
- 大文档整文件读入、无分页/搜索/复制按钮；没有把 docx 和 PDF 的临时文件/缓存清理。
