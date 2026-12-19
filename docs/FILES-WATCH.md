# 文件 / 目录 watch 自动刷新（v0.121.0，第 124 轮）

## 参考 API

`workspaceFiles/changes`（stream Remote，只接受目标 path）经 `/api/remote.mux` 打开：
`{type:"open", streamId, endpoint:"workspaceFiles/changes", payload:{args:{workspaceFileScopeId, path}}}`。
CDP 实测的帧：

```
{"type":"item","streamId":"…","value":{"kind":"ready"}}
{"type":"item","streamId":"…","value":{"kind":"change","change":{"absolutePath":"…\\dsh-web-android\\docs","version":"343…:0:1797…"}}}
```

目录：直接子项 add/remove/change 时目录自身 version 变化；文件：版本变化或 `{absolutePath, absent:true}`。
README (`workspaceFiles/changes`) 还说明 Host 在目标类型变化后会重启该 generation。

## 实现

- 新增 `data/DshWorkspaceChanges.kt`：`DshWorkspaceChangesClient(connection, scopeId, path)`
  - OkHttp WebSocket → `/api/remote.mux`，onOpen 发 open 帧，只取同 `streamId` 的 `type:"item"` 的 `value` 放进 `events` Channel；
    `change` 时 log `DshFilesWatch: change kind=present/absent path=…`；onFailure/onClosed → close Channel。
  - `close()` 关 socket / Channel，关闭连接池 executor。
- `RightSidebarContent.WorkspaceFilesPanel`：在列表 effect 之后新增 `LaunchedEffect(scopeId, path, connection)`：
  connect → log `watch open: <path>`；`ready` → log；`change` → `refreshKey += 1` → 重新执行 `workspaceFiles/list`
  （也重跑现有搜索 effect）。预览打开时 `previewPath != null` 早退，目录 watch 随组合离开而取消（finally close）。
- `WorkspaceFilePreview`：新增 `watchReload` 状态；读取 effect key 改为 `LaunchedEffect(scopeId, path, watchReload)`；
  新增文件 watch effect：`change` → `watchReload += 1` → 文本/图片（readBytes）重新读取 → UI 内容更新。log
  `watch open file: <path>` / `watch ready file: …` / `change -> reload preview: …`。
- 两处 catch 都先 `catch (t: CancellationException) { throw t }`（否则切换文件时日志会打印
  `watch failed: LeftCompositionCancellationException`，现在无此噪声）。

## 真机验证（emulator-5556，参考 host，session-57eb，cwd = default-workspace）

1. 打开右栏「工作区文件」：log `watch open: .` → `watch ready: .`。
2. PC 上创建 `watchprobe.txt` → log `change kind=present path=.` → `change -> refresh list: .`。
3. 在根目录创建 `__watchprobe_a.txt`，关闭文件标签并重新打开工作区文件：顶部出现 `__watchprobe_a.txt`。
4. **列表打开时**创建 `__watchprobe_b.txt` → log change → refresh → UI dump 出现 `__watchprobe_b.txt`（无需点刷新）。
5. 点 `__watchprobe_b.txt` 预览：`watch open file: __watchprobe_b.txt`、`watch ready file: …`；UI 文本 `watchprobe-v1`。
   PC 上把内容改成 `watchprobe-v2` → log `change -> reload preview: __watchprobe_b.txt` → UI dump 文本变为 `watchprobe-v2`。
6. 清理两个 probe 文件；42 单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- watch 帧里的 `absent: true`、目标类型变化后的重新订阅未专门演练；主路径（目录/文件 version 变化）已验证。
- watch 失败只 log，不显示 UI 提示；仍可用顶部「刷新」按钮强制重拉。不支持 watch 的后端不会自动回退轮询。
- 每次进入/切换目录都会新建一条 WS，未做多条 watch 的合并/复用；当前只 watch 正在显示的目录与正在预览的单个文件。
