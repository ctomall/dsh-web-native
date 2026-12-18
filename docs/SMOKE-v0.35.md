# v0.35.0 真机全流程冒烟验收（屏幕录制）

- 目标：在当前 debug 构建（连接隔离的参考 DSH host，无 API Key）跑一遍「开侧栏 → 新建会话 → 输入发送 → 轨迹 → 返回对话」并录屏。
- 录制：`docs/reference/android-videos/v0.35-smoke.mp4`（`adb shell screenrecord --time-limit 30 --bit-rate 2000000`，约 30s，1.48 MB）
- 截图：`docs/reference/android-screens/chat-v35-smoke-result.png`、`chat-v35-smoke-trajectory.png`

## 步骤与证据

1. 启动 debug（已保存 DSH connection）→ 进入真实会话 73391（4 轮 66 步）。
2. 点左上 SidebarOpener → 侧栏展开。
3. 点「新会话」→
   - logcat: `session/create ok: session-6322cb72-bd30-4073-9b7d-3522ff6edde4`
   - logcat: `session/page ok: session=...6322... pages=1 records=3 mapped=0`
   - UI: 「新会话 / 对话 / 轨迹 / 请选择模型 / 0 轮 0 步 · 0 tok/s / 0 tok · 缓存命中 0% / 0%」
4. 输入 `smoke` 并点发送：
   - logcat: `session/prompt ok: session-6322...`
   - 约 0.2s 后就出现 `session/page ok ... records=19 mapped=2`（即时刷新）；之后轮询到 records=19 mapped=2。
   - UI: 用户气泡 `smoke` (01:34) + 红色错误块「处理失败 llm-deepseek: no API key for provider route ...」+ 1 轮 1 步 · 0 tok/s。
   - 这是参考 host 无模型凭据的预期错误，不是客户端错误。
5. 点「轨迹」→ 显示时间线/推理/工具行（`chat-v35-smoke-trajectory.png`）；点回「对话」。
6. 屏幕录制在 30s 限时后正常结束，adb pull 得到 1,482,614 bytes。

## 说明 / 未覆盖

- 只做真机验证与录制，没有修改功能代码（版本号 + 文档更新）。
- 未验证成功回答 / 流式，因为隔离参考 host 没 API key。
- 屏幕录制是 390×844 debug 窗口；不包含设置页及各子页面的巡检（那些有独立截图记录）。
