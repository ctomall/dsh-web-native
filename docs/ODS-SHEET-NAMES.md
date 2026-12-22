# ODS 预览使用真实工作表名（v0.518.0，第 407/520 轮）

- 之前 ODS 预览的 table 标题只按序号输出 `—— 工作表 1 ——` / `—— 工作表 2 ——`，忽略 `table:name`。
- `RightSidebarContent` ODS 分支在 START `table` 时读 `table:name`（也尝试无前缀 `name`）：非空用真实名称，缺失/空白回退原序号；其它行/单元格/repeat/span/time回退解析不变。
- 真机：手工最小 ODS（mimetype + content.xml；Spreadsheet `销售数据` 表 A1 甲、`Summary` 表 A1 Total）→安装 build→右栏 dump：
  `—— 工作表 销售数据 ——\n甲\n\n—— 工作表 Summary ——\nTotal`
  截图 `docs/reference/android-screens/ods-sheet-names-1080.png`；删 Host probe（exists_after=False）重启OK；127 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅输出名字，不含隐藏表/命名范围/公式引用；空名称回退序号；table 嵌套（少见）仍按外层/内层均计 sheetCount；未改动 .odt/.odp 分支。
