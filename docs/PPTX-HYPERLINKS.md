# PPTX 文本 run 超链接目标预览（v0.516.0，第 405/518 轮）

- 之前 PPTX 只提取 `<a:t>` 文本，`a:hlinkClick` 目标被丢弃。本轮：
  - 解析每个 `ppt/slides/_rels/slideN.xml.rels` 时除 notesSlide 外，`Type` 以 `/hyperlink` 结尾 → `slideHyperlinkTargets[N][Id]=Target`（畸形/缺失关系不影响正文）。
  - slide 解析新增 run 状态：START `a:r` 记录 runText；START `a:hlinkClick`（run 内）读带命名空间的 `r:id`；`a:t`/`a:br` 照旧写正文/表格 cell，同时写入 runText；END `a:r` 时若 runText 非空且有 target → `slideHyperlinks += text to target`。
  - 每张 slide 正文结束后（备注前）追加：
    ```
    —— 超链接 ——
    Example PPT link：https://example.org/slides
    ```
    无链接 slide 不变；正文显示仍保留链接文字。
- 真机：python-pptx `run.text='Example PPT link'; run.hyperlink.address='https://example.org/slides'`，另段 Normal text；slide XML 确认 `<a:hlinkClick r:id="rId2"/>`、rels Type `/hyperlink` Target external →安装 build→右栏 dump：
  `—— 幻灯片 1 ——\nExample PPT link\nNormal text\n\n—— 超链接 ——\nExample PPT link：https://example.org/slides`
  截图 `docs/reference/android-screens/pptx-hyperlinks-preview-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只处理 `a:r/a:rPr/a:hlinkClick` 文本 run；形状/图片/图表级 hlinkClick、幻灯片跳转 action、internal slide target 未验证；一个 run 内多链接未处理；不生成可点击链接；不从 hlinkClick 的 tooltip/历史属性取值；备注/母版内链接未收集。
