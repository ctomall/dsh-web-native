# XLSX 隐藏工作表标记（v0.513.0，第 402/515 轮）

- 之前 XLSX 按 workbook 顺序输出所有 sheet 名，但不读 `<sheet state="hidden">`，隐藏工作表与普通页没有区别。本轮在 workbook.xml 解析 sheet 时读取 `state`（忽略大小写）：
  - `hidden` 或 `veryHidden` → `hiddenSheets += number`；
  - 标题输出 `—— 工作表 <name>（隐藏） ——`，其它可见表标题不变；
  - 隐藏页的单元格文本仍输出（便于全文检索），顺序/关系/批注/超链接等其它解析不变。
- 真机：openpyxl Visible 表 A1=Shown、Secret 表 A1=Hidden value 并 `ws2.sheet_state='hidden'`；workbook.xml 确认 Secret `state="hidden"` → 安装 build→右栏 dump：
  `—— 工作表 Visible ——\nShown\n\n—— 工作表 Secret（隐藏） ——\nHidden value`
  截图 `docs/reference/android-screens/xlsx-hidden-sheet-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只加文字标记，不提供显示/取消隐藏交互；若 state 属性缺失/其它值按可见；不处理 veryHidden 与 hidden 不同权限语义、过滤/排序/自定义视图隐藏；隐藏表仍参与行/批注/超链接输出。
