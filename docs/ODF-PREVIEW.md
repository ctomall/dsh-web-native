# 文件预览：OpenDocument 文本提取（ODT/ODS/ODP 的 content.xml）（v0.171.0，第 174 轮）

## 之前

- PDF/DOCX/PPTX/XLSX 已能文本预览；`.odt/.ods/.odp` 还在 UNVIEWABLE_BINARY_EXTENSIONS → 二进制不支持。

## 实现

- `FilePreviewKind` 新增 `Odf`；新 ODF_EXTENSIONS={odt,ods,odp}；`ext in ODF_EXTENSIONS -> FilePreviewKind.Odf`（binary 名单之前）。
- `WorkspaceFilePreview` 新 Odf 分支：
  - `workspaceFilesReadBytes` → `ZipInputStream` 找 `content.xml`（entry.name 反斜杠兼容）→ `Xml.newPullParser()` namespaces 关；
  - 遍历事件：START_TAG localName `p`/`h` → `paragraphDepth++`；TEXT 事件且 depth>0 → `extracted.append(parser.text)`；
    END_TAG `p`/`h` → depth-- 并 append `\n`（所以 `<text:span>` 等嵌套内文字也会被收进来）；
  - 输出 `loadedText=trimEnd('\n')`；eof=true；log
    `DshFiles: workspaceFiles/odf preview ok: <path> bytes=369 chars=37`；缺 content.xml → `ODF 缺少 content.xml`；异常 → `读取 OpenDocument 失败：…`。
  - 渲染分支（Xlsx 后、Binary 前）：小字 `OpenDocument · 提取文本（段落）` + loadedText（空 → `(空文档)`）。
- 试验发现：最初用 `parser.nextText()` 取段落文本，遇到嵌套 `<text:span>` 抛
  `XmlPullParserException: END_TAG expected (position:START_TAG <text:span>…)`；改为 depth + TEXT 事件后嵌套文本正常。
- `FilePreviewKindTest`：Binary 例子 `report.ods` 改 `report.pages`（仍 Binary）；追加 Odt/Ods/Odp 断言 → 仍 44 条全过。

## 真机验证（emulator-5556，参考 host）

1. PowerShell 写 `.tmp/odt-probe/content.xml`：`<text:h>ODT 标题</text:h>`、`<text:p>Hello DSH ODT!</text:p>`、
   `<text:p>第二段 <text:span>带 span 的文本</text:span>。</text:p>` → `ZipFile.CreateFromDirectory` → 369B `odt-probe.odt` → host 工作区根。
2. 安装重启 → 右栏 → 工作区文件 → 搜索 `probe` → 结果 `odt-probe.odt @[105,470][325,510]` → 点 200,490。
3. log `DshFiles: workspaceFiles/odf preview ok: odt-probe.odt bytes=369 chars=37`。
4. UI dump：标题 `odt-probe.odt @[844,26][1064,74]`、tab、`OpenDocument · 提取文本（段落） @[42,224][509,266]`、
   正文 `ODT 标题\nHello DSH ODT!\n第二段 带 span 的文本。 @[42,287][401,431]`（标题+两段+嵌套 span 文本都正确）。
5. 截图 `chat-v150-odt-preview.png`；测试后删除 host 工作区的 `odt-probe.odt`。
6. 44 条单测 + assembleDebug 通过。

## 未做 / 限制

- 只抽 `content.xml` 的段落文本（`text:p`/`text:h`）：无样式/字体/颜色/列表/表格结构/图片/图表/批注/页眉页脚；
- ODS 单元格中的 text:p 会各自一行（不还原行列结构）；ODP 文本顺序依赖 content.xml，未按页；
- 只 odt/ods/odp（未 .odg/.ott 等）；TEXT 事件含 XML 里原始空白，可能与编辑器显示有差异；整文件读入、无分页/搜索；
  未测真实 LibreOffice 导出、加密或损坏 ODF。
