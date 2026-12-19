# Chat 更多菜单：下载 Session 日志 v1（v0.64.0）

- 之前「下载 Session 日志」只是 `onDismiss()`。本轮改为真实 JSON 导出。
- ChatMoreMenu 使用 LocalContext / rememberCoroutineScope：
  - 点击时快照 state.historyRecords / state.selectedSessionId / state.title；
  - `withContext(Dispatchers.IO)` 组装 JSON：`{sessionId,title,exportedAt,records:[{seq,time,type,data}]}`；
  - 写入 `context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)`（没有则 filesDir）；
  - 文件名 `dsh-session-<安全化sessionId>-<System.currentTimeMillis()>.json`；
  - 完成后在 Main 显示 Toast「已导出 N 条日志」/「导出 Session 日志失败」，log DshExport。
- 真机：打开 Chat「更多操作」（content-desc bounds [960,51][1008,99]）→ 菜单项「下载 Session 日志」([702,264][1104,324]) → 约 1.5s 后：
  - `/storage/emulated/0/Android/data/dev.dsh.webnative.debug/files/Download/dsh-session-session-73391e98-4dca-450e-abf9-2321efda34a6-1797650264113.json`（1,835,975 bytes）
  - 用 adb exec-out cat + node JSON.parse 验证：keys `sessionId,title,exportedAt,records`；`records=666`；首条 `permission/preset`；末条 `session/title`。
  - 截图 `docs/reference/android-screens/chat-v64-export.png`（菜单关闭后，Toast 可能已消失）。
- 26 条单测 + assembleDebug 通过。

## 未做 / 限制

- 写入 app-specific external Download 目录，不是公共 Downloads/MediaStore；没有系统分享/打开文件入口，Android 外不能直接看到需 adb/文件管理器。
- 文件名/JSON 是自定义 v1，不保证与 dsh 官方 session-log-export 的字段格式一致；只导出当前 state.historyRecords 已加载的事件（当前历史加载最多 20 页；若被截断可能不全）。
- 不导出附件/二进制、不压缩、不包含持久化 timeline 之外的数据；大文件在主线程外写，未测极大日志性能。
