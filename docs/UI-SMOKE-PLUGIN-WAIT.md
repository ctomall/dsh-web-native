# UI smoke：插件列表加载完成等待（v0.472.0，第 361/474 轮）

- 背景：v0.469.0 修复验证后有一次 `node tools/ui-smoke.mjs` 在 `plugins` 处失败：
  `FAIL plugins: missing "本机插件", "插件包", "已启用"`，立即重跑16 PASS。之前脚本只 `waitForDump('插件包', 10000)`，命中的字符串可能在列表尚未真正加载完成时出现/残留；check 紧接着要求三项同时存在，属于一次性快照竞态。
- 修改 `tools\ui-smoke.mjs`：新增 `waitForDumpAll(needles, timeoutMs=10000)`，每500ms dump 直到 **所有** needle 都出现或超时，返回最后一次 xml；
  - 插件步骤改用 `waitForDumpAll(['本机插件','插件包','已启用'],10000)`，再 `check('plugins', ...)`；其它步骤/通过标准未改。
- 验证：改动后实跑 `node tools\ui-smoke.mjs` → `UI-SMOKE PASSED`、16 PASS行/exit0。未尝试人为制造插件加载延迟；它只是把原先多次间歇性出现的快照竞态改为等待完整列表。
- 118 单测不变；app 代码/版本未变（本轮仅测试脚本与文档）。

- v0.492.0：同样原理加强 automation 步骤：tap侧栏后sleep650→900，waitForDumpAll(自动化任务/新建/已开启/已暂停,5s)，若仍缺新建则重tap200,450一次再等10s；修复dark走查后重启首次tap被侧栏动画吞掉导致两次FAIL automation（手动补tap可进入，其它步骤PASS）。修复后连续两次16 PASS/exit0。见DARK-ACCEPTANCE-2026-12-22-LATEST.md。

