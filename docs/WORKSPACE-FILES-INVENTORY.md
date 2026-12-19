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

## v0.38.0：文件文本预览 v1
- 新增 `DshApiClient.workspaceFilesRead(scopeId, path, offset=1, limit?): DshWorkspaceFileText(text,lines,eof,offset,bytes)`；RPC `workspaceFiles/read` args 包含 `workspaceFileScopeId`、`path`、`range:{offset,limit?}`（schema 还含 eof/absolutePath/version）。
- 文件列表中点击 file（non-directory）→ `previewPath` 置为当前相对路径（保留目录 path）→ `WorkspaceFilePreview`：
  - 顶部 38 高：`‹ 返回文件列表` + 右侧文件名（单行 ellipsis）；
  - 1px 分隔线；`正在读取文件…` / `读取文件失败：…`；成功则 12/18 等宽 `text` 在竖向滚动里显示（空文件显示 `(空文件)`）；`eof=false` 时写「仅显示了文件开头…」。
  - 返回按钮清 previewPath 回同一目录（目录 path 保留）；目录点击仍正常下钻。
- 真机：工作区文件 → 点 `_fix_oglocale.py` → uiautomator 文本含 `#!/usr/bin/env python3`、`# -*- coding: utf-8 -*-`、docstring「给 websiteBuilder.ts 里 emit 闭包内…」；截图 `chat-v38-file-preview.png`。
- 单测 20 条仍过。
- 未做：文件内容过页/加载更多、二进制/图片预览、搜索高亮、编辑/保存、自动刷新文件变化；顶部 chrome 与网页文件页不完全一致（没有完整 tab/路径栏）。

## v0.39.0：文件预览分页「加载更多」
- `WorkspaceFilePreview` 改成分页状态：loadedText / eof / nextOffset；首次 read 显式 `limit=200`（`FILE_PREVIEW_PAGE_LINES`）。
- 当 `eof=false` 时文本末尾显示 32 高 bgLayer3 radius12 的「加载更多」按钮（加载中显示「加载中…」）；点击用 `workspaceFilesRead(..., offset=nextOffset, limit=200)` 取下一页，追加一个换行后拼接；更新 eof 与 nextOffset = offset+lines；错误用 DshColors.error 12/18 显示在按钮下。
- 分页 API 证据：临时 20000 行文件 `_v39_loadmore_test.txt`，`workspaceFiles/read` 不传 limit 时首屏 lines=5000、eof=false（分页模型真实存在）；测试文件已删除，工作区恢复。
- 不足：本轮 UI 自动滚动验证未跑到「加载更多」按钮（大段文本导致多次滑屏仍在文件上部），所以 UI 分页点击路径未截图验证；仅编译/测试与 API 证据。预览顶部 chrome 仍与网页不完全一致。

## v0.45.0：工作区文件搜索（workspaceFiles/search）
- 探明 API：`workspaceFiles/search` args `{workspaceFileScopeId, request:{query, excludedPaths:[], includeHidden:false, respectGitignore:true}}`；返回 `value.matches=[{path,type}]` 加 `truncated`、`incomplete`。`query` 不带 `/` 匹配 entry name，带 `/` 匹配工作区相对路径（schema 说明）。
- `DshApiClient.workspaceFilesSearch(scopeId, query)` + `DshWorkspaceSearchMatch(path,type)` + `DshWorkspaceSearchResult(matches,truncated,incomplete)`。
- WorkspaceFilesPanel 搜索态：顶部搜索 icon（`搜索文件`/`关闭文件搜索`）toggle → 38 高搜索输入行（14 icon + 13/19.5 BasicTextField + 清空 X 20×20，占位「搜索工作区文件…」+ 1px divider）。
  - `LaunchedEffect(scopeId,searchOpen,searchQuery,refreshKey)` 250ms debounce；只查非空 query；loading/error/无匹配都有提示。
  - 结果用 LazyColumn 29.5 高行展示完整路径；点目录 `path=match.path` 并关闭搜索，点 file → previewPath 进入文本预览；点路径文本回上级（沿用旧逻辑）。
- 真机：搜索 `dsh-web-android` 得到 directory；点结果进入 `…\default-workspace\dsh-web-android` 列出 `.git .github .gitignore .gradle .kotlin app build.gradle.kts CHANGELOG.md`；截图 `chat-v45-files-search.png`。
- 未做：网页搜索的完整视觉未对照；`truncated/incomplete` 未显示；固定 excludedPaths=[] / includeHidden=false / respectGitignore=true，无可调选项；不搜索文件内容（按 entry/path 名匹配为 API 行为）。

## v0.46.0：分页 UI 真机验收
- 用新增的文件搜索进入临时 250 行 `_v46_loadmore_check.txt`（已删）：首屏 200 行；8 次上滑后 uiautomator 见「加载更多」[84,2421][234,2475]；点击后 XML 出现 line 201 与 line 250，按钮消失（eof）。
- 截图 `chat-v46-loadmore.png`；完整步骤 `docs/SMOKE-v0.46.md`。无功能代码变更。
