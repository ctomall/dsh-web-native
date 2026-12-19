# 文件字节预览：图片预览 + 二进制占位（v0.111.0，第 114 轮）

## 背景

`workspaceFiles/read` 是按行分页的文本读取；对 PNG 等二进制文件直接 `read` 会得到乱码或失败。
Host 另有 `workspaceFiles/readBytes`：Response 不是普通 JSON，而是 **multipart/form-data**：
- `name="bytes-0"` 的 form part（`application/octet-stream`）= 原始字节；
- `name="metadata"` 的 form part（UTF-8 JSON）= 普通 `server-response` envelope
  （`result.value` 含 `absolutePath / version / bytes / offset / data:null / eof`，
   外层 `attachments:[{path:["data"],codec:"bytes",part:"bytes-0"}]`）。

## 实现

- 新增 `data/DshMultipart.kt`：`parseReadBytesMultipart(contentType, body)` 纯函数。
  以 ISO-8859-1 扫描（1 字符 = 1 字节，位置可回切 byte[]），按 boundary 拆 part，
  读 header 里 `name`；`metadata` 用 UTF-8；`bytes-*` 直接 `copyOfRange`；去掉 delimiter 前的 CRLF。
- `DshApiClient.workspaceFilesReadBytes(scopeId, path, maxBytes?)`：POST `/api/workspaceFiles/readBytes`
  （args `{workspaceFileScopeId, path, options:{range?}}`），不改现有 `rpcResult`；
  content-type 是 multipart 就解析 metadata envelope，否则按普通 JSON 解析错误/结果。
  返回 `DshWorkspaceFileBytes(data, eof, offset, absolutePath, totalBytes)`。
- 新增 `ui/panels/FilePreviewKind.kt`：`filePreviewKind(path)` 返回 Image / Binary / Text。
  图片后缀：png/jpg/jpeg/gif/webp/bmp；二进制后缀沿用参考
  `dsh-client-ui-sidebar-documentpreview` 的 unviewable.ts 列表（视频/音频/压缩包/office/可执行/字体/磁盘镜像/psd 等）。
- `WorkspaceFilePreview`：
  - Image：`workspaceFilesReadBytes` → `BitmapFactory.decodeByteArray` → `Image(bitmap.asImageBitmap())`（ContentScale.Fit，全宽），
    下方显示「字节数 · 宽×高」；`DshFiles` log `workspaceFiles/readBytes ok: … bytes=…`；
    解码失败显示「无法解码图片」；读取失败走既有「读取文件失败：…」。
  - Binary：不发起文本 read，直接显示「该文件为二进制格式，暂不支持预览。」
  - 其它：原文本分页/加载更多逻辑不动。

## 真机验证（emulator-5556，session 2c6…，cwd = default-workspace）

- 临时放 `preview-test.png`（截图 244,496 字节，1080×2400）到工作区根 → 刷新文件列表、滚到该行、点开：
  `DshFiles: workspaceFiles/readBytes ok: preview-test.png bytes=244496`；
  UI dump 出现 content-desc「图片预览：preview-test.png」与「244496 字节 · 1080×2400」；
  截图 `chat-v110-image-preview.png`。
- 临时放 `0-preview-test.zip`（tiny Compress-Archive）→ 点开：UI 显示「该文件为二进制格式，暂不支持预览。」；
  截图 `chat-v110-binary-preview.png`。未发起文本 read。
- 验证后已删除三个临时文件（preview-test.png / preview-test.zip / 0-preview-test.zip）。

## 单测

新增 6 条（总 42）：
- `DshMultipartTest` ×3：metadata+bytes 解析（含 0x89/0x00/0xff 与中文路径）、quoted boundary / 缺 bytes、末尾 CRLF 不混入 bytes。
- `FilePreviewKindTest` ×3：图片后缀、二进制容器、文本/未知后缀。

## 未做 / 限制

- 只做本机 `BitmapFactory` 能解的位图（png/jpg/gif/webp/bmp）；svg、tiff、heic/avif 仍走二进制占位。
- 未做 `workspaceFiles/watch` 自动刷新、文件多标签；未做其它文档渲染（xlsx/docx 等）。
- `readBytes` 暂只按整文件读取（≤ maxFileBytes 32MiB），没有分片/超限 UI 提示；metadata 里的 `version` 未用。
