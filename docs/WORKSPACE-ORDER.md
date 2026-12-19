# 工作区排序：上移 / 下移（insertBefore，v0.118.0，第 121 轮）

## 实现

- `DshApiClient.workspaceInsertBefore(workspaceId, beforeWorkspaceId: String?): List<String>` →
  `workspace/insertBefore {request:{workspaceId, beforeWorkspaceId?}}`；null 时省略字段（Host 语义: 放到末尾）；返回完整 workspaceIds。
- `SidebarDrawer` 新参数 `onMoveWorkspace: suspend (String, String?) -> Unit`；工作区菜单在标题下按当前位置插入：
  - index > 0 →「上移」：`onMoveWorkspace(name, workspaces[index - 1])`；
  - index < lastIndex →「下移」：`onMoveWorkspace(name, workspaces.getOrNull(index + 2))`（第二个到最后一个下移时 before=null → 移到末尾）。
  - 移动失败错误 `workspaceMoveError` 显示在菜单内；每次打开菜单清空。
- ChatScreen `onMoveWorkspace`：title→workspaceIds 解析出 id/beforeId → `workspaceInsertBefore` → log
  `DshWorkspace: workspace/insertBefore ok: <name> before=<name> order=8` → `refreshWorkspaces(conn)`。
  工作区「order」帧 → applyWorkspaceFrame 返回 true → 也会自动重取 baseline（本轮日志看到刷新两次：handler 一次、order 帧一次）。

## 真机验证（emulator-5556，参考 host）

初始顺序：`erp | llama·/home/llama/erp | llama·/home/llama/cesi | hermes·… | llama·…odoo-deploy | ai-ctomall | Ctomall | default-workspace`。

1. erp 行 … → 因为 index=0，菜单只有「下移」（没有「上移」）。
2. 点「下移」→ log `workspace/insertBefore ok: erp before=llama · /home/llama/cesi order=8`；
   baseline `titles=llama · /home/llama/erp|erp|llama · /home/llama/cesi|…`；UI 第一行变 llama·erp、第二行 erp。
3. erp（现在 index=1）行 … → 菜单出现「上移」「下移」。
4. 点「上移」→ log `workspace/insertBefore ok: erp before=llama · /home/llama/erp order=8`；
   baseline 回到原始顺序 `titles=erp|llama·/home/llama/erp|…`；UI 第一行回 erp。
5. 截图 `chat-v115-workspace-order-menu.png`。42 单测 + assembleDebug 通过。

## 未做 / 限制

- 只做菜单里的逐项上移/下移，没有拖拽/直接移动到任意位置；上移/下移是相邻交换的插入语义，未验证「移动多个位置」。
- beforeWorkspaceId=null（移到末尾）这条边界路径未真机验证（第二个到最后一个下移时会走到）。
- 未做工作区同名冲突错误验证。
