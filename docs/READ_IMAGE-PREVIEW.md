# read_image 工具结果图片预览（v0.235.0，第 126/140 轮）

## 改动（接续第 237 轮 schema 调查 READ_IMAGE-RESEARCH.md）

- `DshModels.kt`：新增 `DshImageAttachment(attachmentId, mediaType, bytes, width, height, name, path)`。
- `DshHistoryMapper.kt`：`contentImages(content, resultText)` 解析 `tool/result.message.content` 的 `type=="image"` part 的
  `attachment` 对象；path 从同结果 text 的 `<path>…</path>` 解析。`ToolCallDetail.images` 携带（默认空）。
- `ChatUiState.kt`：`ToolCallDetail` 新 `images` 字段。
- `DshApiClient.kt`：新增 `sessionReadAttachment(sessionId, ref): ByteArray`：
  POST `/api/session/attachment`，参数必须是 **`{request:{sessionId, attachment:{attachmentId, mediaType, bytes, width, height(,name)}}}`**；
  响应 value.data 是 base64 → `Base64.decode` 得 bytes。首次曾传顶层 `{sessionId,attachment}`，host 报
  `gateway/arguments-invalid: missing "request"; unexpected "sessionId","attachment"`，已修成 request 包裹。
- `ChatScreen.kt`：`connection/scopeId` 从 `TimelineContent` → `ProcessSummaryRow` → `ToolDetailsDialog` → `ToolCallDetailCard`；
  新 `ToolImagePreview` 在 `LaunchedEffect` 调 `sessionReadAttachment` → `BitmapFactory.decodeByteArray(...).asImageBitmap()` →
  `Image(bitmap, contentDescription="工具图片 …", Modifier.fillMaxWidth().heightIn(max=220.dp), ContentScale.Fit)`；
  有「正在加载图片…」/「图片加载失败：…」状态；每张 attachment 一个预览。

## 真机验证（emulator-5556，light/font1.0/1080x2400）

1. 把参考图 `home.png` 复制为 workspace 根 `home`（无扩展名，临时）；重启安装 debug 包。
2. chat 里分三次输入（Gboard 需按词提交）`read image home` → 发送。DSH 执行 read_image（工具详情 4 项：pws/glob/pws/read_image），
   回复描述图片并出现摘要「执行了命令，已搜索代码，已读取文件等」。
3. 点摘要 → dialog，向下滑到 read_image 卡：dump 出现 `read_image @[183,804][386,852]`、
   `DESC=工具图片 f1b3f2d5… @[183,1273][897,1851]`；logcat:
   **`DshTools: session/attachment ok: image/png bytes=26437 decoded=true`**。
4. 截图 `docs/reference/android-screens/read-image-preview.png`：dialog 内 read_image 参数/结果下方真实显示出所读的白色
   移动终端截图（顶部 cmd…/×/+，中间已连接，底部 Esc Tab Ctrl+C ↑↓→ / 输入命令…）。此前只有文字 metadata，现在图片可见。
5. 验证后移除临时 workspace `home` 文件（我们创建的测试副本）；force-stop/start 回 chat。
6. 48 单测 + assembleDebug + lintDebug 通过。

## 未做 / 限制

- 只验证单个 read_image（工具结果 1 个 image part）当前会话；多图、失败/重试、加载中状态未单独截图验证；无图片缩放/lightbox；
  `session/attachment` 仅请求当前 `ui.selectedSessionId`（会话切换/已归档未测）。
- 无新增单测（解析/HTTP/Compose）；`gap-tools` 仍缺每类型独立卡/终端搜索专用视图等，不标全部完成。
