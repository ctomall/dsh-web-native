# Composer 附件上传：fileUploads/upload → session/prompt file receipt（v0.156.0，第 159 轮）

## 之前

- Composer「+」只把 `@` 插进 draft（`onAttachClick = { ui = ui.withDraft(ui.draft + "@") }`），没有附件上传（gap-composer）。

## Host API（app.asar 描述符）

- `fileUploads/upload`（direct，scope agent wire `agentId`）：参数 `{agentId, request:{data: string(base64 全量字节), name?: string}}` →
  `{receiptId, file:{attachmentId,name,bytes}}`。
- `session/prompt` 的 `content` 可为数组：`{type:"text",text}`、`{type:"file",receiptId}`、`{type:"image",mediaType,data,name}`。
  file 附件用上传返回的 receiptId（只在该 Agent scope 有效）。

## 实现

- `DshApiClient.sessionPrompt(sessionId, text, attachmentReceiptIds: List<String> = emptyList())`：
  content 先放 text（若非空白）再逐个 `{type:"file", receiptId}`；旧调用不变（默认空列表）。
- 新 `fileUploadBase64(agentId, base64, name)` → `fileUploads/upload`（args 里 agentId+request）；解析 receiptId/name/bytes/attachmentId；
  新 data class `DshUploadReceipt(receiptId, name, bytes, attachmentId)`。
- `ChatScreen`：
  - state `pendingUploads: List<DshUploadReceipt>`、`uploadBusy`、`uploadNotice`；`LaunchedEffect(ui.selectedSessionId)` 清空；
  - `rememberLauncherForActivityResult(ActivityResultContracts.GetContent())`；「+」`onAttachClick` 改为
    `if (!uploadBusy) uploadFilePicker.launch("*/*")`（不再插 @；@ mention 仍可手输 @ 触发）；
  - 选中文件：`contentResolver.openInputStream(uri).readBytes()`（IO）；>20MB 报错；`OpenableColumns.DISPLAY_NAME` 取文件名 →
    `Base64.encodeToString(bytes, Base64.NO_WRAP)` → `fileUploadBase64(sid, …)` → `pendingUploads += receipt`；
    log `DshUpload: fileUploads/upload ok receipt=… name=… bytes=… attachment=sha256:…`；失败 `上传失败：…`；
  - `PendingUploadsRow` 在 ChatComposer 顶部：`附件 <name> <bytes> B  ×`，可点 × 移除；busy 显示「正在上传附件…」；notice 红字；
  - 发送：`ChatComposer.hasPendingUploads = pendingUploads.isNotEmpty()` 经 InputBar → ComposerCard 让「发送」在只有附件时可点；
    条件改为 `text.isNotEmpty() || pendingUploads.isNotEmpty()`；调用 `sessionPrompt(sid, text, receipts)`；成功后清空 pendingUploads；
    log `DshBackend: session/prompt ok: <sid> attachments=1`。

## 真机验证（emulator-5556，参考 host）

1. `adb push` `upload-probe.txt`（21 bytes）到 `/sdcard/Download/upload-probe.txt`；安装重启（当前会话 session-57eb…）。
2. 点 composer「+」（desc 添加文件或调用指令 [84,2238][126,2280]）→ 系统 DocumentsUI（GetContent "*/*"）打开；
   从抽屉「下载」→ 看到 `upload-probe.txt` → 点它。
3. 返回 App：log `DshUpload: fileUploads/upload ok receipt=e4c6a1e5-… name=upload-probe.txt bytes=21 attachment=sha256:0f642f83…`；
   UI dump `附件 @[68,1976][127,2018]`、`upload-probe.txt @[143,1973][853,2021]`；发送按钮仍可点（hasPendingUploads）。
4. **不输文字直接点发送** → log `DshBackend: session/prompt ok: session-57eb… attachments=1`；pending row 消失；随后
   `session/page ok records=125 mapped=38` 等刷新；数秒后模型回复（UI dump）「收到文件 upload-probe.txt，内容为：…」/「已读取文件等」；
   截图 `chat-v138-attachment-upload.png`。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 「+」直接打开文件选择器（没有 + 菜单）；@ mention 只能手输触发；没有图片 image 类型的单独处理（都走 file receipt）。
- 一次选择单文件（可重复选多个）；没有上传进度百分比；客户端仅限制 >20MB；pending 只在本地 state（切会话/重启丢失）；
- 没做发送前的附件预览/下载；没验证 receipt 过期/跨会话；也没有测从「最近/其他应用」选择。
