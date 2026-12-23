# UI smoke 的 UiAutomation 瞬态重试（v0.532.0，第 421/534 轮）

- 背景：v0.531 发布后模拟器曾出现 `uiautomator dump` exit137 / `java.util.concurrent.TimeoutException: Timeout while connecting UiAutomation`，logcat 指向 SystemUI ANR/高负载，一次性打死整轮 16 PASS 脚本（应用本身截图正常）。重启模拟器并禁用非必要 Google 背景包后稳定。
- `tools/ui-smoke.mjs` 的 `dump()` 从“一次失败就抛出”改为最多 3 次尝试：
  - 第1次 `uiautomator dump` 或 `exec-out cat` 抛错/未返回 `<hierarchy>` 时：若未设置 `DSH_SMOKE_NO_UIAUTO_HEAL=1`，`adb shell am force-stop com.android.systemui` 只重启 SystemUI（不动被测 app、Host、adb reverse），同步等待约12秒；
  - 第2次失败：同步等约2.4秒后第3次重试；三次仍失败才抛出原错误；
  - 正常路径零额外等待，不改变16项断言/坐标。
  - 新增 `sleepSync`（Atomics.wait）避免 async 化整个 dump 调用链。
- 验证：`node --check tools\ui-smoke.mjs` exit0；当前稳定模拟器（emulator-5556，adb reverse已恢复，animation scale0）运行 `node tools\ui-smoke.mjs`→**16 PASS行 / exit0**（chat/left/right/plugins/settings/automation/files/terminal/trajectory/tool-details/read_image 全通过）。133 单测/assemble/lint 本轮未变。
- 限制：本轮只走正常路径，未故意再制造 UiAutomation 卡死来验证 heal 分支；它是测试工具韧性修复，不改变 app 代码；若卡死不是 SystemUI可恢复（例如 adb offline）仍会失败；可用 `DSH_SMOKE_NO_UIAUTO_HEAL=1` 禁用自动 force-stop。
