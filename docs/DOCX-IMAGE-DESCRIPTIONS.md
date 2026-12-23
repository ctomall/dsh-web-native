# DOCX 图片替代文字（wp:docPr descr/title）预览（v0.533.0，第 422/535 轮）

- DOCX 文本预览此前不输出图片的替代文字（`wp:docPr` 的 `descr`/`title`）。本轮主文档解析新增：
  - `documentImageDescriptions`；START local `docPr` 读取 `descr`，空白则取 `title`；非空加入列表。
  - 在已完成正文和超链接区后追加：
    ```
    —— 图片说明 ——
    Example image description
    ```
    无 alt 的文档输出不变；之后仍接批注/页眉/脚注原逻辑。
  - 重复图片若各自有 docPr 会各输出一条，不按文字去重。
- 真机：Pillow 生成24×24 PNG，python-docx `add_picture(width=0.4in)`；`doc.inline_shapes[0]._inline.docPr.set('descr','Example image description')`；正文 `Image below.` + 图片 + `After image.`，XML确认 `<wp:docPr … descr="Example image description"/>` →安装 build→右栏 dump：
  `Image below.\n\nAfter image.\n\n—— 图片说明 ——\nExample image description`
  截图 `docs/reference/android-screens/docx-image-descriptions-1080.png`；删 Host probe/临时png（exists_after=False）重启OK；133 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只输出元数据文字，不渲染图片；不处理 header/footer 图片 alt；`docPr` 无 descr/title（仅 name）不输出；不按正文锚点位置排序（统一放后）；重叠 alt/title 时 descr 优先；测试用 ASCII alt，中文 Unicode alt 未独立真机验证。
