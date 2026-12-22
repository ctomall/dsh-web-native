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
