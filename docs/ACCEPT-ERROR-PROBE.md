# 错误 / 离线态验收尝试（v0.185.0，第 188 轮）

## 目的

accept-screens 仍缺「错误态」截图；本轮尝试用系统离线开关在 emulator 上触发 app 的连接失败 UI。

## 尝试与观察（emulator-5556，light）

1. `cmd connectivity airplane-mode enable` → 返回 Complete；force-stop → am start -W → 等 4s → dump
   仍有 OK 标题 / 对话 / 轨迹 / 完整历史（model changed、已完成 2秒、终端截图回复…）。无「连接/错误/失败/重试」提示。
2. `svc wifi disable` → 等 3s → dump 仍是同一对话（缓存内容）；无错误 UI。logcat 只有 GMS:
   `GoogleApiManager: The service for cwhv is not available: SERVICE_DISABLED` 等，无 Dsh 连接错误日志。
3. 判断：emulator 到 host 的 10.0.2.2:53999 走虚拟以太网，airplane/wifi 开关没有切断该路；所以没进入 error state。
4. 恢复：`svc wifi enable`（`cmd wifi status` → Wifi is enabled / not connected）、`cmd connectivity airplane-mode disable`
   → `cmd connectivity airplane-mode` 返回 disabled；force-stop/restart → app 仍显示 OK 标题、对话内容、10 轮 12 步、
   221.2K tok / 缓存命中 81%。

## 结论 / 限制

- **本轮未取得错误态截图**；accept-screens 的「错误态」缺口保持 pending。
- 未停 host 进程、未改 host 地址/端口、未断虚拟以太网（避免影响正在运行的 DSH host 与任务会话）。
- 不能由本轮推断 app 对真实连接失败有/没有错误提示；只记录了「系统 airplane mode / wifi disable」在当前 emulator 无效这一事实。
- 无代码改动。
