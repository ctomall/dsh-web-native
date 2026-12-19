# Composer 左下「添加文件或调用指令」+ 按钮 v1（v0.79.0）

- 之前 Home HeroComposer 与 Chat ComposerCard 的 plus 按钮都是 `.clickable {}`。
- 现在：
  - HeroComposer plus：`onStateChange(state.withDraft(state.draft + "@"))`；
  - Chat：新增 `onAttachClick` 参数，从 ChatScreen 调用处传 `ui = ui.withDraft(ui.draft + "@")`；同时一路传给 InputBar → ComposerCard；
  - 点击 plus 即向当前草稿末尾插入一个 `@`，进入需要提及文件/对话的输入提示。
- 真机：Chat（selected smoke）底部「添加文件或调用指令」bounds [96,2346][144,2394] → tap → EditText text=`@`。随后 force-stop 清掉内存草稿。
- 28 单测 + assembleDebug 通过。

## 限制 / 未做

- 只是插入 `@` 作为输入提示；没有真正的 mention 自动完成/文件选择/附件上传 picker，也不会弹出候选菜单。
- Home 同逻辑只通过编译，未单独真机点击；插入字符会进入当前会话/Home draft，未持久化。
- 没有「/ 调用指令」菜单或附件 chip。
