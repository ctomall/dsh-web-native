# Chat 更多菜单复制反馈（v0.75.0）

- 「复制会话为 Markdown」：调用 clipboard.setText，然后 `Log.i("DshClipboard", "copied session markdown chars=N")` + Toast「已复制会话 Markdown」，再 onDismiss。
- 「复制 Session ID」：setText 后 `Log.i("DshClipboard", "copied session id len=N")` + Toast「已复制 Session ID」。
- 真机：安装后 Chat → 更多操作 → 点「复制会话为 Markdown」→ log chars=251；再开菜单点「复制 Session ID」→ log len=44。
- 截图 `chat-v75-copy-toast.png`（输出画面；是否捕获到 Toast 取决于时机）。
- 26 单测 + assembleDebug 通过。
- 限制：只是本地 Toast/log；未读取系统剪贴板逐字验证；无复制失败处理（setText 同步成功）。
