# UI smoke 的 UiAutomation 瞬态重试（v0.532.0，第 421/534 轮）

- 背景：v0.531 发布后模拟器曾出现 `uiautomator dump` exit137 / `java.util.concurrent.TimeoutException: Timeout while connecting UiAutomation`，logcat 指向 SystemUI ANR/高负载，一次性打死整轮 16 PASS 脚本（应用本身截图正常）。重启模拟器并禁用非必要 Google 背景包后稳定。
- `tools/ui-smoke.mjs` 的 `dump()` 从“一次失败就抛出”改为最多 3 次尝试：
  - 第1次 `uiautomator dump` 或 `exec-out cat` 抛错/未返回 `<hierarchy>` 时：若未设置 `DSH_SMOKE_NO_UIAUTO_HEAL=1`，`adb shell am force-stop com.android.systemui` 只重启 SystemUI（不动被测 app、Host、adb reverse），同步等待约12秒；
  - 第2次失败：同步等约2.4秒后第3次重试；三次仍失败才抛出原错误；
  - 正常路径零额外等待，不改变16项断言/坐标。
  - 新增 `sleepSync`（Atomics.wait）避免 async 化整个 dump 调用链。
- 验证：`node --check tools\ui-smoke.mjs` exit0；当前稳定模拟器（emulator-5556，adb reverse已恢复，animation scale0）运行 `node tools\ui-smoke.mjs`→**16 PASS行 / exit0**（chat/left/right/plugins/settings/automation/files/terminal/trajectory/tool-details/read_image 全通过）。133 单测/assemble/lint 本轮未变。
- 限制：本轮只走正常路径，未故意再制造 UiAutomation 卡死来验证 heal 分支；它是测试工具韧性修复，不改变 app 代码；若卡死不是 SystemUI可恢复（例如 adb offline）仍会失败；可用 `DSH_SMOKE_NO_UIAUTO_HEAL=1` 禁用自动 force-stop。

## v0.559.0 第 448 轮：restartReady 增加击稳等待，减少连续重启的 tap 竞态

- 背景：v0.558 的多次 smoke 中，在快速连续 `force-stop → am start -W → uiautomator` 后偶发 left-sidebar/right-sidebar/tools 等后续断言失败；重启 SystemUI 后同一脚本通过。推测是旧任务/首帧未稳定时 taps 被吞或 uiautomator 看到旧层级。
- `tools/ui-smoke.mjs`：
  - `restart()`：`am force-stop` 后增加 `sleepSync(500)`，再 `am start -W`，让 ActivityTaskManager 观察到进程死亡，减少复用旧 task 的概率；
  - `restartReady()`：首次等 `OK`（20s）后 `sleep(500)`，再要求第二次 `OK` dump（10s），然后 `sleep(1500)`（原 1200）；总每轮重启多约 1.3s，避免 OK 刚出现就点击；
  - 16个断言语义与坐标不变，dump() 的 3次/SystemUI 自愈逻辑未改。
- 验证：`node --check tools\\ui-smoke.mjs` exit0；在刚通过的稳定模拟器上运行 `node tools\\ui-smoke.mjs`→**16 PASS行/exit0**（chat 到 read-image-preview 全通过）；140单测、assembleDebug/lintDebug本轮无 app 代码变化仍通过。
- 限制：本轮只在当前稳定模拟器跑了一次完整通过；未故意制造冷启动慢/旧任务竞态来验证概率下降；该修复仅测试脚本，不改变 app；显示驱动/系统整体卡住仍可能失败（可再试 dump 自愈或重启 SystemUI）。

## v0.560.0 第 449 轮：加固后连续两次完整 16 PASS 记录

- 在 v0.559.0 的 restartReady 击稳版本上，不改代码、不重启 SystemUI/模拟器，连续运行两次 `node tools\\ui-smoke.mjs`：
  - 第一次：16 PASS行 / exit0（见 v0.559 轮记录）
  - 第二次：16 PASS行 / exit0（同一构建，紧接上一轮；chat → left-sidebar → right-sidebar → plugins/settings/automation/files/terminal → trajectory → details/copy → read_image preview 全部通过）
- 这是 v0.558 轮发现多次偶发失败后的连续两次通过证据；仍不能证明以后绝不抖（测试机资源/系统UI状态会变化）。140单测、assembleDebug/lintDebug仍通过，app代码无变化。
