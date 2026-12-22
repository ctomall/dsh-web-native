# ODT/ODP 文本超链接目标预览（v0.525.0，第 414/527 轮）

- v0.522 只给 ODS spreadsheet 的 `text:a` 加了超链接目标；`.odt/.odp` 走另一段落分支，链接文字可见但 href 丢失。本轮该分支新增：
  - `odfHyperlinks`、`odfLinkHref`、`odfLinkText`；
  - START `a` 读取 `xlink:href`（或 `href`）非空开始记录；TEXT 同时写入正文（paragraphDepth>0）和链接文字；END `a` 非空文字 → 收集 text to href；
  - 段落解析结束后追加 `—— 超链接 ——` 区，每行 `Example ODT：https://example.org/odt`；无链接文档输出不变。
- 真机：手工最小 ODT（mimetype application/vnd.oasis.opendocument.text + content.xml，正文 `Visit <text:a xlink:href="https://example.org/odt">Example ODT</text:a> end.` 和 `Normal line.`）→安装 build→右栏 dump：
  `Visit Example ODT end.\nNormal line.\n\n—— 超链接 ——\nExample ODT：https://example.org/odt`
  截图 `docs/reference/android-screens/odt-hyperlinks-preview-1080.png`；删 Host probe（exists_after=False）重启OK；128 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只处理文本内容中的 `text:a`，drawing/图片链接、脚注/批注内链接未验证；href 原样显示不可点击；嵌套锚点/畸形未专项测试；ODP 走同一 else 代码路径但只真机测了 ODT。
