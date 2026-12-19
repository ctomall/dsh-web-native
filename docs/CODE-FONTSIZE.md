# Markdown 代码应用 ui-theme.codeFontSize（v0.102.0）

- ui-theme 有 codeFontSize（默认11）；之前 Markdown 内联代码固定13sp、围栏代码块固定12sp。
- `DshThemePreference` 增 `codeFontSize`；ChatScreen ui-theme describe 读 codeFontSize（coerce8..24）并写 log `... code=16`。
- MarkdownContent 获取 `codeDelta = codeFontSize - 11`（下限 -3）：
  - inlineCodeSize = 13 + delta → inlineMarkdown 的 SpanStyle Monospace 字号；默认11→13保持原样；
  - blockCodeSize = 12 + delta（行高 blockCodeSize+6）→ 围栏代码块。
  - `inlineMarkdown(text, codeFontSize: Int = 13)` 新增参数，递归 bold 也传同一字号；旧调用默认13。
- 新增 MarkdownTest `inlineCodeUsesProvidedFontSize`：18→存在18.sp span，默认→13.sp；总单测 **29→30** 全过。
- 真机：settings/update codeFontSize=16 → 重启 log `chat font size=14 ... terminal=13 code=16`；还原11 重启 log code=11。
- assembleDebug 通过。
- 限制：没有拿到含围栏代码块的可视聊天样本对比截图（仅编译/单测验证）；未应用 codeFontFamily/textFontFamily/terminalFontFamily；UI 设置没有单独 code font控件。
