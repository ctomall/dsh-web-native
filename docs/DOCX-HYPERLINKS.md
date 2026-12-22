# DOCX 超链接目标预览（v0.514.0，第 403/516 轮）

- 之前 DOCX 只提取 hyperlink 内 `w:t` 文本，链接目标 (`word/_rels/document.xml.rels` 的 `/hyperlink` Target 或 `w:anchor`) 完全丢失。本轮：
  - ZIP 扫描新增收集 `word/_rels/document.xml.rels`；解析 `Relationship Type` 以 `/hyperlink` 结尾的 `Id→Target` 映射（畸形 rels 局部忽略）。
  - 主文档 START `hyperlink`：取 `r:id`（也跳过普通 id）与 `w:anchor`，新建 `hyperlinkText`；现有 `w:t`/tab/br 在写入正文/表格的同时也 append 到 hyperlinkText。
  - END `hyperlink`：target 优先 rels Target，其次 anchor（无 # 补 #）；`文本：target` 加入 `documentHyperlinks`；有链接时正文后插入：
    ```
    —— 超链接 ——
    Example docs：https://example.org/docs
    Jump to section：#bookmark1
    ```
    该区位于正文之后、批注/页眉/脚注之前；无链接文档完全不变。
- 真机：python-docx 1.2 无 add_hyperlink API，使用 OxmlElement + `doc.part.relate_to(url, RT.HYPERLINK, is_external=True)` 手工构造外链 `Example docs` → https://example.org/docs，以及 `w:anchor="bookmark1"` 内链 `Jump to section`；正文显示 `Visit Example docs and Jump to section.` →安装 build→右栏 dump：
  `Visit Example docs and Jump to section.\n\n—— 超链接 ——\nExample docs：https://example.org/docs\nJump to section：#bookmark1`
  截图 `docs/reference/android-screens/docx-hyperlinks-preview-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只显示文本目标，不生成可点击链接；不解析书签目标是否存在/跳转；只处理主文档直接 hyperlink，页眉/页脚/脚注内的链接未收集；链接内图片/嵌入/被删除文本不处理；rels 缺/坏的映射回退 anchor 或跳过；链接文字为空时跳过该条。
