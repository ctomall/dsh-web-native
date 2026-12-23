# 旧式 .xls：XML Spreadsheet 2003 文本预览 + BIFF 回退提示（v0.536.0，第 425/538 轮）

- 之前 `.xls` 一律归 `Binary`（不支持预览），gap-files 的 xls 完全缺失。本轮部分补齐：
  - `FilePreviewKind` 新增 `Xls`，`filePreviewKind("legacy.xls")` → `FilePreviewKind.Xls`（XLSX 不变）；`FilePreviewKindTest.pdfAndDocxHaveDedicatedPreviewKinds` 加2断言（文件数量/测试函数仍133）。
  - RightSidebarContent 加载分支 `Xls`：`workspaceFilesReadBytes` 后先看头4字节 `D0 CF 11 E0`（OLE/BIFF）→ `loadedText="此 .xls 为旧式二进制工作簿（OLE/BIFF），暂不支持文本预览。"`；否则若不像 `<?xml`/`<Workbook` → `"此 .xls 不是 XML Spreadsheet 2003 文本，暂不支持预览。"`；
  - XML Spreadsheet 2003：XmlPullParser 读取 `Worksheet/@ss:Name` → `—— 工作表 name ——`；`Table/Row/Cell/Data` 文本 → 单元格 trim/换行变空格，行 `" | "` 连接，`Cell/@ss:Index` 补空列（上限64），每表最多200非空行；无数据输出空簿；显示页 head `Excel 2003 XML · 提取文本（每表前 200 行）`。
- 真机 XML `.xls`：手工 SpreadsheetML（mso-application progid Excel.Sheet；Worksheet Legacy 行 `Name|Value`、`Alpha|12`、`Cell ss:Index=3 → C3`；Worksheet Summary `Total|42`）→安装 build→右栏 dump：
  `—— 工作表 Legacy ——\nName | Value\nAlpha | 12\n |  | C3\n\n—— 工作表 Summary ——\nTotal | 42`
  截图 `docs/reference/android-screens/xls-spreadsheetml-preview-1080.png`。
- 真机二进制回退：40字节 OLE 签名 `.xls` → 右栏显示「此 .xls 为旧式二进制工作簿（OLE/BIFF），暂不支持文本预览。」+ head，无崩溃。两 probe 均删除（exists_after=False），重启OK；133单测/assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：**仍不支持 OLE/BIFF 二进制 xls 的真实单元格解析**（仅不崩并提示）；不处理样式/公式/合并/日期格式；只支持 UTF-8 XML（UTF-16 XML 未验证）；XML null/空行不加空行标记、`Row ss:Index` 跳过行未实现、每表200非空行截断；ZIP/其他旧式格式未管。
