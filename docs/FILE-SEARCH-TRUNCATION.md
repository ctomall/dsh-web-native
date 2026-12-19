# 工作区文件搜索 truncated / incomplete 提示（v0.98.0）

- 之前 `DshWorkspaceSearchResult` 已解析 `truncated`/`incomplete` 字段，但 UI 未展示，用户看到部分结果不知道被截断。
- 现在搜索结果拿到后 log：`DshWorkspace: file search ok matches=N truncated=<bool> incomplete=<bool>`。
- 结果列表顶部（truncated 或 incomplete 时）显示一行小字：
  - truncated → 「结果已截断，请缩小搜索范围」；
  - 仅 incomplete → 「部分目录未能搜索，结果可能不完整」。
- 真机：右栏→工作区文件→搜索按钮 [1086,147][1134,195]→输入框输入 `a` → log `file search ok matches=512 truncated=true incomplete=false`；uiautomator 文本包含「结果已截断，请缩小搜索范围」。截图 `chat-v101-files-truncated.png`。
- 29 单测 + assembleDebug 通过。

## 限制

- 只提示；仍然返回最多512 matches（无分页/加载更多/按 path 过滤）。
- incomplete 文案分支未在真机触发（只测了 truncated=true）；搜索参数仍 includeHidden=false/respectGitignore=true。
