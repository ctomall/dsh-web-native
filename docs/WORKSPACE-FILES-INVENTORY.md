# 右侧边栏「工作区文件」浏览器 v1（v0.37.0）

- 参考：`docs/reference/screens/29-right-sidebar-files-dark.png`（live `.tmp/.../right-files.png`）
- 实测：`docs/reference/measurements/right-files-metrics.json`；采集脚本 `probe-right-files.mjs`。
- 安卓截图：`docs/reference/android-screens/chat-v37-files.png`
- 对照参考：**mean abs 11.74 / 6.8%**。

## 协议

- `POST /api/workspaceFiles/list`，args 必须是 `{ workspaceFileScopeId, path }`（不是 sessionId）。
- 在这台 Host 上用 **sessionId 作为 workspaceFileScopeId 可直接列出该会话工作区**；`path` 必须是非空相对路径，根目录用 `"."`；返回 `{path:"", entries:[{name,type("directory"|"file"),size?}]}`。
- 试过 `"/"` → `workspace-file/outside-workspace`；空 path → `path is required`。
- `DshApiClient.workspaceFilesList(scopeId, path): List<DshWorkspaceEntry>`（新增 `DshWorkspaceEntry(name,type,size?)`）。

## 实现

- 右侧边栏「工作区文件」卡点击 → `browserOpen=true` → 同 screen 内切换成 `WorkspaceFilesPanel`（不新增 AppScreen）。
- 顶部 38 高：
  - 左侧 x10：80×28 圆角8 bg #2C2C2E 的活动「文件」标签（Folder 橙14 +5 gap + 13/18.2 + 关闭 X=plus 转45°）；旁边28×28「新建标签页」plus（占位）。
  - 右上：退出全屏 / 收起右侧边栏 28×28（同右侧开始页；都回 chat）。
  - 第二行 38 高：路径文本 12/18（过长取尾部 `…` + 末尾43字符；当前实现按字符数，不是网页的横向滚动）+ 刷新（真刷新 refreshKey++）+ 搜索文件（占位）两个28×28。
  - 路径非空时点路径文本可回到上级目录。
- 文件列表用 LazyColumn：每行 375×29.5、radius12、padding 5×10、icon16 +6 gap + 名称 13/19.5；目录点击后递归加载 `path/name`。
- 真实数据验证：默认工作区列出 `__pycache__ / _aec-tools / _deploy45 / _fix_oglocale.py / _inspect2.py ...`（uiautomator）；点 `__pycache__` 后列 `_verify_p11.cpython-312.pyc`、`_verify_p5.cpython-312.pyc`。
- 加载中/失败/空目录均有说明文字；`LaunchedEffect(scopeId,path,refreshKey)` 拉下一层。
- 参考网页的路径是绝对 cwd；我们用当前 session 的 cwd + 相对 path 拼接（长时尾部截断），所以初始显示比网页略短但内容一致。

## 未做 / 限制

- 点击文件没有预览（`workspaceFiles/read`/`readBytes` 未接）；「搜索文件」只是图标；「自动刷新」/文件变更流 / 在文件资源管理器打开未做。
- 新建标签页空实现；关闭 X 回右侧边栏开始页；切 cwd/会话后不一定保留滚动。
- 列很长的目录一次拉全量 entry 并按 name 做 key，没做虚拟分页/排序/大小显示。
