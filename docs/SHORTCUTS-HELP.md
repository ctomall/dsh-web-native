# 设置「编辑快捷键」→ 快捷键与输入操作参考（v0.311.0，第 201/300 轮）

- `SettingsContent` 的「交互与快捷键」卡片点击「编辑快捷键」打开 Dialog「快捷键与输入操作」：
  - 聊天发送：输入框软键盘「发送」提交（`ImeAction.Send`）。
  - 终端快捷键栏：Esc/Tab/Ctrl/方向键/Home/End/PgUp/PgDn/Ins/Del/Shift+Tab/Ctrl+Space/F1–F12 的 xterm 序列。
  - Ctrl 粘滞键：5 秒/失焦/再次点按取消；Ctrl+方向、Ctrl+Space 专用键。
  - 终端提交：输入框软键盘「发送」，终端页右上 × 关闭当前终端标签。
  - 插件安装：Registry、approvedBuilds（逗号/换行分隔）、saveExact 开关。
  - 明确显示「应用内快捷键暂时固定为以上操作，自定义录键编辑尚未接入」；底部「关闭」按钮关闭。
- 真机：安装新 debug → 左侧更多 → 设置 → 上滑 3 次 → dump「编辑快捷键」@[776,1312][959,1370] → 点按 →
  dump 含所有行文本与限制说明、关闭按钮；截图 `docs/reference/android-screens/shortcuts-dialog-1080.png`；点关闭后仅「编辑快捷键」恢复，无对话框；重启回聊天。
- **只是只读参考/说明，不是可编辑快捷键实现**。`gap-settings` 仍保留：可自定义快捷键编辑器、导入 DeepSeek 会话、添加模型提供商、语言切换未做。
- 61 单测（未增）、assembleDebug/lintDebug 通过；未重跑完整 UI 冒烟。
