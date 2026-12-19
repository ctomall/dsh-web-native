# 文件预览：PDF 渲染（Android PdfRenderer）（v0.166.0，第 169 轮）

## 之前

- `FilePreviewKind` 只有 Image / Svg / Binary / Text；`.pdf` 不在 image/svg/binary 名单里 → 掉进 Text，会当文本乱码。
  office（docx/xlsx/pptx 等）仍在 UNVIEWABLE_BINARY_EXTENSIONS → 「二进制格式，暂不支持预览」。gap-files 的 office/pdf 文档渲染。

## 实现

- `FilePreviewKind` 新增枚举值 `Pdf`；`filePreviewKind(path)`：`ext == "pdf" -> FilePreviewKind.Pdf`（在 binary 名单之前判断）。
- `RightSidebarContent` 新增 imports：`android.graphics.pdf.PdfRenderer`、`android.os.ParcelFileDescriptor`、
  `androidx.compose.ui.platform.LocalContext`、`java.io.File`。
- `WorkspaceFilePreview`：`val previewContext = LocalContext.current`；`pdfPages: List<ImageBitmap>`（remember(path)）。
  - LaunchedEffect 新增 `previewKind == Pdf` 分支：`workspaceFilesReadBytes(scopeId, path)` → 写临时文件
    `cacheDir/dsh-pdf-${path.hashCode()}.pdf` → `PdfRenderer(pfd)`；pageCount；`minOf(pageCount,10)` 页；
    每页 `renderer.openPage(i)` → 1.5× 尺寸的 ARGB_8888 Bitmap（白底）→ `page.render(bitmap, null, null, RENDER_MODE_FOR_DISPLAY)`
    → `bitmap.asImageBitmap()`；`imageMeta = "PDF $pageCount 页 · 显示前 ${pdfPages.size} 页 · N 字节"`；
    log `DshFiles: workspaceFiles/readBytes pdf ok: <path> bytes=… pages=… rendered=…`；异常 → error（读取 PDF 失败：…）。
  - 渲染分支：`previewKind == Pdf` → 若 pdfPages 非空，Column(spacedBy 12dp) 逐页 `Image(bitmap, contentDescription="PDF 第 N 页",
    ContentScale.FillWidth, fillMaxWidth)`；下方显示 imageMeta；空则「无法渲染 PDF」。
  - 原 Image/Svg、Binary、Text 分支不变；office 仍走 Binary 的 unsupported 文案。

## 真机验证（emulator-5556，参考 host）

1. Node 生成最小 1 页 PDF（589 字节，Helvetica 28pt，内容「Hello DSH PDF!」，含正确 xref）：写进 host 工作区根 `pdf-probe.pdf`。
2. 安装重启 → 右栏（1011,66）→「工作区文件」→ 搜索图标（1027,150）→ EditText 输入 `probe`（空格提交）→ 结果
   `pdf-probe.pdf @[105,470][327,510]` → 点 200,490。
3. log `DshFiles: workspaceFiles/readBytes pdf ok: pdf-probe.pdf bytes=589 pages=1 rendered=1`。
4. UI dump：`pdf-probe.pdf @[842,26][1064,74]`、tab `pdf-probe.pdf`、`DESC=PDF 第 1 页 @[42,224][1038,793]`、
   `PDF 1 页 · 显示前 1 页 · 589 字节 @[42,814][479,856]`；截图可见白底页上的「Hello DSH PDF!」。
   截图 `chat-v146-pdf-preview.png`。
5. 测试后已删除 host 工作区的 `pdf-probe.pdf`（探针文件）。
6. 43 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 只支持 PDF；docx / xlsx / pptx / odt 等 office 仍是「二进制格式，暂不支持预览」。
- PDF 只渲染前 10 页（一次加载全部页面位图到内存）、1.5x 固定缩放；无逐页翻页/缩放/文字选择/加密 PDF 处理。
- 临时 PDF cache 文件名用 path.hashCode()（可能碰撞、不清理）；未测多页/损坏/加密 PDF；1.5x bitmap 可能对 A4 大页内存较大。
