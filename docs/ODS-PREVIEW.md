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

## 第 203/300 轮：ODS number-columns-repeated 支持（v0.313.0）

- ODS 解析对 `table:table-cell`/`covered-table-cell` 的 `table:number-columns-repeated` 读取并重复加入空/同值单元格（上限64避免巨大行）；
  原两行/分列逻辑不变。仍不支持合并单元格 span 语义、样式/公式/图片。
- 真机生成 `odsrepeat.ods`（alpha + 空列重复2 + beta）→右侧文件搜索→打开（首次 tap 未打开，重试一次）→dump 显示
  `—— 工作表 1 ——\nalpha |  |  | beta`；截图 `docs/reference/android-screens/ods-repeated-preview-1080.png`。已删 probe 并重启。
- 61 单测未增；assembleDebug/lintDebug 通过；未跑完整ui-smoke。

## 第 224/300 轮：ODS merged span / covered-cell（v0.335.0）

- ODS 解析读取 `number-columns-spanned`（raw/local name 两种）；普通 `table-cell` 结束后按 span 追加一个值槽 + 空格占位（受 repeat/cap64 约束），
  **跳过 `covered-table-cell`** 避免重复。普通非合并单元格不变。
- 真机生成 `odsmerge.ods`：`merged` span=2 + `<covered-table-cell/>` + `after`，下一行 `next` →
  dump `—— 工作表 1 ——\nmerged |  | after\nnext`；截图 `docs/reference/android-screens/ods-merged-preview-1080.png`；已删 probe 重启。
- 只保留合并的列槽位/空白，不渲染边框/真实合并视觉；无样式/公式/图片；68 单测未增。
