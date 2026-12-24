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
