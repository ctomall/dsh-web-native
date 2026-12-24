# 终端输出搜索高亮（v0.650.0，第 539/652 轮）

- 补齐 `gap-tools` 中“终端搜索视图”的首个可用版本：在 `TerminalPanel` 标题栏新增放大镜按钮（`contentDescription` 为「搜索终端」/「关闭终端搜索」，Role.Button）。
- 展开搜索栏：放大镜图标 + `BasicTextField`（占位「搜索终端输出…」）+ 匹配计数（`N 处` 或「无匹配」）+ 清空按钮（contentDescription「清空终端搜索」，Role.Button）。收起搜索栏时清空 query。
- 匹配逻辑：`remember(displayText, searchQuery)`，非空 query 用 `Regex(Regex.escape(searchQuery), RegexOption.IGNORE_CASE).findAll(displayText)` 取所有 `IntRange`；按字面量匹配（不把输入当正则），不区分大小写，基于当前 `terminalPlainText` 的可见文本（已去除控制序列）。
- 高亮逻辑：用 `buildAnnotatedString` 将每个匹配区间包在 `SpanStyle(background = DshColors.accent.copy(alpha = 0.32f))` 中，其余原样输出；仍是同一个垂直滚动 `Text`，不改终端输出内容/光标模型。空查询或无匹配时保持普通文本。
- 清空按钮仅清 query，不关闭搜索栏；标题栏放大镜再次点击关闭搜索并清 query；终端重连/输出刷新时搜索栏状态保持。
- 真机验证（v0.650.0，emulator-5556，debug 构建，临时 ADBKeyboard）：
  - 展开后标题按钮 desc 从「搜索终端」变「关闭终端搜索」；搜索框 EditText `focused=true`。
  - 输入 `IRM` → 输入框 text=IRM，计数 `1 处`，截图 `docs/reference/android-screens/terminal-search-irm-1080.png`（1080×2400，77033B，sha256 61340af2…）；图中 `aXbcdef|IRM` 的 IRM 有高亮底色。
  - 点「清空终端搜索」→ EditText text空，计数与清空按钮消失，搜索栏仍开。
  - 输入小写 `replace` → 计数 `1 处`（不区分大小写匹配 REPLACE）。
  - 输入 `zzz` → `无匹配`。
  - 点放大镜关闭 → 经 Back 收起侧栏再打开终端，标题只显示「搜索终端」（无搜索栏/计数/清空按钮），原 IRM/REPLACE 终端内容仍完整；重新点放大镜可再次展开。
  - 测后 Gboard 恢复、ADBKeyboard disable+uninstall、临时 APK 删除；`node tools\ui-smoke.mjs` → **16 PASS 行 / exit0**（terminal-cleared 分支，因先前真实 PTY 测试已 Clear-Host）。
- 质量门：168 JVM 单测、assembleDebug、lintDebug 通过；ROLE-AUDIT **total=181 withRole=173 intentional=8 PASSED**（新增两个带 Role 的可点按钮）。无新单测断言（Compose UI）。
- 限制：首版只做可见全文的匹配计数与高亮，**无上一处/下一处跳转、无自动滚动到匹配、无正则/大小写开关、无跨行重组语义**；搜索不覆盖已丢弃的控制串；文本非常大时每次 query/displayText 变更会重新扫描。它是搜索高亮视图，不是完整终端搜索器。

## v0.651.0 第 540 轮：终端搜索开关纳入 ui-smoke（自动回归）

- `tools/ui-smoke.mjs` 在现有 terminal-cleared/banner 校验后新增两步（不需要文本输入）：
  - 固定点 tap(437,50) 打开搜索 → `check('terminal-search-open', dump(), ['关闭终端搜索'])` PASS。
  - 再 tap(437,50) 关闭 → `check('terminal-search-closed', dump(), ['搜索终端'])` PASS。
- 当前完整 `node tools\ui-smoke.mjs` 输出 **18 PASS 行 / exit0 / UI-SMOKE PASSED**（新增terminal-search-open/closed；此前16行）。终端此次仍清屏走 terminal-cleared；不依赖ADBKeyboard/Gboard。空query placeholder UIAutomator未暴露，因此smoke只断言箭头toggle；输入/计数/无匹配/清空仍为v0.650手动真机验证。
