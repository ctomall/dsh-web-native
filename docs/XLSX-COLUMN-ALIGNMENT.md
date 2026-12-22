# XLSX 空列占位对齐（v0.458.0，第 347/460 轮）

- 之前 XLSX 解析把一行里非空的 `<c>` 依次追加并只在已有内容前加 ` | `：A1、C1、E1 会被挤成 `A1 | C1 | E1`，丢失 B/D 空列；只有 B2 的行会从第一列显示。行内后续真实列位置不可见。
- 新增 `SpreadsheetRef.xlsxColumnIndex(cellRef)`（internal 纯函数）：把 `A1`→0、`B2`→1、`AA10`→26、`ab11`→27、`AAA1`→702（1-based 转 0-based，大小写不敏感，最多3字母；null/空/无字母/超长返回 null）。
- XLSX `<c>` 开始读 `r` 属性求列；结束 display 非空时把 `rowCells` 扩展空串到该列，再按列索引放入（重复引用替换）；行结束 `joinToString(" | ")` 输出。无 r 属性回退顺序追加；只有空值的尾列不补占位。
- 新增 `SpreadsheetRefTest` 2条（单/多字母大小写映射；null/空/数字/4字母malformed返回null），**总单测 103→105**。首轮测试 AAA 预期701写成702（1-based AAA=703），修正后通过。
- 真机：openpyxl 生成 `xlsxcolumnprobe.xlsx`（4,872B；A1,C1,E1；B2；D3=123）→右栏搜索打开→dump：
  `—— 工作表 sheet1 ——\nA1 |  | C1 |  | E1\n | B2\n |  |  | D3 | 123`
  截图 `docs/reference/android-screens/xlsx-column-gaps-1080.png`。注意首次安装的是未重建的旧APK显示无占位，重跑assembleDebug后安装才看到新输出。
- 删 Host probe（exists_after=False）重启回 OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；105单测、assembleDebug、lintDebug通过。
- 限制：仅对齐 XLSX 已有 `<c>` 的列位置；完全空行/尾随空列仍省略；没有跨列合并、公式计算、日期格式、样式/图片；仅支持 Excel 合法列范围内的 ≤3 字母引用（如 XFD），4字母以上视为 malformed。
