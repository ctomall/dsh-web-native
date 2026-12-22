# XLSX 预览显示真实工作表名（v0.465.0，第 354/467 轮）

- 之前 XLSX 预览每个工作表标题固定 `—— 工作表 sheetN ——`，与实际 Excel 标签（可能中文/自定义名称）不符，也不便区分多表。
- XLSX 解析 ZIP 新增读取 `xl/workbook.xml` 与 `xl/_rels/workbook.xml.rels`：
  - 先解析 Relationship `Id→Target`；
  - 解析 workbook 的 `<sheet name="..." ...>`，从属性名 `id`/`r:id`/`*:id` 取关系 ID，按 rel Target 归一化为 `xl/worksheets/sheetN.xml` 得到表序号，记录 `sheetNames[N]=name`；
  - 输出标题 `—— 工作表 <真实名> ——`；若 workbook/rels 缺失、关系不匹配或 name 空白则回退旧的 `sheet$number`。
- 真机：openpyxl 生成 `xlsxsheetnamesprobe.xlsx`（表1 重命名「销售数据」A1=区域/B1=金额/A2=华东/B2=1234.5；表2「Summary」A1=Total/B1=99）→右栏搜索打开→dump：
  `—— 工作表 销售数据 ——\n区域 | 金额\n华东 | 1234.5\n\n—— 工作表 Summary ——\nTotal | 99`
  截图 `docs/reference/android-screens/xlsx-sheet-names-1080.png`；删 Host probe（exists_after=False）重启OK。
- 总单测保持111（XML关系解析UI集成无新增单测）；assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只显示工作表名，不显示隐藏/图表工作表标记，不解析外部关系；表顺序仍按 `sheetN.xml` 编号而非 workbook 标签顺序；中文名按 UTF-8 原样显示。
