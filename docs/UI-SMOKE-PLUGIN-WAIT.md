# UI smoke：插件列表加载完成等待（v0.472.0，第 361/474 轮）

- 背景：v0.469.0 修复验证后有一次 `node tools/ui-smoke.mjs` 在 `plugins` 处失败：
  `FAIL plugins: missing "本机插件", "插件包", "已启用"`，立即重跑16 PASS。之前脚本只 `waitForDump('插件包', 10000)`，命中的字符串可能在列表尚未真正加载完成时出现/残留；check 紧接着要求三项同时存在，属于一次性快照竞态。
- 修改 `tools\ui-smoke.mjs`：新增 `waitForDumpAll(needles, timeoutMs=10000)`，每500ms dump 直到 **所有** needle 都出现或超时，返回最后一次 xml；
  - 插件步骤改用 `waitForDumpAll(['本机插件','插件包','已启用'],10000)`，再 `check('plugins', ...)`；其它步骤/通过标准未改。
- 验证：改动后实跑 `node tools\ui-smoke.mjs` → `UI-SMOKE PASSED`、16 PASS行/exit0。未尝试人为制造插件加载延迟；它只是把原先多次间歇性出现的快照竞态改为等待完整列表。
- 118 单测不变；app 代码/版本未变（本轮仅测试脚本与文档）。

- v0.492.0：同样原理加强 automation 步骤：tap侧栏后sleep650→900，waitForDumpAll(自动化任务/新建/已开启/已暂停,5s)，若仍缺新建则重tap200,450一次再等10s；修复dark走查后重启首次tap被侧栏动画吞掉导致两次FAIL automation（手动补tap可进入，其它步骤PASS）。修复后连续两次16 PASS/exit0。见DARK-ACCEPTANCE-2026-12-22-LATEST.md。
- v0.501.0：OK 历史继续增长（新增多次 /permission 命令后当前可见摘要从「2 项 ›」变成「4 项 ›」）导致 chat-process-summary 固定断言与后续失败；同时热重启后仅固定 sleep5500 会早于 UI 恢复，左侧栏/右栏 tap 被吞（right-sidebar-start/files/left-sidebar 等间歇 FAIL）。修复：新增 `restartReady()`（am force-stop/start→waitForDump('text="OK"',20000)→sleep1200），替换脚本中所有 `restart(); await sleep(5500)`（首轮/末轮也统一）；chat-process-summary 先 waitForDumpAll(['已搜索代码'],12000) 再取当前可见 `text="(N 项 ›)"`，用该 N 动态断言详情 dialog；dialog 只断言必定可见的「搜索」「复制」「关闭」，不假定 4 项时第二项「读取」仍在首屏（需滚动）。修复后连续两次 UI-SMOKE PASSED 16 PASS行/exit0。
