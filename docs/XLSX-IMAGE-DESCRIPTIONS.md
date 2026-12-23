# XLSX drawing 图片替代文字预览（v0.543.0，第 432/545 轮）

- Word/PPT/ODF 的图片说明已做；XLSX 的 `xl/drawings/drawingN.xml` 之前不读，图片 alt 丢失。本轮 Xlsx 分支：
  - ZIP 扫描新增收集名称 `xl/drawings/drawing…xml` 的字节；
  - 每个 drawing part 独立 XmlPullParser：START `pic` 增 `pictureDepth`，深度>0 的 `cNvPr` 取 `descr`，空白回退 `title`，非空加入 `xlsxImageDescriptions`；END `pic` 递减；坏 drawing 局部 ignore 不影响表文本；
  - 批注区之后、最终 loadedText 前追加 `—— 图片说明 ——\nExample XLSX image`（无 alt 不变）。
- 真机造 fixture：openpyxl 加 Pillow 24×24 PNG 到 Drawings 表 A3、A1=`Picture below.`；openpyxl 自动写 drawing1.xml `<cNvPr id="1" name="Image 1" descr="Picture"/>`（default namespace，无 xdr: 前缀），保存后重写 ZIP 将该 descr 改为 `Example XLSX image`。安装 build→右栏搜索打开→dump：
  `—— 工作表 Drawings ——\nPicture below.\n\n—— 图片说明 ——\nExample XLSX image`
  且 v0.542 的「复制文本」按钮仍出现。截图 `docs/reference/android-screens/xlsx-image-descriptions-1080.png`；删 Host probe/临时 png（exists_after=False）重启OK；134 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅 drawing XML 内 `pic` 下 cNvPr 的 descr/title；不收集 shape/chart/图表文字 alt；不渲染图片；不按 sheet 归属/位置排序，统一放末尾；不读批注里的图片；不处理 chart drawing rel；测试 ASCII。
