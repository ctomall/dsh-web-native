# 文件预览：SVG 矢量图渲染（v0.133.0，第 136 轮）

## 之前

- `filePreviewKind`: png/jpg/jpeg/gif/webp/bmp → Image（BitmapFactory）；tiff/heic/avif 等 → Binary「暂不支持」；其它 → Text。
- `.svg` 不在任何集合 → 按文本读出来显示 XML 源码（不是预览）。

## 实现

- `app/build.gradle.kts` 加依赖 `com.caverock:androidsvg-aar:1.4`。
- `FilePreviewKind` 新增 `Svg`（enum: Image, Svg, Binary, Text）；`SVG_EXTENSIONS = setOf("svg")`；
  `filePreviewKind` 先判 Image 再判 Svg 再 Binary。`FilePreviewKindTest` 新增 `svgUsesTheSvgPreview`（logo.svg / A.SVG）。
- `RightSidebarContent.kt`：
  - 读取分支条件 `Image || Svg` → `workspaceFilesReadBytes`（multipart）→ Image 走 BitmapFactory，Svg 走 `decodeSvgBitmap(file.data)`；
    失败 error = 「无法解析 SVG」；
  - `decodeSvgBitmap(bytes)`: `String(bytes, UTF_8)` → `com.caverock.androidsvg.SVG.getFromString` → 取 `documentWidth/documentHeight`
    （无效则 512×3/4），clamp 1..2048 → `Bitmap.createBitmap(w,h,ARGB_8888)` → 设 document 宽高 → `renderToCanvas(Canvas)`；
    log `DshFiles: svg decoded: 200x120`；异常 log 并返回 null。
  - 渲染分支条件 `Image || Svg`，沿用原 Image + meta 显示（`图片预览：…` 描述、`<字节> · WxH`）。
  - imports: Bitmap / Canvas。

## 真机验证（emulator-5556，参考 host，cwd=default-workspace）

1. 创建 `__svgtest.svg`（200×120：blue rect + yellow circle + 白色 SVG 字；263 bytes）。
2. 右侧边栏 → 工作区文件（列表顶部 __svgtest.svg）→ 点开：
   log `DshFiles: svg decoded: 200x120`、`workspaceFiles/readBytes ok: __svgtest.svg bytes=263`；
   UI dump：`图片预览：__svgtest.svg`、`263 字节 · 200×120`。截图 `chat-v125-svg-preview.png`
   （实际渲染区域 440..639 × 135..254 = 200×120 px 的位图，蓝底/黄圆/SVG 可见）。
3. 清理 `__svgtest.svg`；**43 条**单测（42+1）全过，assembleDebug 成功。

## 未做 / 限制

- SVG 渲染用 AndroidSVG 1.4：无动画/无外部资源加载（不会去网上下图片/字体），仅静态 SVG；
  位图按 documentWidth/Height 像素出图（此例 200×120 在截图上显示为 200×120px，没被放大到整宽——沿用原 Image fillMaxWidth 的测量行为）；
  没有缩放/平移。
- tiff/heic/avif、office/pdf 仍不支持（Binary 占位）。
