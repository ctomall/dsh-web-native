# Chat 更多菜单复制反馈（v0.75.0）

- 「复制会话为 Markdown」：调用 clipboard.setText，然后 `Log.i("DshClipboard", "copied session markdown chars=N")` + Toast「已复制会话 Markdown」，再 onDismiss。
- 「复制 Session ID」：setText 后 `Log.i("DshClipboard", "copied session id len=N")` + Toast「已复制 Session ID」。
- 真机：安装后 Chat → 更多操作 → 点「复制会话为 Markdown」→ log chars=251；再开菜单点「复制 Session ID」→ log len=44。
- 截图 `chat-v75-copy-toast.png`（输出画面；是否捕获到 Toast 取决于时机）。
- 26 单测 + assembleDebug 通过。
- 限制：只是本地 Toast/log；未读取系统剪贴板逐字验证；无复制失败处理（setText 同步成功）。

## v0.84.0：消息气泡复制按钮 Toast/log
- ChatScreen MetaRow（用户气泡下方时间旁的复制按钮）原来只 clipboard.setText(copyText)。
- 现在在 clickable 里 setText 后 log `DshClipboard: copied message chars=N` + Toast「已复制消息」；MetaRow 用 LocalContext.current 取 context。
- 真机：Chat 73391页首 uiautomator 可见 5 个 content-desc=复制；点第一个 bounds [987,363][1035,411] → log `copied message chars=12`。截图 chat-v84-message-copy.png。
- 28 单测 + assembleDebug 通过。
- 未读回系统剪贴板逐字验证；仅 MetaRow/user 气泡复制入口，其它可能未带反馈的复制入口仍需同查。
