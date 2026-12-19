# 终端应用 ui-theme.terminalFontSize（v0.101.0）

- ui-theme（settings/describe）除 fontSize 外还有 `terminalFontSize`（默认13）；之前 TerminalPanel 固定输出/输入字体 13sp。
- `DshThemePreference` 新增 `terminalFontSize` mutable state（默认13）。
- ChatScreen 的 ui-theme describe 成功读取 `terminalFontSize`，coerce 8..24 后写入；log `DshTheme chat font size=14 (ui-theme.fontSize) terminal=16`（已修复字符串插值）。
- TerminalPanel 读取 DshThemePreference.terminalFontSize：
  - 输出文本 fontSize=terminalFontSize.sp，lineHeight=1.423×sp（13→18.5 倍率）；
  - 输入框 BasicTextField fontSize同，lineHeight=1.5×sp；提示/状态/发送按钮仍13sp。
- 真机：settings/update terminalFontSize=16 → 重启 log terminal=16 → 打开新终端显示 cmd.exe banner（F:\erp>）→ 截图 chat-v104-terminal-font16.png；API 还原 terminalFontSize=13 重启 log terminal=13。
- 29 单测 + assembleDebug 通过。

## 限制

- App 的通用设置 UI 只有字号大小(影响聊天)入口，没有单独 terminalFontSize 控件；本次只读 host ui-theme 应用。
- 未做 codeFontSize/textFontFamily/codeFontFamily/terminalFontFamily；终端仍纯文本无 xterm。
