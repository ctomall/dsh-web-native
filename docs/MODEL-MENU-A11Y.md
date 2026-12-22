# 聊天模型菜单的单选语义（v0.503.0，第 392/505 轮）

- v0.502 给权限菜单加了 Role.RadioButton；同页 composer 的模型下拉 `ModelMenu` 仍用普通 clickable，当前模型只靠右侧勾图标，屏幕阅读器无法判断选中项。
- `ChatScreen.ModelMenu` 的模型行（models 非空时）从 `.clickable { onSelect(model) }` 改为 `.selectable(selected = model == current, role = Role.RadioButton) { onSelect(model) }`。空模型提示行仍不可点；布局/文案/选中模型回调不变。
- 真机（含改动 debug，OK 当前 DeepSeek-V4.1-Flash）：点 composer 模型标签 650,2260 → uiautomator dump：
  - `DeepSeek-V4.1-Flash` 行 bounds `[197,1993][805,2082]`：`checkable=true checked=true enabled=true`
  - `DeepSeek-V4-Pro` 行 bounds `[197,2082][805,2208]`：`checkable=true checked=false enabled=true`
  模型名文本节点为 `DeepSeek-V4.1-Flash` / `DeepSeek-V4-Pro`；未实际切换模型。截图 `docs/reference/android-screens/chat-model-radio-semantics-1080.png`；重启后 OK 当前模型不变。
- `node tools\ui-smoke.mjs`→16 PASS行/exit0；126 单测、assembleDebug、lintDebug通过。
- 限制：仅模型菜单行的单选语义；模型列表来自 Host `modelSelection`/可用模型，空列表仍显示原提示；未做 TalkBack 焦点/朗读顺序、工作区/模式/更多菜单仍未做无障碍语义。
## v0.504.0 第 393 轮：工作区 / 模式菜单也改为 RadioButton 语义

- 同页 Home 的行仍有普通 clickable（v0.503 只改了模型菜单）：`WorkspaceMenu` 的工作区行 `clickable { onSelect(name) }` → `selectable(selected = name == current, role = Role.RadioButton)`；`ModeMenu` 的 HOME_MODES 行 `clickable { onSelect(option.title) }` → `selectable(selected = option.title == current, role = Role.RadioButton)`（保持 current 高亮逻辑、过滤后 workspace 列表、onSelect 回调、布局不变）。
- 编译验证：126单测、assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 真机 a11y 说明：从 OK 侧栏点「新会话」后显示标题「新会话」+composer，但当前 view dump 只有 composer/访问模式/模型/统计等节点，没有 Home 的 工作区/模式 选择入口（且会话列表里出现多个「新会话」空项）；未取得这两个菜单的 uiautomator checked dump，不能把编译通过当作已真机验证。随后侧栏选择 OK 恢复原会话（标题 OK、4项摘要、工作区内修改），UI smoke 在新安装 build 上通过。
- 限制：工作区/模式菜单的语义只做静态与回归验收，未录屏/TalkBack；Home 空态入口可达性与“新会话”空项残留仍是已知验收缺口。
