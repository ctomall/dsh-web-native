# ODS 表格内 drawing frame 图片替代文字（v0.540.0，第 429/542 轮）

- ODT/ODP 的 draw:frame 图片说明已在 v0.535 支持，但 ODS spreadsheet 分支未读；且 ODS 单元格 TEXT 事件会无条件 append 到 cell，理论上 svg:title/desc 会混进单元格值。本轮 ODS 分支新增：
  - `odsImageDescriptions`、`odsFrameDepth`、`odsFrameTitle`、`odsFrameDescription`、`odsAltKind`、`odsAltText`；
  - START `frame`：depth++ 并清当前 title/desc；frame内 `title`/`desc` 开始记 altText；
  - TEXT：若 `odsAltKind != null` 只写 altText，不写 cell / 链接文字（避免替代文字污染单元格）；否则保持原 cell + link 行为；
  - END title/desc 保存，END frame：desc 优先 title 空回退，非空加入；超链接区后追加 `—— 图片说明 ——\nExample ODS image description`；无 alt 不变。
- 真机：手工 ODS Drawings表 A1 一个 table-cell：`<text:p>Image below.</text:p>` + draw:frame（svg:title=Fallback title、svg:desc=Example ODS image description、draw:image）+ `<text:p>After frame.</text:p>` →安装 build→右栏 dump：
  `—— 工作表 Drawings ——\nImage below. After frame.\n\n—— 图片说明 ——\nExample ODS image description`
  （desc 优先，未把 Fallback title 或 desc 混入单元格）截图 `docs/reference/android-screens/ods-image-descriptions-1080.png`；删 Host probe（exists_after=False）重启OK；133 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只输出元数据、不渲染图片；仅 ODS 表格内直接 frame；desc优先title；嵌套 frame按简单深度、不保存外层；ODS drawing anchor/shape/图表 alt 未覆盖；测试 ASCII；不输出图片来源/尺寸。
