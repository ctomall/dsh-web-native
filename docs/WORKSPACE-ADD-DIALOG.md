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
## v0.437.0 第 326 轮：侧边栏头部「添加工作区」接入同一流程

- 之前侧边栏 `WorkspaceHeader` 的「添加工作区」HeaderIcon 未传 onClick 是 no-op；现在 `SidebarDrawer` 新增 `onAddWorkspace: suspend (String)->String` 参数（ChatScreen 接 `DshApiClient.workspaceCreate` → refreshWorkspaces → 选中返回 title）。
- 新 `addWorkspaceOpen/path/error/busy` 状态；点头部加号打开 Dialog：标题「添加工作区」、label「Host 上的文件夹绝对路径」、单行路径输入、助手说明「路径需已存在于运行 Host 的机器上；只会注册工作区，不会创建或移动文件夹。」、取消/添加、busy/error。
- 添加成功清空路径并关闭；失败保留并显示「添加失败：…」。仍为手输 Host 绝对路径（无 Host 目录选择器、无路径浏览/重名校验 UI），但可从侧栏直接使用，不必回 Home。
- 真机：Host default-workspace 下建空目录 `dsh-workspace-add-probe`→侧栏头部 tap添加工作区@[653,635]→输入 `C:/Users/sdkmgj/Documents/deepseek-harness/default-workspace/dsh-workspace-add-probe`→点添加；log
  `workspace/create ok: path=… title=dsh-workspace-add-probe`、follow baseline 8→9 workspaces；侧栏首行出现 `dsh-workspace-add-probe`（标题正常）。截图 `docs/reference/android-screens/sidebar-workspace-add-probe-1080.png`。
- 清理：新工作区 … 菜单→删除工作区→确认仅删除 probe→log `workspace/delete ok: 88d842be-290c-4f20-9a99-64a2bfc963ca`、follow baseline 回8工作区；重启回OK。删除 Host 空目录（Resolve-Path确认路径后 Remove-Item，exists_after=False）。未留测试工作区。
- `node tools\ui-smoke.mjs`→16 PASS行/exit0；94 单测、assembleDebug、lintDebug通过；无新增单测。
