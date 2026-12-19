# 会话重命名 v1（v0.50.0）

## 协议

- `session/rename` args `{request:{sessionId, title}}`；result `{title, seq}`（schema 描述“Rename one Session after explicitly resuming it.”）。
- 参考 host 真机验证：把 `session-73391...` 从「用安卓原生复刻 dsh 手机端」改为「… V50」→ 返回 accepted title；测试后用同一 API 还原原名，server 返回原 title 成功。

## Android 实现

- `DshApiClient.sessionRename(sessionId, title): String`（返回 accepted title，空则用请求值）。
- `SidebarDrawer` 新增 `onRenameSession: suspend (String,String)->String`。
- 每个 `SessionRow` 原本只显示装饰性省略号（contentDescription `会话“<title>”的操作`）现在是可点击入口：点击打开 `Dialog`（300 宽、bgLayer1、radius16、0.5 borderL3）。
  - 标题「重命名会话」；BasicTextField 预填当前 title；取消 / 保存按钮；
  - 保存中禁用；错误在字段下用 error 色显示；成功后 `renameTarget=null` 关闭；
  - 空 title 不能保存（按钮置灰）。
- ChatScreen 传入 suspend lambda：`DshApiClient(conn).sessionRename(id,newTitle)` → log `session/rename ok: <id> title=…` → `ui.copy(sessions=更新 title, title=当前选中则同步)`。
- 真机：打开侧栏 → 点首条 ellipsis (`会话“用安卓原生复刻 dsh 手机端”的操作` bounds [735,1686][783,1734]) → 对话框出现 → 字段是原标题 → 光标移到末尾追加 ` V50` → 隐藏键盘 → 点保存 → 侧栏标题变为「… V50」，log `session/rename ok`。截图 `chat-v50-rename.png`。随后用 page fetch 还原原标题。
- 23 条单测 + assembleDebug 通过。

## 未做 / 限制

- 省略号不再显示会话菜单，而是直接打开重命名 dialog；其它会话操作（归档/删除/置顶等）未做。
- 没有输入长度校验（只 trim 并禁止空）；没有 `seq` 返回值/冲突处理、重新拉 `session/list`、失败 toast；打开 dialog 的键盘弹出/滚动适配未测。
- 参考网页重命名入口/视觉未对照；这是 native 侧栏交互的自定义 dialog。
