# XLSX 外部超链接目标预览（v0.505.0，第 394/507 轮）

- 之前 XLSX 只显示单元格文字（链接显示文字），不显示链接目标；工作表 `<hyperlinks>` 与 `xl/worksheets/_rels/sheetN.xml.rels` 被忽略。
- `RightSidebarContent` XLSX 分支：
  - ZIP 扫描新增 `sheetRels`：`xl/worksheets/_rels/sheet<数字>.xml.rels` → `sheetRels[number]`；
  - 每个 sheet 开始解析时读该 rels 的 `Relationship`：`Type.endsWith("/hyperlink")` 且 Id/Target 非空 → `hyperlinkTargets[id]=Target`；畸形 rels 局部 catch，不影响单元格；
  - 工作表主体解析 START `hyperlink`：读 `ref` 与带命名空间的 `r:id`（跳过普通 id）→ `hyperlinkTargets` → `sheetHyperlinks += ref to target`；
  - 该 sheet 所有行输出后追加 `—— 超链接 ——` 区，每行 `A1：https://…`（保留原 target，含 mailto:），每个有链接的 sheet 各自追加；无 links 时输出与原行为完全一致。
- 真机：openpyxl 生成 Links 表 A1 `Example site` hyperlink `https://example.com/docs`、A2 `Mail` `mailto:test@example.com`、B1 Plain；ZIP 中 `hyperlink r:id=rId1/rId2` 与 rels TargetMode External→安装 build→右栏 dump：
  `—— 工作表 Links ——\nExample site | Plain\nMail\n—— 超链接 ——\nA1：https://example.com/docs\nA2：mailto:test@example.com`
  截图 `docs/reference/android-screens/xlsx-hyperlinks-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：不把链接转换为可点击/复制按钮，仅文本目标；不解析超链接 tooltip/内嵌图片链接/内部 `#Sheet!A1` 目标解析；关系 type 必须 `/hyperlink`；若 hyperlink 用 `display` 属性而 cell 无文本，未显示 display 属性；只处理工作表 hyperlinks，文档级其它链接未覆盖。
## v0.507.0 第 396 轮：hyperlink display 属性回退

- v0.505 只收集 ref+target；有些 XLSX 的 `<hyperlink display="…">` 给出显示标签而 cell 没有文本，之前完全丢弃。本轮 `sheetHyperlinks` 改存 `Triple(ref,target,display)`：START `hyperlink` 额外读 `display` 属性（可空）；输出行改为 `A1：https://…`，若 display 非空则再加 `（显示：…）`。原无 display 输出逐字不变。
- 真机：openpyxl 生成 DisplayLinks 表 A1 hyperlink `https://example.org/guide`（最初自动把 URL 写入 cell），再对 ZIP sheet1.xml 手工删除 A1 的 cell 文本 `<c r="A1"/>` 并给 `hyperlink ref="A1" r:id="rId1"` 加 `display="Guide link"`；安装 build 后右栏 dump：
  `—— 工作表 DisplayLinks ——\n | Plain\n—— 超链接 ——\nA1：https://example.org/guide（显示：Guide link）`
  截图 `docs/reference/android-screens/xlsx-hyperlink-display-label-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：display 仅用于链接区补充标签，不把空单元格补回表格行（行仍显示空列占位/空字符串）；不处理 tooltip、内部目标、可点击动作；display 中 HTML/转义由 XML parser 解码，无额外清洗。
## v0.512.0 第 401 轮：无关系的内部超链接 location 回退

- v0.505/v0.507 仅从 `r:id` + sheet rels 映射 Target；真正的工作簿内部链接常为 `<hyperlink ref="A1" location="'Target'!B2" display="Jump to target"/>`（无 r:id），之前丢失。本轮 `target = relId→rels Target ?: location`（location 已带 # 保留，否则前加 #）再收集 display。
- 真机：openpyxl 两表 Start/Target 先写 `ws['A1'].hyperlink="#'Target'!B2"`（openpyxl 实际保存成 rel Target `#'Target'!B2`），再手工把 sheet1 的 hyperlink 改为 `ref="A1" location="'Target'!B2" display="Jump to target"`（移除 r:id），安装 build→右栏 dump：
  `—— 工作表 Start ——\nJump\n—— 超链接 ——\nA1：#'Target'!B2（显示：Jump to target）\n\n—— 工作表 Target ——\n…（跳过 1 个空行）…\n | Land`
  截图 `docs/reference/android-screens/xlsx-internal-hyperlink-location-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只把 location 当作文本 `#…` 展示，不解析/跳转内部目标、不验证 sheet 存在；`r:id` 优先于 location；不处理 tooltip；display 仍只是在链接区附注。
