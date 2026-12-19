# 文件预览：HEIC / HEIF / AVIF 交给系统 BitmapFactory 解码（v0.137.0，第 140 轮）

## 之前

- `FilePreviewKind` 把 `heic/heif/avif` 列在「unviewable binary」里 → 显示「该文件为二进制格式，暂不支持预览。」
- 实际 Android 平台解码器：HEIF API 26+、AVIF API 31+；本项目 minSdk 26 / target 36，模拟器 Android 16 两者都能解。

## 实现（FilePreviewKind.kt）

- `IMAGE_EXTENSIONS` 加入 `heic`、`heif`、`avif`；从 `UNVIEWABLE_BINARY_EXTENSIONS` 移除这三项（tiff/tif 保留 Binary）。
- `filePreviewKind` 判定规则不变（先 IMAGE_EXTENSIONS）。解码仍走既有 `BitmapFactory.decodeByteArray`；解码失败会显示
  「无法解码图片」或「读取文件失败：无法解码图片」（`bitmap == null` → error「无法解码图片」）。
- `FilePreviewKindTest.imageSuffixesUseTheImagePreview` 增加 `photo.heic`、`photo.HEIF`、`next.avif` 断言（43 单测不变，只加断言）。

## 真机验证（emulator-5556，参考 host，cwd=default-workspace）

1. Pillow 生成 `__aviftest.avif`（804 bytes，160×100，蓝底黄圆 AVIF 字）→ 右栏文件列表顶部 → 点开：
   log `workspaceFiles/readBytes ok: __aviftest.avif bytes=804`；
   UI dump `图片预览：__aviftest.avif`、`804 字节 · 160×100`；截图 `chat-v127-avif-preview.png`。
2. pillow-heif 生成 `__heictest.heic`（864 bytes，150×90）→ 返回列表 → 点开：
   log `workspaceFiles/readBytes ok: __heictest.heic bytes=864`；UI `图片预览：__heictest.heic`、`864 字节 · 150×90`；
   截图 `chat-v127-heic-preview.png`。
3. 两个测试文件已删除。43 条单测 + assembleDebug 通过。

## 未做 / 限制

- 解码完全依赖系统 BitmapFactory：API 26–30 设备上的 AVIF 很可能解码失败（会显示无法解码图片），没有自带解码库回退。
- TIFF 仍 Binary；office/pdf 仍不支持。HEIC/AVIF 的动图/多帧未处理。
