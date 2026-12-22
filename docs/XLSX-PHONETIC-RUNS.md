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
