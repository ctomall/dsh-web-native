# Home「添加工作区…」对话框 v1（v0.100.0）

- 之前 WorkspaceMenu 底部「添加工作区…」是 clickable{} 占位。
- 新增 `DshApiClient.workspaceCreate(path)`：RPC `workspace/create {request:{path}}`，返回 value.workspace.title（缺失则 path）。
- ChatScreen 新增 addWorkspaceDialogOpen/path/busy/error 状态；WorkspaceMenu 增 onAddWorkspace 回调，点击先 dismissMenus 再打开 Dialog；只有 Home screen 分支渲染 `AddWorkspaceDialog`。
- `AddWorkspaceDialog`：标题「添加工作区」、提示「输入宿主机器上已有目录的绝对路径」、路径输入框（占位 `例如 F:\project`）、取消/添加按钮、busy disabled「添加中…」、错误文本。
- 添加成功：log `workspace/create ok: title=<title> path=<path>` → `refreshWorkspaces(conn)` 重抓 baseline → 设置选中 title → 关闭并清空；失败保留 dialog 显示 error。
- 真机：Home 打开工作区菜单 → 滚到底「添加工作区…」[162,2019][392,2079] → 打开 dialog → 输入 `F:/erp` → 点添加
  - log `workspace/create ok: title=erp path=F:/erp`
  - 紧接着 `workspace/follow baseline ok: 8 workspaces`
  - dialog 关闭，Home header 仍/变为 erp。
  - 因 F:/erp 已存在，这是幂等 resolve（未新增第9项，host 仍报 8 workspaces）。
- 29 单测 + assembleDebug 通过。
- 限制：v1 只接受手输宿主绝对路径；没有 host 目录选择器、路径校验/浏览、重名处理 UI；F:/erp 已存在只验证幂等；添加中防重复。失败路径未真机触发。
