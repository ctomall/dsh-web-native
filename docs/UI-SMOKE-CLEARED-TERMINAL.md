# UI smoke：已清除启动 banner 的终端也可判定为附着成功（v0.639.0，第 528/641 轮）

- 问题：真实 PTY 验证时 PowerShell `Clear-Host` 会清掉 `Microsoft Windows` 启动 banner，原 `tools/ui-smoke.mjs` 的 terminal 断言固定要求该 banner，于是在终端明明已附着且可输入时误报 `FAIL terminal: missing "Microsoft Windows"`（v0.634 / v0.635 / v0.638 测后均遇到）。
- 修改 `tools/ui-smoke.mjs` terminal 检查：
  - 先取 `const terminalXml = dump();`
  - 若包含 `Microsoft Windows` → 原 `check('terminal', terminalXml, ['Microsoft Windows','Ctrl+C','关闭终端标签'])` 不变；
  - 否则只接受 clear-screen 的已附着终端形态：`check('terminal-cleared', terminalXml, ['终端','Ctrl+C','关闭终端标签','&gt;'])`（`&gt;` 是 uiautomator XML 里的提示符 `>`）。
  - 若两者都不满足会失败，因此不是放宽到无关页面。
- 验证：
  - `node --check tools/ui-smoke.mjs` exit0；
  - 对真实 ADBKeyboard/Clear-Host 后的保存 dump `F:\dsh-app\.tmp\emu2\ex1.xml` 用 Node 检查：`终端 true / Ctrl+C true / 关闭终端标签 true / &gt; true / Microsoft Windows false` → 走 fallback 并通过四项；
  - 重新在当前有 banner 的新终端运行 `node tools/ui-smoke.mjs` → `UI-SMOKE PASSED` / exit0（原 banner 分支）。
- 限制：未在修复后重新把当前终端 Clear-Host 再跑完整 smoke；fallback 以旧真实 dump 验证四项。该脚本改动不影响 app 代码，无新截图/新单测。

## v0.640.0 第 529 轮：修复后真实清屏终端跑通 `terminal-cleared` 分支

- 补 v0.639 限制：本轮重新临时 ADBKeyboard 聚焦终端输入，先试 `Clear-Host`（cmd 不识别，错误；仍保留 banner），改用 cmd `cls` → 3s 后 uiautomator 确认 `Microsoft Windows=false`、`&gt;=true`、终端/Ctrl+C/关闭终端标签均 true。
- 保持该 terminal 被清屏状态，完整运行 `node tools\\ui-smoke.mjs` → `PASS terminal-cleared: "终端", "Ctrl+C", "关闭终端标签", "&gt;"`，其余15项同样 PASS，**16 PASS行 / exit0**。证明 v0.639 新 fallback 全流程真实通过，不只是对旧dump静态验证。
- 随后 IME切回Gboard、disable+uninstall ADBKeyboard、删.tmp APK；再次运行 ui-smoke（仍是 cleared terminal）→ 仍 PASS terminal-cleared / UI-SMOKE PASSED / exit0；default_input_method=Gboard。无 app 代码变更；165单测/assemble/lint。

## v0.651.0 第 540 轮：ui-smoke 增 terminal-search-open / closed（18 PASS）

- 在 terminal 校验之后固定 tap(437,50) → PASS terminal-search-open `关闭终端搜索` → 再 tap → PASS terminal-search-closed `搜索终端`。完整运行18 PASS行/exit0（此前16）；不依赖键盘输入。文档 TERMINAL-SEARCH 同步。

## v0.657.0 第 546 轮：terminal-search-open 同步断言 Aa/.* 默认关

- terminal-search-open 的 needles 改为「关闭终端搜索」「区分大小写：关」「正则表达式：关」，18 PASS/exit0，同时保障新搜索选项按钮的无障碍标签；未自动点击选项。

## v0.658.0 第 547 轮：aa/regex 开关自动往返（22 PASS）

- 新增 boundsOfDesc helper；search 打开后按 content-desc 动态定位按钮，依次验证区分大小写开/关、正则开/关及恢复默认；完整22 PASS行/exit0（之前18）。
