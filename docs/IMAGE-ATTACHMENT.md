# Composer 图片附件：session/prompt inline image（v0.160.0，第 163 轮）

## 之前

- 第 159 轮所有附件都走 `fileUploads/upload` → `{type:"file", receiptId}`；gap-composer 的「image 类型附件单独处理」缺失。
- `session/prompt` 的 content 允许 `{type:"image", mediaType(png/jpeg/webp/gif), data(base64), name?}`；`commands/execute` 的
  `submittedAttachments` 也允许 image。

## 实现

- `DshApiClient`：新 `DshInlineImage(mediaType, data, name="")`；
  `sessionPrompt(sessionId,text,attachmentReceiptIds,inlineImages)` 在 text/file 之后追加
  `{type:"image",mediaType,data,name?}`；`commandsExecute(..., inlineImages)` 往 submittedAttachments 追加同样 image 项。
- `ChatScreen`：新 state `pendingImages: List<DshInlineImage>`（切会话清空）。
  选文件时：`contentResolver.getType(uri).lowercase()`（`image/jpg`→`image/jpeg`），MIME ∈ {image/png,image/jpeg,image/webp,image/gif}
  → `Base64.NO_WRAP` 的 base64 直接放进 `DshInlineImage` → `pendingImages +=`，log
  `DshUpload: image inline staged name=… mediaType=… bytes=…`；否则走原 fileUpload receipt 分支。
- `PendingUploadsRow(uploads, images, busy, notice, onRemove, onRemoveImage)`：每条 image 显示 `图片` + name + `png <data.length*3/4> B` + ×；
  `ChatComposer(pendingImages, onRemoveImage)`；显示条件 & `hasPendingUploads` 都含 pendingImages。
- onSend：条件加 `pendingImages.isNotEmpty()`；`val images = pendingImages.toList()`；命令/普通 prompt 都传 images；
  log `sessionPrompt … images=${images.size}`；成功后 pendingUploads 与 pendingImages 都清空（失败保留 pending）。
- 失败时（模型不支持图片）走原 catch：`if (ui.draft.isBlank()) ui = ui.withDraft(text)` 不恢复 pending。

## 真机验证（emulator-5556，参考 host）

1. push `10-right-terminal.png` → `/sdcard/Download/image-probe.png`（26,437 B）。
2. 安装重启 → plus → 添加附件（选择文件）→ 下载 → 点 image-probe.png：
   log `DshUpload: image inline staged name=image-probe.png mediaType=image/png bytes=26437`；
   UI dump `图片` / `image-probe.png` / `png 26439 B`（data.length*3/4 估算）。
3. 空文本点发送（当前模型 DeepSeek-V4-Pro）→ log
   `session/prompt failed: IOException: DSH error: {"code":"session\/attachment-invalid","message":"Model \"deepseek-v4-pro\" does not support image input.","details":{"reason":"MODEL_DOES_NOT_SUPPORT_IMAGES"}}`
   → pending 行保留（未清空）。
4. 点 model trigger → 菜单 `DeepSeek-V4.1-Flash` / `DeepSeek-V4-Pro` → 选 Flash → 再点发送：
   log `DshBackend: session/prompt ok: session-57eb… attachments=0 images=1` → projections/page 刷新 records=150；
   模型回复（dump）：`[model changed: … deepseek-flash]`、`目前没有附带具体指令。需要我对这张图片做什么吗？比如提取界面元素、写一份前端还原、或者排查界面显示问题，告诉我即可。`
   截图 `chat-v140-image-attachment.png`。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 仅 png/jpeg/webp/gif 的 MIME；其他图片类型仍走 file receipt。
- 图片在整个 base64 字符串里（内存大），只有 20MB 客户端上限；无缩略图/预览/压缩；没有 image 的流式进度。
- 当前会话模型已从 deepseek-v4-pro 切到 DeepSeek-V4.1-Flash（测试图片需要），未恢复。
- 图片直接塞进 session/prompt；未单独真测 commands/execute + image，未验证多张图片/与文件混合的顺序。
