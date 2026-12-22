# 聊天模型菜单的单选语义（v0.503.0，第 392/505 轮）

- v0.502 给权限菜单加了 Role.RadioButton；同页 composer 的模型下拉 `ModelMenu` 仍用普通 clickable，当前模型只靠右侧勾图标，屏幕阅读器无法判断选中项。
- `ChatScreen.ModelMenu` 的模型行（models 非空时）从 `.clickable { onSelect(model) }` 改为 `.selectable(selected = model == current, role = Role.RadioButton) { onSelect(model) }`。空模型提示行仍不可点；布局/文案/选中模型回调不变。
- 真机（含改动 debug，OK 当前 DeepSeek-V4.1-Flash）：点 composer 模型标签 650,2260 → uiautomator dump：
  - `DeepSeek-V4.1-Flash` 行 bounds `[197,1993][805,2082]`：`checkable=true checked=true enabled=true`
  - `DeepSeek-V4-Pro` 行 bounds `[197,2082][805,2208]`：`checkable=true checked=false enabled=true`
  模型名文本节点为 `DeepSeek-V4.1-Flash` / `DeepSeek-V4-Pro`；未实际切换模型。截图 `docs/reference/android-screens/chat-model-radio-semantics-1080.png`；重启后 OK 当前模型不变。
- `node tools\ui-smoke.mjs`→16 PASS行/exit0；126 单测、assembleDebug、lintDebug通过。
- 限制：仅模型菜单行的单选语义；模型列表来自 Host `modelSelection`/可用模型，空列表仍显示原提示；未做 TalkBack 焦点/朗读顺序、工作区/模式/更多菜单仍未做无障碍语义。
