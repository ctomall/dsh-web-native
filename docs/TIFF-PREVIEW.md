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

- 56 单测、assembleDebug 通过。
- **第167轮补真机预览**：Pillow 生成未压缩 RGB 160×96 `tiffprobe.tif`（46,220 bytes，橙/蓝/DSH TIFF 字样）放到 host `default-workspace` 根，
  安装含 TIFF 解码的新 debug build；右侧边栏→工作区文件→搜索 `tiffprobe`→打开 → dump：
  `图片预览：tiffprobe.tif`（contentDescription）、`46220 字节 · 160×96`；截图 `tiff-preview-1080.png` 可见橙底蓝框与 DSH TIFF 字样。
  测试后已从 workspace 删除 `tiffprobe.tif` 并重启 app。
- 未跑本轮完整 UI 冒烟；新增 TIFF 单测已通过、原有 54 条不变。
- 不支持 LZW/Deflate/JPEG 压缩、CMYK、浮点、tiled、planar separate、orientation 旋转；不保证多页 TIFF（第一页 IFD 为主）。
- 不是完整文档排版渲染器；xls 等旧 Office 仍未做。

## 第 184/200 轮：TIFF 压缩扩展（v0.294.0）

- `TiffDecoder.kt` 新增 compression **8 / 32946 (Deflate/zlib)**（InflaterInputStream）与 **32773 (PackBits)**；
  Predictor tag317：1 无、2 水平差分（按行/通道累加还原）。仍是 8-bit chunky 灰度/RGB。
- 新 `TiffCompressionTest` 2 条：PackBits 2×1 RGB 像素；Deflate+predictor2 两像素还原 → **61 单测**。
- 仅单测/编译验证压缩 TIFF；未在真机放压缩 TIFF 文件；CMYK/JPEG 压缩/LZW/tiled/多页仍不支持。

## 第 185/200 轮：Deflate TIFF 真机验证（v0.295.0）

- Pillow 生成 `tiffdeflate.tif`（160×96 RGB，compression=8，tag317 默认无 predictor，1,112 bytes）放 host default-workspace 根；
  安装 v0.294 新 debug 后右侧边栏→工作区文件→搜索 tiffdeflate→打开：dump `DESC=图片预览：tiffdeflate.tif`、`1112 字节 · 160×96`；
  截图 `docs/reference/android-screens/tiff-deflate-preview-1080.png`。测试后删除 probe 并重启 app。
- PackBits 仍仅单测（未真机）。LZW/JPEG/CMYK/tiled/多页仍不支持。

## 第 215/300 轮：LZW TIFF（compression 5）（v0.325.0）

- `TiffDecoder.kt` 新增 TIFF LZW 解压：MSB-first 9–12位码、CLEAR=256、EOI=257、字典重建/old+first 特例，early change 511/1023/2047；
  接通 compression=5。`TiffCompressionTest` 新增 Pillow `compression=tiff_lzw` 的 4×1 RGB fixture（red/green/blue/yellow）→ **66 单测**。
- 真机：Pillow 生成 160×96 RGB `tifflzw.tif`（2,086B，compression5，无predictor）放host workspace→文件搜索→打开→dump
  `DESC=图片预览：tifflzw.tif`、`2086 字节 · 160×96`；截图 `docs/reference/android-screens/tiff-lzw-preview-1080.png`。已删probe重启。
- 仍缺 JPEG-in-TIFF/CMYK/tiled/多页；LZW 目前只测8-bit chunky RGB/灰度、无predictor（predictor2应也适用但未用LZW组合真机测）；未跑完整ui-smoke。

## 第 232/300 轮：TIFF Orientation tag274（v0.343.0）

- `TiffDecoder.kt` 读取 tag274 orientation 1..8：1 正常；2 水平镜像；3 180°；4 垂直镜像；5 转置；6 顺时针90°；7 transverse；8 逆时针90°；
  对 5..8 交换输出宽高；解码像素后按 source→dest 映射。非法 orientation 返回 null（由现有图片错误态处理）。
- TiffCompressionTest 新增 2×2 RGB orientation6 fixture（A B / C D → C A / D B）→ **71 单测**。
- 真机：Pillow 160×96 加 `tiffinfo={274:6}` 保存，Pillow重开显示96×160；安装新debug后搜索 tifforient.tif 打开 → dump
  `图片预览：tifforient.tif`、`46232 字节 · 96×160`；截图 `docs/reference/android-screens/tiff-orient6-preview-1080.png`。删probe重启。
- 其他 orientation 未逐项真机；仍缺 JPEG/CMYK/tiled/多页。未跑完整ui-smoke。
## 第 306 轮：PhotometricInterpretation 0 WhiteIsZero（v0.418.0）

- `TiffDecoder` 原来对 photometric=0 与1 都直接取样本，WhiteIsZero 会显示反相（白底黑字变黑底白字）；现对 photometric=0 做 `255 - sample` 再转 ARGB（仅 grayscale）。
- `TiffDecoderTest.invertsWhiteIsZeroGrayscaleForDisplay`：2×1 8bit 灰度(像素0,255)→ARGB ffffffff, ff000000；总单测 **79→80**。
- 仍只做灰度 WhiteIsZero；BlackIsZero/RGB/CMYK 的其它 photometric/额外通道未变；无新真机截图（JVM单测验证像素）。
## 第 307 轮：Photometric 3 palette ColorMap（v0.419.0）

- `TiffDecoder` 新增 photometric=3 调色板 TIFF：tag320 ColorMap（3×256 个16bit值）按样本索引0..255映射到 RGB（高8位），样本数必须1、BitsPerSample 全8。
- `TiffCompressionTest.decodesPaletteColorMapIndices`：2×1索引0/1的palette红/绿像素→ARGB ffff0000/ff00ff00；总单测 **80→81**。
- 验证：JVM 81单测、assembleDebug、lintDebug 通过。第310轮真机补验：Pillow 生成 160×96 mode P palette TIFF `tiffpaletteprobe.tif`（17030B，tag262=3，ColorMap768）放 host default-workspace→右栏搜索打开→dump「图片预览：tiffpaletteprobe.tif」「17030 字节 · 160×96」；截图 `tiff-palette-preview-1080.png`；已删 probe 并重启。仍缺 16bit palette、JPEG/CMYK/tiled/多页。
## 第 312 轮：ExtraSamples 关联 alpha 去预乘（v0.424.0）

- `TiffDecoder` 新增 tag338 ExtraSamples：值为1（associated/premultiplied alpha）时输出前将 RGB 去预乘 `c*255/a`（四舍五入、封顶255，a=0时RGB置0），转成 Android ARGB 直通 alpha；值2（unassociated）或缺失保持原样本。
- 新单测 `TiffCompressionTest.unpremultipliesAssociatedAlphaButKeepsUnassociatedSamples`：原色(51,102,153,85)预乘为(17,34,51,85)
  → ExtraSamples=1 得 `0x55336699`；ExtraSamples=2 保持 `0x55112233`。总单测 **82→83**。
- 验证：JVM 83单测/assembleDebug/lintDebug通过；无新真机截图；仍缺 16-bit、JPEG/CMYK/tiled/多页、alpha 仅做8-bit chunky RGBA/灰度。
## 第 315 轮：16-bit 灰度 TIFF（v0.427.0）

- `TiffDecoder` 放宽 BitsPerSample：8-bit 原有路径保留下，新增 samples=1、BitsPerSample=16、photometric=0/1 的灰度；strip 解压/重复逻辑不变，rowBytes 按 `bytesPerSample=2` 计算，样本按文件字节序取高8位转ARGB；16-bit 暂要求 predictor=1（LZW/Deflate/PackBits可走，水平预测器2不适用16-bit）。
- 新 `TiffCompressionTest.decodesSixteenBitLittleEndianGrayscale`：2×1 little-endian 值0/65535→ARGB ff000000/ffffffff；总单测 **85→86**。
- 验证：JVM 86单测/assembleDebug/lintDebug通过；无新真机截图；仍缺 16-bit RGB/带alpha/预测器2、JPEG/CMYK/tiled/多页。
## 第 316 轮：16-bit 灰度 + Deflate + 水平预测器2（v0.428.0）

- `TiffDecoder` predictor2 对 bytesPerSample=2（16-bit灰度）按16-bit样本重建：按文件字节序读取当前/前一样本，`(cur+prev) and 0xffff` 写回原字节序；跨行重置（每行首样本为原始值）。原8-bit predictor2路径保留。
- 新 `TiffCompressionTest.decodesDeflateSixteenBitGrayscaleWithHorizontalPredictor`：Deflate 压缩 little-endian 原始流 first=0x0100/delta=0x0100 → 重建0x0200，ARGB ff010101/ff020202；总单测 **86→87**。
- 验证：JVM 87单测/assembleDebug/lintDebug通过；无新真机截图；16-bit RGB/alpha、JPEG/CMYK/tiled/多页仍缺。
## 第 317 轮：16-bit RGB/RGBA 与按通道预测（v0.429.0）

- `TiffDecoder` BitsPerSample 允许所有样本统一为 8 或16；16-bit 现在支持 RGB(samples3)/RGBA(samples4, 第4样本 alpha取高8位)、灰度+alpha(samples2)按高8位转ARGB；16-bit palette仍拒绝。
- 16-bit predictor2 改为按每通道 `(cur+prev)&0xffff` 重建（`x*samples+channel` 偏移），支持 samples3/4；8-bit predictor2原路径保留。
- 新单测 `decodesSixteenBitRgbWithHorizontalPredictor`（Deflate，2像素RGB16重建→ff010203/ff020304）与 `decodesSixteenBitRgbaSamples`（RGBA16→0x55336699）；总 **87→89**。
- 验证：JVM 89单测/assembleDebug/lintDebug通过；无新真机截图；仍缺16-bit palette/float/JPEG/CMYK/tiled/多页。
## 第 318 轮：tiled TIFF（TileWidth/TileLength/TileOffsets/TileByteCounts）（v0.430.0）

- `TiffDecoder` 支持经典 TIFF 分块：读取 tag322/323/324/325；无tile时仍走原StripOffsets/ByteCounts路径。tile数量按ceil(width/tileWidth)×ceil(height/tileHeight)，每块解压（未压缩/Deflate/PackBits/LZW）→可选 predictor2（按该tile自己的tileWidth/stride逐通道重建）→裁掉右/下边缘多余padding→拷贝到整图raw对应偏移。
- tile尺寸限制1..8192且tileWidth*tileHeight≤16,000,000；tile count不足或块解压短返回null（decodeTiffArgb catch）。
- 新单测 `decodesTiledGrayscaleWithPartialRightAndBottomTiles`：3×2灰度图，2×1 tile（4块），右/下边缘只拷有效像素，验证 ARGB 0a/14/1e/28/32/3c；总单测 **89→90**。
- 验证：JVM 90单测/assembleDebug/lintDebug通过；无新真机截图；tiled+predictor2未单独单测（复用同一undoPredictor路径）。
## 第 324 轮：tiled + Predictor 2 单测补验（v0.435.0）

- `TiffCompressionTest.tiledGray` 增加可选 predictor；编码每块每行局部左差分（边缘 padding 也按原值0参与差分），IFD追加 tag317。
- 新 `decodesTiledGrayscaleWithHorizontalPredictorResetPerTileRow`：3×2/2×1 tile共4块，每块行首重置；重建后与未预测的 ARGB 0a/14/1e/28/32/3c 完全一致。总单测 **93→94**。
- 验证：JVM 94单测/assembleDebug/lintDebug通过；无新真机截图；仍缺 tiled+16bit边缘组合真机、JPEG/CMYK/多页。
## 第 329 轮：16-bit palette ColorMap（v0.440.0）

- `TiffDecoder` 支持 BitsPerSample=16、photometric=3、samples=1 的 palette TIFF：paletteEntries=65536，ColorMap 需 ≥3×65536 个 16-bit 值；按 wideSample 读 16-bit 索引（文件字节序），RGB 分别取 `[index]`、`[65536+index]`、`[2*65536+index]`，各取高8位。
- 8-bit palette 保持 256 项/原索引；16-bit RGB/灰度/alpha与原 predictor2路径不变。
- 新 `TiffCompressionTest.decodesSixteenBitPaletteColorMapIndices`：65536×3 ColorMap，索引0/1→红/绿，总单测 **94→95**。
- 验证：JVM 95单测/assembleDebug/lintDebug通过；无新真机截图；仍缺 float/JPEG/CMYK/多页。
## 第 331 轮：16-bit palette 真机补验 + ui-smoke 侧栏等待（v0.442.0）

- 手工生成 classic little-endian TIFF `tiffpalette16probe.tif`（424,070B；160×96；BitsPerSample=16、Photometric=3、samples=1；ColorMap 65,536×3 个 ushort），四个索引16bit值0/1/2/3对应红/绿/蓝/黄，四象限。
- 安装 v0.440.0-debug/code441（含16-bit palette代码）→右栏搜索 tiffpalette16probe→打开→dump「图片预览：tiffpalette16probe.tif」「424070 字节 · 160×96」；截图 `tiff-palette16-preview-1080.png`，读取截图确认四象限红/绿/蓝/黄正确。验证后删 Host probe并重启回 OK。
- 附：首次本轮 ui-smoke 重跑在 more-menu/settings 失败（侧栏页面加载慢，固定650ms未就绪）；`tools/ui-smoke.mjs` 在该步骤 tap(69,66) 后改为 `await waitForDump('text="更多"',3000)` 再点底部更多；重跑 **16 PASS行/exit0**。单测仍95（本轮无应用代码/测试断言改动，只有 smoke harness 等待修复）。
## 第 333 轮：32-bit IEEE float TIFF 灰度/RGB（v0.444.0）

- `TiffDecoder` 读取 SampleFormat tag339；BitsPerSample=32 且 SampleFormat=3 时按 float32（文件字节序）读取：灰度 photometric0/1、RGB/RGBA（samples3/4，alpha也取float），支持 samples2 灰度+alpha。值按0..1 clamp后 `round(v*255)` 转8-bit ARGB；NaN→0；WhiteIsZero0 则用 1-v 反相。predictor2禁止用于float；float palette拒绝；32-bit非SampleFormat3拒绝。
- RGB float 3/4样本分别取 o/o+4/o+8/alpha o+12；灰度alpha取o+4。关联alpha ExtraSamples=1 仍对转8位后的ARGB去预乘。
- 新 `TiffCompressionTest.decodesThirtyTwoBitFloatGrayscaleAndRgb`：little-endian float 灰度0/1→黑/白；RGB(1,0.5,0)→0xffff8000。总单测 **97→98**。
- 验证：JVM 98单测/assembleDebug/lintDebug通过；无新真机截图；float仅做0..1范围，未做 HDR tone-mapping/多页、JPEG/CMYK。
## 第 337 轮：16-bit + tiled + Predictor2 组合单测（v0.448.0）

- `TiffCompressionTest.tiledGray` helper 加 `bitDepth`（8/16）；16-bit 时每tile每样本写2字节小端，tileByteCounts按bytes计，predictor2按16-bit差值mod65536编码（边缘padding0参与）。
- 新 `decodesSixteenBitTiledGrayscaleWithPredictor`：3×2、2×1共4 tile、灰度16bit值0x0a00..0x3c00；解码ARGB高8位为0a/14/1e/28/32/3c，与原8-bit tiled结果一致。总单测 **100→101**。
- 仅测试代码/文档改动；JVM 101单测/assembleDebug/lintDebug通过；无新真机截图/UI smoke。
## 第 341 轮：32-bit float TIFF 真机补验（v0.452.0，docs-only）

- Python 手造 little-endian classic TIFF `tifffloatprobe.tif`（184,466B；160×96；BitsPerSample=(32,32,32)、SampleFormat=(3,3,3)、Photometric=2、samples=3；RGB float32 象限红/绿/蓝/黄）。
- 已安装 emulator-5556 debug **v0.451.0-debug / code452**（含 v0.444 float 解码）→右栏搜索 tifffloatprobe→打开→dump「图片预览：tifffloatprobe.tif」「184466 字节 · 160×96」；截图 `tiff-float32-preview-1080.png`，读取确认四象限红/绿/蓝/黄正确。
- 验证后删 Host probe（exists_after=False），重启回 OK；`node tools\ui-smoke.mjs` → 16 PASS行/exit0；101单测未变；无应用代码改动。
## v0.470.0 第 359 轮：PlanarConfiguration=2 分离通道 RGB TIFF（条带）

- 之前 `TiffDecoder` 要求 `PlanarConfiguration=1`（chunky），分离通道文件报 `planar TIFF unsupported`。现在支持 `planar==2` 的条带式 TIFF（uncompressed/deflate/packbits/LZW 共用 decodeChunk），混合 RGB/RGBA、灰度、16-bit、float 均复用现有几何/像素转换。
- 条带（无 tiled）分支：
  - `RowsPerStrip`（tag278）默认 height；`stripsPerPlane=ceil(height/rowsPerStrip)`；要求 `stripOffsets.size==stripCounts.size` 且不少于 `samples*stripsPerPlane`；按 TIFF 规范条带按样本平面顺序存放（sample0 all strips，再 sample1…），第 `sample*stripsPerPlane+strip` 条带解压后写回交错 raw 的对应 sample 字节。
  - `undoPredictor` 新增 channels 参数（默认 samples）；平面条带调用 `undoPredictor(decoded,width,rows,width*bytesPerSample,channels=1)`，Predictor2 的水平差分与每行重置在每通道平面内生效（16-bit 与8-bit均支持）。
  - 暂不支持 `tiled + PlanarConfiguration=2`，显式报 `planar tiled TIFF unsupported`；其余原 chunky 路径不变。
- 新增 `TiffCompressionTest` helper `planarRgb`（3×3、rowsPerStrip2、3平面）与2条测试：
  - `decodesPlanarSeparateRgbStripsAcrossRows`：无 predictor，跨两条带拼回9像素 RGB（红绿蓝数组各自不同）。
  - `decodesPlanarSeparateRgbWithPredictorResetPerStripRow`：Predictor2，每平面每行重置、跨条带位置仍正确。
  - **总单测115→117**；assembleDebug、lintDebug通过。
- 真机：Python手造 little-endian `tiffplanarprobe.tif`（46,376B、160×96、Photometric2、SamplesPerPixel3、RowsPerStrip16、6 strips/plane×3=18条带、PlanarConfig2、Predictor2；红/绿/蓝/黄四象限）→安装含改动debug→右栏搜索打开→dump `图片预览：tiffplanarprobe.tif`、`46376 字节 · 160×96`；截图 `docs/reference/android-screens/tiff-planar-rgb-predictor-1080.png`，读取确认四象限颜色正确。删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：planar2仅条带，不支持planar2 tiled；同上无JPEG/CMYK/多页/HDR；条带数不足/太短会require失败；Predictor2 float仍不支持。
## v0.471.0 第 360 轮：PlanarConfiguration=2 + tiled TIFF

- 上轮已做 planar2 条带；本轮补齐 planar2 分块（tiled）读取，去掉 `planar tiled TIFF unsupported` 限制。
- Tiled 分支按 planar 区分：
  - `planar==1`：保持 chunky tileRowBytes=`tileWidth*samples*bytesPerSample`、copyInto 整行路径；要求 tileOffsets.size>=tilesPerPlane。
  - `planar==2`：tile 数据按样本平面分组（`sample*tilesPerPlane + ty*across + tx`），要求 offsets/counts >= samples*tilesPerPlane；每块 tileRowBytes=`tileWidth*bytesPerSample`，`undoPredictor(tile,tileWidth,tileHeight,tileRowBytes,channels=1)` 做平面内 Predictor2；逐像素写回交错 raw 的 `... + sample*bytesPerSample`，越界 tile 的 padding 不拷入有效区域（copyWidth/copyRows 截断）。
  - 依然共用 decodeChunk 支持 uncompressed/Deflate/PackBits/LZW 与 8/16-bit/float 现有像素转换。
- 新增 `TiffCompressionTest.planarTiledRgb` helper（3×3、tile2×2、3平面）与1条测试 `decodesPlanarSeparateRgbTilesWithPredictorAndEdgePadding`（Predictor2、不均匀边缘padding、每tile行重置）**总单测117→118**；assembleDebug、lintDebug通过。
- 真机：Python手造 little-endian `tiffplanartileprobe.tif`（55,676B、160×96、tile64×32、across3×down3=9块/平面×3=27块、PlanarConfig2、Predictor2、红绿蓝黄四象限+边缘0 padding）→安装含改动debug→右栏搜索打开→dump `图片预览：tiffplanartileprobe.tif`、`55676 字节 · 160×96`；截图 `docs/reference/android-screens/tiff-planar-tiles-1080.png`，确认四色/边缘正确。删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仍缺 TIFF JPEG/CMYK/多页/HDR、Predictor2 float、奇差异常条带/块等；performance未测。
