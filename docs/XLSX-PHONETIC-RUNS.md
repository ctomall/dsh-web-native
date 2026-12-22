# XLSX sharedStrings 跳过注音 run（v0.499.0，第 388/501 轮）

- 日文/CJK Excel 的 sharedStrings `<si>` 中可能在正文 `<t>` 后带 `<rPh>…<t>フリガナ</t>…</rPh>` 注音（以及 phoneticPr）。之前 sharedStrings 解析对 si 内所有 `t` 一律 append，导致单元格正文重复显示注音（例如「東京」显示成「東京トウキョウ」）。富文本多个普通 `<r><t>` 应保留，因此不能简单只取第一个 t。
- `RightSidebarContent` sharedStrings 解析新增 `phoneticDepth`：
  - `START si` 重置为0；`START rPh` +1，`END rPh` -1（coerceAtLeast0）；
  - `START t` 仅 `phoneticDepth == 0` 时 append `nextText()`；因此 rPh 内的读音 t 被跳过，普通正文/富文本 run 保持全部拼接；
  - event 处理仍尊重 `nextText` 后 event=parser.eventType，不破坏外层循环；末尾 END si 保存 current。
- 真机：XlsxWriter 3.2.9 生成 sharedStrings workbook（Phonetic 表 A1 東京、A2 大阪、B1 Tokyo），向 ZIP sharedStrings.xml 第一项注入 `<rPh sb="0" eb="2"><t>トウキョウ</t></rPh><phoneticPr .../>` → 安装 build →右栏打开 dump：
  `—— 工作表 Phonetic ——\n東京 | Tokyo\n大阪`
  注音 `トウキョウ` 不再出现，正文/富文本与列对齐保持。截图 `docs/reference/android-screens/xlsx-phonetic-runs-1080.png`；删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 126 单测不变、assembleDebug/lintDebug通过。
- 限制：只跳过 `rPh` 内文本；未读取 phoneticPr/注音排版属性；未对 sharedStrings 富文本 `<rPh>` 之外如 `<phoneticPr>` 文本（本来无 t）处理；inlineStr 的 rPh（若有）未走此 sharedStrings 分支，未专项验证；解析仍是纯文本，不含字体/颜色。
## v0.500.0 第 389 轮：inlineStr 的内联注音也跳过

- v0.499 只在 sharedStrings.xml 的 si 解析里跳过 rPh；openpyxl 默认把字符串写到 worksheet `<c t="inlineStr"><is><t>…</t><rPh>…</rPh></is></c>`，该路径之前 `t` 一律 append，仍会把注音拼入单元格。
- 工作表解析新增 `cellPhoneticDepth`（每个 `<c>` 重置0）：START `rPh` +1，END `rPh` -1；`t` 仅 depth==0 时 append 到 `cellValue`，`nextText` 后仍重置 event。sharedStrings 的 fix 保留，富文本普通 run 与数值/字符串类型分支不变。
- 真机：openpyxl 生成 InlinePhonetic 表 A1 東京、B1 Tokyo、A2 大阪（无 sharedStrings，sheet XML 为实体 &#26481;&#20140;），向 ZIP sheet1.xml 的 A1 `<is><t>東京</t></is>` 注入 `<rPh sb="0" eb="2"><t>トウキョウ</t></rPh><phoneticPr fontId="1"/>` →安装 build→右栏打开 dump：
  `—— 工作表 InlinePhonetic ——\n東京 | Tokyo\n大阪`
  注音未出现。截图 `docs/reference/android-screens/xlsx-inline-phonetic-1080.png`；删 Host probe（exists_after=False）重启OK；126 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅跳过 rPh inner t；inlineStr 富文本/字体/颜色仍未渲染；未测试 nested/多个 rPh 的复杂结构（深度计数会逐一处理）；畸形 rPh 可能让后续文本被跳过（无容错恢复）。
