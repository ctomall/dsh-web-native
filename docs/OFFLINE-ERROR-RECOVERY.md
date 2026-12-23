# 会话加载失败错误态与重试恢复验收（v0.544.0，第 433/546 轮）

- 验收方法：保持参考 Host 运行，仅在设备执行 `adb reverse --remove tcp:53999`，force-stop 重启 debug app；15s 后 uiautomator dump：
  - `加载会话失败：Failed to connect to /127.0.0.1:53999`
  - `点此重试` 可点击节点 `[440,512][623,638]`，`clickable=true enabled=true`
  - 上方会话标题/模型均未成为正常 OK 状态，composer 显示「请选择模型」；未崩溃。
  - 截图 `docs/reference/android-screens/offline-session-error-retry-1080.png`（1080×2400，错误/重试文字可见）。
- 本轮小改动：`ChatScreen` 的空历史错误态「点此重试」Text 的 `clickable` 加 `role = Role.Button`（原 clickable；视觉/回调不变），给读屏显式按钮语义。未改刷新逻辑。
- 恢复：执行 `adb reverse tcp:53999 tcp:53999` 后点 531,575 → 5s 内 dump 出现 `TEXT=OK`，`加载会话失败`/`点此重试` 消失；随后 `node tools\ui-smoke.mjs`→**16 PASS行/exit0**。134 单测、assembleDebug/lintDebug通过。
- 限制：仅测试「已保存连接 cookie 但本地端口反向代理断开」的 `Failed to connect` 文本；未覆盖 401/cookie 过期、Host 返回500、流断线、重试期间 loading 动画、超时取消语义；错误截图是 light 模式；重试后未自动显示其他恢复提示。
