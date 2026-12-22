# ODS 单元格值属性回退（v0.445.0，第 334/447 轮）

- `RightSidebarContent` 的 ODS 文本预览原先只收集 `text:p`/`text:h` 的 TEXT 节点，因此只有 `office:value` 等属性但没有显示文本的单元格会为空。
- 现在进入 `table-cell` 时记录 `cellFallback`：依次取非空的 `office:string-value` / `office:value` / `office:boolean-value` / `office:date-value` / `office:time-value`；`covered-table-cell` 不取属性回退。
- 单元格结束时 `value = text内容.trim().ifEmpty { cellFallback.orEmpty() }`；有显式 `text:p` 仍优先（例如数值 42 的单元格显示「显示42」而不是属性 42）；随后沿用原单元格/行重复与 span 逻辑。无 text 的 numeric/boolean/string/date 属性值可以显示；date 保留原 ISO 字符串未格式化。
- 真机：Python 生成 592B 最小 ODS `odsvalueprobe.ods` 放 Host default-workspace → 右栏搜索打开 → dump 文本：
  `—— 工作表 1 ——\n12.5 | 显示42 | true | fallback string | 2026-12-22T10:30:00 | explicit text\n99`。
  截图 `docs/reference/android-screens/ods-value-fallbacks-1080.png`（已读 dump）；验证后删 Host probe 并重启回 OK。
- `node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；98 单测、assembleDebug、lintDebug 通过（纯解析 UI 改动，无新增单测）。
- 仍缺：time/currency/percentage 的本地化显示、日期格式化、富文本/公式编辑、样式/图片等；属性只做纯文本回退。
