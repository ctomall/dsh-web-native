# 工作区重命名同名冲突（v0.126.0，第 129 轮）

## Host 行为（CDP 实测）

`workspace/rename {workspaceId: erp, title: "Ctomall"}` →
`{ok:false,error:{code:"workspace/name-conflict", message:"Workspace name 'Ctomall' is already in use", details:{name:"Ctomall"}}}`。
另一个合法标题仍可改名（原名改原名 erp→erp 也 ok）。

## 实现 / 诊断

- 重命名 dialog 原已有 `catch (t: Throwable) { workspaceRenameError = t.message ?: "重命名失败" }`，错误文本用红字
  `重命名失败：<message>` 显示（这轮没有改 UI 逻辑）。
- 新增诊断日志（SidebarDrawer 重命名保存 click）：
  `DshWorkspace: rename dialog save click: name=… new=…`，
  `DshWorkspace: workspace/rename failed: <ExceptionClass>: <message>`。

## 真机验证（emulator-5556，参考 host）

1. 为了能用 adb 输入出冲突标题，先用 CDP 把 `Ctomall` 改名成 `ABCD`（`workspace/rename`）→ baseline/侧栏列表里出现 `ABCD`。
2. 侧栏 erp 行 … →「重命名工作区」→ 预填 `erp` → 点输入框，删 3 字符，`input text ABCD` + 空格提交候选（Gboard 拼音需要空格 commit）→ 输入框显示 `ABCD`。
3. 点「保存」→ log `rename dialog save click: name=erp new=ABCD` →
   `workspace/rename failed: IOException: DSH error: {"code":"workspace\/name-conflict","message":"Workspace name 'ABCD' is already in use","details":{"name":"ABCD"}}`。
4. 截图 `chat-v118-workspace-name-conflict.png`：dialog 变高，红字「重命名失败：DSH error: {…workspace/name-conflict…}」，
   标题里的 erp 仍是 erp（没被改掉）。
5. 点取消关闭 dialog；CDP 把 ABCD 改回 Ctomall；baseline 标题恢复 8 个工作区（erp|…|ai-ctomall|Ctomall|default-workspace）。
6. 同轮也验证了合法保存路径（重启后原样 erp→erp）：`rename dialog save click name=erp new=erp` → `workspace/rename ok: 68631ded… title=erp` → baseline ok。
   42 单测 + assembleDebug 通过。

## 未做 / 限制

- 错误红字显示的是 `DshApiClient` 的整段 IOException message（含 `DSH error: {"code":…}` JSON、反斜杠转义），不是本地化友好的
  「工作区名称已被使用」——只做了「有错误可见且改名被拒绝」，未美化文案。
- 一个未复现的观察：在**对话框打开时**通过 CDP 改了另一个 workspace（host baseline 更新到侧栏）后，点保存点了几次都没日志/没变化；
  重启 app 后按上面流程重做成功。怀疑 baseline 更新导致 dialog 内状态/点击失联，未能定位，留待查（更可能是测试时坐标/键盘状态的问题）。
