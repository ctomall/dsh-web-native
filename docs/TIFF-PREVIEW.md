# 文件预览：基础 TIFF（v0.276.0，第 166/180 轮）

## 改动

- `FilePreviewKind`：`tif`/`tiff` 从 unviewable binary 移到 Image preview。
- 新增 `ui/panels/TiffDecoder.kt`：纯 Kotlin 基础 TIFF 解析，返回 `TiffImage(width,height,pixels:IntArray ARGB)`：
  - little/big endian classic TIFF（II/MM + magic42），IFD 取所需 tags（宽高/BitsPerSample/Compression/Photometric/StripOffsets/
    SamplesPerPixel/RowsPerStrip/StripByteCounts/PlanarConfig）。
  - 支持未压缩（compression=1）、8-bit、chunky（planar=1）的 grayscale（1/2 samples）与 RGB（3/4 samples，第4当alpha）；
    strip 按 offsets/counts 顺序拼 raw 转换为 ARGB IntArray。
  - 其余（压缩、float、CMYK、planar separate、损坏）返回 null → 右侧预览走现有“无法解码图片”错误。
- `RightSidebarContent` 图片预览：先 BitmapFactory.decodeByteArray，失败且扩展名 tif/tiff 时 `decodeTiffArgb` → `Bitmap.createBitmap(...)`。
- 新单测 `TiffDecoderTest`：little-endian 2x1 RGB 未压缩 strip 解码像素校验；截断/压缩 TIFF 返回 null；合计 **56 单测**。

## 验证 / 限制

- 56 单测、assembleDebug 通过；本次**未**做真机 TIFF 文件预览（未在 host workspace 放 TIFF，也未安装新包走 UI），只验解析单测/编译。
- 不支持 LZW/Deflate/JPEG 压缩、CMYK、浮点、tiled、planar separate、orientation 旋转；不保证多页 TIFF（第一页 IFD 为主）。
- 不是完整文档排版渲染器；xls 等旧 Office 仍未做。
