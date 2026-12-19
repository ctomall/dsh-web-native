# v0.65.0 真机录屏冒烟（2026-12-19）

## 产物

- `docs/reference/android-videos/v0.65-smoke.mp4` — `adb shell screenrecord --time-limit 45 --bit-rate 3500000`，文件 3,196,331 bytes（约 45 秒）。
- `docs/reference/android-screens/chat-v65-smoke-final.png` — 录制末尾截图，终端显示 `echo v65smoke` + 输出。

## 录制流程（adb input 串行驱动）

1. force-stop + 启动 debug v0.64.0 → 首屏 Chat 会话「用安卓原生复刻 dsh 手机端」（当前已加载历史，有 refreshcheck/错误块）。
2. 内容区上滑（585,2000→585,1000）展示历史。
3. 点「轨迹」tab (273,178) → 列表出现 reasoning / skill / pwsh 行。
4. 点第一条 pwsh 行 (500,777) → 工具调用详情弹层（标题/参数/关闭）。
5. 点关闭 (955,516) → 回轨迹；点「对话」tab (100,178) 回聊天。
6. 点右上「打开右侧边栏」(1092,75) → 右侧「开始」页 → 点「工作区文件」(321,1063) → 真实文件列表 → 上滑一屏 → 系统返回回 Chat。
7. 再开右侧边栏 → 点「新建终端」(321,1310) → 新终端出现 Windows banner/prompt。
8. 点终端底部输入框 → `adb shell input text 'echo%sv65smoke'` → 按 Enter（IME Send）→ log:
   - `DshTerminal: write seq=1 chars=14`
   - `DshTerminal: idle snapshot refresh token=1 after 750ms`
   - 录屏结束时 uiautomator 文本含 `v65smoke` **2 次**（回显+输出）。
9. 录制到 45 秒自动结束。原本后续准备的设置操作未进入（键盘返回键先收键盘，后续 tap 留在终端页面），本次视频不包含设置/文件预览演示。

## 说明

- 这是经过 v0.35 后 30 次迭代后的第二次真机全流程冒烟片段，覆盖「聊天→轨迹详情→文件列表→新建终端+IME 输入」的跨页面通路；**不覆盖全部页面**。
- 录屏是在 debug 包（versionName 0.64.0）上录制，清单作为 v0.65.0 的验收证据随本轮发布，无代码变更。
- 26 条单测 + assembleDebug 通过；参考 host 仍无 API key，所以本次没有成功回答片段。
