# ODS 表格预览：单元格同行、行换行（v0.291.0，第 181/200 轮）

- `RightSidebarContent` ODF 预览对 `.ods` 单独走表格解析：
  - `table:table` 开始输出 `—— 工作表 N ——`；`table:table-row` 收集 cells；`table:table-cell`/`covered-table-cell` 内每个 paragraph 用空格分隔；
  - 行结束时用 ` | ` 连接非空 cell 并换行；跳过全空行。ODT/ODP 段落仍逐 paragraph 换行不变。
- 真机验证：生成最小 `odsprobe.ods`（content.xml 两行：alpha/beta、gamma/delta）放 host default-workspace；安装新 debug build，
  右侧边栏→工作区文件→搜索 odsprobe→打开，dump 文本：
  `—— 工作表 1 ——\nalpha | beta\ngamma | delta`；截图 `docs/reference/android-screens/ods-preview-1080.png`。
  测试后已从 workspace 删除 probe 并重启 app。
- `testDebugUnitTest`/assembleDebug 通过（57 单测未变）；未单独跑 UI 冒烟。
- 限制：未处理重复列/合并单元格的空白占位，无样式/公式/图片；只对 `.ods` 生效。
