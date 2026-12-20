# read_image 工具结果结构调查（第 125/140 轮，第 126 轮已接实现）

> 后续：v0.235.0 已用 `session/attachment` 读到附件并显示图片，详见 `READ_IMAGE-PREVIEW.md`。本文保留为最初 schema 调查记录。

## 目的

gap-tools 仍写「read_image 图像结果」未做。先查清 host 记录里 read_image 的结果 schema，再决定 App 侧怎么接。

## 证据（参考 host 的会话记录）

- 参考 host 的会话存储在 `.tmp/dsh-ref-home/sessions/<cwd>/<session>/session.v4.jsonl.zstd`（zstd 可用 Node 24 的
  `zlib.zstdDecompressSync` 读取）。会话 `session-2c6bc2d8-...` 里 `tool/call` 的 `data.name = "read_image"`，
  arguments 为 `{"file_path":"...\\refs\\home.png"}`。
- 对应 `tool/result` 的 `data.message.content` 有 **2** 个 part：
  1. `{type:"text", text:"<path>…home.png</path>\n<type>image</type>\n<content>\nimage/png image, 1170x2532 px, 221976 bytes\n</content>"}`；
  2. `{type:"image", attachment:{attachmentId:"sha256:d23b36…", mediaType:"image/png", bytes:221976, width:1170, height:2532, name:...}}`
     （缩略参数以真实记录为准；不是 inline base64，而是 attachment 引用）。
- 另一个结果同样是 text + image part（500x749 / 17374 bytes / attachmentId sha256:51167a…）。

## 现状与阻塞

- `DshHistoryMapper.kt` 的 `contentText()` 只取 `type=="text"` 的 text 拼接 → 这些 image part 被丢弃；
  `ToolCallDetail` 也没有 attachment 字段。因此工具详情 dialog 里只能看到 text 元数据，**没有图像像素预览**。
- 未找到明显的“按 attachmentId 取 bytes”的 HTTP RPC（已搜 asar 方法名未果）。可能路径：
  (a) 从 text 的 `<path>` 用 `workspaceFilesReadBytes(state.selectedSessionId, path)` 取原文件（需验证该 absolute path
  是否被 workspace scope 接受/文件是否在 workspace 内）；
  (b) 找宿主 attachment 读取 route（尚无证据）。
- 本轮未改代码 / 未猜实现，避免把没有验证的图片路径写进 UI。

## 下一步建议

1. 给 `ToolCallDetail` 加 image attachment 元数据（mediaType/bytes/width/height/attachmentId/originalPath parse）。
2. 选一条可行读取路径验证取到 image bytes；用 `ImageBitmap` 在 ToolDetailsDialog 里展示（加载中/失败提示）。
3. 真机：在参考 host 的测试会话触发一次 read_image（或构造含 image part 的 history fixture），验证 dialog 能显示图片；
   仍需补单测的 content part 解析 helper。
