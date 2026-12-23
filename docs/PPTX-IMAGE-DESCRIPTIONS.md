# PPTX 图片替代文字（p:cNvPr descr/title）预览（v0.534.0，第 423/536 轮）

- PPTX 文本预览此前不读图片的 `p:pic/p:nvPicPr/p:cNvPr` 的 `descr`/`title`。本轮 slide 解析新增：
  - `slideImageDescriptions` 与 `pictureDepth`；START local `pic` 进入图片深度；深度>0 的 `cNvPr` 取 `descr`，空白回退 `title`，非空加入列表；END `pic` 递减。
  - 每张 slide 在正文、超链接区之后、备注之前追加：
    ```
    —— 图片说明 ——
    Example slide image
    ```
    无 alt 的 slide 输出不变；形状/组合 cNvPr 因 pictureDepth=0 不收集。
- 真机：Pillow 生成24×24 PNG，python-pptx 空白布局加文本框 `Picture below.` + `add_picture(width=0.5in)`，`pic._element.nvPicPr.cNvPr.set('descr','Example slide image')` →安装 build→右栏 dump：
  `—— 幻灯片 1 ——\nPicture below.\n\n—— 图片说明 ——\nExample slide image`
  截图 `docs/reference/android-screens/pptx-image-descriptions-1080.png`；删 Host probe/临时png（exists_after=False）重启OK；133 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只输出元数据文字，不渲染图片；仅 p:pic 内直接 cNvPr，不收集形状/组合/图表 alt；不收集 notes/母版图片；不按坐标/阅读顺序排序；descr 优先 title；无 alt 不输出；测试用 ASCII alt，中文 Unicode alt 未独立真机验证。
