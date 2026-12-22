# ODS 文本超链接目标预览（v0.522.0，第 411/524 轮）

- 之前 ODS 表格的 `<text:a xlink:href=…>Example ODS</text:a>` 只输出文本，目标被忽略。本轮 ODS 解析新增：
  - START local `a`：取 `xlink:href`（或 `href`）非空 → 记录 `odsLinkHref`、新建 `odsLinkText`；
  - TEXT 事件：除原 `cell` 外，若在 link 中也 append 到 `odsLinkText`（正文仍显示链接文字，不受影响）；
  - END `a`：文本非空 → `odsHyperlinks += Triple(currentSheetLabel, text, href)`；重置状态；
  - 所有 sheet 解析完后追加 `—— 超链接 ——` 区：`工作表 <name> / <text>：<href>`（没有链接时不追加）。
  - `currentSheetLabel` 来自 v0.518 的 `table:name`，缺失用序号；未映射也能用。
- 真机：手工最小 ODS（mimetype + content.xml，Links 表 A1 `<text:p>Visit <text:a xlink:href="https://example.org/ods">Example ODS</text:a> end</text:p>`）→安装 build→右栏 dump：
  `—— 工作表 Links ——\nVisit Example ODS end\n\n—— 超链接 ——\n工作表 Links / Example ODS：https://example.org/ods`
  截图 `docs/reference/android-screens/ods-hyperlinks-preview-1080.png`；删 Host probe（exists_after=False）重启OK；127 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只处理 Spreadsheet `text:a`（不包括 drawing/图片链接或 xlink:show/actuate 语义）；不生成可点击动作；嵌套锚点/畸形未专项测试；.odt/.odp 文本链接未改；href 相对路径原样显示。
