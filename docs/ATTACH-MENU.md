# Composer「+」菜单：附件 / @ 提及 / `/` 指令（v0.157.0，第 160 轮）

## 之前

- 第 159 轮把「+」直接改成开系统文件选择器（上传附件），丢掉了原来的「插入 @」入口（只能手输 @）。
- gap-composer 的「+ 菜单」缺失。

## 实现（ChatScreen.kt）

- 新 state `attachMenuOpen`；`onAttachClick = { attachMenuOpen = true }`。
- 在根 Box 里（ConnectionDialog 之后）加一个 `Dialog`（300dp 宽）：标题「添加附件或指令」+ 3 个可点行：
  1. `添加附件（选择文件）` → 关闭菜单；`if (!uploadBusy) uploadFilePicker.launch("*/*")`（第 159 轮的 GetContent upload 流程）
  2. `插入 @ 提及` → 关闭菜单；`ui = ui.withDraft(ui.draft + "@")` → 既有 mention picker
  3. `插入 / 指令` → 关闭菜单；`ui = ui.withDraft(ui.draft + "/")` → 既有 slash picker
- 点外面 → 关闭菜单。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 点 composer「+」→ UI dump：`添加附件或指令 @[199,995][481,1053]`、
   `添加附件（选择文件） @[199,1096][572,1149]`、`插入 @ 提及 @[199,1213][402,1266]`、`插入 / 指令 @[199,1330][385,1383]`。
2. 点「插入 @ 提及」→ log `DshMention: mention query='' files=20 sessions=21`；EditText 变 `@`；dump 出现 `文件与目录` picker。
3. 重启（清 draft）→「+」→ 点「插入 / 指令」→ log `DshSlash: commands query='' total=6`；dump `指令 @[74,1276][133,1318]`、`/compact …`。
4. 重启 →「+」→ 点「添加附件（选择文件）」→ 系统 DocumentsUI 打开（dump 有 `图片 CLICK @[64,380][273,506]` 等分类）；
   Back 取消返回 App。
5. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 这个 3 项菜单是本项目的实现（非参考截图的逐像素对照）；没有更多条目（如插件、命令 hint 等）。
- 菜单不锚定在 + 按钮上方（是居中 Dialog）；没有键盘可用的菜单导航。
- 附件流程本身的限制沿用 ATTACHMENT-UPLOAD.md（单文件/次、20MB、pending 仅本机 state 等）。
